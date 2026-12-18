// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

record ServerboundClientTickEndPacket() implements Packet<ServerGamePacketListener> {
    public static final ServerboundClientTickEndPacket INSTANCE;
    public static final StreamCodec<ByteBuf, ServerboundClientTickEndPacket> STREAM_CODEC;
    
    @Override
    public PacketType<ServerboundClientTickEndPacket> type() {
        return GamePacketTypes.SERVERBOUND_CLIENT_TICK_END;
    }
    
    @Override
    public void handle(final ServerGamePacketListener handler) {
        handler.handleClientTickEnd(this);
    }
    
    static {
        INSTANCE = new ServerboundClientTickEndPacket();
        STREAM_CODEC = StreamCodec.unit(ServerboundClientTickEndPacket.INSTANCE);
    }
}
