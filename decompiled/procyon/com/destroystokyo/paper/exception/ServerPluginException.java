// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.exception;

import com.google.common.base.Preconditions;
import org.bukkit.plugin.Plugin;

public class ServerPluginException extends ServerException
{
    private final Plugin responsiblePlugin;
    
    public ServerPluginException(final String message, final Throwable cause, final Plugin responsiblePlugin) {
        super(message, cause);
        this.responsiblePlugin = Preconditions.checkNotNull(responsiblePlugin, (Object)"responsiblePlugin");
    }
    
    public ServerPluginException(final Throwable cause, final Plugin responsiblePlugin) {
        super(cause);
        this.responsiblePlugin = Preconditions.checkNotNull(responsiblePlugin, (Object)"responsiblePlugin");
    }
    
    protected ServerPluginException(final String message, final Throwable cause, final boolean enableSuppression, final boolean writableStackTrace, final Plugin responsiblePlugin) {
        super(message, cause, enableSuppression, writableStackTrace);
        this.responsiblePlugin = Preconditions.checkNotNull(responsiblePlugin, (Object)"responsiblePlugin");
    }
    
    public Plugin getResponsiblePlugin() {
        return this.responsiblePlugin;
    }
}
