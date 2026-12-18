// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;
import com.mojang.serialization.MapCodec;

public class WeepingVinesPlantBlock extends GrowingPlantBodyBlock
{
    public static final MapCodec<WeepingVinesPlantBlock> CODEC;
    private static final VoxelShape SHAPE;
    
    public MapCodec<WeepingVinesPlantBlock> codec() {
        return WeepingVinesPlantBlock.CODEC;
    }
    
    public WeepingVinesPlantBlock(final Properties properties) {
        super(properties, Direction.DOWN, WeepingVinesPlantBlock.SHAPE, false);
    }
    
    @Override
    protected GrowingPlantHeadBlock getHeadBlock() {
        return (GrowingPlantHeadBlock)Blocks.WEEPING_VINES;
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(WeepingVinesPlantBlock::new);
        SHAPE = Block.column(14.0, 0.0, 16.0);
    }
}
