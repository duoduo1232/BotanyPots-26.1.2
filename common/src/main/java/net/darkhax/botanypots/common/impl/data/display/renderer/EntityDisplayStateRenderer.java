package net.darkhax.botanypots.common.impl.data.display.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.darkhax.botanypots.common.api.data.display.render.DisplayRenderState;
import net.darkhax.botanypots.common.api.data.display.render.DisplayRenderer;
import net.darkhax.botanypots.common.impl.block.entity.BotanyPotBlockEntity;
import net.darkhax.botanypots.common.impl.data.display.types.EntityDisplayState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

public final class EntityDisplayStateRenderer extends DisplayRenderer<EntityDisplayState, EntityDisplayStateRenderer.EntityDisplayRenderState> {

    public static final EntityDisplayStateRenderer RENDERER = new EntityDisplayStateRenderer();

    public record ExtractedEntityNode(EntityRenderState renderState, Vec3 offset, List<ExtractedEntityNode> passengers) {
    }

    public record EntityDisplayRenderState(
            @Nullable ExtractedEntityNode rootEntity,
            float scaleX,
            float scaleY,
            float scaleZ,
            float offsetX,
            float offsetY,
            float offsetZ,
            float spinDegrees,
            float nextHeightOffset
    ) implements DisplayRenderState {
    }

    @Override
    public EntityDisplayRenderState extract(BlockEntityRendererProvider.Context context, EntityDisplayState displayState, Level level, BlockPos pos, float tickDelta, int light, int overlay, BotanyPotBlockEntity pot, float progress, float cropScale, float heightOffset) {
        final Entity displayEntity = displayState.getDisplayEntity().apply(level);
        if (displayEntity == null) {
            return new EntityDisplayRenderState(null, 1f, 1f, 1f, 0f, 0f, 0f, 0f, 0f);
        }
        if (displayState.shouldTickEntity()) {
            displayEntity.tickCount = (int) (level.getGameTime() % Integer.MAX_VALUE);
        }
        final Vector3f scale = displayState.getScale();
        final Vector3f offset = displayState.getOffset().orElse(null);
        final float offsetX = offset != null ? offset.x() : 0f;
        final float offsetY = offset != null ? offset.y() : 0f;
        final float offsetZ = offset != null ? offset.z() : 0f;
        final float spinDegrees = displayState.getSpinSpeed() > 0 ? (360f * displayState.getSpinSpeed()) * progress : 0f;
        final ExtractedEntityNode rootNode = extractEntityAndPassengers(context.entityRenderer(), displayEntity, tickDelta, light, Vec3.ZERO);
        return new EntityDisplayRenderState(rootNode, scale.x(), scale.y(), scale.z(), offsetX, offsetY, offsetZ, spinDegrees, 0f);
    }

    @Override
    public void submit(BlockEntityRendererProvider.Context context, EntityDisplayRenderState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera, int light, int overlay) {
        if (state.rootEntity() == null) {
            return;
        }
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        pose.scale(state.scaleX(), state.scaleY(), state.scaleZ());
        if (state.offsetX() != 0f || state.offsetY() != 0f || state.offsetZ() != 0f) {
            pose.translate(state.offsetX(), state.offsetY(), state.offsetZ());
        }
        if (state.spinDegrees() != 0f) {
            pose.mulPose(Axis.YP.rotationDegrees(state.spinDegrees()));
        }
        submitEntityAndPassengers(context.entityRenderer(), state.rootEntity(), pose, collector, camera);
        pose.popPose();
    }

    private static ExtractedEntityNode extractEntityAndPassengers(EntityRenderDispatcher renderer, Entity parent, float tickDelta, int light, Vec3 offset) {
        final EntityRenderState state = renderer.extractEntity(parent, tickDelta);
        state.lightCoords = light;
        final List<Entity> rawPassengers = parent.getPassengers();
        final List<ExtractedEntityNode> passengers;
        if (rawPassengers.isEmpty()) {
            passengers = List.of();
        } else {
            final List<ExtractedEntityNode> extracted = new ArrayList<>(rawPassengers.size());
            for (Entity passenger : rawPassengers) {
                final Vec3 passengerPosition = parent.getPassengerRidingPosition(passenger);
                extracted.add(extractEntityAndPassengers(renderer, passenger, tickDelta, light, passengerPosition));
            }
            passengers = List.copyOf(extracted);
        }
        return new ExtractedEntityNode(state, offset, passengers);
    }

    private static void submitEntityAndPassengers(EntityRenderDispatcher renderer, ExtractedEntityNode node, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        renderer.submit(node.renderState(), camera, 0, 0, 0, pose, collector);
        for (ExtractedEntityNode passenger : node.passengers()) {
            pose.pushPose();
            pose.translate(passenger.offset().x, passenger.offset().y, passenger.offset().z);
            submitEntityAndPassengers(renderer, passenger, pose, collector, camera);
            pose.popPose();
        }
    }
}
