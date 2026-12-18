/*
 * Decompiled with CFR 0.152.
 */
package com.destroystokyo.paper.exception;

import com.destroystokyo.paper.exception.ServerPluginException;
import org.bukkit.plugin.Plugin;

public class ServerPluginEnableDisableException
extends ServerPluginException {
    private static transient /* synthetic */ String CvguIZhCMu = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public ServerPluginEnableDisableException(String message, Throwable cause, Plugin responsiblePlugin) {
        super(message, cause, responsiblePlugin);
    }

    public ServerPluginEnableDisableException(Throwable cause, Plugin responsiblePlugin) {
        super(cause, responsiblePlugin);
    }

    protected ServerPluginEnableDisableException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace, Plugin responsiblePlugin) {
        super(message, cause, enableSuppression, writableStackTrace, responsiblePlugin);
    }
}

