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
import de.keksuccino.spiffyhud.compat.xaerominimap.XaeroWaypointBox;
import de.keksuccino.spiffyhud.customization.elements.minimap.MinimapDesign;
import de.keksuccino.spiffyhud.customization.elements.minimap.MinimapIconAtlas;
import de.keksuccino.spiffyhud.customization.elements.minimap.MinimapShape;
import de.keksuccino.spiffyhud.customization.elements.minimap.MinimapTextures;
import de.keksuccino.spiffyhud.customization.marker.MarkerData;
import de.keksuccino.spiffyhud.customization.marker.MarkerStorage;
import de.keksuccino.spiffyhud.util.death.DeathPointStorage;
import de.keksuccino.spiffyhud.util.rendering.FlatMobRenderUtils;
import de.keksuccino.spiffyhud.util.rendering.SpiffyRenderUtils;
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
import java.util.Locale;
import java.util.function.Consumer;

public class CompassElement extends AbstractElement {

    private static final Minecraft MC = Minecraft.getInstance();

    /** The color of world markers that got no valid color of their own. */
    private static final int DEFAULT_MARKER_COLOR = 0xFFFF4545;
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
    private static final int DEGREE_NUMBER_COUNT = 12;
    private static final float DEGREE_NUMBER_MIN_GAP = 2.0F;
    private static final String[] CARDINAL_LETTERS = {"N", "E", "S", "W"};
    private static final float[] CARDINAL_ANGLES = {0.0F, 90.0F, 180.0F, 270.0F};
    private static final float MIN_TICK_LINE_LENGTH = 0.0F;
    private static final float MAX_TICK_LINE_LENGTH = 100.0F;
    /** Text of the single row layout has its normal size when its row is this high, and grows and shrinks with it. */
    private static final float SINGLE_ROW_TEXT_ROOM = 11.0F;
    /** The space between the row of text of the single row layout and tick lines at an edge. */
    private static final int SINGLE_ROW_TEXT_GAP = 1;
    /** The height at which the icons of designs with art have their normal size. Taller compasses get bigger icons. */
    private static final float ART_ICON_REFERENCE_HEIGHT = 60.0F;

    public static final String DEFAULT_FIELD_OF_VIEW_STRING = "360";
    public static final String DEFAULT_DEGREE_OFFSET_STRING = "0";
    public static final String DEFAULT_CURVATURE_STRING = "0";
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
    private static final int XAERO_WAYPOINT_PREVIEW_COLOR_NEAR = 0xFF55FF55;
    private static final int XAERO_WAYPOINT_PREVIEW_COLOR_FAR = 0xFFFFAA00;
    private static final Comparator<ResolvedWaypoint> XAERO_WAYPOINTS_FAR_TO_NEAR = Comparator.comparingDouble(ResolvedWaypoint::distanceMeters).reversed();
    private static final Comparator<PlateLabel> PLATE_LABELS_LEFT_TO_RIGHT = Comparator.comparingDouble(PlateLabel::centerX);
    /** The space between distance labels on plates that sit next to or below each other. */
    private static final float PLATE_LABEL_SPACING = 1.0F;
    private static final float DEFAULT_FIELD_OF_VIEW = Float.parseFloat(DEFAULT_FIELD_OF_VIEW_STRING);
    private static final float DEFAULT_DEGREE_OFFSET = Float.parseFloat(DEFAULT_DEGREE_OFFSET_STRING);
    private static final float DEFAULT_CURVATURE = Float.parseFloat(DEFAULT_CURVATURE_STRING);

    @NotNull public String fieldOfView = DEFAULT_FIELD_OF_VIEW_STRING;
    @NotNull public String degreeOffset = DEFAULT_DEGREE_OFFSET_STRING;
    @NotNull public String curvature = DEFAULT_CURVATURE_STRING;
    /** The design that got applied last. Decides how the compass gets drawn, while the colors are settings of their own. */
    @NotNull public CompassDesign design = CompassDesign.DEFAULT;
    @NotNull public String backgroundColor = CompassDesign.DEFAULT.palette.background();
    @NotNull public String frameColor = CompassDesign.DEFAULT.palette.frame();
    @NotNull public String frameOutlineColor = CompassDesign.DEFAULT.palette.frameOutline();
    @NotNull public String frameDetailColor = CompassDesign.DEFAULT.palette.frameDetail();
    @NotNull public String barColor = CompassDesign.DEFAULT.palette.bar();
    @Nullable public ResourceSupplier<ITexture> barTexture;
    @NotNull public String cardinalTickColor = CompassDesign.DEFAULT.palette.cardinalTicks();
    @Nullable public ResourceSupplier<ITexture> cardinalTickTexture;
    @NotNull public String degreeTickColor = CompassDesign.DEFAULT.palette.degreeTicks();
    @Nullable public ResourceSupplier<ITexture> degreeTickTexture;
    @NotNull public String minorTickColor = CompassDesign.DEFAULT.palette.minorTicks();
    @Nullable public ResourceSupplier<ITexture> minorTickTexture;
    @NotNull public String cardinalTextColor = CompassDesign.DEFAULT.palette.cardinalText();
    @NotNull public String northTextColor = CompassDesign.DEFAULT.palette.northText();
    @NotNull public String numberTextColor = CompassDesign.DEFAULT.palette.degreeText();
    @NotNull public String needleColor = CompassDesign.DEFAULT.palette.needle();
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
    public boolean cardinalOutlineEnabled = CompassDesign.DEFAULT.options.outlinedText();
    public boolean degreeOutlineEnabled = CompassDesign.DEFAULT.options.outlinedText();
    public boolean deathPointerEnabled = true;
    public boolean worldMarkersEnabled = true;
    public boolean markerLabelsEnabled = true;
    public boolean markerLabelOutlineEnabled = CompassDesign.DEFAULT.options.outlinedText();
    public boolean deathPointerLabelEnabled = true;
    public boolean deathPointerLabelOutlineEnabled = CompassDesign.DEFAULT.options.outlinedText();
    @NotNull public String deathPointerColor = CompassDesign.DEFAULT.palette.deathPointer();
    public boolean hostileDotsEnabled = true;
    public boolean passiveDotsEnabled = true;
    @NotNull public String hostileDotsColor = CompassDesign.DEFAULT.palette.hostileDots();
    @NotNull public String passiveDotsColor = CompassDesign.DEFAULT.palette.passiveDots();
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
    public boolean xaeroWaypointLabelOutlineEnabled = CompassDesign.DEFAULT.options.outlinedText();
    @NotNull public TextLayout textLayout = CompassDesign.DEFAULT.options.textLayout();
    @NotNull public TickLinePosition tickLinePosition = CompassDesign.DEFAULT.options.tickLinePosition();
    @NotNull public String tickLineLength = CompassDesign.DEFAULT.options.tickLineLength();
    public boolean shadowsEnabled = CompassDesign.DEFAULT.options.shadows();
    public boolean pixelPerfectText = CompassDesign.DEFAULT.options.pixelPerfectText();
    public boolean labelPlatesEnabled = CompassDesign.DEFAULT.options.labelPlates();
    @NotNull public NeedleStyle needleStyle = CompassDesign.DEFAULT.options.needleStyle();
    @NotNull public String xaeroWaypointLabelScale = DEFAULT_TEXT_SCALE_STRING;
    @NotNull public String xaeroWaypointLabelXOffset = DEFAULT_TEXT_OFFSET_STRING;
    @NotNull public String xaeroWaypointLabelYOffset = DEFAULT_TEXT_OFFSET_STRING;
    private boolean hasLastDeathPointerRelative = false;
    private float lastDeathPointerRelative = 0.0F;
    @Nullable private Mob previewHostileMob;
    @Nullable private Mob previewPassiveMob;
    @Nullable private MobDots cachedMobDots;
    private long lastMobDotsCacheTime = -1L;
    /** The distance labels on plates of the current frame. They get drawn together at the end, so they never cover each other. */
    private final List<PlateLabel> plateLabels = new ArrayList<>();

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
        this.plateLabels.clear();

        wrapDepthTestLocked(false, () -> {
            if (this.backgroundEnabled) {
                this.drawBackground(graphics, layout, colors.backgroundColor());
            }
            // The frame of designs with art covers the edges of the scale, so the scale stays inside of it
            MinimapTextures.FrameTexture frame = layout.frame();
            if (frame != null) {
                graphics.enableScissor(layout.x(), layout.y(), layout.x() + layout.width(), layout.y() + layout.height());
            }
            try {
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
            } finally {
                if (frame != null) {
                    graphics.disableScissor();
                }
            }
            if (frame != null) {
                CompassArt.drawPanelFrame(graphics, frame, layout.outerX(), layout.outerY(), colors.frameColor(), colors.frameOutlineColor(), colors.frameDetailColor(), colors.white());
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
                this.drawMarkerDots(graphics, layout, colors, resolvedMarkers);
                this.drawMarkerNeedles(graphics, layout, colors, resolvedMarkers);
                if (this.markerLabelsEnabled) {
                    this.drawMarkerLabels(graphics, layout, resolvedMarkers, colors);
                }
            }
            if (!xaeroWaypoints.isEmpty()) {
                this.drawXaeroWaypoints(graphics, layout, xaeroWaypoints, colors);
            }
            this.drawDeathNeedle(graphics, layout, reading, deathPointer, colors);
            if (!this.plateLabels.isEmpty()) {
                this.drawPlateLabels(graphics, layout, colors);
            }
            RenderingUtils.resetShaderColor(graphics);
        });

    }

    /**
     * Gives the compass the look of a design: its colors and its {@link CompassDesign.Options}.
     */
    public void applyDesign(@NotNull CompassDesign design) {
        CompassDesign.Palette palette = design.palette;
        this.design = design;
        this.backgroundColor = palette.background();
        this.frameColor = palette.frame();
        this.frameOutlineColor = palette.frameOutline();
        this.frameDetailColor = palette.frameDetail();
        this.barColor = palette.bar();
        this.cardinalTickColor = palette.cardinalTicks();
        this.degreeTickColor = palette.degreeTicks();
        this.minorTickColor = palette.minorTicks();
        this.cardinalTextColor = palette.cardinalText();
        this.northTextColor = palette.northText();
        this.numberTextColor = palette.degreeText();
        this.needleColor = palette.needle();
        this.deathPointerColor = palette.deathPointer();
        this.hostileDotsColor = palette.hostileDots();
        this.passiveDotsColor = palette.passiveDots();
        CompassDesign.Options options = design.options;
        this.textLayout = options.textLayout();
        this.tickLinePosition = options.tickLinePosition();
        this.tickLineLength = options.tickLineLength();
        this.shadowsEnabled = options.shadows();
        this.pixelPerfectText = options.pixelPerfectText();
        this.labelPlatesEnabled = options.labelPlates();
        this.needleStyle = options.needleStyle();
        this.cardinalOutlineEnabled = options.outlinedText();
        this.degreeOutlineEnabled = options.outlinedText();
        this.markerLabelOutlineEnabled = options.outlinedText();
        this.deathPointerLabelOutlineEnabled = options.outlinedText();
        this.xaeroWaypointLabelOutlineEnabled = options.outlinedText();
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
        MinimapTextures.FrameTexture frame = layout.frame();
        if (frame != null) {
            CompassArt.drawPanelBackground(graphics, frame, layout.outerX(), layout.outerY(), color);
            return;
        }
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
                    this.drawTick(graphics, layout, relative, layout.majorTickTop(), layout.majorTickBottom(), colors.cardinalTickColor(), this.cardinalTickTexture, cardinalTickOffset);
                } else {
                    if (!drawDegree) {
                        continue;
                    }
                    this.drawTick(graphics, layout, relative, layout.majorTickTop(), layout.majorTickBottom(), colors.degreeTickColor(), this.degreeTickTexture, degreeTickOffset);
                }
            } else {
                if (!drawMinor) {
                    continue;
                }
                this.drawTick(graphics, layout, relative, layout.minorTickTop(), layout.minorTickBottom(), colors.minorTickColor(), this.minorTickTexture, minorTickOffset);
            }
        }
    }

    private void drawTick(@NotNull GuiGraphics graphics, @NotNull CompassLayout layout, float relativeDegrees, int top, int bottom, int color, @Nullable ResourceSupplier<ITexture> texture, float offsetY) {
        float x = this.computeScreenX(layout, relativeDegrees);
        if (this.drawTickTexture(graphics, layout, x, texture, offsetY)) {
            return;
        }
        int xi = Mth.clamp(Mth.floor(x), layout.x(), layout.x() + layout.width() - 1);
        int offset = Mth.floor(offsetY);
        CompassArt.drawLine(graphics, xi, top + offset, bottom + offset, color, this.shadowsEnabled);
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
        float offset = this.resolveCardinalTextYOffset();
        for (int i = 0; i < CARDINAL_LETTERS.length; i++) {
            this.drawCardinal(graphics, layout, CARDINAL_ANGLES[i], CARDINAL_LETTERS[i], (i == 0) ? colors.northTextColor() : colors.cardinalTextColor(), reading, offset);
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
        // Numbers sit on every multiple of 30 degrees and get drawn from the center outward, so when numbers would overlap, the ones closer
        // to the center stay. That happens with curvature, which squeezes them together toward the edges, and in a single row,
        // where they also share their row with the letters.
        boolean singleRow = (this.textLayout == TextLayout.SINGLE_ROW);
        float[] taken = (singleRow || layout.projection().isCurved()) ? new float[(CARDINAL_LETTERS.length + DEGREE_NUMBER_COUNT) * 2] : null;
        int takenCount = singleRow ? this.addCardinalLetterEdges(layout, heading, taken) : 0;
        float right = Mth.positiveModulo(-heading, DEGREE_NUMBER_STEP);
        float left = right - DEGREE_NUMBER_STEP;
        while ((right < 180.0F) || (left >= -180.0F)) {
            boolean rightIsCloser = (right < 180.0F) && ((left < -180.0F) || (right <= -left));
            float relative = rightIsCloser ? right : left;
            if (rightIsCloser) {
                right += DEGREE_NUMBER_STEP;
            } else {
                left -= DEGREE_NUMBER_STEP;
            }
            takenCount = this.drawDegreeNumber(graphics, layout, colors, heading, relative, offset, taken, takenCount);
        }
    }

    /**
     * Adds the left and right edge of every cardinal letter in view to the given edges, if the letters are on.
     * @return The new number of edges.
     */
    private int addCardinalLetterEdges(@NotNull CompassLayout layout, float headingDegrees, float @NotNull [] edges) {
        int count = 0;
        if (!this.cardinalTextEnabled) {
            return count;
        }
        for (int i = 0; i < CARDINAL_LETTERS.length; i++) {
            float relative = this.relativeToHeading(CARDINAL_ANGLES[i], headingDegrees);
            if (!this.isWithinFieldOfView(layout, relative)) {
                continue;
            }
            float centerX = this.computeScreenX(layout, relative);
            float halfWidth = (MC.font.width(CARDINAL_LETTERS[i]) * layout.cardinalScale()) / 2.0F;
            edges[count++] = centerX - halfWidth;
            edges[count++] = centerX + halfWidth;
        }
        return count;
    }

    /**
     * Draws the degree number at the given angle, unless it's a cardinal direction, out of view, or would overlap something that's already in its row.
     * @param taken The left and right edges of what's already in the row, two numbers each, or null if numbers may overlap.
     * @return The new number of taken edges.
     */
    private int drawDegreeNumber(@NotNull GuiGraphics graphics, @NotNull CompassLayout layout, @NotNull ResolvedColors colors, float headingDegrees, float relativeDegrees, float offsetY, float @Nullable [] taken, int takenCount) {
        int absolute = Math.round(normalizeUnsignedDegrees(headingDegrees + relativeDegrees)) % 360;
        if (((absolute % 90) == 0) || !this.isWithinFieldOfView(layout, relativeDegrees)) {
            return takenCount;
        }
        String label = Integer.toString(absolute);
        float centerX = this.computeScreenX(layout, relativeDegrees);
        float halfWidth = (MC.font.width(label) * layout.degreeNumberScale()) / 2.0F;
        if (taken != null) {
            for (int i = 0; i < takenCount; i += 2) {
                if (((centerX + halfWidth + DEGREE_NUMBER_MIN_GAP) > taken[i]) && ((centerX - halfWidth - DEGREE_NUMBER_MIN_GAP) < taken[i + 1])) {
                    return takenCount;
                }
            }
            taken[takenCount++] = centerX - halfWidth;
            taken[takenCount++] = centerX + halfWidth;
        }
        this.drawScaledCenteredString(graphics, label, centerX, layout.degreeNumberCenterY() + offsetY, layout.degreeNumberScale(), colors.degreeNumberTextColor(), this.degreeOutlineEnabled);
        return takenCount;
    }

    private void drawMobDots(@NotNull GuiGraphics graphics, @NotNull CompassLayout layout, @NotNull ResolvedColors colors, @NotNull MobDots dots) {
        if (!dots.hasAny()) {
            return;
        }
        float minY = layout.y();
        float maxY = layout.y() + layout.height();
        float markerCenter = layout.y() + layout.height() / 2.0F;
        float baseDiameter = this.computeBaseDotDiameter(layout);
        float hostileScale = this.resolveHostileDotScale();
        float passiveScale = this.resolvePassiveDotScale();
        float hostileRadius = this.computeScaledRadius(baseDiameter, hostileScale);
        float passiveRadius = this.computeScaledRadius(baseDiameter, passiveScale);
        float hostileOffset = this.resolveHostileDotsYOffset();
        float passiveOffset = this.resolvePassiveDotsYOffset();
        boolean drawHostileHeads = this.hostileDotsShowHeads;
        boolean moveWithDistance = this.mobDotsMoveUpDown;
        if (!dots.hostileDots().isEmpty()) {
            for (MobDotData data : dots.hostileDots()) {
                float animatedCenter = moveWithDistance ? this.computeDotCenterY(minY, maxY, data.distanceRatio()) : markerCenter;
                float centerY = animatedCenter + hostileOffset;
                this.drawMobDot(graphics, layout, colors, data, centerY, hostileRadius, hostileScale, drawHostileHeads, colors.hostileDotColor(), this.hostileDotTexture);
            }
        }
        boolean drawPassiveHeads = this.passiveDotsShowHeads;
        if (!dots.passiveDots().isEmpty()) {
            for (MobDotData data : dots.passiveDots()) {
                float animatedCenter = moveWithDistance ? this.computeDotCenterY(minY, maxY, data.distanceRatio()) : markerCenter;
                float centerY = animatedCenter + passiveOffset;
                this.drawMobDot(graphics, layout, colors, data, centerY, passiveRadius, passiveScale, drawPassiveHeads, colors.passiveDotColor(), this.passiveDotTexture);
            }
        }
    }

    private float computeDotCenterY(float minY, float maxY, float ratio) {
        float clampedRatio = Mth.clamp(ratio, 0.0F, 1.0F);
        return Mth.clamp(Mth.lerp(clampedRatio, minY, maxY), minY, maxY);
    }

    private float computeBaseDotDiameter(@NotNull CompassLayout layout) {
        return this.computeBaseIconDiameter(layout, MinimapIconAtlas.Icon.DOT);
    }

    /**
     * Designs with art draw their dots and markers as icons, which have the size of their art at the normal icon scale.
     * Other designs size them by the height of the compass.
     */
    private float computeBaseIconDiameter(@NotNull CompassLayout layout, @NotNull MinimapIconAtlas.Icon icon) {
        MinimapTextures.IconTexture icons = layout.icons();
        if (icons != null) {
            return icons.atlas().getIconWidth(icon) * layout.iconScale();
        }
        return Mth.clamp(layout.height() * 0.12F, BASE_DOT_DIAMETER_MIN, BASE_DOT_DIAMETER_MAX);
    }

    /**
     * The scale of an icon of a design with art, for an icon that has its own scale setting.
     */
    private float computeArtIconScale(@NotNull CompassLayout layout, float scaleSetting) {
        return SpiffyRenderUtils.snapScaleToPixels(layout.iconScale() * scaleSetting);
    }

    private float computeScaledRadius(float baseDiameter, float scaleMultiplier) {
        float scaledDiameter = Mth.clamp(baseDiameter * scaleMultiplier, MIN_SCALED_DOT_DIAMETER, MAX_SCALED_DOT_DIAMETER);
        return Math.max(1.0F, scaledDiameter / 2.0F);
    }

    private void drawMobDot(@NotNull GuiGraphics graphics, @NotNull CompassLayout layout, @NotNull ResolvedColors colors, @NotNull MobDotData data, float centerY, float radius, float scaleSetting, boolean drawHead, int color, @Nullable ResourceSupplier<ITexture> texture) {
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
        if (this.drawArtIcon(graphics, layout, colors, bounds, MinimapIconAtlas.Icon.DOT, scaleSetting, color)) {
            return;
        }
        graphics.fill(bounds.left(), bounds.top(), bounds.left() + bounds.size(), bounds.top() + bounds.size(), color);
    }

    /**
     * Draws the icon of a design with art in the middle of the given bounds.
     * @return False if the design has no art, so nothing got drawn.
     */
    private boolean drawArtIcon(@NotNull GuiGraphics graphics, @NotNull CompassLayout layout, @NotNull ResolvedColors colors, @NotNull DotBounds bounds, @NotNull MinimapIconAtlas.Icon icon, float scaleSetting, int color) {
        MinimapTextures.IconTexture icons = layout.icons();
        if (icons == null) {
            return false;
        }
        float centerX = bounds.left() + bounds.size() / 2.0F;
        float centerY = bounds.top() + bounds.size() / 2.0F;
        CompassArt.drawIcon(graphics, icons, icon, centerX, centerY, this.computeArtIconScale(layout, scaleSetting), color, colors.frameOutlineColor(), colors.white());
        return true;
    }

    private void drawMarkerDots(@NotNull GuiGraphics graphics, @NotNull CompassLayout layout, @NotNull ResolvedColors colors, @NotNull List<ResolvedMarker> markers) {
        float baseDiameter = this.computeBaseIconDiameter(layout, MinimapIconAtlas.Icon.MARKER);
        float radius = this.computeScaledRadius(baseDiameter, this.resolveMarkerDotScale());
        float centerY = layout.y() + layout.height() / 2.0F + this.resolveMarkerDotYOffset();
        for (ResolvedMarker marker : markers) {
            if (marker.showAsNeedle()) {
                continue;
            }
            this.drawMarkerDot(graphics, layout, colors, marker, centerY, radius);
        }
    }

    private void drawMarkerDot(@NotNull GuiGraphics graphics, @NotNull CompassLayout layout, @NotNull ResolvedColors colors, @NotNull ResolvedMarker marker, float centerY, float radius) {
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
        if (this.drawArtIcon(graphics, layout, colors, bounds, MinimapIconAtlas.Icon.MARKER, this.resolveMarkerDotScale(), marker.color())) {
            return;
        }
        graphics.fill(bounds.left(), bounds.top(), bounds.left() + bounds.size(), bounds.top() + bounds.size(), marker.color());
    }

    private void drawMarkerNeedles(@NotNull GuiGraphics graphics, @NotNull CompassLayout layout, @NotNull ResolvedColors colors, @NotNull List<ResolvedMarker> markers) {
        float offset = this.resolveMarkerNeedleYOffset();
        for (ResolvedMarker marker : markers) {
            if (!marker.showAsNeedle()) {
                continue;
            }
            this.drawMarkerNeedle(graphics, layout, colors, marker, offset);
        }
    }

    private void drawMarkerNeedle(@NotNull GuiGraphics graphics, @NotNull CompassLayout layout, @NotNull ResolvedColors colors, @NotNull ResolvedMarker marker, float offsetY) {
        float centerX = this.computeScreenX(layout, marker.relativeDegrees());
        ResourceSupplier<ITexture> texture = marker.needleTexture();
        if (texture == null) {
            texture = marker.dotTexture();
        }
        float centerY = layout.y() + layout.height() / 2.0F + offsetY;
        if (texture != null && this.drawNeedleTexture(graphics, layout, centerX, centerY, texture, true, false)) {
            return;
        }
        if (this.drawNeedlePointers(graphics, layout, colors, centerX, offsetY, marker.color())) {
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
        if (this.labelPlatesEnabled) {
            this.addPlateMarkerLabels(layout, markers);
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

    /**
     * Labels on plates show the distances of all markers below the compass, where they don't cover the scale.
     */
    private void addPlateMarkerLabels(@NotNull CompassLayout layout, @NotNull List<ResolvedMarker> markers) {
        float scaleMultiplier = this.resolveMarkerLabelScaleMultiplier();
        for (ResolvedMarker marker : markers) {
            String label = this.formatMarkerDistance(marker.distanceMeters());
            if (label.isEmpty()) {
                continue;
            }
            boolean showAsNeedle = marker.showAsNeedle();
            float centerX = this.computeScreenX(layout, marker.relativeDegrees()) + (showAsNeedle ? this.resolveMarkerNeedleLabelXOffset() : this.resolveMarkerDotLabelXOffset());
            float offsetY = showAsNeedle ? this.resolveMarkerNeedleLabelYOffset() : this.resolveMarkerDotLabelYOffset();
            this.addPlateLabel(layout, label, centerX, offsetY, scaleMultiplier, this.markerLabelOutlineEnabled);
        }
    }

    /**
     * Adds a distance label on a plate, which gets drawn below the compass by {@link #drawPlateLabels(GuiGraphics, CompassLayout, ResolvedColors)}.
     */
    private void addPlateLabel(@NotNull CompassLayout layout, @NotNull String text, float centerX, float offsetY, float scaleMultiplier, boolean outline) {
        // Labels are at least as big as the normal font, like other text of the HUD, so distances stay easy to read
        float scale = SpiffyRenderUtils.snapScaleToPixels(Math.max(1.0F, this.computeBaseNumberScale(layout)) * scaleMultiplier);
        this.plateLabels.add(new PlateLabel(text, centerX, offsetY, scale, outline));
    }

    /**
     * Draws the distance labels on plates in rows below the compass. A label that would cover a label to its left goes to the next row,
     * so labels of things in the same direction stay readable.
     */
    private void drawPlateLabels(@NotNull GuiGraphics graphics, @NotNull CompassLayout layout, @NotNull ResolvedColors colors) {
        Font font = MC.font;
        boolean shadow = this.shadowsEnabled;
        this.plateLabels.sort(PLATE_LABELS_LEFT_TO_RIGHT);
        float rowHeight = 0.0F;
        for (PlateLabel label : this.plateLabels) {
            rowHeight = Math.max(rowHeight, CompassArt.getLabelHeight(label.scale(), label.outline(), shadow) + PLATE_LABEL_SPACING);
        }
        float[] rowEnds = new float[this.plateLabels.size()];
        int rows = 0;
        for (PlateLabel label : this.plateLabels) {
            float width = CompassArt.getLabelWidth(font, label.text(), label.scale(), label.outline(), shadow);
            float left = label.centerX() - width / 2.0F;
            int row = 0;
            while ((row < rows) && (left < rowEnds[row] + PLATE_LABEL_SPACING)) {
                row++;
            }
            if (row == rows) {
                rows++;
            }
            rowEnds[row] = left + width;
            float top = layout.outerBottom() + CompassArt.LABEL_GAP + row * rowHeight + label.offsetY();
            CompassArt.drawLabel(graphics, font, label.text(), label.centerX(), top, label.scale(), colors.degreeNumberTextColor(), colors.backgroundColor(), colors.frameOutlineColor(), this.design.hasRoundIcons(), label.outline(), shadow, this.opacity);
        }
        this.plateLabels.clear();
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
        if (this.drawNeedlePointers(graphics, layout, colors, centerX, offset, colors.needleColor())) {
            return;
        }
        int xi = Mth.clamp(centerX - half, layout.x(), layout.x() + layout.width() - needleWidth);
        RenderSystem.enableBlend();
        int pixelOffset = Mth.floor(offset);
        int top = layout.y() + pixelOffset;
        graphics.fill(xi, top, xi + needleWidth, top + layout.height(), colors.needleColor());
    }

    /**
     * Draws a needle as pointers at the top and bottom edge of the compass, if that's the needle style.
     * @return False if the needle style is a line, so nothing got drawn.
     */
    private boolean drawNeedlePointers(@NotNull GuiGraphics graphics, @NotNull CompassLayout layout, @NotNull ResolvedColors colors, float centerX, float offsetY, int color) {
        MinimapTextures.IconTexture icons = layout.pointerIcons();
        if (icons == null) {
            return false;
        }
        float clampedX = Mth.clamp(centerX, layout.x(), layout.x() + layout.width() - 1);
        int offset = Mth.floor(offsetY);
        CompassArt.drawPointers(graphics, icons, Mth.floor(clampedX) + 0.5F, layout.outerY() + offset, layout.outerBottom() + offset, color, colors.frameOutlineColor(), colors.white());
        return true;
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
        MinimapTextures.IconTexture icons = layout.icons();
        if ((icons != null) && (this.resolveTexture(this.deathPointerTexture) == null)) {
            // Designs with art mark the death point with an X, which only shows up while it's in view
            float wrapped = Mth.wrapDegrees(relative);
            if (this.isWithinFieldOfView(layout, wrapped)) {
                float iconX = this.computeScreenX(layout, wrapped);
                CompassArt.drawIcon(graphics, icons, MinimapIconAtlas.Icon.CROSS, iconX, centerY, layout.iconScale(), colors.deathNeedleColor(), colors.frameOutlineColor(), colors.white());
                this.drawDeathPointerLabel(graphics, layout, pointer, iconX, centerY, colors);
            }
            return;
        }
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
        if (this.labelPlatesEnabled) {
            this.addPlateLabel(layout, label, drawX, this.resolveDeathPointerLabelYOffset(), this.resolveDeathPointerLabelScaleMultiplier(), this.deathPointerLabelOutlineEnabled);
            return;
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
        this.drawScaledCenteredString(graphics, text, centerX, centerY, scale, color, outline, this.shadowsEnabled);
    }

    /**
     * @param shadow If the text gets a shadow while it has no outline.
     */
    private void drawScaledCenteredString(@NotNull GuiGraphics graphics, @NotNull String text, float centerX, float centerY, float scale, int color, boolean outline, boolean shadow) {
        if (text.isEmpty() || scale <= 0.0F) {
            return;
        }
        Font font = MC.font;
        if (this.pixelPerfectText) {
            CompassArt.drawCenteredText(graphics, font, text, centerX, centerY, scale, color, outline, shadow);
            return;
        }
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
        graphics.drawString(font, text, 0, 0, color, shadow && !outline);
        pose.popPose();
    }

    private ResolvedColors resolveColors() {
        CompassDesign.Palette palette = this.design.palette;
        return new ResolvedColors(
                this.resolveColor(this.backgroundColor, palette.background()),
                this.resolveColor(this.frameColor, palette.frame()),
                this.resolveColor(this.frameOutlineColor, palette.frameOutline()),
                this.resolveColor(this.frameDetailColor, palette.frameDetail()),
                this.resolveColor(this.barColor, palette.bar()),
                this.resolveColor(this.cardinalTickColor, palette.cardinalTicks()),
                this.resolveColor(this.degreeTickColor, palette.degreeTicks()),
                this.resolveColor(this.minorTickColor, palette.minorTicks()),
                this.resolveColor(this.cardinalTextColor, palette.cardinalText()),
                this.resolveColor(this.northTextColor, palette.northText()),
                this.resolveColor(this.numberTextColor, palette.degreeText()),
                this.resolveColor(this.needleColor, palette.needle()),
                this.resolveColor(this.deathPointerColor, palette.deathPointer()),
                this.resolveColor(this.hostileDotsColor, palette.hostileDots()),
                this.resolveColor(this.passiveDotsColor, palette.passiveDots()),
                this.applyOpacity(0xFFFFFFFF)
        );
    }

    /**
     * Returns the color of a color setting with the opacity of the element applied, or the color of the design if the setting is no valid color.
     */
    private int resolveColor(@Nullable String configured, @NotNull String designColor) {
        DrawableColor color = parseDrawableColor(configured);
        return this.applyOpacity(((color != null) ? color : DrawableColor.of(designColor)).getColorInt());
    }

    private int applyOpacity(int argb) {
        int alpha = (argb >>> 24) & 0xFF;
        int rgb = argb & 0x00FFFFFF;
        int adjustedAlpha = (int) Mth.clamp(alpha * this.opacity, 0.0F, 255.0F);
        return (adjustedAlpha << 24) | rgb;
    }

    private int parseColor(@Nullable String configured, int fallback) {
        DrawableColor color = parseDrawableColor(configured);
        return (color != null) ? color.getColorInt() : fallback;
    }

    @Nullable
    private static DrawableColor parseDrawableColor(@Nullable String configured) {
        if (configured != null && !configured.isBlank()) {
            String replaced = PlaceholderParser.replacePlaceholders(configured).trim();
            if (!replaced.isEmpty()) {
                DrawableColor drawable = DrawableColor.of(replaced);
                if (drawable != DrawableColor.EMPTY) {
                    return drawable;
                }
            }
        }
        return null;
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

    /**
     * The length of the long tick lines in percent of the height of the scale.
     */
    private float resolveTickLineLength() {
        float designLength = Float.parseFloat(this.design.options.tickLineLength());
        return this.resolveClampedFloat(this.tickLineLength, designLength, MIN_TICK_LINE_LENGTH, MAX_TICK_LINE_LENGTH);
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
        if (layout.icons() != null) {
            this.drawArtXaeroWaypoints(graphics, layout, waypoints, colors);
            return;
        }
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
        float labelScaleMultiplier = this.resolveClampedFloat(this.xaeroWaypointLabelScale, DEFAULT_TEXT_SCALE, MIN_TEXT_SCALE, MAX_TEXT_SCALE);
        for (ResolvedWaypoint waypoint : waypoints) {
            String label = this.formatMarkerDistance(waypoint.distanceMeters());
            if (label.isEmpty()) {
                continue;
            }
            if (this.labelPlatesEnabled) {
                this.addPlateLabel(layout, label, this.computeScreenX(layout, waypoint.relativeDegrees()) + labelXOffset, labelYOffset, labelScaleMultiplier, outline);
                continue;
            }
            DotBounds bounds = this.computeDotBounds(layout, this.computeScreenX(layout, waypoint.relativeDegrees()), centerY, radius, sizePixels);
            float labelX = bounds.left() + bounds.size() / 2.0F + labelXOffset;
            float labelY = bounds.top() + bounds.size() + MARKER_LABEL_DOT_GAP + labelYOffset;
            this.drawMarkerLabel(graphics, label, labelX, labelY, labelScale, textColor, outline);
        }
    }

    /**
     * Designs with art draw waypoints as the pixel art boxes minimaps have.
     */
    private void drawArtXaeroWaypoints(@NotNull GuiGraphics graphics, @NotNull CompassLayout layout, @NotNull List<ResolvedWaypoint> waypoints, @NotNull ResolvedColors colors) {
        Font font = MC.font;
        float scale = this.computeArtIconScale(layout, this.resolveDotScale(this.xaeroWaypointScale));
        float centerY = layout.y() + layout.height() / 2.0F + this.resolveClampedFloat(this.xaeroWaypointYOffset, DEFAULT_TICK_OFFSET, MIN_TICK_OFFSET, MAX_TICK_OFFSET);
        float top = SpiffyRenderUtils.snapToPixel(centerY - XaeroWaypointBox.HEIGHT * scale / 2.0F);
        boolean roundCorners = this.design.hasRoundIcons();
        var pose = graphics.pose();
        for (ResolvedWaypoint waypoint : waypoints) {
            String symbol = this.xaeroWaypointSymbolsEnabled ? waypoint.symbol() : "";
            float width = XaeroWaypointBox.getWidth(font, symbol) * scale;
            float left = Mth.clamp(this.computeScreenX(layout, waypoint.relativeDegrees()) - width / 2.0F, layout.x(), Math.max(layout.x(), layout.x() + layout.width() - width));
            pose.pushPose();
            pose.translate(SpiffyRenderUtils.snapToPixel(left), top, 0.0F);
            pose.scale(scale, scale, 1.0F);
            // The resolved color has the opacity of the element already, which the box applies itself
            XaeroWaypointBox.draw(graphics, font, symbol, waypoint.color() | 0xFF000000, colors.frameOutlineColor(), roundCorners, this.opacity);
            pose.popPose();
        }
        if (!this.xaeroWaypointLabelsEnabled) {
            return;
        }
        // Labels get drawn after all waypoints, so overlapping waypoints never cover a label
        float labelScaleMultiplier = this.resolveClampedFloat(this.xaeroWaypointLabelScale, DEFAULT_TEXT_SCALE, MIN_TEXT_SCALE, MAX_TEXT_SCALE);
        float labelXOffset = this.resolveClampedFloat(this.xaeroWaypointLabelXOffset, DEFAULT_TICK_OFFSET, MIN_TICK_OFFSET, MAX_TICK_OFFSET);
        float labelYOffset = this.resolveClampedFloat(this.xaeroWaypointLabelYOffset, DEFAULT_TICK_OFFSET, MIN_TICK_OFFSET, MAX_TICK_OFFSET);
        float textLabelScale = this.computeBaseNumberScale(layout) * labelScaleMultiplier;
        float textLabelY = top + XaeroWaypointBox.HEIGHT * scale + MARKER_LABEL_DOT_GAP + labelYOffset;
        for (ResolvedWaypoint waypoint : waypoints) {
            String label = this.formatMarkerDistance(waypoint.distanceMeters());
            if (label.isEmpty()) {
                continue;
            }
            float centerX = this.computeScreenX(layout, waypoint.relativeDegrees());
            if (this.labelPlatesEnabled) {
                this.addPlateLabel(layout, label, centerX + labelXOffset, labelYOffset, labelScaleMultiplier, this.xaeroWaypointLabelOutlineEnabled);
            } else {
                this.drawMarkerLabel(graphics, label, centerX + labelXOffset, textLabelY, textLabelScale, colors.degreeNumberTextColor(), this.xaeroWaypointLabelOutlineEnabled);
            }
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
        this.drawScaledCenteredString(graphics, symbol, centerX, centerY, scale, this.applyOpacity(XaeroWaypoint.getSymbolColor(waypoint.color())), false, false);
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
            int color = this.applyOpacity(this.parseColor(marker.getColor(), DEFAULT_MARKER_COLOR));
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

    /**
     * Designs with art draw a frame around the compass, so the scale and everything on it go inside the frame.
     * Where the tick lines and the text go depends on the tick line position and the text layout.
     */
    private CompassLayout computeLayout(@NotNull Font font, int x, int y, int width, int height) {
        int outerX = x;
        int outerY = y;
        MinimapDesign art = this.design.art;
        MinimapTextures.IconTexture icons = (art != null) ? MinimapTextures.getIcons(art) : null;
        // Designs without art draw their pointers in the style of the vanilla design
        MinimapTextures.IconTexture pointerIcons = (this.needleStyle == NeedleStyle.POINTERS) ? ((icons != null) ? icons : MinimapTextures.getIcons(MinimapDesign.VANILLA)) : null;
        MinimapTextures.FrameTexture frame = null;
        if ((art != null) && this.backgroundEnabled) {
            frame = MinimapTextures.getFrame(width, height, MinimapShape.RECTANGLE, art, art.frameThickness, true);
            x += art.frameThickness;
            y += art.frameThickness;
        }
        int outerHeight = height;
        int innerWidth = Math.max(1, width - (x - outerX) * 2);
        int innerHeight = Math.max(1, height - (y - outerY) * 2);
        width = innerWidth;
        height = innerHeight;

        float tickLineLength = this.resolveTickLineLength();
        int barTop;
        int barHeight;
        int majorTop;
        int majorBottom;
        int minorTop;
        int minorBottom;
        if (this.tickLinePosition == TickLinePosition.CENTERED) {
            barHeight = Math.max(2, Mth.floor(height * 0.2F));
            barTop = y + (height - barHeight) / 2;
            int barCenter = barTop + barHeight / 2;
            int[] halfLengths = CompassTickLines.computeCenteredHalfLengths(height, barHeight, tickLineLength);
            majorTop = barCenter - halfLengths[0];
            majorBottom = barCenter + halfLengths[0];
            minorTop = barCenter - halfLengths[1];
            minorBottom = barCenter + halfLengths[1];
        } else {
            int[] lengths = CompassTickLines.computeEdgeLengths(height, tickLineLength);
            int majorLength = lengths[0];
            int minorLength = lengths[1];
            boolean bottom = (this.tickLinePosition == TickLinePosition.BOTTOM);
            // The bar becomes the strip the tick lines stand on
            barHeight = majorLength;
            barTop = bottom ? (y + height - majorLength) : y;
            majorTop = barTop;
            majorBottom = barTop + majorLength;
            minorTop = bottom ? (y + height - minorLength) : y;
            minorBottom = minorTop + minorLength;
        }

        float cardinalMultiplier = this.resolveCardinalTextScaleMultiplier();
        float degreeMultiplier = this.resolveDegreeTextScaleMultiplier();
        float cardinalScale;
        float numberScale;
        float cardinalCenterY;
        float numberCenterY;
        // Pixel perfect text gets centered on its visible glyphs
        int textHeight = this.pixelPerfectText ? CompassArt.GLYPH_HEIGHT : font.lineHeight;
        if (this.textLayout == TextLayout.SINGLE_ROW) {
            // The row takes the room the tick lines leave free, and its text grows and shrinks with it
            int rowTop = y;
            int rowBottom = y + height;
            if (this.tickLinePosition == TickLinePosition.BOTTOM) {
                rowBottom = majorTop - SINGLE_ROW_TEXT_GAP;
            } else if (this.tickLinePosition == TickLinePosition.TOP) {
                rowTop = majorBottom + SINGLE_ROW_TEXT_GAP;
            }
            float rowScale = Mth.clamp((rowBottom - rowTop) / SINGLE_ROW_TEXT_ROOM, 0.5F, 3.0F);
            cardinalScale = rowScale * cardinalMultiplier;
            numberScale = rowScale * degreeMultiplier;
            if (this.pixelPerfectText) {
                // Rounded down, so the text never grows out of its row
                cardinalScale = SpiffyRenderUtils.snapScaleDownToPixels(cardinalScale);
                numberScale = SpiffyRenderUtils.snapScaleDownToPixels(numberScale);
            }
            cardinalCenterY = (rowTop + rowBottom) / 2.0F;
            numberCenterY = cardinalCenterY;
        } else {
            float baseScale = Mth.clamp(height / 60.0F, 0.55F, 3.0F);
            cardinalScale = baseScale * cardinalMultiplier;
            numberScale = Math.max(0.4F, baseScale * 0.8F) * degreeMultiplier;
            if (this.pixelPerfectText) {
                cardinalScale = SpiffyRenderUtils.snapScaleToPixels(cardinalScale);
                numberScale = SpiffyRenderUtils.snapScaleToPixels(numberScale);
            }
            float cardinalHalfHeight = textHeight * cardinalScale / 2.0F;
            float numberHalfHeight = textHeight * numberScale / 2.0F;
            cardinalCenterY = Mth.clamp(y + height * 0.28F, y + cardinalHalfHeight, y + height - cardinalHalfHeight);
            numberCenterY = Mth.clamp(y + height * 0.78F, y + numberHalfHeight, y + height - numberHalfHeight);
        }
        float iconScale = SpiffyRenderUtils.snapScaleToPixels(Math.max(1.0F, outerHeight / ART_ICON_REFERENCE_HEIGHT));
        CompassProjection projection = new CompassProjection(x, width, this.resolveFieldOfView(), this.resolveCurvature());
        return new CompassLayout(x, y, width, height, barTop, barHeight, majorTop, majorBottom, minorTop, minorBottom, cardinalCenterY, numberCenterY, cardinalScale, numberScale, projection, outerX, outerY, outerHeight, frame, icons, pointerIcons, iconScale);
    }

    /**
     * The position and size of the scale are the area inside the frame of designs with art, and the whole element for other designs.
     *
     * @param outerX The left edge of the whole element.
     * @param outerY The top edge of the whole element.
     * @param outerHeight The height of the whole element.
     * @param frame The frame of the design, or null if the design has no art or the background is off.
     * @param icons The icons of the design, or null if the design has no art.
     * @param pointerIcons The icons with the pointers of the needles, or null if the needles are lines.
     * @param iconScale The scale of the icons of designs with art, before their own scale settings.
     */
    private record CompassLayout(int x, int y, int width, int height, int barTop, int barHeight, int majorTickTop, int majorTickBottom, int minorTickTop, int minorTickBottom, float cardinalCenterY, float degreeNumberCenterY, float cardinalScale, float degreeNumberScale, @NotNull CompassProjection projection, int outerX, int outerY, int outerHeight, @Nullable MinimapTextures.FrameTexture frame, @Nullable MinimapTextures.IconTexture icons, @Nullable MinimapTextures.IconTexture pointerIcons, float iconScale) {

        /**
         * The bottom edge of the whole element.
         */
        private int outerBottom() {
            return this.outerY + this.outerHeight;
        }

    }

    /**
     * @param white White with the opacity of the element, for the highlights of the art of designs.
     */
    private record ResolvedColors(int backgroundColor, int frameColor, int frameOutlineColor, int frameDetailColor, int barColor, int cardinalTickColor, int degreeTickColor, int minorTickColor, int cardinalTextColor, int northTextColor, int degreeNumberTextColor, int needleColor, int deathNeedleColor, int hostileDotColor, int passiveDotColor, int white) {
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

    /**
     * A setting of the compass with a fixed set of values. Values get saved by their {@link #getName()}.
     */
    public interface Option {

        @NotNull
        String name();

        @NotNull
        String getLocalizationKeyBase();

        @NotNull
        default String getName() {
            return this.name().toLowerCase(Locale.ROOT);
        }

        @NotNull
        default String getLocalizationKey() {
            return this.getLocalizationKeyBase() + "." + this.getName();
        }

    }

    /**
     * Returns the value with the given name, as {@link Option#getName()} returns it, or null if there is none.
     */
    @Nullable
    public static <E extends Option> E optionByName(E @NotNull [] values, @Nullable String name) {
        if (name == null) {
            return null;
        }
        String trimmed = name.trim().toLowerCase(Locale.ROOT);
        for (E value : values) {
            if (value.getName().equals(trimmed)) {
                return value;
            }
        }
        return null;
    }

    /**
     * How the cardinal letters and the degree numbers get arranged.
     */
    public enum TextLayout implements Option {

        /** Letters above the tick lines, degree numbers below them. */
        STACKED,
        /** Letters and degree numbers share one row, which keeps the compass slim. */
        SINGLE_ROW;

        @Override
        public @NotNull String getLocalizationKeyBase() {
            return "spiffyhud.elements.compass.text_layout";
        }

    }

    /**
     * Where the tick lines sit. The bar moves with them.
     */
    public enum TickLinePosition implements Option {

        CENTERED,
        BOTTOM,
        TOP;

        @Override
        public @NotNull String getLocalizationKeyBase() {
            return "spiffyhud.elements.compass.tick_lines.position";
        }

    }

    /**
     * How the needle and world markers that show as needles look.
     */
    public enum NeedleStyle implements Option {

        /** A line across the whole compass. */
        LINE,
        /** Pixel art pointers at the top and bottom edge, in the style of the design. */
        POINTERS;

        @Override
        public @NotNull String getLocalizationKeyBase() {
            return "spiffyhud.elements.compass.needle.style";
        }

    }

    private record PlateLabel(@NotNull String text, float centerX, float offsetY, float scale, boolean outline) {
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
