// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.common;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ServerboundPongPacket implements Packet<ServerCommonPacketListener>
{
    public static final StreamCodec<FriendlyByteBuf, ServerboundPongPacket> STREAM_CODEC;
    private final int id;
    
    public ServerboundPongPacket(final int id) {
        this.id = id;
    }
    
    private ServerboundPongPacket(final FriendlyByteBuf buffer) {
        this.id = buffer.readInt();
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeInt(this.id);
    }
    
    @Override
    public PacketType<ServerboundPongPacket> type() {
        return CommonPacketTypes.SERVERBOUND_PONG;
    }
    
    @Override
    public void handle(final ServerCommonPacketListener handler) {
        handler.handlePong(this);
    }
    
    public int getId() {
        return this.id;
    }
    
    static {
        STREAM_CODEC = Packet.codec(ServerboundPongPacket::write, ServerboundPongPacket::new);
    }
}
