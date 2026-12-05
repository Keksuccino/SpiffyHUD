package de.keksuccino.spiffyhud.customization.elements.minimap;

import de.keksuccino.fancymenu.customization.element.AbstractElement;
import de.keksuccino.fancymenu.customization.element.ElementBuilder;
import de.keksuccino.fancymenu.customization.element.SerializedElement;
import de.keksuccino.fancymenu.customization.layout.editor.LayoutEditorScreen;
import de.keksuccino.fancymenu.util.LocalizationUtils;
import de.keksuccino.spiffyhud.customization.SpiffyOverlayScreen;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class MinimapElementBuilder extends ElementBuilder<MinimapElement, MinimapEditorElement> {

    public MinimapElementBuilder() {
        super("spiffy_minimap");
    }

    @Override
    public @NotNull MinimapElement buildDefaultInstance() {
        MinimapElement element = new MinimapElement(this);
        element.baseWidth = 96;
        element.baseHeight = 96;
        return element;
    }

    @Override
    public MinimapElement deserializeElement(@NotNull SerializedElement serialized) {
        // All settings of the element are properties, which get loaded automatically
        return this.buildDefaultInstance();
    }

    @Override
    public @Nullable MinimapElement deserializeElementInternal(@NotNull SerializedElement serialized) {
        MinimapElement element = super.deserializeElementInternal(serialized);
        if (element != null) {
            // Fix for elements that have stay on screen disabled by default
            element.stayOnScreen = this.deserializeBoolean(element.stayOnScreen, serialized.getValue("stay_on_screen"));
            element.adoptDesignForMissingColors(key -> serialized.getValue(key) != null);
        }
        return element;
    }

    @Override
    protected SerializedElement serializeElement(@NotNull MinimapElement element, @NotNull SerializedElement serializeTo) {
        return serializeTo;
    }

    @Override
    public @NotNull MinimapEditorElement wrapIntoEditorElement(@NotNull MinimapElement element, @NotNull LayoutEditorScreen editor) {
        return new MinimapEditorElement(element, editor);
    }

    @Override
    public @NotNull Component getDisplayName(@Nullable AbstractElement element) {
        return Component.translatable("spiffyhud.elements.minimap");
    }

    @Override
    public @Nullable Component[] getDescription(@Nullable AbstractElement element) {
        return LocalizationUtils.splitLocalizedLines("spiffyhud.elements.minimap.desc");
    }

    @Override
    public boolean shouldShowUpInEditorElementMenu(@NotNull LayoutEditorScreen editor) {
        return (editor.layoutTargetScreen instanceof SpiffyOverlayScreen);
    }

}
