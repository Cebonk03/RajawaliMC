// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.debug.DebugSubscription;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.network.protocol.Packet;

record ClientboundDebugChunkValuePacket(ChunkPos chunkPos, DebugSubscription.Update<?> update) implements Packet<ClientGamePacketListener> {
    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundDebugChunkValuePacket> STREAM_CODEC;
    
    @Override
    public PacketType<ClientboundDebugChunkValuePacket> type() {
        return GamePacketTypes.CLIENTBOUND_DEBUG_CHUNK_VALUE;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleDebugChunkValue(this);
    }
    
    static {
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, ChunkPos>)ChunkPos.STREAM_CODEC, ClientboundDebugChunkValuePacket::chunkPos, (StreamCodec<? super RegistryFriendlyByteBuf, DebugSubscription.Update<?>>)DebugSubscription.Update.STREAM_CODEC, ClientboundDebugChunkValuePacket::update, ClientboundDebugChunkValuePacket::new);
    }
}
