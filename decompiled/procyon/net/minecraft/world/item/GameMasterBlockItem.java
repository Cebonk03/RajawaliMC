// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;

public class GameMasterBlockItem extends BlockItem
{
    public GameMasterBlockItem(final Block block, final Properties properties) {
        super(block, properties);
    }
    
    @Override
    protected BlockState getPlacementState(final BlockPlaceContext context) {
        final Player player = context.getPlayer();
        return (player != null && !player.canUseGameMasterBlocks()) ? null : super.getPlacementState(context);
    }
}
