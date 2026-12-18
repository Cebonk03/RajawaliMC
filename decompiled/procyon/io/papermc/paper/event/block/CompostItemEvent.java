// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.block;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.block.Block;
import org.bukkit.inventory.ItemStack;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.block.BlockEvent;

@NullMarked
public class CompostItemEvent extends BlockEvent
{
    private static final HandlerList HANDLER_LIST;
    private final ItemStack item;
    private boolean willRaiseLevel;
    
    @ApiStatus.Internal
    public CompostItemEvent(final Block composter, final ItemStack item, final boolean willRaiseLevel) {
        super(composter);
        this.item = item;
        this.willRaiseLevel = willRaiseLevel;
    }
    
    public ItemStack getItem() {
        return this.item;
    }
    
    public boolean willRaiseLevel() {
        return this.willRaiseLevel;
    }
    
    public void setWillRaiseLevel(final boolean willRaiseLevel) {
        this.willRaiseLevel = willRaiseLevel;
    }
    
    @Override
    public HandlerList getHandlers() {
        return CompostItemEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return CompostItemEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
