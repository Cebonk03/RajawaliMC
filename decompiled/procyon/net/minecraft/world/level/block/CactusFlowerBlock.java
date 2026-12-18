// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.core.Direction;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;
import com.mojang.serialization.MapCodec;

public class CactusFlowerBlock extends VegetationBlock
{
    public static final MapCodec<CactusFlowerBlock> CODEC;
    private static final VoxelShape SHAPE;
    
    public MapCodec<? extends CactusFlowerBlock> codec() {
        return CactusFlowerBlock.CODEC;
    }
    
    public CactusFlowerBlock(final Properties properties) {
        super(properties);
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return CactusFlowerBlock.SHAPE;
    }
    
    @Override
    protected boolean mayPlaceOn(final BlockState state, final BlockGetter level, final BlockPos pos) {
        final BlockState blockState = level.getBlockState(pos);
        return blockState.is(Blocks.CACTUS) || blockState.is(Blocks.FARMLAND) || blockState.isFaceSturdy(level, pos, Direction.UP, SupportType.CENTER);
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(CactusFlowerBlock::new);
        SHAPE = Block.column(14.0, 0.0, 12.0);
    }
}
