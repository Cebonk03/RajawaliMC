// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import com.mojang.serialization.MapCodec;

public class CryingObsidianBlock extends Block
{
    public static final MapCodec<CryingObsidianBlock> CODEC;
    
    public MapCodec<CryingObsidianBlock> codec() {
        return CryingObsidianBlock.CODEC;
    }
    
    public CryingObsidianBlock(final Properties properties) {
        super(properties);
    }
    
    @Override
    public void animateTick(final BlockState state, final Level level, final BlockPos pos, final RandomSource random) {
        if (random.nextInt(5) == 0) {
            final Direction random2 = Direction.getRandom(random);
            if (random2 != Direction.UP) {
                final BlockPos blockPos = pos.relative(random2);
                final BlockState blockState = level.getBlockState(blockPos);
                if (!state.canOcclude() || !blockState.isFaceSturdy(level, blockPos, random2.getOpposite())) {
                    final double d = (random2.getStepX() == 0) ? random.nextDouble() : (0.5 + random2.getStepX() * 0.6);
                    final double d2 = (random2.getStepY() == 0) ? random.nextDouble() : (0.5 + random2.getStepY() * 0.6);
                    final double d3 = (random2.getStepZ() == 0) ? random.nextDouble() : (0.5 + random2.getStepZ() * 0.6);
                    level.addParticle(ParticleTypes.DRIPPING_OBSIDIAN_TEAR, pos.getX() + d, pos.getY() + d2, pos.getZ() + d3, 0.0, 0.0, 0.0);
                }
            }
        }
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(CryingObsidianBlock::new);
    }
}
