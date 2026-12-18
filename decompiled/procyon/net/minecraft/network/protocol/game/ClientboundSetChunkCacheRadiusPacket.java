// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ClientboundSetChunkCacheRadiusPacket implements Packet<ClientGamePacketListener>
{
    public static final StreamCodec<FriendlyByteBuf, ClientboundSetChunkCacheRadiusPacket> STREAM_CODEC;
    private final int radius;
    
    public ClientboundSetChunkCacheRadiusPacket(final int radius) {
        this.radius = radius;
    }
    
    private ClientboundSetChunkCacheRadiusPacket(final FriendlyByteBuf buffer) {
        this.radius = buffer.readVarInt();
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.radius);
    }
    
    @Override
    public PacketType<ClientboundSetChunkCacheRadiusPacket> type() {
        return GamePacketTypes.CLIENTBOUND_SET_CHUNK_CACHE_RADIUS;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleSetChunkCacheRadius(this);
    }
    
    public int getRadius() {
        return this.radius;
    }
    
    static {
        STREAM_CODEC = Packet.codec(ClientboundSetChunkCacheRadiusPacket::write, ClientboundSetChunkCacheRadiusPacket::new);
    }
}
