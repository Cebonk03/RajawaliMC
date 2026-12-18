// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.util.ByIdMap;
import net.minecraft.world.waypoints.WaypointManager;
import io.netty.buffer.ByteBuf;
import java.util.function.IntFunction;
import java.util.function.BiConsumer;
import net.minecraft.network.PacketListener;
import net.minecraft.world.waypoints.TrackedWaypointManager;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.waypoints.Waypoint;
import java.util.UUID;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.waypoints.TrackedWaypoint;
import net.minecraft.network.protocol.Packet;

record ClientboundTrackedWaypointPacket(Operation operation, TrackedWaypoint waypoint) implements Packet<ClientGamePacketListener> {
    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundTrackedWaypointPacket> STREAM_CODEC;
    
    public static ClientboundTrackedWaypointPacket removeWaypoint(final UUID uuid) {
        return new ClientboundTrackedWaypointPacket(Operation.UNTRACK, TrackedWaypoint.empty(uuid));
    }
    
    public static ClientboundTrackedWaypointPacket addWaypointPosition(final UUID uuid, final Waypoint.Icon icon, final Vec3i position) {
        return new ClientboundTrackedWaypointPacket(Operation.TRACK, TrackedWaypoint.setPosition(uuid, icon, position));
    }
    
    public static ClientboundTrackedWaypointPacket updateWaypointPosition(final UUID uuid, final Waypoint.Icon icon, final Vec3i position) {
        return new ClientboundTrackedWaypointPacket(Operation.UPDATE, TrackedWaypoint.setPosition(uuid, icon, position));
    }
    
    public static ClientboundTrackedWaypointPacket addWaypointChunk(final UUID uuid, final Waypoint.Icon icon, final ChunkPos chunkPos) {
        return new ClientboundTrackedWaypointPacket(Operation.TRACK, TrackedWaypoint.setChunk(uuid, icon, chunkPos));
    }
    
    public static ClientboundTrackedWaypointPacket updateWaypointChunk(final UUID uuid, final Waypoint.Icon icon, final ChunkPos chunkPos) {
        return new ClientboundTrackedWaypointPacket(Operation.UPDATE, TrackedWaypoint.setChunk(uuid, icon, chunkPos));
    }
    
    public static ClientboundTrackedWaypointPacket addWaypointAzimuth(final UUID uuid, final Waypoint.Icon icon, final float angle) {
        return new ClientboundTrackedWaypointPacket(Operation.TRACK, TrackedWaypoint.setAzimuth(uuid, icon, angle));
    }
    
    public static ClientboundTrackedWaypointPacket updateWaypointAzimuth(final UUID uuid, final Waypoint.Icon icon, final float angle) {
        return new ClientboundTrackedWaypointPacket(Operation.UPDATE, TrackedWaypoint.setAzimuth(uuid, icon, angle));
    }
    
    @Override
    public PacketType<ClientboundTrackedWaypointPacket> type() {
        return GamePacketTypes.CLIENTBOUND_WAYPOINT;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleWaypoint(this);
    }
    
    public void apply(final TrackedWaypointManager waypointManager) {
        this.operation.action.accept(waypointManager, this.waypoint);
    }
    
    static {
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, Operation>)Operation.STREAM_CODEC, ClientboundTrackedWaypointPacket::operation, (StreamCodec<? super RegistryFriendlyByteBuf, TrackedWaypoint>)TrackedWaypoint.STREAM_CODEC, ClientboundTrackedWaypointPacket::waypoint, ClientboundTrackedWaypointPacket::new);
    }
    
    enum Operation
    {
        TRACK(WaypointManager::trackWaypoint), 
        UNTRACK(WaypointManager::untrackWaypoint), 
        UPDATE(WaypointManager::updateWaypoint);
        
        final BiConsumer<TrackedWaypointManager, TrackedWaypoint> action;
        public static final IntFunction<Operation> BY_ID;
        public static final StreamCodec<ByteBuf, Operation> STREAM_CODEC;
        
        private Operation(final BiConsumer<TrackedWaypointManager, TrackedWaypoint> action) {
            this.action = action;
        }
        
        static {
            BY_ID = ByIdMap.continuous(Enum::ordinal, values(), ByIdMap.OutOfBoundsStrategy.WRAP);
            STREAM_CODEC = ByteBufCodecs.idMapper(Operation.BY_ID, Enum::ordinal);
        }
    }
}
