package net.darkhax.botanypots.common.impl.block;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;

public enum PotType implements StringRepresentable {

    /**
     * Can grow crops but can not auto harvest.
     */
    BASIC,

    /**
     * Grows crops and auto-harvests.
     */
    HOPPER,

    /**
     * Always renders as a fully grown crop. Does not tick or have any other logic.
     */
    WAXED;

    public static final Codec<PotType> CODEC = StringRepresentable.fromEnum(PotType::values);

    @NotNull
    @Override
    public String getSerializedName() {
        return this.name().toLowerCase(Locale.ROOT);
    }
}
