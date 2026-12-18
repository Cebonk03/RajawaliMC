// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

record ServerboundChunkBatchReceivedPacket(float desiredChunksPerTick) implements Packet<ServerGamePacketListener> {
    public static final StreamCodec<FriendlyByteBuf, ServerboundChunkBatchReceivedPacket> STREAM_CODEC;
    
    private ServerboundChunkBatchReceivedPacket(final FriendlyByteBuf buffer) {
        this(buffer.readFloat());
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeFloat(this.desiredChunksPerTick);
    }
    
    @Override
    public PacketType<ServerboundChunkBatchReceivedPacket> type() {
        return GamePacketTypes.SERVERBOUND_CHUNK_BATCH_RECEIVED;
    }
    
    @Override
    public void handle(final ServerGamePacketListener handler) {
        handler.handleChunkBatchReceived(this);
    }
    
    static {
        STREAM_CODEC = Packet.codec(ServerboundChunkBatchReceivedPacket::write, ServerboundChunkBatchReceivedPacket::new);
    }
}
