// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.configuration;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

record ServerboundAcceptCodeOfConductPacket() implements Packet<ServerConfigurationPacketListener> {
    public static final ServerboundAcceptCodeOfConductPacket INSTANCE;
    public static final StreamCodec<ByteBuf, ServerboundAcceptCodeOfConductPacket> STREAM_CODEC;
    
    @Override
    public PacketType<ServerboundAcceptCodeOfConductPacket> type() {
        return ConfigurationPacketTypes.SERVERBOUND_ACCEPT_CODE_OF_CONDUCT;
    }
    
    @Override
    public void handle(final ServerConfigurationPacketListener handler) {
        handler.handleAcceptCodeOfConduct(this);
    }
    
    static {
        INSTANCE = new ServerboundAcceptCodeOfConductPacket();
        STREAM_CODEC = StreamCodec.unit(ServerboundAcceptCodeOfConductPacket.INSTANCE);
    }
}
