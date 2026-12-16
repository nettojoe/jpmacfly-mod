package com.jpmacfly.block;

import com.jpmacfly.util.Sfx;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class TrophyBlock extends Block {
    private static final VoxelShape SHAPE = Block.box(3, 0, 3, 13, 14, 13);
    private static final float[] PITCHES = {0.8F, 1.0F, 1.26F, 1.5F, 1.78F, 2.0F};

    public TrophyBlock(Properties properties) {
        super(properties);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (level instanceof ServerLevel sl) {
            double x = pos.getX() + 0.5;
            double y = pos.getY() + 1.0;
            double z = pos.getZ() + 0.5;
            sl.sendParticles(ParticleTypes.NOTE, x, y, z, 8, 0.4, 0.3, 0.4, 1.0);
            sl.sendParticles(ParticleTypes.FIREWORK, x, y, z, 15, 0.3, 0.3, 0.3, 0.05);
            sl.sendParticles(ParticleTypes.END_ROD, x, y, z, 10, 0.3, 0.3, 0.3, 0.03);
            for (int i = 0; i < 3; i++) {
                Sfx.play(level, x, y, z, "block.amethyst_block.chime", SoundSource.BLOCKS, 1.0F,
                        PITCHES[level.random.nextInt(PITCHES.length)]);
            }
            Sfx.play(level, x, y, z, "entity.firework_rocket.twinkle", SoundSource.BLOCKS, 0.8F, 1.2F);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
