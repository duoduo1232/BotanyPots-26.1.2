package net.darkhax.botanypots.common.impl.compat;

import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Local 26.1.2 replacement for Bookshelf's removed SidedReloadableCache.
 */
public final class SidedReloadableCache<T> {
    private final ReloadableCache<T> client;
    private final ReloadableCache<T> server;

    private SidedReloadableCache(Function<Level, T> loader) {
        this.client = ReloadableCache.of(loader);
        this.server = ReloadableCache.of(loader);
    }

    public static <T> SidedReloadableCache<T> of(Function<Level, T> loader) {
        return new SidedReloadableCache<>(loader);
    }

    public static <R extends Recipe<? extends RecipeInput>> SidedReloadableCache<Map<Identifier, RecipeHolder<R>>> recipes(Supplier<RecipeType<R>> typeSupplier) {
        return new SidedReloadableCache<>(level -> ReloadableCache.recipes(typeSupplier).apply(level));
    }

    @Nullable
    public T apply(@Nullable Level level) {
        if (level == null) {
            return null;
        }
        return level.isClientSide() ? this.client.apply(level) : this.server.apply(level);
    }

    public void invalidate() {
        this.client.invalidate();
        this.server.invalidate();
    }
}
