package net.darkhax.botanypots.common.mixin;

import net.darkhax.botanypots.common.impl.BotanyPotsMod;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeMap;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RecipeManager.class)
public class MixinRecipeManager {

    @Shadow
    @Final
    private HolderLookup.Provider registries;

    @Inject(method = "apply(Lnet/minecraft/world/item/crafting/RecipeMap;Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)V", at = @At("HEAD"))
    private void onLoad(RecipeMap recipes, ResourceManager resourceManager, ProfilerFiller profiler, CallbackInfo ci) {
        BotanyPotsMod.RELOAD_EPOCH.incrementAndGet();
        if (this.registries instanceof RegistryAccess ra) {
            BotanyPotsMod.updateRegistryAccess(ra);
        }
        else {
            BotanyPotsMod.LOG.debug("RecipeManager registries is not a RegistryAccess: {}", this.registries);
        }
    }
}