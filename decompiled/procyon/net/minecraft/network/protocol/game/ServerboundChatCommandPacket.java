// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

record ServerboundChatCommandPacket(String command) implements Packet<ServerGamePacketListener> {
    public static final Integer MAX_CHAT_PACKET_INPUT_SIZE;
    public static final StreamCodec<FriendlyByteBuf, ServerboundChatCommandPacket> STREAM_CODEC;
    
    private ServerboundChatCommandPacket(final FriendlyByteBuf buffer) {
        this(buffer.readUtf(ServerboundChatCommandPacket.MAX_CHAT_PACKET_INPUT_SIZE));
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeUtf(this.command);
    }
    
    @Override
    public PacketType<ServerboundChatCommandPacket> type() {
        return GamePacketTypes.SERVERBOUND_CHAT_COMMAND;
    }
    
    @Override
    public void handle(final ServerGamePacketListener handler) {
        handler.handleChatCommand(this);
    }
    
    static {
        MAX_CHAT_PACKET_INPUT_SIZE = Integer.getInteger("paper.maxChatCommandInputSize", 256);
        STREAM_CODEC = Packet.codec(ServerboundChatCommandPacket::write, ServerboundChatCommandPacket::new);
    }
}
