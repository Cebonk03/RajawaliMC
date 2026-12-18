/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.util.netty;

import java.util.Locale;
import org.jetbrains.annotations.NotNull;

public enum NettyTransportType {
    IO_URING("io_uring"),
    KQUEUE("kqueue"),
    EPOLL("epoll"),
    NIO("nio");

    @NotNull
    private final String name;

    private NettyTransportType(String name) {
        this.name = name;
    }

    @NotNull
    public String getName() {
        return this.name;
    }

    public static NettyTransportType fromName(String name) {
        if (name == null) {
            return EPOLL;
        }
        return switch (name.toLowerCase(Locale.ROOT)) {
            case "io_uring" -> IO_URING;
            case "kqueue" -> KQUEUE;
            case "epoll" -> EPOLL;
            default -> NIO;
        };
    }
}

