// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.block;

import org.bukkit.Location;
import org.jetbrains.annotations.ApiStatus;
import org.bukkit.block.BlockFace;
import org.jetbrains.annotations.NotNull;
import org.bukkit.block.Block;
import java.util.List;
import org.bukkit.event.HandlerList;

public class BlockPistonRetractEvent extends BlockPistonEvent
{
    private static final HandlerList HANDLER_LIST;
    private final List<Block> blocks;
    
    @ApiStatus.Internal
    public BlockPistonRetractEvent(@NotNull final Block block, @NotNull final List<Block> blocks, @NotNull final BlockFace direction) {
        super(block, direction);
        this.blocks = blocks;
    }
    
    @Deprecated(since = "1.8")
    @NotNull
    public Location getRetractLocation() {
        return this.getBlock().getRelative(this.getDirection(), 2).getLocation();
    }
    
    @NotNull
    public List<Block> getBlocks() {
        return this.blocks;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return BlockPistonRetractEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return BlockPistonRetractEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
