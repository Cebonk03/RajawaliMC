/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.plugin.messaging;

public class ChannelNotRegisteredException
extends RuntimeException {
    private static transient /* synthetic */ String PaOxAmhIgo = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public ChannelNotRegisteredException() {
        this("Attempted to send a plugin message through an unregistered channel.");
    }

    public ChannelNotRegisteredException(String channel) {
        super("Attempted to send a plugin message through the unregistered channel `" + channel + "'.");
    }
}

