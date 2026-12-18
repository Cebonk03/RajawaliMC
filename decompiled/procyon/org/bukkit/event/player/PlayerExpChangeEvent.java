// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.player;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;
import org.bukkit.entity.Entity;
import org.bukkit.event.HandlerList;

public class PlayerExpChangeEvent extends PlayerEvent
{
    private static final HandlerList HANDLER_LIST;
    @Nullable
    private final Entity source;
    private int exp;
    
    @ApiStatus.Internal
    public PlayerExpChangeEvent(@NotNull final Player player, final int expAmount) {
        this(player, null, expAmount);
    }
    
    @ApiStatus.Internal
    public PlayerExpChangeEvent(@NotNull final Player player, @Nullable final Entity sourceEntity, final int expAmount) {
        super(player);
        this.source = sourceEntity;
        this.exp = expAmount;
    }
    
    @Nullable
    public Entity getSource() {
        return this.source;
    }
    
    public int getAmount() {
        return this.exp;
    }
    
    public void setAmount(final int amount) {
        this.exp = amount;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return PlayerExpChangeEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return PlayerExpChangeEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
