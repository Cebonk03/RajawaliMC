// 
// Decompiled by Procyon v0.6.0
// 

package gg.hoplite.silvera.event.player;

import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;
import org.bukkit.event.player.PlayerEvent;

public class AttackCooldownUpdateEvent extends PlayerEvent implements Cancellable
{
    private static final HandlerList handlers;
    private boolean cancelled;
    
    public AttackCooldownUpdateEvent(@NotNull final Player who) {
        super(who);
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return AttackCooldownUpdateEvent.handlers;
    }
    
    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }
    
    @Override
    public void setCancelled(final boolean cancel) {
        this.cancelled = cancel;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return AttackCooldownUpdateEvent.handlers;
    }
    
    static {
        handlers = new HandlerList();
    }
}
