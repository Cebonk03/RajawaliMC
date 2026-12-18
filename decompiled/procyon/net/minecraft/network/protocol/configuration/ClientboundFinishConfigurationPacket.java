// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.configuration;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ClientboundFinishConfigurationPacket implements Packet<ClientConfigurationPacketListener>
{
    public static final ClientboundFinishConfigurationPacket INSTANCE;
    public static final StreamCodec<ByteBuf, ClientboundFinishConfigurationPacket> STREAM_CODEC;
    
    private ClientboundFinishConfigurationPacket() {
    }
    
    @Override
    public PacketType<ClientboundFinishConfigurationPacket> type() {
        return ConfigurationPacketTypes.CLIENTBOUND_FINISH_CONFIGURATION;
    }
    
    @Override
    public void handle(final ClientConfigurationPacketListener handler) {
        handler.handleConfigurationFinished(this);
    }
    
    @Override
    public boolean isTerminal() {
        return true;
    }
    
    static {
        INSTANCE = new ClientboundFinishConfigurationPacket();
        STREAM_CODEC = StreamCodec.unit(ClientboundFinishConfigurationPacket.INSTANCE);
    }
}
