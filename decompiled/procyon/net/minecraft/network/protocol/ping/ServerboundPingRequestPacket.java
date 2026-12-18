// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.ping;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ServerboundPingRequestPacket implements Packet<ServerPingPacketListener>
{
    public static final StreamCodec<ByteBuf, ServerboundPingRequestPacket> STREAM_CODEC;
    private final long time;
    
    public ServerboundPingRequestPacket(final long time) {
        this.time = time;
    }
    
    private ServerboundPingRequestPacket(final ByteBuf buffer) {
        this.time = buffer.readLong();
    }
    
    private void write(final ByteBuf buffer) {
        buffer.writeLong(this.time);
    }
    
    @Override
    public PacketType<ServerboundPingRequestPacket> type() {
        return PingPacketTypes.SERVERBOUND_PING_REQUEST;
    }
    
    @Override
    public void handle(final ServerPingPacketListener handler) {
        handler.handlePingRequest(this);
    }
    
    public long getTime() {
        return this.time;
    }
    
    static {
        STREAM_CODEC = Packet.codec(ServerboundPingRequestPacket::write, ServerboundPingRequestPacket::new);
    }
}
