package net.darkhax.botanypots.impl;

import net.darkhax.botanypots.common.api.data.recipes.crop.Crop;
import net.darkhax.botanypots.common.api.data.recipes.fertilizer.Fertilizer;
import net.darkhax.botanypots.common.api.data.recipes.interaction.PotInteraction;
import net.darkhax.botanypots.common.api.data.recipes.soil.Soil;
import net.darkhax.botanypots.common.impl.BotanyPotsMod;
import net.darkhax.botanypots.common.impl.block.entity.BotanyPotBlockEntity;
import net.minecraft.core.Direction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RecipesReceivedEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.transfer.item.WorldlyContainerWrapper;

@Mod(BotanyPotsMod.MOD_ID)
public class NeoForgeMod {

    public NeoForgeMod(IEventBus bus) {
        BotanyPotsMod.init();
        bus.addListener(NeoForgeMod::registerCapabilities);
        NeoForge.EVENT_BUS.addListener(NeoForgeMod::onServerAboutToStart);
        NeoForge.EVENT_BUS.addListener(NeoForgeMod::onServerStopped);
        NeoForge.EVENT_BUS.addListener(NeoForgeMod::onDatapackSync);
        if (FMLEnvironment.getDist().isClient()) {
            ClientEvents.register();
        }
    }

    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.Item.BLOCK, BotanyPotBlockEntity.TYPE.get(), (be, side) -> {
            if (side == Direction.DOWN || side == null) {
                return new WorldlyContainerWrapper(be, Direction.DOWN);
            }
            return null;
        });
    }

    private static void onServerAboutToStart(ServerAboutToStartEvent event) {
        BotanyPotsMod.updateServer(event.getServer());
    }

    private static void onServerStopped(ServerStoppedEvent event) {
        BotanyPotsMod.updateServer(null);
    }

    private static void onDatapackSync(OnDatapackSyncEvent event) {
        event.sendRecipes(Crop.TYPE.get(), Soil.TYPE.get(), Fertilizer.TYPE.get(), PotInteraction.TYPE.get());
    }

    private static final class ClientEvents {
        private static void register() {
            NeoForge.EVENT_BUS.addListener(ClientEvents::onRecipesReceived);
            NeoForge.EVENT_BUS.addListener(ClientEvents::onLogout);
        }

        private static void onRecipesReceived(RecipesReceivedEvent event) {
            BotanyPotsMod.updateClientRecipes(event.getRecipeMap());
        }

        private static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
            BotanyPotsMod.updateClientRecipes(null);
        }
    }
}