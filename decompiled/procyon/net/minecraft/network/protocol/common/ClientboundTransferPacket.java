// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.common;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

record ClientboundTransferPacket(String host, int port) implements Packet<ClientCommonPacketListener> {
    public static final StreamCodec<FriendlyByteBuf, ClientboundTransferPacket> STREAM_CODEC;
    
    private ClientboundTransferPacket(final FriendlyByteBuf buffer) {
        this(buffer.readUtf(), buffer.readVarInt());
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeUtf(this.host);
        buffer.writeVarInt(this.port);
    }
    
    @Override
    public PacketType<ClientboundTransferPacket> type() {
        return CommonPacketTypes.CLIENTBOUND_TRANSFER;
    }
    
    @Override
    public void handle(final ClientCommonPacketListener handler) {
        handler.handleTransfer(this);
    }
    
    static {
        STREAM_CODEC = Packet.codec(ClientboundTransferPacket::write, ClientboundTransferPacket::new);
    }
}
