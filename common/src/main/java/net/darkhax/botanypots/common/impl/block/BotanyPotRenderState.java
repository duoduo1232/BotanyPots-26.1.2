package net.darkhax.botanypots.common.impl.block;

import net.darkhax.botanypots.common.api.data.display.math.AxisAlignedRotation;
import net.darkhax.botanypots.common.api.data.display.render.ExtractedDisplay;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class BotanyPotRenderState extends BlockEntityRenderState {
    public float progress;
    public float cropScale = 0.40f;
    public AxisAlignedRotation baseRotation = AxisAlignedRotation.Y_0;
    public List<ExtractedDisplay<?>> cropDisplays = List.of();
    @Nullable
    public ExtractedDisplay<?> soilDisplay;
}
