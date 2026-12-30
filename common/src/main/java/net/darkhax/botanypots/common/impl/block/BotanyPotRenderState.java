package net.darkhax.botanypots.common.impl.block;

import net.darkhax.botanypots.common.api.data.display.math.AxisAlignedRotation;
import net.darkhax.botanypots.common.api.data.display.types.Display;
import net.darkhax.botanypots.common.impl.block.entity.BotanyPotBlockEntity;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class BotanyPotRenderState extends BlockEntityRenderState {
    @Nullable
    public Level level;
    @Nullable
    public BotanyPotBlockEntity pot;
    public BlockPos pos = BlockPos.ZERO;
    public float partialTicks;
    public float progress;
    public float cropScale = 0.40f;
    public AxisAlignedRotation baseRotation = AxisAlignedRotation.Y_0;
    public List<Display> cropDisplays = List.of();
    @Nullable
    public Display soilDisplay;
}
