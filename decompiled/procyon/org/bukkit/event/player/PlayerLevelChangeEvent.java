// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.player;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;

public class PlayerLevelChangeEvent extends PlayerEvent
{
    private static final HandlerList HANDLER_LIST;
    private final int oldLevel;
    private final int newLevel;
    
    @ApiStatus.Internal
    public PlayerLevelChangeEvent(@NotNull final Player player, final int oldLevel, final int newLevel) {
        super(player);
        this.oldLevel = oldLevel;
        this.newLevel = newLevel;
    }
    
    public int getOldLevel() {
        return this.oldLevel;
    }
    
    public int getNewLevel() {
        return this.newLevel;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return PlayerLevelChangeEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return PlayerLevelChangeEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
