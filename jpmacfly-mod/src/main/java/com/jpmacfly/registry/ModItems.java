package com.jpmacfly.registry;

import com.jpmacfly.JPMacflyMod;
import com.jpmacfly.item.CameraItem;
import com.jpmacfly.item.StudioCompassItem;
import com.jpmacfly.item.SuperSwordItem;
import com.jpmacfly.item.TurboCookieItem;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, JPMacflyMod.MODID);

    public static final RegistryObject<Item> SUPER_SWORD = ITEMS.register("super_sword",
            () -> new SuperSwordItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));

    public static final RegistryObject<Item> CAMERA = ITEMS.register("camera",
            () -> new CameraItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));

    public static final RegistryObject<Item> TURBO_COOKIE = ITEMS.register("turbo_cookie",
            () -> new TurboCookieItem(new Item.Properties().rarity(Rarity.RARE).food(
                    new FoodProperties.Builder()
                            .nutrition(20)
                            .saturationMod(2.0F)
                            .alwaysEat()
                            .fast()
                            .effect(() -> new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 2400, 1), 1.0F)
                            .build())));

    public static final RegistryObject<Item> STUDIO_COMPASS = ITEMS.register("studio_compass",
            () -> new StudioCompassItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));

    public static final RegistryObject<Item> TROPHY = ITEMS.register("trophy",
            () -> new BlockItem(ModBlocks.TROPHY.get(), new Item.Properties().rarity(Rarity.EPIC)));

    public static final RegistryObject<Item> MACFLY_SPAWN_EGG = ITEMS.register("macfly_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.MACFLY, 0x3B82F6, 0x34467F, new Item.Properties()));
}
