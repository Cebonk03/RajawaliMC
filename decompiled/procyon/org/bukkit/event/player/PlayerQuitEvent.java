// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.player;

import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Player;
import net.kyori.adventure.text.Component;
import org.bukkit.event.HandlerList;

public class PlayerQuitEvent extends PlayerEvent
{
    private static final HandlerList HANDLER_LIST;
    private final QuitReason reason;
    private Component quitMessage;
    
    @Deprecated(forRemoval = true)
    @ApiStatus.Internal
    public PlayerQuitEvent(@NotNull final Player player, @Nullable final String quitMessage) {
        this(player, quitMessage, null);
    }
    
    @Deprecated(forRemoval = true)
    @ApiStatus.Internal
    public PlayerQuitEvent(@NotNull final Player player, @Nullable final String quitMessage, @Nullable final QuitReason quitReason) {
        super(player);
        this.quitMessage = ((quitMessage != null) ? LegacyComponentSerializer.legacySection().deserialize(quitMessage) : null);
        this.reason = ((quitReason == null) ? QuitReason.DISCONNECTED : quitReason);
    }
    
    @Deprecated(forRemoval = true)
    @ApiStatus.Internal
    public PlayerQuitEvent(@NotNull final Player player, @Nullable final Component quitMessage) {
        this(player, quitMessage, null);
    }
    
    @ApiStatus.Internal
    public PlayerQuitEvent(@NotNull final Player player, @Nullable final Component quitMessage, @Nullable final QuitReason quitReason) {
        super(player);
        this.quitMessage = quitMessage;
        this.reason = ((quitReason == null) ? QuitReason.DISCONNECTED : quitReason);
    }
    
    @Nullable
    public Component quitMessage() {
        return this.quitMessage;
    }
    
    public void quitMessage(@Nullable final Component quitMessage) {
        this.quitMessage = quitMessage;
    }
    
    @Deprecated
    @Nullable
    public String getQuitMessage() {
        return (this.quitMessage == null) ? null : LegacyComponentSerializer.legacySection().serialize(this.quitMessage);
    }
    
    @Deprecated
    public void setQuitMessage(@Nullable final String quitMessage) {
        this.quitMessage = ((quitMessage != null) ? LegacyComponentSerializer.legacySection().deserialize(quitMessage) : null);
    }
    
    @NotNull
    public QuitReason getReason() {
        return this.reason;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return PlayerQuitEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return PlayerQuitEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
    
    public enum QuitReason
    {
        DISCONNECTED, 
        KICKED, 
        TIMED_OUT, 
        ERRONEOUS_STATE;
    }
}
