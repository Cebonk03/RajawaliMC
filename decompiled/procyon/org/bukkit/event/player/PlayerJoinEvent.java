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

public class PlayerJoinEvent extends PlayerEvent
{
    private static final HandlerList HANDLER_LIST;
    private Component joinMessage;
    
    @ApiStatus.Internal
    public PlayerJoinEvent(@NotNull final Player playerJoined, @Nullable final Component joinMessage) {
        super(playerJoined);
        this.joinMessage = joinMessage;
    }
    
    @Deprecated(forRemoval = true)
    @ApiStatus.Internal
    public PlayerJoinEvent(@NotNull final Player playerJoined, @Nullable final String joinMessage) {
        super(playerJoined);
        this.joinMessage = ((joinMessage != null) ? LegacyComponentSerializer.legacySection().deserialize(joinMessage) : null);
    }
    
    @Nullable
    public Component joinMessage() {
        return this.joinMessage;
    }
    
    public void joinMessage(@Nullable final Component joinMessage) {
        this.joinMessage = joinMessage;
    }
    
    @Deprecated
    @Nullable
    public String getJoinMessage() {
        return (this.joinMessage == null) ? null : LegacyComponentSerializer.legacySection().serialize(this.joinMessage);
    }
    
    @Deprecated
    public void setJoinMessage(@Nullable final String joinMessage) {
        this.joinMessage = ((joinMessage != null) ? LegacyComponentSerializer.legacySection().deserialize(joinMessage) : null);
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return PlayerJoinEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return PlayerJoinEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
