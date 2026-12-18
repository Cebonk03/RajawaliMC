/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.plugin.messaging;

import org.bukkit.plugin.messaging.Messenger;

public class ChannelNameTooLongException
extends RuntimeException {
    private static transient /* synthetic */ String EfXMXLNUNY = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public ChannelNameTooLongException() {
        super("Attempted to send a Plugin Message to a channel that was too large. The maximum length a channel may be is " + Messenger.MAX_CHANNEL_SIZE + " chars.");
    }

    public ChannelNameTooLongException(int length, String shortenedChannel) {
        super("Attempted to send a Plugin Message to a channel that was too large. The maximum length a channel may be is " + Messenger.MAX_CHANNEL_SIZE + " chars (attempted " + length + " - '" + shortenedChannel + ".");
    }
}

