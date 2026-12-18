/*
 * Decompiled with CFR 0.152.
 */
package com.destroystokyo.paper.network;

import com.destroystokyo.paper.event.server.PaperServerListPingEvent;
import com.destroystokyo.paper.network.PaperServerListPingEventImpl;
import com.destroystokyo.paper.network.PaperStatusClient;
import com.destroystokyo.paper.profile.PlayerProfile;
import io.papermc.paper.adventure.AdventureComponent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nonnull;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.status.ClientboundStatusResponsePacket;
import net.minecraft.network.protocol.status.ServerStatus;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.players.NameAndId;
import org.bukkit.craftbukkit.util.CraftIconCache;
import org.jetbrains.annotations.NotNull;

public final class StandardPaperServerListPingEventImpl
extends PaperServerListPingEventImpl {
    private List<NameAndId> originalSample;
    private static transient /* synthetic */ String UKntJSldaG = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private StandardPaperServerListPingEventImpl(MinecraftServer server, Connection networkManager, ServerStatus ping) {
        super(server, new PaperStatusClient(networkManager), (int)ping.version().map(ServerStatus.Version::protocol).orElse(-1), server.server.getServerIcon());
        this.originalSample = ping.players().map(ServerStatus.Players::sample).orElse(null);
    }

    @Override
    @Nonnull
    public List<PaperServerListPingEvent.ListedPlayerInfo> getListedPlayers() {
        List<PaperServerListPingEvent.ListedPlayerInfo> sample = super.getListedPlayers();
        if (this.originalSample != null) {
            for (NameAndId profile : this.originalSample) {
                sample.add(new PaperServerListPingEvent.ListedPlayerInfo(profile.name(), profile.id()));
            }
            this.originalSample = null;
        }
        return sample;
    }

    @Override
    @NotNull
    public List<PlayerProfile> getPlayerSample() {
        this.getListedPlayers();
        return super.getPlayerSample();
    }

    private List<NameAndId> getPlayerSampleHandle() {
        if (this.originalSample != null) {
            return this.originalSample;
        }
        List<PaperServerListPingEvent.ListedPlayerInfo> entries = super.getListedPlayers();
        if (entries.isEmpty()) {
            return Collections.emptyList();
        }
        ArrayList<NameAndId> profiles = new ArrayList<NameAndId>();
        for (PaperServerListPingEvent.ListedPlayerInfo playerInfo : entries) {
            profiles.add(new NameAndId(playerInfo.id(), playerInfo.name()));
        }
        return profiles;
    }

    public static void processRequest(MinecraftServer server, Connection networkManager) {
        StandardPaperServerListPingEventImpl event = new StandardPaperServerListPingEventImpl(server, networkManager, server.getStatus());
        server.server.getPluginManager().callEvent(event);
        if (event.isCancelled()) {
            networkManager.disconnect((Component)null);
            return;
        }
        AdventureComponent description = new AdventureComponent(event.motd());
        Optional<ServerStatus.Players> players = !event.shouldHidePlayers() ? Optional.of(new ServerStatus.Players(event.getMaxPlayers(), event.getNumPlayers(), event.getPlayerSampleHandle())) : Optional.empty();
        ServerStatus.Version version = new ServerStatus.Version(event.getVersion(), event.getProtocolVersion());
        Optional<ServerStatus.Favicon> favicon = event.getServerIcon() != null ? Optional.of(new ServerStatus.Favicon(((CraftIconCache)event.getServerIcon()).value)) : Optional.empty();
        ServerStatus ping = new ServerStatus(description, players, Optional.of(version), favicon, server.enforceSecureProfile());
        networkManager.send(new ClientboundStatusResponsePacket(ping));
    }
}

