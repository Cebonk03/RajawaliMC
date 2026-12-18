// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.network.protocol.Packet;

record ClientboundForgetLevelChunkPacket(ChunkPos pos) implements Packet<ClientGamePacketListener> {
    public static final StreamCodec<FriendlyByteBuf, ClientboundForgetLevelChunkPacket> STREAM_CODEC;
    
    private ClientboundForgetLevelChunkPacket(final FriendlyByteBuf buffer) {
        this(buffer.readChunkPos());
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeChunkPos(this.pos);
    }
    
    @Override
    public PacketType<ClientboundForgetLevelChunkPacket> type() {
        return GamePacketTypes.CLIENTBOUND_FORGET_LEVEL_CHUNK;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleForgetLevelChunk(this);
    }
    
    static {
        STREAM_CODEC = Packet.codec(ClientboundForgetLevelChunkPacket::write, ClientboundForgetLevelChunkPacket::new);
    }
}
