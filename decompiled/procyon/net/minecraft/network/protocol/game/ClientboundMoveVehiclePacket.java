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
import net.minecraft.world.phys.Vec3;
import net.minecraft.network.protocol.Packet;

record ClientboundMoveVehiclePacket(Vec3 position, float yRot, float xRot) implements Packet<ClientGamePacketListener> {
    public static final StreamCodec<FriendlyByteBuf, ClientboundMoveVehiclePacket> STREAM_CODEC;
    
    public static ClientboundMoveVehiclePacket fromEntity(final Entity entity) {
        return new ClientboundMoveVehiclePacket(entity.position(), entity.getYRot(), entity.getXRot());
    }
    
    @Override
    public PacketType<ClientboundMoveVehiclePacket> type() {
        return GamePacketTypes.CLIENTBOUND_MOVE_VEHICLE;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleMoveVehicle(this);
    }
    
    static {
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super FriendlyByteBuf, Vec3>)Vec3.STREAM_CODEC, ClientboundMoveVehiclePacket::position, (StreamCodec<? super FriendlyByteBuf, Float>)ByteBufCodecs.FLOAT, ClientboundMoveVehiclePacket::yRot, (StreamCodec<? super FriendlyByteBuf, Float>)ByteBufCodecs.FLOAT, ClientboundMoveVehiclePacket::xRot, ClientboundMoveVehiclePacket::new);
    }
}
