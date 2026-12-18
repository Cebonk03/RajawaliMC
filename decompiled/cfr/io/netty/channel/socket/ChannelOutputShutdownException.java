/*
 * Decompiled with CFR 0.152.
 */
package io.netty.channel.socket;

import java.io.IOException;

public final class ChannelOutputShutdownException
extends IOException {
    private static final long serialVersionUID = 6712549938359321378L;
    private static transient /* synthetic */ String EkxcfkIkiy = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public ChannelOutputShutdownException(String msg) {
        super(msg);
    }

    public ChannelOutputShutdownException(String msg, Throwable cause) {
        super(msg, cause);
    }
}

