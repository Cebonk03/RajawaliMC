// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.network;

import io.netty.bootstrap.AbstractBootstrap;
import io.netty.util.HashedWheelTimer;
import io.netty.util.Timeout;
import java.util.concurrent.TimeUnit;
import io.netty.util.Timer;
import com.mojang.logging.LogUtils;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.PacketSendListener;
import net.minecraft.network.protocol.common.ClientboundDisconnectPacket;
import net.minecraft.network.chat.Component;
import net.minecraft.ReportedException;
import net.minecraft.CrashReport;
import org.spigotmc.SpigotConfig;
import io.netty.channel.local.LocalAddress;
import net.minecraft.SharedConstants;
import java.util.Iterator;
import io.netty.channel.ChannelPipeline;
import io.papermc.paper.network.ChannelInitializeListenerHolder;
import net.minecraft.network.PacketListener;
import io.netty.handler.codec.haproxy.HAProxyCommand;
import io.netty.handler.codec.haproxy.HAProxyMessage;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.handler.codec.haproxy.HAProxyMessageDecoder;
import net.minecraft.network.RateKickingConnection;
import net.minecraft.network.BandwidthDebugMonitor;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.ServerInfo;
import io.netty.handler.timeout.ReadTimeoutHandler;
import io.netty.handler.flush.FlushConsolidationHandler;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelException;
import io.netty.channel.ChannelOption;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.Channel;
import io.netty.bootstrap.ServerBootstrap;
import com.velocitypowered.natives.util.Natives;
import io.papermc.paper.configuration.GlobalConfiguration;
import java.io.IOException;
import java.net.SocketAddress;
import java.net.InetSocketAddress;
import java.net.InetAddress;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.Collections;
import com.google.common.collect.Lists;
import java.util.Queue;
import net.minecraft.network.Connection;
import io.netty.channel.ChannelFuture;
import java.util.List;
import net.minecraft.server.MinecraftServer;
import org.slf4j.Logger;

public class ServerConnectionListener
{
    private static final Logger LOGGER;
    final MinecraftServer server;
    public volatile boolean running;
    private final List<ChannelFuture> channels;
    final List<Connection> connections;
    private final Queue<Connection> pending;
    private static final boolean disableFlushConsolidation;
    
    public ServerConnectionListener(final MinecraftServer server) {
        this.channels = Collections.synchronizedList((List<ChannelFuture>)Lists.newArrayList());
        this.connections = Collections.synchronizedList((List<Connection>)Lists.newArrayList());
        this.pending = new ConcurrentLinkedQueue<Connection>();
        this.server = server;
        this.running = true;
    }
    
    private final void addPending() {
        Connection connection;
        while ((connection = this.pending.poll()) != null) {
            this.connections.add(connection);
            connection.isPending = false;
        }
    }
    
    public void startTcpServerListener(final InetAddress address, final int port) throws IOException {
        this.startTcpServerListener(new InetSocketAddress(address, port));
    }
    
    public void startTcpServerListener(final SocketAddress address) throws IOException {
        synchronized (this.channels) {
            final EventLoopGroupHolder eventLoopGroupHolder = EventLoopGroupHolder.remote(address, this.server.useNativeTransport(), this.server.isIoUringEnabled());
            if (GlobalConfiguration.get().proxies.proxyProtocol) {
                ServerConnectionListener.LOGGER.warn("Using HAProxy, please ensure the server port is adequately firewalled.");
            }
            ServerConnectionListener.LOGGER.info("Paper: Using " + Natives.compress.getLoadedVariant() + " compression from Velocity.");
            ServerConnectionListener.LOGGER.info("Paper: Using " + Natives.cipher.getLoadedVariant() + " cipher from Velocity.");
            this.channels.add(((AbstractBootstrap<ServerBootstrap, C>)((AbstractBootstrap<ServerBootstrap, C>)((AbstractBootstrap<ServerBootstrap, Channel>)new ServerBootstrap()).channel(eventLoopGroupHolder.serverChannelCls()).childHandler(new ChannelInitializer<Channel>() {
                @Override
                protected void initChannel(final Channel channel) {
                    try {
                        channel.config().setOption(ChannelOption.TCP_NODELAY, true);
                    }
                    catch (final ChannelException ex) {}
                    if (!ServerConnectionListener.disableFlushConsolidation) {
                        channel.pipeline().addFirst((ChannelHandler)new FlushConsolidationHandler());
                    }
                    final ChannelPipeline channelPipeline = channel.pipeline().addLast("timeout", (ChannelHandler)new ReadTimeoutHandler(30));
                    if (ServerConnectionListener.this.server.repliesToStatus()) {
                        channelPipeline.addLast("legacy_query", new LegacyQueryHandler(ServerConnectionListener.this.getServer()));
                    }
                    Connection.configureSerialization(channelPipeline, PacketFlow.SERVERBOUND, false, null);
                    final int rateLimitPacketsPerSecond = ServerConnectionListener.this.server.getRateLimitPacketsPerSecond();
                    final Connection connection = (rateLimitPacketsPerSecond > 0) ? new RateKickingConnection(rateLimitPacketsPerSecond) : new Connection(PacketFlow.SERVERBOUND);
                    if (GlobalConfiguration.get().proxies.proxyProtocol) {
                        channel.pipeline().addAfter("timeout", "haproxy-decoder", (ChannelHandler)new HAProxyMessageDecoder());
                        channel.pipeline().addAfter("haproxy-decoder", "haproxy-handler", new ChannelInboundHandlerAdapter(this) {
                            @Override
                            public void channelRead(final ChannelHandlerContext ctx, final Object msg) throws Exception {
                                if (msg instanceof final HAProxyMessage message) {
                                    if (message.command() == HAProxyCommand.PROXY) {
                                        final String realaddress = message.sourceAddress();
                                        final int realport = message.sourcePort();
                                        final SocketAddress socketaddr = new InetSocketAddress(realaddress, realport);
                                        final Connection connection = (Connection)channel.pipeline().get("packet_handler");
                                        connection.address = socketaddr;
                                        final String proxyAddress = message.destinationAddress();
                                        final int proxyPort = message.destinationPort();
                                        connection.haProxyAddress = new InetSocketAddress(proxyAddress, proxyPort);
                                    }
                                }
                                else {
                                    super.channelRead(ctx, msg);
                                }
                            }
                        });
                    }
                    ServerConnectionListener.this.pending.add(connection);
                    connection.configurePacketHandler(channelPipeline);
                    connection.setListenerForServerboundHandshake(new ServerHandshakePacketListenerImpl(ServerConnectionListener.this.server, connection));
                    ChannelInitializeListenerHolder.callListeners(channel);
                }
            }).group(eventLoopGroupHolder.eventLoopGroup())).localAddress(address)).option(ChannelOption.AUTO_READ, false).bind().syncUninterruptibly());
        }
    }
    
    public void acceptConnections() {
        synchronized (this.channels) {
            for (final ChannelFuture future : this.channels) {
                future.channel().config().setAutoRead(true);
            }
        }
    }
    
    public SocketAddress startMemoryChannel() {
        final ChannelFuture channelFuture;
        synchronized (this.channels) {
            channelFuture = ((AbstractBootstrap<ServerBootstrap, C>)((AbstractBootstrap<ServerBootstrap, Channel>)new ServerBootstrap()).channel(EventLoopGroupHolder.local().serverChannelCls()).childHandler(new ChannelInitializer<Channel>() {
                @Override
                protected void initChannel(final Channel channel) {
                    final Connection connection = new Connection(PacketFlow.SERVERBOUND);
                    connection.setListenerForServerboundHandshake(new MemoryServerHandshakePacketListenerImpl(ServerConnectionListener.this.server, connection));
                    ServerConnectionListener.this.connections.add(connection);
                    final ChannelPipeline channelPipeline = channel.pipeline();
                    Connection.configureInMemoryPipeline(channelPipeline, PacketFlow.SERVERBOUND);
                    if (SharedConstants.DEBUG_FAKE_LATENCY_MS > 0) {
                        channelPipeline.addLast("latency", new LatencySimulator(SharedConstants.DEBUG_FAKE_LATENCY_MS, SharedConstants.DEBUG_FAKE_JITTER_MS));
                    }
                    connection.configurePacketHandler(channelPipeline);
                }
            }).group(EventLoopGroupHolder.local().eventLoopGroup())).localAddress(LocalAddress.ANY).bind().syncUninterruptibly();
            this.channels.add(channelFuture);
        }
        return channelFuture.channel().localAddress();
    }
    
    public void stop() {
        this.running = false;
        for (final ChannelFuture channelFuture : this.channels) {
            try {
                channelFuture.channel().close().sync();
            }
            catch (final InterruptedException var4) {
                ServerConnectionListener.LOGGER.error("Interrupted whilst closing channel");
            }
        }
    }
    
    public void tick() {
        synchronized (this.connections) {
            this.addPending();
            if (SpigotConfig.playerShuffle > 0 && MinecraftServer.currentTick % SpigotConfig.playerShuffle == 0) {
                Collections.shuffle(this.connections);
            }
            final Iterator<Connection> iterator = this.connections.iterator();
            while (iterator.hasNext()) {
                final Connection connection = iterator.next();
                if (!connection.isConnecting()) {
                    if (connection.isConnected()) {
                        try {
                            connection.tick();
                        }
                        catch (final Exception var7) {
                            if (connection.isMemoryConnection()) {
                                throw new ReportedException(CrashReport.forThrowable(var7, "Ticking memory connection"));
                            }
                            ServerConnectionListener.LOGGER.warn("Failed to handle packet for {}", connection.getLoggableAddress(this.server.logIPs()), var7);
                            final Component component = Component.literal("Internal server error");
                            connection.send(new ClientboundDisconnectPacket(component), PacketSendListener.thenRun(() -> connection.disconnect(component)));
                            connection.setReadOnly();
                        }
                    }
                    else {
                        if (connection.preparing) {
                            continue;
                        }
                        iterator.remove();
                        connection.handleDisconnection();
                    }
                }
            }
        }
    }
    
    public MinecraftServer getServer() {
        return this.server;
    }
    
    public List<Connection> getConnections() {
        return this.connections;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        disableFlushConsolidation = Boolean.getBoolean("Paper.disableFlushConsolidate");
    }
    
    static class LatencySimulator extends ChannelInboundHandlerAdapter
    {
        private static final Timer TIMER;
        private final int delay;
        private final int jitter;
        private final List<DelayedMessage> queuedMessages;
        
        public LatencySimulator(final int delay, final int jitter) {
            this.queuedMessages = (List<DelayedMessage>)Lists.newArrayList();
            this.delay = delay;
            this.jitter = jitter;
        }
        
        @Override
        public void channelRead(final ChannelHandlerContext ctx, final Object msg) {
            this.delayDownstream(ctx, msg);
        }
        
        private void delayDownstream(final ChannelHandlerContext ctx, final Object msg) {
            final int i = this.delay + (int)(Math.random() * this.jitter);
            this.queuedMessages.add(new DelayedMessage(ctx, msg));
            LatencySimulator.TIMER.newTimeout(this::onTimeout, (long)i, TimeUnit.MILLISECONDS);
        }
        
        private void onTimeout(final Timeout timeout) {
            final DelayedMessage delayedMessage = this.queuedMessages.remove(0);
            delayedMessage.ctx.fireChannelRead(delayedMessage.msg);
        }
        
        static {
            TIMER = (Timer)new HashedWheelTimer();
        }
        
        static class DelayedMessage
        {
            public final ChannelHandlerContext ctx;
            public final Object msg;
            
            public DelayedMessage(final ChannelHandlerContext ctx, final Object msg) {
                this.ctx = ctx;
                this.msg = msg;
            }
        }
    }
}
