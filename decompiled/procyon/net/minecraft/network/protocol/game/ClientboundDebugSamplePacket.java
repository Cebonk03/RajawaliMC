// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.debugchart.RemoteDebugSampleType;
import net.minecraft.network.protocol.Packet;

record ClientboundDebugSamplePacket(long[] sample, RemoteDebugSampleType debugSampleType) implements Packet<ClientGamePacketListener> {
    public static final StreamCodec<FriendlyByteBuf, ClientboundDebugSamplePacket> STREAM_CODEC;
    
    private ClientboundDebugSamplePacket(final FriendlyByteBuf buffer) {
        this(buffer.readLongArray(), buffer.readEnum(RemoteDebugSampleType.class));
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeLongArray(this.sample);
        buffer.writeEnum(this.debugSampleType);
    }
    
    @Override
    public PacketType<ClientboundDebugSamplePacket> type() {
        return GamePacketTypes.CLIENTBOUND_DEBUG_SAMPLE;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleDebugSample(this);
    }
    
    static {
        STREAM_CODEC = Packet.codec(ClientboundDebugSamplePacket::write, ClientboundDebugSamplePacket::new);
    }
}
