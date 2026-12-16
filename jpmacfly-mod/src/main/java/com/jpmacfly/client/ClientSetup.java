package com.jpmacfly.client;

import com.jpmacfly.JPMacflyMod;
import com.jpmacfly.registry.ModEntities;
import com.jpmacfly.registry.ModItems;
import net.minecraft.client.renderer.item.CompassItemPropertyFunction;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = JPMacflyMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() ->
                ItemProperties.register(ModItems.STUDIO_COMPASS.get(), new ResourceLocation("angle"),
                        new CompassItemPropertyFunction((level, stack, entity) -> {
                            CompoundTag tag = stack.getTag();
                            if (tag != null && tag.contains("StudioX")) {
                                return GlobalPos.of(level.dimension(),
                                        new BlockPos(tag.getInt("StudioX"), tag.getInt("StudioY"), tag.getInt("StudioZ")));
                            }
                            return null; // no target yet: the needle spins, searching
                        })));
    }

    @SubscribeEvent
    public static void onRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.MACFLY.get(), MacflyRenderer::new);
        event.registerEntityRenderer(ModEntities.ROBO.get(), RoboRenderer::new);
    }
}
