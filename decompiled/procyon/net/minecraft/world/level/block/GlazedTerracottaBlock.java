// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.BlockBehaviour;
import com.mojang.serialization.MapCodec;

public class GlazedTerracottaBlock extends HorizontalDirectionalBlock
{
    public static final MapCodec<GlazedTerracottaBlock> CODEC;
    
    public MapCodec<GlazedTerracottaBlock> codec() {
        return GlazedTerracottaBlock.CODEC;
    }
    
    public GlazedTerracottaBlock(final Properties properties) {
        super(properties);
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HorizontalDirectionalBlock.FACING);
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        return ((StateHolder<O, BlockState>)this.defaultBlockState()).setValue(HorizontalDirectionalBlock.FACING, context.getHorizontalDirection().getOpposite());
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(GlazedTerracottaBlock::new);
    }
}
