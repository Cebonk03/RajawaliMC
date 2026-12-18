/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.api.entity;

import ca.spottedleaf.moonrise.common.PlatformHooks;
import com.universeprojects.api.entity.AbstractInjectedServerEntity;
import com.universeprojects.api.entity.AbstractServerEntity;
import java.util.List;
import java.util.Set;
import net.minecraft.network.protocol.Packet;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerPlayerConnection;

public abstract class AbstractFakeTrackedEntity {
    public final AbstractServerEntity serverEntity;
    public final Set<ServerPlayerConnection> seenBy;
    private final int entityId;
    private final int range;
    private AbstractInjectedServerEntity[] injectedEntities = new AbstractInjectedServerEntity[0];

    public AbstractFakeTrackedEntity(AbstractServerEntity serverEntity, Set<ServerPlayerConnection> seenBy, int range, int entityId) {
        this.serverEntity = serverEntity;
        this.seenBy = seenBy;
        this.entityId = entityId;
        this.range = range;
    }

    public void broadcast(Packet<?> packet) {
        for (ServerPlayerConnection serverplayerconnection : this.seenBy) {
            if (serverplayerconnection == null) continue;
            serverplayerconnection.send(packet);
        }
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    public boolean equals(Object object) {
        if (!(object instanceof AbstractFakeTrackedEntity)) return false;
        AbstractFakeTrackedEntity abstractFakeTrackedEntity = (AbstractFakeTrackedEntity)object;
        if (abstractFakeTrackedEntity.entityId != this.entityId) return false;
        return true;
    }

    public int hashCode() {
        return this.entityId;
    }

    public void broadcastAndSend(Packet<?> packet) {
        this.broadcast(packet);
    }

    public void broadcastRemoved() {
        for (ServerPlayerConnection serverplayerconnection : this.seenBy) {
            if (serverplayerconnection == null) continue;
            this.serverEntity.removePairing(serverplayerconnection.getPlayer());
        }
    }

    public void removePlayer(ServerPlayer player) {
        if (this.seenBy.remove(player.connection)) {
            this.serverEntity.removePairing(player);
        }
    }

    public void updatePlayer(ServerPlayer player) {
        boolean flag;
        double vec3d_dx = player.getX() - this.x();
        double vec3d_dz = player.getZ() - this.z();
        int i = PlatformHooks.get().getSendViewDistance(player);
        double d1 = vec3d_dx * vec3d_dx + vec3d_dz * vec3d_dz;
        double d0 = Math.min(this.getEffectiveRange(), i * 16);
        double d2 = d0 * d0;
        boolean bl = flag = d1 <= d2;
        if (flag) {
            if (this.seenBy.add(player.connection)) {
                this.serverEntity.addPairing(player);
            }
        } else if (this.seenBy.remove(player.connection)) {
            this.serverEntity.removePairing(player);
        }
    }

    protected int scaledRange(int initialDistance) {
        return MinecraftServer.getServer().getScaledTrackingDistance(initialDistance);
    }

    protected int getEffectiveRange() {
        return this.scaledRange(this.range);
    }

    public void updatePlayers(List<ServerPlayer> players) {
        for (ServerPlayer entityplayer : players) {
            this.updatePlayer(entityplayer);
        }
    }

    protected abstract double x();

    protected abstract double z();

    protected abstract long coordinateKey();
}

