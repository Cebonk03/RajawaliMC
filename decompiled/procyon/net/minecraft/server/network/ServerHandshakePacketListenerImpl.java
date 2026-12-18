// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.network;

import java.util.HashMap;
import net.minecraft.network.DisconnectionDetails;
import java.net.SocketAddress;
import com.mojang.util.UndashedUuid;
import com.mojang.authlib.properties.Property;
import com.destroystokyo.paper.event.player.PlayerHandshakeEvent;
import java.text.MessageFormat;
import org.spigotmc.SpigotConfig;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.minecraft.SharedConstants;
import org.apache.logging.log4j.LogManager;
import io.papermc.paper.adventure.PaperAdventure;
import io.papermc.paper.configuration.GlobalConfiguration;
import java.net.InetSocketAddress;
import io.netty.channel.unix.DomainSocketAddress;
import net.minecraft.network.protocol.status.ServerStatus;
import com.destroystokyo.paper.network.PaperNetworkClient;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.login.ClientboundLoginDisconnectPacket;
import net.minecraft.network.protocol.login.LoginProtocols;
import net.minecraft.network.ProtocolInfo;
import net.minecraft.network.protocol.status.StatusProtocols;
import net.minecraft.network.protocol.handshake.ClientIntentionPacket;
import net.minecraft.network.Connection;
import net.minecraft.server.MinecraftServer;
import java.net.InetAddress;
import java.util.Map;
import java.util.regex.Pattern;
import com.google.gson.Gson;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.handshake.ServerHandshakePacketListener;

public class ServerHandshakePacketListenerImpl implements ServerHandshakePacketListener
{
    private static final Component IGNORE_STATUS_REASON;
    private static final Gson gson;
    static final Pattern HOST_PATTERN;
    static final Pattern PROP_PATTERN;
    private static final Map<InetAddress, Long> throttleTracker;
    private static int throttleCounter;
    private static final boolean BYPASS_HOSTCHECK;
    private final MinecraftServer server;
    private final Connection connection;
    
    public ServerHandshakePacketListenerImpl(final MinecraftServer server, final Connection connection) {
        this.server = server;
        this.connection = connection;
    }
    
    @Override
    public void handleIntention(final ClientIntentionPacket packet) {
        this.connection.hostname = packet.hostName() + ":" + packet.port();
        switch (packet.intention()) {
            case LOGIN: {
                this.beginLogin(packet, false);
                break;
            }
            case STATUS: {
                final ServerStatus status = this.server.getStatus();
                this.connection.setupOutboundProtocol(StatusProtocols.CLIENTBOUND);
                if (this.server.repliesToStatus() && status != null) {
                    this.connection.setupInboundProtocol((ProtocolInfo<ServerStatusPacketListenerImpl>)StatusProtocols.SERVERBOUND, new ServerStatusPacketListenerImpl(status, this.connection));
                    break;
                }
                this.connection.disconnect(ServerHandshakePacketListenerImpl.IGNORE_STATUS_REASON);
                break;
            }
            case TRANSFER: {
                if (!this.server.acceptsTransfers()) {
                    this.connection.setupOutboundProtocol(LoginProtocols.CLIENTBOUND);
                    final Component component = Component.translatable("multiplayer.disconnect.transfers_disabled");
                    this.connection.send(new ClientboundLoginDisconnectPacket(component));
                    this.connection.disconnect(component);
                    break;
                }
                this.beginLogin(packet, true);
                break;
            }
            default: {
                throw new UnsupportedOperationException("Invalid intention " + String.valueOf(packet.intention()));
            }
        }
        this.connection.protocolVersion = packet.protocolVersion();
        this.connection.virtualHost = PaperNetworkClient.prepareVirtualHost(packet.hostName(), packet.port());
    }
    
    private void beginLogin(ClientIntentionPacket packet, final boolean transferred) {
        this.connection.setupOutboundProtocol(LoginProtocols.CLIENTBOUND);
        try {
            final long connectionThrottle = this.server.server.getConnectionThrottle();
            final boolean isUnixDomainSocket = this.connection.channel.localAddress() instanceof DomainSocketAddress;
            if (connectionThrottle > 0L && !isUnixDomainSocket) {
                final SocketAddress remoteAddress = this.connection.getRemoteAddress();
                if (remoteAddress instanceof final InetSocketAddress socketAddress) {
                    if (!socketAddress.isUnresolved() && !socketAddress.getAddress().isLoopbackAddress()) {
                        final long currentTime = System.currentTimeMillis();
                        final InetAddress address = socketAddress.getAddress();
                        synchronized (ServerHandshakePacketListenerImpl.throttleTracker) {
                            if (ServerHandshakePacketListenerImpl.throttleTracker.containsKey(address) && currentTime - ServerHandshakePacketListenerImpl.throttleTracker.get(address) < connectionThrottle) {
                                ServerHandshakePacketListenerImpl.throttleTracker.put(address, currentTime);
                                final Component chatmessage = PaperAdventure.asVanilla(GlobalConfiguration.get().messages.kick.connectionThrottle);
                                this.connection.send(new ClientboundLoginDisconnectPacket(chatmessage));
                                this.connection.disconnect(chatmessage);
                                return;
                            }
                            ServerHandshakePacketListenerImpl.throttleTracker.put(address, currentTime);
                            ++ServerHandshakePacketListenerImpl.throttleCounter;
                            if (ServerHandshakePacketListenerImpl.throttleCounter > 200) {
                                ServerHandshakePacketListenerImpl.throttleCounter = 0;
                                ServerHandshakePacketListenerImpl.throttleTracker.values().removeIf(time -> time > connectionThrottle);
                            }
                        }
                    }
                }
            }
        }
        catch (final Throwable t) {
            LogManager.getLogger().debug("Failed to check connection throttle", t);
        }
        if (packet.protocolVersion() != SharedConstants.getCurrentVersion().protocolVersion()) {
            net.kyori.adventure.text.Component adventureComponent;
            if (packet.protocolVersion() < SharedConstants.getCurrentVersion().protocolVersion()) {
                adventureComponent = LegacyComponentSerializer.legacySection().deserialize(MessageFormat.format(SpigotConfig.outdatedClientMessage.replaceAll("'", "''"), SharedConstants.getCurrentVersion().name()));
            }
            else {
                adventureComponent = LegacyComponentSerializer.legacySection().deserialize(MessageFormat.format(SpigotConfig.outdatedServerMessage.replaceAll("'", "''"), SharedConstants.getCurrentVersion().name()));
            }
            final Component component = PaperAdventure.asVanilla(adventureComponent);
            this.connection.send(new ClientboundLoginDisconnectPacket(component));
            this.connection.disconnect(component);
        }
        else {
            this.connection.setupInboundProtocol((ProtocolInfo<ServerLoginPacketListenerImpl>)LoginProtocols.SERVERBOUND, new ServerLoginPacketListenerImpl(this.server, this.connection, transferred));
            final boolean proxyLogicEnabled = SpigotConfig.bungee;
            boolean handledByEvent = false;
            if (PlayerHandshakeEvent.getHandlerList().getRegisteredListeners().length != 0) {
                final SocketAddress socketAddress2 = this.connection.address;
                final String hostnameOfRemote = (socketAddress2 instanceof InetSocketAddress) ? ((InetSocketAddress)socketAddress2).getHostString() : InetAddress.getLoopbackAddress().getHostAddress();
                final PlayerHandshakeEvent event = new PlayerHandshakeEvent(packet.hostName(), hostnameOfRemote, !proxyLogicEnabled);
                if (event.callEvent()) {
                    if (event.isFailed()) {
                        final Component message = PaperAdventure.asVanilla(event.failMessage());
                        this.connection.send(new ClientboundLoginDisconnectPacket(message));
                        this.connection.disconnect(message);
                        return;
                    }
                    if (event.getServerHostname() != null) {
                        packet = new ClientIntentionPacket(packet.protocolVersion(), event.getServerHostname(), packet.port(), packet.intention());
                        this.connection.hostname = event.getServerHostname();
                    }
                    if (event.getSocketAddressHostname() != null) {
                        this.connection.address = new InetSocketAddress(event.getSocketAddressHostname(), (socketAddress2 instanceof InetSocketAddress) ? ((InetSocketAddress)socketAddress2).getPort() : 0);
                    }
                    this.connection.spoofedUUID = event.getUniqueId();
                    this.connection.spoofedProfile = ServerHandshakePacketListenerImpl.gson.fromJson(event.getPropertiesJson(), Property[].class);
                    handledByEvent = true;
                }
            }
            final String[] split = packet.hostName().split("\u0000");
            if (!handledByEvent && proxyLogicEnabled) {
                if ((split.length != 3 && split.length != 4) || (!ServerHandshakePacketListenerImpl.BYPASS_HOSTCHECK && !ServerHandshakePacketListenerImpl.HOST_PATTERN.matcher(split[1]).matches())) {
                    final Component message2 = Component.literal("If you wish to use IP forwarding, please enable it in your BungeeCord config as well!");
                    this.connection.send(new ClientboundLoginDisconnectPacket(message2));
                    this.connection.disconnect(message2);
                    return;
                }
                final SocketAddress socketAddress3 = this.connection.getRemoteAddress();
                this.connection.hostname = split[0];
                this.connection.address = new InetSocketAddress(split[1], (socketAddress3 instanceof InetSocketAddress) ? ((InetSocketAddress)socketAddress3).getPort() : 0);
                this.connection.spoofedUUID = UndashedUuid.fromStringLenient(split[2]);
                if (split.length == 4) {
                    this.connection.spoofedProfile = ServerHandshakePacketListenerImpl.gson.fromJson(split[3], Property[].class);
                }
            }
            else if ((split.length == 3 || split.length == 4) && ServerHandshakePacketListenerImpl.HOST_PATTERN.matcher(split[1]).matches()) {
                final Component message2 = Component.literal("Unknown data in login hostname, did you forget to enable BungeeCord in spigot.yml?");
                this.connection.send(new ClientboundLoginDisconnectPacket(message2));
                this.connection.disconnect(message2);
            }
        }
    }
    
    @Override
    public void onDisconnect(final DisconnectionDetails details) {
    }
    
    @Override
    public boolean isAcceptingMessages() {
        return this.connection.isConnected();
    }
    
    static {
        IGNORE_STATUS_REASON = Component.translatable("disconnect.ignoring_status_request");
        gson = new Gson();
        HOST_PATTERN = Pattern.compile("[0-9a-f\\.:]{0,45}");
        PROP_PATTERN = Pattern.compile("\\w{0,16}");
        throttleTracker = new HashMap<InetAddress, Long>();
        ServerHandshakePacketListenerImpl.throttleCounter = 0;
        BYPASS_HOSTCHECK = Boolean.getBoolean("Paper.bypassHostCheck");
    }
}
