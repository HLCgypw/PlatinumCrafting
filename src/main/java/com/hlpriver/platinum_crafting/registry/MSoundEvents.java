package com.hlpriver.platinum_crafting.registry;

import com.hlpriver.platinum_crafting.core.PlatinumCore;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public class MSoundEvents {
    public static final DeferredRegister<SoundEvent> SOUND = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, PlatinumCore.MOD_ID);

    public static final RegistryObject<SoundEvent> MADEAR = regSoundEvent("madear");
    public static final RegistryObject<SoundEvent> YIYONGJUN_JINXIQU = regSoundEvent("yiyongjunjinxiqu");
    /**
     * Placeholder sound of the recorded disc. The vanilla jukebox requires a
     * {@code MusicDiscItem} and would play this event; the mod overrides the
     * insertion so the real audio is played by the client instead, and this
     * event is never triggered.
     */
    public static final RegistryObject<SoundEvent> RECORD_SILENT = regSoundEvent("record_silent");

    public static RegistryObject<SoundEvent> regSoundEvent(String name) {
        return SOUND.register(name, () -> new SoundEvent(new ResourceLocation(PlatinumCore.MOD_ID, name)));
    }

    public static void register(IEventBus eventBus) {
        SOUND.register(eventBus);
    }
}