// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.player;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Player;
import org.bukkit.entity.Entity;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Cancellable;
import org.bukkit.event.player.PlayerEvent;

@NullMarked
public class PrePlayerAttackEntityEvent extends PlayerEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final Entity attacked;
    private final boolean willAttack;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public PrePlayerAttackEntityEvent(final Player player, final Entity attacked, final boolean willAttack) {
        super(player);
        this.attacked = attacked;
        this.willAttack = willAttack;
        this.cancelled = !willAttack;
    }
    
    public Entity getAttacked() {
        return this.attacked;
    }
    
    public boolean willAttack() {
        return this.willAttack;
    }
    
    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }
    
    @Override
    public void setCancelled(final boolean cancel) {
        if (!this.willAttack) {
            return;
        }
        this.cancelled = cancel;
    }
    
    @Override
    public HandlerList getHandlers() {
        return PrePlayerAttackEntityEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return PrePlayerAttackEntityEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
