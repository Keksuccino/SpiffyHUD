package de.keksuccino.spiffyhud.customization.elements.playerheartbar;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import de.keksuccino.fancymenu.customization.element.AbstractElement;
import de.keksuccino.fancymenu.customization.element.ElementBuilder;
import de.keksuccino.fancymenu.customization.placeholder.PlaceholderParser;
import de.keksuccino.fancymenu.util.MathUtils;
import de.keksuccino.fancymenu.util.rendering.RenderingUtils;
import de.keksuccino.fancymenu.util.rendering.gui.GuiGraphics;
import de.keksuccino.fancymenu.util.resource.ResourceSupplier;
import de.keksuccino.fancymenu.util.resource.resources.texture.ITexture;
import de.keksuccino.spiffyhud.SpiffyUtils;
import de.keksuccino.spiffyhud.util.SpiffyAlignment;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

public class PlayerHeartHealthBarElement extends AbstractElement {

    private static final Logger LOGGER = LogManager.getLogger();
    public static final String DEFAULT_SCALE_STRING = "1.0";
    private static final float DEFAULT_SCALE = 1.0F;
    private static final float MIN_SCALE = 0.2F;
    private static final float MAX_SCALE = 70.0F;
    private static final int BASE_HEART_PIXEL_SIZE = 8;
    private static final long EDITOR_PREVIEW_INTERVAL_MS = 10_000L;
    private static final long EDITOR_PREVIEW_BLINK_INTERVAL_MS = 3_000L;
    private static final float EDITOR_PREVIEW_BLINK_LOST_HEALTH = 4.0F;
    private static final HeartVisualStyle[] EDITOR_PREVIEW_STYLES = HeartVisualStyle.values();

    private final Minecraft minecraft = Minecraft.getInstance();
    private final RandomSource shakeRandom = RandomSource.create();

    @NotNull
    public SpiffyAlignment spiffyAlignment = SpiffyAlignment.TOP_LEFT;
    public int heartsPerRow = 10;
    public int heartGap = 1;
    @NotNull
    public String scaleMultiplier = DEFAULT_SCALE_STRING;
    public boolean blinkOnLoss = true;
    public boolean lowHealthShakeEnabled = true;
    public int lowHealthShakeThresholdHearts = 4;

    private final EnumMap<HeartTextureKind, ResourceSupplier<ITexture>> customTextures = new EnumMap<>(HeartTextureKind.class);

    private final PlayerHeartBlinkTracker blinkTracker = new PlayerHeartBlinkTracker();
    private int cachedTickCount = 0;
    private long lastEditorBlinkPreviewCycle = -1L;

    public PlayerHeartHealthBarElement(@NotNull ElementBuilder<?, ?> builder) {
        super(builder);
        this.stickyAnchor = true;
        this.stayOnScreen = false;
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partial) {

        this.cachedTickCount = safeTickCount();
        PlayerData data = this.collectPlayerData();
        float scale = this.resolveScale();
        RenderMetrics metrics = this.computeMetrics(data, scale);

        this.baseWidth = Math.max(1, metrics.bodyWidth);
        this.baseHeight = Math.max(1, metrics.bodyHeight);

        this.updateBlinkState(data);

        if (!this.shouldRender()) {
            return;
        }

        Integer[] aligned = SpiffyAlignment.calculateElementBodyPosition(
                this.spiffyAlignment,
                this.getAbsoluteX(),
                this.getAbsoluteY(),
                this.getAbsoluteWidth(),
                this.getAbsoluteHeight(),
                metrics.bodyWidth,
                metrics.bodyHeight
        );

        RenderSystem.enableBlend();
        graphics.setColor(1.0F, 1.0F, 1.0F, this.opacity);
        this.drawHearts(graphics, aligned[0], aligned[1], data, metrics, scale);
        RenderingUtils.resetShaderColor(graphics);
    }

    private void drawHearts(@NotNull GuiGraphics graphics, int originX, int originY, @NotNull PlayerData data,
                            @NotNull RenderMetrics metrics, float scale) {

        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(originX, originY, 0);

        long now = System.currentTimeMillis();
        boolean shake = this.shouldShake(data.currentHealth);
        float shakeStrengthBase = shake ? 0.9F : 0.0F;

        int totalSlots = data.baseHeartSlots + data.absorptionSlots;
        for (int logicalIndex = totalSlots - 1; logicalIndex >= 0; logicalIndex--) {
            boolean isAbsorption = logicalIndex >= data.baseHeartSlots;
            SlotPlacement placement = this.computeSlotPlacement(logicalIndex, metrics);

            HeartTextureKind textureKind;
            if (isAbsorption) {
                int absorptionSlot = logicalIndex - data.baseHeartSlots;
                float absorptionValue = data.absorption - (absorptionSlot * 2.0F);
                if (absorptionValue <= 0.0F) continue;
                textureKind = (absorptionValue >= 2.0F) ? HeartTextureKind.ABSORPTION_FULL : HeartTextureKind.ABSORPTION_HALF;
            } else {
                textureKind = this.blinkTracker.resolveBaseTexture(logicalIndex, data.currentHealth, data.visualStyle, now);
            }

            float appliedShake = ((shakeStrengthBase > 0.0F) && !textureKind.isEmptyHeart()) ? shakeStrengthBase : 0.0F;
            this.renderSingleHeart(graphics, metrics, placement, logicalIndex, textureKind, appliedShake, scale);
        }

        pose.popPose();
    }

    private void renderSingleHeart(@NotNull GuiGraphics graphics, @NotNull RenderMetrics metrics, @NotNull SlotPlacement placement,
                                   int logicalIndex, @NotNull HeartTextureKind textureKind, float shakeStrengthBase, float scale) {

        float gap = this.heartGap;
        float baseSpacingX = (metrics.baseHeartSize + gap) * scale;
        float baseSpacingY = (metrics.baseHeartSize + gap) * scale;
        float baseX = placement.column * baseSpacingX;
        float baseY = placement.row * baseSpacingY;

        float offsetX = 0.0F;
        float offsetY = 0.0F;
        if ((shakeStrengthBase > 0.0F) && !textureKind.isEmptyHeart()) {
            float[] offsets = this.computeShakeOffset(logicalIndex, shakeStrengthBase);
            offsetX = offsets[0];
            offsetY = offsets[1];
        }

        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(baseX + offsetX, baseY + offsetY, 0);
        pose.scale(scale, scale, 1.0F);
        this.drawHeartTexture(graphics, textureKind, metrics.baseHeartSize);
        pose.popPose();
    }

    private float[] computeShakeOffset(int logicalIndex, float shakeStrengthBase) {
        this.shakeRandom.setSeed(((long) this.cachedTickCount * 341873128712L) + (logicalIndex * 132897987541L));
        float dx = (this.shakeRandom.nextFloat() - 0.5F) * shakeStrengthBase;
        float dy = (this.shakeRandom.nextFloat() - 0.5F) * shakeStrengthBase;
        return new float[] { dx, dy };
    }

    private void drawHeartTexture(@NotNull GuiGraphics graphics, @NotNull HeartTextureKind kind, int size) {
        if (this.drawCustomTexture(graphics, kind, size)) {
            return;
        }
        // Blinking hearts without a texture of their own use the texture of their normal variant
        HeartTextureKind normalVariant = kind.getNormalVariant();
        if ((normalVariant != null) && this.drawCustomTexture(graphics, normalVariant, size)) {
            return;
        }
        graphics.fill(0, 0, size, size, this.applyOpacity(kind.defaultColor));
    }

    private boolean drawCustomTexture(@NotNull GuiGraphics graphics, @NotNull HeartTextureKind kind, int size) {
        ResourceSupplier<ITexture> supplier = this.customTextures.get(kind);
        if (supplier == null) {
            return false;
        }
        try {
            ITexture texture = supplier.get();
            if ((texture != null) && texture.isReady() && (texture.getResourceLocation() != null)) {
                RenderSystem.enableBlend();
                graphics.blit(texture.getResourceLocation(), 0, 0, 0.0F, 0.0F, size, size, size, size);
                return true;
            }
        } catch (Exception ex) {
            LOGGER.error("[SpiffyHUD] Failed to draw heart texture {}", kind.name(), ex);
        }
        return false;
    }

    private int applyOpacity(int argb) {
        int alpha = (argb >>> 24) & 0xFF;
        int rgb = argb & 0x00FFFFFF;
        int adjustedAlpha = (int) Math.max(0, Math.min(255, alpha * this.opacity));
        return (adjustedAlpha << 24) | rgb;
    }

    private RenderMetrics computeMetrics(@NotNull PlayerData data, float scale) {
        int totalSlots = Math.max(1, data.baseHeartSlots + data.absorptionSlots);
        int heartsPerRowClamped = Math.max(1, this.heartsPerRow);
        int rowSize = Math.min(heartsPerRowClamped, totalSlots);
        int rows = Math.max(1, (int) Math.ceil(totalSlots / (double) heartsPerRowClamped));
        int gap = Math.max(0, this.heartGap);
        float scaledWidth = rowSize * BASE_HEART_PIXEL_SIZE * scale + Math.max(0, rowSize - 1) * gap * scale;
        float scaledHeight = rows * BASE_HEART_PIXEL_SIZE * scale + Math.max(0, rows - 1) * gap * scale;
        int bodyWidth = Math.max(1, Mth.ceil(scaledWidth));
        int bodyHeight = Math.max(1, Mth.ceil(scaledHeight));
        return new RenderMetrics(
                heartsPerRowClamped,
                BASE_HEART_PIXEL_SIZE,
                Math.max(1, totalSlots),
                bodyWidth,
                bodyHeight,
                rows,
                gap,
                gap
        );
    }

    private void updateBlinkState(@NotNull PlayerData data) {
        long now = System.currentTimeMillis();
        this.blinkTracker.update(data.currentHealth, data.baseHeartSlots, this.blinkOnLoss, now);
        if (isEditor() && this.blinkOnLoss) {
            // The editor preview never loses health, so it fakes a loss every few seconds to show how the hearts blink
            long previewCycle = now / EDITOR_PREVIEW_BLINK_INTERVAL_MS;
            if (previewCycle != this.lastEditorBlinkPreviewCycle) {
                this.lastEditorBlinkPreviewCycle = previewCycle;
                this.blinkTracker.registerLoss(data.currentHealth + EDITOR_PREVIEW_BLINK_LOST_HEALTH, data.currentHealth, data.baseHeartSlots, now);
            }
        }
    }

    private boolean shouldShake(float currentHealth) {
        if (!this.lowHealthShakeEnabled) {
            return false;
        }
        if (this.lowHealthShakeThresholdHearts <= 0) {
            return false;
        }
        float threshold = this.lowHealthShakeThresholdHearts * 2.0F;
        return currentHealth <= threshold;
    }

    private int safeTickCount() {
        try {
            return SpiffyUtils.getGuiAccessor().getTickCount_Spiffy();
        } catch (Exception ex) {
            return 0;
        }
    }

    private PlayerData collectPlayerData() {
        if (isEditor()) {
            HeartVisualStyle style = this.pickEditorPreviewStyle();
            return new PlayerData(13.0F, 20.0F, 6.0F, style);
        }

        Player player = this.minecraft.player;
        if (player == null) {
            return new PlayerData(10.0F, 20.0F, 0.0F, HeartVisualStyle.NORMAL);
        }
        float currentHealth = Math.max(0.0F, player.getHealth());
        float maxHealth = Math.max(2.0F, player.getMaxHealth());
        float absorption = Math.max(0.0F, player.getAbsorptionAmount());
        HeartVisualStyle style = this.resolveVisualStyle(player);
        return new PlayerData(currentHealth, maxHealth, absorption, style);
    }

    private HeartVisualStyle resolveVisualStyle(@NotNull Player player) {
        if (player.hasEffect(MobEffects.WITHER)) {
            return HeartVisualStyle.WITHER;
        }
        if (player.hasEffect(MobEffects.POISON)) {
            return HeartVisualStyle.POISON;
        }
        if (player.getTicksFrozen() > 0) {
            return HeartVisualStyle.FROZEN;
        }
        if (player.isOnFire()) {
            return HeartVisualStyle.BURNING;
        }
        return HeartVisualStyle.NORMAL;
    }

    private float resolveScale() {
        String raw = this.scaleMultiplier;
        if (raw == null || raw.isBlank()) {
            return DEFAULT_SCALE;
        }
        String replaced = PlaceholderParser.replacePlaceholders(raw).trim();
        if (MathUtils.isFloat(replaced)) {
            try {
                float parsed = Float.parseFloat(replaced);
                if (!Float.isFinite(parsed)) {
                    return DEFAULT_SCALE;
                }
                return Mth.clamp(parsed, MIN_SCALE, MAX_SCALE);
            } catch (NumberFormatException ignored) {}
        }
        return DEFAULT_SCALE;
    }

    private record RenderMetrics(int heartsPerRow, int baseHeartSize, int totalSlots, int bodyWidth, int bodyHeight,
                                 int rows, int horizontalGap, int verticalGap) {
    }

    private SlotPlacement computeSlotPlacement(int logicalIndex, RenderMetrics metrics) {
        int perRow = metrics.heartsPerRow;
        int rawRow = logicalIndex / perRow;
        int row = isTopAligned() ? rawRow : (metrics.rows - 1 - rawRow);

        int topRowRawIndex = (metrics.totalSlots - 1) / perRow;
        int heartsInRow = (rawRow == topRowRawIndex) ? (metrics.totalSlots - rawRow * perRow) : perRow;
        if (heartsInRow <= 0) heartsInRow = perRow;

        int alignmentOffset = 0;
        if ((rawRow == topRowRawIndex) && isCenterAligned()) {
            alignmentOffset = (perRow - heartsInRow) / 2;
        }

        int rawColumn = logicalIndex % perRow;
        int column = isRightAligned() ? (perRow - 1 - rawColumn) : rawColumn;
        column = Math.max(0, column + alignmentOffset);

        return new SlotPlacement(column, Math.max(0, row));
    }

    private boolean isTopAligned() {
        return switch (this.spiffyAlignment) {
            case TOP_LEFT, TOP_CENTERED, TOP_RIGHT -> true;
            default -> false;
        };
    }

    private boolean isCenterAligned() {
        return switch (this.spiffyAlignment) {
            case TOP_CENTERED, MID_CENTERED, BOTTOM_CENTERED -> true;
            default -> false;
        };
    }

    private boolean isRightAligned() {
        return switch (this.spiffyAlignment) {
            case TOP_RIGHT, MID_RIGHT, BOTTOM_RIGHT -> true;
            default -> false;
        };
    }

    private record SlotPlacement(int column, int row) {
    }

    private static class PlayerData {
        final float currentHealth;
        final float maxHealth;
        final float absorption;
        final HeartVisualStyle visualStyle;
        final int baseHeartSlots;
        final int absorptionSlots;

        PlayerData(float currentHealth, float maxHealth, float absorption, HeartVisualStyle style) {
            this.currentHealth = Math.max(0.0F, currentHealth);
            this.maxHealth = Math.max(2.0F, maxHealth);
            this.absorption = Math.max(0.0F, absorption);
            this.visualStyle = style;
            this.baseHeartSlots = Math.max(1, Mth.ceil(this.maxHealth / 2.0F));
            this.absorptionSlots = Math.max(0, Mth.ceil(this.absorption / 2.0F));
        }
    }

    enum HeartVisualStyle {
        NORMAL(HeartTextureKind.HALF, HeartTextureKind.FULL, HeartTextureKind.HALF_BLINKING, HeartTextureKind.FULL_BLINKING),
        WITHER(HeartTextureKind.WITHER_HALF, HeartTextureKind.WITHER_FULL, HeartTextureKind.WITHER_HALF_BLINKING, HeartTextureKind.WITHER_FULL_BLINKING),
        POISON(HeartTextureKind.POISON_HALF, HeartTextureKind.POISON_FULL, HeartTextureKind.POISON_HALF_BLINKING, HeartTextureKind.POISON_FULL_BLINKING),
        FROZEN(HeartTextureKind.FROZEN_HALF, HeartTextureKind.FROZEN_FULL, HeartTextureKind.FROZEN_HALF_BLINKING, HeartTextureKind.FROZEN_FULL_BLINKING),
        BURNING(HeartTextureKind.BURNING_HALF, HeartTextureKind.BURNING_FULL, HeartTextureKind.BURNING_HALF_BLINKING, HeartTextureKind.BURNING_FULL_BLINKING);

        private final HeartTextureKind halfTexture;
        private final HeartTextureKind fullTexture;
        private final HeartTextureKind halfBlinkingTexture;
        private final HeartTextureKind fullBlinkingTexture;

        HeartVisualStyle(HeartTextureKind halfTexture, HeartTextureKind fullTexture, HeartTextureKind halfBlinkingTexture, HeartTextureKind fullBlinkingTexture) {
            this.halfTexture = halfTexture;
            this.fullTexture = fullTexture;
            this.halfBlinkingTexture = halfBlinkingTexture;
            this.fullBlinkingTexture = fullBlinkingTexture;
        }

        /**
         * @param fill The health of the heart, from 0 (empty) to 2 (full).
         */
        @NotNull
        HeartTextureKind getTexture(float fill, boolean blinking) {
            if (fill >= 2.0F) return blinking ? this.fullBlinkingTexture : this.fullTexture;
            if (fill > 0.0F) return blinking ? this.halfBlinkingTexture : this.halfTexture;
            return blinking ? HeartTextureKind.EMPTY_BLINKING : HeartTextureKind.EMPTY;
        }
    }

    public enum HeartTextureKind {
        EMPTY("empty", 0x80202020),
        HALF("half", 0xFFFF8B8B),
        FULL("full", 0xFFFF4F4F),
        ABSORPTION_HALF("absorption_half", 0xFFFFF1A6),
        ABSORPTION_FULL("absorption_full", 0xFFFFD54F),
        WITHER_HALF("wither_half", 0xFF6F6F6F),
        WITHER_FULL("wither_full", 0xFF454545),
        POISON_HALF("poison_half", 0xFF8CF07D),
        POISON_FULL("poison_full", 0xFF4FBD45),
        FROZEN_HALF("frozen_half", 0xFF9EE7FF),
        FROZEN_FULL("frozen_full", 0xFF59C6FF),
        BURNING_HALF("burning_half", 0xFFFFB774),
        BURNING_FULL("burning_full", 0xFFFF7A00),
        EMPTY_BLINKING("empty_blinking", EMPTY),
        HALF_BLINKING("half_blinking", HALF),
        FULL_BLINKING("full_blinking", FULL),
        WITHER_HALF_BLINKING("wither_half_blinking", WITHER_HALF),
        WITHER_FULL_BLINKING("wither_full_blinking", WITHER_FULL),
        POISON_HALF_BLINKING("poison_half_blinking", POISON_HALF),
        POISON_FULL_BLINKING("poison_full_blinking", POISON_FULL),
        FROZEN_HALF_BLINKING("frozen_half_blinking", FROZEN_HALF),
        FROZEN_FULL_BLINKING("frozen_full_blinking", FROZEN_FULL),
        BURNING_HALF_BLINKING("burning_half_blinking", BURNING_HALF),
        BURNING_FULL_BLINKING("burning_full_blinking", BURNING_FULL);

        private final String translationKeySuffix;
        private final int defaultColor;
        @Nullable
        private final HeartTextureKind normalVariant;

        HeartTextureKind(String translationKeySuffix, int defaultColor) {
            this.translationKeySuffix = translationKeySuffix;
            this.defaultColor = defaultColor;
            this.normalVariant = null;
        }

        /**
         * Creates the blinking variant of a normal heart texture. It uses the texture and color of the normal variant
         * when it has no texture of its own.
         */
        HeartTextureKind(String translationKeySuffix, @NotNull HeartTextureKind normalVariant) {
            this.translationKeySuffix = translationKeySuffix;
            this.defaultColor = normalVariant.defaultColor;
            this.normalVariant = normalVariant;
        }

        public String getTranslationKey() {
            return "spiffyhud.elements.player_heart_health_bar.texture." + this.translationKeySuffix;
        }

        public boolean isBlinking() {
            return this.normalVariant != null;
        }

        /**
         * @return The normal variant of a blinking heart texture, or {@code null} if this is a normal heart texture.
         */
        @Nullable
        public HeartTextureKind getNormalVariant() {
            return this.normalVariant;
        }

        public boolean isEmptyHeart() {
            return (this == EMPTY) || (this == EMPTY_BLINKING);
        }
    }

    public void setCustomTexture(@NotNull HeartTextureKind kind, @Nullable ResourceSupplier<ITexture> supplier) {
        if (supplier == null) {
            this.customTextures.remove(kind);
        } else {
            this.customTextures.put(kind, supplier);
        }
    }

    @Nullable
    public ResourceSupplier<ITexture> getCustomTexture(@NotNull HeartTextureKind kind) {
        return this.customTextures.get(kind);
    }

    @NotNull
    public Map<HeartTextureKind, ResourceSupplier<ITexture>> getCustomTextureMap() {
        return Collections.unmodifiableMap(this.customTextures);
    }

    private HeartVisualStyle pickEditorPreviewStyle() {
        long bucket = System.currentTimeMillis() / EDITOR_PREVIEW_INTERVAL_MS;
        int index = (int) (bucket % EDITOR_PREVIEW_STYLES.length);
        return EDITOR_PREVIEW_STYLES[Math.max(0, index)];
    }

}
