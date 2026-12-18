// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.util.netty;

import java.util.Locale;
import org.jetbrains.annotations.NotNull;

public enum NettyTransportType
{
    IO_URING("io_uring"), 
    KQUEUE("kqueue"), 
    EPOLL("epoll"), 
    NIO("nio");
    
    @NotNull
    private final String name;
    
    private NettyTransportType(final String name) {
        this.name = name;
    }
    
    @NotNull
    public String getName() {
        return this.name;
    }
    
    public static NettyTransportType fromName(final String name) {
        if (name == null) {
            return NettyTransportType.EPOLL;
        }
        final String lowerCase = name.toLowerCase(Locale.ROOT);
        return switch (lowerCase) {
            case "io_uring" -> NettyTransportType.IO_URING;
            case "kqueue" -> NettyTransportType.KQUEUE;
            case "epoll" -> NettyTransportType.EPOLL;
            default -> NettyTransportType.NIO;
        };
    }
}
