// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.player;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Player;
import org.bukkit.Input;
import org.bukkit.event.HandlerList;

public class PlayerInputEvent extends PlayerEvent
{
    private static final HandlerList HANDLER_LIST;
    private final Input input;
    
    @ApiStatus.Internal
    public PlayerInputEvent(@NotNull final Player player, @NotNull final Input input) {
        super(player);
        this.input = input;
    }
    
    @NotNull
    public Input getInput() {
        return this.input;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return PlayerInputEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return PlayerInputEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
