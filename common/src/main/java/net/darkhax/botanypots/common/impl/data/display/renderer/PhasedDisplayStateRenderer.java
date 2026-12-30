package net.darkhax.botanypots.common.impl.data.display.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.darkhax.botanypots.common.api.data.display.render.DisplayRenderState;
import net.darkhax.botanypots.common.api.data.display.render.DisplayRenderer;
import net.darkhax.botanypots.common.api.data.display.render.ExtractedDisplay;
import net.darkhax.botanypots.common.api.data.display.types.Display;
import net.darkhax.botanypots.common.impl.block.entity.BotanyPotBlockEntity;
import net.darkhax.botanypots.common.impl.data.display.types.AgingDisplayState;
import net.darkhax.botanypots.common.impl.data.display.types.PhasedDisplayState;
import net.darkhax.botanypots.common.impl.data.display.types.TransitionalDisplayState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public final class PhasedDisplayStateRenderer<T extends PhasedDisplayState> extends DisplayRenderer<T, PhasedDisplayStateRenderer.PhasedDisplayRenderState> {

    public static final PhasedDisplayStateRenderer<AgingDisplayState> AGING = new PhasedDisplayStateRenderer<>();
    public static final PhasedDisplayStateRenderer<TransitionalDisplayState> TRANSITIONAL = new PhasedDisplayStateRenderer<>();

    public record PhasedDisplayRenderState(@Nullable ExtractedDisplay<?> delegate, float nextHeightOffset) implements DisplayRenderState {
    }

    @Override
    public PhasedDisplayRenderState extract(BlockEntityRendererProvider.Context renderContext, T displayState, Level level, BlockPos pos, float tickDelta, int light, int overlay, BotanyPotBlockEntity pot, float progress, float growthScale, float heightOffset) {
        final List<Display> phases = displayState.getDisplayPhases();
        if (phases.isEmpty()) {
            return new PhasedDisplayRenderState(null, heightOffset);
        }
        final int phaseIndex = Math.min(Math.max((int) Math.floor(progress * (phases.size() - 1)), 0), phases.size() - 1);
        final Display currentState = phases.get(phaseIndex);
        final ExtractedDisplay<?> extracted = DisplayRenderer.extractState(renderContext, currentState, level, pos, tickDelta, light, overlay, pot, progress, growthScale, heightOffset);
        return new PhasedDisplayRenderState(extracted, extracted.nextHeightOffset());
    }

    @Override
    public void submit(BlockEntityRendererProvider.Context renderContext, PhasedDisplayRenderState renderState, PoseStack stack, SubmitNodeCollector collector, CameraRenderState camera, int light, int overlay) {
        if (renderState.delegate() != null) {
            DisplayRenderer.submitState(renderContext, renderState.delegate(), stack, collector, camera, light, overlay);
        }
    }
}
