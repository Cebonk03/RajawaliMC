// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;

public class BedItem extends BlockItem
{
    public BedItem(final Block block, final Properties properties) {
        super(block, properties);
    }
    
    @Override
    protected boolean placeBlock(final BlockPlaceContext context, final BlockState state) {
        return context.getLevel().setBlock(context.getClickedPos(), state, 26);
    }
}
