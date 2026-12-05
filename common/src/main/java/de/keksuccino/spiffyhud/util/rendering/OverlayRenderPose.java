package de.keksuccino.spiffyhud.util.rendering;

import org.jetbrains.annotations.NotNull;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fStack;

/**
 * Keeps the Spiffy HUD overlay in place when other mods move the Vanilla HUD element it gets rendered with.<br>
 * The overlay gets rendered at the start of the chat rendering. Mods like Raised move the chat by translating the pose right before
 * that, which would move the whole overlay with the chat. So the overlay gets rendered with the pose from the start of HUD rendering instead.
 */
public class OverlayRenderPose {

    private final Matrix3x2f pose = new Matrix3x2f();

    /**
     * Remembers the current pose of the stack. Call this at the start of HUD rendering.
     */
    public void capture(@NotNull Matrix3x2fStack poseStack) {
        this.pose.set(poseStack);
    }

    /**
     * Replaces the current pose of the stack with the captured one.<br>
     * Push the stack before calling this and pop it after rendering the overlay.
     */
    public void apply(@NotNull Matrix3x2fStack poseStack) {
        poseStack.set(this.pose);
    }

}
