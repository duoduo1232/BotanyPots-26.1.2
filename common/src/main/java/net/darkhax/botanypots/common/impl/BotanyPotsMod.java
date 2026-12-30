package net.darkhax.botanypots.common.impl;

import net.darkhax.bookshelf.common.api.function.CachedSupplier;
import net.darkhax.botanypots.common.impl.config.Config;
import net.darkhax.pricklemc.common.api.config.ConfigManager;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.crafting.RecipeMap;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.ref.WeakReference;
import java.util.concurrent.atomic.AtomicLong;

public class BotanyPotsMod {

    public static final String MOD_ID = "botanypots";
    public static final String MOD_NAME = "BotanyPots";
    public static final Logger LOG = LoggerFactory.getLogger(MOD_NAME);
    public static final Identifier BUILTIN_COMPONENT_ID = id("builtin_component_override");
    public static final AtomicLong RELOAD_EPOCH = new AtomicLong(0L);
    public static final CachedSupplier<Config> CONFIG = CachedSupplier.cache(() -> ConfigManager.load(MOD_ID, new Config()));
    public static WeakReference<RegistryAccess> REGISTRY_ACCESS;
    public static WeakReference<MinecraftServer> SERVER;
    @Nullable
    public static volatile RecipeMap CLIENT_RECIPES;

    public static Identifier id(String path) {
        return Identifier.tryBuild(MOD_ID, path);
    }

    public static void init() {
        CONFIG.get(); // Force init config file on main thread.
    }

    public static void updateRegistryAccess(@Nullable RegistryAccess access) {
        REGISTRY_ACCESS = access != null ? new WeakReference<>(access) : null;
        BotanyPotsMod.LOG.info("Updating registry access.");
    }

    public static void updateServer(@Nullable MinecraftServer server) {
        SERVER = server != null ? new WeakReference<>(server) : null;
        if (server != null) {
            updateRegistryAccess(server.registryAccess());
        }
    }

    public static void updateClientRecipes(@Nullable RecipeMap recipes) {
        CLIENT_RECIPES = recipes;
        RELOAD_EPOCH.incrementAndGet();
    }
}