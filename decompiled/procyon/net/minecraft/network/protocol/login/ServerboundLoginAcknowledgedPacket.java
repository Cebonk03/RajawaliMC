// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.login;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ServerboundLoginAcknowledgedPacket implements Packet<ServerLoginPacketListener>
{
    public static final ServerboundLoginAcknowledgedPacket INSTANCE;
    public static final StreamCodec<ByteBuf, ServerboundLoginAcknowledgedPacket> STREAM_CODEC;
    
    private ServerboundLoginAcknowledgedPacket() {
    }
    
    @Override
    public PacketType<ServerboundLoginAcknowledgedPacket> type() {
        return LoginPacketTypes.SERVERBOUND_LOGIN_ACKNOWLEDGED;
    }
    
    @Override
    public void handle(final ServerLoginPacketListener handler) {
        handler.handleLoginAcknowledgement(this);
    }
    
    @Override
    public boolean isTerminal() {
        return true;
    }
    
    static {
        INSTANCE = new ServerboundLoginAcknowledgedPacket();
        STREAM_CODEC = StreamCodec.unit(ServerboundLoginAcknowledgedPacket.INSTANCE);
    }
}
