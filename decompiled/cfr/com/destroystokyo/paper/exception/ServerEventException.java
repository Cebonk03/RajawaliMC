/*
 * Decompiled with CFR 0.152.
 */
package com.destroystokyo.paper.exception;

import com.destroystokyo.paper.exception.ServerPluginException;
import com.google.common.base.Preconditions;
import org.bukkit.event.Event;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;

public class ServerEventException
extends ServerPluginException {
    private final Listener listener;
    private final Event event;
    private static transient /* synthetic */ String dzXsRYlLCe = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public ServerEventException(String message, Throwable cause, Plugin responsiblePlugin, Listener listener, Event event) {
        super(message, cause, responsiblePlugin);
        this.listener = Preconditions.checkNotNull(listener, "listener");
        this.event = Preconditions.checkNotNull(event, "event");
    }

    public ServerEventException(Throwable cause, Plugin responsiblePlugin, Listener listener, Event event) {
        super(cause, responsiblePlugin);
        this.listener = Preconditions.checkNotNull(listener, "listener");
        this.event = Preconditions.checkNotNull(event, "event");
    }

    protected ServerEventException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace, Plugin responsiblePlugin, Listener listener, Event event) {
        super(message, cause, enableSuppression, writableStackTrace, responsiblePlugin);
        this.listener = Preconditions.checkNotNull(listener, "listener");
        this.event = Preconditions.checkNotNull(event, "event");
    }

    public Listener getListener() {
        return this.listener;
    }

    public Event getEvent() {
        return this.event;
    }
}

