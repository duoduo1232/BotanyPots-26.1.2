package net.darkhax.botanypots.common.api.data.display.render;

/**
 * An immutable snapshot of a display's render data extracted during the block entity render state extraction phase.
 * Implementations must not retain mutable references to {@link net.minecraft.world.level.Level},
 * {@link net.darkhax.botanypots.common.impl.block.entity.BotanyPotBlockEntity}, or live
 * {@link net.minecraft.world.entity.Entity} instances.
 */
public interface DisplayRenderState {

    /**
     * Gets the cumulative vertical height offset after this display, used to position subsequent stacked displays.
     *
     * @return The next height offset.
     */
    float nextHeightOffset();
}
