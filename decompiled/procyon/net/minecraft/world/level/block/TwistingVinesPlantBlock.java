// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;
import com.mojang.serialization.MapCodec;

public class TwistingVinesPlantBlock extends GrowingPlantBodyBlock
{
    public static final MapCodec<TwistingVinesPlantBlock> CODEC;
    private static final VoxelShape SHAPE;
    
    public MapCodec<TwistingVinesPlantBlock> codec() {
        return TwistingVinesPlantBlock.CODEC;
    }
    
    public TwistingVinesPlantBlock(final Properties properties) {
        super(properties, Direction.UP, TwistingVinesPlantBlock.SHAPE, false);
    }
    
    @Override
    protected GrowingPlantHeadBlock getHeadBlock() {
        return (GrowingPlantHeadBlock)Blocks.TWISTING_VINES;
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(TwistingVinesPlantBlock::new);
        SHAPE = Block.column(8.0, 0.0, 16.0);
    }
}
