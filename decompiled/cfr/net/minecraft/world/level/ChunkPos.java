/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import java.util.Spliterators;
import java.util.function.Consumer;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.level.chunk.status.ChunkPyramid;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import org.jspecify.annotations.Nullable;

public class ChunkPos {
    public static final Codec<ChunkPos> CODEC = Codec.INT_STREAM.comapFlatMap(intStream -> Util.fixedSize(intStream, 2).map(ints -> new ChunkPos(ints[0], ints[1])), chunkPos -> IntStream.of(chunkPos.x, chunkPos.z)).stable();
    public static final StreamCodec<ByteBuf, ChunkPos> STREAM_CODEC = new StreamCodec<ByteBuf, ChunkPos>(){
        private static transient /* synthetic */ String iPquLRWGEl = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        @Override
        public ChunkPos decode(ByteBuf buffer) {
            return FriendlyByteBuf.readChunkPos(buffer);
        }

        @Override
        public void encode(ByteBuf buffer, ChunkPos value) {
            FriendlyByteBuf.writeChunkPos(buffer, value);
        }
    };
    private static final int SAFETY_MARGIN = 1056;
    public static final long INVALID_CHUNK_POS = ChunkPos.asLong(1875066, 1875066);
    private static final int SAFETY_MARGIN_CHUNKS = (32 + ChunkPyramid.GENERATION_PYRAMID.getStepTo(ChunkStatus.FULL).accumulatedDependencies().size() + 1) * 2;
    public static final int MAX_COORDINATE_VALUE = SectionPos.blockToSectionCoord(0x1FFFFFF) - SAFETY_MARGIN_CHUNKS;
    public static final ChunkPos ZERO = new ChunkPos(0, 0);
    private static final long COORD_BITS = 32L;
    private static final long COORD_MASK = 0xFFFFFFFFL;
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
    private static transient /* synthetic */ String vifUbDTXGB = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public ChunkPos(int x, int z) {
        this.x = x;
        this.z = z;
        this.longKey = ChunkPos.asLong(this.x, this.z);
        this.hashCode = ChunkPos.hash(this.x, this.z);
    }

    public ChunkPos(BlockPos pos) {
        this.x = SectionPos.blockToSectionCoord(pos.getX());
        this.z = SectionPos.blockToSectionCoord(pos.getZ());
        this.longKey = ChunkPos.asLong(this.x, this.z);
        this.hashCode = ChunkPos.hash(this.x, this.z);
    }

    public ChunkPos(long packedPos) {
        this.x = (int)packedPos;
        this.z = (int)(packedPos >> 32);
        this.longKey = ChunkPos.asLong(this.x, this.z);
        this.hashCode = ChunkPos.hash(this.x, this.z);
    }

    public static ChunkPos minFromRegion(int chunkX, int chunkZ) {
        return new ChunkPos(chunkX << 5, chunkZ << 5);
    }

    public static ChunkPos maxFromRegion(int chunkX, int chunkZ) {
        return new ChunkPos((chunkX << 5) + 31, (chunkZ << 5) + 31);
    }

    public boolean isValid() {
        return ChunkPos.isValid(this.x, this.z);
    }

    public static boolean isValid(int i, int i1) {
        return Mth.absMax(i, i1) <= MAX_COORDINATE_VALUE;
    }

    public long toLong() {
        return this.longKey;
    }

    public static long asLong(int x, int z) {
        return (long)x & 0xFFFFFFFFL | ((long)z & 0xFFFFFFFFL) << 32;
    }

    public static long asLong(BlockPos pos) {
        return ChunkPos.asLong(SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()));
    }

    public static int getX(long chunkAsLong) {
        return (int)(chunkAsLong & 0xFFFFFFFFL);
    }

    public static int getZ(long chunkAsLong) {
        return (int)(chunkAsLong >>> 32 & 0xFFFFFFFFL);
    }

    public int hashCode() {
        return this.hashCode;
    }

    public static int hash(int x, int z) {
        int i = 1664525 * x + 1013904223;
        int i1 = 1664525 * (z ^ 0xDEADBEEF) + 1013904223;
        return i ^ i1;
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof ChunkPos)) return false;
        ChunkPos chunkPos = (ChunkPos)other;
        if (this.x != chunkPos.x) return false;
        if (this.z != chunkPos.z) return false;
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

    public BlockPos getBlockAt(int xSection, int y, int zSection) {
        return new BlockPos(this.getBlockX(xSection), y, this.getBlockZ(zSection));
    }

    public int getBlockX(int x) {
        return SectionPos.sectionToBlockCoord(this.x, x);
    }

    public int getBlockZ(int z) {
        return SectionPos.sectionToBlockCoord(this.z, z);
    }

    public BlockPos getMiddleBlockPosition(int y) {
        return new BlockPos(this.getMiddleBlockX(), y, this.getMiddleBlockZ());
    }

    public boolean contains(BlockPos pos) {
        return pos.getX() >= this.getMinBlockX() && pos.getZ() >= this.getMinBlockZ() && pos.getX() <= this.getMaxBlockX() && pos.getZ() <= this.getMaxBlockZ();
    }

    public String toString() {
        return "[" + this.x + ", " + this.z + "]";
    }

    public BlockPos getWorldPosition() {
        return new BlockPos(this.getMinBlockX(), 0, this.getMinBlockZ());
    }

    public int getChessboardDistance(ChunkPos chunkPos) {
        return this.getChessboardDistance(chunkPos.x, chunkPos.z);
    }

    public int getChessboardDistance(int x, int z) {
        return Mth.chessboardDistance(x, z, this.x, this.z);
    }

    public int distanceSquared(ChunkPos chunkPos) {
        return this.distanceSquared(chunkPos.x, chunkPos.z);
    }

    public int distanceSquared(long packedPos) {
        return this.distanceSquared(ChunkPos.getX(packedPos), ChunkPos.getZ(packedPos));
    }

    private int distanceSquared(int x, int z) {
        int i = x - this.x;
        int i1 = z - this.z;
        return i * i + i1 * i1;
    }

    public static Stream<ChunkPos> rangeClosed(ChunkPos center, int radius) {
        return ChunkPos.rangeClosed(new ChunkPos(center.x - radius, center.z - radius), new ChunkPos(center.x + radius, center.z + radius));
    }

    public static Stream<ChunkPos> rangeClosed(final ChunkPos start, final ChunkPos end) {
        int i = Math.abs(start.x - end.x) + 1;
        int i1 = Math.abs(start.z - end.z) + 1;
        final int i2 = start.x < end.x ? 1 : -1;
        final int i3 = start.z < end.z ? 1 : -1;
        return StreamSupport.stream(new Spliterators.AbstractSpliterator<ChunkPos>((long)(i * i1), 64){
            private @Nullable ChunkPos pos;
            private static transient /* synthetic */ String TdTWMksPME = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public boolean tryAdvance(Consumer<? super ChunkPos> consumer) {
                if (this.pos == null) {
                    this.pos = start;
                } else {
                    int i4 = this.pos.x;
                    int i5 = this.pos.z;
                    if (i4 == end.x) {
                        if (i5 == end.z) {
                            return false;
                        }
                        this.pos = new ChunkPos(start.x, i5 + i3);
                    } else {
                        this.pos = new ChunkPos(i4 + i2, i5);
                    }
                }
                consumer.accept(this.pos);
                return true;
            }
        }, false);
    }
}

