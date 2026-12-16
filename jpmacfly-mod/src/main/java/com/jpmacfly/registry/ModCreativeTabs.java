package com.jpmacfly.registry;

import com.jpmacfly.JPMacflyMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, JPMacflyMod.MODID);

    public static final RegistryObject<CreativeModeTab> MAIN = TABS.register("main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.jpmacfly"))
                    .icon(() -> new ItemStack(ModItems.SUPER_SWORD.get()))
                    .displayItems((params, output) -> {
                        output.accept(ModItems.MACFLY_SPAWN_EGG.get());
                        output.accept(ModItems.SUPER_SWORD.get());
                        output.accept(ModItems.CAMERA.get());
                        output.accept(ModItems.TURBO_COOKIE.get());
                        output.accept(ModItems.STUDIO_COMPASS.get());
                        output.accept(ModItems.TROPHY.get());
                    })
                    .build());
}
