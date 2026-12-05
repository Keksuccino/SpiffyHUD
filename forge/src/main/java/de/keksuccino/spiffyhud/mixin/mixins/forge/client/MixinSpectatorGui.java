package de.keksuccino.spiffyhud.mixin.mixins.forge.client;

import de.keksuccino.spiffyhud.customization.VanillaHudElements;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.spectator.SpectatorGui;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SpectatorGui.class)
public class MixinSpectatorGui {

    /**
     * @reason Hides the spectator hotbar if the hotbar is hidden in Spiffy HUD. This only skips the hotbar itself, so the events of Forge's hotbar overlay still fire.
     */
    @Inject(method = "renderHotbar", at = @At("HEAD"), cancellable = true)
    private void before_renderHotbar_Spiffy(GuiGraphics graphics, CallbackInfo info) {
        if (VanillaHudElements.isHidden(VanillaHudElements.HOTBAR_IDENTIFIER)) info.cancel();
    }

}
