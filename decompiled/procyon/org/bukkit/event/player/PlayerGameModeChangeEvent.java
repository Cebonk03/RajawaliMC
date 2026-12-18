// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.player;

import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Player;
import net.kyori.adventure.text.Component;
import org.bukkit.GameMode;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class PlayerGameModeChangeEvent extends PlayerEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final GameMode newGameMode;
    private final Cause cause;
    private Component cancelMessage;
    private boolean cancelled;
    
    @Deprecated(forRemoval = true)
    @ApiStatus.Internal
    public PlayerGameModeChangeEvent(@NotNull final Player player, @NotNull final GameMode newGameMode) {
        this(player, newGameMode, Cause.UNKNOWN, null);
    }
    
    @ApiStatus.Internal
    public PlayerGameModeChangeEvent(@NotNull final Player player, @NotNull final GameMode newGameMode, @NotNull final Cause cause, @Nullable final Component cancelMessage) {
        super(player);
        this.newGameMode = newGameMode;
        this.cause = cause;
        this.cancelMessage = cancelMessage;
    }
    
    @NotNull
    public GameMode getNewGameMode() {
        return this.newGameMode;
    }
    
    @NotNull
    public Cause getCause() {
        return this.cause;
    }
    
    @Nullable
    public Component cancelMessage() {
        return this.cancelMessage;
    }
    
    public void cancelMessage(@Nullable final Component message) {
        this.cancelMessage = message;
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
        return PlayerGameModeChangeEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return PlayerGameModeChangeEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
    
    public enum Cause
    {
        PLUGIN, 
        COMMAND, 
        DEFAULT_GAMEMODE, 
        HARDCORE_DEATH, 
        GAMEMODE_SWITCHER, 
        UNKNOWN;
    }
}
