// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

record ServerboundChatAckPacket(int offset) implements Packet<ServerGamePacketListener> {
    public static final StreamCodec<FriendlyByteBuf, ServerboundChatAckPacket> STREAM_CODEC;
    
    private ServerboundChatAckPacket(final FriendlyByteBuf buffer) {
        this(buffer.readVarInt());
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.offset);
    }
    
    @Override
    public PacketType<ServerboundChatAckPacket> type() {
        return GamePacketTypes.SERVERBOUND_CHAT_ACK;
    }
    
    @Override
    public void handle(final ServerGamePacketListener handler) {
        handler.handleChatAck(this);
    }
    
    static {
        STREAM_CODEC = Packet.codec(ServerboundChatAckPacket::write, ServerboundChatAckPacket::new);
    }
}
