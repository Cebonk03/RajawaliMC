// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.waypoints;

import net.minecraft.core.Vec3i;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundTrackedWaypointPacket;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.Mth;
import ca.spottedleaf.moonrise.patches.chunk_system.player.RegionizedPlayerChunkLoader;
import ca.spottedleaf.moonrise.common.util.CoordinateUtils;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.entity.ai.attributes.Attributes;
import org.bukkit.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import java.util.Optional;
import net.minecraft.server.level.ServerPlayer;

public interface WaypointTransmitter extends Waypoint
{
    public static final int REALLY_FAR_DISTANCE = 332;
    
    boolean isTransmittingWaypoint();
    
    Optional<Connection> makeWaypointConnectionWith(final ServerPlayer p0);
    
    Icon waypointIcon();
    
    default boolean doesSourceIgnoreReceiver(final LivingEntity entity, final ServerPlayer player) {
        if (!player.getBukkitEntity().canSee(entity.getBukkitEntity())) {
            return true;
        }
        if (player.isSpectator()) {
            return false;
        }
        if (!entity.isSpectator() && !entity.hasIndirectPassenger(player)) {
            final double min = Math.min(entity.getAttributeValue(Attributes.WAYPOINT_TRANSMIT_RANGE), player.getAttributeValue(Attributes.WAYPOINT_RECEIVE_RANGE));
            return entity.distanceTo(player) >= min;
        }
        return true;
    }
    
    default boolean isChunkVisible(final ChunkPos pos, final ServerPlayer player) {
        final RegionizedPlayerChunkLoader.PlayerChunkLoaderData playerChunkLoader = player.moonrise$getChunkLoader();
        return playerChunkLoader != null && playerChunkLoader.getSentChunksRaw().contains(CoordinateUtils.getChunkKey(pos));
    }
    
    default boolean isReallyFar(final LivingEntity entity, final ServerPlayer player) {
        return entity.distanceTo(player) > 332.0f;
    }
    
    public interface BlockConnection extends Connection
    {
        int distanceManhattan();
        
        default boolean isBroken() {
            return this.distanceManhattan() > 1;
        }
    }
    
    public interface ChunkConnection extends Connection
    {
        int distanceChessboard();
        
        default boolean isBroken() {
            return this.distanceChessboard() > 1;
        }
    }
    
    public static class EntityAzimuthConnection implements Connection
    {
        private final LivingEntity source;
        private final Icon icon;
        private final ServerPlayer receiver;
        private float lastAngle;
        
        public EntityAzimuthConnection(final LivingEntity source, final Icon icon, final ServerPlayer receiver) {
            this.source = source;
            this.icon = icon;
            this.receiver = receiver;
            final Vec3 vec3 = receiver.position().subtract(source.position()).rotateClockwise90();
            this.lastAngle = (float)Mth.atan2(vec3.z(), vec3.x());
        }
        
        @Override
        public boolean isBroken() {
            return WaypointTransmitter.doesSourceIgnoreReceiver(this.source, this.receiver) || WaypointTransmitter.isChunkVisible(this.source.chunkPosition(), this.receiver) || !WaypointTransmitter.isReallyFar(this.source, this.receiver);
        }
        
        @Override
        public void connect() {
            this.receiver.connection.send(ClientboundTrackedWaypointPacket.addWaypointAzimuth(this.source.getUUID(), this.icon, this.lastAngle));
        }
        
        @Override
        public void disconnect() {
            this.receiver.connection.send(ClientboundTrackedWaypointPacket.removeWaypoint(this.source.getUUID()));
        }
        
        @Override
        public void update() {
            final Vec3 vec3 = this.receiver.position().subtract(this.source.position()).rotateClockwise90();
            final float f = (float)Mth.atan2(vec3.z(), vec3.x());
            if (Mth.abs(f - this.lastAngle) > 0.008726646f) {
                this.receiver.connection.send(ClientboundTrackedWaypointPacket.updateWaypointAzimuth(this.source.getUUID(), this.icon, f));
                this.lastAngle = f;
            }
        }
    }
    
    public static class EntityBlockConnection implements BlockConnection
    {
        private final LivingEntity source;
        private final Icon icon;
        private final ServerPlayer receiver;
        private BlockPos lastPosition;
        
        public EntityBlockConnection(final LivingEntity source, final Icon icon, final ServerPlayer receiver) {
            this.source = source;
            this.receiver = receiver;
            this.icon = icon;
            this.lastPosition = source.blockPosition();
        }
        
        @Override
        public void connect() {
            this.receiver.connection.send(ClientboundTrackedWaypointPacket.addWaypointPosition(this.source.getUUID(), this.icon, this.lastPosition));
        }
        
        @Override
        public void disconnect() {
            this.receiver.connection.send(ClientboundTrackedWaypointPacket.removeWaypoint(this.source.getUUID()));
        }
        
        @Override
        public void update() {
            final BlockPos blockPos = this.source.blockPosition();
            if (blockPos.distManhattan(this.lastPosition) > 0) {
                this.receiver.connection.send(ClientboundTrackedWaypointPacket.updateWaypointPosition(this.source.getUUID(), this.icon, blockPos));
                this.lastPosition = blockPos;
            }
        }
        
        @Override
        public int distanceManhattan() {
            return this.lastPosition.distManhattan(this.source.blockPosition());
        }
        
        @Override
        public boolean isBroken() {
            return super.isBroken() || WaypointTransmitter.doesSourceIgnoreReceiver(this.source, this.receiver);
        }
    }
    
    public static class EntityChunkConnection implements ChunkConnection
    {
        private final LivingEntity source;
        private final Icon icon;
        private final ServerPlayer receiver;
        private ChunkPos lastPosition;
        
        public EntityChunkConnection(final LivingEntity source, final Icon icon, final ServerPlayer receiver) {
            this.source = source;
            this.icon = icon;
            this.receiver = receiver;
            this.lastPosition = source.chunkPosition();
        }
        
        @Override
        public int distanceChessboard() {
            return this.lastPosition.getChessboardDistance(this.source.chunkPosition());
        }
        
        @Override
        public void connect() {
            this.receiver.connection.send(ClientboundTrackedWaypointPacket.addWaypointChunk(this.source.getUUID(), this.icon, this.lastPosition));
        }
        
        @Override
        public void disconnect() {
            this.receiver.connection.send(ClientboundTrackedWaypointPacket.removeWaypoint(this.source.getUUID()));
        }
        
        @Override
        public void update() {
            final ChunkPos chunkPos = this.source.chunkPosition();
            if (chunkPos.getChessboardDistance(this.lastPosition) > 0) {
                this.receiver.connection.send(ClientboundTrackedWaypointPacket.updateWaypointChunk(this.source.getUUID(), this.icon, chunkPos));
                this.lastPosition = chunkPos;
            }
        }
        
        @Override
        public boolean isBroken() {
            return super.isBroken() || WaypointTransmitter.doesSourceIgnoreReceiver(this.source, this.receiver) || WaypointTransmitter.isChunkVisible(this.lastPosition, this.receiver);
        }
    }
    
    public interface Connection
    {
        void connect();
        
        void disconnect();
        
        void update();
        
        boolean isBroken();
    }
}
