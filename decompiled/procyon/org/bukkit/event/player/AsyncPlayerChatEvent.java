// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.player;

import java.util.IllegalFormatException;
import com.google.common.base.Preconditions;
import org.jetbrains.annotations.ApiStatus;
import com.universeprojects.config.UniverseConfig;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Player;
import java.util.Set;
import org.bukkit.event.HandlerList;
import org.bukkit.Warning;
import org.bukkit.event.Cancellable;

@Deprecated
@Warning(reason = "Don't nag on old event yet")
public class AsyncPlayerChatEvent extends PlayerEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private String message;
    private String format;
    private final Set<Player> recipients;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public AsyncPlayerChatEvent(final boolean async, @NotNull final Player player, @NotNull final String message, @NotNull final Set<Player> players) {
        super(player, async);
        this.format = "<%1$s> %2$s";
        this.message = (UniverseConfig.fixPluginPlaceholderExploits ? message.replaceAll("%([^%]+)%", " $1 ") : message);
        this.recipients = players;
    }
    
    @NotNull
    public String getMessage() {
        return this.message;
    }
    
    public void setMessage(@NotNull final String message) {
        this.message = message;
    }
    
    @NotNull
    public String getFormat() {
        return this.format;
    }
    
    public void setFormat(@NotNull final String format) throws IllegalFormatException, NullPointerException {
        Preconditions.checkArgument(format != null, (Object)"format cannot be null");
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
        return AsyncPlayerChatEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return AsyncPlayerChatEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
