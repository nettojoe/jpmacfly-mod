package com.jpmacfly.item;

import com.jpmacfly.JPMacflyMod;
import com.jpmacfly.util.Sfx;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.Structure;

import javax.annotation.Nullable;
import java.util.List;

public class StudioCompassItem extends Item {
    public static final TagKey<Structure> STUDIO =
            TagKey.create(Registries.STRUCTURE, new ResourceLocation(JPMacflyMod.MODID, "studio"));

    public StudioCompassItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel sl) {
            BlockPos found = sl.findNearestMapStructure(STUDIO, player.blockPosition(), 50, false);
            if (found != null) {
                stack.getOrCreateTag().putInt("StudioX", found.getX());
                stack.getOrCreateTag().putInt("StudioY", found.getY());
                stack.getOrCreateTag().putInt("StudioZ", found.getZ());
                player.displayClientMessage(Component.translatable("message.jpmacfly.compass_found"), true);
                Sfx.play(level, player.getX(), player.getY(), player.getZ(), "entity.experience_orb.pickup", SoundSource.PLAYERS, 1.0F, 1.2F);
            } else {
                stack.getOrCreateTag().remove("StudioX");
                stack.getOrCreateTag().remove("StudioY");
                stack.getOrCreateTag().remove("StudioZ");
                player.displayClientMessage(Component.translatable("message.jpmacfly.compass_none"), true);
                Sfx.play(level, player.getX(), player.getY(), player.getZ(), "entity.villager.no", SoundSource.PLAYERS, 0.6F, 1.4F);
            }
        }
        player.getCooldowns().addCooldown(this, 40);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true; // glowing
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.jpmacfly.compass").withStyle(ChatFormatting.GRAY));
    }
}
