package net.darkhax.botanypots.common.impl.block;

import com.mojang.blaze3d.vertex.PoseStack;
import net.darkhax.botanypots.common.api.data.display.math.AxisAlignedRotation;
import net.darkhax.botanypots.common.api.data.display.render.DisplayRenderer;
import net.darkhax.botanypots.common.api.data.display.render.ExtractedDisplay;
import net.darkhax.botanypots.common.api.data.display.types.Display;
import net.darkhax.botanypots.common.api.data.recipes.crop.Crop;
import net.darkhax.botanypots.common.api.data.recipes.soil.Soil;
import net.darkhax.botanypots.common.impl.block.entity.BotanyPotBlockEntity;
import net.darkhax.botanypots.common.impl.data.display.types.BasicOptions;
import net.darkhax.botanypots.common.impl.data.display.types.SimpleDisplayState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BotanyPotRenderer implements BlockEntityRenderer<BotanyPotBlockEntity, BotanyPotRenderState> {

    private static final Map<Item, Display> DEFAULT_SOIL_DISPLAYS = new HashMap<>();
    private final BlockEntityRendererProvider.Context renderContext;

    public BotanyPotRenderer(BlockEntityRendererProvider.Context ctx) {
        this.renderContext = ctx;
    }

    private static AxisAlignedRotation getRotationForFace(Direction facing) {
        return switch (facing) {
            case EAST -> AxisAlignedRotation.Y_90;
            case NORTH -> AxisAlignedRotation.Y_180;
            case WEST -> AxisAlignedRotation.Y_270;
            default -> AxisAlignedRotation.Y_0;
        };
    }

    public static void applyRotation(AxisAlignedRotation rotation, PoseStack pose) {
        pose.mulPose(rotation.rotation);
        pose.translate(rotation.offset.x(), rotation.offset.y(), rotation.offset.z());
    }

    @Override
    public @NotNull BotanyPotRenderState createRenderState() {
        return new BotanyPotRenderState();
    }

    @Override
    public void extractRenderState(BotanyPotBlockEntity pot, BotanyPotRenderState state, float partialTicks, @NotNull Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(pot, state, partialTicks, cameraPosition, breakProgress);
        final Level level = pot.getLevel();
        state.progress = 0f;
        state.cropScale = 0.40f;
        state.baseRotation = AxisAlignedRotation.Y_0;
        state.cropDisplays = List.of();
        state.soilDisplay = null;
        if (level == null) {
            return;
        }
        final BlockPos pos = pot.getBlockPos();
        final int maxGrowth = pot.getRequiredGrowthTicks();
        final float progress = maxGrowth > 0 ? Math.clamp(Math.clamp(pot.growthTime.getTicks(), 0, maxGrowth) / maxGrowth, 0f, 1f) : 0f;
        state.progress = progress;
        state.cropScale = 0.40f + Math.clamp(0.60f * progress, 0f, 0.60f);
        state.baseRotation = getRotationForFace(pot.getBlockState().getValue(BlockStateProperties.HORIZONTAL_FACING));

        final Soil soil = pot.getOrInvalidateSoil();
        final Crop crop = pot.getOrInvalidateCrop();
        final boolean isGrowing = crop != null && crop.isGrowthSustained(pot.getRecipeContext(), level);
        final ItemStack soilItem = pot.getSoilItem();

        if (isGrowing) {
            final List<Display> rawCropDisplays = crop.getDisplayState(pot.getRecipeContext(), level);
            if (!rawCropDisplays.isEmpty()) {
                final List<ExtractedDisplay<?>> extractedCrops = new ArrayList<>(rawCropDisplays.size());
                float lastOffset = 0.3984375f;
                for (Display display : rawCropDisplays) {
                    final ExtractedDisplay<?> extracted = DisplayRenderer.extractState(this.renderContext, display, level, pos, partialTicks, state.lightCoords, OverlayTexture.NO_OVERLAY, pot, state.progress, state.cropScale, lastOffset);
                    extractedCrops.add(extracted);
                    lastOffset = extracted.nextHeightOffset();
                }
                state.cropDisplays = List.copyOf(extractedCrops);
            }
        }

        if (!soilItem.isEmpty() && cameraPosition.y >= pos.getY()) {
            if (soil != null || (crop != null && soilItem.getItem() instanceof BlockItem && isGrowing)) {
                final Display rawSoilDisplay = soil != null
                        ? soil.getDisplay(pot.getRecipeContext(), level)
                        : soilItem.getItem() instanceof BlockItem blockItem
                        ? DEFAULT_SOIL_DISPLAYS.computeIfAbsent(blockItem, i -> new SimpleDisplayState(blockItem.getBlock().defaultBlockState(), BasicOptions.ofDefault()))
                        : null;
                if (rawSoilDisplay != null) {
                    state.soilDisplay = DisplayRenderer.extractState(this.renderContext, rawSoilDisplay, level, pos, partialTicks, state.lightCoords, OverlayTexture.NO_OVERLAY, pot, state.progress, 1f, 0f);
                }
            }
        }
    }

    @Override
    public void submit(@NotNull BotanyPotRenderState state, @NotNull PoseStack pose, @NotNull SubmitNodeCollector collector, @NotNull CameraRenderState camera) {
        for (ExtractedDisplay<?> display : state.cropDisplays) {
            DisplayRenderer.submitState(this.renderContext, display, pose, collector, camera, state.lightCoords, OverlayTexture.NO_OVERLAY);
        }
        if (state.soilDisplay != null) {
            pose.pushPose();
            applyRotation(state.baseRotation, pose);
            pose.scale(1f, 0.6375f, 1f);
            DisplayRenderer.submitState(this.renderContext, state.soilDisplay, pose, collector, camera, state.lightCoords, OverlayTexture.NO_OVERLAY);
            pose.popPose();
        }
    }

    @Override
    public int getViewDistance() {
        return 40;
    }
}
