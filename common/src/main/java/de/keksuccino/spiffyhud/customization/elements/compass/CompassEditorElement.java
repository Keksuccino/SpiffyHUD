package de.keksuccino.spiffyhud.customization.elements.compass;

import de.keksuccino.fancymenu.customization.element.AbstractElement;
import de.keksuccino.fancymenu.customization.element.editor.AbstractEditorElement;
import de.keksuccino.fancymenu.customization.layout.editor.LayoutEditorScreen;
import de.keksuccino.fancymenu.util.LocalizationUtils;
import de.keksuccino.fancymenu.util.rendering.ui.dialog.Dialogs;
import de.keksuccino.fancymenu.util.rendering.ui.dialog.message.MessageDialogStyle;
import de.keksuccino.fancymenu.util.rendering.ui.contextmenu.v2.ContextMenu;
import de.keksuccino.fancymenu.util.rendering.ui.tooltip.UITooltip;
import de.keksuccino.spiffyhud.customization.marker.MarkerData;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.function.Consumer;

public class CompassEditorElement extends AbstractEditorElement<CompassEditorElement, CompassElement> {

    public CompassEditorElement(@NotNull CompassElement element, @NotNull LayoutEditorScreen editor) {
        super(element, editor);
        this.settings.setAutoSizingAllowed(false);
    }

    @Override
    public void init() {
        super.init();

        this.addStringInputContextMenuEntryTo(this.rightClickMenu, "field_of_view",
                        CompassEditorElement.class,
                        consumes -> consumes.getElement().fieldOfView,
                        (editorElement, value) -> editorElement.getElement().fieldOfView = (value == null || value.isBlank()) ? CompassElement.DEFAULT_FIELD_OF_VIEW_STRING : value,
                        null, false, true,
                        Component.translatable("spiffyhud.elements.compass.field_of_view"),
                        true, CompassElement.DEFAULT_FIELD_OF_VIEW_STRING, null, null)
                .setStackable(false)
                .setTooltipSupplier((menu, entry) -> UITooltip.of(LocalizationUtils.splitLocalizedLines("spiffyhud.elements.compass.field_of_view.desc")));

        this.addStringInputContextMenuEntryTo(this.rightClickMenu, "degree_offset",
                        CompassEditorElement.class,
                        consumes -> consumes.getElement().degreeOffset,
                        (editorElement, value) -> editorElement.getElement().degreeOffset = (value == null || value.isBlank()) ? CompassElement.DEFAULT_DEGREE_OFFSET_STRING : value,
                        null, false, true,
                        Component.translatable("spiffyhud.elements.compass.degree_offset"),
                        true, CompassElement.DEFAULT_DEGREE_OFFSET_STRING, null, null)
                .setStackable(false)
                .setTooltipSupplier((menu, entry) -> UITooltip.of(LocalizationUtils.splitLocalizedLines("spiffyhud.elements.compass.degree_offset.desc")));

        this.addStringInputContextMenuEntryTo(this.rightClickMenu, "curvature",
                        CompassEditorElement.class,
                        consumes -> consumes.getElement().curvature,
                        (editorElement, value) -> editorElement.getElement().curvature = (value == null || value.isBlank()) ? CompassElement.DEFAULT_CURVATURE_STRING : value,
                        null, false, true,
                        Component.translatable("spiffyhud.elements.compass.curvature"),
                        true, CompassElement.DEFAULT_CURVATURE_STRING, null, null)
                .setStackable(false)
                .setTooltipSupplier((menu, entry) -> UITooltip.of(LocalizationUtils.splitLocalizedLines("spiffyhud.elements.compass.curvature.desc")));

        this.rightClickMenu.addSeparatorEntry("separator_after_field_of_view");

        this.addToggleContextMenuEntryTo(this.rightClickMenu, "background_enabled",
                        CompassEditorElement.class,
                        consumes -> consumes.getElement().backgroundEnabled,
                        (editorElement, value) -> editorElement.getElement().backgroundEnabled = value,
                        "spiffyhud.elements.compass.background.enabled")
                .setStackable(false);

        this.addColorInput("background_color", Component.translatable("spiffyhud.elements.compass.background.color"), CompassElement.DEFAULT_BACKGROUND_COLOR_STRING)
                .setTooltipSupplier((menu, entry) -> UITooltip.of(LocalizationUtils.splitLocalizedLines("spiffyhud.elements.compass.background.color.desc")));

        this.rightClickMenu.addSeparatorEntry("separator_after_background");

        this.addToggleContextMenuEntryTo(this.rightClickMenu, "bar_enabled",
                        CompassEditorElement.class,
                        consumes -> consumes.getElement().barEnabled,
                        (editorElement, value) -> editorElement.getElement().barEnabled = value,
                        "spiffyhud.elements.compass.bar.enabled")
                .setStackable(false);

        this.addColorInput("bar_color", Component.translatable("spiffyhud.elements.compass.bar.color"), CompassElement.DEFAULT_BAR_COLOR_STRING)
                .setTooltipSupplier((menu, entry) -> UITooltip.of(LocalizationUtils.splitLocalizedLines("spiffyhud.elements.compass.bar.color.desc")));

        this.addImageResourceChooserContextMenuEntryTo(this.rightClickMenu,
                        "bar_texture",
                        CompassEditorElement.class,
                        null,
                        consumes -> consumes.getElement().barTexture,
                        (editorElement, supplier) -> editorElement.getElement().barTexture = supplier,
                        Component.translatable("spiffyhud.elements.compass.bar.texture"),
                        true, null, true, true, true)
                .setStackable(false)
                .setTooltipSupplier((menu, entry) -> UITooltip.of(LocalizationUtils.splitLocalizedLines("spiffyhud.elements.compass.bar.texture.desc")))
                .setIcon(ContextMenu.IconFactory.getIcon("image"));

        this.rightClickMenu.addSeparatorEntry("separator_after_bar");

        this.addToggleContextMenuEntryTo(this.rightClickMenu, "needle_enabled",
                        CompassEditorElement.class,
                        consumes -> consumes.getElement().needleEnabled,
                        (editorElement, value) -> editorElement.getElement().needleEnabled = value,
                        "spiffyhud.elements.compass.needle.enabled")
                .setStackable(false);

        this.addColorInput("needle_color", Component.translatable("spiffyhud.elements.compass.needle.color"), CompassElement.DEFAULT_NEEDLE_COLOR_STRING)
                .setTooltipSupplier((menu, entry) -> UITooltip.of(LocalizationUtils.splitLocalizedLines("spiffyhud.elements.compass.needle.color.desc")));

        this.addStringInputContextMenuEntryTo(this.rightClickMenu, "needle_y_offset",
                        CompassEditorElement.class,
                        consumes -> consumes.getElement().needleYOffset,
                        (editorElement, value) -> editorElement.getElement().needleYOffset = (value == null || value.isBlank()) ? CompassElement.DEFAULT_TEXT_OFFSET_STRING : value,
                        null, false, true,
                        Component.translatable("spiffyhud.elements.compass.needle.y_offset"),
                        true, CompassElement.DEFAULT_TEXT_OFFSET_STRING, null, null)
                .setStackable(false)
                .setTooltipSupplier((menu, entry) -> UITooltip.of(LocalizationUtils.splitLocalizedLines("spiffyhud.elements.compass.needle.y_offset.desc")));

        this.addImageResourceChooserContextMenuEntryTo(this.rightClickMenu,
                        "needle_texture",
                        CompassEditorElement.class,
                        null,
                        consumes -> consumes.getElement().needleTexture,
                        (editorElement, supplier) -> editorElement.getElement().needleTexture = supplier,
                        Component.translatable("spiffyhud.elements.compass.needle.texture"),
                        true, null, true, true, true)
                .setStackable(false)
                .setTooltipSupplier((menu, entry) -> UITooltip.of(LocalizationUtils.splitLocalizedLines("spiffyhud.elements.compass.needle.texture.desc")))
                .setIcon(ContextMenu.IconFactory.getIcon("image"));

        this.rightClickMenu.addSeparatorEntry("separator_after_needle");

        this.addToggleContextMenuEntryTo(this.rightClickMenu, "cardinal_ticks_enabled",
                        CompassEditorElement.class,
                        consumes -> consumes.getElement().cardinalTicksEnabled,
                        (editorElement, value) -> editorElement.getElement().cardinalTicksEnabled = value,
                        "spiffyhud.elements.compass.cardinal.ticks.enabled")
                .setStackable(false);

        this.addColorInput("cardinal_tick_color", Component.translatable("spiffyhud.elements.compass.cardinal.ticks.color"), CompassElement.DEFAULT_CARDINAL_TICK_COLOR_STRING);

        this.addStringInputContextMenuEntryTo(this.rightClickMenu, "cardinal_tick_y_offset",
                        CompassEditorElement.class,
                        consumes -> consumes.getElement().cardinalTickYOffset,
                        (editorElement, value) -> editorElement.getElement().cardinalTickYOffset = (value == null || value.isBlank()) ? CompassElement.DEFAULT_TICK_OFFSET_STRING : value,
                        null, false, true,
                        Component.translatable("spiffyhud.elements.compass.cardinal.ticks.y_offset"),
                        true, CompassElement.DEFAULT_TICK_OFFSET_STRING, null, null)
                .setStackable(false)
                .setTooltipSupplier((menu, entry) -> UITooltip.of(LocalizationUtils.splitLocalizedLines("spiffyhud.elements.compass.cardinal.ticks.y_offset.desc")));

        this.addImageResourceChooserContextMenuEntryTo(this.rightClickMenu,
                        "cardinal_tick_texture",
                        CompassEditorElement.class,
                        null,
                        consumes -> consumes.getElement().cardinalTickTexture,
                        (editorElement, supplier) -> editorElement.getElement().cardinalTickTexture = supplier,
                        Component.translatable("spiffyhud.elements.compass.cardinal.ticks.texture"),
                        true, null, true, true, true)
                .setStackable(false)
                .setTooltipSupplier((menu, entry) -> UITooltip.of(LocalizationUtils.splitLocalizedLines("spiffyhud.elements.compass.cardinal.ticks.texture.desc")))
                .setIcon(ContextMenu.IconFactory.getIcon("image"));

        this.rightClickMenu.addSeparatorEntry("separator_after_cardinal_tick");

        this.addToggleContextMenuEntryTo(this.rightClickMenu, "degree_ticks_enabled",
                        CompassEditorElement.class,
                        consumes -> consumes.getElement().degreeTicksEnabled,
                        (editorElement, value) -> editorElement.getElement().degreeTicksEnabled = value,
                        "spiffyhud.elements.compass.degrees.ticks.enabled")
                .setStackable(false);

        this.addColorInput("degree_tick_color", Component.translatable("spiffyhud.elements.compass.degrees.ticks.color"), CompassElement.DEFAULT_DEGREE_TICK_COLOR_STRING);

        this.addStringInputContextMenuEntryTo(this.rightClickMenu, "degree_tick_y_offset",
                        CompassEditorElement.class,
                        consumes -> consumes.getElement().degreeTickYOffset,
                        (editorElement, value) -> editorElement.getElement().degreeTickYOffset = (value == null || value.isBlank()) ? CompassElement.DEFAULT_TICK_OFFSET_STRING : value,
                        null, false, true,
                        Component.translatable("spiffyhud.elements.compass.degrees.ticks.y_offset"),
                        true, CompassElement.DEFAULT_TICK_OFFSET_STRING, null, null)
                .setStackable(false)
                .setTooltipSupplier((menu, entry) -> UITooltip.of(LocalizationUtils.splitLocalizedLines("spiffyhud.elements.compass.degrees.ticks.y_offset.desc")));

        this.addImageResourceChooserContextMenuEntryTo(this.rightClickMenu,
                        "degree_tick_texture",
                        CompassEditorElement.class,
                        null,
                        consumes -> consumes.getElement().degreeTickTexture,
                        (editorElement, supplier) -> editorElement.getElement().degreeTickTexture = supplier,
                        Component.translatable("spiffyhud.elements.compass.degrees.ticks.texture"),
                        true, null, true, true, true)
                .setStackable(false)
                .setTooltipSupplier((menu, entry) -> UITooltip.of(LocalizationUtils.splitLocalizedLines("spiffyhud.elements.compass.degrees.ticks.texture.desc")))
                .setIcon(ContextMenu.IconFactory.getIcon("image"));

        this.rightClickMenu.addSeparatorEntry("separator_after_degree_tick");

        this.addToggleContextMenuEntryTo(this.rightClickMenu, "minor_ticks_enabled",
                        CompassEditorElement.class,
                        consumes -> consumes.getElement().minorTicksEnabled,
                        (editorElement, value) -> editorElement.getElement().minorTicksEnabled = value,
                        "spiffyhud.elements.compass.ticks.minor.enabled")
                .setStackable(false);

        this.addColorInput("minor_tick_color", Component.translatable("spiffyhud.elements.compass.ticks.minor.color"), CompassElement.DEFAULT_MINOR_TICK_COLOR_STRING);

        this.addStringInputContextMenuEntryTo(this.rightClickMenu, "minor_tick_y_offset",
                        CompassEditorElement.class,
                        consumes -> consumes.getElement().minorTickYOffset,
                        (editorElement, value) -> editorElement.getElement().minorTickYOffset = (value == null || value.isBlank()) ? CompassElement.DEFAULT_TICK_OFFSET_STRING : value,
                        null, false, true,
                        Component.translatable("spiffyhud.elements.compass.ticks.minor.y_offset"),
                        true, CompassElement.DEFAULT_TICK_OFFSET_STRING, null, null)
                .setStackable(false)
                .setTooltipSupplier((menu, entry) -> UITooltip.of(LocalizationUtils.splitLocalizedLines("spiffyhud.elements.compass.ticks.minor.y_offset.desc")));

        this.addImageResourceChooserContextMenuEntryTo(this.rightClickMenu,
                        "minor_tick_texture",
                        CompassEditorElement.class,
                        null,
                        consumes -> consumes.getElement().minorTickTexture,
                        (editorElement, supplier) -> editorElement.getElement().minorTickTexture = supplier,
                        Component.translatable("spiffyhud.elements.compass.ticks.minor.texture"),
                        true, null, true, true, true)
                .setStackable(false)
                .setTooltipSupplier((menu, entry) -> UITooltip.of(LocalizationUtils.splitLocalizedLines("spiffyhud.elements.compass.ticks.minor.texture.desc")))
                .setIcon(ContextMenu.IconFactory.getIcon("image"));

        this.rightClickMenu.addSeparatorEntry("separator_after_minor_tick");

        this.addToggleContextMenuEntryTo(this.rightClickMenu, "cardinal_text_enabled",
                        CompassEditorElement.class,
                        consumes -> consumes.getElement().cardinalTextEnabled,
                        (editorElement, value) -> editorElement.getElement().cardinalTextEnabled = value,
                        "spiffyhud.elements.compass.cardinal.text.enabled")
                .setStackable(false);

        this.addColorInput("cardinal_text_color", Component.translatable("spiffyhud.elements.compass.cardinal.text.color"), CompassElement.DEFAULT_CARDINAL_TEXT_COLOR_STRING);

        this.addStringInputContextMenuEntryTo(this.rightClickMenu, "cardinal_text_scale",
                        CompassEditorElement.class,
                        consumes -> consumes.getElement().cardinalTextScale,
                        (editorElement, value) -> editorElement.getElement().cardinalTextScale = (value == null || value.isBlank()) ? CompassElement.DEFAULT_TEXT_SCALE_STRING : value,
                        null, false, true,
                        Component.translatable("spiffyhud.elements.compass.cardinal.text.scale"),
                        true, CompassElement.DEFAULT_TEXT_SCALE_STRING, null, null)
                .setStackable(false)
                .setTooltipSupplier((menu, entry) -> UITooltip.of(LocalizationUtils.splitLocalizedLines("spiffyhud.elements.compass.cardinal.text.scale.desc")));

        this.addStringInputContextMenuEntryTo(this.rightClickMenu, "cardinal_text_y_offset",
                        CompassEditorElement.class,
                        consumes -> consumes.getElement().cardinalTextYOffset,
                        (editorElement, value) -> editorElement.getElement().cardinalTextYOffset = (value == null || value.isBlank()) ? CompassElement.DEFAULT_TEXT_OFFSET_STRING : value,
                        null, false, true,
                        Component.translatable("spiffyhud.elements.compass.cardinal.text.y_offset"),
                        true, CompassElement.DEFAULT_TEXT_OFFSET_STRING, null, null)
                .setStackable(false)
                .setTooltipSupplier((menu, entry) -> UITooltip.of(LocalizationUtils.splitLocalizedLines("spiffyhud.elements.compass.cardinal.text.y_offset.desc")));

        this.addImageResourceChooserContextMenuEntryTo(this.rightClickMenu,
                        "cardinal_texture_north",
                        CompassEditorElement.class,
                        null,
                        consumes -> consumes.getElement().northCardinalTexture,
                        (editorElement, supplier) -> editorElement.getElement().northCardinalTexture = supplier,
                        Component.translatable("spiffyhud.elements.compass.cardinal.text.texture.north"),
                        true, null, true, true, true)
                .setStackable(false)
                .setTooltipSupplier((menu, entry) -> UITooltip.of(LocalizationUtils.splitLocalizedLines("spiffyhud.elements.compass.cardinal.text.texture.north.desc")))
                .setIcon(ContextMenu.IconFactory.getIcon("image"));

        this.addImageResourceChooserContextMenuEntryTo(this.rightClickMenu,
                        "cardinal_texture_east",
                        CompassEditorElement.class,
                        null,
                        consumes -> consumes.getElement().eastCardinalTexture,
                        (editorElement, supplier) -> editorElement.getElement().eastCardinalTexture = supplier,
                        Component.translatable("spiffyhud.elements.compass.cardinal.text.texture.east"),
                        true, null, true, true, true)
                .setStackable(false)
                .setTooltipSupplier((menu, entry) -> UITooltip.of(LocalizationUtils.splitLocalizedLines("spiffyhud.elements.compass.cardinal.text.texture.east.desc")))
                .setIcon(ContextMenu.IconFactory.getIcon("image"));

        this.addImageResourceChooserContextMenuEntryTo(this.rightClickMenu,
                        "cardinal_texture_south",
                        CompassEditorElement.class,
                        null,
                        consumes -> consumes.getElement().southCardinalTexture,
                        (editorElement, supplier) -> editorElement.getElement().southCardinalTexture = supplier,
                        Component.translatable("spiffyhud.elements.compass.cardinal.text.texture.south"),
                        true, null, true, true, true)
                .setStackable(false)
                .setTooltipSupplier((menu, entry) -> UITooltip.of(LocalizationUtils.splitLocalizedLines("spiffyhud.elements.compass.cardinal.text.texture.south.desc")))
                .setIcon(ContextMenu.IconFactory.getIcon("image"));

        this.addImageResourceChooserContextMenuEntryTo(this.rightClickMenu,
                        "cardinal_texture_west",
                        CompassEditorElement.class,
                        null,
                        consumes -> consumes.getElement().westCardinalTexture,
                        (editorElement, supplier) -> editorElement.getElement().westCardinalTexture = supplier,
                        Component.translatable("spiffyhud.elements.compass.cardinal.text.texture.west"),
                        true, null, true, true, true)
                .setStackable(false)
                .setTooltipSupplier((menu, entry) -> UITooltip.of(LocalizationUtils.splitLocalizedLines("spiffyhud.elements.compass.cardinal.text.texture.west.desc")))
                .setIcon(ContextMenu.IconFactory.getIcon("image"));

        this.addToggleContextMenuEntryTo(this.rightClickMenu, "cardinal_outline",
                        CompassEditorElement.class,
                        consumes -> consumes.getElement().cardinalOutlineEnabled,
                        (editorElement, value) -> editorElement.getElement().cardinalOutlineEnabled = value,
                        "spiffyhud.elements.compass.cardinal.text.outline")
                .setStackable(false);

        this.rightClickMenu.addSeparatorEntry("separator_after_cardinal");

        this.addToggleContextMenuEntryTo(this.rightClickMenu, "degree_numbers_enabled",
                        CompassEditorElement.class,
                        consumes -> consumes.getElement().degreeNumbersEnabled,
                        (editorElement, value) -> editorElement.getElement().degreeNumbersEnabled = value,
                        "spiffyhud.elements.compass.degrees.text.enabled")
                .setStackable(false);

        this.addColorInput("degree_text_color", Component.translatable("spiffyhud.elements.compass.degrees.text.color"), CompassElement.DEFAULT_NUMBER_TEXT_COLOR_STRING);

        this.addStringInputContextMenuEntryTo(this.rightClickMenu, "degree_text_scale",
                        CompassEditorElement.class,
                        consumes -> consumes.getElement().degreeTextScale,
                        (editorElement, value) -> editorElement.getElement().degreeTextScale = (value == null || value.isBlank()) ? CompassElement.DEFAULT_TEXT_SCALE_STRING : value,
                        null, false, true,
                        Component.translatable("spiffyhud.elements.compass.degrees.text.scale"),
                        true, CompassElement.DEFAULT_TEXT_SCALE_STRING, null, null)
                .setStackable(false)
                .setTooltipSupplier((menu, entry) -> UITooltip.of(LocalizationUtils.splitLocalizedLines("spiffyhud.elements.compass.degrees.text.scale.desc")));

        this.addStringInputContextMenuEntryTo(this.rightClickMenu, "degree_text_y_offset",
                        CompassEditorElement.class,
                        consumes -> consumes.getElement().degreeTextYOffset,
                        (editorElement, value) -> editorElement.getElement().degreeTextYOffset = (value == null || value.isBlank()) ? CompassElement.DEFAULT_TEXT_OFFSET_STRING : value,
                        null, false, true,
                        Component.translatable("spiffyhud.elements.compass.degrees.text.y_offset"),
                        true, CompassElement.DEFAULT_TEXT_OFFSET_STRING, null, null)
                .setStackable(false)
                .setTooltipSupplier((menu, entry) -> UITooltip.of(LocalizationUtils.splitLocalizedLines("spiffyhud.elements.compass.degrees.text.y_offset.desc")));

        this.addToggleContextMenuEntryTo(this.rightClickMenu, "degree_outline",
                        CompassEditorElement.class,
                        consumes -> consumes.getElement().degreeOutlineEnabled,
                        (editorElement, value) -> editorElement.getElement().degreeOutlineEnabled = value,
                        "spiffyhud.elements.compass.degrees.text.outline")
                .setStackable(false);

        this.rightClickMenu.addSeparatorEntry("separator_after_degree");

        this.addToggleContextMenuEntryTo(this.rightClickMenu, "death_pointer_enabled",
                        CompassEditorElement.class,
                        consumes -> consumes.getElement().deathPointerEnabled,
                        (editorElement, value) -> editorElement.getElement().deathPointerEnabled = value,
                        "spiffyhud.elements.compass.death_pointer.enabled")
                .setStackable(false);

        this.addColorInput("death_pointer_color", Component.translatable("spiffyhud.elements.compass.death_pointer.color"), CompassElement.DEFAULT_DEATH_POINTER_COLOR_STRING)
                .setTooltipSupplier((menu, entry) -> UITooltip.of(LocalizationUtils.splitLocalizedLines("spiffyhud.elements.compass.death_pointer.color.desc")));

        this.addStringInputContextMenuEntryTo(this.rightClickMenu, "death_pointer_y_offset",
                        CompassEditorElement.class,
                        consumes -> consumes.getElement().deathPointerYOffset,
                        (editorElement, value) -> editorElement.getElement().deathPointerYOffset = (value == null || value.isBlank()) ? CompassElement.DEFAULT_TEXT_OFFSET_STRING : value,
                        null, false, true,
                        Component.translatable("spiffyhud.elements.compass.death_pointer.y_offset"),
                        true, CompassElement.DEFAULT_TEXT_OFFSET_STRING, null, null)
                .setStackable(false)
                .setTooltipSupplier((menu, entry) -> UITooltip.of(LocalizationUtils.splitLocalizedLines("spiffyhud.elements.compass.death_pointer.y_offset.desc")));

        this.addToggleContextMenuEntryTo(this.rightClickMenu, "death_pointer_label_enabled",
                        CompassEditorElement.class,
                        consumes -> consumes.getElement().deathPointerLabelEnabled,
                        (editorElement, value) -> editorElement.getElement().deathPointerLabelEnabled = value,
                        "spiffyhud.elements.compass.death_pointer.label.enabled")
                .setStackable(false)
                .setTooltipSupplier((menu, entry) -> UITooltip.of(LocalizationUtils.splitLocalizedLines("spiffyhud.elements.compass.death_pointer.label.enabled.desc")));

        this.addToggleContextMenuEntryTo(this.rightClickMenu, "death_pointer_label_outline_enabled",
                        CompassEditorElement.class,
                        consumes -> consumes.getElement().deathPointerLabelOutlineEnabled,
                        (editorElement, value) -> editorElement.getElement().deathPointerLabelOutlineEnabled = value,
                        "spiffyhud.elements.compass.death_pointer.label.outline")
                .setStackable(false)
                .setTooltipSupplier((menu, entry) -> UITooltip.of(LocalizationUtils.splitLocalizedLines("spiffyhud.elements.compass.death_pointer.label.outline.desc")));

        this.addStringInputContextMenuEntryTo(this.rightClickMenu, "death_pointer_label_scale",
                        CompassEditorElement.class,
                        consumes -> consumes.getElement().deathPointerLabelScale,
                        (editorElement, value) -> editorElement.getElement().deathPointerLabelScale = (value == null || value.isBlank()) ? CompassElement.DEFAULT_TEXT_SCALE_STRING : value,
                        null, false, true,
                        Component.translatable("spiffyhud.elements.compass.death_pointer.label.scale"),
                        true, CompassElement.DEFAULT_TEXT_SCALE_STRING, null, null)
                .setStackable(false)
                .setTooltipSupplier((menu, entry) -> UITooltip.of(LocalizationUtils.splitLocalizedLines("spiffyhud.elements.compass.death_pointer.label.scale.desc")));

        this.addStringInputContextMenuEntryTo(this.rightClickMenu, "death_pointer_label_x_offset",
                        CompassEditorElement.class,
                        consumes -> consumes.getElement().deathPointerLabelXOffset,
                        (editorElement, value) -> editorElement.getElement().deathPointerLabelXOffset = (value == null || value.isBlank()) ? CompassElement.DEFAULT_TEXT_OFFSET_STRING : value,
                        null, false, true,
                        Component.translatable("spiffyhud.elements.compass.death_pointer.label.x_offset"),
                        true, CompassElement.DEFAULT_TEXT_OFFSET_STRING, null, null)
                .setStackable(false)
                .setTooltipSupplier((menu, entry) -> UITooltip.of(LocalizationUtils.splitLocalizedLines("spiffyhud.elements.compass.death_pointer.label.x_offset.desc")));

        this.addStringInputContextMenuEntryTo(this.rightClickMenu, "death_pointer_label_y_offset",
                        CompassEditorElement.class,
                        consumes -> consumes.getElement().deathPointerLabelYOffset,
                        (editorElement, value) -> editorElement.getElement().deathPointerLabelYOffset = (value == null || value.isBlank()) ? CompassElement.DEFAULT_TEXT_OFFSET_STRING : value,
                        null, false, true,
                        Component.translatable("spiffyhud.elements.compass.death_pointer.label.y_offset"),
                        true, CompassElement.DEFAULT_TEXT_OFFSET_STRING, null, null)
                .setStackable(false)
                .setTooltipSupplier((menu, entry) -> UITooltip.of(LocalizationUtils.splitLocalizedLines("spiffyhud.elements.compass.death_pointer.label.y_offset.desc")));

        this.addImageResourceChooserContextMenuEntryTo(this.rightClickMenu,
                        "death_pointer_texture",
                        CompassEditorElement.class,
                        null,
                        consumes -> consumes.getElement().deathPointerTexture,
                        (editorElement, supplier) -> editorElement.getElement().deathPointerTexture = supplier,
                        Component.translatable("spiffyhud.elements.compass.death_pointer.texture"),
                        true, null, true, true, true)
                .setStackable(false)
                .setTooltipSupplier((menu, entry) -> UITooltip.of(LocalizationUtils.splitLocalizedLines("spiffyhud.elements.compass.death_pointer.texture.desc")))
                .setIcon(ContextMenu.IconFactory.getIcon("image"));

        this.rightClickMenu.addSeparatorEntry("separator_after_death_pointer");

        this.addToggleContextMenuEntryTo(this.rightClickMenu, "world_markers_enabled",
                        CompassEditorElement.class,
                        consumes -> consumes.getElement().worldMarkersEnabled,
                        (editorElement, value) -> editorElement.getElement().worldMarkersEnabled = value,
                        "spiffyhud.elements.compass.world_markers.enabled")
                .setStackable(false)
                .setTooltipSupplier((menu, entry) -> UITooltip.of(LocalizationUtils.splitLocalizedLines("spiffyhud.elements.compass.world_markers.enabled.desc")));

        this.addStringInputContextMenuEntryTo(this.rightClickMenu, "marker_dots_scale",
                        CompassEditorElement.class,
                        consumes -> consumes.getElement().markerDotScale,
                        (editorElement, value) -> editorElement.getElement().markerDotScale = (value == null || value.isBlank()) ? CompassElement.DEFAULT_DOT_SCALE_STRING : value,
                        null, false, true,
                        Component.translatable("spiffyhud.elements.compass.world_markers.dots.scale"),
                        true, CompassElement.DEFAULT_DOT_SCALE_STRING, null, null)
                .setStackable(false)
                .setTooltipSupplier((menu, entry) -> UITooltip.of(LocalizationUtils.splitLocalizedLines("spiffyhud.elements.compass.world_markers.dots.scale.desc")));

        this.addStringInputContextMenuEntryTo(this.rightClickMenu, "marker_dot_y_offset",
                        CompassEditorElement.class,
                        consumes -> consumes.getElement().markerDotYOffset,
                        (editorElement, value) -> editorElement.getElement().markerDotYOffset = (value == null || value.isBlank()) ? CompassElement.DEFAULT_TEXT_OFFSET_STRING : value,
                        null, false, true,
                        Component.translatable("spiffyhud.elements.compass.world_markers.dots.y_offset"),
                        true, CompassElement.DEFAULT_TEXT_OFFSET_STRING, null, null)
                .setStackable(false)
                .setTooltipSupplier((menu, entry) -> UITooltip.of(LocalizationUtils.splitLocalizedLines("spiffyhud.elements.compass.world_markers.dots.y_offset.desc")));

        this.addStringInputContextMenuEntryTo(this.rightClickMenu, "marker_needle_y_offset",
                        CompassEditorElement.class,
                        consumes -> consumes.getElement().markerNeedleYOffset,
                        (editorElement, value) -> editorElement.getElement().markerNeedleYOffset = (value == null || value.isBlank()) ? CompassElement.DEFAULT_TEXT_OFFSET_STRING : value,
                        null, false, true,
                        Component.translatable("spiffyhud.elements.compass.world_markers.needles.y_offset"),
                        true, CompassElement.DEFAULT_TEXT_OFFSET_STRING, null, null)
                .setStackable(false)
                .setTooltipSupplier((menu, entry) -> UITooltip.of(LocalizationUtils.splitLocalizedLines("spiffyhud.elements.compass.world_markers.needles.y_offset.desc")));

        this.addToggleContextMenuEntryTo(this.rightClickMenu, "marker_labels_enabled",
                        CompassEditorElement.class,
                        consumes -> consumes.getElement().markerLabelsEnabled,
                        (editorElement, value) -> editorElement.getElement().markerLabelsEnabled = value,
                        "spiffyhud.elements.compass.world_markers.labels.enabled")
                .setStackable(false)
                .setTooltipSupplier((menu, entry) -> UITooltip.of(LocalizationUtils.splitLocalizedLines("spiffyhud.elements.compass.world_markers.labels.enabled.desc")));

        this.addToggleContextMenuEntryTo(this.rightClickMenu, "marker_label_outline_enabled",
                        CompassEditorElement.class,
                        consumes -> consumes.getElement().markerLabelOutlineEnabled,
                        (editorElement, value) -> editorElement.getElement().markerLabelOutlineEnabled = value,
                        "spiffyhud.elements.compass.world_markers.labels.outline")
                .setStackable(false)
                .setTooltipSupplier((menu, entry) -> UITooltip.of(LocalizationUtils.splitLocalizedLines("spiffyhud.elements.compass.world_markers.labels.outline.desc")));

        this.addStringInputContextMenuEntryTo(this.rightClickMenu, "marker_label_scale",
                        CompassEditorElement.class,
                        consumes -> consumes.getElement().markerLabelScale,
                        (editorElement, value) -> editorElement.getElement().markerLabelScale = (value == null || value.isBlank()) ? CompassElement.DEFAULT_TEXT_SCALE_STRING : value,
                        null, false, true,
                        Component.translatable("spiffyhud.elements.compass.world_markers.labels.scale"),
                        true, CompassElement.DEFAULT_TEXT_SCALE_STRING, null, null)
                .setStackable(false)
                .setTooltipSupplier((menu, entry) -> UITooltip.of(LocalizationUtils.splitLocalizedLines("spiffyhud.elements.compass.world_markers.labels.scale.desc")));

        this.addStringInputContextMenuEntryTo(this.rightClickMenu, "marker_dot_label_x_offset",
                        CompassEditorElement.class,
                        consumes -> consumes.getElement().markerDotLabelXOffset,
                        (editorElement, value) -> editorElement.getElement().markerDotLabelXOffset = (value == null || value.isBlank()) ? CompassElement.DEFAULT_TEXT_OFFSET_STRING : value,
                        null, false, true,
                        Component.translatable("spiffyhud.elements.compass.world_markers.labels.dots.x_offset"),
                        true, CompassElement.DEFAULT_TEXT_OFFSET_STRING, null, null)
                .setStackable(false)
                .setTooltipSupplier((menu, entry) -> UITooltip.of(LocalizationUtils.splitLocalizedLines("spiffyhud.elements.compass.world_markers.labels.dots.x_offset.desc")));

        this.addStringInputContextMenuEntryTo(this.rightClickMenu, "marker_dot_label_y_offset",
                        CompassEditorElement.class,
                        consumes -> consumes.getElement().markerDotLabelYOffset,
                        (editorElement, value) -> editorElement.getElement().markerDotLabelYOffset = (value == null || value.isBlank()) ? CompassElement.DEFAULT_TEXT_OFFSET_STRING : value,
                        null, false, true,
                        Component.translatable("spiffyhud.elements.compass.world_markers.labels.dots.y_offset"),
                        true, CompassElement.DEFAULT_TEXT_OFFSET_STRING, null, null)
                .setStackable(false)
                .setTooltipSupplier((menu, entry) -> UITooltip.of(LocalizationUtils.splitLocalizedLines("spiffyhud.elements.compass.world_markers.labels.dots.y_offset.desc")));

        this.addStringInputContextMenuEntryTo(this.rightClickMenu, "marker_needle_label_x_offset",
                        CompassEditorElement.class,
                        consumes -> consumes.getElement().markerNeedleLabelXOffset,
                        (editorElement, value) -> editorElement.getElement().markerNeedleLabelXOffset = (value == null || value.isBlank()) ? CompassElement.DEFAULT_TEXT_OFFSET_STRING : value,
                        null, false, true,
                        Component.translatable("spiffyhud.elements.compass.world_markers.labels.needles.x_offset"),
                        true, CompassElement.DEFAULT_TEXT_OFFSET_STRING, null, null)
                .setStackable(false)
                .setTooltipSupplier((menu, entry) -> UITooltip.of(LocalizationUtils.splitLocalizedLines("spiffyhud.elements.compass.world_markers.labels.needles.x_offset.desc")));

        this.addStringInputContextMenuEntryTo(this.rightClickMenu, "marker_needle_label_y_offset",
                        CompassEditorElement.class,
                        consumes -> consumes.getElement().markerNeedleLabelYOffset,
                        (editorElement, value) -> editorElement.getElement().markerNeedleLabelYOffset = (value == null || value.isBlank()) ? CompassElement.DEFAULT_TEXT_OFFSET_STRING : value,
                        null, false, true,
                        Component.translatable("spiffyhud.elements.compass.world_markers.labels.needles.y_offset"),
                        true, CompassElement.DEFAULT_TEXT_OFFSET_STRING, null, null)
                .setStackable(false)
                .setTooltipSupplier((menu, entry) -> UITooltip.of(LocalizationUtils.splitLocalizedLines("spiffyhud.elements.compass.world_markers.labels.needles.y_offset.desc")));

        this.rightClickMenu.addSeparatorEntry("separator_before_world_markers_clear");

        this.rightClickMenu.addClickableEntry("world_markers_clear", Component.translatable("spiffyhud.elements.compass.world_markers.clear"), (menu, entry) -> {
                    this.rightClickMenu.closeMenu();
                    Dialogs.openMessageWithCallback(Component.translatable("spiffyhud.elements.compass.world_markers.clear.confirm"), MessageDialogStyle.WARNING, confirmed -> {
                        if (confirmed) {
                            this.clearMarkers();
                        }
                    });
                }).setStackable(false)
                .setTooltipSupplier((menu, entry) -> UITooltip.of(LocalizationUtils.splitLocalizedLines("spiffyhud.elements.compass.world_markers.clear.desc")));

        this.rightClickMenu.addSeparatorEntry("separator_before_xaero_waypoints");

        ContextMenu xaeroWaypointsMenu = new ContextMenu();
        this.rightClickMenu.addSubMenuEntry("xaero_waypoints", Component.translatable("spiffyhud.elements.compass.xaero_waypoints"), xaeroWaypointsMenu)
                .setStackable(false)
                .setTooltipSupplier((menu, entry) -> UITooltip.of(LocalizationUtils.splitLocalizedLines("spiffyhud.elements.compass.xaero_waypoints.desc")));

        this.addToggleContextMenuEntryTo(xaeroWaypointsMenu, "xaero_waypoints_enabled",
                        CompassEditorElement.class,
                        consumes -> consumes.getElement().xaeroWaypointsEnabled,
                        (editorElement, value) -> editorElement.getElement().xaeroWaypointsEnabled = value,
                        "spiffyhud.elements.compass.xaero_waypoints.enabled")
                .setStackable(false)
                .setTooltipSupplier((menu, entry) -> UITooltip.of(LocalizationUtils.splitLocalizedLines("spiffyhud.elements.compass.xaero_waypoints.enabled.desc")));

        this.addToggleContextMenuEntryTo(xaeroWaypointsMenu, "xaero_waypoint_symbols_enabled",
                        CompassEditorElement.class,
                        consumes -> consumes.getElement().xaeroWaypointSymbolsEnabled,
                        (editorElement, value) -> editorElement.getElement().xaeroWaypointSymbolsEnabled = value,
                        "spiffyhud.elements.compass.xaero_waypoints.symbols")
                .setStackable(false)
                .setTooltipSupplier((menu, entry) -> UITooltip.of(LocalizationUtils.splitLocalizedLines("spiffyhud.elements.compass.xaero_waypoints.symbols.desc")));

        this.addStringInputContextMenuEntryTo(xaeroWaypointsMenu, "xaero_waypoint_scale",
                        CompassEditorElement.class,
                        consumes -> consumes.getElement().xaeroWaypointScale,
                        (editorElement, value) -> editorElement.getElement().xaeroWaypointScale = (value == null || value.isBlank()) ? CompassElement.DEFAULT_DOT_SCALE_STRING : value,
                        null, false, true,
                        Component.translatable("spiffyhud.elements.compass.xaero_waypoints.scale"),
                        true, CompassElement.DEFAULT_DOT_SCALE_STRING, null, null)
                .setStackable(false)
                .setTooltipSupplier((menu, entry) -> UITooltip.of(LocalizationUtils.splitLocalizedLines("spiffyhud.elements.compass.xaero_waypoints.scale.desc")));

        this.addStringInputContextMenuEntryTo(xaeroWaypointsMenu, "xaero_waypoint_y_offset",
                        CompassEditorElement.class,
                        consumes -> consumes.getElement().xaeroWaypointYOffset,
                        (editorElement, value) -> editorElement.getElement().xaeroWaypointYOffset = (value == null || value.isBlank()) ? CompassElement.DEFAULT_TEXT_OFFSET_STRING : value,
                        null, false, true,
                        Component.translatable("spiffyhud.elements.compass.xaero_waypoints.y_offset"),
                        true, CompassElement.DEFAULT_TEXT_OFFSET_STRING, null, null)
                .setStackable(false)
                .setTooltipSupplier((menu, entry) -> UITooltip.of(LocalizationUtils.splitLocalizedLines("spiffyhud.elements.compass.xaero_waypoints.y_offset.desc")));

        xaeroWaypointsMenu.addSeparatorEntry("separator_before_xaero_waypoint_labels");

        this.addToggleContextMenuEntryTo(xaeroWaypointsMenu, "xaero_waypoint_labels_enabled",
                        CompassEditorElement.class,
                        consumes -> consumes.getElement().xaeroWaypointLabelsEnabled,
                        (editorElement, value) -> editorElement.getElement().xaeroWaypointLabelsEnabled = value,
                        "spiffyhud.elements.compass.xaero_waypoints.labels.enabled")
                .setStackable(false)
                .setTooltipSupplier((menu, entry) -> UITooltip.of(LocalizationUtils.splitLocalizedLines("spiffyhud.elements.compass.xaero_waypoints.labels.enabled.desc")));

        this.addToggleContextMenuEntryTo(xaeroWaypointsMenu, "xaero_waypoint_label_outline_enabled",
                        CompassEditorElement.class,
                        consumes -> consumes.getElement().xaeroWaypointLabelOutlineEnabled,
                        (editorElement, value) -> editorElement.getElement().xaeroWaypointLabelOutlineEnabled = value,
                        "spiffyhud.elements.compass.xaero_waypoints.labels.outline")
                .setStackable(false)
                .setTooltipSupplier((menu, entry) -> UITooltip.of(LocalizationUtils.splitLocalizedLines("spiffyhud.elements.compass.xaero_waypoints.labels.outline.desc")));

        this.addStringInputContextMenuEntryTo(xaeroWaypointsMenu, "xaero_waypoint_label_scale",
                        CompassEditorElement.class,
                        consumes -> consumes.getElement().xaeroWaypointLabelScale,
                        (editorElement, value) -> editorElement.getElement().xaeroWaypointLabelScale = (value == null || value.isBlank()) ? CompassElement.DEFAULT_TEXT_SCALE_STRING : value,
                        null, false, true,
                        Component.translatable("spiffyhud.elements.compass.xaero_waypoints.labels.scale"),
                        true, CompassElement.DEFAULT_TEXT_SCALE_STRING, null, null)
                .setStackable(false)
                .setTooltipSupplier((menu, entry) -> UITooltip.of(LocalizationUtils.splitLocalizedLines("spiffyhud.elements.compass.xaero_waypoints.labels.scale.desc")));

        this.addStringInputContextMenuEntryTo(xaeroWaypointsMenu, "xaero_waypoint_label_x_offset",
                        CompassEditorElement.class,
                        consumes -> consumes.getElement().xaeroWaypointLabelXOffset,
                        (editorElement, value) -> editorElement.getElement().xaeroWaypointLabelXOffset = (value == null || value.isBlank()) ? CompassElement.DEFAULT_TEXT_OFFSET_STRING : value,
                        null, false, true,
                        Component.translatable("spiffyhud.elements.compass.xaero_waypoints.labels.x_offset"),
                        true, CompassElement.DEFAULT_TEXT_OFFSET_STRING, null, null)
                .setStackable(false)
                .setTooltipSupplier((menu, entry) -> UITooltip.of(LocalizationUtils.splitLocalizedLines("spiffyhud.elements.compass.xaero_waypoints.labels.x_offset.desc")));

        this.addStringInputContextMenuEntryTo(xaeroWaypointsMenu, "xaero_waypoint_label_y_offset",
                        CompassEditorElement.class,
                        consumes -> consumes.getElement().xaeroWaypointLabelYOffset,
                        (editorElement, value) -> editorElement.getElement().xaeroWaypointLabelYOffset = (value == null || value.isBlank()) ? CompassElement.DEFAULT_TEXT_OFFSET_STRING : value,
                        null, false, true,
                        Component.translatable("spiffyhud.elements.compass.xaero_waypoints.labels.y_offset"),
                        true, CompassElement.DEFAULT_TEXT_OFFSET_STRING, null, null)
                .setStackable(false)
                .setTooltipSupplier((menu, entry) -> UITooltip.of(LocalizationUtils.splitLocalizedLines("spiffyhud.elements.compass.xaero_waypoints.labels.y_offset.desc")));

        this.rightClickMenu.addSeparatorEntry("separator_before_mob_dots_move_up_down");

        this.addToggleContextMenuEntryTo(this.rightClickMenu, "mob_dots_move_up_down",
                        CompassEditorElement.class,
                        consumes -> consumes.getElement().mobDotsMoveUpDown,
                        (editorElement, value) -> editorElement.getElement().mobDotsMoveUpDown = value,
                        "spiffyhud.elements.compass.mob_dots.vertical_movement")
                .setStackable(false)
                .setTooltipSupplier((menu, entry) -> UITooltip.of(LocalizationUtils.splitLocalizedLines("spiffyhud.elements.compass.mob_dots.vertical_movement.desc")));

        this.rightClickMenu.addSeparatorEntry("separator_before_hostile_dots_enabled");

        this.addToggleContextMenuEntryTo(this.rightClickMenu, "hostile_dots_enabled",
                        CompassEditorElement.class,
                        consumes -> consumes.getElement().hostileDotsEnabled,
                        (editorElement, value) -> editorElement.getElement().hostileDotsEnabled = value,
                        "spiffyhud.elements.compass.hostile_dots")
                .setStackable(false)
                .setTooltipSupplier((menu, entry) -> UITooltip.of(LocalizationUtils.splitLocalizedLines("spiffyhud.elements.compass.hostile_dots.desc")));

        this.addToggleContextMenuEntryTo(this.rightClickMenu, "hostile_dots_heads_enabled",
                        CompassEditorElement.class,
                        consumes -> consumes.getElement().hostileDotsShowHeads,
                        (editorElement, value) -> editorElement.getElement().hostileDotsShowHeads = value,
                        "spiffyhud.elements.compass.hostile_dots.heads")
                .setStackable(false)
                .setTooltipSupplier((menu, entry) -> UITooltip.of(LocalizationUtils.splitLocalizedLines("spiffyhud.elements.compass.hostile_dots.heads.desc")));

        this.addColorInput("hostile_dots_color", Component.translatable("spiffyhud.elements.compass.hostile_dots.color"), CompassElement.DEFAULT_HOSTILE_DOT_COLOR_STRING)
                .setTooltipSupplier((menu, entry) -> UITooltip.of(LocalizationUtils.splitLocalizedLines("spiffyhud.elements.compass.hostile_dots.color.desc")));

        this.addStringInputContextMenuEntryTo(this.rightClickMenu, "hostile_dots_scale",
                        CompassEditorElement.class,
                        consumes -> consumes.getElement().hostileDotScale,
                        (editorElement, value) -> editorElement.getElement().hostileDotScale = (value == null || value.isBlank()) ? CompassElement.DEFAULT_DOT_SCALE_STRING : value,
                        null, false, true,
                        Component.translatable("spiffyhud.elements.compass.hostile_dots.scale"),
                        true, CompassElement.DEFAULT_DOT_SCALE_STRING, null, null)
                .setStackable(false)
                .setTooltipSupplier((menu, entry) -> UITooltip.of(LocalizationUtils.splitLocalizedLines("spiffyhud.elements.compass.hostile_dots.scale.desc")));

        this.addStringInputContextMenuEntryTo(this.rightClickMenu, "hostile_dots_y_offset",
                        CompassEditorElement.class,
                        consumes -> consumes.getElement().hostileDotsYOffset,
                        (editorElement, value) -> editorElement.getElement().hostileDotsYOffset = (value == null || value.isBlank()) ? CompassElement.DEFAULT_TEXT_OFFSET_STRING : value,
                        null, false, true,
                        Component.translatable("spiffyhud.elements.compass.hostile_dots.y_offset"),
                        true, CompassElement.DEFAULT_TEXT_OFFSET_STRING, null, null)
                .setStackable(false)
                .setTooltipSupplier((menu, entry) -> UITooltip.of(LocalizationUtils.splitLocalizedLines("spiffyhud.elements.compass.hostile_dots.y_offset.desc")));

        this.addStringInputContextMenuEntryTo(this.rightClickMenu, "hostile_dots_range",
                        CompassEditorElement.class,
                        consumes -> consumes.getElement().hostileDotsRange,
                        (editorElement, value) -> editorElement.getElement().hostileDotsRange = (value == null || value.isBlank()) ? CompassElement.DEFAULT_HOSTILE_DOT_RANGE_STRING : value,
                        null, false, true,
                        Component.translatable("spiffyhud.elements.compass.hostile_dots.range"),
                        true, CompassElement.DEFAULT_HOSTILE_DOT_RANGE_STRING, null, null)
                .setStackable(false)
                .setTooltipSupplier((menu, entry) -> UITooltip.of(LocalizationUtils.splitLocalizedLines("spiffyhud.elements.compass.hostile_dots.range.desc")));

        this.addImageResourceChooserContextMenuEntryTo(this.rightClickMenu,
                        "hostile_dots_texture",
                        CompassEditorElement.class,
                        null,
                        consumes -> consumes.getElement().hostileDotTexture,
                        (editorElement, supplier) -> editorElement.getElement().hostileDotTexture = supplier,
                        Component.translatable("spiffyhud.elements.compass.hostile_dots.texture"),
                        true, null, true, true, true)
                .setStackable(false)
                .setTooltipSupplier((menu, entry) -> UITooltip.of(LocalizationUtils.splitLocalizedLines("spiffyhud.elements.compass.hostile_dots.texture.desc")))
                .setIcon(ContextMenu.IconFactory.getIcon("image"));

        this.rightClickMenu.addSeparatorEntry("separator_after_hostile_dots");

        this.addToggleContextMenuEntryTo(this.rightClickMenu, "passive_dots_enabled",
                        CompassEditorElement.class,
                        consumes -> consumes.getElement().passiveDotsEnabled,
                        (editorElement, value) -> editorElement.getElement().passiveDotsEnabled = value,
                        "spiffyhud.elements.compass.passive_dots")
                .setStackable(false)
                .setTooltipSupplier((menu, entry) -> UITooltip.of(LocalizationUtils.splitLocalizedLines("spiffyhud.elements.compass.passive_dots.desc")));

        this.addToggleContextMenuEntryTo(this.rightClickMenu, "passive_dots_heads_enabled",
                        CompassEditorElement.class,
                        consumes -> consumes.getElement().passiveDotsShowHeads,
                        (editorElement, value) -> editorElement.getElement().passiveDotsShowHeads = value,
                        "spiffyhud.elements.compass.passive_dots.heads")
                .setStackable(false)
                .setTooltipSupplier((menu, entry) -> UITooltip.of(LocalizationUtils.splitLocalizedLines("spiffyhud.elements.compass.passive_dots.heads.desc")));

        this.addColorInput("passive_dots_color", Component.translatable("spiffyhud.elements.compass.passive_dots.color"), CompassElement.DEFAULT_PASSIVE_DOT_COLOR_STRING)
                .setTooltipSupplier((menu, entry) -> UITooltip.of(LocalizationUtils.splitLocalizedLines("spiffyhud.elements.compass.passive_dots.color.desc")));

        this.addStringInputContextMenuEntryTo(this.rightClickMenu, "passive_dots_scale",
                        CompassEditorElement.class,
                        consumes -> consumes.getElement().passiveDotScale,
                        (editorElement, value) -> editorElement.getElement().passiveDotScale = (value == null || value.isBlank()) ? CompassElement.DEFAULT_DOT_SCALE_STRING : value,
                        null, false, true,
                        Component.translatable("spiffyhud.elements.compass.passive_dots.scale"),
                        true, CompassElement.DEFAULT_DOT_SCALE_STRING, null, null)
                .setStackable(false)
                .setTooltipSupplier((menu, entry) -> UITooltip.of(LocalizationUtils.splitLocalizedLines("spiffyhud.elements.compass.passive_dots.scale.desc")));

        this.addStringInputContextMenuEntryTo(this.rightClickMenu, "passive_dots_y_offset",
                        CompassEditorElement.class,
                        consumes -> consumes.getElement().passiveDotsYOffset,
                        (editorElement, value) -> editorElement.getElement().passiveDotsYOffset = (value == null || value.isBlank()) ? CompassElement.DEFAULT_TEXT_OFFSET_STRING : value,
                        null, false, true,
                        Component.translatable("spiffyhud.elements.compass.passive_dots.y_offset"),
                        true, CompassElement.DEFAULT_TEXT_OFFSET_STRING, null, null)
                .setStackable(false)
                .setTooltipSupplier((menu, entry) -> UITooltip.of(LocalizationUtils.splitLocalizedLines("spiffyhud.elements.compass.passive_dots.y_offset.desc")));

        this.addStringInputContextMenuEntryTo(this.rightClickMenu, "passive_dots_range",
                        CompassEditorElement.class,
                        consumes -> consumes.getElement().passiveDotsRange,
                        (editorElement, value) -> editorElement.getElement().passiveDotsRange = (value == null || value.isBlank()) ? CompassElement.DEFAULT_PASSIVE_DOT_RANGE_STRING : value,
                        null, false, true,
                        Component.translatable("spiffyhud.elements.compass.passive_dots.range"),
                        true, CompassElement.DEFAULT_PASSIVE_DOT_RANGE_STRING, null, null)
                .setStackable(false)
                .setTooltipSupplier((menu, entry) -> UITooltip.of(LocalizationUtils.splitLocalizedLines("spiffyhud.elements.compass.passive_dots.range.desc")));

        this.addImageResourceChooserContextMenuEntryTo(this.rightClickMenu,
                        "passive_dots_texture",
                        CompassEditorElement.class,
                        null,
                        consumes -> consumes.getElement().passiveDotTexture,
                        (editorElement, supplier) -> editorElement.getElement().passiveDotTexture = supplier,
                        Component.translatable("spiffyhud.elements.compass.passive_dots.texture"),
                        true, null, true, true, true)
                .setStackable(false)
                .setTooltipSupplier((menu, entry) -> UITooltip.of(LocalizationUtils.splitLocalizedLines("spiffyhud.elements.compass.passive_dots.texture.desc")))
                .setIcon(ContextMenu.IconFactory.getIcon("image"));

    }

    private ContextMenu.ClickableContextMenuEntry<?> addColorInput(String id, Component label, String defaultValue) {
        return this.addStringInputContextMenuEntryTo(this.rightClickMenu, id, CompassEditorElement.class,
                        consumes -> getElementValue(consumes, id),
                        (editorElement, value) -> setElementValue(editorElement, id, (value == null || value.isBlank()) ? defaultValue : value),
                        null, false, true, label, true, defaultValue, null, null)
                .setStackable(false);
    }

    private String getElementValue(CompassEditorElement consumes, String key) {
        CompassElement element = consumes.getElement();
        return switch (key) {
            case "background_color" -> element.backgroundColor;
            case "bar_color" -> element.barColor;
            case "cardinal_tick_color" -> element.cardinalTickColor;
            case "degree_tick_color" -> element.degreeTickColor;
            case "minor_tick_color" -> element.minorTickColor;
            case "cardinal_text_color" -> element.cardinalTextColor;
            case "number_text_color" -> element.numberTextColor;
            case "needle_color" -> element.needleColor;
            case "death_pointer_color" -> element.deathPointerColor;
            case "hostile_dots_color" -> element.hostileDotsColor;
            case "passive_dots_color" -> element.passiveDotsColor;
            default -> null;
        };
    }

    private void setElementValue(CompassEditorElement consumes, String key, String value) {
        CompassElement element = consumes.getElement();
        switch (key) {
            case "background_color" -> element.backgroundColor = value;
            case "bar_color" -> element.barColor = value;
            case "cardinal_tick_color" -> element.cardinalTickColor = value;
            case "degree_tick_color" -> element.degreeTickColor = value;
            case "minor_tick_color" -> element.minorTickColor = value;
            case "cardinal_text_color" -> element.cardinalTextColor = value;
            case "number_text_color" -> element.numberTextColor = value;
            case "needle_color" -> element.needleColor = value;
            case "death_pointer_color" -> element.deathPointerColor = value;
            case "hostile_dots_color" -> element.hostileDotsColor = value;
            case "passive_dots_color" -> element.passiveDotsColor = value;
            default -> {
            }
        }
    }

    public CompassElement getElement() {
        return (CompassElement) this.element;
    }

    public @NotNull List<MarkerData> getMarkers() {
        return this.getElement().getMarkers();
    }

    public boolean addMarker(@NotNull MarkerData marker) {
        return this.getElement().addMarker(marker);
    }

    public boolean editMarker(@NotNull String markerName, @NotNull Consumer<MarkerData> editor) {
        return this.getElement().editMarker(markerName, editor);
    }

    public boolean removeMarker(@NotNull String markerName) {
        return this.getElement().removeMarker(markerName);
    }

    public void clearMarkers() {
        this.getElement().clearMarkers();
    }

    public @NotNull String getMarkerGroupKey() {
        return this.getElement().getMarkerGroupKey();
    }

}
