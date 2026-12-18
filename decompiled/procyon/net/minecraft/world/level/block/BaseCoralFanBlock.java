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

public class BaseCoralFanBlock extends BaseCoralPlantTypeBlock
{
    public static final MapCodec<BaseCoralFanBlock> CODEC;
    private static final VoxelShape SHAPE;
    
    public MapCodec<? extends BaseCoralFanBlock> codec() {
        return BaseCoralFanBlock.CODEC;
    }
    
    protected BaseCoralFanBlock(final Properties properties) {
        super(properties);
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return BaseCoralFanBlock.SHAPE;
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(BaseCoralFanBlock::new);
        SHAPE = Block.column(12.0, 0.0, 4.0);
    }
}
