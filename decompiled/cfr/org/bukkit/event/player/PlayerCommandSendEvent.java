/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.event.player;

import java.util.Collection;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

public class PlayerCommandSendEvent
extends PlayerEvent {
    private static final HandlerList HANDLER_LIST = new HandlerList();
    private final Collection<String> commands;
    private static transient /* synthetic */ String drfsWiYcLt = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @ApiStatus.Internal
    public PlayerCommandSendEvent(@NotNull Player player, @NotNull Collection<String> commands) {
        super(player);
        this.commands = commands;
    }

    @NotNull
    public Collection<String> getCommands() {
        return this.commands;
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

