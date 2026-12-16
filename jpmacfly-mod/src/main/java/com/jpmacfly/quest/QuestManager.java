package com.jpmacfly.quest;

import com.jpmacfly.entity.MacflyEntity;
import com.jpmacfly.entity.RoboBagunceiroEntity;
import com.jpmacfly.registry.ModEntities;
import com.jpmacfly.registry.ModItems;
import com.jpmacfly.util.Sfx;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;

import java.util.function.Predicate;

/** All quest logic. Progress lives in the player's persistent data, under the "jpmacfly" key. */
public final class QuestManager {
    private static final String KEY = "jpmacfly";
    private static final int[] COLORS = {0xFF3B30, 0xFFCC00, 0x34C759, 0x0A84FF, 0xFF2D95, 0xAF52DE, 0xFF9500};

    private static final Predicate<ItemStack> FOOD = s -> s.is(Items.APPLE) || s.is(Items.COOKIE);
    private static final Predicate<ItemStack> TORCH = s -> s.is(Items.TORCH) || s.is(Items.SOUL_TORCH);
    private static final Predicate<ItemStack> GLASS = s -> s.is(Items.GLASS);
    private static final Predicate<ItemStack> GOLD = s -> s.is(Items.GOLD_INGOT);
    private static final Predicate<ItemStack> DIAMOND = s -> s.is(Items.DIAMOND);
    private static final Predicate<ItemStack> MINI = s -> s.is(ItemTags.FLOWERS)
            || s.is(Items.COD) || s.is(Items.SALMON) || s.is(Items.TROPICAL_FISH);

    private QuestManager() {}

    // ------------------------------------------------------------ helpers

    public static CompoundTag data(Player player) {
        CompoundTag root = player.getPersistentData();
        if (!root.contains(KEY, Tag.TAG_COMPOUND)) {
            root.put(KEY, new CompoundTag());
        }
        return root.getCompound(KEY);
    }

    public static void say(ServerPlayer p, String key) {
        p.sendSystemMessage(Component.literal("Macfly: ").withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD)
                .append(Component.translatable(key).withStyle(ChatFormatting.WHITE)));
    }

    public static void markRobotDefeated(ServerPlayer p) {
        data(p).putBoolean("robot_done", true);
        p.sendSystemMessage(Component.translatable("message.jpmacfly.robot_defeated").withStyle(ChatFormatting.GOLD));
    }

    private static int count(Player p, Predicate<ItemStack> pred) {
        return p.getInventory().clearOrCountMatchingItems(pred, 0, p.inventoryMenu.getCraftSlots());
    }

    private static void take(Player p, Predicate<ItemStack> pred, int n) {
        p.getInventory().clearOrCountMatchingItems(pred, n, p.inventoryMenu.getCraftSlots());
        p.containerMenu.broadcastChanges();
    }

    private static void give(ServerPlayer p, ItemStack stack) {
        if (!p.getInventory().add(stack)) {
            p.drop(stack, false);
        }
    }

    private static CompoundTag fireworkTag(RandomSource rnd, int flight) {
        CompoundTag fw = new CompoundTag();
        fw.putByte("Flight", (byte) flight);
        ListTag explosions = new ListTag();
        CompoundTag e = new CompoundTag();
        e.putByte("Type", (byte) rnd.nextInt(5));
        e.putIntArray("Colors", new int[]{COLORS[rnd.nextInt(COLORS.length)], COLORS[rnd.nextInt(COLORS.length)]});
        e.putIntArray("FadeColors", new int[]{0xFFFFFF});
        e.putBoolean("Flicker", true);
        e.putBoolean("Trail", true);
        explosions.add(e);
        fw.put("Explosions", explosions);
        return fw;
    }

    private static ItemStack rocket(RandomSource rnd, int count, int flight) {
        ItemStack stack = new ItemStack(Items.FIREWORK_ROCKET, count);
        stack.addTagElement("Fireworks", fireworkTag(rnd, flight));
        return stack;
    }

    private static void celebrate(MacflyEntity m) {
        if (m.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.HEART, m.getX(), m.getY() + 1.9, m.getZ(), 14, 0.5, 0.4, 0.5, 0.05);
            Sfx.play(sl, m.getX(), m.getY(), m.getZ(), "entity.player.levelup", SoundSource.NEUTRAL, 0.8F, 1.3F);
        }
    }

    // ---------------------------------------------------------- main flow

    public static void interact(ServerPlayer player, MacflyEntity macfly) {
        CompoundTag q = data(player);
        int stage = q.contains("stage") ? q.getInt("stage") : 1;

        if (stage > 5) {
            repeatable(player, macfly);
            return;
        }
        if (!q.getBoolean("announced")) {
            announce(player, macfly, q, stage);
            return;
        }
        if (!tryComplete(player, macfly, q, stage)) {
            return;
        }
        celebrate(macfly);
        reward(player, macfly, stage);
        if (stage >= 5) {
            q.putInt("stage", 6);
            q.putBoolean("announced", false);
            finale(player, macfly);
            return;
        }
        q.putInt("stage", stage + 1);
        q.putBoolean("announced", false);
        announce(player, macfly, q, stage + 1);
    }

    private static void announce(ServerPlayer p, MacflyEntity m, CompoundTag q, int stage) {
        say(p, "message.jpmacfly.q" + stage);
        Sfx.play(m.level(), m.getX(), m.getY(), m.getZ(), "entity.villager.yes", SoundSource.NEUTRAL, 1.0F, 1.3F);
        q.putInt("stage", stage);
        q.putBoolean("announced", true);
        if (stage == 4) {
            give(p, rocket(p.serverLevel().random, 10, 2));
        } else if (stage == 5) {
            q.putBoolean("robot_done", false);
            spawnRobot(p);
        }
    }

    private static boolean tryComplete(ServerPlayer p, MacflyEntity m, CompoundTag q, int stage) {
        boolean ok = false;
        switch (stage) {
            case 1 -> {
                if (count(p, FOOD) >= 3) {
                    take(p, FOOD, 3);
                    Sfx.play(m.level(), m.getX(), m.getY(), m.getZ(), "entity.generic.eat", SoundSource.NEUTRAL, 1.0F, 1.0F);
                    ok = true;
                }
            }
            case 2 -> {
                if (count(p, TORCH) >= 1 && count(p, GLASS) >= 1) {
                    take(p, TORCH, 1);
                    take(p, GLASS, 1);
                    ok = true;
                }
            }
            case 3 -> {
                if (count(p, GOLD) >= 3) {
                    take(p, GOLD, 3);
                    ok = true;
                } else if (count(p, DIAMOND) >= 1) {
                    take(p, DIAMOND, 1);
                    ok = true;
                }
            }
            case 4 -> ok = true; // second click completes the fireworks quest
            case 5 -> {
                if (q.getBoolean("robot_done")) {
                    q.putBoolean("robot_done", false);
                    ok = true;
                } else if (!robotAlive(p)) {
                    spawnRobot(p);
                    say(p, "message.jpmacfly.robot_back");
                    return false;
                } else {
                    say(p, "message.jpmacfly.robot_alive");
                    return false;
                }
            }
            default -> { }
        }
        if (!ok) {
            say(p, "message.jpmacfly.q" + stage); // gentle reminder
            Sfx.play(m.level(), m.getX(), m.getY(), m.getZ(), "entity.villager.ambient", SoundSource.NEUTRAL, 1.0F, 1.4F);
        }
        return ok;
    }

    private static void reward(ServerPlayer p, MacflyEntity m, int stage) {
        switch (stage) {
            case 1 -> {
                give(p, new ItemStack(ModItems.SUPER_SWORD.get()));
                say(p, "message.jpmacfly.done1");
            }
            case 2 -> {
                give(p, new ItemStack(ModItems.CAMERA.get()));
                say(p, "message.jpmacfly.done2");
            }
            case 3 -> {
                give(p, new ItemStack(ModItems.TURBO_COOKIE.get(), 5));
                give(p, new ItemStack(ModItems.STUDIO_COMPASS.get()));
                say(p, "message.jpmacfly.done3");
            }
            case 4 -> {
                ItemStack cape = new ItemStack(Items.ELYTRA);
                cape.setHoverName(Component.translatable("item.jpmacfly.super_cape")
                        .setStyle(Style.EMPTY.withItalic(false).withColor(ChatFormatting.AQUA)));
                cape.enchant(Enchantments.ALL_DAMAGE_PROTECTION, 5);
                cape.enchant(Enchantments.FALL_PROTECTION, 10);
                cape.enchant(Enchantments.UNBREAKING, 3);
                give(p, cape);
                say(p, "message.jpmacfly.done4");
            }
            default -> { }
        }
    }

    private static void finale(ServerPlayer p, MacflyEntity m) {
        ServerLevel sl = p.serverLevel();
        // rockets start high above, so the bursts are far from everyone
        for (int i = 0; i < 10; i++) {
            double ox = (sl.random.nextDouble() - 0.5) * 16.0;
            double oz = (sl.random.nextDouble() - 0.5) * 16.0;
            sl.addFreshEntity(new FireworkRocketEntity(sl, p.getX() + ox, p.getY() + 10.0, p.getZ() + oz,
                    rocket(sl.random, 1, 2)));
        }
        give(p, new ItemStack(ModItems.TROPHY.get()));
        say(p, "message.jpmacfly.finale");
        say(p, "message.jpmacfly.mini");
        Sfx.play(sl, p.getX(), p.getY(), p.getZ(), "ui.toast.challenge_complete", SoundSource.PLAYERS, 1.0F, 1.0F);
        sl.sendParticles(ParticleTypes.HEART, m.getX(), m.getY() + 2.0, m.getZ(), 25, 0.8, 0.6, 0.8, 0.05);
    }

    private static void repeatable(ServerPlayer p, MacflyEntity m) {
        if (count(p, MINI) >= 1) {
            take(p, MINI, 1);
            RandomSource r = p.serverLevel().random;
            ItemStack[] treats = {
                    new ItemStack(Items.COOKIE, 4),
                    new ItemStack(Items.GOLDEN_APPLE, 1),
                    new ItemStack(Items.CAKE, 1),
                    new ItemStack(Items.PUMPKIN_PIE, 2),
                    new ItemStack(Items.SWEET_BERRIES, 5),
                    new ItemStack(Items.EMERALD, 2),
                    new ItemStack(Items.COOKED_SALMON, 3),
                    new ItemStack(ModItems.TURBO_COOKIE.get(), 1)
            };
            give(p, treats[r.nextInt(treats.length)].copy());
            say(p, "message.jpmacfly.treat");
            celebrate(m);
        } else {
            say(p, "message.jpmacfly.mini");
            Sfx.play(m.level(), m.getX(), m.getY(), m.getZ(), "entity.villager.ambient", SoundSource.NEUTRAL, 1.0F, 1.4F);
        }
    }

    // ------------------------------------------------------------- robot

    private static boolean robotAlive(ServerPlayer p) {
        return !p.serverLevel().getEntitiesOfClass(RoboBagunceiroEntity.class, p.getBoundingBox().inflate(128.0),
                r -> r.isAlive() && p.getUUID().equals(r.getQuestPlayer())).isEmpty();
    }

    private static void spawnRobot(ServerPlayer p) {
        ServerLevel level = p.serverLevel();
        RoboBagunceiroEntity robot = ModEntities.ROBO.get().create(level);
        if (robot == null) return;
        BlockPos spot = findSpot(level, p);
        robot.moveTo(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, level.random.nextFloat() * 360.0F, 0.0F);
        robot.setQuestPlayer(p.getUUID());
        robot.setPersistenceRequired();
        level.addFreshEntity(robot);
        level.sendParticles(ParticleTypes.FIREWORK, robot.getX(), robot.getY() + 1.0, robot.getZ(), 30, 0.5, 0.8, 0.5, 0.1);
        Sfx.play(level, robot.getX(), robot.getY(), robot.getZ(), "entity.firework_rocket.launch", SoundSource.HOSTILE, 1.0F, 1.0F);
    }

    private static BlockPos findSpot(ServerLevel level, Player p) {
        RandomSource rnd = level.random;
        BlockPos base = p.blockPosition();
        for (int i = 0; i < 16; i++) {
            double ang = rnd.nextDouble() * Math.PI * 2.0;
            int dist = 5 + rnd.nextInt(3);
            int x = base.getX() + (int) Math.round(Math.cos(ang) * dist);
            int z = base.getZ() + (int) Math.round(Math.sin(ang) * dist);
            for (int dy = 3; dy >= -3; dy--) {
                BlockPos pos = new BlockPos(x, base.getY() + dy, z);
                if (free(level, pos) && free(level, pos.above()) && free(level, pos.above(2))
                        && level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP)) {
                    return pos;
                }
            }
        }
        return base;
    }

    private static boolean free(ServerLevel level, BlockPos pos) {
        return level.getBlockState(pos).getCollisionShape(level, pos).isEmpty();
    }
}
