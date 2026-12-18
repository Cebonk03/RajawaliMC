// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

record ClientboundBlockChangedAckPacket(int sequence) implements Packet<ClientGamePacketListener> {
    public static final StreamCodec<FriendlyByteBuf, ClientboundBlockChangedAckPacket> STREAM_CODEC;
    
    private ClientboundBlockChangedAckPacket(final FriendlyByteBuf buffer) {
        this(buffer.readVarInt());
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.sequence);
    }
    
    @Override
    public PacketType<ClientboundBlockChangedAckPacket> type() {
        return GamePacketTypes.CLIENTBOUND_BLOCK_CHANGED_ACK;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleBlockChangedAck(this);
    }
    
    static {
        STREAM_CODEC = Packet.codec(ClientboundBlockChangedAckPacket::write, ClientboundBlockChangedAckPacket::new);
    }
}
