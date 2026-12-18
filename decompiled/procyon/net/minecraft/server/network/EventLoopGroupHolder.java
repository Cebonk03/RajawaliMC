// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.network;

import io.netty.channel.epoll.EpollServerDomainSocketChannel;
import io.netty.channel.epoll.EpollDomainSocketChannel;
import io.netty.channel.local.LocalIoHandler;
import io.netty.channel.local.LocalServerChannel;
import io.netty.channel.local.LocalChannel;
import io.netty.channel.uring.IoUringIoHandler;
import io.netty.channel.uring.IoUringServerSocketChannel;
import io.netty.channel.uring.IoUringSocketChannel;
import io.netty.channel.kqueue.KQueueIoHandler;
import io.netty.channel.kqueue.KQueueServerSocketChannel;
import io.netty.channel.kqueue.KQueueSocketChannel;
import io.netty.channel.epoll.EpollIoHandler;
import io.netty.channel.epoll.EpollServerSocketChannel;
import io.netty.channel.epoll.EpollSocketChannel;
import io.netty.channel.nio.NioIoHandler;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.channel.MultiThreadIoEventLoopGroup;
import io.netty.channel.IoHandlerFactory;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import java.util.concurrent.ThreadFactory;
import io.netty.channel.unix.DomainSocketAddress;
import io.netty.channel.uring.IoUring;
import java.net.SocketAddress;
import io.papermc.paper.annotation.DoNotUse;
import io.netty.channel.epoll.Epoll;
import io.netty.channel.kqueue.KQueue;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.ServerChannel;
import io.netty.channel.Channel;

public abstract class EventLoopGroupHolder
{
    private static final EventLoopGroupHolder NIO;
    private static final EventLoopGroupHolder EPOLL;
    private static final EventLoopGroupHolder KQUEUE;
    private static final EventLoopGroupHolder IO_URING;
    private static final EventLoopGroupHolder LOCAL;
    private static final EventLoopGroupHolder EPOLL_UNIX_DOMAIN;
    private final String type;
    private final Class<? extends Channel> channelCls;
    private final Class<? extends ServerChannel> serverChannelCls;
    private volatile EventLoopGroup group;
    
    @Deprecated
    @DoNotUse
    public static EventLoopGroupHolder remote(final boolean tryNativeTransport) {
        if (tryNativeTransport) {
            if (KQueue.isAvailable()) {
                return EventLoopGroupHolder.KQUEUE;
            }
            if (Epoll.isAvailable()) {
                return EventLoopGroupHolder.EPOLL;
            }
        }
        return EventLoopGroupHolder.NIO;
    }
    
    public static EventLoopGroupHolder remote(final SocketAddress address, final boolean tryNativeTransport, final boolean ioUring) {
        if (tryNativeTransport) {
            if (ioUring && IoUring.isAvailable()) {
                return EventLoopGroupHolder.IO_URING;
            }
            if (KQueue.isAvailable()) {
                return EventLoopGroupHolder.KQUEUE;
            }
            if (Epoll.isAvailable()) {
                if (address instanceof DomainSocketAddress) {
                    return EventLoopGroupHolder.EPOLL_UNIX_DOMAIN;
                }
                return EventLoopGroupHolder.EPOLL;
            }
        }
        return EventLoopGroupHolder.NIO;
    }
    
    public static EventLoopGroupHolder local() {
        return EventLoopGroupHolder.LOCAL;
    }
    
    EventLoopGroupHolder(final String type, final Class<? extends Channel> channelCls, final Class<? extends ServerChannel> serverChannelCls) {
        this.type = type;
        this.channelCls = channelCls;
        this.serverChannelCls = serverChannelCls;
    }
    
    private ThreadFactory createThreadFactory() {
        return new ThreadFactoryBuilder().setNameFormat("Netty " + this.type + " IO #%d").setDaemon(true).build();
    }
    
    protected abstract IoHandlerFactory ioHandlerFactory();
    
    private EventLoopGroup createEventLoopGroup() {
        return new MultiThreadIoEventLoopGroup(this.createThreadFactory(), this.ioHandlerFactory());
    }
    
    public EventLoopGroup eventLoopGroup() {
        EventLoopGroup eventLoopGroup = this.group;
        if (eventLoopGroup == null) {
            synchronized (this) {
                eventLoopGroup = this.group;
                if (eventLoopGroup == null) {
                    eventLoopGroup = this.createEventLoopGroup();
                    this.group = eventLoopGroup;
                }
            }
        }
        return eventLoopGroup;
    }
    
    public Class<? extends Channel> channelCls() {
        return this.channelCls;
    }
    
    public Class<? extends ServerChannel> serverChannelCls() {
        return this.serverChannelCls;
    }
    
    static {
        NIO = new EventLoopGroupHolder((Class)NioSocketChannel.class, (Class)NioServerSocketChannel.class) {
            @Override
            protected IoHandlerFactory ioHandlerFactory() {
                return NioIoHandler.newFactory();
            }
        };
        EPOLL = new EventLoopGroupHolder((Class)EpollSocketChannel.class, (Class)EpollServerSocketChannel.class) {
            @Override
            protected IoHandlerFactory ioHandlerFactory() {
                return EpollIoHandler.newFactory();
            }
        };
        KQUEUE = new EventLoopGroupHolder((Class)KQueueSocketChannel.class, (Class)KQueueServerSocketChannel.class) {
            @Override
            protected IoHandlerFactory ioHandlerFactory() {
                return KQueueIoHandler.newFactory();
            }
        };
        IO_URING = new EventLoopGroupHolder((Class)IoUringSocketChannel.class, (Class)IoUringServerSocketChannel.class) {
            @Override
            protected IoHandlerFactory ioHandlerFactory() {
                return IoUringIoHandler.newFactory();
            }
        };
        LOCAL = new EventLoopGroupHolder((Class)LocalChannel.class, (Class)LocalServerChannel.class) {
            @Override
            protected IoHandlerFactory ioHandlerFactory() {
                return LocalIoHandler.newFactory();
            }
        };
        EPOLL_UNIX_DOMAIN = new EventLoopGroupHolder((Class)EpollDomainSocketChannel.class, (Class)EpollServerDomainSocketChannel.class) {
            @Override
            protected IoHandlerFactory ioHandlerFactory() {
                return EpollIoHandler.newFactory();
            }
        };
    }
}
