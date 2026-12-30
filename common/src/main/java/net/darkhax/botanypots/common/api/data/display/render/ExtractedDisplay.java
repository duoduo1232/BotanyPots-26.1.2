package net.darkhax.botanypots.common.api.data.display.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;

/**
 * Pairs an immutable {@link DisplayRenderState} with the {@link DisplayRenderer} capable of submitting it.
 *
 * @param renderer The renderer responsible for submitting the state.
 * @param state    The immutable render state snapshot extracted during render state extraction.
 * @param <S>      The type of extracted render state.
 */
public record ExtractedDisplay<S extends DisplayRenderState>(DisplayRenderer<?, S> renderer, S state) {

    public float nextHeightOffset() {
        return this.state.nextHeightOffset();
    }

    public void submit(BlockEntityRendererProvider.Context context, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera, int light, int overlay) {
        this.renderer.submit(context, this.state, pose, collector, camera, light, overlay);
    }
}
