// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.api.entity;

import java.util.List;
import net.minecraft.server.MinecraftServer;
import ca.spottedleaf.moonrise.common.PlatformHooks;
import net.minecraft.server.level.ServerPlayer;
import java.util.Iterator;
import net.minecraft.network.protocol.Packet;
import net.minecraft.server.network.ServerPlayerConnection;
import java.util.Set;

public abstract class AbstractFakeTrackedEntity
{
    public final AbstractServerEntity serverEntity;
    public final Set<ServerPlayerConnection> seenBy;
    private final int entityId;
    private final int range;
    private AbstractInjectedServerEntity[] injectedEntities;
    
    public AbstractFakeTrackedEntity(final AbstractServerEntity serverEntity, final Set<ServerPlayerConnection> seenBy, final int range, final int entityId) {
        this.injectedEntities = new AbstractInjectedServerEntity[0];
        this.serverEntity = serverEntity;
        this.seenBy = seenBy;
        this.entityId = entityId;
        this.range = range;
    }
    
    public void broadcast(final Packet<?> packet) {
        for (final ServerPlayerConnection serverplayerconnection : this.seenBy) {
            if (serverplayerconnection != null) {
                serverplayerconnection.send(packet);
            }
        }
    }
    
    @Override
    public boolean equals(final Object object) {
        if (object instanceof final AbstractFakeTrackedEntity abstractFakeTrackedEntity) {
            if (abstractFakeTrackedEntity.entityId == this.entityId) {
                return true;
            }
        }
        return false;
    }
    
    @Override
    public int hashCode() {
        return this.entityId;
    }
    
    public void broadcastAndSend(final Packet<?> packet) {
        this.broadcast(packet);
    }
    
    public void broadcastRemoved() {
        for (final ServerPlayerConnection serverplayerconnection : this.seenBy) {
            if (serverplayerconnection != null) {
                this.serverEntity.removePairing(serverplayerconnection.getPlayer());
            }
        }
    }
    
    public void removePlayer(final ServerPlayer player) {
        if (this.seenBy.remove(player.connection)) {
            this.serverEntity.removePairing(player);
        }
    }
    
    public void updatePlayer(final ServerPlayer player) {
        final double vec3d_dx = player.getX() - this.x();
        final double vec3d_dz = player.getZ() - this.z();
        final int i = PlatformHooks.get().getSendViewDistance(player);
        final double d0 = Math.min(this.getEffectiveRange(), i * 16);
        final double d2 = vec3d_dx * vec3d_dx + vec3d_dz * vec3d_dz;
        final double d3 = d0 * d0;
        final boolean flag = d2 <= d3;
        if (flag) {
            if (this.seenBy.add(player.connection)) {
                this.serverEntity.addPairing(player);
            }
        }
        else if (this.seenBy.remove(player.connection)) {
            this.serverEntity.removePairing(player);
        }
    }
    
    protected int scaledRange(final int initialDistance) {
        return MinecraftServer.getServer().getScaledTrackingDistance(initialDistance);
    }
    
    protected int getEffectiveRange() {
        return this.scaledRange(this.range);
    }
    
    public void updatePlayers(final List<ServerPlayer> players) {
        for (final ServerPlayer entityplayer : players) {
            this.updatePlayer(entityplayer);
        }
    }
    
    protected abstract double x();
    
    protected abstract double z();
    
    protected abstract long coordinateKey();
}
