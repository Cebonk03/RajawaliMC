// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.ping;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

record ClientboundPongResponsePacket(long time) implements Packet<ClientPongPacketListener> {
    public static final StreamCodec<FriendlyByteBuf, ClientboundPongResponsePacket> STREAM_CODEC;
    
    private ClientboundPongResponsePacket(final FriendlyByteBuf buffer) {
        this(buffer.readLong());
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeLong(this.time);
    }
    
    @Override
    public PacketType<ClientboundPongResponsePacket> type() {
        return PingPacketTypes.CLIENTBOUND_PONG_RESPONSE;
    }
    
    @Override
    public void handle(final ClientPongPacketListener handler) {
        handler.handlePongResponse(this);
    }
    
    static {
        STREAM_CODEC = Packet.codec(ClientboundPongResponsePacket::write, ClientboundPongResponsePacket::new);
    }
}
