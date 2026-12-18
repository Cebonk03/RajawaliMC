// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import com.mojang.serialization.MapCodec;

public class WetSpongeBlock extends Block
{
    public static final MapCodec<WetSpongeBlock> CODEC;
    
    public MapCodec<WetSpongeBlock> codec() {
        return WetSpongeBlock.CODEC;
    }
    
    protected WetSpongeBlock(final Properties properties) {
        super(properties);
    }
    
    @Override
    protected void onPlace(final BlockState state, final Level level, final BlockPos pos, final BlockState oldState, final boolean movedByPiston) {
        if (level.environmentAttributes().getValue(EnvironmentAttributes.WATER_EVAPORATES, pos)) {
            level.setBlock(pos, Blocks.SPONGE.defaultBlockState(), 3);
            level.levelEvent(2009, pos, 0);
            level.playSound(null, pos, SoundEvents.WET_SPONGE_DRIES, SoundSource.BLOCKS, 1.0f, (1.0f + level.getRandom().nextFloat() * 0.2f) * 0.7f);
        }
    }
    
    @Override
    public void animateTick(final BlockState state, final Level level, final BlockPos pos, final RandomSource random) {
        final Direction random2 = Direction.getRandom(random);
        if (random2 != Direction.UP) {
            final BlockPos blockPos = pos.relative(random2);
            final BlockState blockState = level.getBlockState(blockPos);
            if (!state.canOcclude() || !blockState.isFaceSturdy(level, blockPos, random2.getOpposite())) {
                double d = pos.getX();
                double d2 = pos.getY();
                double d3 = pos.getZ();
                if (random2 == Direction.DOWN) {
                    d2 -= 0.05;
                    d += random.nextDouble();
                    d3 += random.nextDouble();
                }
                else {
                    d2 += random.nextDouble() * 0.8;
                    if (random2.getAxis() == Direction.Axis.X) {
                        d3 += random.nextDouble();
                        if (random2 == Direction.EAST) {
                            ++d;
                        }
                        else {
                            d += 0.05;
                        }
                    }
                    else {
                        d += random.nextDouble();
                        if (random2 == Direction.SOUTH) {
                            ++d3;
                        }
                        else {
                            d3 += 0.05;
                        }
                    }
                }
                level.addParticle(ParticleTypes.DRIPPING_WATER, d, d2, d3, 0.0, 0.0, 0.0);
            }
        }
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(WetSpongeBlock::new);
    }
}
