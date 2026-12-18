// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.network;

import net.minecraft.DefaultUncaughtExceptionHandler;
import java.util.concurrent.Executors;
import net.minecraft.DefaultUncaughtExceptionHandlerWithName;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import com.universeprojects.config.UniverseConfig;
import com.mojang.logging.LogUtils;
import com.mojang.authlib.properties.Property;
import com.google.common.collect.Multimap;
import com.mojang.authlib.properties.PropertyMap;
import com.google.common.collect.ImmutableMultimap;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.protocol.cookie.ServerboundCookieResponsePacket;
import net.minecraft.CrashReportCategory;
import net.minecraft.CrashReport;
import net.minecraft.network.protocol.configuration.ServerConfigurationPacketListener;
import net.minecraft.network.ProtocolInfo;
import net.minecraft.network.protocol.configuration.ConfigurationProtocols;
import net.minecraft.network.protocol.PacketUtils;
import net.minecraft.network.protocol.login.ServerboundLoginAcknowledgedPacket;
import net.minecraft.network.protocol.login.ServerboundCustomQueryAnswerPacket;
import com.destroystokyo.paper.profile.PlayerProfile;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.util.Waitable;
import org.bukkit.event.player.PlayerPreLoginEvent;
import org.bukkit.event.Event;
import io.papermc.paper.connection.PlayerLoginConnection;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import com.destroystokyo.paper.profile.CraftPlayerProfile;
import javax.crypto.SecretKey;
import java.security.PrivateKey;
import java.net.SocketAddress;
import java.net.InetSocketAddress;
import java.net.InetAddress;
import com.mojang.authlib.yggdrasil.ProfileResult;
import com.mojang.authlib.exceptions.AuthenticationUnavailableException;
import net.minecraft.util.CryptException;
import java.math.BigInteger;
import net.minecraft.util.Crypt;
import net.minecraft.network.protocol.login.ServerboundKeyPacket;
import net.minecraft.network.protocol.login.ClientboundLoginFinishedPacket;
import net.minecraft.server.players.PlayerList;
import net.minecraft.network.PacketSendListener;
import net.minecraft.network.protocol.login.ClientboundLoginCompressionPacket;
import io.papermc.paper.connection.PlayerConnection;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.server.players.NameAndId;
import java.util.logging.Level;
import net.minecraft.network.protocol.login.custom.CustomQueryPayload;
import net.minecraft.network.protocol.login.ClientboundCustomQueryPacket;
import com.destroystokyo.paper.proxy.VelocityProxy;
import net.minecraft.network.FriendlyByteBuf;
import io.netty.buffer.Unpooled;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.network.protocol.login.ClientboundHelloPacket;
import net.minecraft.util.StringUtil;
import io.papermc.paper.configuration.GlobalConfiguration;
import org.apache.commons.lang3.Validate;
import net.minecraft.network.protocol.login.ServerboundHelloPacket;
import net.minecraft.network.DisconnectionDetails;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.login.ClientboundLoginDisconnectPacket;
import io.papermc.paper.adventure.PaperAdventure;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.minecraft.network.chat.Component;
import java.util.Objects;
import com.google.common.primitives.Ints;
import net.minecraft.util.RandomSource;
import io.papermc.paper.connection.PaperPlayerLoginConnection;
import java.util.UUID;
import com.mojang.authlib.GameProfile;
import net.minecraft.server.notifications.ServerActivityMonitor;
import net.minecraft.network.Connection;
import net.minecraft.server.MinecraftServer;
import java.util.concurrent.ExecutorService;
import org.slf4j.Logger;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.network.TickablePacketListener;
import net.minecraft.network.protocol.login.ServerLoginPacketListener;

public class ServerLoginPacketListenerImpl implements ServerLoginPacketListener, TickablePacketListener
{
    private static final AtomicInteger UNIQUE_THREAD_ID;
    static final Logger LOGGER;
    private static final ExecutorService authenticatorPool;
    private static final int MAX_TICKS_BEFORE_LOGIN = 600;
    private final byte[] challenge;
    final MinecraftServer server;
    public final Connection connection;
    final ServerActivityMonitor serverActivityMonitor;
    public volatile State state;
    private int tick;
    public String requestedUsername;
    public GameProfile authenticatedProfile;
    private final String serverId = "";
    public final boolean transferred;
    public boolean iKnowThisMayNotBeTheBestIdeaButPleaseDisableUsernameValidation;
    private int velocityLoginMessageId;
    public UUID requestedUuid;
    private final PaperPlayerLoginConnection paperLoginConnection;
    private volatile boolean disconnecting;
    
    public ServerLoginPacketListenerImpl(final MinecraftServer server, final Connection connection, final boolean transferred) {
        this.state = State.HELLO;
        this.iKnowThisMayNotBeTheBestIdeaButPleaseDisableUsernameValidation = false;
        this.velocityLoginMessageId = -1;
        this.disconnecting = false;
        this.server = server;
        this.connection = connection;
        this.serverActivityMonitor = this.server.getServerActivityMonitor();
        this.challenge = Ints.toByteArray(RandomSource.create().nextInt());
        this.transferred = transferred;
        this.paperLoginConnection = new PaperPlayerLoginConnection(this);
    }
    
    @Override
    public void tick() {
        if (this.disconnecting) {
            return;
        }
        if (this.paperLoginConnection.isAwaitingCookies()) {
            this.tickTimeout();
            return;
        }
        if (this.state == State.VERIFYING) {
            this.verifyLoginAndFinishConnectionSetup(Objects.requireNonNull(this.authenticatedProfile));
        }
        if (this.state == State.WAITING_FOR_DUPE_DISCONNECT && !this.isPlayerAlreadyInWorld(Objects.requireNonNull(this.authenticatedProfile))) {
            this.finishLoginAndWaitForClient(this.authenticatedProfile);
        }
        this.tickTimeout();
    }
    
    public void tickTimeout() {
        if (this.tick++ == 600) {
            this.disconnect(Component.translatable("multiplayer.disconnect.slow_login"));
        }
    }
    
    @Deprecated
    public void disconnect(final String reason) {
        this.disconnect(PaperAdventure.asVanilla(LegacyComponentSerializer.legacySection().deserialize(reason)));
    }
    
    @Override
    public boolean isAcceptingMessages() {
        return this.connection.isConnected();
    }
    
    public void disconnect(final Component reason) {
        try {
            ServerLoginPacketListenerImpl.LOGGER.info("Disconnecting {}: {}", this.getUserName(), reason.getString());
            this.connection.send(new ClientboundLoginDisconnectPacket(reason));
            this.connection.disconnect(reason);
            this.disconnecting = true;
        }
        catch (final Exception var3) {
            ServerLoginPacketListenerImpl.LOGGER.error("Error whilst disconnecting player", var3);
        }
    }
    
    private boolean isPlayerAlreadyInWorld(final GameProfile profile) {
        return this.server.getPlayerList().getPlayer(profile.id()) != null;
    }
    
    @Override
    public void onDisconnect(final DisconnectionDetails details) {
        ServerLoginPacketListenerImpl.LOGGER.info("{} lost connection: {}", this.getUserName(), details.reason().getString());
    }
    
    public String getUserName() {
        final String loggableAddress = this.connection.getLoggableAddress(this.server.logIPs());
        return (this.requestedUsername != null) ? (this.requestedUsername + " (" + loggableAddress) : loggableAddress;
    }
    
    @Override
    public void handleHello(final ServerboundHelloPacket packet) {
        Validate.validState(this.state == State.HELLO, "Unexpected hello packet", new Object[0]);
        if (GlobalConfiguration.get().proxies.isProxyOnlineMode() && GlobalConfiguration.get().unsupportedSettings.performUsernameValidation && !this.iKnowThisMayNotBeTheBestIdeaButPleaseDisableUsernameValidation) {
            Validate.validState(StringUtil.isReasonablePlayerName(packet.name()), "Invalid characters in username", new Object[0]);
        }
        this.requestedUuid = packet.profileId();
        this.requestedUsername = packet.name();
        final GameProfile singleplayerProfile = this.server.getSingleplayerProfile();
        if (singleplayerProfile != null && this.requestedUsername.equalsIgnoreCase(singleplayerProfile.name())) {
            this.startClientVerification(singleplayerProfile);
        }
        else if (this.server.usesAuthentication() && !this.connection.isMemoryConnection()) {
            this.state = State.KEY;
            this.connection.send(new ClientboundHelloPacket("", this.server.getKeyPair().getPublic().getEncoded(), this.challenge, true));
        }
        else {
            if (GlobalConfiguration.get().proxies.velocity.enabled) {
                this.velocityLoginMessageId = ThreadLocalRandom.current().nextInt();
                final FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
                buf.writeByte(4);
                final ClientboundCustomQueryPacket packet2 = new ClientboundCustomQueryPacket(this.velocityLoginMessageId, new ClientboundCustomQueryPacket.PlayerInfoChannelPayload(VelocityProxy.PLAYER_INFO_CHANNEL, buf));
                this.connection.send(packet2);
                return;
            }
            ServerLoginPacketListenerImpl.authenticatorPool.execute(() -> {
                try {
                    final GameProfile gameprofile = this.createOfflineProfile(this.requestedUsername);
                    final GameProfile gameprofile2 = this.callPlayerPreLoginEvents(gameprofile);
                    ServerLoginPacketListenerImpl.LOGGER.info("UUID of player {} is {}", gameprofile2.name(), gameprofile2.id());
                    this.startClientVerification(gameprofile2);
                }
                catch (final Exception ex) {
                    this.disconnect("Failed to verify username!");
                    this.server.server.getLogger().log(Level.WARNING, "Exception verifying " + this.requestedUsername, (Throwable)ex);
                }
            });
        }
    }
    
    void startClientVerification(final GameProfile authenticatedProfile) {
        this.authenticatedProfile = authenticatedProfile;
        this.state = State.VERIFYING;
    }
    
    private void verifyLoginAndFinishConnectionSetup(final GameProfile profile) {
        final PlayerList playerList = this.server.getPlayerList();
        final Component component = CraftEventFactory.handleLoginResult(playerList.canPlayerLogin(this.connection.getRemoteAddress(), new NameAndId(profile)), this.paperLoginConnection, this.connection, profile, this.server, true);
        if (component != null) {
            this.disconnect(component);
        }
        else {
            if (this.server.getCompressionThreshold() >= 0 && !this.connection.isMemoryConnection()) {
                this.connection.send(new ClientboundLoginCompressionPacket(this.server.getCompressionThreshold()), PacketSendListener.thenRun(() -> this.connection.setupCompression(this.server.getCompressionThreshold(), true)));
            }
            final boolean flag = playerList.disconnectAllPlayersWithProfile(profile);
            if (flag) {
                this.state = State.WAITING_FOR_DUPE_DISCONNECT;
            }
            else {
                this.finishLoginAndWaitForClient(profile);
            }
        }
    }
    
    private void finishLoginAndWaitForClient(final GameProfile profile) {
        this.state = State.PROTOCOL_SWITCHING;
        this.connection.send(new ClientboundLoginFinishedPacket(profile));
        this.server.services().paper().filledProfileCache().add(profile);
    }
    
    @Override
    public void handleKey(final ServerboundKeyPacket packet) {
        Validate.validState(this.state == State.KEY, "Unexpected key packet", new Object[0]);
        String string;
        try {
            final PrivateKey _private = this.server.getKeyPair().getPrivate();
            if (!packet.isChallengeValid(this.challenge, _private)) {
                throw new IllegalStateException("Protocol error");
            }
            final SecretKey secretKey = packet.getSecretKey(_private);
            string = new BigInteger(Crypt.digestData("", this.server.getKeyPair().getPublic(), secretKey)).toString(16);
            this.state = State.AUTHENTICATING;
            this.connection.setEncryptionKey(secretKey);
        }
        catch (final CryptException var7) {
            throw new IllegalStateException("Protocol error", var7);
        }
        ServerLoginPacketListenerImpl.authenticatorPool.execute(new Runnable() {
            @Override
            public void run() {
                final String string1 = Objects.requireNonNull(ServerLoginPacketListenerImpl.this.requestedUsername, "Player name not initialized");
                try {
                    final ProfileResult profileResult = ServerLoginPacketListenerImpl.this.server.services().sessionService().hasJoinedServer(string1, string, this.getAddress());
                    if (profileResult != null) {
                        GameProfile gameProfile = profileResult.profile();
                        if (!ServerLoginPacketListenerImpl.this.connection.isConnected()) {
                            return;
                        }
                        gameProfile = ServerLoginPacketListenerImpl.this.callPlayerPreLoginEvents(gameProfile);
                        ServerLoginPacketListenerImpl.LOGGER.info("UUID of player {} is {}", gameProfile.name(), gameProfile.id());
                        ServerLoginPacketListenerImpl.this.serverActivityMonitor.reportLoginActivity();
                        ServerLoginPacketListenerImpl.this.startClientVerification(gameProfile);
                    }
                    else if (ServerLoginPacketListenerImpl.this.server.isSingleplayer()) {
                        ServerLoginPacketListenerImpl.LOGGER.warn("Failed to verify username but will let them in anyway!");
                        ServerLoginPacketListenerImpl.this.startClientVerification(ServerLoginPacketListenerImpl.this.createOfflineProfile(string1));
                    }
                    else {
                        ServerLoginPacketListenerImpl.this.disconnect(Component.translatable("multiplayer.disconnect.unverified_username"));
                        ServerLoginPacketListenerImpl.LOGGER.error("Username '{}' tried to join with an invalid session", string1);
                    }
                }
                catch (final AuthenticationUnavailableException var4) {
                    if (ServerLoginPacketListenerImpl.this.server.isSingleplayer()) {
                        ServerLoginPacketListenerImpl.LOGGER.warn("Authentication servers are down but will let them in anyway!");
                        ServerLoginPacketListenerImpl.this.startClientVerification(ServerLoginPacketListenerImpl.this.createOfflineProfile(string1));
                    }
                    else {
                        ServerLoginPacketListenerImpl.this.disconnect(PaperAdventure.asVanilla(GlobalConfiguration.get().messages.kick.authenticationServersDown));
                        ServerLoginPacketListenerImpl.LOGGER.error("Couldn't verify username because servers are unavailable");
                    }
                }
                catch (final Exception ex) {
                    ServerLoginPacketListenerImpl.this.disconnect("Failed to verify username!");
                    ServerLoginPacketListenerImpl.LOGGER.warn("Exception verifying {}", string1, ex);
                }
            }
            
            private InetAddress getAddress() {
                final SocketAddress remoteAddress = ServerLoginPacketListenerImpl.this.connection.getRemoteAddress();
                return (ServerLoginPacketListenerImpl.this.server.getPreventProxyConnections() && remoteAddress instanceof InetSocketAddress) ? ((InetSocketAddress)remoteAddress).getAddress() : null;
            }
        });
    }
    
    private GameProfile callPlayerPreLoginEvents(GameProfile gameprofile) throws Exception {
        if (this.velocityLoginMessageId == -1 && GlobalConfiguration.get().proxies.velocity.enabled) {
            this.disconnect("This server requires you to connect with Velocity.");
            return gameprofile;
        }
        String playerName = gameprofile.name();
        final InetAddress address = ((InetSocketAddress)this.connection.getRemoteAddress()).getAddress();
        UUID uniqueId = gameprofile.id();
        final CraftServer server = this.server.server;
        final InetAddress rawAddress = ((InetSocketAddress)this.connection.channel.remoteAddress()).getAddress();
        PlayerProfile profile = CraftPlayerProfile.asBukkitCopy(gameprofile);
        final AsyncPlayerPreLoginEvent asyncEvent = new AsyncPlayerPreLoginEvent(playerName, address, rawAddress, uniqueId, this.transferred, profile, this.connection.hostname, this.paperLoginConnection);
        server.getPluginManager().callEvent(asyncEvent);
        profile = asyncEvent.getPlayerProfile();
        profile.complete(true);
        gameprofile = CraftPlayerProfile.asAuthlibCopy(profile);
        playerName = gameprofile.name();
        uniqueId = gameprofile.id();
        if (PlayerPreLoginEvent.getHandlerList().getRegisteredListeners().length != 0) {
            final PlayerPreLoginEvent event = new PlayerPreLoginEvent(playerName, address, uniqueId);
            if (asyncEvent.getResult() != PlayerPreLoginEvent.Result.ALLOWED) {
                event.disallow(asyncEvent.getResult(), asyncEvent.kickMessage());
            }
            final Waitable<PlayerPreLoginEvent.Result> waitable = new Waitable<PlayerPreLoginEvent.Result>(this) {
                @Override
                protected PlayerPreLoginEvent.Result evaluate() {
                    server.getPluginManager().callEvent(event);
                    return event.getResult();
                }
            };
            this.server.processQueue.add(waitable);
            if (waitable.get() != PlayerPreLoginEvent.Result.ALLOWED) {
                this.disconnect(PaperAdventure.asVanilla(event.kickMessage()));
            }
        }
        else if (asyncEvent.getLoginResult() != AsyncPlayerPreLoginEvent.Result.ALLOWED) {
            this.disconnect(PaperAdventure.asVanilla(asyncEvent.kickMessage()));
        }
        return gameprofile;
    }
    
    @Override
    public void handleCustomQueryPacket(final ServerboundCustomQueryAnswerPacket packet) {
        try {
            this.handleCustomQueryPacket0(packet);
        }
        finally {
            final ServerboundCustomQueryAnswerPacket.QueryAnswerPayload payload = (ServerboundCustomQueryAnswerPacket.QueryAnswerPayload)packet.payload();
            if (payload != null) {
                payload.buffer.release();
            }
        }
    }
    
    private void handleCustomQueryPacket0(final ServerboundCustomQueryAnswerPacket packet) {
        if (!GlobalConfiguration.get().proxies.velocity.enabled || packet.transactionId() != this.velocityLoginMessageId) {
            this.disconnect(ServerCommonPacketListenerImpl.DISCONNECT_UNEXPECTED_QUERY);
            return;
        }
        final ServerboundCustomQueryAnswerPacket.QueryAnswerPayload payload = (ServerboundCustomQueryAnswerPacket.QueryAnswerPayload)packet.payload();
        if (payload == null) {
            this.disconnect("This server requires you to connect with Velocity.");
            return;
        }
        final FriendlyByteBuf buf = payload.buffer;
        if (!VelocityProxy.checkIntegrity(buf)) {
            this.disconnect("Unable to verify player details");
            return;
        }
        final int version = buf.readVarInt();
        if (version > 4) {
            throw new IllegalStateException("Unsupported forwarding version " + version + ", wanted upto 4");
        }
        final SocketAddress listening = this.connection.getRemoteAddress();
        int port = 0;
        if (listening instanceof final InetSocketAddress inetSocketAddress) {
            port = inetSocketAddress.getPort();
        }
        this.connection.address = new InetSocketAddress(VelocityProxy.readAddress(buf), port);
        this.authenticatedProfile = VelocityProxy.createProfile(buf);
        ServerLoginPacketListenerImpl.authenticatorPool.execute(() -> {
            try {
                final GameProfile gameprofile = this.callPlayerPreLoginEvents(this.authenticatedProfile);
                ServerLoginPacketListenerImpl.LOGGER.info("UUID of player {} is {}", gameprofile.name(), gameprofile.id());
                this.startClientVerification(gameprofile);
            }
            catch (final Exception ex) {
                this.disconnect("Failed to verify username!");
                this.server.server.getLogger().log(Level.WARNING, "Exception verifying " + this.authenticatedProfile.name(), (Throwable)ex);
            }
        });
    }
    
    @Override
    public void handleLoginAcknowledgement(final ServerboundLoginAcknowledgedPacket packet) {
        PacketUtils.ensureRunningOnSameThread((Packet<ServerLoginPacketListenerImpl>)packet, this, this.server.packetProcessor());
        Validate.validState(this.state == State.PROTOCOL_SWITCHING, "Unexpected login acknowledgement packet", new Object[0]);
        this.connection.setupOutboundProtocol(ConfigurationProtocols.CLIENTBOUND);
        final CommonListenerCookie commonListenerCookie = CommonListenerCookie.createInitial(Objects.requireNonNull(this.authenticatedProfile), this.transferred);
        final ServerConfigurationPacketListenerImpl serverConfigurationPacketListenerImpl = new ServerConfigurationPacketListenerImpl(this.server, this.connection, commonListenerCookie);
        this.connection.setupInboundProtocol(ConfigurationProtocols.SERVERBOUND, serverConfigurationPacketListenerImpl);
        serverConfigurationPacketListenerImpl.startConfiguration();
        this.state = State.ACCEPTED;
    }
    
    @Override
    public void fillListenerSpecificCrashDetails(final CrashReport crashReport, final CrashReportCategory category) {
        category.setDetail("Login phase", () -> this.state.toString());
    }
    
    @Override
    public void handleCookieResponse(final ServerboundCookieResponsePacket packet) {
        if (this.paperLoginConnection.handleCookieResponse(packet)) {
            return;
        }
        this.disconnect(ServerCommonPacketListenerImpl.DISCONNECT_UNEXPECTED_QUERY);
    }
    
    protected GameProfile createOfflineProfile(final String s) {
        UUID uuid;
        if (this.connection.spoofedUUID != null) {
            uuid = this.connection.spoofedUUID;
        }
        else {
            uuid = UUIDUtil.createOfflinePlayerUUID(s);
        }
        final ImmutableMultimap.Builder<String, Property> props = ImmutableMultimap.builder();
        if (this.connection.spoofedProfile != null) {
            for (final Property property : this.connection.spoofedProfile) {
                if (ServerHandshakePacketListenerImpl.PROP_PATTERN.matcher(property.name()).matches()) {
                    props.put(property.name(), property);
                }
            }
        }
        return new GameProfile(uuid, s, new PropertyMap(props.build()));
    }
    
    static {
        UNIQUE_THREAD_ID = new AtomicInteger(0);
        LOGGER = LogUtils.getLogger();
        authenticatorPool = (UniverseConfig.enableAuthenticatorSchedulerVirtualThreads ? Executors.newThreadPerTaskExecutor(new ThreadFactoryBuilder().setThreadFactory(Thread.ofVirtual().name("User Authenticator - ", 0L).uncaughtExceptionHandler((Thread.UncaughtExceptionHandler)new DefaultUncaughtExceptionHandlerWithName(ServerLoginPacketListenerImpl.LOGGER)).factory()).build()) : Executors.newCachedThreadPool(new ThreadFactoryBuilder().setNameFormat("User Authenticator #%d").setUncaughtExceptionHandler(new DefaultUncaughtExceptionHandler(ServerLoginPacketListenerImpl.LOGGER)).build()));
    }
    
    public enum State
    {
        HELLO, 
        KEY, 
        AUTHENTICATING, 
        NEGOTIATING, 
        VERIFYING, 
        WAITING_FOR_DUPE_DISCONNECT, 
        PROTOCOL_SWITCHING, 
        ACCEPTED;
    }
}
