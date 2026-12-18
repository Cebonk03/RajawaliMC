// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.util.RandomSource;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;
import com.mojang.serialization.MapCodec;

public class WeepingVinesBlock extends GrowingPlantHeadBlock
{
    public static final MapCodec<WeepingVinesBlock> CODEC;
    private static final VoxelShape SHAPE;
    
    public MapCodec<WeepingVinesBlock> codec() {
        return WeepingVinesBlock.CODEC;
    }
    
    public WeepingVinesBlock(final Properties properties) {
        super(properties, Direction.DOWN, WeepingVinesBlock.SHAPE, false, 0.1);
    }
    
    @Override
    protected int getBlocksToGrowWhenBonemealed(final RandomSource random) {
        return NetherVines.getBlocksToGrowWhenBonemealed(random);
    }
    
    @Override
    protected Block getBodyBlock() {
        return Blocks.WEEPING_VINES_PLANT;
    }
    
    @Override
    protected boolean canGrowInto(final BlockState state) {
        return NetherVines.isValidGrowthState(state);
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(WeepingVinesBlock::new);
        SHAPE = Block.column(8.0, 9.0, 16.0);
    }
}
