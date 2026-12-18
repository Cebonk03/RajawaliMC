// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.exception;

import com.google.common.base.Preconditions;
import org.bukkit.plugin.Plugin;
import org.bukkit.entity.Player;

public class ServerPluginMessageException extends ServerPluginException
{
    private final Player player;
    private final String channel;
    private final byte[] data;
    
    public ServerPluginMessageException(final String message, final Throwable cause, final Plugin responsiblePlugin, final Player player, final String channel, final byte[] data) {
        super(message, cause, responsiblePlugin);
        this.player = Preconditions.checkNotNull(player, (Object)"player");
        this.channel = Preconditions.checkNotNull(channel, (Object)"channel");
        this.data = Preconditions.checkNotNull(data, (Object)"data");
    }
    
    public ServerPluginMessageException(final Throwable cause, final Plugin responsiblePlugin, final Player player, final String channel, final byte[] data) {
        super(cause, responsiblePlugin);
        this.player = Preconditions.checkNotNull(player, (Object)"player");
        this.channel = Preconditions.checkNotNull(channel, (Object)"channel");
        this.data = Preconditions.checkNotNull(data, (Object)"data");
    }
    
    protected ServerPluginMessageException(final String message, final Throwable cause, final boolean enableSuppression, final boolean writableStackTrace, final Plugin responsiblePlugin, final Player player, final String channel, final byte[] data) {
        super(message, cause, enableSuppression, writableStackTrace, responsiblePlugin);
        this.player = Preconditions.checkNotNull(player, (Object)"player");
        this.channel = Preconditions.checkNotNull(channel, (Object)"channel");
        this.data = Preconditions.checkNotNull(data, (Object)"data");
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
