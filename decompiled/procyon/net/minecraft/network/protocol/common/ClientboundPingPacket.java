// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.common;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ClientboundPingPacket implements Packet<ClientCommonPacketListener>
{
    public static final StreamCodec<FriendlyByteBuf, ClientboundPingPacket> STREAM_CODEC;
    private final int id;
    
    public ClientboundPingPacket(final int id) {
        this.id = id;
    }
    
    private ClientboundPingPacket(final FriendlyByteBuf buffer) {
        this.id = buffer.readInt();
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeInt(this.id);
    }
    
    @Override
    public PacketType<ClientboundPingPacket> type() {
        return CommonPacketTypes.CLIENTBOUND_PING;
    }
    
    @Override
    public void handle(final ClientCommonPacketListener handler) {
        handler.handlePing(this);
    }
    
    public int getId() {
        return this.id;
    }
    
    static {
        STREAM_CODEC = Packet.codec(ClientboundPingPacket::write, ClientboundPingPacket::new);
    }
}
