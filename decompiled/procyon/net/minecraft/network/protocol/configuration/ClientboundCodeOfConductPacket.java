// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.configuration;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

record ClientboundCodeOfConductPacket(String codeOfConduct) implements Packet<ClientConfigurationPacketListener> {
    public static final StreamCodec<ByteBuf, ClientboundCodeOfConductPacket> STREAM_CODEC;
    
    @Override
    public PacketType<ClientboundCodeOfConductPacket> type() {
        return ConfigurationPacketTypes.CLIENTBOUND_CODE_OF_CONDUCT;
    }
    
    @Override
    public void handle(final ClientConfigurationPacketListener handler) {
        handler.handleCodeOfConduct(this);
    }
    
    static {
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super ByteBuf, String>)ByteBufCodecs.STRING_UTF8, ClientboundCodeOfConductPacket::codeOfConduct, ClientboundCodeOfConductPacket::new);
    }
}
