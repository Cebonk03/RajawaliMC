// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.configuration;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ServerboundFinishConfigurationPacket implements Packet<ServerConfigurationPacketListener>
{
    public static final ServerboundFinishConfigurationPacket INSTANCE;
    public static final StreamCodec<ByteBuf, ServerboundFinishConfigurationPacket> STREAM_CODEC;
    
    private ServerboundFinishConfigurationPacket() {
    }
    
    @Override
    public PacketType<ServerboundFinishConfigurationPacket> type() {
        return ConfigurationPacketTypes.SERVERBOUND_FINISH_CONFIGURATION;
    }
    
    @Override
    public void handle(final ServerConfigurationPacketListener handler) {
        handler.handleConfigurationFinished(this);
    }
    
    @Override
    public boolean isTerminal() {
        return true;
    }
    
    static {
        INSTANCE = new ServerboundFinishConfigurationPacket();
        STREAM_CODEC = StreamCodec.unit(ServerboundFinishConfigurationPacket.INSTANCE);
    }
}
