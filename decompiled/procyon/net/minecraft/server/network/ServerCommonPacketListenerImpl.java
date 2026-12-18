// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.network;

import java.lang.invoke.CallSite;
import java.lang.reflect.UndeclaredThrowableException;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.SwitchBootstraps;
import java.lang.invoke.MethodType;
import java.lang.invoke.MethodHandles;
import com.mojang.logging.LogUtils;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.util.VisibleForDebug;
import com.mojang.authlib.GameProfile;
import net.minecraft.server.players.NameAndId;
import io.papermc.paper.connection.PaperCommonConnection;
import net.minecraft.network.PacketSendListener;
import net.minecraft.network.protocol.common.ClientboundDisconnectPacket;
import net.minecraft.server.level.ServerPlayer;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.Event;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerKickEvent;
import net.kyori.adventure.text.format.TextColor;
import io.papermc.paper.configuration.GlobalConfiguration;
import net.kyori.adventure.text.ComponentLike;
import net.kyori.adventure.text.format.NamedTextColor;
import java.util.concurrent.ExecutionException;
import org.bukkit.craftbukkit.util.Waitable;
import io.papermc.paper.annotation.DoNotUse;
import net.minecraft.CrashReportCategory;
import net.minecraft.CrashReport;
import net.minecraft.world.level.Level;
import net.minecraft.core.Vec3i;
import org.bukkit.craftbukkit.util.CraftLocation;
import net.minecraft.network.protocol.game.ClientboundSetDefaultSpawnPositionPacket;
import io.netty.channel.ChannelFutureListener;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerChatPacket;
import net.minecraft.network.protocol.common.ClientboundKeepAlivePacket;
import java.util.concurrent.TimeUnit;
import net.minecraft.network.protocol.cookie.ServerboundCookieResponsePacket;
import net.kyori.adventure.resource.ResourcePackStatus;
import net.minecraft.network.protocol.common.ServerboundResourcePackPacket;
import java.util.Optional;
import io.papermc.paper.adventure.providers.ClickCallbackProviderImpl;
import io.papermc.paper.event.player.PaperPlayerCustomClickEvent;
import net.minecraft.nbt.Tag;
import io.papermc.paper.adventure.PaperAdventure;
import net.minecraft.network.protocol.common.ServerboundCustomClickActionPacket;
import io.papermc.paper.connection.PluginMessageBridgeImpl;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import io.papermc.paper.connection.PlayerConnection;
import net.minecraft.network.FriendlyByteBuf;
import io.netty.buffer.Unpooled;
import net.minecraft.network.protocol.PacketUtils;
import net.minecraft.network.protocol.common.custom.DiscardedPayload;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.ServerboundPongPacket;
import java.util.Iterator;
import io.papermc.paper.connection.DisconnectionReason;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.network.protocol.common.ServerboundKeepAlivePacket;
import net.minecraft.ReportedException;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.DisconnectionDetails;
import net.minecraft.util.Util;
import net.kyori.adventure.audience.Audience;
import io.papermc.paper.connection.PlayerCommonConnection;
import java.util.concurrent.ConcurrentHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import java.util.Set;
import net.minecraft.resources.Identifier;
import net.kyori.adventure.resource.ResourcePackCallback;
import java.util.UUID;
import java.util.Map;
import org.bukkit.craftbukkit.CraftServer;
import io.papermc.paper.util.KeepAlive;
import it.unimi.dsi.fastutil.longs.LongList;
import net.minecraft.network.Connection;
import net.minecraft.server.MinecraftServer;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;
import net.minecraft.network.protocol.common.ServerCommonPacketListener;

public abstract class ServerCommonPacketListenerImpl implements ServerCommonPacketListener
{
    private static final Logger LOGGER;
    public static final int LATENCY_CHECK_INTERVAL = 15000;
    private static final int CLOSED_LISTENER_TIMEOUT = 15000;
    private static final Component TIMEOUT_DISCONNECTION_MESSAGE;
    static final Component DISCONNECT_UNEXPECTED_QUERY;
    protected final MinecraftServer server;
    public final Connection connection;
    private final boolean transferred;
    private boolean keepAlivePending;
    private LongList keepAlives;
    private long closedListenerTime;
    private boolean closed;
    private volatile int latency;
    private final KeepAlive keepAlive;
    private volatile boolean suspendFlushingOnServerThread;
    public final CraftServer cserver;
    public boolean processedDisconnect;
    public final Map<UUID, ResourcePackCallback> packCallbacks;
    private static final long KEEPALIVE_LIMIT;
    protected static final Identifier MINECRAFT_BRAND;
    public String playerBrand;
    public final Set<String> pluginMessagerChannels;
    public static final Identifier CUSTOM_REGISTER;
    private static final Identifier CUSTOM_UNREGISTER;
    
    public ServerCommonPacketListenerImpl(final MinecraftServer server, final Connection connection, final CommonListenerCookie cookie) {
        this.keepAlives = new LongArrayList();
        this.closed = false;
        this.suspendFlushingOnServerThread = false;
        this.packCallbacks = new ConcurrentHashMap<UUID, ResourcePackCallback>();
        this.server = server;
        this.connection = connection;
        this.latency = cookie.latency();
        this.transferred = cookie.transferred();
        this.playerBrand = cookie.brandName();
        this.cserver = server.server;
        this.pluginMessagerChannels = cookie.channels();
        this.keepAlive = cookie.keepAlive();
    }
    
    public abstract PlayerCommonConnection getApiConnection();
    
    public abstract Audience getAudience();
    
    private void close() {
        if (!this.closed) {
            this.closedListenerTime = Util.getMillis();
            this.closed = true;
        }
    }
    
    @Override
    public void onDisconnect(final DisconnectionDetails details) {
        if (this.isSingleplayerOwner()) {
            ServerCommonPacketListenerImpl.LOGGER.info("Stopping singleplayer server as player logged out");
            this.server.halt(false);
        }
    }
    
    @Override
    public void onPacketError(final Packet packet, final Exception exception) throws ReportedException {
        super.onPacketError(packet, exception);
        this.server.reportPacketHandlingException(exception, packet.type());
    }
    
    @Override
    public void handleKeepAlive(final ServerboundKeepAlivePacket packet) {
        final long now = System.nanoTime();
        final KeepAlive.PendingKeepAlive pending = this.keepAlive.pendingKeepAlives.peek();
        if (UniverseConfig.alternativeKeepAlive) {
            if (this.keepAlivePending && !this.keepAlives.isEmpty() && this.keepAlives.contains(packet.getId())) {
                final int ping = (int)(Util.getMillis() - packet.getId());
                final int updatedLatency = (this.latency * 3 + ping) / 4;
                this.latency = updatedLatency;
                this.keepAlivePending = false;
                this.keepAlives.clear();
            }
            return;
        }
        if (pending != null && pending.challengeId() == packet.getId()) {
            this.keepAlive.pendingKeepAlives.remove(pending);
            final KeepAlive.KeepAliveResponse response = new KeepAlive.KeepAliveResponse(pending.txTimeNS(), now);
            this.keepAlive.pingCalculator1m.update(response);
            this.keepAlive.pingCalculator5s.update(response);
            this.latency = this.keepAlive.pingCalculator5s.getAvgLatencyMS();
            return;
        }
        final Iterator<KeepAlive.PendingKeepAlive> itr = this.keepAlive.pendingKeepAlives.iterator();
        while (itr.hasNext()) {
            final KeepAlive.PendingKeepAlive ka = itr.next();
            if (ka.challengeId() == packet.getId()) {
                itr.remove();
                if (!this.processedDisconnect) {
                    ServerCommonPacketListenerImpl.LOGGER.info("Disconnecting {} for sending keepalive response ({}) out-of-order!", this.playerProfile().name(), packet.getId());
                    this.disconnectAsync(ServerCommonPacketListenerImpl.TIMEOUT_DISCONNECTION_MESSAGE, DisconnectionReason.TIMEOUT);
                    return;
                }
                break;
            }
        }
        if (!this.processedDisconnect) {
            ServerCommonPacketListenerImpl.LOGGER.info("Disconnecting {} for sending keepalive response ({}) without matching challenge!", this.playerProfile().name(), packet.getId());
            this.disconnectAsync(ServerCommonPacketListenerImpl.TIMEOUT_DISCONNECTION_MESSAGE, DisconnectionReason.TIMEOUT);
        }
    }
    
    @Override
    public void handlePong(final ServerboundPongPacket packet) {
    }
    
    @Override
    public void handleCustomPayload(final ServerboundCustomPayloadPacket packet) {
        final CustomPacketPayload payload = packet.payload();
        if (payload instanceof final DiscardedPayload discardedPayload) {
            PacketUtils.ensureRunningOnSameThread((Packet<ServerCommonPacketListenerImpl>)packet, this, this.server.packetProcessor());
            final Identifier identifier = packet.payload().type().id();
            final byte[] data = discardedPayload.data();
            try {
                final boolean registerChannel = ServerCommonPacketListenerImpl.CUSTOM_REGISTER.equals(identifier);
                if (registerChannel || ServerCommonPacketListenerImpl.CUSTOM_UNREGISTER.equals(identifier)) {
                    int startIndex = 0;
                    for (int i = 0; i < data.length; ++i) {
                        final byte b = data[i];
                        if (b == 0) {
                            this.readChannelIdentifier(data, startIndex, i, registerChannel);
                            startIndex = i + 1;
                        }
                    }
                    this.readChannelIdentifier(data, startIndex, data.length, registerChannel);
                    return;
                }
                if (identifier.equals(ServerCommonPacketListenerImpl.MINECRAFT_BRAND)) {
                    this.playerBrand = new FriendlyByteBuf(Unpooled.wrappedBuffer(data)).readUtf(256);
                }
                this.cserver.getMessenger().dispatchIncomingMessage(this.paperConnection(), identifier.toString(), data);
            }
            catch (final Exception e) {
                ServerGamePacketListenerImpl.LOGGER.error("Couldn't handle custom payload on channel {}", identifier, e);
                this.disconnect(Component.literal("Invalid custom payload payload!"), DisconnectionReason.INVALID_PAYLOAD);
            }
        }
    }
    
    private void readChannelIdentifier(final byte[] data, final int from, final int to, final boolean register) {
        Objects.requireNonNull(this);
        final PluginMessageBridgeImpl bridge = switch (/* invokedynamic(!) */ProcyonInvokeDynamicHelper_63.invoke(this, false)) {
            case 0 -> {
                final ServerGamePacketListenerImpl gamePacketListener = (ServerGamePacketListenerImpl)this;
                yield gamePacketListener.player.getBukkitEntity();
            }
            case 1 -> {
                final ServerConfigurationPacketListenerImpl commonPacketListener = (ServerConfigurationPacketListenerImpl)this;
                yield commonPacketListener.paperConnection;
            }
            default -> null;
        };
        if (bridge == null) {
            return;
        }
        final int length = to - from;
        if (length == 0) {
            return;
        }
        final String channel = new String(data, from, length, StandardCharsets.US_ASCII);
        if (register) {
            bridge.addChannel(channel);
        }
        else {
            bridge.removeChannel(channel);
        }
    }
    
    @Override
    public void handleCustomClickAction(final ServerboundCustomClickActionPacket packet) {
        PacketUtils.ensureRunningOnSameThread((Packet<ServerCommonPacketListenerImpl>)packet, this, this.server.packetProcessor());
        this.server.handleCustomClickAction(packet.id(), packet.payload());
        final PaperPlayerCustomClickEvent event = new PaperPlayerCustomClickEvent(PaperAdventure.asAdventure(packet.id()), this.getApiConnection(), packet.payload().orElse(null));
        event.callEvent();
        ClickCallbackProviderImpl.DIALOG_CLICK_MANAGER.tryRunCallback(this.getAudience(), packet.id(), packet.payload());
        ClickCallbackProviderImpl.ADVENTURE_CLICK_MANAGER.tryRunCallback(this.getAudience(), packet.id(), packet.payload());
    }
    
    @Override
    public void handleResourcePackResponse(final ServerboundResourcePackPacket packet) {
        PacketUtils.ensureRunningOnSameThread((Packet<ServerCommonPacketListenerImpl>)packet, this, this.server.packetProcessor());
        if (packet.action() == ServerboundResourcePackPacket.Action.DECLINED && this.server.isResourcePackRequired()) {
            ServerCommonPacketListenerImpl.LOGGER.info("Disconnecting {} due to resource pack {} rejection", this.playerProfile().name(), packet.id());
            this.disconnect(Component.translatable("multiplayer.requiredTexturePrompt.disconnect"), DisconnectionReason.RESOURCE_PACK_REJECTION);
        }
        ResourcePackCallback callback;
        if (packet.action().isTerminal()) {
            callback = this.packCallbacks.remove(packet.id());
        }
        else {
            callback = this.packCallbacks.get(packet.id());
        }
        if (callback != null) {
            Objects.requireNonNull(this);
            final Audience audience = switch (/* invokedynamic(!) */ProcyonInvokeDynamicHelper_64.invoke(this, false)) {
                case 0 -> {
                    final ServerGamePacketListenerImpl serverGamePacketListener = (ServerGamePacketListenerImpl)this;
                    yield serverGamePacketListener.getCraftPlayer();
                }
                case 1 -> {
                    final ServerConfigurationPacketListenerImpl configurationPacketListener = (ServerConfigurationPacketListenerImpl)this;
                    yield configurationPacketListener.paperConnection.getAudience();
                }
                default -> throw new IllegalStateException("Unexpected value: " + String.valueOf(this));
            };
            callback.packEventReceived(packet.id(), ResourcePackStatus.valueOf(packet.action().name()), audience);
        }
    }
    
    @Override
    public void handleCookieResponse(final ServerboundCookieResponsePacket packet) {
        if (this.paperConnection().handleCookieResponse(packet)) {
            return;
        }
        this.disconnect(ServerCommonPacketListenerImpl.DISCONNECT_UNEXPECTED_QUERY, DisconnectionReason.INVALID_COOKIE);
    }
    
    protected void keepConnectionAlive() {
        final long millis = Util.getMillis();
        if (this.checkIfClosed(millis) && !this.processedDisconnect) {
            if (UniverseConfig.alternativeKeepAlive) {
                final long currTime = System.nanoTime();
                if (currTime - this.keepAlive.lastKeepAliveTx >= TimeUnit.SECONDS.toNanos(1L)) {
                    this.keepAlive.lastKeepAliveTx = currTime;
                    if (this.keepAlivePending && !this.processedDisconnect && this.keepAlives.size() * 1000L >= ServerCommonPacketListenerImpl.KEEPALIVE_LIMIT) {
                        this.disconnect(ServerCommonPacketListenerImpl.TIMEOUT_DISCONNECTION_MESSAGE, DisconnectionReason.TIMEOUT);
                    }
                    else if (this.checkIfClosed(millis)) {
                        this.keepAlivePending = true;
                        this.keepAlives.add(millis);
                        this.send(new ClientboundKeepAlivePacket(millis));
                    }
                }
                return;
            }
            final long currTime = System.nanoTime();
            if (currTime - this.keepAlive.lastKeepAliveTx >= TimeUnit.SECONDS.toNanos(1L)) {
                this.keepAlive.lastKeepAliveTx = currTime;
                final KeepAlive.PendingKeepAlive pka = new KeepAlive.PendingKeepAlive(currTime, millis);
                this.keepAlive.pendingKeepAlives.add(pka);
                this.send(new ClientboundKeepAlivePacket(pka.challengeId()));
            }
            final KeepAlive.PendingKeepAlive oldest = this.keepAlive.pendingKeepAlives.peek();
            if (oldest != null && currTime - oldest.txTimeNS() > TimeUnit.MILLISECONDS.toNanos(ServerCommonPacketListenerImpl.KEEPALIVE_LIMIT)) {
                ServerCommonPacketListenerImpl.LOGGER.info("{} was kicked due to keepalive timeout!", this.playerProfile().name());
                this.disconnect(ServerCommonPacketListenerImpl.TIMEOUT_DISCONNECTION_MESSAGE, DisconnectionReason.TIMEOUT);
            }
        }
    }
    
    private boolean checkIfClosed(final long time) {
        if (this.closed) {
            if (time - this.closedListenerTime >= 15000L) {
                this.disconnect(ServerCommonPacketListenerImpl.TIMEOUT_DISCONNECTION_MESSAGE, DisconnectionReason.TIMEOUT);
            }
            return false;
        }
        return true;
    }
    
    public void suspendFlushing() {
        this.suspendFlushingOnServerThread = true;
    }
    
    public void resumeFlushing() {
        this.suspendFlushingOnServerThread = false;
        this.connection.flushChannel();
    }
    
    public void send(Packet<?> packet) {
        if (UniverseConfig.disableChatReporting) {
            final Object self = this;
            if (self instanceof final ServerGamePacketListenerImpl listener) {
                if (packet instanceof final ClientboundPlayerChatPacket chat) {
                    packet = new ClientboundSystemChatPacket(chat.chatType().decorate((chat.unsignedContent() != null) ? chat.unsignedContent() : Component.literal(chat.body().content())), false);
                    listener.send(packet);
                    return;
                }
            }
        }
        this.send(packet, null);
    }
    
    public void send(final Packet<?> packet, final ChannelFutureListener sendListener) {
        if (UniverseConfig.disableChatReporting) {
            final Object self = this;
            if (self instanceof final ServerGamePacketListenerImpl listenerImpl) {
                if (packet instanceof final ClientboundPlayerChatPacket chat) {
                    if (sendListener != null) {
                        listenerImpl.send(chat);
                        return;
                    }
                }
            }
        }
        if (packet == null || this.processedDisconnect) {
            return;
        }
        if (packet instanceof final ClientboundSetDefaultSpawnPositionPacket defaultSpawnPositionPacket) {
            if (this instanceof final ServerGamePacketListenerImpl serverGamePacketListener) {
                serverGamePacketListener.player.compassTarget = CraftLocation.toBukkit(defaultSpawnPositionPacket.respawnData().pos(), serverGamePacketListener.getPlayer().level());
            }
        }
        if (packet.isTerminal()) {
            this.close();
        }
        final boolean flag = !this.suspendFlushingOnServerThread || !this.server.isSameThread();
        try {
            this.connection.send(packet, sendListener, flag);
        }
        catch (final Throwable var7) {
            final CrashReport crashReport = CrashReport.forThrowable(var7, "Sending packet");
            final CrashReportCategory crashReportCategory = crashReport.addCategory("Packet being sent");
            crashReportCategory.setDetail("Packet class", () -> packet.getClass().getCanonicalName());
            throw new ReportedException(crashReport);
        }
    }
    
    @Deprecated
    @DoNotUse
    public void disconnect(final Component reason) {
        this.disconnect(reason, DisconnectionReason.UNKNOWN);
    }
    
    public void disconnect(final Component reason, final DisconnectionReason cause) {
        this.disconnect(new DisconnectionDetails(reason, Optional.empty(), Optional.empty(), Optional.empty(), Optional.of(cause)));
    }
    
    public void disconnect(final DisconnectionDetails disconnectionDetails) {
        if (this.processedDisconnect) {
            return;
        }
        if (!this.cserver.isPrimaryThread()) {
            final Waitable waitable = new Waitable() {
                @Override
                protected Object evaluate() {
                    ServerCommonPacketListenerImpl.this.disconnect(disconnectionDetails);
                    return null;
                }
            };
            this.server.processQueue.add(waitable);
            try {
                waitable.get();
            }
            catch (final InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            catch (final ExecutionException e2) {
                throw new RuntimeException(e2);
            }
            return;
        }
        Component reason;
        Component leaveMessage;
        if (this instanceof final ServerGamePacketListenerImpl serverGamePacketListener) {
            final net.kyori.adventure.text.Component rawLeaveMessage = net.kyori.adventure.text.Component.translatable("multiplayer.player.left", NamedTextColor.YELLOW, GlobalConfiguration.get().messages.useDisplayNameInQuitMessage ? serverGamePacketListener.player.getBukkitEntity().displayName() : net.kyori.adventure.text.Component.text(serverGamePacketListener.player.getScoreboardName()));
            final ServerPlayer player = serverGamePacketListener.player;
            final PlayerKickEvent.Cause cause = disconnectionDetails.disconnectionReason().orElseThrow().game().orElse(PlayerKickEvent.Cause.UNKNOWN);
            final PlayerKickEvent event = new PlayerKickEvent(player.getBukkitEntity(), PaperAdventure.asAdventure(disconnectionDetails.reason()), rawLeaveMessage, cause);
            if (this.cserver.getServer().isRunning()) {
                this.cserver.getPluginManager().callEvent(event);
            }
            if (event.isCancelled()) {
                return;
            }
            reason = PaperAdventure.asVanilla(event.reason());
            leaveMessage = PaperAdventure.asVanilla(event.leaveMessage());
            serverGamePacketListener.player.quitReason = PlayerQuitEvent.QuitReason.KICKED;
            switch (cause) {
                case FLYING_PLAYER: {
                    ServerCommonPacketListenerImpl.LOGGER.warn("{} was kicked for floating too long!", player.getPlainTextName());
                    break;
                }
                case FLYING_VEHICLE: {
                    ServerCommonPacketListenerImpl.LOGGER.warn("{} was kicked for floating a vehicle too long!", player.getPlainTextName());
                    break;
                }
            }
        }
        else {
            reason = disconnectionDetails.reason();
            leaveMessage = null;
        }
        this.disconnect0(new DisconnectionDetails(reason, disconnectionDetails.report(), disconnectionDetails.bugReportLink(), Optional.ofNullable(leaveMessage), disconnectionDetails.disconnectionReason()));
    }
    
    private void disconnect0(final DisconnectionDetails disconnectionDetails) {
        this.connection.send(new ClientboundDisconnectPacket(disconnectionDetails.reason()), PacketSendListener.thenRun(() -> this.connection.disconnect(disconnectionDetails)));
        this.onDisconnect(disconnectionDetails);
        this.connection.setReadOnly();
        final MinecraftServer server = this.server;
        final Connection connection = this.connection;
        Objects.requireNonNull(connection);
        server.scheduleOnMain(connection::handleDisconnection);
    }
    
    public final void disconnectAsync(final Component component, final DisconnectionReason reason) {
        this.disconnectAsync(new DisconnectionDetails(component, Optional.empty(), Optional.empty(), Optional.empty(), Optional.of(reason)));
    }
    
    @Deprecated
    @DoNotUse
    public final void disconnectAsync(final Component component) {
        this.disconnectAsync(component, DisconnectionReason.UNKNOWN);
    }
    
    public abstract void disconnectAsync(final DisconnectionDetails p0);
    
    public boolean isTransferred() {
        return this.transferred;
    }
    
    public abstract PaperCommonConnection<?> paperConnection();
    
    protected boolean isSingleplayerOwner() {
        return this.server.isSingleplayerOwner(new NameAndId(this.playerProfile()));
    }
    
    protected abstract GameProfile playerProfile();
    
    @VisibleForDebug
    public GameProfile getOwner() {
        return this.playerProfile();
    }
    
    public int latency() {
        return this.latency;
    }
    
    protected CommonListenerCookie createCookie(final ClientInformation clientInformation) {
        return new CommonListenerCookie(this.playerProfile(), this.latency, clientInformation, this.transferred, this.playerBrand, this.pluginMessagerChannels, this.keepAlive);
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        TIMEOUT_DISCONNECTION_MESSAGE = Component.translatable("disconnect.timeout");
        DISCONNECT_UNEXPECTED_QUERY = Component.translatable("multiplayer.disconnect.unexpected_query_response");
        KEEPALIVE_LIMIT = Long.getLong("paper.playerconnection.keepalive", 30L) * 1000L;
        MINECRAFT_BRAND = Identifier.withDefaultNamespace("brand");
        CUSTOM_REGISTER = Identifier.withDefaultNamespace("register");
        CUSTOM_UNREGISTER = Identifier.withDefaultNamespace("unregister");
    }
    
    // This helper class was generated by Procyon to approximate the behavior of an
    // 'invokedynamic' instruction that it doesn't know how to interpret.
    private static final class ProcyonInvokeDynamicHelper_63
    {
        private static final MethodHandles.Lookup LOOKUP = MethodHandles.lookup();
        private static MethodHandle handle;
        private static volatile int fence;
        
        private static MethodHandle handle() {
            final MethodHandle handle = ProcyonInvokeDynamicHelper_63.handle;
            if (handle != null)
                return handle;
            return ProcyonInvokeDynamicHelper_63.ensureHandle();
        }
        
        private static MethodHandle ensureHandle() {
            ProcyonInvokeDynamicHelper_63.fence = 0;
            MethodHandle handle = ProcyonInvokeDynamicHelper_63.handle;
            if (handle == null) {
                MethodHandles.Lookup lookup = ProcyonInvokeDynamicHelper_63.LOOKUP;
                try {
                    handle = ((CallSite)SwitchBootstraps.typeSwitch(lookup, "typeSwitch", MethodType.methodType(int.class, Object.class, int.class), ServerGamePacketListenerImpl.class, ServerConfigurationPacketListenerImpl.class)).dynamicInvoker();
                }
                catch (Throwable t) {
                    throw new UndeclaredThrowableException(t);
                }
                ProcyonInvokeDynamicHelper_63.fence = 1;
                ProcyonInvokeDynamicHelper_63.handle = handle;
                ProcyonInvokeDynamicHelper_63.fence = 0;
            }
            return handle;
        }
        
        private static int invoke(Object p0, int p1) {
            try {
                return ProcyonInvokeDynamicHelper_63.handle().invokeExact(p0, p1);
            }
            catch (Throwable t) {
                throw new UndeclaredThrowableException(t);
            }
        }
    }
    
    // This helper class was generated by Procyon to approximate the behavior of an
    // 'invokedynamic' instruction that it doesn't know how to interpret.
    private static final class ProcyonInvokeDynamicHelper_64
    {
        private static final MethodHandles.Lookup LOOKUP = MethodHandles.lookup();
        private static MethodHandle handle;
        private static volatile int fence;
        
        private static MethodHandle handle() {
            final MethodHandle handle = ProcyonInvokeDynamicHelper_64.handle;
            if (handle != null)
                return handle;
            return ProcyonInvokeDynamicHelper_64.ensureHandle();
        }
        
        private static MethodHandle ensureHandle() {
            ProcyonInvokeDynamicHelper_64.fence = 0;
            MethodHandle handle = ProcyonInvokeDynamicHelper_64.handle;
            if (handle == null) {
                MethodHandles.Lookup lookup = ProcyonInvokeDynamicHelper_64.LOOKUP;
                try {
                    handle = ((CallSite)SwitchBootstraps.typeSwitch(lookup, "typeSwitch", MethodType.methodType(int.class, Object.class, int.class), ServerGamePacketListenerImpl.class, ServerConfigurationPacketListenerImpl.class)).dynamicInvoker();
                }
                catch (Throwable t) {
                    throw new UndeclaredThrowableException(t);
                }
                ProcyonInvokeDynamicHelper_64.fence = 1;
                ProcyonInvokeDynamicHelper_64.handle = handle;
                ProcyonInvokeDynamicHelper_64.fence = 0;
            }
            return handle;
        }
        
        private static int invoke(Object p0, int p1) {
            try {
                return ProcyonInvokeDynamicHelper_64.handle().invokeExact(p0, p1);
            }
            catch (Throwable t) {
                throw new UndeclaredThrowableException(t);
            }
        }
    }
}
