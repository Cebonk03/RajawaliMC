// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.block;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.inventory.ItemStack;
import java.util.List;
import org.bukkit.block.Block;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.block.BlockExpEvent;

@NullMarked
public class BlockBreakBlockEvent extends BlockExpEvent
{
    private static final HandlerList HANDLER_LIST;
    private final Block source;
    private final List<ItemStack> drops;
    
    @ApiStatus.Internal
    public BlockBreakBlockEvent(final Block block, final Block source, final List<ItemStack> drops) {
        super(block, 0);
        this.source = source;
        this.drops = drops;
    }
    
    public List<ItemStack> getDrops() {
        return this.drops;
    }
    
    public Block getSource() {
        return this.source;
    }
    
    @Override
    public HandlerList getHandlers() {
        return BlockBreakBlockEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return BlockBreakBlockEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
