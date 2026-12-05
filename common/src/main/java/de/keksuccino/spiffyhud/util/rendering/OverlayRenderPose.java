package de.keksuccino.spiffyhud.util.rendering;

import com.mojang.blaze3d.vertex.PoseStack;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * Keeps the Spiffy HUD overlay in place when other mods move the Vanilla HUD element it gets rendered with.<br>
 * The overlay gets rendered at the start of the chat rendering. Mods like Raised move the chat by translating the pose right before
 * that, which would move the whole overlay with the chat. So the overlay gets rendered with the pose from the start of HUD rendering instead.
 */
public class OverlayRenderPose {

    private final Matrix4f pose = new Matrix4f();
    private final Matrix3f normal = new Matrix3f();

    /**
     * Remembers the current pose of the stack. Call this at the start of HUD rendering.
     */
    public void capture(@NotNull PoseStack poseStack) {
        PoseStack.Pose last = poseStack.last();
        this.pose.set(last.pose());
        this.normal.set(last.normal());
    }

    /**
     * Replaces the current pose of the stack with the captured one, but keeps its Z translation.
     * Vanilla separates its HUD layers by Z, so the overlay has to stay at the depth of the layer it gets rendered in.<br>
     * Push the stack before calling this and pop it after rendering the overlay.
     */
    public void apply(@NotNull PoseStack poseStack) {
        PoseStack.Pose last = poseStack.last();
        float layerDepth = last.pose().m32();
        last.pose().set(this.pose).m32(layerDepth);
        last.normal().set(this.normal);
    }

}
