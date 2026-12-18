// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.chat.MessageSignature;
import net.minecraft.network.protocol.Packet;

record ClientboundDeleteChatPacket(MessageSignature.Packed messageSignature) implements Packet<ClientGamePacketListener> {
    public static final StreamCodec<FriendlyByteBuf, ClientboundDeleteChatPacket> STREAM_CODEC;
    
    private ClientboundDeleteChatPacket(final FriendlyByteBuf buffer) {
        this(MessageSignature.Packed.read(buffer));
    }
    
    private void write(final FriendlyByteBuf buffer) {
        MessageSignature.Packed.write(buffer, this.messageSignature);
    }
    
    @Override
    public PacketType<ClientboundDeleteChatPacket> type() {
        return GamePacketTypes.CLIENTBOUND_DELETE_CHAT;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleDeleteChat(this);
    }
    
    static {
        STREAM_CODEC = Packet.codec(ClientboundDeleteChatPacket::write, ClientboundDeleteChatPacket::new);
    }
}
