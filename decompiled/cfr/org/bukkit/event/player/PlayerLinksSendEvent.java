/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.event.player;

import io.papermc.paper.connection.PlayerCommonConnection;
import io.papermc.paper.connection.PlayerConfigurationConnection;
import org.bukkit.ServerLinks;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

@ApiStatus.Experimental
public class PlayerLinksSendEvent
extends Event {
    private static final HandlerList HANDLER_LIST = new HandlerList();
    private final ServerLinks links;
    private final PlayerCommonConnection connection;
    private static transient /* synthetic */ String eqGSnbwmpd = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @ApiStatus.Internal
    public PlayerLinksSendEvent(@NotNull PlayerConfigurationConnection connection, @NotNull ServerLinks links) {
        this.connection = connection;
        this.links = links;
    }

    @NotNull
    public PlayerCommonConnection getConnection() {
        return this.connection;
    }

    @NotNull
    public ServerLinks getLinks() {
        return this.links;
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

