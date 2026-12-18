// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ServerboundConfigurationAcknowledgedPacket implements Packet<ServerGamePacketListener>
{
    public static final ServerboundConfigurationAcknowledgedPacket INSTANCE;
    public static final StreamCodec<ByteBuf, ServerboundConfigurationAcknowledgedPacket> STREAM_CODEC;
    
    private ServerboundConfigurationAcknowledgedPacket() {
    }
    
    @Override
    public PacketType<ServerboundConfigurationAcknowledgedPacket> type() {
        return GamePacketTypes.SERVERBOUND_CONFIGURATION_ACKNOWLEDGED;
    }
    
    @Override
    public void handle(final ServerGamePacketListener handler) {
        handler.handleConfigurationAcknowledged(this);
    }
    
    @Override
    public boolean isTerminal() {
        return true;
    }
    
    static {
        INSTANCE = new ServerboundConfigurationAcknowledgedPacket();
        STREAM_CODEC = StreamCodec.unit(ServerboundConfigurationAcknowledgedPacket.INSTANCE);
    }
}
