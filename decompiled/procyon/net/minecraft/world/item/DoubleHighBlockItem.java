// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;

public class DoubleHighBlockItem extends BlockItem
{
    public DoubleHighBlockItem(final Block block, final Properties properties) {
        super(block, properties);
    }
    
    @Override
    protected boolean placeBlock(final BlockPlaceContext context, final BlockState state) {
        final Level level = context.getLevel();
        final BlockPos blockPos = context.getClickedPos().above();
        final BlockState blockState = level.isWaterAt(blockPos) ? Blocks.WATER.defaultBlockState() : Blocks.AIR.defaultBlockState();
        level.setBlock(blockPos, blockState, 27);
        return super.placeBlock(context, state);
    }
}
