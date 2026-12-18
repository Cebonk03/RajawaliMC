/*
 * Decompiled with CFR 0.152.
 */
package com.destroystokyo.paper.exception;

import com.destroystokyo.paper.exception.ServerPluginException;
import com.google.common.base.Preconditions;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

public class ServerPluginMessageException
extends ServerPluginException {
    private final Player player;
    private final String channel;
    private final byte[] data;
    private static transient /* synthetic */ String LDSvydHXpW = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public ServerPluginMessageException(String message, Throwable cause, Plugin responsiblePlugin, Player player, String channel, byte[] data) {
        super(message, cause, responsiblePlugin);
        this.player = Preconditions.checkNotNull(player, "player");
        this.channel = Preconditions.checkNotNull(channel, "channel");
        this.data = Preconditions.checkNotNull(data, "data");
    }

    public ServerPluginMessageException(Throwable cause, Plugin responsiblePlugin, Player player, String channel, byte[] data) {
        super(cause, responsiblePlugin);
        this.player = Preconditions.checkNotNull(player, "player");
        this.channel = Preconditions.checkNotNull(channel, "channel");
        this.data = Preconditions.checkNotNull(data, "data");
    }

    protected ServerPluginMessageException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace, Plugin responsiblePlugin, Player player, String channel, byte[] data) {
        super(message, cause, enableSuppression, writableStackTrace, responsiblePlugin);
        this.player = Preconditions.checkNotNull(player, "player");
        this.channel = Preconditions.checkNotNull(channel, "channel");
        this.data = Preconditions.checkNotNull(data, "data");
    }

    public String getChannel() {
        return this.channel;
    }

    public byte[] getData() {
        return this.data;
    }

    public Player getPlayer() {
        return this.player;
    }
}

