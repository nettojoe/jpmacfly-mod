package com.jpmacfly;

import com.jpmacfly.registry.ModBlocks;
import com.jpmacfly.registry.ModCreativeTabs;
import com.jpmacfly.registry.ModEntities;
import com.jpmacfly.registry.ModItems;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(JPMacflyMod.MODID)
public class JPMacflyMod {
    public static final String MODID = "jpmacfly";

    public JPMacflyMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ModBlocks.BLOCKS.register(bus);
        ModItems.ITEMS.register(bus);
        ModEntities.ENTITIES.register(bus);
        ModCreativeTabs.TABS.register(bus);
    }
}
