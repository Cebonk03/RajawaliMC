// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;
import com.mojang.serialization.MapCodec;

public class BaseCoralPlantBlock extends BaseCoralPlantTypeBlock
{
    public static final MapCodec<BaseCoralPlantBlock> CODEC;
    private static final VoxelShape SHAPE;
    
    public MapCodec<BaseCoralPlantBlock> codec() {
        return BaseCoralPlantBlock.CODEC;
    }
    
    protected BaseCoralPlantBlock(final Properties properties) {
        super(properties);
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return BaseCoralPlantBlock.SHAPE;
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(BaseCoralPlantBlock::new);
        SHAPE = Block.column(12.0, 0.0, 15.0);
    }
}
