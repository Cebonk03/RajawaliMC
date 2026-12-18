// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network;

import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.network.protocol.ping.ClientboundPongResponsePacket;
import net.minecraft.network.protocol.game.ClientboundBossEventPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoRemovePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.protocol.game.ClientboundStopSoundPacket;
import net.minecraft.network.protocol.game.ClientboundSoundEntityPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.protocol.game.ClientboundClearTitlesPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundCommandSuggestionsPacket;
import net.minecraft.network.protocol.game.ClientboundDisguisedChatPacket;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerChatPacket;
import net.minecraft.network.protocol.common.ClientboundKeepAlivePacket;
import java.lang.invoke.MethodType;
import io.netty.util.concurrent.EventExecutor;
import java.lang.invoke.MethodHandles;
import net.minecraft.network.protocol.handshake.HandshakeProtocols;
import net.minecraft.util.Util;
import org.slf4j.MarkerFactory;
import com.mojang.logging.LogUtils;
import com.mojang.authlib.GameProfile;
import com.destroystokyo.paper.event.player.PlayerConnectionCloseEvent;
import com.velocitypowered.natives.compression.VelocityCompressor;
import io.papermc.paper.network.ConnectionEvent;
import com.velocitypowered.natives.compression.VelocityCompressorFactory;
import com.velocitypowered.natives.encryption.VelocityCipher;
import java.security.GeneralSecurityException;
import net.minecraft.util.CryptException;
import com.velocitypowered.natives.util.Natives;
import com.velocitypowered.natives.encryption.VelocityCipherFactory;
import javax.crypto.SecretKey;
import io.netty.channel.ChannelInboundHandler;
import io.netty.channel.ChannelOutboundHandler;
import io.netty.handler.flow.FlowControlHandler;
import io.netty.channel.ChannelPromise;
import io.netty.channel.ChannelOutboundHandlerAdapter;
import io.netty.channel.ChannelPipeline;
import io.netty.handler.timeout.ReadTimeoutHandler;
import io.netty.channel.ChannelException;
import io.netty.channel.ChannelOption;
import io.netty.channel.ChannelInitializer;
import io.netty.bootstrap.Bootstrap;
import net.minecraft.util.debugchart.LocalSampleLogger;
import net.minecraft.server.network.EventLoopGroupHolder;
import io.netty.channel.local.LocalServerChannel;
import io.netty.channel.local.LocalChannel;
import net.minecraft.util.Mth;
import net.minecraft.server.network.ServerLoginPacketListenerImpl;
import com.universeprojects.config.UniverseConfig;
import java.util.Iterator;
import io.netty.util.concurrent.Future;
import io.netty.util.concurrent.GenericFutureListener;
import java.util.function.Consumer;
import java.util.List;
import java.util.Collection;
import java.util.ArrayList;
import io.papermc.paper.util.MCUtil;
import io.netty.channel.ChannelFutureListener;
import net.minecraft.network.protocol.handshake.ClientIntentionPacket;
import net.minecraft.SharedConstants;
import net.minecraft.network.protocol.login.LoginProtocols;
import net.minecraft.network.protocol.login.ClientLoginPacketListener;
import net.minecraft.network.protocol.handshake.ClientIntent;
import net.minecraft.network.protocol.status.StatusProtocols;
import net.minecraft.network.protocol.status.ClientStatusPacketListener;
import net.minecraft.network.protocol.BundlerInfo;
import io.netty.channel.ChannelHandler;
import java.nio.channels.ClosedChannelException;
import io.netty.channel.ChannelFuture;
import java.util.Objects;
import java.util.concurrent.RejectedExecutionException;
import io.papermc.paper.util.ServerStopRejectedExecutionException;
import net.minecraft.server.RunningOnDifferentThreadException;
import io.papermc.paper.util.ObfHelper;
import io.papermc.paper.util.TraceUtil;
import net.minecraft.server.MinecraftServer;
import net.minecraft.network.protocol.login.ClientboundLoginDisconnectPacket;
import org.bukkit.event.player.PlayerQuitEvent;
import io.netty.handler.timeout.TimeoutException;
import io.netty.handler.codec.EncoderException;
import io.netty.channel.ChannelHandlerContext;
import java.util.HashMap;
import com.google.common.collect.Queues;
import net.minecraft.network.protocol.common.ClientboundDisconnectPacket;
import io.papermc.paper.adventure.PaperAdventure;
import io.papermc.paper.configuration.GlobalConfiguration;
import net.minecraft.server.network.ServerCommonPacketListenerImpl;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import java.lang.invoke.MethodHandle;
import org.bukkit.event.player.PlayerResourcePackStatusEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import java.util.Optional;
import java.util.Map;
import io.papermc.paper.util.IntervalledCounter;
import java.net.InetSocketAddress;
import com.mojang.authlib.properties.Property;
import java.util.UUID;
import java.net.SocketAddress;
import io.netty.channel.Channel;
import java.util.Queue;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.handshake.ServerHandshakePacketListener;
import org.slf4j.Marker;
import org.slf4j.Logger;
import net.minecraft.network.protocol.Packet;
import io.netty.channel.SimpleChannelInboundHandler;

public class Connection extends SimpleChannelInboundHandler<Packet<?>>
{
    private static final float AVERAGE_PACKETS_SMOOTHING = 0.75f;
    private static final Logger LOGGER;
    public static final Marker ROOT_MARKER;
    public static final Marker PACKET_MARKER;
    public static final Marker PACKET_RECEIVED_MARKER;
    public static final Marker PACKET_SENT_MARKER;
    private static final ProtocolInfo<ServerHandshakePacketListener> INITIAL_PROTOCOL;
    private final PacketFlow receiving;
    private volatile boolean sendLoginDisconnect;
    private final Queue<WrappedConsumer> pendingActions;
    public Channel channel;
    public SocketAddress address;
    public UUID spoofedUUID;
    public Property[] spoofedProfile;
    public boolean preparing;
    private volatile PacketListener disconnectListener;
    private volatile PacketListener packetListener;
    private DisconnectionDetails disconnectionDetails;
    private boolean encrypted;
    private boolean disconnectionHandled;
    private int receivedPackets;
    private int sentPackets;
    private float averageReceivedPackets;
    private float averageSentPackets;
    private int tickCount;
    private boolean handlingFault;
    private volatile DisconnectionDetails delayedDisconnect;
    BandwidthDebugMonitor bandwidthDebugMonitor;
    public String hostname;
    public int protocolVersion;
    public InetSocketAddress virtualHost;
    private static boolean enableExplicitFlush;
    protected final Object PACKET_LIMIT_LOCK;
    protected final IntervalledCounter allPacketCounts;
    protected final Map<Class<? extends Packet<?>>, IntervalledCounter> packetSpecificLimits;
    private boolean stopReadingPackets;
    public SocketAddress haProxyAddress;
    public Optional<Component> legacySavedLoginEventResultOverride;
    public boolean handledLegacyLoginEvent;
    public ServerPlayer savedPlayerForLegacyEvents;
    public PlayerResourcePackStatusEvent.Status resourcePackStatus;
    public boolean isPending;
    public boolean queueImmunity;
    private static final MethodHandle SAFE_EXECUTE;
    private static final int MAX_PER_TICK;
    private static int joinAttemptsThisTick;
    private static int currTick;
    private static int tickSecond;
    
    public final ServerPlayer getPlayer() {
        final PacketListener packetListener = this.packetListener;
        if (packetListener instanceof final ServerGamePacketListenerImpl impl) {
            return impl.player;
        }
        final PacketListener packetListener2 = this.packetListener;
        if (packetListener2 instanceof final ServerCommonPacketListenerImpl impl2) {
            return null;
        }
        return null;
    }
    
    private void killForPacketSpam() {
        this.sendPacket(new ClientboundDisconnectPacket(PaperAdventure.asVanilla(GlobalConfiguration.get().packetLimiter.kickMessage)), PacketSendListener.thenRun(() -> this.disconnect(PaperAdventure.asVanilla(GlobalConfiguration.get().packetLimiter.kickMessage))), true);
        this.setReadOnly();
        this.stopReadingPackets = true;
    }
    
    public Connection(final PacketFlow receiving) {
        this.sendLoginDisconnect = true;
        this.pendingActions = (Queue<WrappedConsumer>)Queues.newConcurrentLinkedQueue();
        this.preparing = true;
        this.hostname = "";
        this.PACKET_LIMIT_LOCK = new Object();
        this.allPacketCounts = (GlobalConfiguration.get().packetLimiter.allPackets.isEnabled() ? new IntervalledCounter((long)(GlobalConfiguration.get().packetLimiter.allPackets.interval() * 1.0E9)) : null);
        this.packetSpecificLimits = new HashMap<Class<? extends Packet<?>>, IntervalledCounter>();
        this.isPending = true;
        this.receiving = receiving;
    }
    
    @Override
    public void channelActive(final ChannelHandlerContext ctx) throws Exception {
        super.channelActive(ctx);
        this.channel = ctx.channel();
        this.address = this.channel.remoteAddress();
        this.preparing = false;
        if (this.delayedDisconnect != null) {
            this.disconnect(this.delayedDisconnect);
        }
    }
    
    @Override
    public void channelInactive(final ChannelHandlerContext ctx) {
        this.disconnect(Component.translatable("disconnect.endOfStream"));
    }
    
    @Override
    public void exceptionCaught(final ChannelHandlerContext ctx, Throwable exception) {
        if (exception instanceof EncoderException) {
            final Throwable cause = exception.getCause();
            if (cause instanceof final PacketEncoder.PacketTooLargeException packetTooLargeException) {
                final Packet<?> packet = packetTooLargeException.getPacket();
                if (packet.packetTooLarge(this)) {
                    ProtocolSwapHandler.handleOutboundTerminalPacket(ctx, packet);
                    return;
                }
                if (packet.isSkippable()) {
                    Connection.LOGGER.debug("Skipping packet due to errors", exception.getCause());
                    ProtocolSwapHandler.handleOutboundTerminalPacket(ctx, packet);
                    return;
                }
                exception = exception.getCause();
            }
        }
        if (exception instanceof SkipPacketException) {
            Connection.LOGGER.debug("Skipping packet due to errors", exception.getCause());
        }
        else {
            final boolean flag = !this.handlingFault;
            this.handlingFault = true;
            if (this.channel.isOpen()) {
                final ServerPlayer player = this.getPlayer();
                if (exception instanceof TimeoutException) {
                    Connection.LOGGER.debug("Timeout", exception);
                    if (player != null) {
                        player.quitReason = PlayerQuitEvent.QuitReason.TIMED_OUT;
                    }
                    this.disconnect(Component.translatable("disconnect.timeout"));
                }
                else {
                    final Component component = Component.translatable("disconnect.genericReason", "Internal Exception: " + String.valueOf(exception));
                    final PacketListener packetListener = this.packetListener;
                    DisconnectionDetails disconnectionDetails;
                    if (packetListener != null) {
                        disconnectionDetails = packetListener.createDisconnectionInfo(component, exception);
                    }
                    else {
                        disconnectionDetails = new DisconnectionDetails(component);
                    }
                    if (player != null) {
                        player.quitReason = PlayerQuitEvent.QuitReason.ERRONEOUS_STATE;
                    }
                    if (flag) {
                        Connection.LOGGER.debug("Failed to sent packet", exception);
                        final boolean doesDisconnectExist = this.packetListener.protocol() != ConnectionProtocol.STATUS && this.packetListener.protocol() != ConnectionProtocol.HANDSHAKING;
                        if (this.getSending() == PacketFlow.CLIENTBOUND && doesDisconnectExist) {
                            final Packet<?> packet2 = (Packet<?>)(this.sendLoginDisconnect ? new ClientboundLoginDisconnectPacket(component) : new ClientboundDisconnectPacket(component));
                            this.send(packet2, PacketSendListener.thenRun(() -> this.disconnect(disconnectionDetails)));
                        }
                        else {
                            this.disconnect(disconnectionDetails);
                        }
                        this.setReadOnly();
                    }
                    else {
                        Connection.LOGGER.debug("Double fault", exception);
                        this.disconnect(disconnectionDetails);
                    }
                }
            }
        }
        if (MinecraftServer.getServer().isDebugging()) {
            TraceUtil.printStackTrace(exception);
        }
    }
    
    @Override
    protected void channelRead0(final ChannelHandlerContext ctx, final Packet<?> packet) {
        if (this.channel.isOpen()) {
            final PacketListener packetListener = this.packetListener;
            if (packetListener == null) {
                throw new IllegalStateException("Received a packet before the packet listener was initialized");
            }
            if (this.stopReadingPackets) {
                return;
            }
            if (this.allPacketCounts != null || GlobalConfiguration.get().packetLimiter.overrides.containsKey(packet.getClass())) {
                final long time = System.nanoTime();
                synchronized (this.PACKET_LIMIT_LOCK) {
                    if (this.allPacketCounts != null) {
                        this.allPacketCounts.updateAndAdd(1L, time);
                        if (this.allPacketCounts.getRate() >= GlobalConfiguration.get().packetLimiter.allPackets.maxPacketRate()) {
                            this.killForPacketSpam();
                            return;
                        }
                    }
                    for (Class<?> check = packet.getClass(); check != Object.class; check = check.getSuperclass()) {
                        final GlobalConfiguration.PacketLimiter.PacketLimit packetSpecificLimit = GlobalConfiguration.get().packetLimiter.overrides.get(check);
                        if (packetSpecificLimit != null) {
                            if (packetSpecificLimit.isEnabled()) {
                                final IntervalledCounter counter = this.packetSpecificLimits.computeIfAbsent((Class<? extends Packet<?>>)check, clazz -> new IntervalledCounter((long)(packetSpecificLimit.interval() * 1.0E9)));
                                counter.updateAndAdd(1L, time);
                                if (counter.getRate() >= packetSpecificLimit.maxPacketRate()) {
                                    switch (packetSpecificLimit.action()) {
                                        case DROP: {
                                            return;
                                        }
                                        case KICK: {
                                            final String deobfedPacketName = ObfHelper.INSTANCE.deobfClassName(check.getName());
                                            final PacketListener packetListener2 = this.packetListener;
                                            String playerName;
                                            if (packetListener2 instanceof final ServerCommonPacketListenerImpl impl) {
                                                playerName = impl.getOwner().name();
                                            }
                                            else {
                                                playerName = this.getLoggableAddress(MinecraftServer.getServer().logIPs());
                                            }
                                            Connection.LOGGER.warn("{} kicked for packet spamming: {}", playerName, deobfedPacketName.substring(deobfedPacketName.lastIndexOf(".") + 1));
                                            this.killForPacketSpam();
                                            return;
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            if (packetListener.shouldHandleMessage(packet)) {
                try {
                    genericsFtw(packet, packetListener);
                }
                catch (final RunningOnDifferentThreadException ex) {}
                catch (final ServerStopRejectedExecutionException ex2) {}
                catch (final RejectedExecutionException var6) {
                    this.disconnect(Component.translatable("multiplayer.disconnect.server_shutdown"));
                }
                catch (final ClassCastException var7) {
                    Connection.LOGGER.error("Received {} that couldn't be processed", packet.getClass(), var7);
                    this.disconnect(Component.translatable("multiplayer.disconnect.invalid_packet"));
                }
                ++this.receivedPackets;
            }
        }
    }
    
    private static <T extends PacketListener> void genericsFtw(final Packet<T> packet, final PacketListener listener) {
        packet.handle((T)listener);
    }
    
    private void validateListener(final ProtocolInfo<?> protocolInfo, final PacketListener packetListener) {
        Objects.requireNonNull(packetListener, "packetListener");
        final PacketFlow packetFlow = packetListener.flow();
        if (packetFlow != this.receiving) {
            throw new IllegalStateException("Trying to set listener for wrong side: connection is " + String.valueOf(this.receiving) + ", but listener is " + String.valueOf(packetFlow));
        }
        final ConnectionProtocol connectionProtocol = packetListener.protocol();
        if (protocolInfo.id() != connectionProtocol) {
            throw new IllegalStateException("Listener protocol (" + String.valueOf(connectionProtocol) + ") does not match requested one " + String.valueOf(protocolInfo));
        }
    }
    
    private static void syncAfterConfigurationChange(final ChannelFuture future) {
        try {
            future.syncUninterruptibly();
        }
        catch (final Exception var2) {
            if (!(var2 instanceof ClosedChannelException)) {
                throw var2;
            }
            Connection.LOGGER.info("Connection closed during protocol change");
        }
    }
    
    public <T extends PacketListener> void setupInboundProtocol(final ProtocolInfo<T> protocolInfo, final T packetInfo) {
        this.validateListener(protocolInfo, packetInfo);
        if (protocolInfo.flow() != this.getReceiving()) {
            throw new IllegalStateException("Invalid inbound protocol: " + String.valueOf(protocolInfo.id()));
        }
        this.packetListener = packetInfo;
        this.disconnectListener = null;
        UnconfiguredPipelineHandler.InboundConfigurationTask inboundConfigurationTask = UnconfiguredPipelineHandler.setupInboundProtocol(protocolInfo);
        final BundlerInfo bundlerInfo = protocolInfo.bundlerInfo();
        if (bundlerInfo != null) {
            final PacketBundlePacker packetBundlePacker = new PacketBundlePacker(bundlerInfo);
            inboundConfigurationTask = inboundConfigurationTask.andThen(ctx -> ctx.pipeline().addAfter("decoder", "bundler", packetBundlePacker));
        }
        this.channel.writeAndFlush(inboundConfigurationTask);
    }
    
    public void setupOutboundProtocol(final ProtocolInfo<?> protocolInfo) {
        if (protocolInfo.flow() != this.getSending()) {
            throw new IllegalStateException("Invalid outbound protocol: " + String.valueOf(protocolInfo.id()));
        }
        UnconfiguredPipelineHandler.OutboundConfigurationTask outboundConfigurationTask = UnconfiguredPipelineHandler.setupOutboundProtocol(protocolInfo);
        final BundlerInfo bundlerInfo = protocolInfo.bundlerInfo();
        if (bundlerInfo != null) {
            final PacketBundleUnpacker packetBundleUnpacker = new PacketBundleUnpacker(bundlerInfo);
            outboundConfigurationTask = outboundConfigurationTask.andThen(ctx -> ctx.pipeline().addAfter("encoder", "unbundler", packetBundleUnpacker));
        }
        final boolean flag = protocolInfo.id() == ConnectionProtocol.LOGIN;
        this.channel.writeAndFlush(outboundConfigurationTask.andThen(ctx -> this.sendLoginDisconnect = flag));
    }
    
    public void setListenerForServerboundHandshake(final PacketListener packetListener) {
        if (this.packetListener != null) {
            throw new IllegalStateException("Listener already set");
        }
        if (this.receiving == PacketFlow.SERVERBOUND && packetListener.flow() == PacketFlow.SERVERBOUND && packetListener.protocol() == Connection.INITIAL_PROTOCOL.id()) {
            this.packetListener = packetListener;
            return;
        }
        throw new IllegalStateException("Invalid initial listener");
    }
    
    public void initiateServerboundStatusConnection(final String hostName, final int port, final ClientStatusPacketListener packetListener) {
        this.initiateServerboundConnection(hostName, port, StatusProtocols.SERVERBOUND, StatusProtocols.CLIENTBOUND, packetListener, ClientIntent.STATUS);
    }
    
    public void initiateServerboundPlayConnection(final String hostName, final int port, final ClientLoginPacketListener packetListener) {
        this.initiateServerboundConnection(hostName, port, LoginProtocols.SERVERBOUND, LoginProtocols.CLIENTBOUND, packetListener, ClientIntent.LOGIN);
    }
    
    public <S extends ServerboundPacketListener, C extends ClientboundPacketListener> void initiateServerboundPlayConnection(final String hostName, final int port, final ProtocolInfo<S> serverboundProtocol, final ProtocolInfo<C> clientbountProtocol, final C packetListener, final boolean isTransfer) {
        this.initiateServerboundConnection(hostName, port, serverboundProtocol, clientbountProtocol, packetListener, isTransfer ? ClientIntent.TRANSFER : ClientIntent.LOGIN);
    }
    
    private <S extends ServerboundPacketListener, C extends ClientboundPacketListener> void initiateServerboundConnection(final String hostName, final int port, final ProtocolInfo<S> serverboundProtocol, final ProtocolInfo<C> clientboundProtocol, final C packetListener, final ClientIntent intention) {
        if (serverboundProtocol.id() != clientboundProtocol.id()) {
            throw new IllegalStateException("Mismatched initial protocols");
        }
        this.disconnectListener = packetListener;
        this.runOnceConnected(connection -> {
            this.setupInboundProtocol(clientboundProtocol, packetListener);
            connection.sendPacket(new ClientIntentionPacket(SharedConstants.getCurrentVersion().protocolVersion(), hostName, port, intention), null, true);
            this.setupOutboundProtocol(serverboundProtocol);
        });
    }
    
    public void send(final Packet<?> packet) {
        this.send(packet, null);
    }
    
    public void send(final Packet<?> packet, final ChannelFutureListener sendListener) {
        this.send(packet, sendListener, true);
    }
    
    public void send(final Packet<?> packet, final ChannelFutureListener sendListener, final boolean flush) {
        final boolean connected = this.isConnected();
        if (!connected && !this.preparing) {
            return;
        }
        packet.onPacketDispatch(this.getPlayer());
        if (connected && (InnerUtil.canSendImmediate(this, packet) || (MCUtil.isMainThread() && packet.isReady() && this.pendingActions.isEmpty() && (packet.getExtraPackets() == null || packet.getExtraPackets().isEmpty())))) {
            this.sendPacket(packet, sendListener, flush);
        }
        else {
            final List<Packet<?>> extraPackets = InnerUtil.buildExtraPackets(packet);
            final boolean hasExtraPackets = extraPackets != null && !extraPackets.isEmpty();
            if (!hasExtraPackets) {
                this.pendingActions.add(new PacketSendAction(packet, sendListener, flush));
            }
            else {
                final List<PacketSendAction> actions = new ArrayList<PacketSendAction>(1 + extraPackets.size());
                actions.add(new PacketSendAction(packet, null, false));
                int i = 0;
                final int len = extraPackets.size();
                while (i < len) {
                    final Packet<?> extraPacket = extraPackets.get(i);
                    final boolean end = ++i == len;
                    actions.add(new PacketSendAction(extraPacket, end ? sendListener : null, end));
                }
                this.pendingActions.addAll((Collection<?>)actions);
            }
            this.flushQueue();
        }
    }
    
    public void runOnceConnected(final Consumer<Connection> action) {
        if (this.isConnected()) {
            this.flushQueue();
            action.accept(this);
        }
        else {
            this.pendingActions.add(new WrappedConsumer(action));
        }
    }
    
    private void sendPacket(final Packet<?> packet, final ChannelFutureListener sendListener, final boolean flush) {
        ++this.sentPackets;
        if (this.channel.eventLoop().inEventLoop()) {
            this.doSendPacket(packet, sendListener, flush);
        }
        else {
            final Runnable run = () -> this.doSendPacket(packet, sendListener, flush);
            if (flush) {
                this.channel.eventLoop().execute(run);
            }
            else {
                try {
                    Connection.SAFE_EXECUTE.invoke(this.channel.eventLoop(), run, this.channel.voidPromise(), (Void)null, true);
                }
                catch (final Throwable throwable) {
                    throw new RuntimeException(throwable);
                }
            }
        }
    }
    
    private void doSendPacket(final Packet<?> packet, final ChannelFutureListener sendListener, final boolean flush) {
        final ServerPlayer player = this.getPlayer();
        if (!this.isConnected()) {
            packet.onPacketDispatchFinish(player, null);
            return;
        }
        try {
            ChannelFuture channelFuture;
            if (sendListener != null) {
                channelFuture = (flush ? this.channel.writeAndFlush(packet) : this.channel.write(packet));
                channelFuture.addListener((GenericFutureListener<? extends Future<? super Void>>)sendListener);
            }
            else if (flush) {
                channelFuture = this.channel.writeAndFlush(packet, this.channel.voidPromise());
            }
            else {
                channelFuture = this.channel.write(packet, this.channel.voidPromise());
            }
            if (packet.hasFinishListener()) {
                channelFuture.addListener(future -> packet.onPacketDispatchFinish(player, future));
            }
        }
        catch (final Exception e) {
            Connection.LOGGER.error("NetworkException: {}", player, e);
            this.disconnect(Component.translatable("disconnect.genericReason", "Internal Exception: " + e.getMessage()));
            packet.onPacketDispatchFinish(player, null);
        }
    }
    
    public void flushChannel() {
        if (this.isConnected()) {
            this.flush();
        }
        else {
            this.pendingActions.add(new WrappedConsumer(Connection::flush));
        }
    }
    
    private void flush() {
        if (this.channel.eventLoop().inEventLoop()) {
            this.channel.flush();
        }
        else {
            this.channel.eventLoop().execute(() -> this.channel.flush());
        }
    }
    
    private boolean flushQueue() {
        if (!this.isConnected()) {
            return true;
        }
        if (MCUtil.isMainThread()) {
            return this.processQueue();
        }
        if (this.isPending) {
            synchronized (this.pendingActions) {
                return this.processQueue();
            }
        }
        return false;
    }
    
    private boolean processQueue() {
        if (this.pendingActions.isEmpty()) {
            return true;
        }
        final Iterator<WrappedConsumer> iterator = this.pendingActions.iterator();
        while (iterator.hasNext()) {
            final WrappedConsumer queued = iterator.next();
            if (queued == null) {
                return true;
            }
            if (queued.isConsumed()) {
                continue;
            }
            if (queued instanceof final PacketSendAction packetSendAction) {
                final Packet<?> packet = packetSendAction.packet;
                if (!packet.isReady()) {
                    return false;
                }
            }
            iterator.remove();
            if (!queued.tryMarkConsumed()) {
                continue;
            }
            queued.accept(this);
        }
        return true;
    }
    
    public void tick() {
        this.flushQueue();
        if (Connection.currTick != MinecraftServer.currentTick) {
            Connection.currTick = MinecraftServer.currentTick;
            if (UniverseConfig.throttleLoginsPerSecond) {
                if (++Connection.tickSecond > 20) {
                    Connection.tickSecond = 0;
                    Connection.joinAttemptsThisTick = 0;
                }
            }
            else {
                Connection.joinAttemptsThisTick = 0;
            }
        }
        final PacketListener packetListener = this.packetListener;
        Label_0120: {
            if (packetListener instanceof final TickablePacketListener tickablePacketListener) {
                final PacketListener packetListener2 = this.packetListener;
                if (packetListener2 instanceof final ServerLoginPacketListenerImpl loginPacketListener) {
                    if (loginPacketListener.state == ServerLoginPacketListenerImpl.State.VERIFYING && Connection.joinAttemptsThisTick++ >= Connection.MAX_PER_TICK) {
                        break Label_0120;
                    }
                }
                tickablePacketListener.tick();
            }
        }
        if (!this.isConnected() && !this.disconnectionHandled) {
            this.handleDisconnection();
        }
        if (this.channel != null && Connection.enableExplicitFlush) {
            this.channel.eventLoop().execute(() -> this.channel.flush());
        }
        if (this.tickCount++ % 20 == 0) {
            this.tickSecond();
        }
        if (this.bandwidthDebugMonitor != null) {
            this.bandwidthDebugMonitor.tick();
        }
    }
    
    protected void tickSecond() {
        this.averageSentPackets = Mth.lerp(0.75f, (float)this.sentPackets, this.averageSentPackets);
        this.averageReceivedPackets = Mth.lerp(0.75f, (float)this.receivedPackets, this.averageReceivedPackets);
        this.sentPackets = 0;
        this.receivedPackets = 0;
    }
    
    public SocketAddress getRemoteAddress() {
        return this.address;
    }
    
    public String getLoggableAddress(final boolean logIps) {
        if (this.address == null) {
            return "local";
        }
        return logIps ? this.address.toString() : "IP hidden";
    }
    
    public void disconnect(final Component reason) {
        this.disconnect(new DisconnectionDetails(reason));
    }
    
    public void disconnect(final DisconnectionDetails disconnectionDetails) {
        this.preparing = false;
        this.clearPacketQueue();
        if (this.channel == null) {
            this.delayedDisconnect = disconnectionDetails;
        }
        if (this.isConnected()) {
            this.channel.close();
            this.disconnectionDetails = disconnectionDetails;
        }
    }
    
    public boolean isMemoryConnection() {
        return this.channel instanceof LocalChannel || this.channel instanceof LocalServerChannel;
    }
    
    public PacketFlow getReceiving() {
        return this.receiving;
    }
    
    public PacketFlow getSending() {
        return this.receiving.getOpposite();
    }
    
    public static Connection connectToServer(final InetSocketAddress address, final EventLoopGroupHolder eventLoopGroupHolder, final LocalSampleLogger sampleLogger) {
        final Connection connection = new Connection(PacketFlow.CLIENTBOUND);
        if (sampleLogger != null) {
            connection.setBandwidthLogger(sampleLogger);
        }
        final ChannelFuture channelFuture = connect(address, eventLoopGroupHolder, connection);
        channelFuture.syncUninterruptibly();
        return connection;
    }
    
    public static ChannelFuture connect(final InetSocketAddress address, final EventLoopGroupHolder eventLoopGroupHolder, final Connection connection) {
        return ((Bootstrap)((Bootstrap)((Bootstrap)new Bootstrap().group(eventLoopGroupHolder.eventLoopGroup())).handler((ChannelHandler)new ChannelInitializer<Channel>() {
            @Override
            protected void initChannel(final Channel channel) {
                try {
                    channel.config().setOption(ChannelOption.TCP_NODELAY, true);
                }
                catch (final ChannelException ex) {}
                final ChannelPipeline channelPipeline = channel.pipeline().addLast("timeout", (ChannelHandler)new ReadTimeoutHandler(30));
                Connection.configureSerialization(channelPipeline, PacketFlow.CLIENTBOUND, false, connection.bandwidthDebugMonitor);
                connection.configurePacketHandler(channelPipeline);
            }
        })).channel((Class)eventLoopGroupHolder.channelCls())).connect(address.getAddress(), address.getPort());
    }
    
    private static String outboundHandlerName(final boolean clientbound) {
        return clientbound ? "encoder" : "outbound_config";
    }
    
    private static String inboundHandlerName(final boolean serverbound) {
        return serverbound ? "decoder" : "inbound_config";
    }
    
    public void configurePacketHandler(final ChannelPipeline pipeline) {
        pipeline.addLast("hackfix", new ChannelOutboundHandlerAdapter(this) {
            @Override
            public void write(final ChannelHandlerContext channelHandlerContext, final Object object, final ChannelPromise channelPromise) throws Exception {
                super.write(channelHandlerContext, object, channelPromise);
            }
        }).addLast("packet_handler", this);
    }
    
    public static void configureSerialization(final ChannelPipeline pipeline, final PacketFlow flow, final boolean memoryOnly, final BandwidthDebugMonitor bandwidthDebugMonitor) {
        final PacketFlow opposite = flow.getOpposite();
        final boolean flag = flow == PacketFlow.SERVERBOUND;
        final boolean flag2 = opposite == PacketFlow.SERVERBOUND;
        pipeline.addLast("splitter", createFrameDecoder(bandwidthDebugMonitor, memoryOnly)).addLast((ChannelHandler)new FlowControlHandler()).addLast(inboundHandlerName(flag), flag ? new PacketDecoder<Object>(Connection.INITIAL_PROTOCOL) : new UnconfiguredPipelineHandler.Inbound()).addLast("prepender", createFrameEncoder(memoryOnly)).addLast(outboundHandlerName(flag2), flag2 ? new PacketEncoder<Object>(Connection.INITIAL_PROTOCOL) : new UnconfiguredPipelineHandler.Outbound());
    }
    
    private static ChannelOutboundHandler createFrameEncoder(final boolean memoryOnly) {
        return memoryOnly ? new LocalFrameEncoder() : new Varint21LengthFieldPrepender();
    }
    
    private static ChannelInboundHandler createFrameDecoder(final BandwidthDebugMonitor bandwidthDebugMonitor, final boolean memoryOnly) {
        if (!memoryOnly) {
            return new Varint21FrameDecoder(bandwidthDebugMonitor);
        }
        return (bandwidthDebugMonitor != null) ? new MonitoredLocalFrameDecoder(bandwidthDebugMonitor) : new LocalFrameDecoder();
    }
    
    public static void configureInMemoryPipeline(final ChannelPipeline pipeline, final PacketFlow flow) {
        configureSerialization(pipeline, flow, true, null);
    }
    
    public static Connection connectToLocalServer(final SocketAddress address) {
        final Connection connection = new Connection(PacketFlow.CLIENTBOUND);
        ((Bootstrap)((Bootstrap)((Bootstrap)new Bootstrap().group(EventLoopGroupHolder.local().eventLoopGroup())).handler((ChannelHandler)new ChannelInitializer<Channel>() {
            @Override
            protected void initChannel(final Channel channel) {
                final ChannelPipeline channelPipeline = channel.pipeline();
                Connection.configureInMemoryPipeline(channelPipeline, PacketFlow.CLIENTBOUND);
                connection.configurePacketHandler(channelPipeline);
            }
        })).channel((Class)EventLoopGroupHolder.local().channelCls())).connect(address).syncUninterruptibly();
        return connection;
    }
    
    public void setEncryptionKey(final SecretKey key) throws CryptException {
        if (!this.encrypted) {
            try {
                final VelocityCipher decryptionCipher = Natives.cipher.get().forDecryption(key);
                final VelocityCipher encryptionCipher = Natives.cipher.get().forEncryption(key);
                this.encrypted = true;
                this.channel.pipeline().addBefore("splitter", "decrypt", new CipherDecoder(decryptionCipher));
                this.channel.pipeline().addBefore("prepender", "encrypt", new CipherEncoder(encryptionCipher));
            }
            catch (final GeneralSecurityException e) {
                throw new CryptException(e);
            }
        }
    }
    
    public boolean isEncrypted() {
        return this.encrypted;
    }
    
    public boolean isConnected() {
        return this.channel != null && this.channel.isOpen();
    }
    
    public boolean isConnecting() {
        return this.channel == null;
    }
    
    public PacketListener getPacketListener() {
        return this.packetListener;
    }
    
    public DisconnectionDetails getDisconnectionDetails() {
        return this.disconnectionDetails;
    }
    
    public void setReadOnly() {
        if (this.channel != null) {
            this.channel.config().setAutoRead(false);
        }
    }
    
    public void enableAutoRead() {
        if (this.channel != null) {
            this.channel.config().setAutoRead(true);
        }
    }
    
    public void setupCompression(final int threshold, final boolean validateDecompressed) {
        if (threshold >= 0) {
            final VelocityCompressor compressor = Natives.compress.get().create(GlobalConfiguration.get().misc.compressionLevel.or(-1));
            final ChannelHandler value = this.channel.pipeline().get("decompress");
            if (value instanceof final CompressionDecoder compressionDecoder) {
                compressionDecoder.setThreshold(compressor, threshold, validateDecompressed);
            }
            else {
                this.channel.pipeline().addAfter("splitter", "decompress", new CompressionDecoder(compressor, threshold, validateDecompressed));
            }
            final ChannelHandler value2 = this.channel.pipeline().get("compress");
            if (value2 instanceof final CompressionEncoder compressionEncoder) {
                compressionEncoder.setThreshold(threshold);
            }
            else {
                this.channel.pipeline().addAfter("prepender", "compress", new CompressionEncoder(compressor, threshold));
            }
            this.channel.pipeline().fireUserEventTriggered((Object)ConnectionEvent.COMPRESSION_THRESHOLD_SET);
        }
        else {
            if (this.channel.pipeline().get("decompress") instanceof CompressionDecoder) {
                this.channel.pipeline().remove("decompress");
            }
            if (this.channel.pipeline().get("compress") instanceof CompressionEncoder) {
                this.channel.pipeline().remove("compress");
            }
            this.channel.pipeline().fireUserEventTriggered((Object)ConnectionEvent.COMPRESSION_DISABLED);
        }
    }
    
    public void handleDisconnection() {
        if (this.channel != null && !this.channel.isOpen()) {
            if (!this.disconnectionHandled) {
                this.disconnectionHandled = true;
                final PacketListener packetListener = this.getPacketListener();
                final PacketListener packetListener2 = (packetListener != null) ? packetListener : this.disconnectListener;
                if (packetListener2 != null) {
                    final DisconnectionDetails disconnectionDetails = Objects.requireNonNullElseGet(this.getDisconnectionDetails(), () -> new DisconnectionDetails(Component.translatable("multiplayer.disconnect.generic")));
                    packetListener2.onDisconnect(disconnectionDetails);
                }
                this.clearPacketQueue();
                if (packetListener instanceof final ServerCommonPacketListenerImpl commonPacketListener) {
                    final GameProfile profile = commonPacketListener.getOwner();
                    new PlayerConnectionCloseEvent(profile.id(), profile.name(), ((InetSocketAddress)this.address).getAddress(), false).callEvent();
                }
                else if (packetListener instanceof final ServerLoginPacketListenerImpl loginListener) {
                    switch (loginListener.state) {
                        case VERIFYING:
                        case WAITING_FOR_DUPE_DISCONNECT:
                        case PROTOCOL_SWITCHING:
                        case ACCEPTED: {
                            final GameProfile profile = loginListener.authenticatedProfile;
                            new PlayerConnectionCloseEvent(profile.id(), profile.name(), ((InetSocketAddress)this.address).getAddress(), false).callEvent();
                            break;
                        }
                    }
                }
            }
        }
    }
    
    public float getAverageReceivedPackets() {
        return this.averageReceivedPackets;
    }
    
    public float getAverageSentPackets() {
        return this.averageSentPackets;
    }
    
    public void setBandwidthLogger(final LocalSampleLogger bandwidthLogger) {
        this.bandwidthDebugMonitor = new BandwidthDebugMonitor(bandwidthLogger);
    }
    
    public void clearPacketQueue() {
        final ServerPlayer player = this.getPlayer();
        for (final Consumer<Connection> queuedAction : this.pendingActions) {
            if (queuedAction instanceof final PacketSendAction packetSendAction) {
                final Packet<?> packet = packetSendAction.packet;
                if (!packet.hasFinishListener()) {
                    continue;
                }
                packet.onPacketDispatchFinish(player, null);
            }
        }
        this.pendingActions.clear();
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        ROOT_MARKER = MarkerFactory.getMarker("NETWORK");
        PACKET_MARKER = Util.make(MarkerFactory.getMarker("NETWORK_PACKETS"), marker -> marker.add(Connection.ROOT_MARKER));
        PACKET_RECEIVED_MARKER = Util.make(MarkerFactory.getMarker("PACKET_RECEIVED"), marker -> marker.add(Connection.PACKET_MARKER));
        PACKET_SENT_MARKER = Util.make(MarkerFactory.getMarker("PACKET_SENT"), marker -> marker.add(Connection.PACKET_MARKER));
        INITIAL_PROTOCOL = HandshakeProtocols.SERVERBOUND;
        Connection.enableExplicitFlush = Boolean.getBoolean("paper.explicit-flush");
        try {
            final Class<?> abstractChannelHandlerContext = Class.forName("io.netty.channel.AbstractChannelHandlerContext");
            SAFE_EXECUTE = MethodHandles.privateLookupIn(abstractChannelHandlerContext, MethodHandles.lookup()).findStatic(abstractChannelHandlerContext, "safeExecute", MethodType.methodType(Boolean.TYPE, EventExecutor.class, Runnable.class, ChannelPromise.class, Object.class, Boolean.TYPE));
        }
        catch (final ReflectiveOperationException exception) {
            throw new RuntimeException(exception);
        }
        MAX_PER_TICK = GlobalConfiguration.get().misc.maxJoinsPerTick;
    }
    
    private static final class InnerUtil
    {
        private static List<Packet<?>> buildExtraPackets(final Packet<?> packet) {
            final List<Packet<?>> extra = packet.getExtraPackets();
            if (extra == null || extra.isEmpty()) {
                return null;
            }
            final List<Packet<?>> ret = new ArrayList<Packet<?>>(1 + extra.size());
            buildExtraPackets0(extra, ret);
            return ret;
        }
        
        private static void buildExtraPackets0(final List<Packet<?>> extraPackets, final List<Packet<?>> into) {
            for (final Packet<?> extra : extraPackets) {
                into.add(extra);
                final List<Packet<?>> extraExtra = extra.getExtraPackets();
                if (extraExtra != null && !extraExtra.isEmpty()) {
                    buildExtraPackets0(extraExtra, into);
                }
            }
        }
        
        private static boolean canSendImmediate(final Connection networkManager, final Packet<?> packet) {
            return networkManager.isPending || networkManager.packetListener.protocol() != ConnectionProtocol.PLAY || packet instanceof ClientboundKeepAlivePacket || packet instanceof ClientboundPlayerChatPacket || packet instanceof ClientboundSystemChatPacket || packet instanceof ClientboundDisguisedChatPacket || packet instanceof ClientboundCommandSuggestionsPacket || packet instanceof ClientboundSetTitleTextPacket || packet instanceof ClientboundSetSubtitleTextPacket || packet instanceof ClientboundSetActionBarTextPacket || packet instanceof ClientboundSetTitlesAnimationPacket || packet instanceof ClientboundClearTitlesPacket || packet instanceof ClientboundSoundPacket || packet instanceof ClientboundSoundEntityPacket || packet instanceof ClientboundStopSoundPacket || packet instanceof ClientboundLevelParticlesPacket || packet instanceof ClientboundPlayerInfoUpdatePacket || packet instanceof ClientboundPlayerInfoRemovePacket || packet instanceof ClientboundBossEventPacket || packet instanceof ClientboundPongResponsePacket;
        }
    }
    
    private static class WrappedConsumer implements Consumer<Connection>
    {
        private final Consumer<Connection> delegate;
        private final AtomicBoolean consumed;
        
        private WrappedConsumer(final Consumer<Connection> delegate) {
            this.consumed = new AtomicBoolean(false);
            this.delegate = delegate;
        }
        
        @Override
        public void accept(final Connection connection) {
            this.delegate.accept(connection);
        }
        
        public boolean tryMarkConsumed() {
            return this.consumed.compareAndSet(false, true);
        }
        
        public boolean isConsumed() {
            return this.consumed.get();
        }
    }
    
    private static final class PacketSendAction extends WrappedConsumer
    {
        private final Packet<?> packet;
        
        private PacketSendAction(final Packet<?> packet, final ChannelFutureListener channelFutureListener, final boolean flush) {
            super(connection -> connection.sendPacket(packet, channelFutureListener, flush));
            this.packet = packet;
        }
    }
}
