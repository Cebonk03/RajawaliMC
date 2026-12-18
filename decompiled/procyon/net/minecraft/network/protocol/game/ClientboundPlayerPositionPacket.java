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

record ClientboundPlayerPositionPacket(int id, PositionMoveRotation change, Set<Relative> relatives) implements Packet<ClientGamePacketListener> {
    public static final StreamCodec<FriendlyByteBuf, ClientboundPlayerPositionPacket> STREAM_CODEC;
    
    public static ClientboundPlayerPositionPacket of(final int id, final PositionMoveRotation positionMoveRotation, final Set<Relative> relativeArguments) {
        return new ClientboundPlayerPositionPacket(id, positionMoveRotation, relativeArguments);
    }
    
    @Override
    public PacketType<ClientboundPlayerPositionPacket> type() {
        return GamePacketTypes.CLIENTBOUND_PLAYER_POSITION;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleMovePlayer(this);
    }
    
    static {
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super FriendlyByteBuf, Integer>)ByteBufCodecs.VAR_INT, ClientboundPlayerPositionPacket::id, (StreamCodec<? super FriendlyByteBuf, PositionMoveRotation>)PositionMoveRotation.STREAM_CODEC, ClientboundPlayerPositionPacket::change, (StreamCodec<? super FriendlyByteBuf, Set<Relative>>)Relative.SET_STREAM_CODEC, ClientboundPlayerPositionPacket::relatives, ClientboundPlayerPositionPacket::new);
    }
}
