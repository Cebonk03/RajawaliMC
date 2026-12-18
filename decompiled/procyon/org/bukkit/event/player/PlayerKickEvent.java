// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.player;

import org.jetbrains.annotations.ApiStatus;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Player;
import net.kyori.adventure.text.Component;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class PlayerKickEvent extends PlayerEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private Component kickReason;
    private Component leaveMessage;
    private final Cause cause;
    private boolean cancelled;
    
    @Deprecated(forRemoval = true)
    @ApiStatus.Internal
    public PlayerKickEvent(@NotNull final Player playerKicked, @NotNull final String kickReason, @NotNull final String leaveMessage) {
        super(playerKicked);
        this.kickReason = LegacyComponentSerializer.legacySection().deserialize(kickReason);
        this.leaveMessage = LegacyComponentSerializer.legacySection().deserialize(leaveMessage);
        this.cause = Cause.UNKNOWN;
    }
    
    @Deprecated(forRemoval = true)
    @ApiStatus.Internal
    public PlayerKickEvent(@NotNull final Player playerKicked, @NotNull final Component kickReason, @NotNull final Component leaveMessage) {
        super(playerKicked);
        this.kickReason = kickReason;
        this.leaveMessage = leaveMessage;
        this.cause = Cause.UNKNOWN;
    }
    
    @ApiStatus.Internal
    public PlayerKickEvent(@NotNull final Player playerKicked, @NotNull final Component kickReason, @NotNull final Component leaveMessage, @NotNull final Cause cause) {
        super(playerKicked);
        this.kickReason = kickReason;
        this.leaveMessage = leaveMessage;
        this.cause = cause;
    }
    
    @NotNull
    public Component reason() {
        return this.kickReason;
    }
    
    public void reason(@NotNull final Component kickReason) {
        this.kickReason = kickReason;
    }
    
    @Deprecated
    @NotNull
    public String getReason() {
        return LegacyComponentSerializer.legacySection().serialize(this.kickReason);
    }
    
    @Deprecated
    public void setReason(@NotNull final String kickReason) {
        this.kickReason = LegacyComponentSerializer.legacySection().deserialize(kickReason);
    }
    
    @NotNull
    public Component leaveMessage() {
        return this.leaveMessage;
    }
    
    public void leaveMessage(@NotNull final Component leaveMessage) {
        this.leaveMessage = leaveMessage;
    }
    
    @Deprecated
    @NotNull
    public String getLeaveMessage() {
        return LegacyComponentSerializer.legacySection().serialize(this.leaveMessage);
    }
    
    @Deprecated
    public void setLeaveMessage(@NotNull final String leaveMessage) {
        this.leaveMessage = LegacyComponentSerializer.legacySection().deserialize(leaveMessage);
    }
    
    @NotNull
    public Cause getCause() {
        return this.cause;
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
    @Override
    public HandlerList getHandlers() {
        return PlayerKickEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return PlayerKickEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
    
    public enum Cause
    {
        PLUGIN, 
        WHITELIST, 
        BANNED, 
        IP_BANNED, 
        KICK_COMMAND, 
        FLYING_PLAYER, 
        FLYING_VEHICLE, 
        TIMEOUT, 
        IDLING, 
        INVALID_VEHICLE_MOVEMENT, 
        INVALID_PLAYER_MOVEMENT, 
        INVALID_ENTITY_ATTACKED, 
        INVALID_PAYLOAD, 
        INVALID_COOKIE, 
        SPAM, 
        ILLEGAL_ACTION, 
        ILLEGAL_CHARACTERS, 
        OUT_OF_ORDER_CHAT, 
        UNSIGNED_CHAT, 
        CHAT_VALIDATION_FAILED, 
        EXPIRED_PROFILE_PUBLIC_KEY, 
        INVALID_PUBLIC_KEY_SIGNATURE, 
        TOO_MANY_PENDING_CHATS, 
        SELF_INTERACTION, 
        DUPLICATE_LOGIN, 
        RESOURCE_PACK_REJECTION, 
        RESTART_COMMAND, 
        UNKNOWN;
    }
}
