// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.tags.BlockTags;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;
import com.mojang.serialization.MapCodec;

public class NetherSproutsBlock extends VegetationBlock
{
    public static final MapCodec<NetherSproutsBlock> CODEC;
    private static final VoxelShape SHAPE;
    
    public MapCodec<NetherSproutsBlock> codec() {
        return NetherSproutsBlock.CODEC;
    }
    
    public NetherSproutsBlock(final Properties properties) {
        super(properties);
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return NetherSproutsBlock.SHAPE;
    }
    
    @Override
    protected boolean mayPlaceOn(final BlockState state, final BlockGetter level, final BlockPos pos) {
        return state.is(BlockTags.NYLIUM) || state.is(Blocks.SOUL_SOIL) || super.mayPlaceOn(state, level, pos);
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(NetherSproutsBlock::new);
        SHAPE = Block.column(12.0, 0.0, 3.0);
    }
}
