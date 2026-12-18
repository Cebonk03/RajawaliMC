// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.jsonrpc;

import io.netty.bootstrap.AbstractBootstrap;
import com.mojang.logging.LogUtils;
import java.util.function.Consumer;
import java.net.InetSocketAddress;
import io.netty.channel.ChannelFuture;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.ChannelPipeline;
import net.minecraft.server.jsonrpc.websocket.JsonToWebSocketEncoder;
import net.minecraft.server.jsonrpc.websocket.WebSocketToJsonCodec;
import io.netty.handler.codec.http.websocketx.WebSocketServerProtocolHandler;
import io.netty.handler.codec.http.HttpObjectAggregator;
import io.netty.handler.codec.http.HttpServerCodec;
import io.netty.channel.ChannelException;
import io.netty.channel.ChannelOption;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.channel.ChannelHandler;
import io.netty.handler.logging.LoggingHandler;
import io.netty.handler.logging.LogLevel;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.handler.ssl.SslContext;
import net.minecraft.server.jsonrpc.internalapi.MinecraftApi;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import com.google.common.collect.Sets;
import java.util.Set;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.Channel;
import net.minecraft.server.jsonrpc.security.AuthenticationHandler;
import com.google.common.net.HostAndPort;
import org.slf4j.Logger;

public class ManagementServer
{
    private static final Logger LOGGER;
    private final HostAndPort hostAndPort;
    final AuthenticationHandler authenticationHandler;
    private Channel serverChannel;
    private final NioEventLoopGroup nioEventLoopGroup;
    private final Set<Connection> connections;
    
    public ManagementServer(final HostAndPort hostAndPort, final AuthenticationHandler authenticationHandler) {
        this.connections = Sets.newIdentityHashSet();
        this.hostAndPort = hostAndPort;
        this.authenticationHandler = authenticationHandler;
        this.nioEventLoopGroup = new NioEventLoopGroup(0, new ThreadFactoryBuilder().setNameFormat("Management server IO #%d").setDaemon(true).build());
    }
    
    public ManagementServer(final HostAndPort hostAndPort, final AuthenticationHandler authenticationHandler, final NioEventLoopGroup nioEventLoopGroup) {
        this.connections = Sets.newIdentityHashSet();
        this.hostAndPort = hostAndPort;
        this.authenticationHandler = authenticationHandler;
        this.nioEventLoopGroup = nioEventLoopGroup;
    }
    
    public void onConnected(final Connection connection) {
        synchronized (this.connections) {
            this.connections.add(connection);
        }
    }
    
    public void onDisconnected(final Connection connection) {
        synchronized (this.connections) {
            this.connections.remove(connection);
        }
    }
    
    public void startWithoutTls(final MinecraftApi api) {
        this.start(api, null);
    }
    
    public void startWithTls(final MinecraftApi api, final SslContext context) {
        this.start(api, context);
    }
    
    private void start(final MinecraftApi api, final SslContext context) {
        final JsonRpcLogger jsonRpcLogger = new JsonRpcLogger();
        final ChannelFuture channelFuture = ((AbstractBootstrap<ServerBootstrap, C>)((AbstractBootstrap<ServerBootstrap, Channel>)((AbstractBootstrap<ServerBootstrap, C>)new ServerBootstrap()).handler((ChannelHandler)new LoggingHandler(LogLevel.DEBUG))).channel(NioServerSocketChannel.class).childHandler(new ChannelInitializer<Channel>() {
            @Override
            protected void initChannel(final Channel channel) {
                try {
                    channel.config().setOption(ChannelOption.TCP_NODELAY, true);
                }
                catch (final ChannelException ex) {}
                final ChannelPipeline channelPipeline = channel.pipeline();
                if (context != null) {
                    channelPipeline.addLast((ChannelHandler)context.newHandler(channel.alloc()));
                }
                channelPipeline.addLast((ChannelHandler)new HttpServerCodec()).addLast((ChannelHandler)new HttpObjectAggregator(65536)).addLast(ManagementServer.this.authenticationHandler).addLast((ChannelHandler)new WebSocketServerProtocolHandler("/")).addLast(new WebSocketToJsonCodec()).addLast(new JsonToWebSocketEncoder()).addLast(new Connection(channel, ManagementServer.this, api, jsonRpcLogger));
            }
        }).group((EventLoopGroup)this.nioEventLoopGroup)).localAddress(this.hostAndPort.getHost(), this.hostAndPort.getPort()).bind();
        this.serverChannel = channelFuture.channel();
        channelFuture.syncUninterruptibly();
        ManagementServer.LOGGER.info("Json-RPC Management connection listening on {}:{}", this.hostAndPort.getHost(), this.getPort());
    }
    
    public void stop(final boolean shutdownThreads) throws InterruptedException {
        if (this.serverChannel != null) {
            this.serverChannel.close().sync();
            this.serverChannel = null;
        }
        this.connections.clear();
        if (shutdownThreads) {
            this.nioEventLoopGroup.shutdownGracefully().sync();
        }
    }
    
    public void tick() {
        this.forEachConnection(Connection::tick);
    }
    
    public int getPort() {
        return (this.serverChannel != null) ? ((InetSocketAddress)this.serverChannel.localAddress()).getPort() : this.hostAndPort.getPort();
    }
    
    void forEachConnection(final Consumer<Connection> action) {
        synchronized (this.connections) {
            this.connections.forEach(action);
        }
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
