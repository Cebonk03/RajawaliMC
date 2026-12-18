// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.block;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.block.Block;
import org.bukkit.block.data.type.Vault;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Cancellable;
import org.bukkit.event.block.BlockEvent;

@NullMarked
public class VaultChangeStateEvent extends BlockEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final Player player;
    private final Vault.State currentState;
    private final Vault.State newState;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public VaultChangeStateEvent(final Block vaultBlock, final Player player, final Vault.State currentState, final Vault.State newState) {
        super(vaultBlock);
        this.player = player;
        this.currentState = currentState;
        this.newState = newState;
    }
    
    public Player getPlayer() {
        return this.player;
    }
    
    public Vault.State getCurrentState() {
        return this.currentState;
    }
    
    public Vault.State getNewState() {
        return this.newState;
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
        return VaultChangeStateEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return VaultChangeStateEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
