// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.network;

import com.mojang.logging.LogUtils;
import java.util.stream.Stream;
import net.minecraft.server.packs.PackResources;
import io.papermc.paper.connection.PaperCommonConnection;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import java.util.Objects;
import io.papermc.paper.connection.PlayerConnection;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.server.players.NameAndId;
import net.minecraft.server.players.PlayerList;
import net.minecraft.network.ProtocolInfo;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.game.GameProtocols;
import net.minecraft.network.protocol.configuration.ServerboundFinishConfigurationPacket;
import net.minecraft.network.protocol.configuration.ServerboundAcceptCodeOfConductPacket;
import net.minecraft.network.protocol.PacketUtils;
import net.minecraft.network.protocol.configuration.ServerboundSelectKnownPacks;
import java.util.function.Function;
import org.bukkit.event.player.PlayerResourcePackStatusEvent;
import net.minecraft.network.protocol.common.ServerboundResourcePackPacket;
import net.kyori.adventure.translation.Translator;
import io.papermc.paper.adventure.PaperAdventure;
import net.minecraft.network.protocol.common.ServerboundClientInformationPacket;
import java.util.Map;
import net.minecraft.server.network.config.ServerResourcePackConfigurationTask;
import net.minecraft.server.network.config.ServerCodeOfConductConfigurationTask;
import java.util.Locale;
import net.minecraft.server.network.config.JoinWorldTask;
import net.minecraft.server.packs.repository.KnownPack;
import java.util.List;
import net.minecraft.server.RegistryLayer;
import net.minecraft.core.LayeredRegistryAccess;
import io.papermc.paper.connection.PaperConfigurationTask;
import net.minecraft.network.protocol.configuration.ClientboundUpdateEnabledFeaturesPacket;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.network.protocol.common.ClientboundServerLinksPacket;
import org.bukkit.ServerLinks;
import org.bukkit.event.player.PlayerLinksSendEvent;
import org.bukkit.craftbukkit.CraftServerLinks;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.BrandPayload;
import io.papermc.paper.connection.PlayerConfigurationConnection;
import io.papermc.paper.event.connection.configuration.PlayerConnectionInitialConfigureEvent;
import net.minecraft.network.DisconnectionDetails;
import net.kyori.adventure.audience.Audience;
import io.papermc.paper.connection.PlayerCommonConnection;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecraft.network.Connection;
import net.minecraft.server.MinecraftServer;
import io.papermc.paper.connection.PaperPlayerConfigurationConnection;
import net.minecraft.server.network.config.PrepareSpawnTask;
import net.minecraft.server.network.config.SynchronizeRegistriesTask;
import net.minecraft.server.level.ClientInformation;
import java.util.Queue;
import com.mojang.authlib.GameProfile;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;
import net.minecraft.network.TickablePacketListener;
import net.minecraft.network.protocol.configuration.ServerConfigurationPacketListener;

public class ServerConfigurationPacketListenerImpl extends ServerCommonPacketListenerImpl implements ServerConfigurationPacketListener, TickablePacketListener
{
    private static final Logger LOGGER;
    private static final Component DISCONNECT_REASON_INVALID_DATA;
    private static final Component DISCONNECT_REASON_CONFIGURATION_ERROR;
    private final GameProfile gameProfile;
    private final Queue<ConfigurationTask> configurationTasks;
    public ConfigurationTask currentTask;
    public ClientInformation clientInformation;
    private SynchronizeRegistriesTask synchronizeRegistriesTask;
    private PrepareSpawnTask prepareSpawnTask;
    public PaperPlayerConfigurationConnection paperConnection;
    
    public ServerConfigurationPacketListenerImpl(final MinecraftServer server, final Connection connection, final CommonListenerCookie cookie) {
        super(server, connection, cookie);
        this.configurationTasks = new ConcurrentLinkedQueue<ConfigurationTask>();
        this.gameProfile = cookie.gameProfile();
        this.clientInformation = cookie.clientInformation();
        this.paperConnection = new PaperPlayerConfigurationConnection(this);
    }
    
    @Override
    public PlayerCommonConnection getApiConnection() {
        return this.paperConnection;
    }
    
    @Override
    public Audience getAudience() {
        return this.paperConnection.getAudience();
    }
    
    @Override
    protected GameProfile playerProfile() {
        return this.gameProfile;
    }
    
    @Override
    public void onDisconnect(final DisconnectionDetails details) {
        if (super.server.isDebugging()) {
            ServerConfigurationPacketListenerImpl.LOGGER.info("{} ({}) lost connection: {}, while in configuration phase {}", this.gameProfile.name(), this.gameProfile.id(), details.reason().getString(), (this.currentTask != null) ? this.currentTask.type().id() : "null");
        }
        else {
            ServerConfigurationPacketListenerImpl.LOGGER.info("{} ({}) lost connection: {}", this.gameProfile.name(), this.gameProfile.id(), details.reason().getString());
        }
        if (this.prepareSpawnTask != null) {
            this.prepareSpawnTask.close();
            this.prepareSpawnTask = null;
        }
        super.onDisconnect(details);
    }
    
    @Override
    public boolean isAcceptingMessages() {
        return super.connection.isConnected();
    }
    
    public void startConfiguration() {
        new PlayerConnectionInitialConfigureEvent(this.paperConnection).callEvent();
        this.send(new ClientboundCustomPayloadPacket(new BrandPayload(super.server.getServerModName())));
        final net.minecraft.server.ServerLinks serverLinks = super.server.serverLinks();
        if (!serverLinks.isEmpty()) {
            final CraftServerLinks links = new CraftServerLinks(serverLinks);
            new PlayerLinksSendEvent(this.paperConnection, links).callEvent();
            this.send(new ClientboundServerLinksPacket(links.getServerLinks().untrust()));
        }
        final LayeredRegistryAccess<RegistryLayer> layeredRegistryAccess = super.server.registries();
        final List<KnownPack> list = super.server.getResourceManager().listPacks().flatMap(packResources -> packResources.location().knownPackInfo().stream()).toList();
        this.send(new ClientboundUpdateEnabledFeaturesPacket(FeatureFlags.REGISTRY.toNames(super.server.getWorldData().enabledFeatures())));
        this.synchronizeRegistriesTask = new SynchronizeRegistriesTask(list, layeredRegistryAccess);
        this.configurationTasks.add(this.synchronizeRegistriesTask);
        this.addOptionalTasks();
        this.configurationTasks.add(new PaperConfigurationTask(this));
        this.returnToWorld();
    }
    
    public void returnToWorld() {
        this.prepareSpawnTask = new PrepareSpawnTask(super.server, this.gameProfile, this);
        this.configurationTasks.add(this.prepareSpawnTask);
        this.configurationTasks.add(new JoinWorldTask());
        this.startNextTask();
    }
    
    private void addOptionalTasks() {
        final Map<String, String> codeOfConducts = super.server.getCodeOfConducts();
        if (!codeOfConducts.isEmpty()) {
            this.configurationTasks.add(new ServerCodeOfConductConfigurationTask(() -> {
                String string = codeOfConducts.get(this.clientInformation.language().toLowerCase(Locale.ROOT));
                if (string == null) {
                    string = codeOfConducts.get("en_us");
                }
                if (string == null) {
                    string = codeOfConducts.values().iterator().next();
                }
                return string;
            }));
        }
        super.server.getServerResourcePack().ifPresent(serverResourcePackInfo -> this.configurationTasks.add(new ServerResourcePackConfigurationTask(serverResourcePackInfo)));
    }
    
    @Override
    public void handleClientInformation(final ServerboundClientInformationPacket packet) {
        this.clientInformation = packet.information();
        super.connection.channel.attr(PaperAdventure.LOCALE_ATTRIBUTE).set(Translator.parseLocale(packet.information().language()));
    }
    
    @Override
    public void handleResourcePackResponse(final ServerboundResourcePackPacket packet) {
        super.handleResourcePackResponse(packet);
        super.connection.resourcePackStatus = PlayerResourcePackStatusEvent.Status.values()[packet.action().ordinal()];
        if (packet.action().isTerminal() && packet.id().equals(super.server.getServerResourcePack().map((Function<? super MinecraftServer.ServerResourcePackInfo, ?>)MinecraftServer.ServerResourcePackInfo::id).orElse(null))) {
            this.finishCurrentTask(ServerResourcePackConfigurationTask.TYPE);
        }
    }
    
    @Override
    public void handleSelectKnownPacks(final ServerboundSelectKnownPacks packet) {
        PacketUtils.ensureRunningOnSameThread((Packet<ServerConfigurationPacketListenerImpl>)packet, this, super.server.packetProcessor());
        if (this.synchronizeRegistriesTask == null) {
            throw new IllegalStateException("Unexpected response from client: received pack selection, but no negotiation ongoing");
        }
        this.synchronizeRegistriesTask.handleResponse(packet.knownPacks(), this::send);
        this.finishCurrentTask(SynchronizeRegistriesTask.TYPE);
    }
    
    @Override
    public void handleAcceptCodeOfConduct(final ServerboundAcceptCodeOfConductPacket packet) {
        this.finishCurrentTask(ServerCodeOfConductConfigurationTask.TYPE);
    }
    
    @Override
    public void handleConfigurationFinished(final ServerboundFinishConfigurationPacket packet) {
        PacketUtils.ensureRunningOnSameThread((Packet<ServerConfigurationPacketListenerImpl>)packet, this, super.server.packetProcessor());
        this.finishCurrentTask(JoinWorldTask.TYPE);
        super.connection.setupOutboundProtocol(GameProtocols.CLIENTBOUND_TEMPLATE.bind(RegistryFriendlyByteBuf.decorator(super.server.registryAccess())));
        try {
            final PlayerList playerList = super.server.getPlayerList();
            if (playerList.getPlayer(this.gameProfile.id()) != null) {
                this.disconnect(PlayerList.DUPLICATE_LOGIN_DISCONNECT_MESSAGE);
                return;
            }
            final Component component = CraftEventFactory.handleLoginResult(playerList.canPlayerLogin(super.connection.getRemoteAddress(), new NameAndId(this.gameProfile)), this.paperConnection, super.connection, this.gameProfile, super.server, false);
            if (component != null) {
                this.disconnect(component);
                return;
            }
            Objects.requireNonNull(this.prepareSpawnTask).spawnPlayer(super.connection, this.createCookie(this.clientInformation));
        }
        catch (final Exception var4) {
            ServerConfigurationPacketListenerImpl.LOGGER.error("Couldn't place player in world", var4);
            this.disconnect(ServerConfigurationPacketListenerImpl.DISCONNECT_REASON_INVALID_DATA);
        }
    }
    
    @Override
    public void tick() {
        this.keepConnectionAlive();
        final ConfigurationTask configurationTask = this.currentTask;
        if (configurationTask != null) {
            try {
                if (configurationTask.tick()) {
                    this.finishCurrentTask(configurationTask.type());
                }
            }
            catch (final Exception var3) {
                ServerConfigurationPacketListenerImpl.LOGGER.error("Failed to tick configuration task {}", configurationTask.type(), var3);
                this.disconnect(ServerConfigurationPacketListenerImpl.DISCONNECT_REASON_CONFIGURATION_ERROR);
            }
        }
        if (this.prepareSpawnTask != null) {
            this.prepareSpawnTask.keepAlive();
        }
    }
    
    private void startNextTask() {
        if (this.currentTask != null) {
            throw new IllegalStateException("Task " + this.currentTask.type().id() + " has not finished yet");
        }
        if (this.isAcceptingMessages()) {
            final ConfigurationTask configurationTask = this.configurationTasks.poll();
            if (configurationTask != null) {
                this.currentTask = configurationTask;
                try {
                    configurationTask.start(this::send);
                }
                catch (final Exception var3) {
                    ServerConfigurationPacketListenerImpl.LOGGER.error("Failed to start configuration task {}", configurationTask.type(), var3);
                    this.disconnect(ServerConfigurationPacketListenerImpl.DISCONNECT_REASON_CONFIGURATION_ERROR);
                }
            }
        }
    }
    
    public void finishCurrentTask(final ConfigurationTask.Type taskType) {
        final ConfigurationTask.Type type = (this.currentTask != null) ? this.currentTask.type() : null;
        if (!taskType.equals(type)) {
            throw new IllegalStateException("Unexpected request for task finish, current task: " + String.valueOf(type) + ", requested: " + String.valueOf(taskType));
        }
        this.currentTask = null;
        this.startNextTask();
    }
    
    @Override
    public void disconnectAsync(final DisconnectionDetails disconnectionInfo) {
        if (super.cserver.isPrimaryThread()) {
            this.disconnect(disconnectionInfo);
            return;
        }
        super.connection.setReadOnly();
        super.server.scheduleOnMain(() -> this.disconnect(disconnectionInfo));
    }
    
    @Override
    public void handleCustomPayload(final ServerboundCustomPayloadPacket packet) {
        super.handleCustomPayload(packet);
    }
    
    @Override
    public PaperPlayerConfigurationConnection paperConnection() {
        return this.paperConnection;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        DISCONNECT_REASON_INVALID_DATA = Component.translatable("multiplayer.disconnect.invalid_player_data");
        DISCONNECT_REASON_CONFIGURATION_ERROR = Component.translatable("multiplayer.disconnect.configuration_error");
    }
}
