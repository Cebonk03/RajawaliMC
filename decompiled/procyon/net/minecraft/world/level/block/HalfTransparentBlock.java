// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import com.mojang.serialization.MapCodec;

public class HalfTransparentBlock extends Block
{
    public static final MapCodec<HalfTransparentBlock> CODEC;
    
    @Override
    protected MapCodec<? extends HalfTransparentBlock> codec() {
        return HalfTransparentBlock.CODEC;
    }
    
    protected HalfTransparentBlock(final Properties properties) {
        super(properties);
    }
    
    @Override
    protected boolean skipRendering(final BlockState state, final BlockState adjacentBlockState, final Direction side) {
        return adjacentBlockState.is(this) || super.skipRendering(state, adjacentBlockState, side);
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(HalfTransparentBlock::new);
    }
}
