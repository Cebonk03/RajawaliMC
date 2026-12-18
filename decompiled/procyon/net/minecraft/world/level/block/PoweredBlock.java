// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import com.mojang.serialization.MapCodec;

public class PoweredBlock extends Block
{
    public static final MapCodec<PoweredBlock> CODEC;
    
    public MapCodec<PoweredBlock> codec() {
        return PoweredBlock.CODEC;
    }
    
    public PoweredBlock(final Properties properties) {
        super(properties);
    }
    
    @Override
    protected boolean isSignalSource(final BlockState state) {
        return true;
    }
    
    @Override
    protected int getSignal(final BlockState state, final BlockGetter level, final BlockPos pos, final Direction side) {
        return 15;
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(PoweredBlock::new);
    }
}
