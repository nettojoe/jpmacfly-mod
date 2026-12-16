package com.jpmacfly.entity;

import com.jpmacfly.quest.QuestManager;
import com.jpmacfly.util.Sfx;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;
import java.util.UUID;

/**
 * Silly, clumsy mini-boss. 40 HP, 1 heart of damage. It extends PathfinderMob (not Monster)
 * so it does not vanish on Peaceful difficulty.
 */
public class RoboBagunceiroEntity extends PathfinderMob implements Enemy {
    @Nullable
    private UUID questPlayer;

    public RoboBagunceiroEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 40.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.23D)
                .add(Attributes.ATTACK_DAMAGE, 2.0D) // 2 HP = 1 heart
                .add(Attributes.FOLLOW_RANGE, 32.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.4D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.0D, false));
        this.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, MacflyEntity.class, true));
    }

    public void setQuestPlayer(@Nullable UUID uuid) {
        this.questPlayer = uuid;
    }

    @Nullable
    public UUID getQuestPlayer() {
        return questPlayer;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level() instanceof ServerLevel sl) {
            // clumsy: sometimes trips and hops around
            if (this.random.nextInt(160) == 0 && this.onGround()) {
                this.setDeltaMovement(this.getDeltaMovement().add(
                        (this.random.nextDouble() - 0.5) * 0.5, 0.35, (this.random.nextDouble() - 0.5) * 0.5));
                Sfx.play(sl, getX(), getY(), getZ(), "entity.armor_stand.hit", SoundSource.HOSTILE, 0.8F, 1.6F);
                sl.sendParticles(ParticleTypes.NOTE, getX(), getY() + 2.4, getZ(), 3, 0.3, 0.2, 0.3, 1.0);
            }
            if (this.tickCount % 30 == 0) {
                sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, getX(), getY() + 2.3, getZ(), 2, 0.3, 0.1, 0.3, 0.0);
            }
        }
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (this.level() instanceof ServerLevel sl) {
            // harmless firework burst (particles only)
            sl.sendParticles(ParticleTypes.FIREWORK, getX(), getY() + 1.2, getZ(), 120, 0.9, 1.1, 0.9, 0.2);
            sl.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 1.2, getZ(), 40, 0.8, 1.0, 0.8, 0.1);
            sl.sendParticles(ParticleTypes.HEART, getX(), getY() + 1.5, getZ(), 10, 0.6, 0.6, 0.6, 0.05);
            Sfx.play(sl, getX(), getY(), getZ(), "entity.firework_rocket.blast", SoundSource.HOSTILE, 1.0F, 1.0F);
            Sfx.play(sl, getX(), getY(), getZ(), "entity.firework_rocket.twinkle", SoundSource.HOSTILE, 1.0F, 1.0F);
            if (questPlayer != null) {
                Player p = sl.getPlayerByUUID(questPlayer);
                if (p instanceof net.minecraft.server.level.ServerPlayer sp) {
                    QuestManager.markRobotDefeated(sp);
                }
            }
        }
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (questPlayer != null) {
            tag.putUUID("QuestPlayer", questPlayer);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.hasUUID("QuestPlayer")) {
            questPlayer = tag.getUUID("QuestPlayer");
        }
        this.setPersistenceRequired();
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return Sfx.get("block.note_block.bit");
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return Sfx.get("block.note_block.pling");
    }

    @Override
    protected SoundEvent getDeathSound() {
        return Sfx.get("entity.firework_rocket.blast");
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(Sfx.get("block.note_block.hat"), 0.5F, 1.0F);
    }
}
