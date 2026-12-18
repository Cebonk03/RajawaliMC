// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.entity.Entity;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.PositionMoveRotation;
import net.minecraft.network.protocol.Packet;

record ClientboundEntityPositionSyncPacket(int id, PositionMoveRotation values, boolean onGround) implements Packet<ClientGamePacketListener> {
    public static final StreamCodec<FriendlyByteBuf, ClientboundEntityPositionSyncPacket> STREAM_CODEC;
    
    public static ClientboundEntityPositionSyncPacket of(final Entity entity) {
        return new ClientboundEntityPositionSyncPacket(entity.getId(), new PositionMoveRotation(entity.trackingPosition(), entity.getDeltaMovement(), entity.getYRot(), entity.getXRot()), entity.onGround());
    }
    
    @Override
    public PacketType<ClientboundEntityPositionSyncPacket> type() {
        return GamePacketTypes.CLIENTBOUND_ENTITY_POSITION_SYNC;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleEntityPositionSync(this);
    }
    
    static {
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super FriendlyByteBuf, Integer>)ByteBufCodecs.VAR_INT, ClientboundEntityPositionSyncPacket::id, (StreamCodec<? super FriendlyByteBuf, PositionMoveRotation>)PositionMoveRotation.STREAM_CODEC, ClientboundEntityPositionSyncPacket::values, (StreamCodec<? super FriendlyByteBuf, Boolean>)ByteBufCodecs.BOOL, ClientboundEntityPositionSyncPacket::onGround, ClientboundEntityPositionSyncPacket::new);
    }
}
