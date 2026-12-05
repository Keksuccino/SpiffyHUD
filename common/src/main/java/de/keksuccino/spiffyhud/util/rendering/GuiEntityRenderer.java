package de.keksuccino.spiffyhud.util.rendering;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Matrix4f;
import com.mojang.math.Quaternion;
import com.mojang.math.Vector3f;
import com.mojang.math.Vector4f;
import de.keksuccino.fancymenu.util.rendering.gui.GuiGraphics;
import de.keksuccino.fancymenu.util.rendering.gui.GuiMatrix4f;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import org.jetbrains.annotations.NotNull;

public class GuiEntityRenderer {

    private static final float DEFAULT_FACING = 180.0f; // Default inventory facing
    private static final float MAX_BODY_DELTA = 30.0f;    // Body rotation cap relative to default
    private static final float MAX_HEAD_DELTA = 30.0f;    // Head rotation cap relative to rendered body

    // Instance fields to track rendered rotations.
    // For body rotation:
    private float lastOriginalBodyRotation = Float.NaN;
    private float renderedBodyRotation = DEFAULT_FACING;
    // For head rotation:
    private float lastOriginalHeadRotation = Float.NaN;
    private float renderedHeadRotation = DEFAULT_FACING;

    /**
     * Renders a living entity into a GUI box.
     * <p>
     * The entity is scaled using its bounding dimensions from Pose.STANDING so that its bounding box fits
     * entirely within the target box defined by (posX, posY, boxWidth, boxHeight) and is centered.
     * <p>
     * The rendered body rotation is updated by applying only the incremental difference (delta)
     * from the previous original body rotation value, then clamped to lie within ±30° of DEFAULT_FACING.
     * The head rotation is similarly updated based on the incremental change, but then clamped to within ±30°
     * relative to the rendered body rotation. This prevents either from drifting too far, even if the original
     * rotations continue to increase.
     * After rendering, the entity's original rotations are restored.
     *
     * @param graphics  the GUI graphics context used for rendering
     * @param posX      the x-coordinate of the top-left corner of the target box
     * @param posY      the y-coordinate of the top-left corner of the target box
     * @param boxWidth  the width of the target box (in pixels)
     * @param boxHeight the height of the target box (in pixels)
     * @param opacity   the opacity of the rendered entity (0.0 = fully transparent, 1.0 = fully opaque)
     * @param entity    the LivingEntity to render
     */
    public void renderEntity(GuiGraphics graphics, int posX, int posY, int boxWidth, int boxHeight, float opacity, LivingEntity entity) {

        // Obtain the entity's bounding dimensions using Pose.STANDING.
        EntityDimensions dimensions = entity.getDimensions(Pose.STANDING);
        // Compute scale factors so that the entity's bounding box fits entirely within the target box.
        float scaleFromWidth = (float) boxWidth / dimensions.width;
        float scaleFromHeight = (float) boxHeight / dimensions.height;
        float uniformScale = Math.min(scaleFromWidth, scaleFromHeight);

        // Save original rotation values for later restoration.
        float origYBodyRot = entity.yBodyRot;
        float origYRot = entity.getYRot();
        float origXRot = entity.getXRot();
        float origYHeadRot = entity.yHeadRot;
        float origYHeadRotO = entity.yHeadRotO;

        // ----- Update Body Rotation Using Delta and Clamp -----
        float currentOriginalBody = origYBodyRot;
        if (Float.isNaN(lastOriginalBodyRotation)) {
            lastOriginalBodyRotation = currentOriginalBody;
            renderedBodyRotation = currentOriginalBody;
        }
        // Compute the incremental difference (wrapped properly).
        float bodyDelta = Mth.wrapDegrees(currentOriginalBody - lastOriginalBodyRotation);
        renderedBodyRotation += bodyDelta;
        // Clamp the rendered body rotation to within DEFAULT_FACING ± MAX_BODY_DELTA.
        renderedBodyRotation = Mth.clamp(renderedBodyRotation, DEFAULT_FACING - MAX_BODY_DELTA, DEFAULT_FACING + MAX_BODY_DELTA);
        lastOriginalBodyRotation = currentOriginalBody;
        // Override the entity's body rotation for rendering.
        entity.yBodyRot = renderedBodyRotation;

        // ----- Update Head Rotation Using Delta and Clamp Relative to Body -----
        float currentOriginalHead = origYHeadRot;
        if (Float.isNaN(lastOriginalHeadRotation)) {
            lastOriginalHeadRotation = currentOriginalHead;
            renderedHeadRotation = currentOriginalHead;
        }
        float headDelta = Mth.wrapDegrees(currentOriginalHead - lastOriginalHeadRotation);
        float newRenderedHead = renderedHeadRotation + headDelta;
        // Clamp the head rotation so it stays within ±MAX_HEAD_DELTA of the rendered body rotation.
        newRenderedHead = Mth.clamp(newRenderedHead, renderedBodyRotation - MAX_HEAD_DELTA, renderedBodyRotation + MAX_HEAD_DELTA);
        lastOriginalHeadRotation = currentOriginalHead;
        renderedHeadRotation = newRenderedHead;
        // Override the entity's head rotation.
        entity.yHeadRot = newRenderedHead;
        entity.yHeadRotO = newRenderedHead;
        entity.setYRot(newRenderedHead);

        // ----- Transformation and Rendering -----
        graphics.pose().pushPose();
        // Translate to the center of the target box.
        graphics.pose().translate(posX + boxWidth / 2.0, posY + boxHeight / 2.0, 50.0);
        // Apply uniform scaling (note: negative on Z to mirror correctly).
        graphics.pose().mulPoseMatrix(new GuiMatrix4f().scaling(uniformScale, uniformScale, -uniformScale));
        // Apply a base rotation: rotate 180° about the Z-axis so the entity faces the viewer.
        Quaternion baseRotation = new Quaternion(new Vector3f(0.0f, 0.0f, 1.0f), (float) Math.PI, false);
        graphics.pose().mulPose(baseRotation);
        // Shift upward so that the entity's bounding box is vertically centered.
        // Since the pivot is at the feet, translate upward by half of the entity's height.
        graphics.pose().translate(0.0, -(dimensions.height / 2.0f), 0.0);

        // Setup lighting for GUI entity rendering.
        Lighting.setupForEntityInInventory();
        // Enable blending and set the shader color with the desired opacity.
        RenderSystem.enableBlend();
        graphics.setColor(1.0f, 1.0f, 1.0f, opacity);

        renderEntityAtCurrentPose(graphics, entity);
        graphics.pose().popPose();
        Lighting.setupFor3DItems();
        graphics.setColor(1.0f, 1.0f, 1.0f, 1.0f);

        // Restore the entity's original rotation values.
        entity.yBodyRot = origYBodyRot;
        entity.setYRot(origYRot);
        entity.setXRot(origXRot);
        entity.yHeadRot = origYHeadRot;
        entity.yHeadRotO = origYHeadRotO;

    }

    /**
     * Renders the entity at the origin of the current pose of the given graphics, without a shadow and at full brightness,
     * and draws it right away.
     * <p>
     * Render types with view offset Z layering (armor, armor trims, armor glint, elytra) scale the model-view matrix by
     * a tiny amount, which pulls their geometry slightly towards the camera in the world, where the camera is the origin
     * of that matrix. In the GUI, the model-view matrix only holds the GUI depth translation, so the scale gets applied
     * around the GUI origin instead and moves that geometry away from the rest of the entity, by a fraction of its absolute
     * GUI position. HUD layers sit at high Z levels, so armor would end up visibly behind the body of small entities.
     * That's why the absolute GUI translation of the pose gets moved into the model-view matrix while rendering, so the scale
     * gets applied around the entity itself. Everything has to be drawn before the model-view matrix gets restored.
     */
    public static void renderEntityAtCurrentPose(@NotNull GuiGraphics graphics, @NotNull Entity entity) {

        // Draw everything that is still batched first, so it doesn't get drawn with the changed model-view matrix.
        graphics.flush();

        Matrix4f poseMatrix = graphics.pose().last().pose();
        Vector4f guiTranslation = new Vector4f(0.0f, 0.0f, 0.0f, 1.0f);
        guiTranslation.transform(poseMatrix);
        // Matrix4f#translate adds to the translation part of the matrix, so this sets it to zero.
        poseMatrix.translate(new Vector3f(-guiTranslation.x(), -guiTranslation.y(), -guiTranslation.z()));
        PoseStack modelViewStack = RenderSystem.getModelViewStack();
        modelViewStack.pushPose();
        modelViewStack.translate(guiTranslation.x(), guiTranslation.y(), guiTranslation.z());
        RenderSystem.applyModelViewMatrix();

        EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        dispatcher.setRenderShadow(false);
        RenderSystem.runAsFancy(() -> dispatcher.render(entity, 0.0, 0.0, 0.0, 0.0f, 1.0f, graphics.pose(), graphics.bufferSource(), LightTexture.FULL_BRIGHT));
        graphics.flush();
        dispatcher.setRenderShadow(true);

        modelViewStack.popPose();
        RenderSystem.applyModelViewMatrix();
        poseMatrix.translate(new Vector3f(guiTranslation.x(), guiTranslation.y(), guiTranslation.z()));

    }

}
