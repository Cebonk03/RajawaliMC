// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.Relative;
import java.util.Set;
import net.minecraft.world.entity.PositionMoveRotation;
import net.minecraft.network.protocol.Packet;

record ClientboundTeleportEntityPacket(int id, PositionMoveRotation change, Set<Relative> relatives, boolean onGround) implements Packet<ClientGamePacketListener> {
    public static final StreamCodec<FriendlyByteBuf, ClientboundTeleportEntityPacket> STREAM_CODEC;
    
    public static ClientboundTeleportEntityPacket teleport(final int id, final PositionMoveRotation change, final Set<Relative> relatives, final boolean onGround) {
        return new ClientboundTeleportEntityPacket(id, change, relatives, onGround);
    }
    
    @Override
    public PacketType<ClientboundTeleportEntityPacket> type() {
        return GamePacketTypes.CLIENTBOUND_TELEPORT_ENTITY;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleTeleportEntity(this);
    }
    
    static {
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super FriendlyByteBuf, Integer>)ByteBufCodecs.VAR_INT, ClientboundTeleportEntityPacket::id, (StreamCodec<? super FriendlyByteBuf, PositionMoveRotation>)PositionMoveRotation.STREAM_CODEC, ClientboundTeleportEntityPacket::change, (StreamCodec<? super FriendlyByteBuf, Set<Relative>>)Relative.SET_STREAM_CODEC, ClientboundTeleportEntityPacket::relatives, (StreamCodec<? super FriendlyByteBuf, Boolean>)ByteBufCodecs.BOOL, ClientboundTeleportEntityPacket::onGround, ClientboundTeleportEntityPacket::new);
    }
}
