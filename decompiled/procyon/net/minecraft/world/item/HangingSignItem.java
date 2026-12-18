// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item;

import net.minecraft.world.level.block.WallHangingSignBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.LevelReader;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;

public class HangingSignItem extends SignItem
{
    public HangingSignItem(final Block block, final Block wallBlock, final Properties properties) {
        super(properties, block, wallBlock, Direction.UP);
    }
    
    @Override
    protected boolean canPlace(final LevelReader level, final BlockState state, final BlockPos pos) {
        final Block block = state.getBlock();
        if (block instanceof final WallHangingSignBlock wallHangingSignBlock) {
            if (!wallHangingSignBlock.canPlace(state, level, pos)) {
                return false;
            }
        }
        if (super.canPlace(level, state, pos)) {
            return true;
        }
        return false;
    }
}
