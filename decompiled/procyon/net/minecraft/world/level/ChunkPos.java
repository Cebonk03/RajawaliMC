// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level;

import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.chunk.status.ChunkPyramid;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.Util;
import com.mojang.serialization.DataResult;
import java.util.stream.IntStream;
import java.util.Spliterator;
import java.util.stream.StreamSupport;
import java.util.function.Consumer;
import java.util.Spliterators;
import java.util.stream.Stream;
import net.minecraft.util.Mth;
import net.minecraft.core.SectionPos;
import net.minecraft.core.BlockPos;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;

public class ChunkPos
{
    public static final Codec<ChunkPos> CODEC;
    public static final StreamCodec<ByteBuf, ChunkPos> STREAM_CODEC;
    private static final int SAFETY_MARGIN = 1056;
    public static final long INVALID_CHUNK_POS;
    private static final int SAFETY_MARGIN_CHUNKS;
    public static final int MAX_COORDINATE_VALUE;
    public static final ChunkPos ZERO;
    private static final long COORD_BITS = 32L;
    private static final long COORD_MASK = 4294967295L;
    private static final int REGION_BITS = 5;
    public static final int REGION_SIZE = 32;
    private static final int REGION_MASK = 31;
    public static final int REGION_MAX_INDEX = 31;
    public final int x;
    public final int z;
    public final long longKey;
    private final int hashCode;
    private static final int HASH_A = 1664525;
    private static final int HASH_C = 1013904223;
    private static final int HASH_Z_XOR = -559038737;
    
    public ChunkPos(final int x, final int z) {
        this.x = x;
        this.z = z;
        this.longKey = asLong(this.x, this.z);
        this.hashCode = hash(this.x, this.z);
    }
    
    public ChunkPos(final BlockPos pos) {
        this.x = SectionPos.blockToSectionCoord(pos.getX());
        this.z = SectionPos.blockToSectionCoord(pos.getZ());
        this.longKey = asLong(this.x, this.z);
        this.hashCode = hash(this.x, this.z);
    }
    
    public ChunkPos(final long packedPos) {
        this.x = (int)packedPos;
        this.z = (int)(packedPos >> 32);
        this.longKey = asLong(this.x, this.z);
        this.hashCode = hash(this.x, this.z);
    }
    
    public static ChunkPos minFromRegion(final int chunkX, final int chunkZ) {
        return new ChunkPos(chunkX << 5, chunkZ << 5);
    }
    
    public static ChunkPos maxFromRegion(final int chunkX, final int chunkZ) {
        return new ChunkPos((chunkX << 5) + 31, (chunkZ << 5) + 31);
    }
    
    public boolean isValid() {
        return isValid(this.x, this.z);
    }
    
    public static boolean isValid(final int i, final int i1) {
        return Mth.absMax(i, i1) <= ChunkPos.MAX_COORDINATE_VALUE;
    }
    
    public long toLong() {
        return this.longKey;
    }
    
    public static long asLong(final int x, final int z) {
        return ((long)x & 0xFFFFFFFFL) | ((long)z & 0xFFFFFFFFL) << 32;
    }
    
    public static long asLong(final BlockPos pos) {
        return asLong(SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()));
    }
    
    public static int getX(final long chunkAsLong) {
        return (int)(chunkAsLong & 0xFFFFFFFFL);
    }
    
    public static int getZ(final long chunkAsLong) {
        return (int)(chunkAsLong >>> 32 & 0xFFFFFFFFL);
    }
    
    @Override
    public int hashCode() {
        return this.hashCode;
    }
    
    public static int hash(final int x, final int z) {
        final int i = 1664525 * x + 1013904223;
        final int i2 = 1664525 * (z ^ 0xDEADBEEF) + 1013904223;
        return i ^ i2;
    }
    
    @Override
    public boolean equals(final Object other) {
        if (this != other) {
            if (other instanceof final ChunkPos chunkPos) {
                if (this.x == chunkPos.x && this.z == chunkPos.z) {
                    return true;
                }
            }
            return false;
        }
        return true;
    }
    
    public int getMiddleBlockX() {
        return this.getBlockX(8);
    }
    
    public int getMiddleBlockZ() {
        return this.getBlockZ(8);
    }
    
    public int getMinBlockX() {
        return SectionPos.sectionToBlockCoord(this.x);
    }
    
    public int getMinBlockZ() {
        return SectionPos.sectionToBlockCoord(this.z);
    }
    
    public int getMaxBlockX() {
        return this.getBlockX(15);
    }
    
    public int getMaxBlockZ() {
        return this.getBlockZ(15);
    }
    
    public int getRegionX() {
        return this.x >> 5;
    }
    
    public int getRegionZ() {
        return this.z >> 5;
    }
    
    public int getRegionLocalX() {
        return this.x & 0x1F;
    }
    
    public int getRegionLocalZ() {
        return this.z & 0x1F;
    }
    
    public BlockPos getBlockAt(final int xSection, final int y, final int zSection) {
        return new BlockPos(this.getBlockX(xSection), y, this.getBlockZ(zSection));
    }
    
    public int getBlockX(final int x) {
        return SectionPos.sectionToBlockCoord(this.x, x);
    }
    
    public int getBlockZ(final int z) {
        return SectionPos.sectionToBlockCoord(this.z, z);
    }
    
    public BlockPos getMiddleBlockPosition(final int y) {
        return new BlockPos(this.getMiddleBlockX(), y, this.getMiddleBlockZ());
    }
    
    public boolean contains(final BlockPos pos) {
        return pos.getX() >= this.getMinBlockX() && pos.getZ() >= this.getMinBlockZ() && pos.getX() <= this.getMaxBlockX() && pos.getZ() <= this.getMaxBlockZ();
    }
    
    @Override
    public String toString() {
        return "[" + this.x + ", " + this.z;
    }
    
    public BlockPos getWorldPosition() {
        return new BlockPos(this.getMinBlockX(), 0, this.getMinBlockZ());
    }
    
    public int getChessboardDistance(final ChunkPos chunkPos) {
        return this.getChessboardDistance(chunkPos.x, chunkPos.z);
    }
    
    public int getChessboardDistance(final int x, final int z) {
        return Mth.chessboardDistance(x, z, this.x, this.z);
    }
    
    public int distanceSquared(final ChunkPos chunkPos) {
        return this.distanceSquared(chunkPos.x, chunkPos.z);
    }
    
    public int distanceSquared(final long packedPos) {
        return this.distanceSquared(getX(packedPos), getZ(packedPos));
    }
    
    private int distanceSquared(final int x, final int z) {
        final int i = x - this.x;
        final int i2 = z - this.z;
        return i * i + i2 * i2;
    }
    
    public static Stream<ChunkPos> rangeClosed(final ChunkPos center, final int radius) {
        return rangeClosed(new ChunkPos(center.x - radius, center.z - radius), new ChunkPos(center.x + radius, center.z + radius));
    }
    
    public static Stream<ChunkPos> rangeClosed(final ChunkPos start, final ChunkPos end) {
        final int i = Math.abs(start.x - end.x) + 1;
        final int i2 = Math.abs(start.z - end.z) + 1;
        final int i3 = (start.x < end.x) ? 1 : -1;
        final int i4 = (start.z < end.z) ? 1 : -1;
        return StreamSupport.stream((Spliterator<ChunkPos>)new Spliterators.AbstractSpliterator<ChunkPos>((long)(i * i2), 64) {
            private ChunkPos pos;
            
            @Override
            public boolean tryAdvance(final Consumer<? super ChunkPos> consumer) {
                if (this.pos == null) {
                    this.pos = start;
                }
                else {
                    final int i4 = this.pos.x;
                    final int i5 = this.pos.z;
                    if (i4 == end.x) {
                        if (i5 == end.z) {
                            return false;
                        }
                        this.pos = new ChunkPos(start.x, i5 + i4);
                    }
                    else {
                        this.pos = new ChunkPos(i4 + i3, i5);
                    }
                }
                consumer.accept(this.pos);
                return true;
            }
        }, false);
    }
    
    static {
        CODEC = Codec.INT_STREAM.comapFlatMap(intStream -> Util.fixedSize(intStream, 2).map(ints -> new ChunkPos(ints[0], ints[1])), chunkPos -> IntStream.of(chunkPos.x, chunkPos.z)).stable();
        STREAM_CODEC = new StreamCodec<ByteBuf, ChunkPos>() {
            @Override
            public ChunkPos decode(final ByteBuf buffer) {
                return FriendlyByteBuf.readChunkPos(buffer);
            }
            
            @Override
            public void encode(final ByteBuf buffer, final ChunkPos value) {
                FriendlyByteBuf.writeChunkPos(buffer, value);
            }
        };
        INVALID_CHUNK_POS = asLong(1875066, 1875066);
        SAFETY_MARGIN_CHUNKS = (32 + ChunkPyramid.GENERATION_PYRAMID.getStepTo(ChunkStatus.FULL).accumulatedDependencies().size() + 1) * 2;
        MAX_COORDINATE_VALUE = SectionPos.blockToSectionCoord(33554431) - ChunkPos.SAFETY_MARGIN_CHUNKS;
        ZERO = new ChunkPos(0, 0);
    }
}
