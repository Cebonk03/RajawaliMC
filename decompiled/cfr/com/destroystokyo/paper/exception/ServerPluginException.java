/*
 * Decompiled with CFR 0.152.
 */
package com.destroystokyo.paper.exception;

import com.destroystokyo.paper.exception.ServerException;
import com.google.common.base.Preconditions;
import org.bukkit.plugin.Plugin;

public class ServerPluginException
extends ServerException {
    private final Plugin responsiblePlugin;
    private static transient /* synthetic */ String JwosOYUBIK = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public ServerPluginException(String message, Throwable cause, Plugin responsiblePlugin) {
        super(message, cause);
        this.responsiblePlugin = Preconditions.checkNotNull(responsiblePlugin, "responsiblePlugin");
    }

    public ServerPluginException(Throwable cause, Plugin responsiblePlugin) {
        super(cause);
        this.responsiblePlugin = Preconditions.checkNotNull(responsiblePlugin, "responsiblePlugin");
    }

    protected ServerPluginException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace, Plugin responsiblePlugin) {
        super(message, cause, enableSuppression, writableStackTrace);
        this.responsiblePlugin = Preconditions.checkNotNull(responsiblePlugin, "responsiblePlugin");
    }

    public Plugin getResponsiblePlugin() {
        return this.responsiblePlugin;
    }
}

