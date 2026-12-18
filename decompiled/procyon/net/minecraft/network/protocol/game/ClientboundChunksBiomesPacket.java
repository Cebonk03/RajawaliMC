// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.world.level.biome.Biome;
import net.minecraft.core.Holder;
import io.papermc.paper.antixray.ChunkPacketInfo;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import java.util.Collection;
import java.util.function.Function;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.network.codec.StreamDecoder;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import java.util.List;
import net.minecraft.network.protocol.Packet;

record ClientboundChunksBiomesPacket(List<ChunkBiomeData> chunkBiomeData) implements Packet<ClientGamePacketListener> {
    public static final StreamCodec<FriendlyByteBuf, ClientboundChunksBiomesPacket> STREAM_CODEC;
    private static final int TWO_MEGABYTES = 2097152;
    
    private ClientboundChunksBiomesPacket(final FriendlyByteBuf buffer) {
        this(buffer.readList(ChunkBiomeData::new));
    }
    
    public static ClientboundChunksBiomesPacket forChunks(final List<LevelChunk> chunks) {
        return new ClientboundChunksBiomesPacket(chunks.stream().map((Function<? super Object, ? extends ChunkBiomeData>)ChunkBiomeData::new).toList());
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeCollection(this.chunkBiomeData, (buffer1, value) -> value.write(buffer1));
    }
    
    @Override
    public PacketType<ClientboundChunksBiomesPacket> type() {
        return GamePacketTypes.CLIENTBOUND_CHUNKS_BIOMES;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleChunksBiomes(this);
    }
    
    static {
        STREAM_CODEC = Packet.codec(ClientboundChunksBiomesPacket::write, ClientboundChunksBiomesPacket::new);
    }
    
    record ChunkBiomeData(ChunkPos pos, byte[] buffer) {
        public ChunkBiomeData(final LevelChunk chunk) {
            this(chunk.getPos(), new byte[calculateChunkSize(chunk)]);
            extractChunkData(new FriendlyByteBuf(this.getWriteBuffer()), chunk);
        }
        
        public ChunkBiomeData(final FriendlyByteBuf buffer) {
            this(buffer.readChunkPos(), buffer.readByteArray(2097152));
        }
        
        private static int calculateChunkSize(final LevelChunk chunk) {
            int i = 0;
            for (final LevelChunkSection levelChunkSection : chunk.getSections()) {
                i += levelChunkSection.getBiomes().getSerializedSize();
            }
            return i;
        }
        
        public FriendlyByteBuf getReadBuffer() {
            return new FriendlyByteBuf(Unpooled.wrappedBuffer(this.buffer));
        }
        
        private ByteBuf getWriteBuffer() {
            final ByteBuf byteBuf = Unpooled.wrappedBuffer(this.buffer);
            byteBuf.writerIndex(0);
            return byteBuf;
        }
        
        public static void extractChunkData(final FriendlyByteBuf buffer, final LevelChunk chunk) {
            int chunkSectionIndex = 0;
            for (final LevelChunkSection levelChunkSection : chunk.getSections()) {
                levelChunkSection.getBiomes().write(buffer, null, chunkSectionIndex);
                ++chunkSectionIndex;
            }
            if (buffer.writerIndex() != buffer.capacity()) {
                throw new IllegalStateException("Didn't fill biome buffer: expected " + buffer.capacity() + " bytes, got " + buffer.writerIndex());
            }
        }
        
        public void write(final FriendlyByteBuf buffer) {
            buffer.writeChunkPos(this.pos);
            buffer.writeByteArray(this.buffer);
        }
    }
}
