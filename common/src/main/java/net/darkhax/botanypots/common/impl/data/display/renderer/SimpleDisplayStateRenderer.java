package net.darkhax.botanypots.common.impl.data.display.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.QuadInstance;
import net.darkhax.bookshelf.common.api.util.IRenderHelper;
import net.darkhax.botanypots.common.api.data.display.math.TintColor;
import net.darkhax.botanypots.common.api.data.display.render.AbstractDisplayRenderer;
import net.darkhax.botanypots.common.api.data.display.types.RenderOptions;
import net.darkhax.botanypots.common.impl.block.entity.BotanyPotBlockEntity;
import net.darkhax.botanypots.common.impl.data.display.types.SimpleDisplayState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.client.fluid.FluidTintSource;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public final class SimpleDisplayStateRenderer extends AbstractDisplayRenderer<SimpleDisplayState, RenderOptions, SimpleDisplayStateRenderer.SimpleRenderData> {

    public static final SimpleDisplayStateRenderer RENDERER = new SimpleDisplayStateRenderer();

    public record FluidRenderData(TextureAtlasSprite sprite, int[] color, Set<Direction> faces, int lightEmission) {
    }

    public record TintedQuad(BakedQuad quad, int color) {
    }

    public record SimpleRenderData(@Nullable FluidRenderData fluid, List<TintedQuad> quads) {
    }

    @Override
    public RenderOptions getRenderOptions(SimpleDisplayState display) {
        return display.renderOptions();
    }

    @Override
    public SimpleRenderData extractContent(BlockEntityRendererProvider.Context context, SimpleDisplayState display, RenderOptions renderOptions, Level level, BlockPos pos, float tickDelta, int light, int overlay, BotanyPotBlockEntity pot, float progress, float growthScale, float heightOffset) {
        final BlockState blockState = display.getState();
        final Set<Direction> faces = Set.copyOf(renderOptions.getFaces());
        final Optional<TintColor> customTint = renderOptions.getColor();
        final FluidRenderData fluidData = extractFluid(blockState, renderOptions, faces, customTint, level, pos);
        final List<TintedQuad> quads = extractModelQuads(blockState, faces, customTint, level, pos);
        return new SimpleRenderData(fluidData, quads);
    }

    @Nullable
    private static FluidRenderData extractFluid(BlockState blockState, RenderOptions renderOptions, Set<Direction> faces, Optional<TintColor> customTint, Level level, BlockPos pos) {
        if (!renderOptions.shouldRenderFluid() || faces.isEmpty()) {
            return null;
        }
        final FluidState fluidState = blockState.getFluidState();
        if (fluidState.isEmpty()) {
            return null;
        }
        final FluidModel fluidModel = Minecraft.getInstance().getModelManager().getFluidStateModelSet().get(fluidState);
        final TextureAtlasSprite sprite = fluidModel.stillMaterial().sprite();
        if (sprite == null) {
            return null;
        }
        final int[] color;
        if (customTint.isPresent()) {
            color = customTint.get().asArray().clone();
        } else {
            final FluidTintSource tintSource = fluidModel.fluidTintSource();
            if (tintSource != null) {
                int argb = level instanceof BlockAndTintGetter tintGetter
                        ? tintSource.colorInWorld(fluidState, blockState, tintGetter, pos)
                        : tintSource.color(fluidState);
                if (ARGB.alpha(argb) == 0) {
                    argb = ARGB.opaque(argb);
                }
                color = IRenderHelper.GET.unpackARGB(argb);
            } else {
                color = TintColor.WHITE.asArray().clone();
            }
        }
        final int lightEmission = blockState.getLightEmission();
        return new FluidRenderData(sprite, color, faces, lightEmission);
    }

    private static List<TintedQuad> extractModelQuads(BlockState blockState, Set<Direction> faces, Optional<TintColor> customTint, Level level, BlockPos pos) {
        if (blockState.getRenderShape() != RenderShape.MODEL) {
            return List.of();
        }
        final BlockStateModel model = Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(blockState);
        final List<BlockStateModelPart> parts = new ArrayList<>();
        final RandomSource random = RandomSource.create(42L);
        if (level instanceof BlockAndTintGetter tintGetter) {
            model.collectParts(tintGetter, pos, blockState, random, parts);
        } else {
            model.collectParts(random, parts);
        }
        if (parts.isEmpty()) {
            return List.of();
        }
        final BlockColors blockColors = Minecraft.getInstance().getBlockColors();
        final List<TintedQuad> quads = new ArrayList<>();
        for (BlockStateModelPart part : parts) {
            for (Direction face : faces) {
                collectTintedQuads(part.getQuads(face), blockState, level, pos, blockColors, customTint, quads);
            }
            collectTintedQuads(part.getQuads(null), blockState, level, pos, blockColors, customTint, quads);
        }
        return quads.isEmpty() ? List.of() : List.copyOf(quads);
    }

    private static void collectTintedQuads(List<BakedQuad> sourceQuads, BlockState blockState, Level level, BlockPos pos, BlockColors blockColors, Optional<TintColor> customTint, List<TintedQuad> out) {
        for (BakedQuad quad : sourceQuads) {
            final int color;
            if (customTint.isPresent()) {
                color = customTint.get().pack();
            } else if (quad.materialInfo().isTinted()) {
                final BlockTintSource tintSource = blockColors.getTintSource(blockState, quad.materialInfo().tintIndex());
                if (tintSource != null) {
                    final int worldTint = level instanceof BlockAndTintGetter tintGetter
                            ? tintSource.colorInWorld(blockState, tintGetter, pos)
                            : tintSource.color(blockState);
                    color = ARGB.opaque(worldTint);
                } else {
                    color = -1;
                }
            } else {
                color = -1;
            }
            out.add(new TintedQuad(quad, color));
        }
    }

    @Override
    public void submitContent(BlockEntityRendererProvider.Context context, SimpleRenderData content, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera, int light, int overlay) {
        if (content.fluid() != null) {
            final FluidRenderData fluid = content.fluid();
            final int fluidLight = fluid.lightEmission() > 0 ? LightCoordsUtil.lightCoordsWithEmission(light, fluid.lightEmission()) : light;
            collector.submitCustomGeometry(pose, RenderTypes.translucentMovingBlock(), (entry, consumer) -> {
                for (Direction face : fluid.faces()) {
                    IRenderHelper.GET.renderFace(consumer, entry.pose(), fluid.sprite(), face, fluidLight, overlay, 0f, 1f, 0f, 1f, 0f, 1f, fluid.color());
                }
            });
        }
        if (!content.quads().isEmpty()) {
            final List<TintedQuad> quads = content.quads();
            collector.submitCustomGeometry(pose, RenderTypes.cutoutMovingBlock(), (entry, consumer) -> {
                final QuadInstance quadInstance = new QuadInstance();
                quadInstance.setLightCoords(light);
                quadInstance.setOverlayCoords(overlay);
                for (TintedQuad tintedQuad : quads) {
                    quadInstance.setColor(tintedQuad.color());
                    consumer.putBakedQuad(entry, tintedQuad.quad(), quadInstance);
                }
            });
        }
    }
}
