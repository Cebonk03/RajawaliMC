/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.event.player;

import com.google.common.base.Preconditions;
import com.universeprojects.config.UniverseConfig;
import java.util.IllegalFormatException;
import java.util.Set;
import org.bukkit.Warning;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

@Deprecated
@Warning(reason="Don't nag on old event yet")
public class AsyncPlayerChatEvent
extends PlayerEvent
implements Cancellable {
    private static final HandlerList HANDLER_LIST = new HandlerList();
    private String message;
    private String format = "<%1$s> %2$s";
    private final Set<Player> recipients;
    private boolean cancelled;
    private static transient /* synthetic */ String yicRljOpsJ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @ApiStatus.Internal
    public AsyncPlayerChatEvent(boolean async, @NotNull Player player, @NotNull String message, @NotNull Set<Player> players) {
        super(player, async);
        this.message = UniverseConfig.fixPluginPlaceholderExploits ? message.replaceAll("%([^%]+)%", " $1 ") : message;
        this.recipients = players;
    }

    @NotNull
    public String getMessage() {
        return this.message;
    }

    public void setMessage(@NotNull String message) {
        this.message = message;
    }

    @NotNull
    public String getFormat() {
        return this.format;
    }

    public void setFormat(@NotNull String format) throws IllegalFormatException, NullPointerException {
        Preconditions.checkArgument(format != null, "format cannot be null");
        try {
            String.format(format, this.player, this.message);
        }
        catch (RuntimeException ex) {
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
    public void setCancelled(boolean cancel) {
        this.cancelled = cancel;
    }

    @Override
    @NotNull
    public HandlerList getHandlers() {
        return HANDLER_LIST;
    }

    @NotNull
    public static HandlerList getHandlerList() {
        return HANDLER_LIST;
    }
}

