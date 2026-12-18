// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.configuration;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ClientboundResetChatPacket implements Packet<ClientConfigurationPacketListener>
{
    public static final ClientboundResetChatPacket INSTANCE;
    public static final StreamCodec<ByteBuf, ClientboundResetChatPacket> STREAM_CODEC;
    
    private ClientboundResetChatPacket() {
    }
    
    @Override
    public PacketType<ClientboundResetChatPacket> type() {
        return ConfigurationPacketTypes.CLIENTBOUND_RESET_CHAT;
    }
    
    @Override
    public void handle(final ClientConfigurationPacketListener handler) {
        handler.handleResetChat(this);
    }
    
    static {
        INSTANCE = new ClientboundResetChatPacket();
        STREAM_CODEC = StreamCodec.unit(ClientboundResetChatPacket.INSTANCE);
    }
}
