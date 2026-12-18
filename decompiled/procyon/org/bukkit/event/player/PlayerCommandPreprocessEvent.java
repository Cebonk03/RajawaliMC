// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.player;

import com.google.common.base.Preconditions;
import org.jetbrains.annotations.ApiStatus;
import com.universeprojects.config.UniverseConfig;
import java.util.HashSet;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Player;
import java.util.Set;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class PlayerCommandPreprocessEvent extends PlayerEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private String message;
    private final Set<Player> recipients;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public PlayerCommandPreprocessEvent(@NotNull final Player player, @NotNull final String message) {
        super(player);
        this.recipients = new HashSet<Player>(player.getServer().getOnlinePlayers());
        this.message = (UniverseConfig.fixPluginPlaceholderExploits ? message.replaceAll("%([^%]+)%", " $1 ") : message);
    }
    
    @ApiStatus.Internal
    public PlayerCommandPreprocessEvent(@NotNull final Player player, @NotNull final String message, @NotNull final Set<Player> recipients) {
        super(player);
        this.recipients = recipients;
        this.message = (UniverseConfig.fixPluginPlaceholderExploits ? message.replaceAll("%([^%]+)%", " $1 ") : message);
    }
    
    @NotNull
    public String getMessage() {
        return this.message;
    }
    
    public void setMessage(@NotNull final String command) throws IllegalArgumentException {
        Preconditions.checkArgument(command != null, (Object)"Command cannot be null");
        Preconditions.checkArgument(!command.isEmpty(), (Object)"Command cannot be empty");
        this.message = command;
    }
    
    @Deprecated(since = "1.3.1", forRemoval = true)
    @NotNull
    public Set<Player> getRecipients() {
        return this.recipients;
    }
    
    @Deprecated(forRemoval = true)
    public void setPlayer(@NotNull final Player player) throws IllegalArgumentException {
        Preconditions.checkArgument(player != null, (Object)"Player cannot be null");
        this.player = player;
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
        return PlayerCommandPreprocessEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return PlayerCommandPreprocessEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
