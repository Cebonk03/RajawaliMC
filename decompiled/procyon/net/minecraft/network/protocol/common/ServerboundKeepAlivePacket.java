// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.common;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ServerboundKeepAlivePacket implements Packet<ServerCommonPacketListener>
{
    public static final StreamCodec<FriendlyByteBuf, ServerboundKeepAlivePacket> STREAM_CODEC;
    private final long id;
    
    public ServerboundKeepAlivePacket(final long id) {
        this.id = id;
    }
    
    private ServerboundKeepAlivePacket(final FriendlyByteBuf buffer) {
        this.id = buffer.readLong();
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeLong(this.id);
    }
    
    @Override
    public PacketType<ServerboundKeepAlivePacket> type() {
        return CommonPacketTypes.SERVERBOUND_KEEP_ALIVE;
    }
    
    @Override
    public void handle(final ServerCommonPacketListener handler) {
        handler.handleKeepAlive(this);
    }
    
    public long getId() {
        return this.id;
    }
    
    static {
        STREAM_CODEC = Packet.codec(ServerboundKeepAlivePacket::write, ServerboundKeepAlivePacket::new);
    }
}
