package de.keksuccino.spiffyhud.util.rendering;

import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fStack;
import org.joml.Matrix3x2fc;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class OverlayRenderPoseTest {

    private static final float DELTA = 1.0E-5F;

    @Test
    void chatOffsetOfOtherModsGetsDropped() {
        Matrix3x2fStack poseStack = new Matrix3x2fStack(16);
        OverlayRenderPose overlayPose = new OverlayRenderPose();
        overlayPose.capture(poseStack);
        moveChat(poseStack);
        poseStack.pushMatrix();
        overlayPose.apply(poseStack);
        assertMatrixEquals(new Matrix3x2f(), poseStack);
    }

    @Test
    void transformsAppliedBeforeHudRenderingGetKept() {
        Matrix3x2fStack poseStack = new Matrix3x2fStack(16);
        poseStack.translate(10.0F, 5.0F);
        poseStack.scale(2.0F);
        Matrix3x2f basePose = new Matrix3x2f(poseStack);
        OverlayRenderPose overlayPose = new OverlayRenderPose();
        overlayPose.capture(poseStack);
        moveChat(poseStack);
        poseStack.scale(1.5F, 0.5F);
        poseStack.pushMatrix();
        overlayPose.apply(poseStack);
        assertMatrixEquals(basePose, poseStack);
    }

    @Test
    void onlyTheTopPoseGetsReplaced() {
        Matrix3x2fStack poseStack = new Matrix3x2fStack(16);
        OverlayRenderPose overlayPose = new OverlayRenderPose();
        overlayPose.capture(poseStack);
        moveChat(poseStack);
        Matrix3x2f chatPose = new Matrix3x2f(poseStack);
        poseStack.pushMatrix();
        overlayPose.apply(poseStack);
        poseStack.popMatrix();
        assertMatrixEquals(chatPose, poseStack);
    }

    @Test
    void latestCaptureGetsApplied() {
        Matrix3x2fStack poseStack = new Matrix3x2fStack(16);
        OverlayRenderPose overlayPose = new OverlayRenderPose();
        poseStack.pushMatrix();
        poseStack.translate(7.0F, 3.0F);
        overlayPose.capture(poseStack);
        poseStack.popMatrix();
        overlayPose.capture(poseStack);
        moveChat(poseStack);
        poseStack.pushMatrix();
        overlayPose.apply(poseStack);
        assertMatrixEquals(new Matrix3x2f(), poseStack);
    }

    /**
     * Moves the chat like Raised does it.
     */
    private static void moveChat(Matrix3x2fStack poseStack) {
        poseStack.pushMatrix();
        poseStack.translate(40.0F, -25.0F);
    }

    private static void assertMatrixEquals(Matrix3x2fc expected, Matrix3x2f actual) {
        assertTrue(actual.equals(expected, DELTA), () -> "Expected:\n" + expected + "but was:\n" + actual);
    }

}
