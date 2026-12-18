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

record ServerboundMoveVehiclePacket(Vec3 position, float yRot, float xRot, boolean onGround) implements Packet<ServerGamePacketListener> {
    public static final StreamCodec<FriendlyByteBuf, ServerboundMoveVehiclePacket> STREAM_CODEC;
    
    public static ServerboundMoveVehiclePacket fromEntity(final Entity entity) {
        return entity.isInterpolating() ? new ServerboundMoveVehiclePacket(entity.getInterpolation().position(), entity.getInterpolation().yRot(), entity.getInterpolation().xRot(), entity.onGround()) : new ServerboundMoveVehiclePacket(entity.position(), entity.getYRot(), entity.getXRot(), entity.onGround());
    }
    
    @Override
    public PacketType<ServerboundMoveVehiclePacket> type() {
        return GamePacketTypes.SERVERBOUND_MOVE_VEHICLE;
    }
    
    @Override
    public void handle(final ServerGamePacketListener handler) {
        handler.handleMoveVehicle(this);
    }
    
    static {
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super FriendlyByteBuf, Vec3>)Vec3.STREAM_CODEC, ServerboundMoveVehiclePacket::position, (StreamCodec<? super FriendlyByteBuf, Float>)ByteBufCodecs.FLOAT, ServerboundMoveVehiclePacket::yRot, (StreamCodec<? super FriendlyByteBuf, Float>)ByteBufCodecs.FLOAT, ServerboundMoveVehiclePacket::xRot, (StreamCodec<? super FriendlyByteBuf, Boolean>)ByteBufCodecs.BOOL, ServerboundMoveVehiclePacket::onGround, ServerboundMoveVehiclePacket::new);
    }
}
