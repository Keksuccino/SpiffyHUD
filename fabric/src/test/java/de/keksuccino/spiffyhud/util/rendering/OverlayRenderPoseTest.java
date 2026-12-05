package de.keksuccino.spiffyhud.util.rendering;

import com.mojang.blaze3d.vertex.PoseStack;
import org.joml.Matrix3f;
import org.joml.Matrix3fc;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class OverlayRenderPoseTest {

    private static final float DELTA = 1.0E-5F;

    @Test
    void chatOffsetOfOtherModsGetsDropped() {
        PoseStack poseStack = new PoseStack();
        OverlayRenderPose overlayPose = new OverlayRenderPose();
        overlayPose.capture(poseStack);
        moveChat(poseStack);
        poseStack.pushPose();
        overlayPose.apply(poseStack);
        assertMatrixEquals(new Matrix4f(), poseStack.last().pose());
        assertMatrixEquals(new Matrix3f(), poseStack.last().normal());
    }

    @Test
    void layerDepthGetsKept() {
        PoseStack poseStack = new PoseStack();
        OverlayRenderPose overlayPose = new OverlayRenderPose();
        overlayPose.capture(poseStack);
        poseStack.pushPose();
        poseStack.translate(0.0F, 0.0F, 2600.0F); // Vanilla separates the HUD layers before the chat by Z
        moveChat(poseStack);
        poseStack.pushPose();
        overlayPose.apply(poseStack);
        assertMatrixEquals(new Matrix4f().translation(0.0F, 0.0F, 2600.0F), poseStack.last().pose());
    }

    @Test
    void transformsAppliedBeforeHudRenderingGetKept() {
        PoseStack poseStack = new PoseStack();
        poseStack.translate(10.0F, 5.0F, 50.0F);
        poseStack.scale(2.0F, 2.0F, 2.0F);
        Matrix4f basePose = new Matrix4f(poseStack.last().pose());
        Matrix3f baseNormal = new Matrix3f(poseStack.last().normal());
        OverlayRenderPose overlayPose = new OverlayRenderPose();
        overlayPose.capture(poseStack);
        poseStack.pushPose();
        poseStack.translate(0.0F, 0.0F, 600.0F);
        moveChat(poseStack);
        poseStack.scale(1.5F, 0.5F, 1.0F);
        poseStack.pushPose();
        overlayPose.apply(poseStack);
        assertMatrixEquals(basePose.translate(0.0F, 0.0F, 600.0F), poseStack.last().pose());
        assertMatrixEquals(baseNormal, poseStack.last().normal());
    }

    @Test
    void onlyTheTopPoseGetsReplaced() {
        PoseStack poseStack = new PoseStack();
        OverlayRenderPose overlayPose = new OverlayRenderPose();
        overlayPose.capture(poseStack);
        moveChat(poseStack);
        Matrix4f chatPose = new Matrix4f(poseStack.last().pose());
        poseStack.pushPose();
        overlayPose.apply(poseStack);
        poseStack.popPose();
        assertMatrixEquals(chatPose, poseStack.last().pose());
    }

    @Test
    void latestCaptureGetsApplied() {
        PoseStack poseStack = new PoseStack();
        OverlayRenderPose overlayPose = new OverlayRenderPose();
        poseStack.pushPose();
        poseStack.translate(7.0F, 3.0F, 0.0F);
        overlayPose.capture(poseStack);
        poseStack.popPose();
        overlayPose.capture(poseStack);
        moveChat(poseStack);
        poseStack.pushPose();
        overlayPose.apply(poseStack);
        assertMatrixEquals(new Matrix4f(), poseStack.last().pose());
    }

    /**
     * Moves the chat like Raised does it.
     */
    private static void moveChat(PoseStack poseStack) {
        poseStack.pushPose();
        poseStack.translate(40.0F, -25.0F, 0.0F);
    }

    private static void assertMatrixEquals(Matrix4fc expected, Matrix4f actual) {
        assertTrue(actual.equals(expected, DELTA), () -> "Expected:\n" + expected + "but was:\n" + actual);
    }

    private static void assertMatrixEquals(Matrix3fc expected, Matrix3f actual) {
        assertTrue(actual.equals(expected, DELTA), () -> "Expected:\n" + expected + "but was:\n" + actual);
    }

}
