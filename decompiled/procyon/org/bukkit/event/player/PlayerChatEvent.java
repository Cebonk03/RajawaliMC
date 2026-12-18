// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.player;

import com.google.common.base.Preconditions;
import org.jetbrains.annotations.ApiStatus;
import java.util.HashSet;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Player;
import java.util.Set;
import org.bukkit.event.HandlerList;
import org.bukkit.Warning;
import org.bukkit.event.Cancellable;

@Deprecated(since = "1.3.1")
@Warning(reason = "Listening to this event forces chat to wait for the main thread, delaying chat messages.")
public class PlayerChatEvent extends PlayerEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final Set<Player> recipients;
    private String message;
    private String format;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public PlayerChatEvent(@NotNull final Player player, @NotNull final String message) {
        super(player);
        this.message = message;
        this.format = "<%1$s> %2$s";
        this.recipients = new HashSet<Player>(player.getServer().getOnlinePlayers());
    }
    
    @ApiStatus.Internal
    public PlayerChatEvent(@NotNull final Player player, @NotNull final String message, @NotNull final String format, @NotNull final Set<Player> recipients) {
        super(player);
        this.message = message;
        this.format = format;
        this.recipients = recipients;
    }
    
    @NotNull
    public String getMessage() {
        return this.message;
    }
    
    public void setMessage(@NotNull final String message) {
        this.message = message;
    }
    
    public void setPlayer(@NotNull final Player player) {
        Preconditions.checkArgument(player != null, (Object)"Player cannot be null");
        this.player = player;
    }
    
    @NotNull
    public String getFormat() {
        return this.format;
    }
    
    public void setFormat(@NotNull final String format) {
        try {
            String.format(format, this.player, this.message);
        }
        catch (final RuntimeException ex) {
            ex.fillInStackTrace();
            throw ex;
        }
        this.format = format;
    }
    
    @NotNull
    public Set<Player> getRecipients() {
        return this.recipients;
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
        return PlayerChatEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return PlayerChatEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
