package de.keksuccino.spiffyhud.mixin.mixins.fabric.client;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import de.keksuccino.spiffyhud.customization.VanillaHudElements;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.spectator.SpectatorGui;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// The HUD of Fabric/Vanilla extracts the spectator hotbar and its action text through this method.
// NeoForge's HUD layers call both parts directly instead (see the NeoForge MixinGui), so this mixin is Fabric-only.
@Mixin(SpectatorGui.class)
public class MixinSpectatorGui {

    /**
     * @reason Hide the spectator hotbar when the hotbar is hidden by Spiffy HUD.
     */
    @WrapWithCondition(method = "extractRenderState", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/spectator/SpectatorGui;extractHotbar(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V"))
    private boolean wrap_extractHotbar_in_extractRenderState_Spiffy(SpectatorGui instance, GuiGraphicsExtractor graphics) {
        return !VanillaHudElements.isHidden(VanillaHudElements.HOTBAR_IDENTIFIER);
    }

    /**
     * @reason Hide the spectator action text (the name of the selected spectator menu item) when the selected item name is hidden by Spiffy HUD.
     */
    @WrapWithCondition(method = "extractRenderState", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/spectator/SpectatorGui;extractAction(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V"))
    private boolean wrap_extractAction_in_extractRenderState_Spiffy(SpectatorGui instance, GuiGraphicsExtractor graphics) {
        return !VanillaHudElements.isHidden(VanillaHudElements.SELECTED_ITEM_NAME_IDENTIFIER);
    }

}
