// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import com.mojang.serialization.MapCodec;

public class TintedGlassBlock extends TransparentBlock
{
    public static final MapCodec<TintedGlassBlock> CODEC;
    
    public MapCodec<TintedGlassBlock> codec() {
        return TintedGlassBlock.CODEC;
    }
    
    public TintedGlassBlock(final Properties properties) {
        super(properties);
    }
    
    @Override
    protected boolean propagatesSkylightDown(final BlockState state) {
        return false;
    }
    
    @Override
    protected int getLightBlock(final BlockState state) {
        return 15;
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(TintedGlassBlock::new);
    }
}
