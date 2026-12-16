package com.jpmacfly.util;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;

/** Looks up vanilla sounds by id (e.g. "entity.villager.yes") so we never depend on Holder/SoundEvent field types. */
public final class Sfx {
    private Sfx() {}

    public static SoundEvent get(String path) {
        return ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("minecraft", path));
    }

    public static void play(Level level, double x, double y, double z, String path, SoundSource source, float volume, float pitch) {
        SoundEvent event = get(path);
        if (event != null) {
            level.playSound(null, x, y, z, event, source, volume, pitch);
        }
    }
}
