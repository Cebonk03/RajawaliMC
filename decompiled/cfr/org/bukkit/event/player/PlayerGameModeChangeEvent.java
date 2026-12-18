/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.event.player;

import net.kyori.adventure.text.Component;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class PlayerGameModeChangeEvent
extends PlayerEvent
implements Cancellable {
    private static final HandlerList HANDLER_LIST = new HandlerList();
    private final GameMode newGameMode;
    private final Cause cause;
    private Component cancelMessage;
    private boolean cancelled;
    private static transient /* synthetic */ String wPRSMaLDlL = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Deprecated(forRemoval=true)
    @ApiStatus.Internal
    public PlayerGameModeChangeEvent(@NotNull Player player, @NotNull GameMode newGameMode) {
        this(player, newGameMode, Cause.UNKNOWN, null);
    }

    @ApiStatus.Internal
    public PlayerGameModeChangeEvent(@NotNull Player player, @NotNull GameMode newGameMode, @NotNull Cause cause, @Nullable Component cancelMessage) {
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

    public void cancelMessage(@Nullable Component message) {
        this.cancelMessage = message;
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

    public static enum Cause {
        PLUGIN,
        COMMAND,
        DEFAULT_GAMEMODE,
        HARDCORE_DEATH,
        GAMEMODE_SWITCHER,
        UNKNOWN;

    }
}

