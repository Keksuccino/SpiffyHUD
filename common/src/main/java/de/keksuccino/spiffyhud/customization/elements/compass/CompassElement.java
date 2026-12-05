package de.keksuccino.spiffyhud.customization.elements.compass;

import com.mojang.blaze3d.systems.RenderSystem;
import de.keksuccino.fancymenu.customization.element.AbstractElement;
import de.keksuccino.fancymenu.customization.element.ElementBuilder;
import de.keksuccino.fancymenu.customization.placeholder.PlaceholderParser;
import de.keksuccino.fancymenu.util.MathUtils;
import de.keksuccino.fancymenu.util.SerializationHelper;
import de.keksuccino.fancymenu.util.rendering.AspectRatio;
import de.keksuccino.fancymenu.util.rendering.DrawableColor;
import de.keksuccino.fancymenu.util.rendering.RenderingUtils;
import de.keksuccino.fancymenu.util.rendering.gui.GuiGraphics;
import de.keksuccino.fancymenu.util.resource.ResourceSupplier;
import de.keksuccino.fancymenu.util.resource.resources.texture.ITexture;
import de.keksuccino.spiffyhud.compat.xaerominimap.XaeroMinimapCompat;
import de.keksuccino.spiffyhud.compat.xaerominimap.XaeroWaypoint;
import de.keksuccino.spiffyhud.customization.marker.MarkerData;
import de.keksuccino.spiffyhud.customization.marker.MarkerStorage;
import de.keksuccino.spiffyhud.util.death.DeathPointStorage;
import de.keksuccino.spiffyhud.util.rendering.FlatMobRenderUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;

public class CompassElement extends AbstractElement {

    private static final Minecraft MC = Minecraft.getInstance();

    private static final int DEFAULT_BACKGROUND_COLOR = 0xB0101010;
    private static final int DEFAULT_BAR_COLOR = 0xC0FFFFFF;
    private static final int DEFAULT_CARDINAL_TICK_COLOR = 0xFFFFFFFF;
    private static final int DEFAULT_DEGREE_TICK_COLOR = 0xFFFFFFFF;
    private static final int DEFAULT_MINOR_TICK_COLOR = 0x99FFFFFF;
    private static final int DEFAULT_CARDINAL_TEXT_COLOR = 0xFFFFFFFF;
    private static final int DEFAULT_NUMBER_TEXT_COLOR = 0xFFDCDCDC;
    private static final int DEFAULT_NEEDLE_COLOR = 0xFFFF4545;
    private static final int DEFAULT_DEATH_POINTER_COLOR = 0xFF66C3FF;
    private static final int DEFAULT_HOSTILE_DOT_COLOR = 0xFFFF4A4A;
    private static final int DEFAULT_PASSIVE_DOT_COLOR = 0xFFFFE15A;
    private static final int DEFAULT_MARKER_LABEL_BACKGROUND_COLOR = 0xB0000000;
    private static final int MAX_MOB_DOTS_PER_TYPE = 64;
    private static final long MOB_DOTS_REFRESH_RATE_MS = 10L;
    private static final float DEFAULT_DOT_SCALE = 1.0F;
    private static final float DEFAULT_TEXT_SCALE = 1.0F;
    private static final float MIN_DOT_SCALE = 0.2F;
    private static final float MAX_DOT_SCALE = 8.0F;
    private static final float MIN_TEXT_SCALE = 0.2F;
    private static final float MAX_TEXT_SCALE = 8.0F;
    private static final float BASE_DOT_DIAMETER_MIN = 2.0F;
    private static final float BASE_DOT_DIAMETER_MAX = 18.0F;
    private static final float MIN_SCALED_DOT_DIAMETER = 1.0F;
    private static final float MAX_SCALED_DOT_DIAMETER = 64.0F;
    private static final float DEFAULT_TICK_OFFSET = 0.0F;
    private static final float MIN_TICK_OFFSET = -200.0F;
    private static final float MAX_TICK_OFFSET = 200.0F;
    private static final float MARKER_LABEL_PADDING = 2.0F;
    private static final float MARKER_LABEL_DOT_GAP = 5.0F;
    private static final float MARKER_LABEL_NEEDLE_GAP = 5.0F;
    private static final float MIN_FIELD_OF_VIEW = 10.0F;
    private static final float MAX_FIELD_OF_VIEW = 360.0F;
    private static final float MIN_DEGREE_OFFSET = -360.0F;
    private static final float MAX_DEGREE_OFFSET = 360.0F;
    private static final float MIN_CURVATURE = 0.0F;
    private static final float MAX_CURVATURE = 100.0F;
    private static final int CURVED_BAR_SLICE_WIDTH = 6;
    private static final int MAX_CURVED_BAR_SLICES = 128;
    private static final float DEGREE_NUMBER_STEP = 30.0F;
    private static final float DEGREE_NUMBER_MIN_GAP = 2.0F;

    public static final String DEFAULT_FIELD_OF_VIEW_STRING = "360";
    public static final String DEFAULT_DEGREE_OFFSET_STRING = "0";
    public static final String DEFAULT_CURVATURE_STRING = "0";
    public static final String DEFAULT_BACKGROUND_COLOR_STRING = "#B0101010";
    public static final String DEFAULT_BAR_COLOR_STRING = "#C0FFFFFF";
    public static final String DEFAULT_CARDINAL_TICK_COLOR_STRING = "#FFFFFFFF";
    public static final String DEFAULT_DEGREE_TICK_COLOR_STRING = "#FFFFFFFF";
    public static final String DEFAULT_MINOR_TICK_COLOR_STRING = "#99FFFFFF";
    public static final String DEFAULT_CARDINAL_TEXT_COLOR_STRING = "#FFFFFFFF";
    public static final String DEFAULT_NUMBER_TEXT_COLOR_STRING = "#FFDCDCDC";
    public static final String DEFAULT_NEEDLE_COLOR_STRING = "#FFFF4545";
    public static final String DEFAULT_DEATH_POINTER_COLOR_STRING = "#FF66C3FF";
    public static final String DEFAULT_HOSTILE_DOT_COLOR_STRING = "#FFFF4A4A";
    public static final String DEFAULT_PASSIVE_DOT_COLOR_STRING = "#FFFFE15A";
    public static final String DEFAULT_DOT_SCALE_STRING = "1.0";
    public static final String DEFAULT_TEXT_SCALE_STRING = "1.0";
    public static final String DEFAULT_TICK_OFFSET_STRING = "0";
    public static final String DEFAULT_TEXT_OFFSET_STRING = "0";
    public static final String DEFAULT_HOSTILE_DOT_RANGE_STRING = "200";
    public static final String DEFAULT_PASSIVE_DOT_RANGE_STRING = "200";
    private static final double DEFAULT_HOSTILE_DOT_RANGE = Double.parseDouble(DEFAULT_HOSTILE_DOT_RANGE_STRING);
    private static final double DEFAULT_PASSIVE_DOT_RANGE = Double.parseDouble(DEFAULT_PASSIVE_DOT_RANGE_STRING);
    private static final float XAERO_WAYPOINT_BASE_SIZE_FACTOR = 0.18F;
    private static final float XAERO_WAYPOINT_BASE_SIZE_MIN = 5.0F;
    private static final float XAERO_WAYPOINT_BASE_SIZE_MAX = 27.0F;
    private static final float XAERO_WAYPOINT_SYMBOL_PADDING_FACTOR = 0.2F;
    /** Height of capital letters in the vanilla font, without the empty rows of the line. */
    private static final float XAERO_WAYPOINT_SYMBOL_GLYPH_HEIGHT = 7.0F;
    private static final int XAERO_WAYPOINT_SYMBOL_DARK_TEXT_THRESHOLD = 150;
    private static final int XAERO_WAYPOINT_SYMBOL_DARK_COLOR = 0xFF1E1E1E;
    private static final int XAERO_WAYPOINT_SYMBOL_LIGHT_COLOR = 0xFFFFFFFF;
    private static final int XAERO_WAYPOINT_PREVIEW_COLOR_NEAR = 0xFF55FF55;
    private static final int XAERO_WAYPOINT_PREVIEW_COLOR_FAR = 0xFFFFAA00;
    private static final Comparator<ResolvedWaypoint> XAERO_WAYPOINTS_FAR_TO_NEAR = Comparator.comparingDouble(ResolvedWaypoint::distanceMeters).reversed();
    private static final float DEFAULT_FIELD_OF_VIEW = Float.parseFloat(DEFAULT_FIELD_OF_VIEW_STRING);
    private static final float DEFAULT_DEGREE_OFFSET = Float.parseFloat(DEFAULT_DEGREE_OFFSET_STRING);
    private static final float DEFAULT_CURVATURE = Float.parseFloat(DEFAULT_CURVATURE_STRING);

    @NotNull public String fieldOfView = DEFAULT_FIELD_OF_VIEW_STRING;
    @NotNull public String degreeOffset = DEFAULT_DEGREE_OFFSET_STRING;
    @NotNull public String curvature = DEFAULT_CURVATURE_STRING;
    @NotNull public String backgroundColor = DEFAULT_BACKGROUND_COLOR_STRING;
    @NotNull public String barColor = DEFAULT_BAR_COLOR_STRING;
    @Nullable public ResourceSupplier<ITexture> barTexture;
    @NotNull public String cardinalTickColor = DEFAULT_CARDINAL_TICK_COLOR_STRING;
    @Nullable public ResourceSupplier<ITexture> cardinalTickTexture;
    @NotNull public String degreeTickColor = DEFAULT_DEGREE_TICK_COLOR_STRING;
    @Nullable public ResourceSupplier<ITexture> degreeTickTexture;
    @NotNull public String minorTickColor = DEFAULT_MINOR_TICK_COLOR_STRING;
    @Nullable public ResourceSupplier<ITexture> minorTickTexture;
    @NotNull public String cardinalTextColor = DEFAULT_CARDINAL_TEXT_COLOR_STRING;
    @NotNull public String numberTextColor = DEFAULT_NUMBER_TEXT_COLOR_STRING;
    @NotNull public String needleColor = DEFAULT_NEEDLE_COLOR_STRING;
    @Nullable public ResourceSupplier<ITexture> northCardinalTexture;
    @Nullable public ResourceSupplier<ITexture> eastCardinalTexture;
    @Nullable public ResourceSupplier<ITexture> southCardinalTexture;
    @Nullable public ResourceSupplier<ITexture> westCardinalTexture;
    @Nullable public ResourceSupplier<ITexture> needleTexture;
    @Nullable public ResourceSupplier<ITexture> deathPointerTexture;
    @Nullable public ResourceSupplier<ITexture> hostileDotTexture;
    @Nullable public ResourceSupplier<ITexture> passiveDotTexture;
    @NotNull public String hostileDotScale = DEFAULT_DOT_SCALE_STRING;
    @NotNull public String passiveDotScale = DEFAULT_DOT_SCALE_STRING;
    @NotNull public String markerDotScale = DEFAULT_DOT_SCALE_STRING;
    @NotNull public String needleYOffset = DEFAULT_TEXT_OFFSET_STRING;
    @NotNull public String markerDotYOffset = DEFAULT_TEXT_OFFSET_STRING;
    @NotNull public String markerNeedleYOffset = DEFAULT_TEXT_OFFSET_STRING;
    @NotNull public String markerDotLabelXOffset = DEFAULT_TEXT_OFFSET_STRING;
    @NotNull public String markerDotLabelYOffset = DEFAULT_TEXT_OFFSET_STRING;
    @NotNull public String markerNeedleLabelXOffset = DEFAULT_TEXT_OFFSET_STRING;
    @NotNull public String markerNeedleLabelYOffset = DEFAULT_TEXT_OFFSET_STRING;
    @NotNull public String markerLabelScale = DEFAULT_TEXT_SCALE_STRING;
    @NotNull public String deathPointerLabelXOffset = DEFAULT_TEXT_OFFSET_STRING;
    @NotNull public String deathPointerLabelYOffset = DEFAULT_TEXT_OFFSET_STRING;
    @NotNull public String deathPointerLabelScale = DEFAULT_TEXT_SCALE_STRING;
    @NotNull public String deathPointerYOffset = DEFAULT_TEXT_OFFSET_STRING;
    @NotNull public String hostileDotsYOffset = DEFAULT_TEXT_OFFSET_STRING;
    @NotNull public String passiveDotsYOffset = DEFAULT_TEXT_OFFSET_STRING;
    @NotNull public String cardinalTickYOffset = DEFAULT_TICK_OFFSET_STRING;
    @NotNull public String degreeTickYOffset = DEFAULT_TICK_OFFSET_STRING;
    @NotNull public String minorTickYOffset = DEFAULT_TICK_OFFSET_STRING;
    @NotNull public String cardinalTextYOffset = DEFAULT_TEXT_OFFSET_STRING;
    @NotNull public String degreeTextYOffset = DEFAULT_TEXT_OFFSET_STRING;
    @NotNull public String cardinalTextScale = DEFAULT_TEXT_SCALE_STRING;
    @NotNull public String degreeTextScale = DEFAULT_TEXT_SCALE_STRING;
    public boolean backgroundEnabled = true;
    public boolean barEnabled = true;
    public boolean cardinalTicksEnabled = true;
    public boolean degreeTicksEnabled = true;
    public boolean minorTicksEnabled = true;
    public boolean needleEnabled = true;
    public boolean cardinalTextEnabled = true;
    public boolean degreeNumbersEnabled = true;
    public boolean cardinalOutlineEnabled = true;
    public boolean degreeOutlineEnabled = true;
    public boolean deathPointerEnabled = true;
    public boolean worldMarkersEnabled = true;
    public boolean markerLabelsEnabled = true;
    public boolean markerLabelOutlineEnabled = true;
    public boolean deathPointerLabelEnabled = true;
    public boolean deathPointerLabelOutlineEnabled = true;
    @NotNull public String deathPointerColor = DEFAULT_DEATH_POINTER_COLOR_STRING;
    public boolean hostileDotsEnabled = true;
    public boolean passiveDotsEnabled = true;
    @NotNull public String hostileDotsColor = DEFAULT_HOSTILE_DOT_COLOR_STRING;
    @NotNull public String passiveDotsColor = DEFAULT_PASSIVE_DOT_COLOR_STRING;
    @NotNull public String hostileDotsRange = DEFAULT_HOSTILE_DOT_RANGE_STRING;
    @NotNull public String passiveDotsRange = DEFAULT_PASSIVE_DOT_RANGE_STRING;
    public boolean hostileDotsShowHeads = false;
    public boolean passiveDotsShowHeads = false;
    public boolean mobDotsMoveUpDown = true;
    public boolean xaeroWaypointsEnabled = true;
    public boolean xaeroWaypointSymbolsEnabled = true;
    @NotNull public String xaeroWaypointScale = DEFAULT_DOT_SCALE_STRING;
    @NotNull public String xaeroWaypointYOffset = DEFAULT_TEXT_OFFSET_STRING;
    public boolean xaeroWaypointLabelsEnabled = true;
    public boolean xaeroWaypointLabelOutlineEnabled = true;
    @NotNull public String xaeroWaypointLabelScale = DEFAULT_TEXT_SCALE_STRING;
    @NotNull public String xaeroWaypointLabelXOffset = DEFAULT_TEXT_OFFSET_STRING;
    @NotNull public String xaeroWaypointLabelYOffset = DEFAULT_TEXT_OFFSET_STRING;
    private boolean hasLastDeathPointerRelative = false;
    private float lastDeathPointerRelative = 0.0F;
    @Nullable private Mob previewHostileMob;
    @Nullable private Mob previewPassiveMob;
    @Nullable private MobDots cachedMobDots;
    private long lastMobDotsCacheTime = -1L;

    public CompassElement(@NotNull ElementBuilder<?, ?> builder) {
        super(builder);
        this.stickyAnchor = true;
        this.stayOnScreen = false;
        this.supportsTilting = false;
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partial) {

        if (!this.shouldRender()) {
            return;
        }

        int width = Math.max(1, this.getAbsoluteWidth());
        int height = Math.max(6, this.getAbsoluteHeight());
        int x = this.getAbsoluteX();
        int y = this.getAbsoluteY();

        CompassReading reading = this.collectReading(partial);
        Font font = MC.font;
        CompassLayout layout = this.computeLayout(font, x, y, width, height);
        DeathPointerData deathPointer = this.collectDeathPointer();
        MobDots mobDots = (this.cachedMobDots == null) ? MobDots.EMPTY : this.cachedMobDots;
        long now = System.currentTimeMillis();
        if ((this.cachedMobDots == null) || ((this.lastMobDotsCacheTime + MOB_DOTS_REFRESH_RATE_MS) < now)) {
            this.lastMobDotsCacheTime = now;
            this.cachedMobDots = this.collectMobDots(reading, layout);
            mobDots = this.cachedMobDots;
        }
        List<ResolvedMarker> resolvedMarkers = this.collectMarkers(reading, layout);
        List<ResolvedWaypoint> xaeroWaypoints = this.collectXaeroWaypoints(reading, layout);
        ResolvedColors colors = this.resolveColors();

        RenderSystem.enableBlend();

        wrapDepthTestLocked(false, () -> {
            if (this.backgroundEnabled) {
                this.drawBackground(graphics, layout, colors.backgroundColor());
            }
            if (this.barEnabled) {
                this.drawBar(graphics, layout, colors.barColor(), reading);
            }
            this.drawGradeLines(graphics, layout, colors, reading);
            if (this.cardinalTextEnabled) {
                this.drawCardinalLabels(graphics, layout, colors, reading);
            }
            if (this.degreeNumbersEnabled) {
                this.drawDegreeNumbers(graphics, layout, colors, reading);
            }
        });

        // Draw outside locked depth test to not break entity model rendering
        if (mobDots.hasAny()) {
            this.drawMobDots(graphics, layout, colors, mobDots);
        }

        wrapDepthTestLocked(false, () -> {
            if (this.needleEnabled) {
                this.drawNeedle(graphics, layout, colors, reading);
            }
            if (!resolvedMarkers.isEmpty()) {
                this.drawMarkerDots(graphics, layout, resolvedMarkers);
                this.drawMarkerNeedles(graphics, layout, resolvedMarkers);
                if (this.markerLabelsEnabled) {
                    this.drawMarkerLabels(graphics, layout, resolvedMarkers, colors);
                }
            }
            if (!xaeroWaypoints.isEmpty()) {
                this.drawXaeroWaypoints(graphics, layout, xaeroWaypoints, colors);
            }
            this.drawDeathNeedle(graphics, layout, reading, deathPointer, colors);
            RenderingUtils.resetShaderColor(graphics);
        });

    }

    private static void wrapDepthTestLocked(boolean enableDepthTest, Runnable wrapped) {

        if (enableDepthTest) {
            RenderSystem.enableDepthTest();
        } else {
            RenderSystem.disableDepthTest();
        }
        RenderingUtils.setDepthTestLocked(true);

        wrapped.run();

        RenderingUtils.setDepthTestLocked(false);
        RenderSystem.enableDepthTest();

    }

    private void drawBackground(@NotNull GuiGraphics graphics, @NotNull CompassLayout layout, int color) {
        graphics.fill(layout.x(), layout.y(), layout.x() + layout.width(), layout.y() + layout.height(), color);
    }

    private void drawBar(@NotNull GuiGraphics graphics, @NotNull CompassLayout layout, int color, @NotNull CompassReading reading) {
        if (this.drawBarTexture(graphics, layout, reading)) {
            return;
        }
        graphics.fill(layout.x(), layout.barTop(), layout.x() + layout.width(), layout.barTop() + layout.barHeight(), color);
    }

    private boolean drawBarTexture(@NotNull GuiGraphics graphics, @NotNull CompassLayout layout, @NotNull CompassReading reading) {
        TextureHandle handle = this.resolveTexture(this.barTexture);
        if (handle == null) {
            return false;
        }
        int width = Math.max(1, layout.width());
        int barHeight = Math.max(1, layout.barHeight());
        int textureWidth = handle.width();
        int textureHeight = handle.height();
        if (textureWidth <= 0 || textureHeight <= 0) {
            return false;
        }
        int destHeight = Math.max(1, Math.min(barHeight, textureHeight));
        int destWidth = Math.max(1, handle.aspectRatio().getAspectRatioWidth(destHeight));
        float pixelShift = layout.projection().degreesToPixels(Mth.positiveModulo(reading.headingDegrees(), 360.0F));
        float offset = Mth.positiveModulo(pixelShift, destWidth);
        float startX = layout.x() - offset - destWidth;
        int maxX = layout.x() + width + destWidth;
        int drawY = layout.barTop() + (layout.barHeight() - destHeight) / 2;
        RenderSystem.enableBlend();
        graphics.enableScissor(layout.x(), layout.barTop(), layout.x() + width, layout.barTop() + barHeight);
        graphics.setColor(1.0F, 1.0F, 1.0F, this.opacity);
        try {
            if (layout.projection().isCurved()) {
                this.drawCurvedBarTexture(graphics, layout, handle, offset, drawY, destWidth, destHeight);
            } else {
                for (float drawX = startX; drawX < maxX; drawX += destWidth) {
                    int drawXi = Mth.floor(drawX);
                    this.blitBarTextureTile(graphics, handle, drawXi, drawY, destWidth, destHeight);
                }
            }
        } finally {
            graphics.disableScissor();
            graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        }
        return true;
    }

    /**
     * Without curvature, the bar texture is a flat strip that slides along the bar.
     * With curvature, every part of the bar shows the part of that strip that belongs to its direction,
     * so the texture gets squeezed toward the edges like the grade lines.
     * For that the bar gets split into narrow slices, and each slice stretches its part of the strip evenly,
     * which follows the curve closely enough to look smooth.
     */
    private void drawCurvedBarTexture(@NotNull GuiGraphics graphics, @NotNull CompassLayout layout, @NotNull TextureHandle handle, float stripOffset, int drawY, int destWidth, int destHeight) {
        CompassProjection projection = layout.projection();
        int left = layout.x();
        int width = Math.max(1, layout.width());
        float halfFieldOfView = projection.fieldOfView() / 2.0F;
        int sliceCount = Mth.clamp(width / CURVED_BAR_SLICE_WIDTH, 1, MAX_CURVED_BAR_SLICES);
        int sliceLeft = left;
        float stripLeft = stripOffset;
        for (int slice = 1; slice <= sliceCount; slice++) {
            int sliceRight = left + ((width * slice) / sliceCount);
            float stripRight = stripOffset + projection.degreesToPixels(projection.relativeDegreesAt(sliceRight) + halfFieldOfView);
            if ((sliceRight > sliceLeft) && (stripRight > stripLeft)) {
                float scale = (sliceRight - sliceLeft) / (stripRight - stripLeft);
                // Enable the scissor before transforming the pose, so the scissor stays in screen space
                graphics.enableScissor(sliceLeft, layout.barTop(), sliceRight, layout.barTop() + layout.barHeight());
                var pose = graphics.pose();
                pose.pushPose();
                pose.translate(sliceLeft - (stripLeft * scale), 0.0F, 0.0F);
                pose.scale(scale, 1.0F, 1.0F);
                try {
                    for (int tile = Mth.floor(stripLeft / destWidth); (tile * destWidth) < stripRight; tile++) {
                        this.blitBarTextureTile(graphics, handle, tile * destWidth, drawY, destWidth, destHeight);
                    }
                } finally {
                    pose.popPose();
                    graphics.disableScissor();
                }
            }
            sliceLeft = sliceRight;
            stripLeft = stripRight;
        }
    }

    private void blitBarTextureTile(@NotNull GuiGraphics graphics, @NotNull TextureHandle handle, int drawX, int drawY, int destWidth, int destHeight) {
        graphics.blit(handle.location(), drawX, drawY, 0.0F, 0.0F, destWidth, destHeight, destWidth, destHeight);
    }

    private void drawGradeLines(@NotNull GuiGraphics graphics, @NotNull CompassLayout layout, @NotNull ResolvedColors colors, @NotNull CompassReading reading) {
        boolean drawCardinal = this.cardinalTicksEnabled;
        boolean drawDegree = this.degreeTicksEnabled;
        boolean drawMinor = this.minorTicksEnabled;
        if (!drawCardinal && !drawDegree && !drawMinor) {
            return;
        }
        float cardinalTickOffset = this.resolveCardinalTickYOffset();
        float degreeTickOffset = this.resolveDegreeTickYOffset();
        float minorTickOffset = this.resolveMinorTickYOffset();
        for (int degrees = -180; degrees <= 180; degrees += 10) {
            int absolute = toAbsoluteDegrees(degrees);
            boolean majorCandidate = (absolute % 30) == 0;
            float relative = this.relativeToHeading(absolute, reading.headingDegrees());
            if (!this.isWithinFieldOfView(layout, relative)) {
                continue;
            }
            if (majorCandidate) {
                boolean cardinalTick = (absolute % 90) == 0;
                if (cardinalTick) {
                    if (!drawCardinal) {
                        continue;
                    }
                    this.drawTick(graphics, layout, relative, layout.majorTickHalfHeight(), colors.cardinalTickColor(), this.cardinalTickTexture, cardinalTickOffset);
                } else {
                    if (!drawDegree) {
                        continue;
                    }
                    this.drawTick(graphics, layout, relative, layout.majorTickHalfHeight(), colors.degreeTickColor(), this.degreeTickTexture, degreeTickOffset);
                }
            } else {
                if (!drawMinor) {
                    continue;
                }
                this.drawTick(graphics, layout, relative, layout.minorTickHalfHeight(), colors.minorTickColor(), this.minorTickTexture, minorTickOffset);
            }
        }
    }

    private void drawTick(@NotNull GuiGraphics graphics, @NotNull CompassLayout layout, float relativeDegrees, int halfHeight, int color, @Nullable ResourceSupplier<ITexture> texture, float offsetY) {
        float x = this.computeScreenX(layout, relativeDegrees);
        if (this.drawTickTexture(graphics, layout, x, texture, offsetY)) {
            return;
        }
        int xi = Mth.clamp(Mth.floor(x), layout.x(), layout.x() + layout.width() - 1);
        int offset = Mth.floor(offsetY);
        int top = layout.barCenterY() - halfHeight + offset;
        int bottom = layout.barCenterY() + halfHeight + offset;
        graphics.fill(xi, top, xi + 1, bottom, color);
    }

    private boolean drawTickTexture(@NotNull GuiGraphics graphics, @NotNull CompassLayout layout, float centerX, @Nullable ResourceSupplier<ITexture> supplier, float offsetY) {
        TextureHandle handle = this.resolveTexture(supplier);
        if (handle == null) {
            return false;
        }
        int destHeight = Math.max(1, layout.height());
        int availableWidth = Math.max(1, layout.width());
        int computedWidth = handle.aspectRatio().getAspectRatioWidth(destHeight);
        int destWidth = Math.max(1, Math.min(computedWidth, availableWidth));
        float drawX = centerX - destWidth / 2.0F;
        int drawXi = Mth.floor(drawX);
        int drawYi = layout.y() + Mth.floor(offsetY);
        RenderSystem.enableBlend();
        graphics.setColor(1.0F, 1.0F, 1.0F, this.opacity);
        graphics.blit(handle.location(), drawXi, drawYi, 0.0F, 0.0F, destWidth, destHeight, destWidth, destHeight);
        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        return true;
    }

    private void drawCardinalLabels(@NotNull GuiGraphics graphics, @NotNull CompassLayout layout, @NotNull ResolvedColors colors, @NotNull CompassReading reading) {
        String[] labels = {"N", "E", "S", "W"};
        float[] angles = {0F, 90F, 180F, 270F};
        float offset = this.resolveCardinalTextYOffset();
        for (int i = 0; i < labels.length; i++) {
            this.drawCardinal(graphics, layout, angles[i], labels[i], colors.cardinalTextColor(), reading, offset);
        }
    }

    private void drawCardinal(@NotNull GuiGraphics graphics, @NotNull CompassLayout layout, float absoluteDegrees, @NotNull String text, int color, @NotNull CompassReading reading, float offsetY) {
        float relative = this.relativeToHeading(absoluteDegrees, reading.headingDegrees());
        if (!this.isWithinFieldOfView(layout, relative)) {
            return;
        }
        float centerX = this.computeScreenX(layout, relative);
        float centerY = layout.cardinalCenterY() + offsetY;
        ResourceSupplier<ITexture> texture = this.getCardinalTexture(text);
        if (texture != null && this.drawCardinalTexture(graphics, layout, centerX, centerY, layout.cardinalScale(), texture)) {
            return;
        }
        this.drawScaledCenteredString(graphics, text, centerX, centerY, layout.cardinalScale(), color, this.cardinalOutlineEnabled);
    }

    private void drawDegreeNumbers(@NotNull GuiGraphics graphics, @NotNull CompassLayout layout, @NotNull ResolvedColors colors, @NotNull CompassReading reading) {
        float offset = this.resolveDegreeTextYOffset();
        float heading = reading.headingDegrees();
        // Numbers sit on every multiple of 30 degrees. Each side gets drawn from the center outward,
        // so when numbers overlap near the edges, the ones closer to the center stay.
        float firstRightRelative = Mth.positiveModulo(-heading, DEGREE_NUMBER_STEP);
        float rightEdge = Float.NEGATIVE_INFINITY;
        for (float relative = firstRightRelative; relative < 180.0F; relative += DEGREE_NUMBER_STEP) {
            rightEdge = this.drawDegreeNumber(graphics, layout, colors, heading, relative, offset, rightEdge, false);
        }
        float leftEdge = Float.POSITIVE_INFINITY;
        for (float relative = firstRightRelative - DEGREE_NUMBER_STEP; relative >= -180.0F; relative -= DEGREE_NUMBER_STEP) {
            leftEdge = this.drawDegreeNumber(graphics, layout, colors, heading, relative, offset, leftEdge, true);
        }
    }

    /**
     * Draws the degree number at the given angle, unless it's a cardinal direction or out of view.
     * With curvature, it also skips numbers that would overlap the number drawn before them on the same side,
     * because curvature squeezes the numbers together toward the edges.
     * @return The outer edge of the drawn number, or the given previous edge if nothing got drawn.
     */
    private float drawDegreeNumber(@NotNull GuiGraphics graphics, @NotNull CompassLayout layout, @NotNull ResolvedColors colors, float headingDegrees, float relativeDegrees, float offsetY, float previousEdge, boolean leftSide) {
        int absolute = Math.round(normalizeUnsignedDegrees(headingDegrees + relativeDegrees)) % 360;
        if (((absolute % 90) == 0) || !this.isWithinFieldOfView(layout, relativeDegrees)) {
            return previousEdge;
        }
        String label = Integer.toString(absolute);
        float centerX = this.computeScreenX(layout, relativeDegrees);
        float halfWidth = (MC.font.width(label) * layout.degreeNumberScale()) / 2.0F;
        if (layout.projection().isCurved()) {
            boolean overlaps = leftSide ? ((centerX + halfWidth + DEGREE_NUMBER_MIN_GAP) > previousEdge) : ((centerX - halfWidth - DEGREE_NUMBER_MIN_GAP) < previousEdge);
            if (overlaps) {
                return previousEdge;
            }
        }
        this.drawScaledCenteredString(graphics, label, centerX, layout.degreeNumberCenterY() + offsetY, layout.degreeNumberScale(), colors.degreeNumberTextColor(), this.degreeOutlineEnabled);
        return leftSide ? (centerX - halfWidth) : (centerX + halfWidth);
    }

    private void drawMobDots(@NotNull GuiGraphics graphics, @NotNull CompassLayout layout, @NotNull ResolvedColors colors, @NotNull MobDots dots) {
        if (!dots.hasAny()) {
            return;
        }
        float minY = layout.y();
        float maxY = layout.y() + layout.height();
        float markerCenter = layout.y() + layout.height() / 2.0F;
        float baseDiameter = this.computeBaseDotDiameter(layout);
        float hostileRadius = this.computeScaledRadius(baseDiameter, this.resolveHostileDotScale());
        float passiveRadius = this.computeScaledRadius(baseDiameter, this.resolvePassiveDotScale());
        float hostileOffset = this.resolveHostileDotsYOffset();
        float passiveOffset = this.resolvePassiveDotsYOffset();
        boolean drawHostileHeads = this.hostileDotsShowHeads;
        boolean moveWithDistance = this.mobDotsMoveUpDown;
        if (!dots.hostileDots().isEmpty()) {
            for (MobDotData data : dots.hostileDots()) {
                float animatedCenter = moveWithDistance ? this.computeDotCenterY(minY, maxY, data.distanceRatio()) : markerCenter;
                float centerY = animatedCenter + hostileOffset;
                this.drawMobDot(graphics, layout, data, centerY, hostileRadius, drawHostileHeads, colors.hostileDotColor(), this.hostileDotTexture);
            }
        }
        boolean drawPassiveHeads = this.passiveDotsShowHeads;
        if (!dots.passiveDots().isEmpty()) {
            for (MobDotData data : dots.passiveDots()) {
                float animatedCenter = moveWithDistance ? this.computeDotCenterY(minY, maxY, data.distanceRatio()) : markerCenter;
                float centerY = animatedCenter + passiveOffset;
                this.drawMobDot(graphics, layout, data, centerY, passiveRadius, drawPassiveHeads, colors.passiveDotColor(), this.passiveDotTexture);
            }
        }
    }

    private float computeDotCenterY(float minY, float maxY, float ratio) {
        float clampedRatio = Mth.clamp(ratio, 0.0F, 1.0F);
        return Mth.clamp(Mth.lerp(clampedRatio, minY, maxY), minY, maxY);
    }

    private float computeBaseDotDiameter(@NotNull CompassLayout layout) {
        return Mth.clamp(layout.height() * 0.12F, BASE_DOT_DIAMETER_MIN, BASE_DOT_DIAMETER_MAX);
    }

    private float computeScaledRadius(float baseDiameter, float scaleMultiplier) {
        float scaledDiameter = Mth.clamp(baseDiameter * scaleMultiplier, MIN_SCALED_DOT_DIAMETER, MAX_SCALED_DOT_DIAMETER);
        return Math.max(1.0F, scaledDiameter / 2.0F);
    }

    private void drawMobDot(@NotNull GuiGraphics graphics, @NotNull CompassLayout layout, @NotNull MobDotData data, float centerY, float radius, boolean drawHead, int color, @Nullable ResourceSupplier<ITexture> texture) {
        if (!this.isWithinFieldOfView(layout, data.relativeDegrees())) {
            return;
        }
        float centerX = this.computeScreenX(layout, data.relativeDegrees());
        int size = Math.max(2, Mth.ceil(radius * 2.0F));
        DotBounds bounds = this.computeDotBounds(layout, centerX, centerY, radius, size);
        if (drawHead && this.drawMobHead(graphics, bounds, data.mob())) {
            return;
        }
        if (this.drawDotTexture(graphics, bounds, texture)) {
            return;
        }
        graphics.fill(bounds.left(), bounds.top(), bounds.left() + bounds.size(), bounds.top() + bounds.size(), color);
    }

    private void drawMarkerDots(@NotNull GuiGraphics graphics, @NotNull CompassLayout layout, @NotNull List<ResolvedMarker> markers) {
        float baseDiameter = this.computeBaseDotDiameter(layout);
        float radius = this.computeScaledRadius(baseDiameter, this.resolveMarkerDotScale());
        float centerY = layout.y() + layout.height() / 2.0F + this.resolveMarkerDotYOffset();
        for (ResolvedMarker marker : markers) {
            if (marker.showAsNeedle()) {
                continue;
            }
            this.drawMarkerDot(graphics, layout, marker, centerY, radius);
        }
    }

    private void drawMarkerDot(@NotNull GuiGraphics graphics, @NotNull CompassLayout layout, @NotNull ResolvedMarker marker, float centerY, float radius) {
        float centerX = this.computeScreenX(layout, marker.relativeDegrees());
        int size = Math.max(2, Mth.ceil(radius * 2.0F));
        DotBounds bounds = this.computeDotBounds(layout, centerX, centerY, radius, size);
        ResourceSupplier<ITexture> texture = marker.dotTexture();
        if (texture == null) {
            texture = marker.needleTexture();
        }
        if (texture != null && this.drawDotTexture(graphics, bounds, texture)) {
            return;
        }
        graphics.fill(bounds.left(), bounds.top(), bounds.left() + bounds.size(), bounds.top() + bounds.size(), marker.color());
    }

    private void drawMarkerNeedles(@NotNull GuiGraphics graphics, @NotNull CompassLayout layout, @NotNull List<ResolvedMarker> markers) {
        float offset = this.resolveMarkerNeedleYOffset();
        for (ResolvedMarker marker : markers) {
            if (!marker.showAsNeedle()) {
                continue;
            }
            this.drawMarkerNeedle(graphics, layout, marker, offset);
        }
    }

    private void drawMarkerNeedle(@NotNull GuiGraphics graphics, @NotNull CompassLayout layout, @NotNull ResolvedMarker marker, float offsetY) {
        float centerX = this.computeScreenX(layout, marker.relativeDegrees());
        ResourceSupplier<ITexture> texture = marker.needleTexture();
        if (texture == null) {
            texture = marker.dotTexture();
        }
        float centerY = layout.y() + layout.height() / 2.0F + offsetY;
        if (texture != null && this.drawNeedleTexture(graphics, layout, centerX, centerY, texture, true, false)) {
            return;
        }
        int needleWidth = Math.max(1, Mth.floor(layout.width() * 0.008F));
        int half = Math.max(0, needleWidth / 2);
        int xi = Mth.clamp(Mth.floor(centerX) - half, layout.x(), layout.x() + layout.width() - needleWidth);
        RenderSystem.enableBlend();
        int pixelOffset = Mth.floor(offsetY);
        int top = layout.y() + pixelOffset;
        graphics.fill(xi, top, xi + needleWidth, top + layout.height(), marker.color());
    }

    private void drawMarkerLabels(@NotNull GuiGraphics graphics, @NotNull CompassLayout layout,
                                  @NotNull List<ResolvedMarker> markers, @NotNull ResolvedColors colors) {
        if (markers.isEmpty()) {
            return;
        }
        float baseDiameter = this.computeBaseDotDiameter(layout);
        float dotRadius = this.computeScaledRadius(baseDiameter, this.resolveMarkerDotScale());
        float dotCenterY = layout.y() + layout.height() / 2.0F + this.resolveMarkerDotYOffset();
        float needleCenterY = layout.y() + layout.height() / 2.0F + this.resolveMarkerNeedleYOffset();
        float labelScale = this.computeBaseNumberScale(layout) * this.resolveMarkerLabelScaleMultiplier();
        float dotLabelXOffset = this.resolveMarkerDotLabelXOffset();
        float dotLabelYOffset = this.resolveMarkerDotLabelYOffset();
        float needleLabelXOffset = this.resolveMarkerNeedleLabelXOffset();
        float needleLabelYOffset = this.resolveMarkerNeedleLabelYOffset();
        int textColor = colors.degreeNumberTextColor();
        boolean outline = this.markerLabelOutlineEnabled;
        for (ResolvedMarker marker : markers) {
            String label = this.formatMarkerDistance(marker.distanceMeters());
            if (label.isEmpty()) {
                continue;
            }
            float centerX = this.computeScreenX(layout, marker.relativeDegrees());
            boolean showAsNeedle = marker.showAsNeedle();
            float drawX = centerX + (showAsNeedle ? needleLabelXOffset : dotLabelXOffset);
            float drawY;
            if (showAsNeedle) {
                float needleBottom = needleCenterY + layout.height() / 2.0F;
                drawY = needleBottom + MARKER_LABEL_NEEDLE_GAP + needleLabelYOffset;
            } else {
                drawY = dotCenterY + dotRadius + MARKER_LABEL_DOT_GAP + dotLabelYOffset;
            }
            this.drawMarkerLabel(graphics, label, drawX, drawY, labelScale, textColor, outline);
        }
    }

    private void drawMarkerLabel(@NotNull GuiGraphics graphics, @NotNull String text, float centerX, float centerY,
                                 float scale, int textColor, boolean outline) {
        if (text.isEmpty() || scale <= 0.0F) {
            return;
        }
        Font font = MC.font;
        float textWidth = Math.max(1.0F, font.width(text) * scale);
        float textHeight = Math.max(1.0F, font.lineHeight * scale);
        float halfWidth = textWidth / 2.0F;
        float halfHeight = textHeight / 2.0F;
        float paddingX = MARKER_LABEL_PADDING;
        float paddingY = MARKER_LABEL_PADDING;
        int left = Mth.floor(centerX - halfWidth - paddingX);
        int right = Mth.ceil(centerX + halfWidth + paddingX);
        int top = Mth.floor(centerY - halfHeight - paddingY);
        int bottom = Mth.ceil(centerY + halfHeight + paddingY);
        RenderSystem.enableBlend();
        this.drawScaledCenteredString(graphics, text, centerX, centerY, scale, textColor, outline);
    }

    @NotNull
    private String formatMarkerDistance(float distanceMeters) {
        if (!Float.isFinite(distanceMeters)) {
            return "";
        }
        int meters = Math.max(0, Math.round(distanceMeters));
        return meters + "m";
    }

    private DotBounds computeDotBounds(@NotNull CompassLayout layout, float centerX, float centerY, float radius, int size) {
        int maxWidth = Math.max(1, layout.width());
        int maxHeight = Math.max(1, layout.height());
        int minX = layout.x();
        int minY = layout.y();
        int maxLeft = Math.max(minX, minX + maxWidth - size);
        int maxTop = Math.max(minY, minY + maxHeight - size);
        int left = Mth.clamp(Mth.floor(centerX - radius), minX, maxLeft);
        int top = Mth.clamp(Mth.floor(centerY - radius), minY, maxTop);
        return new DotBounds(left, top, size);
    }

    private boolean drawDotTexture(@NotNull GuiGraphics graphics, @NotNull DotBounds bounds, @Nullable ResourceSupplier<ITexture> supplier) {
        TextureHandle handle = this.resolveTexture(supplier);
        if (handle == null) {
            return false;
        }
        RenderSystem.enableBlend();
        graphics.setColor(1.0F, 1.0F, 1.0F, this.opacity);
        int size = bounds.size();
        graphics.blit(handle.location(), bounds.left(), bounds.top(), 0.0F, 0.0F, size, size, size, size);
        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        return true;
    }

    private boolean drawMobHead(@NotNull GuiGraphics graphics, @NotNull DotBounds bounds, @Nullable Mob mob) {
        if (mob == null) {
            return false;
        }
        return FlatMobRenderUtils.renderFlatMob(graphics, bounds.left(), bounds.top(), bounds.size(), mob, this.opacity);
    }

    private void drawNeedle(@NotNull GuiGraphics graphics, @NotNull CompassLayout layout, @NotNull ResolvedColors colors, @NotNull CompassReading reading) {
        // The needle marks the direction the player is facing, which is only the center of the compass when it has no degree offset
        float facingRelative = reading.facingRelativeDegrees();
        if (!this.isWithinFieldOfView(layout, facingRelative)) {
            return;
        }
        int needleWidth = Math.max(1, Mth.floor(layout.width() * 0.01F));
        int half = Math.max(0, needleWidth / 2);
        int centerX = Mth.floor(this.computeScreenX(layout, facingRelative));
        float offset = this.resolveNeedleYOffset();
        float centerY = layout.y() + layout.height() / 2.0F + offset;
        if (this.drawNeedleTexture(graphics, layout, centerX, centerY, this.needleTexture, true, false)) {
            return;
        }
        int xi = Mth.clamp(centerX - half, layout.x(), layout.x() + layout.width() - needleWidth);
        RenderSystem.enableBlend();
        int pixelOffset = Mth.floor(offset);
        int top = layout.y() + pixelOffset;
        graphics.fill(xi, top, xi + needleWidth, top + layout.height(), colors.needleColor());
    }

    private void drawDeathNeedle(@NotNull GuiGraphics graphics, @NotNull CompassLayout layout, @NotNull CompassReading reading, @Nullable DeathPointerData pointer, @NotNull ResolvedColors colors) {
        if (pointer == null) {
            this.hasLastDeathPointerRelative = false;
            return;
        }
        float signedHeading = toSigned(reading.headingDegrees());
        float relative = pointer.signedDegrees() - signedHeading;
        relative = this.adjustDeathPointerRelative(relative);
        float centerX = layout.projection().screenXUnbounded(relative);
        float offset = this.resolveDeathPointerYOffset();
        float centerY = layout.y() + layout.height() / 2.0F + offset;
        graphics.enableScissor(layout.x(), layout.y() - 200, layout.x() + layout.width(), layout.y() + layout.height() + 200);
        try {
            boolean textured = this.drawNeedleTexture(graphics, layout, centerX, centerY, this.deathPointerTexture, false, true);
            if (!textured) {
                this.drawDeathNeedleStrips(graphics, layout, centerX, colors.deathNeedleColor(), offset);
            }
        } finally {
            graphics.disableScissor();
        }
        if (this.isWithinFieldOfView(layout, Mth.wrapDegrees(relative))) {
            this.drawDeathPointerLabel(graphics, layout, pointer, centerX, centerY, colors);
        }
    }

    private void drawDeathPointerLabel(@NotNull GuiGraphics graphics, @NotNull CompassLayout layout,
                                       @NotNull DeathPointerData pointer, float needleCenterX, float needleCenterY,
                                       @NotNull ResolvedColors colors) {
        if (!this.deathPointerLabelEnabled) {
            return;
        }
        String label = this.formatMarkerDistance(pointer.distanceMeters());
        if (label.isEmpty()) {
            return;
        }
        float normalizedCenterX = layout.projection().wrapScreenX(needleCenterX, 0);
        float drawX = normalizedCenterX + this.resolveDeathPointerLabelXOffset();
        int minX = layout.x();
        int maxX = layout.x() + layout.width();
        if (maxX > minX) {
            drawX = Mth.clamp(drawX, (float) minX, (float) maxX);
        }
        float pointerBottom = needleCenterY + layout.height() / 2.0F;
        float drawY = pointerBottom + MARKER_LABEL_NEEDLE_GAP + this.resolveDeathPointerLabelYOffset();
        float scale = this.computeBaseNumberScale(layout) * this.resolveDeathPointerLabelScaleMultiplier();
        this.drawMarkerLabel(graphics, label, drawX, drawY, scale, colors.degreeNumberTextColor(), this.deathPointerLabelOutlineEnabled);
    }

    private boolean drawNeedleTexture(@NotNull GuiGraphics graphics, @NotNull CompassLayout layout, float centerX, @Nullable ResourceSupplier<ITexture> supplier) {
        float centerY = layout.y() + layout.height() / 2.0F;
        return this.drawNeedleTexture(graphics, layout, centerX, centerY, supplier, true, false);
    }

    private boolean drawNeedleTexture(@NotNull GuiGraphics graphics, @NotNull CompassLayout layout, float centerX, @Nullable ResourceSupplier<ITexture> supplier, boolean clampCenter, boolean wrapAcross) {
        float centerY = layout.y() + layout.height() / 2.0F;
        return this.drawNeedleTexture(graphics, layout, centerX, centerY, supplier, clampCenter, wrapAcross);
    }

    private boolean drawNeedleTexture(@NotNull GuiGraphics graphics, @NotNull CompassLayout layout, float centerX, float centerY, @Nullable ResourceSupplier<ITexture> supplier, boolean clampCenter, boolean wrapAcross) {
        TextureHandle handle = this.resolveTexture(supplier);
        if (handle == null) {
            return false;
        }
        if (wrapAcross) {
            // Also draws the same direction one turn to the left and right, so a full-circle compass shows it on both edges while it crosses one
            for (int extraTurns = -1; extraTurns <= 1; extraTurns++) {
                this.drawNeedleTextureInstance(graphics, layout, layout.projection().wrapScreenX(centerX, extraTurns), centerY, handle, clampCenter);
            }
        } else {
            this.drawNeedleTextureInstance(graphics, layout, centerX, centerY, handle, clampCenter);
        }
        return true;
    }

    private void drawNeedleTextureInstance(@NotNull GuiGraphics graphics, @NotNull CompassLayout layout, float centerX, float centerY, @NotNull TextureHandle handle, boolean clampCenter) {
        int availableWidth = Math.max(1, layout.width());
        int availableHeight = Math.max(1, layout.height());
        if (handle.width() <= 0 || handle.height() <= 0) {
            return;
        }
        int[] scaled = handle.aspectRatio().getAspectRatioSizeByMaximumSize(availableWidth, availableHeight);
        int destWidth = Math.max(1, Math.min(scaled[0], availableWidth));
        int destHeight = Math.max(1, Math.min(scaled[1], availableHeight));
        float targetCenterX = clampCenter ? Mth.clamp(centerX, layout.x(), layout.x() + layout.width()) : centerX;
        float resolvedCenterY = clampCenter ? Mth.clamp(centerY, layout.y(), layout.y() + layout.height()) : centerY;
        float drawX = targetCenterX - ((float) destWidth / 2.0F);
        float drawY = resolvedCenterY - ((float) destHeight / 2.0F);
        if (clampCenter) {
            float minX = layout.x();
            float maxX = layout.x() + layout.width();
            drawX = Mth.clamp(drawX, minX, maxX - (float) destWidth);
        }
        if (clampCenter) {
            float minY = layout.y();
            float maxY = layout.y() + layout.height();
            drawY = Mth.clamp(drawY, minY, maxY - (float) destHeight);
        }
        int drawXi = Mth.floor(drawX);
        int drawYi = Mth.floor(drawY);
        RenderSystem.enableBlend();
        graphics.setColor(1.0F, 1.0F, 1.0F, this.opacity);
        graphics.blit(handle.location(), drawXi, drawYi, 0.0F, 0.0F, destWidth, destHeight, destWidth, destHeight);
        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private boolean drawCardinalTexture(@NotNull GuiGraphics graphics, @NotNull CompassLayout layout, float centerX, float centerY, float scale, @Nullable ResourceSupplier<ITexture> supplier) {
        if (scale <= 0.0F) {
            return false;
        }
        TextureHandle handle = this.resolveTexture(supplier);
        if (handle == null) {
            return false;
        }
        int availableWidth = Math.max(1, layout.width());
        int availableHeight = Math.max(1, layout.height());
        float scaledHeight = Math.max(1.0F, MC.font.lineHeight * scale);
        int destHeight = Math.max(1, Math.min(Mth.floor(scaledHeight), availableHeight));
        int destWidth = Math.max(1, Math.min(handle.aspectRatio().getAspectRatioWidth(destHeight), availableWidth));
        float drawX = centerX - (destWidth / 2.0F);
        float drawY = centerY - (destHeight / 2.0F);
        int drawXi = Mth.floor(drawX);
        int drawYi = Mth.floor(drawY);
        RenderSystem.enableBlend();
        graphics.setColor(1.0F, 1.0F, 1.0F, this.opacity);
        graphics.blit(handle.location(), drawXi, drawYi, 0.0F, 0.0F, destWidth, destHeight, destWidth, destHeight);
        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        return true;
    }

    @Nullable
    private ResourceSupplier<ITexture> getCardinalTexture(@NotNull String label) {
        return switch (label) {
            case "N" -> this.northCardinalTexture;
            case "E" -> this.eastCardinalTexture;
            case "S" -> this.southCardinalTexture;
            case "W" -> this.westCardinalTexture;
            default -> null;
        };
    }

    @Nullable
    private TextureHandle resolveTexture(@Nullable ResourceSupplier<ITexture> supplier) {
        if (supplier == null) {
            return null;
        }
        try {
            ITexture texture = supplier.get();
            if (texture == null || !texture.isReady()) {
                return null;
            }
            ResourceLocation location = texture.getResourceLocation();
            if (location == null) {
                return null;
            }
            int width = texture.getWidth();
            int height = texture.getHeight();
            if (width <= 0 || height <= 0) {
                return null;
            }
            return new TextureHandle(location, width, height, texture.getAspectRatio());
        } catch (Exception ignored) {
            return null;
        }
    }

    private float computeScreenX(@NotNull CompassLayout layout, float signedDegrees) {
        return layout.projection().screenX(signedDegrees);
    }

    private boolean isWithinFieldOfView(@NotNull CompassLayout layout, float relativeDegrees) {
        return layout.projection().isVisible(relativeDegrees);
    }

    private float computeBaseNumberScale(@NotNull CompassLayout layout) {
        float baseScale = Mth.clamp(layout.height() / 60.0F, 0.55F, 3.0F);
        return Math.max(0.4F, baseScale * 0.8F);
    }

    private void drawScaledCenteredString(@NotNull GuiGraphics graphics, @NotNull String text, float centerX, float centerY, float scale, int color, boolean outline) {
        if (text.isEmpty() || scale <= 0.0F) {
            return;
        }
        Font font = MC.font;
        float textWidth = font.width(text) * scale;
        float textHeight = font.lineHeight * scale;
        float drawX = centerX - (textWidth / 2.0F);
        float drawY = centerY - (textHeight / 2.0F);
        var pose = graphics.pose();
        pose.pushPose();
        pose.translate(drawX, drawY, 0);
        pose.scale(scale, scale, 1.0F);
        RenderSystem.enableBlend();
        if (outline) {
            int blackColor = applyOpacity(DrawableColor.BLACK.getColorInt());
            graphics.drawString(font, text, -1, 0, blackColor, false);
            graphics.drawString(font, text, 0, -1, blackColor, false);
            graphics.drawString(font, text, 1, 0, blackColor, false);
            graphics.drawString(font, text, 0, 1, blackColor, false);
            graphics.drawString(font, text, -1, -1, blackColor, false);
            graphics.drawString(font, text, 1, -1, blackColor, false);
            graphics.drawString(font, text, 1, 1, blackColor, false);
            graphics.drawString(font, text, -1, 1, blackColor, false);
        }
        graphics.drawString(font, text, 0, 0, color, false);
        pose.popPose();
    }

    private ResolvedColors resolveColors() {
        return new ResolvedColors(
                this.applyOpacity(parseColor(this.backgroundColor, DEFAULT_BACKGROUND_COLOR)),
                this.applyOpacity(parseColor(this.barColor, DEFAULT_BAR_COLOR)),
                this.applyOpacity(parseColor(this.cardinalTickColor, DEFAULT_CARDINAL_TICK_COLOR)),
                this.applyOpacity(parseColor(this.degreeTickColor, DEFAULT_DEGREE_TICK_COLOR)),
                this.applyOpacity(parseColor(this.minorTickColor, DEFAULT_MINOR_TICK_COLOR)),
                this.applyOpacity(parseColor(this.cardinalTextColor, DEFAULT_CARDINAL_TEXT_COLOR)),
                this.applyOpacity(parseColor(this.numberTextColor, DEFAULT_NUMBER_TEXT_COLOR)),
                this.applyOpacity(parseColor(this.needleColor, DEFAULT_NEEDLE_COLOR)),
                this.applyOpacity(parseColor(this.deathPointerColor, DEFAULT_DEATH_POINTER_COLOR)),
                this.applyOpacity(parseColor(this.hostileDotsColor, DEFAULT_HOSTILE_DOT_COLOR)),
                this.applyOpacity(parseColor(this.passiveDotsColor, DEFAULT_PASSIVE_DOT_COLOR))
        );
    }

    private int applyOpacity(int argb) {
        int alpha = (argb >>> 24) & 0xFF;
        int rgb = argb & 0x00FFFFFF;
        int adjustedAlpha = (int) Mth.clamp(alpha * this.opacity, 0.0F, 255.0F);
        return (adjustedAlpha << 24) | rgb;
    }

    private int parseColor(@Nullable String configured, int fallback) {
        if (configured != null && !configured.isBlank()) {
            String replaced = PlaceholderParser.replacePlaceholders(configured).trim();
            if (!replaced.isEmpty()) {
                DrawableColor drawable = DrawableColor.of(replaced);
                if (drawable != DrawableColor.EMPTY) {
                    return drawable.getColorInt();
                }
            }
        }
        return fallback;
    }

    private float resolveFieldOfView() {
        return this.resolveClampedFloat(this.fieldOfView, DEFAULT_FIELD_OF_VIEW, MIN_FIELD_OF_VIEW, MAX_FIELD_OF_VIEW);
    }

    private float resolveDegreeOffset() {
        return CompassProjection.wrapDegrees(this.resolveClampedFloat(this.degreeOffset, DEFAULT_DEGREE_OFFSET, MIN_DEGREE_OFFSET, MAX_DEGREE_OFFSET));
    }

    /**
     * The curvature as a fraction from 0 to 1. The setting itself goes from 0 to 100.
     */
    private float resolveCurvature() {
        return this.resolveClampedFloat(this.curvature, DEFAULT_CURVATURE, MIN_CURVATURE, MAX_CURVATURE) / MAX_CURVATURE;
    }

    private float resolveHostileDotScale() {
        return this.resolveDotScale(this.hostileDotScale);
    }

    private float resolvePassiveDotScale() {
        return this.resolveDotScale(this.passiveDotScale);
    }

    private float resolveMarkerDotScale() {
        return this.resolveDotScale(this.markerDotScale);
    }

    private float resolveNeedleYOffset() {
        return this.resolveClampedFloat(this.needleYOffset, DEFAULT_TICK_OFFSET, MIN_TICK_OFFSET, MAX_TICK_OFFSET);
    }

    private float resolveMarkerDotYOffset() {
        return this.resolveClampedFloat(this.markerDotYOffset, DEFAULT_TICK_OFFSET, MIN_TICK_OFFSET, MAX_TICK_OFFSET);
    }

    private float resolveMarkerNeedleYOffset() {
        return this.resolveClampedFloat(this.markerNeedleYOffset, DEFAULT_TICK_OFFSET, MIN_TICK_OFFSET, MAX_TICK_OFFSET);
    }

    private float resolveMarkerDotLabelXOffset() {
        return this.resolveClampedFloat(this.markerDotLabelXOffset, DEFAULT_TICK_OFFSET, MIN_TICK_OFFSET, MAX_TICK_OFFSET);
    }

    private float resolveMarkerDotLabelYOffset() {
        return this.resolveClampedFloat(this.markerDotLabelYOffset, DEFAULT_TICK_OFFSET, MIN_TICK_OFFSET, MAX_TICK_OFFSET);
    }

    private float resolveMarkerNeedleLabelXOffset() {
        return this.resolveClampedFloat(this.markerNeedleLabelXOffset, DEFAULT_TICK_OFFSET, MIN_TICK_OFFSET, MAX_TICK_OFFSET);
    }

    private float resolveMarkerNeedleLabelYOffset() {
        return this.resolveClampedFloat(this.markerNeedleLabelYOffset, DEFAULT_TICK_OFFSET, MIN_TICK_OFFSET, MAX_TICK_OFFSET);
    }

    private float resolveDeathPointerLabelXOffset() {
        return this.resolveClampedFloat(this.deathPointerLabelXOffset, DEFAULT_TICK_OFFSET, MIN_TICK_OFFSET, MAX_TICK_OFFSET);
    }

    private float resolveDeathPointerLabelYOffset() {
        return this.resolveClampedFloat(this.deathPointerLabelYOffset, DEFAULT_TICK_OFFSET, MIN_TICK_OFFSET, MAX_TICK_OFFSET);
    }

    private float resolveDeathPointerYOffset() {
        return this.resolveClampedFloat(this.deathPointerYOffset, DEFAULT_TICK_OFFSET, MIN_TICK_OFFSET, MAX_TICK_OFFSET);
    }

    private float resolveHostileDotsYOffset() {
        return this.resolveClampedFloat(this.hostileDotsYOffset, DEFAULT_TICK_OFFSET, MIN_TICK_OFFSET, MAX_TICK_OFFSET);
    }

    private float resolvePassiveDotsYOffset() {
        return this.resolveClampedFloat(this.passiveDotsYOffset, DEFAULT_TICK_OFFSET, MIN_TICK_OFFSET, MAX_TICK_OFFSET);
    }

    private float resolveCardinalTickYOffset() {
        return this.resolveClampedFloat(this.cardinalTickYOffset, DEFAULT_TICK_OFFSET, MIN_TICK_OFFSET, MAX_TICK_OFFSET);
    }

    private float resolveDegreeTickYOffset() {
        return this.resolveClampedFloat(this.degreeTickYOffset, DEFAULT_TICK_OFFSET, MIN_TICK_OFFSET, MAX_TICK_OFFSET);
    }

    private float resolveMinorTickYOffset() {
        return this.resolveClampedFloat(this.minorTickYOffset, DEFAULT_TICK_OFFSET, MIN_TICK_OFFSET, MAX_TICK_OFFSET);
    }

    private float resolveCardinalTextYOffset() {
        return this.resolveClampedFloat(this.cardinalTextYOffset, DEFAULT_TICK_OFFSET, MIN_TICK_OFFSET, MAX_TICK_OFFSET);
    }

    private float resolveDegreeTextYOffset() {
        return this.resolveClampedFloat(this.degreeTextYOffset, DEFAULT_TICK_OFFSET, MIN_TICK_OFFSET, MAX_TICK_OFFSET);
    }

    private float resolveCardinalTextScaleMultiplier() {
        return this.resolveClampedFloat(this.cardinalTextScale, DEFAULT_TEXT_SCALE, MIN_TEXT_SCALE, MAX_TEXT_SCALE);
    }

    private float resolveDegreeTextScaleMultiplier() {
        return this.resolveClampedFloat(this.degreeTextScale, DEFAULT_TEXT_SCALE, MIN_TEXT_SCALE, MAX_TEXT_SCALE);
    }

    private float resolveMarkerLabelScaleMultiplier() {
        return this.resolveClampedFloat(this.markerLabelScale, DEFAULT_TEXT_SCALE, MIN_TEXT_SCALE, MAX_TEXT_SCALE);
    }

    private float resolveDeathPointerLabelScaleMultiplier() {
        return this.resolveClampedFloat(this.deathPointerLabelScale, DEFAULT_TEXT_SCALE, MIN_TEXT_SCALE, MAX_TEXT_SCALE);
    }

    private float resolveDotScale(@Nullable String configured) {
        return this.resolveClampedFloat(configured, DEFAULT_DOT_SCALE, MIN_DOT_SCALE, MAX_DOT_SCALE);
    }

    private double resolveMobDotsRange(@Nullable String configured, double fallback) {
        if (configured == null || configured.isBlank()) {
            return Math.max(0.0D, fallback);
        }
        String replaced = PlaceholderParser.replacePlaceholders(configured).trim();
        if (!replaced.isEmpty() && MathUtils.isDouble(replaced)) {
            try {
                double parsed = Double.parseDouble(replaced);
                if (!Double.isFinite(parsed)) {
                    return Math.max(0.0D, fallback);
                }
                return Math.max(0.0D, parsed);
            } catch (NumberFormatException ignored) {
            }
        }
        return Math.max(0.0D, fallback);
    }

    private float resolveClampedFloat(@Nullable String configured, float fallback, float min, float max) {
        if (configured == null || configured.isBlank()) {
            return fallback;
        }
        String replaced = PlaceholderParser.replacePlaceholders(configured).trim();
        if (!replaced.isEmpty() && MathUtils.isFloat(replaced)) {
            try {
                float parsed = Float.parseFloat(replaced);
                if (!Float.isFinite(parsed)) {
                    return fallback;
                }
                return Mth.clamp(parsed, min, max);
            } catch (NumberFormatException ignored) {
            }
        }
        return fallback;
    }

    @NotNull
    private List<ResolvedWaypoint> collectXaeroWaypoints(@NotNull CompassReading reading, @NotNull CompassLayout layout) {
        if (!this.xaeroWaypointsEnabled || !XaeroMinimapCompat.isLoaded()) {
            return Collections.emptyList();
        }
        float heading = reading.headingDegrees();
        List<ResolvedWaypoint> resolved;
        if (this.isEditor()) {
            // Fixed sample waypoints, so the waypoint style can be previewed in the editor
            resolved = new ArrayList<>(2);
            resolved.add(new ResolvedWaypoint(this.relativeToHeading(300.0F, heading), 240.0F, "B", this.applyOpacity(XAERO_WAYPOINT_PREVIEW_COLOR_FAR)));
            resolved.add(new ResolvedWaypoint(this.relativeToHeading(135.0F, heading), 85.0F, "A", this.applyOpacity(XAERO_WAYPOINT_PREVIEW_COLOR_NEAR)));
            resolved.removeIf(waypoint -> !this.isWithinFieldOfView(layout, waypoint.relativeDegrees()));
        } else {
            Player player = MC.player;
            if (player == null) {
                return Collections.emptyList();
            }
            List<XaeroWaypoint> waypoints = XaeroMinimapCompat.getWaypoints();
            if (waypoints.isEmpty()) {
                return Collections.emptyList();
            }
            resolved = new ArrayList<>(waypoints.size());
            for (XaeroWaypoint waypoint : waypoints) {
                MarkerOrientation orientation = this.computeOrientation(player, waypoint.x(), waypoint.z(), heading);
                if (!this.isWithinFieldOfView(layout, orientation.relativeDegrees())) {
                    continue;
                }
                resolved.add(new ResolvedWaypoint(orientation.relativeDegrees(), orientation.distanceMeters(), waypoint.symbol(), this.applyOpacity(waypoint.color())));
            }
        }
        // Near waypoints get drawn last, so they stay on top when waypoints overlap
        resolved.sort(XAERO_WAYPOINTS_FAR_TO_NEAR);
        return resolved;
    }

    private void drawXaeroWaypoints(@NotNull GuiGraphics graphics, @NotNull CompassLayout layout, @NotNull List<ResolvedWaypoint> waypoints, @NotNull ResolvedColors colors) {
        float size = this.computeXaeroWaypointSize(layout);
        float radius = size / 2.0F;
        int sizePixels = Math.max(2, Mth.ceil(size));
        float centerY = layout.y() + layout.height() / 2.0F + this.resolveClampedFloat(this.xaeroWaypointYOffset, DEFAULT_TICK_OFFSET, MIN_TICK_OFFSET, MAX_TICK_OFFSET);
        boolean drawSymbols = this.xaeroWaypointSymbolsEnabled;
        for (ResolvedWaypoint waypoint : waypoints) {
            DotBounds bounds = this.computeDotBounds(layout, this.computeScreenX(layout, waypoint.relativeDegrees()), centerY, radius, sizePixels);
            graphics.fill(bounds.left(), bounds.top(), bounds.left() + bounds.size(), bounds.top() + bounds.size(), waypoint.color());
            if (drawSymbols) {
                this.drawXaeroWaypointSymbol(graphics, bounds, waypoint);
            }
        }
        if (!this.xaeroWaypointLabelsEnabled) {
            return;
        }
        // Labels get drawn after all waypoints, so overlapping waypoints never cover a label
        float labelScale = this.computeBaseNumberScale(layout) * this.resolveClampedFloat(this.xaeroWaypointLabelScale, DEFAULT_TEXT_SCALE, MIN_TEXT_SCALE, MAX_TEXT_SCALE);
        float labelXOffset = this.resolveClampedFloat(this.xaeroWaypointLabelXOffset, DEFAULT_TICK_OFFSET, MIN_TICK_OFFSET, MAX_TICK_OFFSET);
        float labelYOffset = this.resolveClampedFloat(this.xaeroWaypointLabelYOffset, DEFAULT_TICK_OFFSET, MIN_TICK_OFFSET, MAX_TICK_OFFSET);
        int textColor = colors.degreeNumberTextColor();
        boolean outline = this.xaeroWaypointLabelOutlineEnabled;
        for (ResolvedWaypoint waypoint : waypoints) {
            String label = this.formatMarkerDistance(waypoint.distanceMeters());
            if (label.isEmpty()) {
                continue;
            }
            DotBounds bounds = this.computeDotBounds(layout, this.computeScreenX(layout, waypoint.relativeDegrees()), centerY, radius, sizePixels);
            float labelX = bounds.left() + bounds.size() / 2.0F + labelXOffset;
            float labelY = bounds.top() + bounds.size() + MARKER_LABEL_DOT_GAP + labelYOffset;
            this.drawMarkerLabel(graphics, label, labelX, labelY, labelScale, textColor, outline);
        }
    }

    private float computeXaeroWaypointSize(@NotNull CompassLayout layout) {
        // Bigger than marker dots by default, so the waypoint symbol fits in with the normal font size on a default-sized compass
        float baseSize = Mth.clamp(layout.height() * XAERO_WAYPOINT_BASE_SIZE_FACTOR, XAERO_WAYPOINT_BASE_SIZE_MIN, XAERO_WAYPOINT_BASE_SIZE_MAX);
        return Mth.clamp(baseSize * this.resolveDotScale(this.xaeroWaypointScale), MIN_SCALED_DOT_DIAMETER, MAX_SCALED_DOT_DIAMETER);
    }

    private void drawXaeroWaypointSymbol(@NotNull GuiGraphics graphics, @NotNull DotBounds bounds, @NotNull ResolvedWaypoint waypoint) {
        String symbol = waypoint.symbol();
        if (symbol.isEmpty()) {
            return;
        }
        Font font = MC.font;
        // The font adds 1px of spacing after the last character, which is not part of the visible glyphs
        int glyphWidth = font.width(symbol) - 1;
        if (glyphWidth <= 0) {
            return;
        }
        int padding = Math.max(1, Mth.floor(bounds.size() * XAERO_WAYPOINT_SYMBOL_PADDING_FACTOR));
        float available = bounds.size() - padding * 2.0F;
        if (available <= 0.0F) {
            return;
        }
        float scale = Math.min(available / XAERO_WAYPOINT_SYMBOL_GLYPH_HEIGHT, available / glyphWidth);
        // drawScaledCenteredString centers the whole text line, which has 1px of spacing on the right and 2px of empty rows
        // at the bottom, so the center gets shifted by these parts to center the visible glyphs in the waypoint
        float centerX = bounds.left() + bounds.size() / 2.0F + scale * 0.5F;
        float centerY = bounds.top() + bounds.size() / 2.0F + scale;
        this.drawScaledCenteredString(graphics, symbol, centerX, centerY, scale, this.applyOpacity(computeXaeroWaypointSymbolColor(waypoint.color())), false);
    }

    private static int computeXaeroWaypointSymbolColor(int waypointColor) {
        int red = (waypointColor >> 16) & 0xFF;
        int green = (waypointColor >> 8) & 0xFF;
        int blue = waypointColor & 0xFF;
        // Perceived brightness (ITU-R BT.601), so bright waypoint colors like yellow or white get a dark symbol that stays readable
        int brightness = (red * 299 + green * 587 + blue * 114) / 1000;
        return (brightness > XAERO_WAYPOINT_SYMBOL_DARK_TEXT_THRESHOLD) ? XAERO_WAYPOINT_SYMBOL_DARK_COLOR : XAERO_WAYPOINT_SYMBOL_LIGHT_COLOR;
    }

    public @NotNull List<MarkerData> getMarkers() {
        return MarkerStorage.getMarkers(this.getMarkerGroupKey());
    }

    public boolean addMarker(@NotNull MarkerData marker) {
        return MarkerStorage.addMarker(this.getMarkerGroupKey(), marker);
    }

    public boolean editMarker(@NotNull String markerName, @NotNull Consumer<MarkerData> editor) {
        return MarkerStorage.editMarker(this.getMarkerGroupKey(), markerName, editor);
    }

    public boolean removeMarker(@NotNull String markerName) {
        return MarkerStorage.removeMarker(this.getMarkerGroupKey(), markerName);
    }

    public void clearMarkers() {
        MarkerStorage.clearGroup(this.getMarkerGroupKey());
    }

    public @NotNull String getMarkerGroupKey() {
        return this.getInstanceIdentifier();
    }

    private CompassReading collectReading(float partialTick) {
        float degreeOffset = this.resolveDegreeOffset();
        if (this.isEditor()) {
            float simulated = (float) ((System.currentTimeMillis() % 12000L) / 12000.0D * 360.0D);
            return CompassReading.of(simulated, degreeOffset);
        }
        Player player = MC.player;
        if (player == null) {
            float fallback = (float) ((System.currentTimeMillis() % 8000L) / 8000.0D * 360.0D);
            return CompassReading.of(fallback, degreeOffset);
        }
        float yaw = player.getViewYRot(partialTick);
        float heading = normalizeYawToHeading(yaw);
        return CompassReading.of(heading, degreeOffset);
    }

    private float normalizeYawToHeading(float yaw) {
        float normalized = yaw % 360.0F;
        if (normalized < 0.0F) {
            normalized += 360.0F;
        }
        normalized = (normalized + 180.0F) % 360.0F;
        return normalized;
    }

    @Nullable
    private DeathPointerData collectDeathPointer() {
        if (!this.deathPointerEnabled) {
            return null;
        }
        if (this.isEditor()) {
            return new DeathPointerData(60.0F, 120.0F);
        }
        Player player = MC.player;
        if (player == null) {
            return null;
        }
        DeathPointStorage.StoredDeathPoint point = DeathPointStorage.get();
        if (point == null || !point.dimensionMatches(player.level)) {
            return null;
        }
        if (point.squaredDistanceTo(player.getX(), player.getY(), player.getZ()) <= 1.0E-3D) {
            return null;
        }
        double dx = point.getX() - player.getX();
        double dz = point.getZ() - player.getZ();
        double distanceSq = dx * dx + dz * dz;
        if (distanceSq < 1.0E-4D) {
            return null;
        }
        float distanceMeters = (float) Math.sqrt(distanceSq);
        double angleRad = Math.atan2(dx, -dz);
        float degrees = (float) (angleRad * (180.0D / Math.PI));
        return new DeathPointerData(degrees, distanceMeters);
    }

    @NotNull
    private MobDots collectMobDots(@NotNull CompassReading reading, @NotNull CompassLayout layout) {
        boolean hostilesEnabled = this.hostileDotsEnabled;
        boolean passiveEnabled = this.passiveDotsEnabled;
        if (!hostilesEnabled && !passiveEnabled) {
            return MobDots.EMPTY;
        }
        if (this.isEditor()) {
            return this.createEditorMobDots();
        }
        Player player = MC.player;
        if (player == null) {
            return MobDots.EMPTY;
        }
        double hostileRange = this.resolveMobDotsRange(this.hostileDotsRange, DEFAULT_HOSTILE_DOT_RANGE);
        double passiveRange = this.resolveMobDotsRange(this.passiveDotsRange, DEFAULT_PASSIVE_DOT_RANGE);
        double maxRange = Math.max(hostileRange, passiveRange);
        if (maxRange <= 0.0D) {
            return MobDots.EMPTY;
        }
        var level = player.level;
        if (level == null) {
            return MobDots.EMPTY;
        }
        List<MobDotData> hostileDots = hostilesEnabled ? new ArrayList<>() : Collections.emptyList();
        List<MobDotData> passiveDots = passiveEnabled ? new ArrayList<>() : Collections.emptyList();
        AABB bounds = player.getBoundingBox().inflate(maxRange, Math.min(64.0D, maxRange), maxRange);
        List<Mob> mobs = level.getEntitiesOfClass(Mob.class, bounds, this::shouldIncludeMob);
        for (Mob mob : mobs) {
            MobCategory category = mob.getType().getCategory();
            boolean isHostile = (category == MobCategory.MONSTER);
            if (isHostile) {
                if (!hostilesEnabled || hostileDots.size() >= MAX_MOB_DOTS_PER_TYPE) {
                    continue;
                }
                this.appendMobDot(hostileDots, mob, player, reading, layout, hostileRange);
            } else {
                if (!passiveEnabled || passiveDots.size() >= MAX_MOB_DOTS_PER_TYPE) {
                    continue;
                }
                this.appendMobDot(passiveDots, mob, player, reading, layout, passiveRange);
            }
            if ((!hostilesEnabled || hostileDots.size() >= MAX_MOB_DOTS_PER_TYPE)
                    && (!passiveEnabled || passiveDots.size() >= MAX_MOB_DOTS_PER_TYPE)) {
                break;
            }
        }
        boolean hasHostile = hostilesEnabled && !hostileDots.isEmpty();
        boolean hasPassive = passiveEnabled && !passiveDots.isEmpty();
        if (!hasHostile && !hasPassive) {
            return MobDots.EMPTY;
        }
        List<MobDotData> hostileOut = hasHostile ? List.copyOf(hostileDots) : Collections.emptyList();
        List<MobDotData> passiveOut = hasPassive ? List.copyOf(passiveDots) : Collections.emptyList();
        return new MobDots(hostileOut, passiveOut);
    }

    @NotNull
    private MobDots createEditorMobDots() {
        boolean hostilesEnabled = this.hostileDotsEnabled;
        boolean passiveEnabled = this.passiveDotsEnabled;
        if (!hostilesEnabled && !passiveEnabled) {
            return MobDots.EMPTY;
        }
        long now = System.currentTimeMillis();
        float cycleHostile = (float) ((now % 6000L) / 6000.0D * 360.0D) - 180.0F;
        float cyclePassive = (float) ((now % 5000L) / 5000.0D * 360.0D) - 180.0F;
        List<MobDotData> hostileDots = hostilesEnabled ? new ArrayList<>() : Collections.emptyList();
        List<MobDotData> passiveDots = passiveEnabled ? new ArrayList<>() : Collections.emptyList();
        Mob previewHostile = (this.hostileDotsShowHeads && hostilesEnabled) ? this.ensurePreviewMob(true) : null;
        Mob previewPassive = (this.passiveDotsShowHeads && passiveEnabled) ? this.ensurePreviewMob(false) : null;
        if (hostilesEnabled) {
            hostileDots.add(new MobDotData(Mth.wrapDegrees(cycleHostile - 60.0F), 0.2F, previewHostile));
            hostileDots.add(new MobDotData(Mth.wrapDegrees(cycleHostile + 10.0F), 0.55F, previewHostile));
            hostileDots.add(new MobDotData(Mth.wrapDegrees(cycleHostile + 85.0F), 0.85F, previewHostile));
        }
        if (passiveEnabled) {
            passiveDots.add(new MobDotData(Mth.wrapDegrees(cyclePassive - 140.0F), 0.35F, previewPassive));
            passiveDots.add(new MobDotData(Mth.wrapDegrees(cyclePassive - 20.0F), 0.65F, previewPassive));
            passiveDots.add(new MobDotData(Mth.wrapDegrees(cyclePassive + 120.0F), 0.9F, previewPassive));
        }
        List<MobDotData> hostileOut = hostilesEnabled ? List.copyOf(hostileDots) : Collections.emptyList();
        List<MobDotData> passiveOut = passiveEnabled ? List.copyOf(passiveDots) : Collections.emptyList();
        return new MobDots(hostileOut, passiveOut);
    }

    private List<ResolvedMarker> collectMarkers(@NotNull CompassReading reading, @NotNull CompassLayout layout) {
        if (!this.worldMarkersEnabled) {
            return Collections.emptyList();
        }
        List<MarkerData> markers = MarkerStorage.getMarkers(this.getMarkerGroupKey());
        if (markers.isEmpty()) {
            return Collections.emptyList();
        }
        Player player = MC.player;
        if (player == null) {
            return Collections.emptyList();
        }
        List<ResolvedMarker> resolved = new ArrayList<>(markers.size());
        float heading = reading.headingDegrees();
        for (MarkerData marker : markers) {
            MarkerOrientation orientation = this.computeMarkerOrientation(player, marker, heading);
            if (!this.isWithinFieldOfView(layout, orientation.relativeDegrees())) {
                continue;
            }
            ResourceSupplier<ITexture> dotTexture = SerializationHelper.INSTANCE.deserializeImageResourceSupplier(marker.getDotTexture());
            ResourceSupplier<ITexture> needleTexture = SerializationHelper.INSTANCE.deserializeImageResourceSupplier(marker.getNeedleTexture());
            int color = this.applyOpacity(this.parseColor(marker.getColor(), DEFAULT_NEEDLE_COLOR));
            resolved.add(new ResolvedMarker(marker.getName(), orientation.relativeDegrees(), marker.isShowAsNeedle(),
                    color, dotTexture, needleTexture, orientation.distanceMeters()));
        }
        return resolved;
    }

    private boolean shouldIncludeMob(@Nullable Mob mob) {
        return mob != null && mob.isAlive() && !mob.isRemoved() && !mob.isSpectator();
    }

    @Nullable
    private Mob ensurePreviewMob(boolean hostile) {
        Mob cached = hostile ? this.previewHostileMob : this.previewPassiveMob;
        if (cached != null) {
            if (cached.isRemoved() || cached.level != MC.level) {
                cached = null;
            }
        }
        if (cached != null) {
            return cached;
        }
        if (MC.level == null) {
            return null;
        }
        EntityType<? extends Mob> type = hostile ? EntityType.ZOMBIE : EntityType.COW;
        Mob created = type.create(MC.level);
        if (created == null) {
            return null;
        }
        created.setNoGravity(true);
        created.setNoAi(true);
        if (hostile) {
            this.previewHostileMob = created;
        } else {
            this.previewPassiveMob = created;
        }
        return created;
    }

    private void appendMobDot(@NotNull List<MobDotData> dots, @NotNull Mob mob, @NotNull Player player, @NotNull CompassReading reading, @NotNull CompassLayout layout, double maxRange) {
        if (maxRange <= 0.0D) {
            return;
        }
        double dx = mob.getX() - player.getX();
        double dz = mob.getZ() - player.getZ();
        double distanceSq = dx * dx + dz * dz;
        if (distanceSq <= 1.0E-3D) {
            return;
        }
        double distance = Math.sqrt(distanceSq);
        if (distance > maxRange) {
            return;
        }
        float signed = (float) (Math.atan2(dx, -dz) * (180.0D / Math.PI));
        float absolute = normalizeUnsignedDegrees(signed);
        float relative = this.relativeToHeading(absolute, reading.headingDegrees());
        // Mobs outside the field of view would only use up the dot limit without ever getting drawn
        if (!this.isWithinFieldOfView(layout, relative)) {
            return;
        }
        float ratio = (float) Mth.clamp(distance / maxRange, 0.0D, 1.0D);
        dots.add(new MobDotData(relative, ratio, mob));
    }

    private MarkerOrientation computeMarkerOrientation(@NotNull Player player, @NotNull MarkerData marker, float headingDegrees) {
        return this.computeOrientation(player, marker.getResolvedMarkerPosX(), marker.getResolvedMarkerPosZ(), headingDegrees);
    }

    private MarkerOrientation computeOrientation(@NotNull Player player, double targetX, double targetZ, float headingDegrees) {
        double dx = targetX - player.getX();
        double dz = targetZ - player.getZ();
        double distanceSq = dx * dx + dz * dz;
        float distanceMeters = (distanceSq <= 1.0E-6D) ? 0.0F : (float) Math.sqrt(distanceSq);
        float relative = 0.0F;
        if (distanceSq > 1.0E-8D) {
            float signed = (float) (Math.atan2(dx, -dz) * (180.0D / Math.PI));
            float absolute = normalizeUnsignedDegrees(signed);
            relative = this.relativeToHeading(absolute, headingDegrees);
        }
        return new MarkerOrientation(relative, distanceMeters);
    }

    private static float toSigned(float headingDegrees) {
        return (headingDegrees > 180.0F) ? (headingDegrees - 360.0F) : headingDegrees;
    }

    private static int toAbsoluteDegrees(int signedDegrees) {
        int wrapped = signedDegrees % 360;
        if (wrapped < 0) {
            wrapped += 360;
        }
        return wrapped;
    }

    private static float normalizeUnsignedDegrees(float signedDegrees) {
        float wrapped = signedDegrees % 360.0F;
        if (wrapped < 0.0F) {
            wrapped += 360.0F;
        }
        return wrapped;
    }

    private float relativeToHeading(float targetDegrees, float headingDegrees) {
        return Mth.wrapDegrees(targetDegrees - headingDegrees);
    }

    private CompassLayout computeLayout(@NotNull Font font, int x, int y, int width, int height) {
        int barHeight = Math.max(2, Mth.floor(height * 0.2F));
        int barTop = y + (height - barHeight) / 2;
        int barCenter = barTop + barHeight / 2;
        int majorHalf = Math.min(Math.max(barHeight / 2 + 2, Mth.floor(height * 0.3F)), height / 2);
        int minorHalf = Math.min(Math.max(1, Mth.floor(height * 0.18F)), height / 2);
        float baseScale = Mth.clamp(height / 60.0F, 0.55F, 3.0F);
        float cardinalScale = baseScale * this.resolveCardinalTextScaleMultiplier();
        float numberScale = Math.max(0.4F, baseScale * 0.8F) * this.resolveDegreeTextScaleMultiplier();
        float cardinalHalfHeight = font.lineHeight * cardinalScale / 2.0F;
        float numberHalfHeight = font.lineHeight * numberScale / 2.0F;
        float cardinalCenterY = Mth.clamp(y + height * 0.28F, y + cardinalHalfHeight, y + height - cardinalHalfHeight);
        float numberCenterY = Mth.clamp(y + height * 0.78F, y + numberHalfHeight, y + height - numberHalfHeight);
        CompassProjection projection = new CompassProjection(x, width, this.resolveFieldOfView(), this.resolveCurvature());
        return new CompassLayout(x, y, width, height, barTop, barHeight, barCenter, majorHalf, minorHalf, cardinalCenterY, numberCenterY, cardinalScale, numberScale, projection);
    }

    private record CompassLayout(int x, int y, int width, int height, int barTop, int barHeight, int barCenterY,
                                 int majorTickHalfHeight, int minorTickHalfHeight, float cardinalCenterY,
                                 float degreeNumberCenterY, float cardinalScale, float degreeNumberScale, @NotNull CompassProjection projection) {
    }

    private record ResolvedColors(int backgroundColor, int barColor, int cardinalTickColor, int degreeTickColor,
                                  int minorTickColor, int cardinalTextColor, int degreeNumberTextColor, int needleColor,
                                  int deathNeedleColor, int hostileDotColor, int passiveDotColor) {
    }

    /**
     * @param headingDegrees The direction shown at the center of the compass, which is the heading of the player turned by the degree offset.
     * @param facingRelativeDegrees The direction the player is facing, relative to the center of the compass.
     */
    private record CompassReading(float headingDegrees, float facingRelativeDegrees) {

        private static CompassReading of(float playerHeadingDegrees, float degreeOffset) {
            return new CompassReading(CompassProjection.offsetHeading(playerHeadingDegrees, degreeOffset), -degreeOffset);
        }

    }

    private record DeathPointerData(float signedDegrees, float distanceMeters) {
    }

    private record MobDots(@NotNull List<MobDotData> hostileDots, @NotNull List<MobDotData> passiveDots) {

        private static final MobDots EMPTY = new MobDots(Collections.emptyList(), Collections.emptyList());

        private boolean hasAny() {
            return !this.hostileDots.isEmpty() || !this.passiveDots.isEmpty();
        }
    }

    private record MobDotData(float relativeDegrees, float distanceRatio, @Nullable Mob mob) {
    }

    private record ResolvedMarker(@NotNull String name, float relativeDegrees, boolean showAsNeedle, int color,
                                  @Nullable ResourceSupplier<ITexture> dotTexture,
                                  @Nullable ResourceSupplier<ITexture> needleTexture,
                                  float distanceMeters) {
    }

    private record MarkerOrientation(float relativeDegrees, float distanceMeters) {
    }

    private record DotBounds(int left, int top, int size) {
    }

    private record ResolvedWaypoint(float relativeDegrees, float distanceMeters, @NotNull String symbol, int color) {
    }

    private record TextureHandle(ResourceLocation location, int width, int height, @NotNull AspectRatio aspectRatio) {
    }

    private void drawDeathNeedleStrips(@NotNull GuiGraphics graphics, @NotNull CompassLayout layout, float centerX, int color, float offsetY) {
        int needleWidth = Math.max(1, Mth.floor(layout.width() * 0.006F));
        int half = Math.max(0, needleWidth / 2);
        // Also draws the same direction one turn to the left and right, so a full-circle compass shows it on both edges while it crosses one
        for (int extraTurns = -1; extraTurns <= 1; extraTurns++) {
            this.drawNeedleStrip(graphics, layout, layout.projection().wrapScreenX(centerX, extraTurns), needleWidth, half, color, offsetY);
        }
    }

    private void drawNeedleStrip(@NotNull GuiGraphics graphics, @NotNull CompassLayout layout, float centerX, int width, int halfWidth, int color, float offsetY) {
        int xi = Mth.floor(centerX) - halfWidth;
        int pixelOffset = Mth.floor(offsetY);
        int top = layout.y() + pixelOffset;
        graphics.fill(xi, top, xi + width, top + layout.height(), color);
    }

    private float adjustDeathPointerRelative(float relative) {
        if (!this.hasLastDeathPointerRelative) {
            this.hasLastDeathPointerRelative = true;
            this.lastDeathPointerRelative = relative;
            return relative;
        }
        float adjusted = relative;
        while (adjusted - this.lastDeathPointerRelative > 180.0F) {
            adjusted -= 360.0F;
        }
        while (adjusted - this.lastDeathPointerRelative < -180.0F) {
            adjusted += 360.0F;
        }
        this.lastDeathPointerRelative = adjusted;
        return adjusted;
    }

}
