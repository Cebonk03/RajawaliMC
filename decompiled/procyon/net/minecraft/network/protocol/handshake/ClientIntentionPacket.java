// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.handshake;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

record ClientIntentionPacket(int protocolVersion, String hostName, int port, ClientIntent intention) implements Packet<ServerHandshakePacketListener> {
    public static final StreamCodec<FriendlyByteBuf, ClientIntentionPacket> STREAM_CODEC;
    private static final int MAX_HOST_LENGTH = 255;
    
    private ClientIntentionPacket(final FriendlyByteBuf buffer) {
        this(buffer.readVarInt(), buffer.readUtf(32767), buffer.readUnsignedShort(), ClientIntent.byId(buffer.readVarInt()));
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.protocolVersion);
        buffer.writeUtf(this.hostName);
        buffer.writeShort(this.port);
        buffer.writeVarInt(this.intention.id());
    }
    
    @Override
    public PacketType<ClientIntentionPacket> type() {
        return HandshakePacketTypes.CLIENT_INTENTION;
    }
    
    @Override
    public void handle(final ServerHandshakePacketListener handler) {
        handler.handleIntention(this);
    }
    
    @Override
    public boolean isTerminal() {
        return true;
    }
    
    static {
        STREAM_CODEC = Packet.codec(ClientIntentionPacket::write, ClientIntentionPacket::new);
    }
}
