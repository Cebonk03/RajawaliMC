// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ClientboundStartConfigurationPacket implements Packet<ClientGamePacketListener>
{
    public static final ClientboundStartConfigurationPacket INSTANCE;
    public static final StreamCodec<ByteBuf, ClientboundStartConfigurationPacket> STREAM_CODEC;
    
    private ClientboundStartConfigurationPacket() {
    }
    
    @Override
    public PacketType<ClientboundStartConfigurationPacket> type() {
        return GamePacketTypes.CLIENTBOUND_START_CONFIGURATION;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleConfigurationStart(this);
    }
    
    @Override
    public boolean isTerminal() {
        return true;
    }
    
    static {
        INSTANCE = new ClientboundStartConfigurationPacket();
        STREAM_CODEC = StreamCodec.unit(ClientboundStartConfigurationPacket.INSTANCE);
    }
}
