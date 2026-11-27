package com.hlpriver.platinum_crafting.client;

import com.hlpriver.platinum_crafting.client.audio.JukeboxRecordAudio;
import com.hlpriver.platinum_crafting.client.audio.RecordLoaderAudio;
import com.hlpriver.platinum_crafting.core.PlatinumCore;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Stops the record preview when the player leaves the world, otherwise the
 * Java Sound line would keep playing on the main menu.
 */
@Mod.EventBusSubscriber(modid = PlatinumCore.MOD_ID, value = Dist.CLIENT)
public final class ClientEvents {

    private ClientEvents() {
    }

    @SubscribeEvent
    public static void onLoggedOut(ClientPlayerNetworkEvent.LoggedOutEvent event) {
        RecordLoaderAudio.stop();
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            JukeboxRecordAudio.tick();
        }
    }
}
