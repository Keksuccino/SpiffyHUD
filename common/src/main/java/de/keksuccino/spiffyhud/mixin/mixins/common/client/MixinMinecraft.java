package de.keksuccino.spiffyhud.mixin.mixins.common.client;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import de.keksuccino.spiffyhud.customization.SpiffyGui;
import de.keksuccino.spiffyhud.customization.elements.chatcustomizer.ChatCustomizerHandler;
import de.keksuccino.spiffyhud.util.death.DeathPointStorage;
import de.keksuccino.spiffyhud.util.player.CameraRotationObserver;
import de.keksuccino.spiffyhud.util.player.PlayerPositionObserver;
import de.keksuccino.spiffyhud.util.window.OffscreenTestClient;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class MixinMinecraft {

    /** @reason Keeps the game window hidden in the dev-only off-screen test client mode (see OffscreenTestClient and TESTING_GUIDELINES.md). */
    @WrapWithCondition(method = "<init>", at = @At(value = "INVOKE", target = "Lorg/lwjgl/glfw/GLFW;glfwShowWindow(J)V", remap = false))
    private boolean cancel_glfwShowWindow_Spiffy(long window) {
        return !OffscreenTestClient.isEnabled();
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void head_tick_Spiffy(CallbackInfo info) {
        if ((Minecraft.getInstance().level != null) && (Minecraft.getInstance().player != null)) {
            CameraRotationObserver.tick();
            PlayerPositionObserver.tick();
            ChatCustomizerHandler.tick();
            DeathPointStorage.tick(Minecraft.getInstance().player);
            SpiffyGui.INSTANCE.tick();
        }
    }

    @Inject(method = "resizeGui", at = @At("RETURN"))
    private void after_resizeGui_Spiffy(CallbackInfo info) {
        if ((Minecraft.getInstance().level != null) && (Minecraft.getInstance().player != null)) {
            SpiffyGui.INSTANCE.onResize();
        }
    }

}
