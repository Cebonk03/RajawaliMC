// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.network;

import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.status.ClientboundStatusResponsePacket;
import org.bukkit.craftbukkit.util.CraftIconCache;
import java.util.Optional;
import io.papermc.paper.adventure.AdventureComponent;
import net.minecraft.network.chat.Component;
import org.bukkit.event.Event;
import java.util.ArrayList;
import java.util.Collections;
import org.jetbrains.annotations.NotNull;
import com.destroystokyo.paper.profile.PlayerProfile;
import javax.annotation.Nonnull;
import java.util.Iterator;
import com.destroystokyo.paper.event.server.PaperServerListPingEvent;
import org.bukkit.util.CachedServerIcon;
import java.util.function.Function;
import net.minecraft.network.protocol.status.ServerStatus;
import net.minecraft.network.Connection;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.players.NameAndId;
import java.util.List;

public final class StandardPaperServerListPingEventImpl extends PaperServerListPingEventImpl
{
    private List<NameAndId> originalSample;
    
    private StandardPaperServerListPingEventImpl(final MinecraftServer server, final Connection networkManager, final ServerStatus ping) {
        super(server, new PaperStatusClient(networkManager), ping.version().map((Function<? super ServerStatus.Version, ? extends Integer>)ServerStatus.Version::protocol).orElse(-1), server.server.getServerIcon());
        this.originalSample = ping.players().map((Function<? super ServerStatus.Players, ? extends List<NameAndId>>)ServerStatus.Players::sample).orElse(null);
    }
    
    @Nonnull
    @Override
    public List<ListedPlayerInfo> getListedPlayers() {
        final List<ListedPlayerInfo> sample = super.getListedPlayers();
        if (this.originalSample != null) {
            for (final NameAndId profile : this.originalSample) {
                sample.add(new ListedPlayerInfo(profile.name(), profile.id()));
            }
            this.originalSample = null;
        }
        return sample;
    }
    
    @NotNull
    @Override
    public List<PlayerProfile> getPlayerSample() {
        this.getListedPlayers();
        return super.getPlayerSample();
    }
    
    private List<NameAndId> getPlayerSampleHandle() {
        if (this.originalSample != null) {
            return this.originalSample;
        }
        final List<ListedPlayerInfo> entries = super.getListedPlayers();
        if (entries.isEmpty()) {
            return Collections.emptyList();
        }
        final List<NameAndId> profiles = new ArrayList<NameAndId>();
        for (final ListedPlayerInfo playerInfo : entries) {
            profiles.add(new NameAndId(playerInfo.id(), playerInfo.name()));
        }
        return profiles;
    }
    
    public static void processRequest(final MinecraftServer server, final Connection networkManager) {
        final StandardPaperServerListPingEventImpl event = new StandardPaperServerListPingEventImpl(server, networkManager, server.getStatus());
        server.server.getPluginManager().callEvent(event);
        if (event.isCancelled()) {
            networkManager.disconnect((Component)null);
            return;
        }
        final Component description = new AdventureComponent(event.motd());
        Optional<ServerStatus.Players> players;
        if (!event.shouldHidePlayers()) {
            players = Optional.of(new ServerStatus.Players(event.getMaxPlayers(), event.getNumPlayers(), event.getPlayerSampleHandle()));
        }
        else {
            players = Optional.empty();
        }
        final ServerStatus.Version version = new ServerStatus.Version(event.getVersion(), event.getProtocolVersion());
        Optional<ServerStatus.Favicon> favicon;
        if (event.getServerIcon() != null) {
            favicon = Optional.of(new ServerStatus.Favicon(((CraftIconCache)event.getServerIcon()).value));
        }
        else {
            favicon = Optional.empty();
        }
        final ServerStatus ping = new ServerStatus(description, players, Optional.of(version), favicon, server.enforceSecureProfile());
        networkManager.send(new ClientboundStatusResponsePacket(ping));
    }
}
