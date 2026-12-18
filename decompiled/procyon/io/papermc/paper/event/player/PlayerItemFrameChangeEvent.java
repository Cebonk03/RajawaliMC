// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.player;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.entity.ItemFrame;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Cancellable;
import org.bukkit.event.player.PlayerEvent;

@NullMarked
public class PlayerItemFrameChangeEvent extends PlayerEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final ItemFrame itemFrame;
    private final ItemFrameChangeAction action;
    private ItemStack itemStack;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public PlayerItemFrameChangeEvent(final Player player, final ItemFrame itemFrame, final ItemStack itemStack, final ItemFrameChangeAction action) {
        super(player);
        this.itemFrame = itemFrame;
        this.itemStack = itemStack;
        this.action = action;
    }
    
    public ItemFrame getItemFrame() {
        return this.itemFrame;
    }
    
    public ItemStack getItemStack() {
        return this.itemStack;
    }
    
    public void setItemStack(final ItemStack itemStack) {
        this.itemStack = ((itemStack == null) ? ItemStack.empty() : itemStack);
    }
    
    public ItemFrameChangeAction getAction() {
        return this.action;
    }
    
    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }
    
    @Override
    public void setCancelled(final boolean cancel) {
        this.cancelled = cancel;
    }
    
    @Override
    public HandlerList getHandlers() {
        return PlayerItemFrameChangeEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return PlayerItemFrameChangeEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
    
    public enum ItemFrameChangeAction
    {
        PLACE, 
        REMOVE, 
        ROTATE;
    }
}
