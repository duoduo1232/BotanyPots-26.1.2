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

import java.util.List;

public abstract class AbstractDisplayRenderer<T extends Display, O extends RenderOptions, S> extends DisplayRenderer<T, AbstractDisplayRenderer.TransformedRenderState<S>> {

    public record TransformedRenderState<S>(
            float scaleX,
            float scaleY,
            float scaleZ,
            float offsetX,
            float offsetY,
            float offsetZ,
            List<AxisAlignedRotation> rotations,
            float heightOffset,
            float nextHeightOffset,
            S content
    ) implements DisplayRenderState {
    }

    @Override
    public TransformedRenderState<S> extract(BlockEntityRendererProvider.Context context, T display, Level level, BlockPos pos, float tickDelta, int light, int overlay, BotanyPotBlockEntity pot, float progress, float growthScale, float heightOffset) {
        final O renderOptions = this.getRenderOptions(display);
        final Vector3f scale = renderOptions.getScale();
        final float scaleX = scale.x * growthScale;
        final float scaleY = scale.y * growthScale;
        final float scaleZ = scale.z * growthScale;
        final Vector3f offset = renderOptions.getOffset();
        final List<AxisAlignedRotation> rotations = List.copyOf(renderOptions.getRotations());
        final float nextHeightOffset = heightOffset + (offset.y * scaleY) + (this.getHeight(display, renderOptions, level, pos, tickDelta, pot) * scaleY);
        final S content = this.extractContent(context, display, renderOptions, level, pos, tickDelta, light, overlay, pot, progress, growthScale, heightOffset);
        return new TransformedRenderState<>(scaleX, scaleY, scaleZ, offset.x, offset.y, offset.z, rotations, heightOffset, nextHeightOffset, content);
    }

    @Override
    public void submit(BlockEntityRendererProvider.Context context, TransformedRenderState<S> state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera, int light, int overlay) {
        pose.pushPose();
        pose.translate(0.5f - (state.scaleX() / 2f), state.heightOffset(), 0.5f - (state.scaleZ() / 2f));
        pose.translate(state.offsetX() * state.scaleX(), state.offsetY() * state.scaleY(), state.offsetZ() * state.scaleZ());
        pose.scale(state.scaleX(), state.scaleY(), state.scaleZ());
        for (AxisAlignedRotation rotation : state.rotations()) {
            pose.mulPose(rotation.rotation);
            pose.translate(rotation.offset.x(), rotation.offset.y(), rotation.offset.z());
        }
        this.submitContent(context, state.content(), pose, collector, camera, light, overlay);
        pose.popPose();
    }

    public abstract O getRenderOptions(T display);

    public float getHeight(T display, O renderOptions, Level level, BlockPos pos, float tickDelta, BotanyPotBlockEntity pot) {
        return 1f;
    }

    public abstract S extractContent(BlockEntityRendererProvider.Context context, T display, O renderOptions, Level level, BlockPos pos, float tickDelta, int light, int overlay, BotanyPotBlockEntity pot, float progress, float growthScale, float heightOffset);

    public abstract void submitContent(BlockEntityRendererProvider.Context context, S content, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera, int light, int overlay);
}
