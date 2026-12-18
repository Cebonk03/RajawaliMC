// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.player;

import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Player;
import org.bukkit.inventory.MainHand;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Obsolete
public class PlayerChangedMainHandEvent extends PlayerEvent
{
    private static final HandlerList HANDLER_LIST;
    private final MainHand newMainHand;
    
    @ApiStatus.Internal
    public PlayerChangedMainHandEvent(@NotNull final Player player, @NotNull final MainHand newMainHand) {
        super(player);
        this.newMainHand = newMainHand;
    }
    
    @Deprecated(since = "1.21.4", forRemoval = true)
    @NotNull
    public MainHand getMainHand() {
        return (this.newMainHand == MainHand.LEFT) ? MainHand.RIGHT : MainHand.LEFT;
    }
    
    @NotNull
    public MainHand getNewMainHand() {
        return this.newMainHand;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return PlayerChangedMainHandEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return PlayerChangedMainHandEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
