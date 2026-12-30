package net.darkhax.botanypots.common.api.data.display.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.darkhax.botanypots.common.api.data.display.types.Display;
import net.darkhax.botanypots.common.api.data.display.types.DisplayType;
import net.darkhax.botanypots.common.impl.BotanyPotsMod;
import net.darkhax.botanypots.common.impl.block.entity.BotanyPotBlockEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

import java.util.HashMap;
import java.util.Map;

/**
 * Renders a display in a botany pot using the MC 26.1.2 two-phase extract/submit pipeline.
 *
 * @param <T> The type of display rendered.
 * @param <S> The immutable render state extracted for submission.
 */
public abstract class DisplayRenderer<T extends Display, S extends DisplayRenderState> {

    private static final Map<DisplayType<?>, DisplayRenderer<?, ?>> RENDERERS = new HashMap<>();

    public static DisplayRenderer<?, ?> getRenderer(Display state) {
        final DisplayRenderer<?, ?> renderer = RENDERERS.get(state.getType());
        if (renderer == null) {
            throw new IllegalStateException("Display state " + state.getType().typeId() + " is not bound to a renderer.");
        }
        return renderer;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static ExtractedDisplay<?> extractState(BlockEntityRendererProvider.Context context, Display displayState, Level level, BlockPos pos, float tickDelta, int light, int overlay, BotanyPotBlockEntity pot, float progress, float growthScale, float heightOffset) {
        final DisplayRenderer renderer = getRenderer(displayState);
        final DisplayRenderState extracted = renderer.extract(context, displayState, level, pos, tickDelta, light, overlay, pot, progress, growthScale, heightOffset);
        return new ExtractedDisplay<>(renderer, extracted);
    }

    public static void submitState(BlockEntityRendererProvider.Context context, ExtractedDisplay<?> extracted, PoseStack stack, SubmitNodeCollector collector, CameraRenderState camera, int light, int overlay) {
        extracted.submit(context, stack, collector, camera, light, overlay);
    }

    public abstract S extract(BlockEntityRendererProvider.Context context, T displayState, Level level, BlockPos pos, float tickDelta, int light, int overlay, BotanyPotBlockEntity pot, float progress, float growthScale, float heightOffset);

    public abstract void submit(BlockEntityRendererProvider.Context context, S renderState, PoseStack stack, SubmitNodeCollector collector, CameraRenderState camera, int light, int overlay);

    public static <T extends Display, S extends DisplayRenderState> void bind(DisplayType<T> type, DisplayRenderer<T, S> renderer) {
        if (RENDERERS.containsKey(type)) {
            BotanyPotsMod.LOG.warn("Renderer already bound for type " + type.typeId() + ". Replacing " + RENDERERS.get(type).toString() + " with " + renderer.toString());
        }
        RENDERERS.put(type, renderer);
    }
}
