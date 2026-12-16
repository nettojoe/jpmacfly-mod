package com.jpmacfly.item;

import com.jpmacfly.util.Sfx;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

public class CameraItem extends Item {
    public CameraItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            // 3 minutes = 3600 ticks
            player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 3600, 0, false, false, true));
            player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 3600, 1, false, true, true));
            if (level instanceof ServerLevel sl) {
                sl.sendParticles(ParticleTypes.FIREWORK, player.getX(), player.getY() + 1.2, player.getZ(), 40, 0.7, 0.7, 0.7, 0.1);
                sl.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1.2, player.getZ(), 15, 0.6, 0.6, 0.6, 0.05);
            }
            Sfx.play(level, player.getX(), player.getY(), player.getZ(), "block.stone_button.click_on", SoundSource.PLAYERS, 1.0F, 1.6F);
            Sfx.play(level, player.getX(), player.getY(), player.getZ(), "ui.button.click", SoundSource.PLAYERS, 1.0F, 1.4F);
            Sfx.play(level, player.getX(), player.getY(), player.getZ(), "entity.firework_rocket.twinkle", SoundSource.PLAYERS, 1.0F, 1.0F);
            player.displayClientMessage(Component.translatable("message.jpmacfly.camera"), true);
        }
        player.getCooldowns().addCooldown(this, 60);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.jpmacfly.camera").withStyle(ChatFormatting.GRAY));
    }
}
