package com.jpmacfly.client;

import com.jpmacfly.JPMacflyMod;
import com.jpmacfly.entity.MacflyEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

public class MacflyRenderer extends HumanoidMobRenderer<MacflyEntity, HumanoidModel<MacflyEntity>> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(JPMacflyMod.MODID, "textures/entity/macfly.png");

    public MacflyRenderer(EntityRendererProvider.Context context) {
        super(context, new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER)), 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(MacflyEntity entity) {
        return TEXTURE;
    }
}
