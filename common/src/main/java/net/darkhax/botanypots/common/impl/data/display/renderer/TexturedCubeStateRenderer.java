package net.darkhax.botanypots.common.impl.data.display.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.darkhax.bookshelf.common.api.util.IRenderHelper;
import net.darkhax.botanypots.common.api.data.display.math.TintColor;
import net.darkhax.botanypots.common.api.data.display.render.AbstractDisplayRenderer;
import net.darkhax.botanypots.common.api.data.display.types.RenderOptions;
import net.darkhax.botanypots.common.impl.block.entity.BotanyPotBlockEntity;
import net.darkhax.botanypots.common.impl.data.display.types.TexturedCubeDisplayState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;

import java.util.Set;

public final class TexturedCubeStateRenderer extends AbstractDisplayRenderer<TexturedCubeDisplayState, RenderOptions, TexturedCubeStateRenderer.TexturedCubeRenderData> {

    public static final TexturedCubeStateRenderer RENDERER = new TexturedCubeStateRenderer();

    public record TexturedCubeRenderData(TextureAtlasSprite sprite, int[] color, Set<Direction> faces) {
    }

    @Override
    public RenderOptions getRenderOptions(TexturedCubeDisplayState display) {
        return display.renderOptions();
    }

    @Override
    public TexturedCubeRenderData extractContent(BlockEntityRendererProvider.Context context, TexturedCubeDisplayState display, RenderOptions renderOptions, Level level, BlockPos pos, float tickDelta, int light, int overlay, BotanyPotBlockEntity pot, float progress, float growthScale, float heightOffset) {
        final TextureAtlasSprite sprite = IRenderHelper.GET.blockSprite(display.getTexture());
        final int[] color = renderOptions.getColor().orElse(TintColor.WHITE).asArray().clone();
        final Set<Direction> faces = Set.copyOf(renderOptions.getFaces());
        return new TexturedCubeRenderData(sprite, color, faces);
    }

    @Override
    public void submitContent(BlockEntityRendererProvider.Context context, TexturedCubeRenderData content, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera, int light, int overlay) {
        if (!content.faces().isEmpty()) {
            collector.submitCustomGeometry(pose, RenderTypes.translucentMovingBlock(), (entry, consumer) -> {
                for (Direction face : content.faces()) {
                    IRenderHelper.GET.renderFace(consumer, entry.pose(), content.sprite(), face, light, overlay, 0f, 1f, 0f, 1f, 0f, 1f, content.color());
                }
            });
        }
    }
}
