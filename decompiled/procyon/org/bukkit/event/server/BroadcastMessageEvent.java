// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.server;

import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;
import java.util.Set;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class BroadcastMessageEvent extends ServerEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final Set<CommandSender> recipients;
    private Component message;
    private boolean cancelled;
    
    @Deprecated(since = "1.14", forRemoval = true)
    @ApiStatus.Internal
    public BroadcastMessageEvent(@NotNull final String message, @NotNull final Set<CommandSender> recipients) {
        this(false, message, recipients);
    }
    
    @Deprecated(forRemoval = true)
    @ApiStatus.Internal
    public BroadcastMessageEvent(final boolean isAsync, @NotNull final String message, @NotNull final Set<CommandSender> recipients) {
        super(isAsync);
        this.message = LegacyComponentSerializer.legacySection().deserialize(message);
        this.recipients = recipients;
    }
    
    @Deprecated(forRemoval = true)
    @ApiStatus.Internal
    public BroadcastMessageEvent(@NotNull final Component message, @NotNull final Set<CommandSender> recipients) {
        this(false, message, recipients);
    }
    
    @ApiStatus.Internal
    public BroadcastMessageEvent(final boolean isAsync, @NotNull final Component message, @NotNull final Set<CommandSender> recipients) {
        super(isAsync);
        this.message = message;
        this.recipients = recipients;
    }
    
    @NotNull
    public Component message() {
        return this.message;
    }
    
    public void message(@NotNull final Component message) {
        this.message = message;
    }
    
    @Deprecated
    @NotNull
    public String getMessage() {
        return LegacyComponentSerializer.legacySection().serialize(this.message);
    }
    
    @Deprecated
    public void setMessage(@NotNull final String message) {
        this.message = LegacyComponentSerializer.legacySection().deserialize(message);
    }
    
    @NotNull
    public Set<CommandSender> getRecipients() {
        return this.recipients;
    }
    
    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }
    
    @Override
    public void setCancelled(final boolean cancelled) {
        this.cancelled = cancelled;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return BroadcastMessageEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return BroadcastMessageEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
