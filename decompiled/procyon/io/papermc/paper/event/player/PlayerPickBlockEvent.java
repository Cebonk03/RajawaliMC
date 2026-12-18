// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.player;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Player;
import org.bukkit.block.Block;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class PlayerPickBlockEvent extends PlayerPickItemEvent
{
    private final Block block;
    
    @ApiStatus.Internal
    public PlayerPickBlockEvent(final Player player, final Block block, final boolean includeData, final int targetSlot, final int sourceSlot) {
        super(player, includeData, targetSlot, sourceSlot);
        this.block = block;
    }
    
    public Block getBlock() {
        return this.block;
    }
}
