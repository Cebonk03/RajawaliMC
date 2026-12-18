// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ClientboundChunkBatchStartPacket implements Packet<ClientGamePacketListener>
{
    public static final ClientboundChunkBatchStartPacket INSTANCE;
    public static final StreamCodec<ByteBuf, ClientboundChunkBatchStartPacket> STREAM_CODEC;
    
    private ClientboundChunkBatchStartPacket() {
    }
    
    @Override
    public PacketType<ClientboundChunkBatchStartPacket> type() {
        return GamePacketTypes.CLIENTBOUND_CHUNK_BATCH_START;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleChunkBatchStart(this);
    }
    
    static {
        INSTANCE = new ClientboundChunkBatchStartPacket();
        STREAM_CODEC = StreamCodec.unit(ClientboundChunkBatchStartPacket.INSTANCE);
    }
}
