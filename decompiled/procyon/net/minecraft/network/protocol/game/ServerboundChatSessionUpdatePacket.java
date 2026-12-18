// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.chat.RemoteChatSession;
import net.minecraft.network.protocol.Packet;

record ServerboundChatSessionUpdatePacket(RemoteChatSession.Data chatSession) implements Packet<ServerGamePacketListener> {
    public static final StreamCodec<FriendlyByteBuf, ServerboundChatSessionUpdatePacket> STREAM_CODEC;
    
    private ServerboundChatSessionUpdatePacket(final FriendlyByteBuf buffer) {
        this(RemoteChatSession.Data.read(buffer));
    }
    
    private void write(final FriendlyByteBuf buffer) {
        RemoteChatSession.Data.write(buffer, this.chatSession);
    }
    
    @Override
    public PacketType<ServerboundChatSessionUpdatePacket> type() {
        return GamePacketTypes.SERVERBOUND_CHAT_SESSION_UPDATE;
    }
    
    @Override
    public void handle(final ServerGamePacketListener handler) {
        handler.handleChatSessionUpdate(this);
    }
    
    static {
        STREAM_CODEC = Packet.codec(ServerboundChatSessionUpdatePacket::write, ServerboundChatSessionUpdatePacket::new);
    }
}
