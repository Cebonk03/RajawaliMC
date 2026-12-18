// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.Tag;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.network.codec.ByteBufCodecs;
import java.util.EnumMap;
import net.minecraft.core.SectionPos;
import net.minecraft.core.BlockPos;
import java.util.function.Consumer;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.network.RegistryFriendlyByteBuf;
import it.unimi.dsi.fastutil.bytes.ByteArrays;
import io.netty.buffer.Unpooled;
import java.util.Iterator;
import net.minecraft.world.level.block.entity.BlockEntity;
import com.google.common.collect.Lists;
import net.minecraft.network.FriendlyByteBuf;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.ArrayList;
import io.papermc.paper.annotation.DoNotUse;
import net.minecraft.world.level.block.state.BlockState;
import io.papermc.paper.antixray.ChunkPacketInfo;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.network.protocol.Packet;
import java.util.List;
import net.minecraft.world.level.levelgen.Heightmap;
import java.util.Map;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;

public class ClientboundLevelChunkPacketData
{
    private static final StreamCodec<ByteBuf, Map<Heightmap.Types, long[]>> HEIGHTMAPS_STREAM_CODEC;
    private static final int TWO_MEGABYTES = 2097152;
    private final Map<Heightmap.Types, long[]> heightmaps;
    private final byte[] buffer;
    private final List<BlockEntityInfo> blockEntitiesData;
    private final List<Packet<?>> extraPackets;
    private static final int BLOCK_ENTITY_LIMIT;
    
    public List<Packet<?>> getExtraPackets() {
        return this.extraPackets;
    }
    
    @Deprecated
    @DoNotUse
    public ClientboundLevelChunkPacketData(final LevelChunk levelChunk) {
        this(levelChunk, null);
    }
    
    public ClientboundLevelChunkPacketData(final LevelChunk levelChunk, final ChunkPacketInfo<BlockState> chunkPacketInfo) {
        this.extraPackets = new ArrayList<Packet<?>>();
        this.heightmaps = levelChunk.getHeightmaps().stream().filter(entry1 -> entry1.getKey().sendToClient()).collect(Collectors.toMap((Function<? super Map.Entry<Heightmap.Types, Heightmap>, ? extends Heightmap.Types>)Map.Entry::getKey, entry1 -> entry1.getValue().getRawData().clone()));
        this.buffer = new byte[calculateChunkSize(levelChunk)];
        if (chunkPacketInfo != null) {
            chunkPacketInfo.setBuffer(this.buffer);
        }
        extractChunkData(new FriendlyByteBuf(this.getWriteBuffer()), levelChunk, chunkPacketInfo);
        this.blockEntitiesData = (List<BlockEntityInfo>)Lists.newArrayList();
        int totalTileEntities = 0;
        for (final BlockEntity entry : levelChunk.getBlockEntities().values()) {
            if (++totalTileEntities > ClientboundLevelChunkPacketData.BLOCK_ENTITY_LIMIT) {
                final Packet<ClientGamePacketListener> packet = entry.getUpdatePacket();
                if (packet != null) {
                    this.extraPackets.add(packet);
                    continue;
                }
            }
            this.blockEntitiesData.add(BlockEntityInfo.create(entry));
        }
    }
    
    public ClientboundLevelChunkPacketData(final LevelChunk levelChunk, final ChunkPacketInfo<BlockState> chunkPacketInfo, final BlockEntity[] blockEntities, final Map<Heightmap.Types, long[]> heightmaps) {
        this.extraPackets = new ArrayList<Packet<?>>();
        this.heightmaps = heightmaps;
        int size = calculateChunkSize(levelChunk);
        final ByteBuf buffer = Unpooled.buffer(size);
        extractChunkData(new FriendlyByteBuf(buffer), levelChunk, chunkPacketInfo);
        while (size != buffer.writerIndex()) {
            buffer.writerIndex(0);
            size = calculateChunkSize(levelChunk);
            extractChunkData(new FriendlyByteBuf(buffer), levelChunk, chunkPacketInfo);
        }
        final byte[] array = ByteArrays.setLength(buffer.array(), buffer.writerIndex());
        if (chunkPacketInfo != null) {
            chunkPacketInfo.setBuffer(array);
        }
        this.buffer = array;
        this.blockEntitiesData = (List<BlockEntityInfo>)Lists.newArrayList();
        int totalTileEntities = 0;
        for (final BlockEntity blockEntity : blockEntities) {
            Label_0207: {
                if (++totalTileEntities > ClientboundLevelChunkPacketData.BLOCK_ENTITY_LIMIT) {
                    final Packet<ClientGamePacketListener> packet = blockEntity.getUpdatePacket();
                    if (packet != null) {
                        this.extraPackets.add(packet);
                        break Label_0207;
                    }
                }
                this.blockEntitiesData.add(BlockEntityInfo.create(blockEntity));
            }
        }
    }
    
    public ClientboundLevelChunkPacketData(final RegistryFriendlyByteBuf buffer, final int x, final int z) {
        this.extraPackets = new ArrayList<Packet<?>>();
        this.heightmaps = ClientboundLevelChunkPacketData.HEIGHTMAPS_STREAM_CODEC.decode(buffer);
        final int varInt = buffer.readVarInt();
        if (varInt > 2097152) {
            throw new RuntimeException("Chunk Packet trying to allocate too much memory on read.");
        }
        buffer.readBytes(this.buffer = new byte[varInt]);
        this.blockEntitiesData = BlockEntityInfo.LIST_STREAM_CODEC.decode(buffer);
    }
    
    public void write(final RegistryFriendlyByteBuf buffer) {
        ClientboundLevelChunkPacketData.HEIGHTMAPS_STREAM_CODEC.encode(buffer, this.heightmaps);
        buffer.writeVarInt(this.buffer.length);
        buffer.writeBytes(this.buffer);
        BlockEntityInfo.LIST_STREAM_CODEC.encode(buffer, this.blockEntitiesData);
    }
    
    private static int calculateChunkSize(final LevelChunk chunk) {
        int i = 0;
        for (final LevelChunkSection levelChunkSection : chunk.getSections()) {
            i += levelChunkSection.getSerializedSize();
        }
        return i;
    }
    
    private ByteBuf getWriteBuffer() {
        final ByteBuf byteBuf = Unpooled.wrappedBuffer(this.buffer);
        byteBuf.writerIndex(0);
        return byteBuf;
    }
    
    @Deprecated
    @DoNotUse
    public static void extractChunkData(final FriendlyByteBuf buffer, final LevelChunk chunk) {
        extractChunkData(buffer, chunk, null);
    }
    
    public static void extractChunkData(final FriendlyByteBuf buffer, final LevelChunk chunk, final ChunkPacketInfo<BlockState> chunkPacketInfo) {
        int chunkSectionIndex = 0;
        for (final LevelChunkSection levelChunkSection : chunk.getSections()) {
            levelChunkSection.write(buffer, chunkPacketInfo, chunkSectionIndex);
            ++chunkSectionIndex;
        }
        if (!UniverseConfig.enableAsynchronousChunkSending && buffer.writerIndex() != buffer.capacity()) {
            throw new IllegalStateException("Didn't fill chunk buffer: expected " + buffer.capacity() + " bytes, got " + buffer.writerIndex());
        }
    }
    
    public Consumer<BlockEntityTagOutput> getBlockEntitiesTagsConsumer(final int chunkX, final int chunkZ) {
        return blockEntityTagOutput -> this.getBlockEntitiesTags(blockEntityTagOutput, chunkX, chunkZ);
    }
    
    private void getBlockEntitiesTags(final BlockEntityTagOutput output, final int chunkX, final int chunkZ) {
        final int i = 16 * chunkX;
        final int i2 = 16 * chunkZ;
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        for (final BlockEntityInfo blockEntityInfo : this.blockEntitiesData) {
            final int i3 = i + SectionPos.sectionRelative(blockEntityInfo.packedXZ >> 4);
            final int i4 = i2 + SectionPos.sectionRelative(blockEntityInfo.packedXZ);
            mutableBlockPos.set(i3, blockEntityInfo.y, i4);
            output.accept(mutableBlockPos, blockEntityInfo.type, blockEntityInfo.tag);
        }
    }
    
    public FriendlyByteBuf getReadBuffer() {
        return new FriendlyByteBuf(Unpooled.wrappedBuffer(this.buffer));
    }
    
    public Map<Heightmap.Types, long[]> getHeightmaps() {
        return this.heightmaps;
    }
    
    static {
        HEIGHTMAPS_STREAM_CODEC = ByteBufCodecs.map(i -> new EnumMap((Class<Enum>)Heightmap.Types.class), (StreamCodec<? super ByteBuf, Heightmap.Types>)Heightmap.Types.STREAM_CODEC, (StreamCodec<? super ByteBuf, long[]>)ByteBufCodecs.LONG_ARRAY);
        BLOCK_ENTITY_LIMIT = Integer.getInteger("Paper.excessiveTELimit", 750);
    }
    
    static class BlockEntityInfo
    {
        public static final StreamCodec<RegistryFriendlyByteBuf, BlockEntityInfo> STREAM_CODEC;
        public static final StreamCodec<RegistryFriendlyByteBuf, List<BlockEntityInfo>> LIST_STREAM_CODEC;
        final int packedXZ;
        final int y;
        final BlockEntityType<?> type;
        final CompoundTag tag;
        
        private BlockEntityInfo(final int packedXZ, final int y, final BlockEntityType<?> type, final CompoundTag tag) {
            this.packedXZ = packedXZ;
            this.y = y;
            this.type = type;
            this.tag = tag;
        }
        
        private BlockEntityInfo(final RegistryFriendlyByteBuf buffer) {
            this.packedXZ = buffer.readByte();
            this.y = buffer.readShort();
            this.type = ByteBufCodecs.registry((ResourceKey<? extends Registry<Object>>)Registries.BLOCK_ENTITY_TYPE).decode(buffer);
            this.tag = buffer.readNbt();
        }
        
        private void write(final RegistryFriendlyByteBuf buffer) {
            buffer.writeByte(this.packedXZ);
            buffer.writeShort(this.y);
            ByteBufCodecs.registry((ResourceKey<? extends Registry<Object>>)Registries.BLOCK_ENTITY_TYPE).encode(buffer, this.type);
            buffer.writeNbt(this.tag);
        }
        
        static BlockEntityInfo create(final BlockEntity blockEntity) {
            final CompoundTag updateTag = blockEntity.getUpdateTag(blockEntity.getLevel().registryAccess());
            final BlockPos blockPos = blockEntity.getBlockPos();
            final int i = SectionPos.sectionRelative(blockPos.getX()) << 4 | SectionPos.sectionRelative(blockPos.getZ());
            blockEntity.sanitizeSentNbt(updateTag);
            return new BlockEntityInfo(i, blockPos.getY(), blockEntity.getType(), updateTag.isEmpty() ? null : updateTag);
        }
        
        static {
            STREAM_CODEC = StreamCodec.ofMember(BlockEntityInfo::write, BlockEntityInfo::new);
            LIST_STREAM_CODEC = BlockEntityInfo.STREAM_CODEC.apply(ByteBufCodecs.list());
        }
    }
    
    @FunctionalInterface
    public interface BlockEntityTagOutput
    {
        void accept(final BlockPos p0, final BlockEntityType<?> p1, final CompoundTag p2);
    }
}
