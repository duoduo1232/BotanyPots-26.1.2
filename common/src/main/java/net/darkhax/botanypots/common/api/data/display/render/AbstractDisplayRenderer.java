package net.darkhax.botanypots.common.api.data.display.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.darkhax.botanypots.common.api.data.display.math.AxisAlignedRotation;
import net.darkhax.botanypots.common.api.data.display.types.Display;
import net.darkhax.botanypots.common.api.data.display.types.RenderOptions;
import net.darkhax.botanypots.common.impl.block.entity.BotanyPotBlockEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.joml.Vector3f;

public abstract class AbstractDisplayRenderer<T extends Display, O extends RenderOptions> extends DisplayRenderer<T> {

    @Override
    public float render(BlockEntityRendererProvider.Context context, T display, PoseStack pose, Level level, BlockPos pos, float tickDelta, SubmitNodeCollector collector, CameraRenderState camera, int light, int overlay, BotanyPotBlockEntity pot, float progress, float growthScale, float heightOffset) {
        final O renderOptions = this.getRenderOptions(display);
        final Vector3f scale = renderOptions.getScale();
        final float scaleX = scale.x * growthScale;
        final float scaleY = scale.y * growthScale;
        final float scaleZ = scale.z * growthScale;
        final Vector3f offset = renderOptions.getOffset();

        pose.pushPose();
        pose.translate(0.5f - (scaleX / 2f), heightOffset, 0.5f - (scaleZ / 2f));
        pose.translate(offset.x * scaleX, offset.y * scaleY, offset.z * scaleZ);
        pose.scale(scaleX, scaleY, scaleZ);
        for (AxisAlignedRotation rotation : renderOptions.getRotations()) {
            pose.mulPose(rotation.rotation);
            pose.translate(rotation.offset.x(), rotation.offset.y(), rotation.offset.z());
        }
        this.render(context, display, renderOptions, pose, level, pos, tickDelta, collector, camera, light, overlay, pot, progress, growthScale, heightOffset);
        pose.popPose();

        heightOffset += (offset.y * scaleY);
        heightOffset += this.getHeight(display, renderOptions, level, pos, tickDelta, pot) * scaleY;
        return heightOffset;
    }

    public abstract O getRenderOptions(T display);

    public float getHeight(T display, O renderOptions, Level level, BlockPos pos, float tickDelta, BotanyPotBlockEntity pot) {
        return 1f;
    }

    public abstract void render(BlockEntityRendererProvider.Context context, T display, O renderOptions, PoseStack pose, Level level, BlockPos pos, float tickDelta, SubmitNodeCollector collector, CameraRenderState camera, int light, int overlay, BotanyPotBlockEntity pot, float progress, float growthScale, float heightOffset);
}
