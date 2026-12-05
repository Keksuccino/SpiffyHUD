package de.keksuccino.spiffyhud.customization.elements.minimap;

import de.keksuccino.fancymenu.customization.element.AbstractElement;
import de.keksuccino.fancymenu.customization.element.ElementBuilder;
import de.keksuccino.fancymenu.util.properties.Property;
import de.keksuccino.fancymenu.util.resource.ResourceSupplier;
import de.keksuccino.fancymenu.util.resource.resources.texture.ITexture;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.jetbrains.annotations.NotNull;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

public class MinimapElement extends AbstractElement {

    private static final Property.NumericInputBehavior<Float> ZOOM_INPUT = Property.NumericInputBehavior.<Float>builder().rangeInput(0.25F, 4.0F).step(0.25F).build();
    private static final Property.NumericInputBehavior<Float> ICON_SCALE_INPUT = Property.NumericInputBehavior.<Float>builder().rangeInput(0.5F, 4.0F).step(0.5F).build();
    private static final Property.NumericInputBehavior<Integer> INSET_INPUT = Property.NumericInputBehavior.<Integer>builder().rangeInput(0, 32).build();
    private static final MinimapDesign.Palette DEFAULT_PALETTE = MinimapDesign.DEFAULT.palette;

    public final Property<MinimapShape> shape = putProperty(Property.enumProperty("map_shape", MinimapShape.RECTANGLE, "spiffyhud.elements.minimap.shape", MinimapShape::getLocalizationKey));
    public final Property.BooleanProperty rotateWithPlayer = putProperty(Property.booleanProperty("rotate_with_player", true, "spiffyhud.elements.minimap.rotate_with_player"));
    public final Property.FloatProperty zoom = putProperty(Property.floatProperty("zoom", 1.0F, "spiffyhud.elements.minimap.zoom", ZOOM_INPUT));
    public final Property.FloatProperty iconScale = putProperty(Property.floatProperty("icon_scale", 1.0F, "spiffyhud.elements.minimap.icon_scale", ICON_SCALE_INPUT));
    public final Property<CardinalDirections> cardinalDirections = putProperty(Property.enumProperty("cardinal_directions", CardinalDirections.ALL, "spiffyhud.elements.minimap.cardinal_directions", CardinalDirections::getLocalizationKey));
    public final Property.BooleanProperty showHostileMobs = putProperty(Property.booleanProperty("show_hostile_mobs", true, "spiffyhud.elements.minimap.hostile_mobs"));
    public final Property.BooleanProperty showPassiveMobs = putProperty(Property.booleanProperty("show_passive_mobs", true, "spiffyhud.elements.minimap.passive_mobs"));
    public final Property.BooleanProperty showPlayers = putProperty(Property.booleanProperty("show_players", true, "spiffyhud.elements.minimap.players"));
    public final Property.BooleanProperty showWorldMarkers = putProperty(Property.booleanProperty("show_world_markers", true, "spiffyhud.elements.minimap.world_markers"));
    public final Property.BooleanProperty showDeathPoint = putProperty(Property.booleanProperty("show_death_point", true, "spiffyhud.elements.minimap.death_point"));
    public final Property.BooleanProperty showXaeroWaypoints = putProperty(Property.booleanProperty("show_xaero_waypoints", true, "spiffyhud.elements.minimap.xaero_waypoints"));

    /** The design that got applied last. It only tells where the values of the color properties came from, the colors themselves are their own. */
    public final Property<MinimapDesign> design = putProperty(Property.enumProperty("design", MinimapDesign.DEFAULT, "spiffyhud.elements.minimap.design", MinimapDesign::getLocalizationKey));
    public final Property.ColorProperty frameColor = putProperty(Property.hexColorProperty("frame_color", DEFAULT_PALETTE.frame(), true, "spiffyhud.elements.minimap.frame_color"));
    public final Property.ColorProperty frameOutlineColor = putProperty(Property.hexColorProperty("frame_outline_color", DEFAULT_PALETTE.frameOutline(), true, "spiffyhud.elements.minimap.frame_outline_color"));
    public final Property.ColorProperty frameDetailColor = putProperty(Property.hexColorProperty("frame_detail_color", DEFAULT_PALETTE.frameDetail(), true, "spiffyhud.elements.minimap.frame_detail_color"));
    public final Property.ColorProperty mapBackgroundColor = putProperty(Property.hexColorProperty("map_background_color", DEFAULT_PALETTE.mapBackground(), true, "spiffyhud.elements.minimap.map_background_color"));
    public final Property.ColorProperty mapTintColor = putProperty(Property.hexColorProperty("map_tint_color", DEFAULT_PALETTE.mapTint(), true, "spiffyhud.elements.minimap.map_tint_color"));
    public final Property.ColorProperty playerArrowColor = putProperty(Property.hexColorProperty("player_arrow_color", DEFAULT_PALETTE.playerArrow(), true, "spiffyhud.elements.minimap.player_arrow_color"));
    public final Property.ColorProperty northColor = putProperty(Property.hexColorProperty("north_color", DEFAULT_PALETTE.north(), true, "spiffyhud.elements.minimap.north_color"));
    public final Property.ColorProperty directionsColor = putProperty(Property.hexColorProperty("directions_color", DEFAULT_PALETTE.directions(), true, "spiffyhud.elements.minimap.directions_color"));
    public final Property.ColorProperty hostileMobsColor = putProperty(Property.hexColorProperty("hostile_mobs_color", DEFAULT_PALETTE.hostileMobs(), true, "spiffyhud.elements.minimap.hostile_mobs_color"));
    public final Property.ColorProperty passiveMobsColor = putProperty(Property.hexColorProperty("passive_mobs_color", DEFAULT_PALETTE.passiveMobs(), true, "spiffyhud.elements.minimap.passive_mobs_color"));
    public final Property.ColorProperty playersColor = putProperty(Property.hexColorProperty("players_color", DEFAULT_PALETTE.players(), true, "spiffyhud.elements.minimap.players_color"));
    public final Property.ColorProperty deathPointColor = putProperty(Property.hexColorProperty("death_point_color", DEFAULT_PALETTE.deathPoint(), true, "spiffyhud.elements.minimap.death_point_color"));

    public final Property<ResourceSupplier<ITexture>> frameTexture = putProperty(Property.resourceSupplierProperty(ITexture.class, "frame_texture", null, "spiffyhud.elements.minimap.frame_texture", true, true, true, null));
    public final Property.IntegerProperty frameTextureInset = putProperty(Property.integerProperty("frame_texture_inset", 4, "spiffyhud.elements.minimap.frame_texture_inset", INSET_INPUT));
    public final Property<ResourceSupplier<ITexture>> playerArrowTexture = putProperty(Property.resourceSupplierProperty(ITexture.class, "player_arrow_texture", null, "spiffyhud.elements.minimap.player_arrow_texture", true, true, true, null));
    public final Property<ResourceSupplier<ITexture>> hostileMobsTexture = putProperty(Property.resourceSupplierProperty(ITexture.class, "hostile_mobs_texture", null, "spiffyhud.elements.minimap.hostile_mobs_texture", true, true, true, null));
    public final Property<ResourceSupplier<ITexture>> passiveMobsTexture = putProperty(Property.resourceSupplierProperty(ITexture.class, "passive_mobs_texture", null, "spiffyhud.elements.minimap.passive_mobs_texture", true, true, true, null));
    public final Property<ResourceSupplier<ITexture>> playersTexture = putProperty(Property.resourceSupplierProperty(ITexture.class, "players_texture", null, "spiffyhud.elements.minimap.players_texture", true, true, true, null));
    public final Property<ResourceSupplier<ITexture>> deathPointTexture = putProperty(Property.resourceSupplierProperty(ITexture.class, "death_point_texture", null, "spiffyhud.elements.minimap.death_point_texture", true, true, true, null));
    public final Property<ResourceSupplier<ITexture>> mapBackgroundTexture = putProperty(Property.resourceSupplierProperty(ITexture.class, "map_background_texture", null, "spiffyhud.elements.minimap.map_background_texture", true, true, true, null));
    public final Property<ResourceSupplier<ITexture>> directionBadgeTexture = putProperty(Property.resourceSupplierProperty(ITexture.class, "direction_badge_texture", null, "spiffyhud.elements.minimap.direction_badge_texture", true, true, true, null));
    /** Replaces the badge of north. Without it, north uses {@link #directionBadgeTexture}. */
    public final Property<ResourceSupplier<ITexture>> northBadgeTexture = putProperty(Property.resourceSupplierProperty(ITexture.class, "north_badge_texture", null, "spiffyhud.elements.minimap.north_badge_texture", true, true, true, null));

    /** The color properties a design gives values, with the value each design has for them. */
    private final List<DesignColor> designColors = List.of(
            new DesignColor(this.frameColor, MinimapDesign.Palette::frame),
            new DesignColor(this.frameOutlineColor, MinimapDesign.Palette::frameOutline),
            new DesignColor(this.frameDetailColor, MinimapDesign.Palette::frameDetail),
            new DesignColor(this.mapBackgroundColor, MinimapDesign.Palette::mapBackground),
            new DesignColor(this.mapTintColor, MinimapDesign.Palette::mapTint),
            new DesignColor(this.playerArrowColor, MinimapDesign.Palette::playerArrow),
            new DesignColor(this.northColor, MinimapDesign.Palette::north),
            new DesignColor(this.directionsColor, MinimapDesign.Palette::directions),
            new DesignColor(this.hostileMobsColor, MinimapDesign.Palette::hostileMobs),
            new DesignColor(this.passiveMobsColor, MinimapDesign.Palette::passiveMobs),
            new DesignColor(this.playersColor, MinimapDesign.Palette::players),
            new DesignColor(this.deathPointColor, MinimapDesign.Palette::deathPoint)
    );
    final MinimapPointsOfInterest pointsOfInterest = new MinimapPointsOfInterest();

    public MinimapElement(@NotNull ElementBuilder<?, ?> builder) {
        super(builder);
        this.stickyAnchor = true;
        this.stayOnScreen = false;
        this.supportsTilting = false;
    }

    @Override
    public void extractRenderState(@NotNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partial) {
        if (!this.shouldRender()) return;
        MinimapRenderer.render(graphics, this, this.getAbsoluteX(), this.getAbsoluteY(), Math.max(8, this.getAbsoluteWidth()), Math.max(8, this.getAbsoluteHeight()), partial);
    }

    @NotNull
    public MinimapDesign getDesign() {
        return this.design.tryGetNonNullElse(MinimapDesign.DEFAULT);
    }

    @NotNull
    public MinimapShape getShape() {
        return this.shape.tryGetNonNullElse(MinimapShape.RECTANGLE);
    }

    @NotNull
    public CardinalDirections getCardinalDirections() {
        return this.cardinalDirections.tryGetNonNullElse(CardinalDirections.ALL);
    }

    /**
     * Gives every color property the value the given design has for it, and makes that value the one the property resets to.
     */
    public void applyDesign(@NotNull MinimapDesign design) {
        this.design.set(design);
        this.adoptDesign(design, true);
    }

    /**
     * Makes the values of the design of the element the ones its color properties reset to, without changing their values.<br>
     * Only editors need it, right before they offer to reset properties. Must not run before the properties got loaded,
     * because a property that is missing in saved data becomes the value it resets to.
     */
    public void updateResetValues() {
        this.adoptDesign(this.getDesign(), false);
    }

    /**
     * Gives the color properties that are missing in saved data the value of the design of the element.
     * Layouts that got saved before a color existed then keep looking like their design.
     *
     * @param isSaved Tells if saved data has a value for the property key.
     */
    void adoptDesignForMissingColors(@NotNull Function<String, Boolean> isSaved) {
        MinimapDesign.Palette palette = this.getDesign().palette;
        for (DesignColor color : this.designColors) {
            if (!isSaved.apply(color.property().getKey())) color.property().set(color.value().apply(palette));
        }
    }

    private void adoptDesign(@NotNull MinimapDesign design, boolean setValues) {
        for (DesignColor color : this.designColors) {
            String value = color.value().apply(design.palette);
            color.property().setDefault(value);
            if (setValues) color.property().set(value);
        }
    }

    @NotNull
    public String getMarkerGroupKey() {
        return this.getInstanceIdentifier();
    }

    private record DesignColor(@NotNull Property.ColorProperty property, @NotNull Function<MinimapDesign.Palette, String> value) {
    }

    public enum CardinalDirections {

        ALL,
        NORTH_ONLY,
        HIDDEN;

        @NotNull
        public String getLocalizationKey() {
            return "spiffyhud.elements.minimap.cardinal_directions." + this.name().toLowerCase(Locale.ROOT);
        }

    }

}
