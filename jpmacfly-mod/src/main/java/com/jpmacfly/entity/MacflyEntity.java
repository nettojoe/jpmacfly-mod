package com.jpmacfly.entity;

import com.jpmacfly.quest.QuestManager;
import com.jpmacfly.registry.ModItems;
import com.jpmacfly.util.Sfx;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.EnumSet;
import java.util.UUID;

public class MacflyEntity extends PathfinderMob {
    @Nullable
    private UUID owner;

    public MacflyEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 60.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.ATTACK_DAMAGE, 5.0D)
                .add(Attributes.FOLLOW_RANGE, 32.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.2D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.2D, true));
        this.goalSelector.addGoal(2, new FollowOwnerGoal(this, 1.2D, 3.0F, 7.0F));
        this.goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(5, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new DefendOwnerGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 10, true, false, this::shouldAttack));
    }

    private boolean shouldAttack(LivingEntity target) {
        Player o = getOwner();
        return o != null && target instanceof Enemy && target != o && target.distanceToSqr(o) < 20.0D * 20.0D;
    }

    @Nullable
    public Player getOwner() {
        return owner == null ? null : this.level().getPlayerByUUID(owner);
    }

    public boolean isFriend() {
        return owner != null;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        // fast regeneration: 1 HP every half second
        if (!this.level().isClientSide && this.tickCount % 10 == 0 && this.getHealth() < this.getMaxHealth()) {
            this.heal(1.0F);
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (owner != null && source.getEntity() != null && owner.equals(source.getEntity().getUUID())) {
            return false; // never hurt by his best friend
        }
        return super.hurt(source, amount);
    }

    @Override
    public boolean shouldShowName() {
        return true;
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (this.level().isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (!(player instanceof ServerPlayer sp)) {
            return InteractionResult.PASS;
        }
        ItemStack held = player.getItemInHand(hand);
        if (owner == null) {
            if (held.is(Items.APPLE) || held.is(Items.COOKIE) || held.is(ModItems.TURBO_COOKIE.get())) {
                if (!player.getAbilities().instabuild) {
                    held.shrink(1);
                }
                owner = player.getUUID();
                this.setPersistenceRequired();
                QuestManager.say(sp, "message.jpmacfly.befriend");
                Sfx.play(this.level(), getX(), getY(), getZ(), "entity.villager.celebrate", SoundSource.NEUTRAL, 1.0F, 1.2F);
                Sfx.play(this.level(), getX(), getY(), getZ(), "entity.generic.eat", SoundSource.NEUTRAL, 1.0F, 1.0F);
                ((ServerLevel) this.level()).sendParticles(ParticleTypes.HEART, getX(), getY() + 1.8, getZ(), 12, 0.4, 0.4, 0.4, 0.05);
            } else {
                QuestManager.say(sp, "message.jpmacfly.hello");
                Sfx.play(this.level(), getX(), getY(), getZ(), "entity.villager.ambient", SoundSource.NEUTRAL, 1.0F, 1.3F);
            }
            return InteractionResult.CONSUME;
        }
        QuestManager.interact(sp, this);
        return InteractionResult.CONSUME;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return owner == null;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (owner != null) {
            tag.putUUID("Owner", owner);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.hasUUID("Owner")) {
            owner = tag.getUUID("Owner");
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return Sfx.get("entity.villager.ambient");
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return Sfx.get("entity.villager.hurt");
    }

    @Override
    protected SoundEvent getDeathSound() {
        return Sfx.get("entity.villager.death");
    }

    // ---------------------------------------------------------------- goals

    static class FollowOwnerGoal extends Goal {
        private final MacflyEntity macfly;
        private final double speed;
        private final float startDist;
        private final float stopDist;
        private Player target;
        private int recalc;

        FollowOwnerGoal(MacflyEntity macfly, double speed, float stopDist, float startDist) {
            this.macfly = macfly;
            this.speed = speed;
            this.stopDist = stopDist;
            this.startDist = startDist;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            Player o = macfly.getOwner();
            if (o == null || o.isSpectator()) return false;
            if (macfly.distanceToSqr(o) < startDist * startDist) return false;
            target = o;
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            if (target == null || !target.isAlive() || macfly.getNavigation().isDone()) return false;
            return macfly.distanceToSqr(target) > stopDist * stopDist;
        }

        @Override
        public void start() {
            recalc = 0;
        }

        @Override
        public void stop() {
            target = null;
            macfly.getNavigation().stop();
        }

        @Override
        public void tick() {
            macfly.getLookControl().setLookAt(target, 10.0F, (float) macfly.getMaxHeadXRot());
            if (--recalc <= 0) {
                recalc = 10;
                if (macfly.distanceToSqr(target) >= 144.0D) {
                    teleportToOwner();
                } else {
                    macfly.getNavigation().moveTo(target, speed);
                }
            }
        }

        private void teleportToOwner() {
            BlockPos o = target.blockPosition();
            for (int i = 0; i < 10; i++) {
                int dx = macfly.getRandom().nextInt(7) - 3;
                int dz = macfly.getRandom().nextInt(7) - 3;
                int dy = macfly.getRandom().nextInt(3) - 1;
                if (Math.abs(dx) < 2 && Math.abs(dz) < 2) continue;
                BlockPos t = o.offset(dx, dy, dz);
                Level lvl = macfly.level();
                if (lvl.getBlockState(t.below()).isFaceSturdy(lvl, t.below(), Direction.UP)
                        && lvl.noCollision(macfly, macfly.getBoundingBox().move(
                        t.getX() + 0.5 - macfly.getX(), t.getY() - macfly.getY(), t.getZ() + 0.5 - macfly.getZ()))) {
                    macfly.moveTo(t.getX() + 0.5, t.getY(), t.getZ() + 0.5, macfly.getYRot(), macfly.getXRot());
                    macfly.getNavigation().stop();
                    return;
                }
            }
        }
    }

    /** Attacks whatever last hurt his best friend. */
    static class DefendOwnerGoal extends TargetGoal {
        private final MacflyEntity macfly;
        private LivingEntity attacker;
        private int timestamp;

        DefendOwnerGoal(MacflyEntity macfly) {
            super(macfly, false);
            this.macfly = macfly;
            this.setFlags(EnumSet.of(Goal.Flag.TARGET));
        }

        @Override
        public boolean canUse() {
            Player o = macfly.getOwner();
            if (o == null) return false;
            attacker = o.getLastHurtByMob();
            int ts = o.getLastHurtByMobTimestamp();
            return ts != timestamp && attacker != null && attacker != macfly
                    && this.canAttack(attacker, TargetingConditions.DEFAULT);
        }

        @Override
        public void start() {
            macfly.setTarget(attacker);
            Player o = macfly.getOwner();
            if (o != null) timestamp = o.getLastHurtByMobTimestamp();
            super.start();
        }
    }
}
