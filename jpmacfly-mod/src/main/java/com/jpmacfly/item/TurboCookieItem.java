package com.jpmacfly.item;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class TurboCookieItem extends Item {
    public static final String KEY = "jpmacfly_turbo_until";
    private static final long DURATION_TICKS = 2400L; // 2 minutes

    public TurboCookieItem(Properties properties) {
        super(properties);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!level.isClientSide) {
            entity.getPersistentData().putLong(KEY, level.getGameTime() + DURATION_TICKS);
        }
        return super.finishUsingItem(stack, level, entity);
    }

    public static boolean hasTurbo(LivingEntity entity) {
        return entity.getPersistentData().getLong(KEY) > entity.level().getGameTime();
    }
}
