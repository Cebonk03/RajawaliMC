// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.status;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ServerboundStatusRequestPacket implements Packet<ServerStatusPacketListener>
{
    public static final ServerboundStatusRequestPacket INSTANCE;
    public static final StreamCodec<ByteBuf, ServerboundStatusRequestPacket> STREAM_CODEC;
    
    private ServerboundStatusRequestPacket() {
    }
    
    @Override
    public PacketType<ServerboundStatusRequestPacket> type() {
        return StatusPacketTypes.SERVERBOUND_STATUS_REQUEST;
    }
    
    @Override
    public void handle(final ServerStatusPacketListener handler) {
        handler.handleStatusRequest(this);
    }
    
    static {
        INSTANCE = new ServerboundStatusRequestPacket();
        STREAM_CODEC = StreamCodec.unit(ServerboundStatusRequestPacket.INSTANCE);
    }
}
