// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import com.mojang.serialization.MapCodec;

public class MyceliumBlock extends SpreadingSnowyDirtBlock
{
    public static final MapCodec<MyceliumBlock> CODEC;
    
    public MapCodec<MyceliumBlock> codec() {
        return MyceliumBlock.CODEC;
    }
    
    public MyceliumBlock(final Properties properties) {
        super(properties);
    }
    
    @Override
    public void animateTick(final BlockState state, final Level level, final BlockPos pos, final RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (random.nextInt(10) == 0) {
            level.addParticle(ParticleTypes.MYCELIUM, pos.getX() + random.nextDouble(), pos.getY() + 1.1, pos.getZ() + random.nextDouble(), 0.0, 0.0, 0.0);
        }
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(MyceliumBlock::new);
    }
}
