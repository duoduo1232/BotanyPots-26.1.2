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
 * Renders a display in a botany pot (updated for MC 26.1.2 SubmitNodeCollector pipeline).
 *
 * @param <T> The type of display rendered.
 */
public abstract class DisplayRenderer<T extends Display> {

    private static final Map<DisplayType<?>, DisplayRenderer<?>> RENDERERS = new HashMap<>();

    public static DisplayRenderer<?> getRenderer(Display state) {
        final DisplayRenderer<?> renderer = RENDERERS.get(state.getType());
        if (renderer == null) {
            throw new IllegalStateException("Display state " + state.getType().typeId() + " is not bound to a renderer.");
        }
        return renderer;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static float renderState(BlockEntityRendererProvider.Context context, Display displayState, PoseStack stack, Level level, BlockPos pos, float tickDelta, SubmitNodeCollector collector, CameraRenderState camera, int light, int overlay, BotanyPotBlockEntity pot, float progress, float growthScale, float heightOffset) {
        return ((DisplayRenderer) getRenderer(displayState)).render(context, displayState, stack, level, pos, tickDelta, collector, camera, light, overlay, pot, progress, growthScale, heightOffset);
    }

    public abstract float render(BlockEntityRendererProvider.Context context, T displayState, PoseStack stack, Level level, BlockPos pos, float tickDelta, SubmitNodeCollector collector, CameraRenderState camera, int light, int overlay, BotanyPotBlockEntity pot, float progress, float growthScale, float heightOffset);

    public static <T extends Display> void bind(DisplayType<T> type, DisplayRenderer<T> renderer) {
        if (RENDERERS.containsKey(type)) {
            BotanyPotsMod.LOG.warn("Renderer already bound for type " + type.typeId() + ". Replacing " + RENDERERS.get(type).toString() + " with " + renderer.toString());
        }
        RENDERERS.put(type, renderer);
    }
}
