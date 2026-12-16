package com.jpmacfly.event;

import com.jpmacfly.JPMacflyMod;
import com.jpmacfly.item.TurboCookieItem;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = JPMacflyMod.MODID)
public class ForgeEvents {

    /** Biscoito Turbo: no fall damage while the effect lasts. */
    @SubscribeEvent
    public static void onFall(LivingFallEvent event) {
        if (TurboCookieItem.hasTurbo(event.getEntity())) {
            event.setCanceled(true);
        }
    }

    /** Keep quest progress after the player dies. */
    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        CompoundTag old = event.getOriginal().getPersistentData();
        if (old.contains("jpmacfly")) {
            event.getEntity().getPersistentData().put("jpmacfly", old.getCompound("jpmacfly").copy());
        }
    }
}
