// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.common;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ClientboundKeepAlivePacket implements Packet<ClientCommonPacketListener>
{
    public static final StreamCodec<FriendlyByteBuf, ClientboundKeepAlivePacket> STREAM_CODEC;
    private final long id;
    
    public ClientboundKeepAlivePacket(final long id) {
        this.id = id;
    }
    
    private ClientboundKeepAlivePacket(final FriendlyByteBuf buffer) {
        this.id = buffer.readLong();
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeLong(this.id);
    }
    
    @Override
    public PacketType<ClientboundKeepAlivePacket> type() {
        return CommonPacketTypes.CLIENTBOUND_KEEP_ALIVE;
    }
    
    @Override
    public void handle(final ClientCommonPacketListener handler) {
        handler.handleKeepAlive(this);
    }
    
    public long getId() {
        return this.id;
    }
    
    static {
        STREAM_CODEC = Packet.codec(ClientboundKeepAlivePacket::write, ClientboundKeepAlivePacket::new);
    }
}
