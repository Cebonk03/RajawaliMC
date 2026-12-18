// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.exception;

import org.bukkit.plugin.Plugin;

public class ServerPluginEnableDisableException extends ServerPluginException
{
    public ServerPluginEnableDisableException(final String message, final Throwable cause, final Plugin responsiblePlugin) {
        super(message, cause, responsiblePlugin);
    }
    
    public ServerPluginEnableDisableException(final Throwable cause, final Plugin responsiblePlugin) {
        super(cause, responsiblePlugin);
    }
    
    protected ServerPluginEnableDisableException(final String message, final Throwable cause, final boolean enableSuppression, final boolean writableStackTrace, final Plugin responsiblePlugin) {
        super(message, cause, enableSuppression, writableStackTrace, responsiblePlugin);
    }
}
