package net.darkhax.botanypots.common.impl.compat;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * Local 26.1.2 replacement for Bookshelf's removed EnumStreamCodec.
 */
public final class EnumStreamCodec<E extends Enum<E>> implements StreamCodec<ByteBuf, E> {
    private final E[] values;

    public EnumStreamCodec(Class<E> enumClass) {
        this.values = enumClass.getEnumConstants();
    }

    @Override
    public E decode(ByteBuf buf) {
        final int ordinal = ByteBufCodecs.VAR_INT.decode(buf);
        if (ordinal < 0 || ordinal >= this.values.length) {
            return this.values[0];
        }
        return this.values[ordinal];
    }

    @Override
    public void encode(ByteBuf buf, E value) {
        ByteBufCodecs.VAR_INT.encode(buf, value.ordinal());
    }
}
