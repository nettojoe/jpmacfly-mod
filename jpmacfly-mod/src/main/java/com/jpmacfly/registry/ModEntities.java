package com.jpmacfly.registry;

import com.jpmacfly.JPMacflyMod;
import com.jpmacfly.entity.MacflyEntity;
import com.jpmacfly.entity.RoboBagunceiroEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, JPMacflyMod.MODID);

    public static final RegistryObject<EntityType<MacflyEntity>> MACFLY = ENTITIES.register("macfly",
            () -> EntityType.Builder.of(MacflyEntity::new, MobCategory.CREATURE)
                    .sized(0.6F, 1.8F)
                    .clientTrackingRange(10)
                    .build("macfly"));

    public static final RegistryObject<EntityType<RoboBagunceiroEntity>> ROBO = ENTITIES.register("robo_bagunceiro",
            () -> EntityType.Builder.of(RoboBagunceiroEntity::new, MobCategory.MISC)
                    .sized(0.8F, 2.2F)
                    .clientTrackingRange(10)
                    .build("robo_bagunceiro"));
}
