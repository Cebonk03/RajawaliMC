// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.login;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ClientboundLoginCompressionPacket implements Packet<ClientLoginPacketListener>
{
    public static final StreamCodec<FriendlyByteBuf, ClientboundLoginCompressionPacket> STREAM_CODEC;
    private final int compressionThreshold;
    
    public ClientboundLoginCompressionPacket(final int compressionThreshold) {
        this.compressionThreshold = compressionThreshold;
    }
    
    private ClientboundLoginCompressionPacket(final FriendlyByteBuf buffer) {
        this.compressionThreshold = buffer.readVarInt();
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.compressionThreshold);
    }
    
    @Override
    public PacketType<ClientboundLoginCompressionPacket> type() {
        return LoginPacketTypes.CLIENTBOUND_LOGIN_COMPRESSION;
    }
    
    @Override
    public void handle(final ClientLoginPacketListener handler) {
        handler.handleCompression(this);
    }
    
    public int getCompressionThreshold() {
        return this.compressionThreshold;
    }
    
    static {
        STREAM_CODEC = Packet.codec(ClientboundLoginCompressionPacket::write, ClientboundLoginCompressionPacket::new);
    }
}
