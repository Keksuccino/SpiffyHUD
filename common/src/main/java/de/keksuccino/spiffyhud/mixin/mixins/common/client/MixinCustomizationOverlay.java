package de.keksuccino.spiffyhud.mixin.mixins.common.client;

import de.keksuccino.fancymenu.customization.overlay.CustomizationOverlay;
import de.keksuccino.fancymenu.events.screen.InitOrResizeScreenCompletedEvent;
import de.keksuccino.spiffyhud.customization.SpiffyOverlayScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CustomizationOverlay.class)
public class MixinCustomizationOverlay {

    /**
     * @reason The HUD overlay screen never shows the customization overlay, so its (re-)initialization must not rebuild the overlay.
     * The HUD gets re-initialized in the background while a real screen is open, for example by "Update Screen" actions of HUD layouts.
     * Rebuilding the overlay then would close the open menu bar dropdowns of the real screen and build the new menu bar for the HUD overlay
     * screen, because the HUD overlay screen is temporarily set as current screen while it initializes.
     */
    @Inject(method = "onInitScreenPost", at = @At("HEAD"), cancellable = true, remap = false)
    private void cancel_onInitScreenPost_Spiffy(InitOrResizeScreenCompletedEvent e, CallbackInfo info) {
        if ((e.getScreen() instanceof SpiffyOverlayScreen s) && !s.showFancyMenuOverlay) {
            info.cancel();
        }
    }

}
