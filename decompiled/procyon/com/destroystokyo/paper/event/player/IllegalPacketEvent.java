// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.event.player;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

@Deprecated(since = "1.16.4", forRemoval = true)
public class IllegalPacketEvent extends PlayerEvent
{
    private static final HandlerList HANDLER_LIST;
    @Nullable
    private final String type;
    @Nullable
    private final String exceptionMessage;
    @Nullable
    private String kickMessage;
    private boolean shouldKick;
    
    @ApiStatus.Internal
    public IllegalPacketEvent(@NotNull final Player player, @Nullable final String type, @Nullable final String kickMessage, @NotNull final Exception e) {
        super(player);
        this.shouldKick = true;
        this.type = type;
        this.kickMessage = kickMessage;
        this.exceptionMessage = e.getMessage();
    }
    
    public boolean isShouldKick() {
        return this.shouldKick;
    }
    
    public void setShouldKick(final boolean shouldKick) {
        this.shouldKick = shouldKick;
    }
    
    @Nullable
    public String getKickMessage() {
        return this.kickMessage;
    }
    
    public void setKickMessage(@Nullable final String kickMessage) {
        this.kickMessage = kickMessage;
    }
    
    @Nullable
    public String getType() {
        return this.type;
    }
    
    @Nullable
    public String getExceptionMessage() {
        return this.exceptionMessage;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return IllegalPacketEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return IllegalPacketEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
