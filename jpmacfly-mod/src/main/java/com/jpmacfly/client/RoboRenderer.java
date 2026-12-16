package com.jpmacfly.client;

import com.jpmacfly.JPMacflyMod;
import com.jpmacfly.entity.RoboBagunceiroEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

public class RoboRenderer extends HumanoidMobRenderer<RoboBagunceiroEntity, HumanoidModel<RoboBagunceiroEntity>> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(JPMacflyMod.MODID, "textures/entity/robo_bagunceiro.png");

    public RoboRenderer(EntityRendererProvider.Context context) {
        super(context, new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER)), 0.6F);
    }

    @Override
    protected void scale(RoboBagunceiroEntity entity, PoseStack poseStack, float partialTick) {
        poseStack.scale(1.2F, 1.2F, 1.2F);
    }

    @Override
    public ResourceLocation getTextureLocation(RoboBagunceiroEntity entity) {
        return TEXTURE;
    }
}
