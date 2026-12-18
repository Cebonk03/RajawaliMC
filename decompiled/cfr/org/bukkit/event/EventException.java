/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.event;

public class EventException
extends Exception {
    private static final long serialVersionUID = 3532808232324183999L;
    private final Throwable cause;
    private static transient /* synthetic */ String TkuzyYxusx = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public EventException(Throwable throwable) {
        this.cause = throwable;
    }

    public EventException() {
        this.cause = null;
    }

    public EventException(Throwable cause, String message) {
        super(message);
        this.cause = cause;
    }

    public EventException(String message) {
        super(message);
        this.cause = null;
    }

    @Override
    public Throwable getCause() {
        return this.cause;
    }
}

