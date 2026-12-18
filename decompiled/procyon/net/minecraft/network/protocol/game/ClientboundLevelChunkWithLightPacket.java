// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import java.util.List;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.level.levelgen.Heightmap;
import java.util.Map;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import io.papermc.paper.antixray.ChunkPacketInfo;
import net.minecraft.world.level.ChunkPos;
import io.papermc.paper.annotation.DoNotUse;
import java.util.BitSet;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ClientboundLevelChunkWithLightPacket implements Packet<ClientGamePacketListener>
{
    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundLevelChunkWithLightPacket> STREAM_CODEC;
    private final int x;
    private final int z;
    private final ClientboundLevelChunkPacketData chunkData;
    private final ClientboundLightUpdatePacketData lightData;
    private volatile boolean ready;
    
    @Override
    public boolean isReady() {
        return this.ready;
    }
    
    public void setReady(final boolean ready) {
        this.ready = ready;
    }
    
    @Deprecated
    @DoNotUse
    public ClientboundLevelChunkWithLightPacket(final LevelChunk chunk, final LevelLightEngine lightEngine, final BitSet skyLight, final BitSet blockLight) {
        this(chunk, lightEngine, skyLight, blockLight, true);
    }
    
    public ClientboundLevelChunkWithLightPacket(final LevelChunk chunk, final LevelLightEngine lightEngine, final BitSet skyLight, final BitSet blockLight, final boolean modifyBlocks) {
        final ChunkPos pos = chunk.getPos();
        this.x = pos.x;
        this.z = pos.z;
        final ChunkPacketInfo<BlockState> chunkPacketInfo = modifyBlocks ? chunk.getLevel().chunkPacketBlockController.getChunkPacketInfo(this, chunk) : null;
        this.chunkData = new ClientboundLevelChunkPacketData(chunk, chunkPacketInfo);
        this.lightData = new ClientboundLightUpdatePacketData(pos, lightEngine, skyLight, blockLight);
        chunk.getLevel().chunkPacketBlockController.modifyBlocks(this, chunkPacketInfo);
    }
    
    public ClientboundLevelChunkWithLightPacket(final LevelChunk chunk, final LevelLightEngine lightEngine, final BitSet skyLight, final BitSet blockLight, final boolean modifyBlocks, final BlockEntity[] blockEntities, final Map<Heightmap.Types, long[]> heightmaps) {
        final ChunkPos pos = chunk.getPos();
        this.x = pos.x;
        this.z = pos.z;
        final ChunkPacketInfo<BlockState> chunkPacketInfo = modifyBlocks ? chunk.getLevel().chunkPacketBlockController.getChunkPacketInfo(this, chunk) : null;
        this.chunkData = new ClientboundLevelChunkPacketData(chunk, chunkPacketInfo, blockEntities, heightmaps);
        this.lightData = new ClientboundLightUpdatePacketData(pos, lightEngine, skyLight, blockLight);
        chunk.getLevel().chunkPacketBlockController.modifyBlocks(this, chunkPacketInfo);
    }
    
    private ClientboundLevelChunkWithLightPacket(final RegistryFriendlyByteBuf buffer) {
        this.x = buffer.readInt();
        this.z = buffer.readInt();
        this.chunkData = new ClientboundLevelChunkPacketData(buffer, this.x, this.z);
        this.lightData = new ClientboundLightUpdatePacketData(buffer, this.x, this.z);
    }
    
    private void write(final RegistryFriendlyByteBuf buffer) {
        buffer.writeInt(this.x);
        buffer.writeInt(this.z);
        this.chunkData.write(buffer);
        this.lightData.write(buffer);
    }
    
    @Override
    public PacketType<ClientboundLevelChunkWithLightPacket> type() {
        return GamePacketTypes.CLIENTBOUND_LEVEL_CHUNK_WITH_LIGHT;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleLevelChunkWithLight(this);
    }
    
    public int getX() {
        return this.x;
    }
    
    public int getZ() {
        return this.z;
    }
    
    public ClientboundLevelChunkPacketData getChunkData() {
        return this.chunkData;
    }
    
    public ClientboundLightUpdatePacketData getLightData() {
        return this.lightData;
    }
    
    @Override
    public List<Packet<?>> getExtraPackets() {
        return this.chunkData.getExtraPackets();
    }
    
    static {
        STREAM_CODEC = Packet.codec(ClientboundLevelChunkWithLightPacket::write, ClientboundLevelChunkWithLightPacket::new);
    }
}
