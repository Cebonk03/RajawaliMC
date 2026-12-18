// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.level;

import java.util.Collection;
import com.google.common.collect.Lists;
import java.util.Iterator;
import net.minecraft.network.protocol.Packet;
import java.util.function.Function;
import com.google.common.base.Objects;
import net.minecraft.network.protocol.game.ClientboundBossEventPacket;
import java.util.Collections;
import com.google.common.collect.Sets;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.util.Mth;
import net.minecraft.network.chat.Component;
import java.util.Set;
import net.minecraft.world.BossEvent;

public class ServerBossEvent extends BossEvent
{
    private final Set<ServerPlayer> players;
    private final Set<ServerPlayer> unmodifiablePlayers;
    public boolean visible;
    
    public ServerBossEvent(final Component name, final BossBarColor color, final BossBarOverlay overlay) {
        super(Mth.createInsecureUUID(), name, color, overlay);
        this.players = (Set<ServerPlayer>)(UniverseConfig.enableAsynchronousTracker ? Sets.newConcurrentHashSet() : Sets.newHashSet());
        this.unmodifiablePlayers = Collections.unmodifiableSet((Set<? extends ServerPlayer>)this.players);
        this.visible = true;
    }
    
    @Override
    public void setProgress(final float progress) {
        if (progress != super.progress) {
            super.setProgress(progress);
            this.broadcast(ClientboundBossEventPacket::createUpdateProgressPacket);
        }
    }
    
    @Override
    public void setColor(final BossBarColor color) {
        if (color != super.color) {
            super.setColor(color);
            this.broadcast(ClientboundBossEventPacket::createUpdateStylePacket);
        }
    }
    
    @Override
    public void setOverlay(final BossBarOverlay overlay) {
        if (overlay != super.overlay) {
            super.setOverlay(overlay);
            this.broadcast(ClientboundBossEventPacket::createUpdateStylePacket);
        }
    }
    
    @Override
    public BossEvent setDarkenScreen(final boolean darkenSky) {
        if (darkenSky != super.darkenScreen) {
            super.setDarkenScreen(darkenSky);
            this.broadcast(ClientboundBossEventPacket::createUpdatePropertiesPacket);
        }
        return this;
    }
    
    @Override
    public BossEvent setPlayBossMusic(final boolean playEndBossMusic) {
        if (playEndBossMusic != super.playBossMusic) {
            super.setPlayBossMusic(playEndBossMusic);
            this.broadcast(ClientboundBossEventPacket::createUpdatePropertiesPacket);
        }
        return this;
    }
    
    @Override
    public BossEvent setCreateWorldFog(final boolean createFog) {
        if (createFog != super.createWorldFog) {
            super.setCreateWorldFog(createFog);
            this.broadcast(ClientboundBossEventPacket::createUpdatePropertiesPacket);
        }
        return this;
    }
    
    @Override
    public void setName(final Component name) {
        if (!Objects.equal(name, super.name)) {
            super.setName(name);
            this.broadcast(ClientboundBossEventPacket::createUpdateNamePacket);
        }
    }
    
    public void broadcast(final Function<BossEvent, ClientboundBossEventPacket> packetGetter) {
        if (this.visible) {
            final ClientboundBossEventPacket clientboundBossEventPacket = packetGetter.apply(this);
            for (final ServerPlayer serverPlayer : this.players) {
                serverPlayer.connection.send(clientboundBossEventPacket);
            }
        }
    }
    
    public void addPlayer(final ServerPlayer player) {
        if (this.players.add(player) && this.visible) {
            player.connection.send(ClientboundBossEventPacket.createAddPacket(this));
        }
    }
    
    public void removePlayer(final ServerPlayer player) {
        if (this.players.remove(player) && this.visible) {
            player.connection.send(ClientboundBossEventPacket.createRemovePacket(this.getId()));
        }
    }
    
    public void removeAllPlayers() {
        if (!this.players.isEmpty()) {
            for (final ServerPlayer serverPlayer : Lists.newArrayList((Iterable<? extends ServerPlayer>)this.players)) {
                this.removePlayer(serverPlayer);
            }
        }
    }
    
    public boolean isVisible() {
        return this.visible;
    }
    
    public void setVisible(final boolean visible) {
        if (visible != this.visible) {
            this.visible = visible;
            for (final ServerPlayer serverPlayer : this.players) {
                serverPlayer.connection.send(visible ? ClientboundBossEventPacket.createAddPacket(this) : ClientboundBossEventPacket.createRemovePacket(this.getId()));
            }
        }
    }
    
    public Collection<ServerPlayer> getPlayers() {
        return this.unmodifiablePlayers;
    }
}
