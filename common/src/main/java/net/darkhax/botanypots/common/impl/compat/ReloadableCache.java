package net.darkhax.botanypots.common.impl.compat;

import net.darkhax.botanypots.common.impl.BotanyPotsMod;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeMap;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Local 26.1.2 replacement for Bookshelf's removed ReloadableCache.
 */
public final class ReloadableCache<T> {
    private final Function<Level, T> loader;
    @Nullable
    private T cachedValue;
    private long cachedEpoch = -1L;

    private ReloadableCache(Function<Level, T> loader) {
        this.loader = loader;
    }

    public static <T> ReloadableCache<T> of(Function<Level, T> loader) {
        return new ReloadableCache<>(loader);
    }

    public static ReloadableCache<Entity> entity(CompoundTag entityData) {
        return of(level -> EntityType.loadEntityRecursive(entityData, level, EntitySpawnReason.LOAD, entity -> entity));
    }

    public static ReloadableCache<LivingEntity> living(CompoundTag entityData) {
        return of(level -> {
            final Entity entity = EntityType.loadEntityRecursive(entityData, level, EntitySpawnReason.LOAD, e -> e);
            return entity instanceof LivingEntity living ? living : null;
        });
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static <R extends Recipe<? extends RecipeInput>> ReloadableCache<Map<Identifier, RecipeHolder<R>>> recipes(Supplier<RecipeType<R>> typeSupplier) {
        return of(level -> {
            final Map<Identifier, RecipeHolder<R>> map = new LinkedHashMap<>();
            final RecipeType type = typeSupplier.get();
            if (level.recipeAccess() instanceof RecipeManager manager) {
                for (Object rawHolder : manager.recipeMap().byType(type)) {
                    final RecipeHolder<?> holder = (RecipeHolder<?>) rawHolder;
                    map.put(holder.id().identifier(), (RecipeHolder<R>) holder);
                }
            } else if (level.isClientSide()) {
                final RecipeMap clientRecipes = BotanyPotsMod.CLIENT_RECIPES;
                if (clientRecipes != null) {
                    for (Object rawHolder : clientRecipes.byType(type)) {
                        final RecipeHolder<?> holder = (RecipeHolder<?>) rawHolder;
                        map.put(holder.id().identifier(), (RecipeHolder<R>) holder);
                    }
                }
            }
            return map;
        });
    }

    @Nullable
    public T apply(@Nullable Level level) {
        if (level == null) {
            return null;
        }
        final long epoch = BotanyPotsMod.RELOAD_EPOCH.get();
        if (this.cachedEpoch != epoch) {
            this.cachedValue = this.loader.apply(level);
            this.cachedEpoch = epoch;
        }
        return this.cachedValue;
    }

    public void ifPresent(@Nullable Level level, Consumer<T> consumer) {
        final T value = this.apply(level);
        if (value != null) {
            consumer.accept(value);
        }
    }

    public void invalidate() {
        this.cachedValue = null;
        this.cachedEpoch = -1L;
    }
}
