package de.keksuccino.spiffyhud.customization.elements.minimap;

import de.keksuccino.fancymenu.customization.element.editor.AbstractEditorElement;
import de.keksuccino.fancymenu.customization.layout.editor.LayoutEditorScreen;
import de.keksuccino.fancymenu.util.LocalizationUtils;
import de.keksuccino.fancymenu.util.properties.Property;
import de.keksuccino.fancymenu.util.rendering.ui.UIBase;
import de.keksuccino.fancymenu.util.rendering.ui.contextmenu.v2.ContextMenu;
import de.keksuccino.fancymenu.util.rendering.ui.contextmenu.v2.ContextMenuBuilder;
import de.keksuccino.fancymenu.util.rendering.ui.dialog.Dialogs;
import de.keksuccino.fancymenu.util.rendering.ui.dialog.message.MessageDialogStyle;
import de.keksuccino.fancymenu.util.rendering.ui.icon.MaterialIcon;
import de.keksuccino.fancymenu.util.rendering.ui.icon.MaterialIcons;
import de.keksuccino.fancymenu.util.rendering.ui.tooltip.UITooltip;
import de.keksuccino.spiffyhud.customization.marker.MarkerStorage;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import org.jetbrains.annotations.NotNull;
import java.util.Locale;

public class MinimapEditorElement extends AbstractEditorElement<MinimapEditorElement, MinimapElement> {

    public MinimapEditorElement(@NotNull MinimapElement element, @NotNull LayoutEditorScreen editor) {
        super(element, editor);
        this.settings.setAutoSizingAllowed(false);
    }

    @Override
    public void init() {

        super.init();

        // Entries that reset a color give it the value of the design of the element
        this.element.updateResetValues();

        this.addPropertyEntry(this.rightClickMenu, this.element.shape, MaterialIcons.CROP_SQUARE);
        this.addPropertyEntry(this.rightClickMenu, this.element.rotateWithPlayer, MaterialIcons.SCREEN_ROTATION_ALT);
        this.addPropertyEntry(this.rightClickMenu, this.element.zoom, MaterialIcons.ZOOM_IN);

        this.rightClickMenu.addSeparatorEntry("separator_after_map_settings");

        this.addDesignEntry();

        ContextMenu colorsMenu = new ContextMenu();
        this.describe(this.rightClickMenu.addSubMenuEntry("minimap_colors", Component.translatable("spiffyhud.elements.minimap.colors"), colorsMenu)
                .setStackable(true)
                .setIcon(MaterialIcons.PALETTE), "spiffyhud.elements.minimap.colors");
        this.addPropertyEntry(colorsMenu, this.element.frameColor, MaterialIcons.PALETTE);
        this.addPropertyEntry(colorsMenu, this.element.frameOutlineColor, MaterialIcons.BORDER_OUTER);
        this.addPropertyEntry(colorsMenu, this.element.frameDetailColor, MaterialIcons.BORDER_STYLE);
        colorsMenu.addSeparatorEntry("separator_after_frame_colors").setStackable(true);
        this.addPropertyEntry(colorsMenu, this.element.mapBackgroundColor, MaterialIcons.FORMAT_COLOR_FILL);
        this.addPropertyEntry(colorsMenu, this.element.mapTintColor, MaterialIcons.LANDSCAPE);
        colorsMenu.addSeparatorEntry("separator_after_map_colors").setStackable(true);
        this.addPropertyEntry(colorsMenu, this.element.playerArrowColor, MaterialIcons.NAVIGATION);
        this.addPropertyEntry(colorsMenu, this.element.northColor, MaterialIcons.EXPLORE);
        this.addPropertyEntry(colorsMenu, this.element.directionsColor, MaterialIcons.FORMAT_COLOR_TEXT);
        colorsMenu.addSeparatorEntry("separator_after_direction_colors").setStackable(true);
        this.addPropertyEntry(colorsMenu, this.element.hostileMobsColor, MaterialIcons.SKULL);
        this.addPropertyEntry(colorsMenu, this.element.passiveMobsColor, MaterialIcons.PETS);
        this.addPropertyEntry(colorsMenu, this.element.playersColor, MaterialIcons.PERSON);
        this.addPropertyEntry(colorsMenu, this.element.deathPointColor, MaterialIcons.DANGEROUS);

        ContextMenu texturesMenu = new ContextMenu();
        this.describe(this.rightClickMenu.addSubMenuEntry("minimap_textures", Component.translatable("spiffyhud.elements.minimap.textures"), texturesMenu)
                .setStackable(true)
                .setIcon(MaterialIcons.IMAGE), "spiffyhud.elements.minimap.textures");
        this.addPropertyEntry(texturesMenu, this.element.frameTexture, MaterialIcons.PHOTO_FRAME);
        this.addPropertyEntry(texturesMenu, this.element.frameTextureInset, MaterialIcons.PADDING_ICON)
                .addIsActiveSupplier((menu, entry) -> this.element.frameTexture.get() != null);
        this.addPropertyEntry(texturesMenu, this.element.mapBackgroundTexture, MaterialIcons.TEXTURE);
        texturesMenu.addSeparatorEntry("separator_after_frame_texture").setStackable(true);
        this.addPropertyEntry(texturesMenu, this.element.directionBadgeTexture, MaterialIcons.EXPLORE);
        this.addPropertyEntry(texturesMenu, this.element.northBadgeTexture, MaterialIcons.FLAG);
        texturesMenu.addSeparatorEntry("separator_after_badge_textures").setStackable(true);
        this.addPropertyEntry(texturesMenu, this.element.playerArrowTexture, MaterialIcons.NAVIGATION);
        this.addPropertyEntry(texturesMenu, this.element.hostileMobsTexture, MaterialIcons.SKULL);
        this.addPropertyEntry(texturesMenu, this.element.passiveMobsTexture, MaterialIcons.PETS);
        this.addPropertyEntry(texturesMenu, this.element.playersTexture, MaterialIcons.PERSON);
        this.addPropertyEntry(texturesMenu, this.element.deathPointTexture, MaterialIcons.DANGEROUS);

        this.rightClickMenu.addSeparatorEntry("separator_after_design");

        this.addPropertyEntry(this.rightClickMenu, this.element.cardinalDirections, MaterialIcons.EXPLORE);
        this.addPropertyEntry(this.rightClickMenu, this.element.showHostileMobs, MaterialIcons.SKULL);
        this.addPropertyEntry(this.rightClickMenu, this.element.showPassiveMobs, MaterialIcons.PETS);
        this.addPropertyEntry(this.rightClickMenu, this.element.showPlayers, MaterialIcons.PERSON);
        this.addPropertyEntry(this.rightClickMenu, this.element.showWorldMarkers, MaterialIcons.PLACE);
        this.addPropertyEntry(this.rightClickMenu, this.element.showXaeroWaypoints, MaterialIcons.TOUR);
        this.addPropertyEntry(this.rightClickMenu, this.element.showDeathPoint, MaterialIcons.DANGEROUS);
        this.addPropertyEntry(this.rightClickMenu, this.element.iconScale, MaterialIcons.FORMAT_SIZE);

        this.rightClickMenu.addSeparatorEntry("separator_before_clear_markers");

        this.describe(this.rightClickMenu.addClickableEntry("world_markers_clear", Component.translatable("spiffyhud.elements.minimap.world_markers.clear"), (menu, entry) -> {
                    this.rightClickMenu.closeMenu();
                    Dialogs.openMessageWithCallback(Component.translatable("spiffyhud.elements.minimap.world_markers.clear.confirm"), MessageDialogStyle.WARNING, confirmed -> {
                        if (confirmed) MarkerStorage.clearGroup(this.element.getMarkerGroupKey());
                    });
                })
                .setStackable(false)
                .setIcon(MaterialIcons.DELETE_SWEEP), "spiffyhud.elements.minimap.world_markers.clear");

    }

    /**
     * The entry that shows the design that got applied last, with one entry per design that applies it to all selected minimaps.
     */
    private void addDesignEntry() {
        ContextMenu designMenu = new ContextMenu();
        String localizationKey = this.element.design.getContextMenuEntryLocalizationKeyBase();
        this.describe(this.rightClickMenu.addSubMenuEntry("minimap_design", Component.empty(), designMenu)
                .setLabelSupplier((menu, entry) -> Component.translatable(localizationKey, Component.translatable(this.element.getDesign().getLocalizationKey())
                        .setStyle(Style.EMPTY.withColor(UIBase.getUITheme().warning_color.getColorInt()))))
                .setStackable(true)
                .setIcon(MaterialIcons.STYLE), localizationKey);
        for (MinimapDesign design : MinimapDesign.values()) {
            String designKey = design.getLocalizationKey();
            this.describe(designMenu.addClickableEntry("design_" + design.name().toLowerCase(Locale.ROOT), Component.translatable(designKey), (menu, entry) -> {
                        ContextMenuBuilder.StackContext<MinimapEditorElement> stack = this.stack(entry, holder -> holder.getProperty(this.element.design.getKey()) != null);
                        if (!stack.isPrimary() || stack.isEmpty()) return;
                        this.saveSnapshot();
                        this.applyStackAppliers(entry, null);
                    })
                    .setStackable(true)
                    .setStackApplier((stackEntry, value) -> this.element.applyDesign(design))
                    .setIcon(MaterialIcons.BRUSH), designKey);
        }
    }

    @NotNull
    private ContextMenu.ClickableContextMenuEntry<?> addPropertyEntry(@NotNull ContextMenu menu, @NotNull Property<?> property, @NotNull MaterialIcon icon) {
        ContextMenu.ClickableContextMenuEntry<?> entry = property.buildContextMenuEntryAndAddTo(menu, this).setStackable(true).setIcon(icon);
        this.describe(entry, property.getContextMenuEntryLocalizationKeyBase());
        return entry;
    }

    /**
     * Gives the entry the description of the given localization key as tooltip, if it has one.
     */
    private <E extends ContextMenu.ContextMenuEntry<?>> E describe(@NotNull E entry, @NotNull String localizationKey) {
        String descriptionKey = localizationKey + ".desc";
        if (LocalizationUtils.isLocalizationKey(descriptionKey)) {
            entry.setTooltipSupplier((menu, entryRef) -> UITooltip.of(LocalizationUtils.splitLocalizedLines(descriptionKey)));
        }
        return entry;
    }

}
