// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core;

import java.util.function.Function;
import net.minecraft.network.codec.ByteBufCodecs;
import it.unimi.dsi.fastutil.longs.LongConsumer;
import java.util.Spliterator;
import java.util.stream.StreamSupport;
import java.util.function.Consumer;
import java.util.Spliterators;
import java.util.stream.Stream;
import net.minecraft.util.Mth;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.entity.EntityAccess;
import net.minecraft.world.level.ChunkPos;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;

public class SectionPos extends Vec3i
{
    public static final int SECTION_BITS = 4;
    public static final int SECTION_SIZE = 16;
    public static final int SECTION_MASK = 15;
    public static final int SECTION_HALF_SIZE = 8;
    public static final int SECTION_MAX_INDEX = 15;
    private static final int PACKED_X_LENGTH = 22;
    private static final int PACKED_Y_LENGTH = 20;
    private static final int PACKED_Z_LENGTH = 22;
    private static final long PACKED_X_MASK = 4194303L;
    private static final long PACKED_Y_MASK = 1048575L;
    private static final long PACKED_Z_MASK = 4194303L;
    private static final int Y_OFFSET = 0;
    private static final int Z_OFFSET = 20;
    private static final int X_OFFSET = 42;
    private static final int RELATIVE_X_SHIFT = 8;
    private static final int RELATIVE_Y_SHIFT = 0;
    private static final int RELATIVE_Z_SHIFT = 4;
    public static final StreamCodec<ByteBuf, SectionPos> STREAM_CODEC;
    
    SectionPos(final int x, final int y, final int z) {
        super(x, y, z);
    }
    
    public static SectionPos of(final int x, final int y, final int z) {
        return new SectionPos(x, y, z);
    }
    
    public static SectionPos of(final BlockPos pos) {
        return new SectionPos(pos.getX() >> 4, pos.getY() >> 4, pos.getZ() >> 4);
    }
    
    public static SectionPos of(final ChunkPos chunkPos, final int y) {
        return new SectionPos(chunkPos.x, y, chunkPos.z);
    }
    
    public static SectionPos of(final EntityAccess entity) {
        return of(entity.blockPosition());
    }
    
    public static SectionPos of(final Position position) {
        return new SectionPos(blockToSectionCoord(position.x()), blockToSectionCoord(position.y()), blockToSectionCoord(position.z()));
    }
    
    public static SectionPos of(final long packed) {
        return new SectionPos((int)(packed >> 42), (int)(packed << 44 >> 44), (int)(packed << 22 >> 42));
    }
    
    public static SectionPos bottomOf(final ChunkAccess chunk) {
        return of(chunk.getPos(), chunk.getMinSectionY());
    }
    
    public static long offset(final long packed, final Direction direction) {
        return offset(packed, direction.getStepX(), direction.getStepY(), direction.getStepZ());
    }
    
    public static long getAdjacentFromBlockPos(final int x, final int y, final int z, final Direction direction) {
        return ((long)((x >> 4) + direction.getStepX()) & 0x3FFFFFL) << 42 | ((long)((y >> 4) + direction.getStepY()) & 0xFFFFFL) | ((long)((z >> 4) + direction.getStepZ()) & 0x3FFFFFL) << 20;
    }
    
    public static long getAdjacentFromSectionPos(final int x, final int y, final int z, final Direction direction) {
        return ((long)(x + direction.getStepX()) & 0x3FFFFFL) << 42 | ((long)(y + direction.getStepY()) & 0xFFFFFL) | ((long)(z + direction.getStepZ()) & 0x3FFFFFL) << 20;
    }
    
    public static long offset(final long packed, final int dx, final int dy, final int dz) {
        return ((long)((int)(packed >> 42) + dx) & 0x3FFFFFL) << 42 | ((long)((int)(packed << 44 >> 44) + dy) & 0xFFFFFL) | ((long)((int)(packed << 22 >> 42) + dz) & 0x3FFFFFL) << 20;
    }
    
    public static int posToSectionCoord(final double pos) {
        return blockToSectionCoord(Mth.floor(pos));
    }
    
    public static int blockToSectionCoord(final int blockCoord) {
        return blockCoord >> 4;
    }
    
    public static int blockToSectionCoord(final double blockCoord) {
        return Mth.floor(blockCoord) >> 4;
    }
    
    public static int sectionRelative(final int blockCoord) {
        return blockCoord & 0xF;
    }
    
    public static short sectionRelativePos(final BlockPos pos) {
        return (short)((pos.getX() & 0xF) << 8 | (pos.getZ() & 0xF) << 4 | (pos.getY() & 0xF));
    }
    
    public static int sectionRelativeX(final short x) {
        return x >>> 8 & 0xF;
    }
    
    public static int sectionRelativeY(final short y) {
        return y >>> 0 & 0xF;
    }
    
    public static int sectionRelativeZ(final short z) {
        return z >>> 4 & 0xF;
    }
    
    public int relativeToBlockX(final short x) {
        return this.minBlockX() + sectionRelativeX(x);
    }
    
    public int relativeToBlockY(final short y) {
        return this.minBlockY() + sectionRelativeY(y);
    }
    
    public int relativeToBlockZ(final short z) {
        return this.minBlockZ() + sectionRelativeZ(z);
    }
    
    public BlockPos relativeToBlockPos(final short pos) {
        return new BlockPos(this.relativeToBlockX(pos), this.relativeToBlockY(pos), this.relativeToBlockZ(pos));
    }
    
    public static int sectionToBlockCoord(final int sectionCoord) {
        return sectionCoord << 4;
    }
    
    public static int sectionToBlockCoord(final int sectionCoord, final int offset) {
        return sectionToBlockCoord(sectionCoord) + offset;
    }
    
    public static int x(final long packed) {
        return (int)(packed << 0 >> 42);
    }
    
    public static int y(final long packed) {
        return (int)(packed << 44 >> 44);
    }
    
    public static int z(final long packed) {
        return (int)(packed << 22 >> 42);
    }
    
    public int x() {
        return this.getX();
    }
    
    public int y() {
        return this.getY();
    }
    
    public int z() {
        return this.getZ();
    }
    
    public final int minBlockX() {
        return this.getX() << 4;
    }
    
    public final int minBlockY() {
        return this.getY() << 4;
    }
    
    public final int minBlockZ() {
        return this.getZ() << 4;
    }
    
    public int maxBlockX() {
        return sectionToBlockCoord(this.x(), 15);
    }
    
    public int maxBlockY() {
        return sectionToBlockCoord(this.y(), 15);
    }
    
    public int maxBlockZ() {
        return sectionToBlockCoord(this.z(), 15);
    }
    
    public static long blockToSection(final long pos) {
        return ((long)(int)(pos >> 42) & 0x3FFFFFL) << 42 | ((long)(int)(pos << 52 >> 56) & 0xFFFFFL) | ((long)(int)(pos << 26 >> 42) & 0x3FFFFFL) << 20;
    }
    
    public static long getZeroNode(final int x, final int z) {
        return getZeroNode(asLong(x, 0, z));
    }
    
    public static long getZeroNode(final long pos) {
        return pos & 0xFFFFFFFFFFF00000L;
    }
    
    public static long sectionToChunk(final long pos) {
        return ChunkPos.asLong(x(pos), z(pos));
    }
    
    public BlockPos origin() {
        return new BlockPos(sectionToBlockCoord(this.x()), sectionToBlockCoord(this.y()), sectionToBlockCoord(this.z()));
    }
    
    public BlockPos center() {
        final int i = 8;
        return this.origin().offset(8, 8, 8);
    }
    
    public ChunkPos chunk() {
        return new ChunkPos(this.x(), this.z());
    }
    
    public static long asLong(final BlockPos pos) {
        return asLong(blockToSectionCoord(pos.getX()), blockToSectionCoord(pos.getY()), blockToSectionCoord(pos.getZ()));
    }
    
    public static long blockPosAsSectionLong(final int x, final int y, final int z) {
        return ((long)(x >> 4) & 0x3FFFFFL) << 42 | ((long)(y >> 4) & 0xFFFFFL) | ((long)(z >> 4) & 0x3FFFFFL) << 20;
    }
    
    public static long asLong(final int x, final int y, final int z) {
        return ((long)x & 0x3FFFFFL) << 42 | ((long)y & 0xFFFFFL) | ((long)z & 0x3FFFFFL) << 20;
    }
    
    public long asLong() {
        return ((long)this.getX() & 0x3FFFFFL) << 42 | ((long)this.getY() & 0xFFFFFL) | ((long)this.getZ() & 0x3FFFFFL) << 20;
    }
    
    @Override
    public SectionPos offset(final int dx, final int dy, final int dz) {
        return (dx == 0 && dy == 0 && dz == 0) ? this : new SectionPos(this.x() + dx, this.y() + dy, this.z() + dz);
    }
    
    public Stream<BlockPos> blocksInside() {
        return BlockPos.betweenClosedStream(this.minBlockX(), this.minBlockY(), this.minBlockZ(), this.maxBlockX(), this.maxBlockY(), this.maxBlockZ());
    }
    
    public static Stream<SectionPos> cube(final SectionPos center, final int radius) {
        return betweenClosedStream(center.getX() - radius, center.getY() - radius, center.getZ() - radius, center.getX() + radius, center.getY() + radius, center.getZ() + radius);
    }
    
    public static Stream<SectionPos> aroundChunk(final ChunkPos chunkPos, final int radius, final int minY, final int maxY) {
        final int i = chunkPos.x;
        final int i2 = chunkPos.z;
        return betweenClosedStream(i - radius, minY, i2 - radius, i + radius, maxY, i2 + radius);
    }
    
    public static Stream<SectionPos> betweenClosedStream(final int x1, final int y1, final int z1, final int x2, final int y2, final int z2) {
        return StreamSupport.stream((Spliterator<SectionPos>)new Spliterators.AbstractSpliterator<SectionPos>((long)((x2 - x1 + 1) * (y2 - y1 + 1) * (z2 - z1 + 1)), 64) {
            final Cursor3D cursor = new Cursor3D(x1, y1, z1, x2, y2, z2);
            
            @Override
            public boolean tryAdvance(final Consumer<? super SectionPos> consumer) {
                if (this.cursor.advance()) {
                    consumer.accept(new SectionPos(this.cursor.nextX(), this.cursor.nextY(), this.cursor.nextZ()));
                    return true;
                }
                return false;
            }
        }, false);
    }
    
    public static void aroundAndAtBlockPos(final BlockPos pos, final LongConsumer consumer) {
        aroundAndAtBlockPos(pos.getX(), pos.getY(), pos.getZ(), consumer);
    }
    
    public static void aroundAndAtBlockPos(final long pos, final LongConsumer consumer) {
        aroundAndAtBlockPos(BlockPos.getX(pos), BlockPos.getY(pos), BlockPos.getZ(pos), consumer);
    }
    
    public static void aroundAndAtBlockPos(final int x, final int y, final int z, final LongConsumer consumer) {
        final int sectionPosCoord = blockToSectionCoord(x - 1);
        final int sectionPosCoord2 = blockToSectionCoord(x + 1);
        final int sectionPosCoord3 = blockToSectionCoord(y - 1);
        final int sectionPosCoord4 = blockToSectionCoord(y + 1);
        final int sectionPosCoord5 = blockToSectionCoord(z - 1);
        final int sectionPosCoord6 = blockToSectionCoord(z + 1);
        if (sectionPosCoord == sectionPosCoord2 && sectionPosCoord3 == sectionPosCoord4 && sectionPosCoord5 == sectionPosCoord6) {
            consumer.accept(asLong(sectionPosCoord, sectionPosCoord3, sectionPosCoord5));
        }
        else {
            for (int i = sectionPosCoord; i <= sectionPosCoord2; ++i) {
                for (int i2 = sectionPosCoord3; i2 <= sectionPosCoord4; ++i2) {
                    for (int i3 = sectionPosCoord5; i3 <= sectionPosCoord6; ++i3) {
                        consumer.accept(asLong(i, i2, i3));
                    }
                }
            }
        }
    }
    
    static {
        STREAM_CODEC = ByteBufCodecs.LONG.map((Function<? super Long, ? extends SectionPos>)SectionPos::of, (Function<? super SectionPos, ? extends Long>)SectionPos::asLong);
    }
}
