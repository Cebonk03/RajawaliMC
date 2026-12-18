// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.Util;
import com.mojang.serialization.DataResult;
import java.util.stream.IntStream;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.Queue;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import org.apache.commons.lang3.tuple.Pair;
import java.util.ArrayDeque;
import java.util.function.Function;
import java.util.function.Consumer;
import java.util.function.BiConsumer;
import org.apache.commons.lang3.Validate;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import java.util.stream.StreamSupport;
import java.util.Iterator;
import java.util.Optional;
import java.util.function.Predicate;
import com.universeprojects.util.collection.iterable.LongList2BlockPosMutableIterable;
import com.google.common.collect.AbstractIterator;
import java.util.stream.Stream;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.Mth;
import it.unimi.dsi.fastutil.longs.LongList;
import com.universeprojects.util.collection.iterable.IterateOutwardsCache;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import javax.annotation.concurrent.Immutable;

@Immutable
public class BlockPos extends Vec3i
{
    public static final Codec<BlockPos> CODEC;
    public static final StreamCodec<ByteBuf, BlockPos> STREAM_CODEC;
    public static final BlockPos ZERO;
    public static final int PACKED_HORIZONTAL_LENGTH = 26;
    public static final int PACKED_Y_LENGTH = 12;
    private static final long PACKED_X_MASK = 67108863L;
    private static final long PACKED_Y_MASK = 4095L;
    private static final long PACKED_Z_MASK = 67108863L;
    private static final int Y_OFFSET = 0;
    private static final int Z_OFFSET = 12;
    private static final int X_OFFSET = 38;
    public static final int MAX_HORIZONTAL_COORDINATE = 33554431;
    private static final IterateOutwardsCache ITERATE_OUTWARDS_CACHE;
    private static final LongList HOGLIN_PIGLIN_CACHE;
    
    public BlockPos(final int x, final int y, final int z) {
        super(x, y, z);
    }
    
    public BlockPos(final Vec3i vector) {
        this(vector.getX(), vector.getY(), vector.getZ());
    }
    
    public static long getAdjacent(final int baseX, final int baseY, final int baseZ, final Direction direction) {
        return asLong(baseX + direction.getStepX(), baseY + direction.getStepY(), baseZ + direction.getStepZ());
    }
    
    public static long offset(final long pos, final Direction direction) {
        return offset(pos, direction.getStepX(), direction.getStepY(), direction.getStepZ());
    }
    
    public static long offset(final long pos, final int dx, final int dy, final int dz) {
        return asLong((int)(pos >> 38) + dx, (int)(pos << 52 >> 52) + dy, (int)(pos << 26 >> 38) + dz);
    }
    
    public static int getX(final long packedPos) {
        return (int)(packedPos >> 38);
    }
    
    public static int getY(final long packedPos) {
        return (int)(packedPos << 52 >> 52);
    }
    
    public static int getZ(final long packedPos) {
        return (int)(packedPos << 26 >> 38);
    }
    
    public static BlockPos of(final long packedPos) {
        return new BlockPos((int)(packedPos >> 38), (int)(packedPos << 52 >> 52), (int)(packedPos << 26 >> 38));
    }
    
    public static BlockPos containing(final double x, final double y, final double z) {
        return new BlockPos(Mth.floor(x), Mth.floor(y), Mth.floor(z));
    }
    
    public static BlockPos containing(final Position position) {
        return containing(position.x(), position.y(), position.z());
    }
    
    public static BlockPos min(final BlockPos pos1, final BlockPos pos2) {
        return new BlockPos(Math.min(pos1.getX(), pos2.getX()), Math.min(pos1.getY(), pos2.getY()), Math.min(pos1.getZ(), pos2.getZ()));
    }
    
    public static BlockPos max(final BlockPos pos1, final BlockPos pos2) {
        return new BlockPos(Math.max(pos1.getX(), pos2.getX()), Math.max(pos1.getY(), pos2.getY()), Math.max(pos1.getZ(), pos2.getZ()));
    }
    
    public long asLong() {
        return asLong(this.getX(), this.getY(), this.getZ());
    }
    
    public static long asLong(final int x, final int y, final int z) {
        return ((long)x & 0x3FFFFFFL) << 38 | ((long)y & 0xFFFL) | ((long)z & 0x3FFFFFFL) << 12;
    }
    
    public static long getFlatIndex(final long packedPos) {
        return packedPos & 0xFFFFFFFFFFFFFFF0L;
    }
    
    @Override
    public BlockPos offset(final int dx, final int dy, final int dz) {
        return (dx == 0 && dy == 0 && dz == 0) ? this : new BlockPos(this.getX() + dx, this.getY() + dy, this.getZ() + dz);
    }
    
    public Vec3 getCenter() {
        return Vec3.atCenterOf(this);
    }
    
    public Vec3 getBottomCenter() {
        return Vec3.atBottomCenterOf(this);
    }
    
    @Override
    public BlockPos offset(final Vec3i vector) {
        return this.offset(vector.getX(), vector.getY(), vector.getZ());
    }
    
    @Override
    public BlockPos subtract(final Vec3i vector) {
        return this.offset(-vector.getX(), -vector.getY(), -vector.getZ());
    }
    
    @Override
    public BlockPos multiply(final int scalar) {
        if (scalar == 1) {
            return this;
        }
        return (scalar == 0) ? BlockPos.ZERO : new BlockPos(this.getX() * scalar, this.getY() * scalar, this.getZ() * scalar);
    }
    
    @Override
    public BlockPos above() {
        return new BlockPos(this.getX(), this.getY() + 1, this.getZ());
    }
    
    @Override
    public BlockPos above(final int distance) {
        return (distance == 0) ? this.immutable() : new BlockPos(this.getX(), this.getY() + distance, this.getZ());
    }
    
    @Override
    public BlockPos below() {
        return new BlockPos(this.getX(), this.getY() - 1, this.getZ());
    }
    
    @Override
    public BlockPos below(final int distance) {
        return (distance == 0) ? this.immutable() : new BlockPos(this.getX(), this.getY() - distance, this.getZ());
    }
    
    @Override
    public BlockPos north() {
        return new BlockPos(this.getX(), this.getY(), this.getZ() - 1);
    }
    
    @Override
    public BlockPos north(final int distance) {
        return (distance == 0) ? this.immutable() : new BlockPos(this.getX(), this.getY(), this.getZ() - distance);
    }
    
    @Override
    public BlockPos south() {
        return new BlockPos(this.getX(), this.getY(), this.getZ() + 1);
    }
    
    @Override
    public BlockPos south(final int distance) {
        return (distance == 0) ? this.immutable() : new BlockPos(this.getX(), this.getY(), this.getZ() + distance);
    }
    
    @Override
    public BlockPos west() {
        return new BlockPos(this.getX() - 1, this.getY(), this.getZ());
    }
    
    @Override
    public BlockPos west(final int distance) {
        return (distance == 0) ? this.immutable() : new BlockPos(this.getX() - distance, this.getY(), this.getZ());
    }
    
    @Override
    public BlockPos east() {
        return new BlockPos(this.getX() + 1, this.getY(), this.getZ());
    }
    
    @Override
    public BlockPos east(final int distance) {
        return (distance == 0) ? this.immutable() : new BlockPos(this.getX() + distance, this.getY(), this.getZ());
    }
    
    @Override
    public BlockPos relative(final Direction direction) {
        switch (direction) {
            case UP: {
                return new BlockPos(this.getX(), this.getY() + 1, this.getZ());
            }
            case DOWN: {
                return new BlockPos(this.getX(), this.getY() - 1, this.getZ());
            }
            case NORTH: {
                return new BlockPos(this.getX(), this.getY(), this.getZ() - 1);
            }
            case SOUTH: {
                return new BlockPos(this.getX(), this.getY(), this.getZ() + 1);
            }
            case WEST: {
                return new BlockPos(this.getX() - 1, this.getY(), this.getZ());
            }
            case EAST: {
                return new BlockPos(this.getX() + 1, this.getY(), this.getZ());
            }
            default: {
                return new BlockPos(this.getX() + direction.getStepX(), this.getY() + direction.getStepY(), this.getZ() + direction.getStepZ());
            }
        }
    }
    
    @Override
    public BlockPos relative(final Direction direction, final int distance) {
        return (distance == 0) ? this : new BlockPos(this.getX() + direction.getStepX() * distance, this.getY() + direction.getStepY() * distance, this.getZ() + direction.getStepZ() * distance);
    }
    
    @Override
    public BlockPos relative(final Direction.Axis axis, final int amount) {
        if (amount == 0) {
            return this;
        }
        final int i = (axis == Direction.Axis.X) ? amount : 0;
        final int i2 = (axis == Direction.Axis.Y) ? amount : 0;
        final int i3 = (axis == Direction.Axis.Z) ? amount : 0;
        return new BlockPos(this.getX() + i, this.getY() + i2, this.getZ() + i3);
    }
    
    public BlockPos rotate(final Rotation rotation) {
        return switch (rotation) {
            default -> throw new MatchException(null, null);
            case CLOCKWISE_90 -> new BlockPos(-this.getZ(), this.getY(), this.getX());
            case CLOCKWISE_180 -> new BlockPos(-this.getX(), this.getY(), -this.getZ());
            case COUNTERCLOCKWISE_90 -> new BlockPos(this.getZ(), this.getY(), -this.getX());
            case NONE -> this;
        };
    }
    
    @Override
    public BlockPos cross(final Vec3i vector) {
        return new BlockPos(this.getY() * vector.getZ() - this.getZ() * vector.getY(), this.getZ() * vector.getX() - this.getX() * vector.getZ(), this.getX() * vector.getY() - this.getY() * vector.getX());
    }
    
    public BlockPos atY(final int y) {
        return new BlockPos(this.getX(), y, this.getZ());
    }
    
    public BlockPos immutable() {
        return this;
    }
    
    public MutableBlockPos mutable() {
        return new MutableBlockPos(this.getX(), this.getY(), this.getZ());
    }
    
    public Vec3 clampLocationWithin(final Vec3 pos) {
        return new Vec3(Mth.clamp(pos.x, this.getX() + 1.0E-5f, this.getX() + 1.0 - 9.999999747378752E-6), Mth.clamp(pos.y, this.getY() + 1.0E-5f, this.getY() + 1.0 - 9.999999747378752E-6), Mth.clamp(pos.z, this.getZ() + 1.0E-5f, this.getZ() + 1.0 - 9.999999747378752E-6));
    }
    
    public static Iterable<BlockPos> randomInCube(final RandomSource random, final int amount, final BlockPos center, final int radius) {
        return randomBetweenClosed(random, amount, center.getX() - radius, center.getY() - radius, center.getZ() - radius, center.getX() + radius, center.getY() + radius, center.getZ() + radius);
    }
    
    @Deprecated
    public static Stream<BlockPos> squareOutSouthEast(final BlockPos pos) {
        return Stream.of(new BlockPos[] { pos, pos.south(), pos.east(), pos.south().east() });
    }
    
    public static Iterable<BlockPos> randomBetweenClosed(final RandomSource random, final int amount, final int minX, final int minY, final int minZ, final int maxX, final int maxY, final int maxZ) {
        final int i = maxX - minX + 1;
        final int i2 = maxY - minY + 1;
        final int i3 = maxZ - minZ + 1;
        return () -> new AbstractIterator<BlockPos>() {
            final MutableBlockPos nextPos;
            int counter;
            final /* synthetic */ int val$amount;
            final /* synthetic */ int val$minX;
            final /* synthetic */ RandomSource val$random;
            final /* synthetic */ int val$i;
            final /* synthetic */ int val$minY;
            final /* synthetic */ int val$i1;
            final /* synthetic */ int val$minZ;
            final /* synthetic */ int val$i2;
            
            {
                this.nextPos = new MutableBlockPos();
                this.counter = this.val$amount;
            }
            
            @Override
            protected BlockPos computeNext() {
                if (this.counter <= 0) {
                    return this.endOfData();
                }
                final BlockPos blockPos = this.nextPos.set(this.val$minX + this.val$random.nextInt(this.val$i), this.val$minY + this.val$random.nextInt(this.val$i1), this.val$minZ + this.val$random.nextInt(this.val$i2));
                --this.counter;
                return blockPos;
            }
        };
    }
    
    public static Iterable<BlockPos> withinManhattan(final BlockPos pos, final int xSize, final int ySize, final int zSize) {
        if (pos != IterateOutwardsCache.POS_ZERO) {
            return new LongList2BlockPosMutableIterable(pos, (xSize == 8 && ySize == 4 && zSize == 8) ? BlockPos.HOGLIN_PIGLIN_CACHE : BlockPos.ITERATE_OUTWARDS_CACHE.getOrCompute(xSize, ySize, zSize));
        }
        final int i = xSize + ySize + zSize;
        final int x1 = pos.getX();
        final int y1 = pos.getY();
        final int z = pos.getZ();
        return () -> new AbstractIterator<BlockPos>() {
            private final MutableBlockPos cursor;
            private int currentDepth;
            private int maxX;
            private int maxY;
            private int x;
            private int y;
            private boolean zMirror;
            final /* synthetic */ int val$z;
            final /* synthetic */ int val$i;
            final /* synthetic */ int val$xSize;
            final /* synthetic */ int val$ySize;
            final /* synthetic */ int val$zSize;
            final /* synthetic */ int val$x1;
            final /* synthetic */ int val$y1;
            
            {
                this.cursor = new MutableBlockPos();
            }
            
            @Override
            protected BlockPos computeNext() {
                if (this.zMirror) {
                    this.zMirror = false;
                    this.cursor.setZ(this.val$z - (this.cursor.getZ() - this.val$z));
                    return this.cursor;
                }
                BlockPos blockPos = null;
                while (blockPos == null) {
                    if (this.y > this.maxY) {
                        ++this.x;
                        if (this.x > this.maxX) {
                            ++this.currentDepth;
                            if (this.currentDepth > this.val$i) {
                                return this.endOfData();
                            }
                            this.maxX = Math.min(this.val$xSize, this.currentDepth);
                            this.x = -this.maxX;
                        }
                        this.maxY = Math.min(this.val$ySize, this.currentDepth - Math.abs(this.x));
                        this.y = -this.maxY;
                    }
                    final int i1 = this.x;
                    final int i2 = this.y;
                    final int i3 = this.currentDepth - Math.abs(i1) - Math.abs(i2);
                    if (i3 <= this.val$zSize) {
                        this.zMirror = (i3 != 0);
                        blockPos = this.cursor.set(this.val$x1 + i1, this.val$y1 + i2, this.val$z + i3);
                    }
                    ++this.y;
                }
                return blockPos;
            }
        };
    }
    
    public static Optional<BlockPos> findClosestMatch(final BlockPos pos, final int width, final int height, final Predicate<BlockPos> posFilter) {
        for (final BlockPos blockPos : withinManhattan(pos, width, height, width)) {
            if (posFilter.test(blockPos)) {
                return Optional.of(blockPos);
            }
        }
        return Optional.empty();
    }
    
    public static Stream<BlockPos> withinManhattanStream(final BlockPos pos, final int xSize, final int ySize, final int zSize) {
        return StreamSupport.stream(withinManhattan(pos, xSize, ySize, zSize).spliterator(), false);
    }
    
    public static Iterable<BlockPos> betweenClosed(final AABB box) {
        final BlockPos blockPos = containing(box.minX, box.minY, box.minZ);
        final BlockPos blockPos2 = containing(box.maxX, box.maxY, box.maxZ);
        return betweenClosed(blockPos, blockPos2);
    }
    
    public static Iterable<BlockPos> betweenClosed(final BlockPos pos1, final BlockPos pos2) {
        return betweenClosed(Math.min(pos1.getX(), pos2.getX()), Math.min(pos1.getY(), pos2.getY()), Math.min(pos1.getZ(), pos2.getZ()), Math.max(pos1.getX(), pos2.getX()), Math.max(pos1.getY(), pos2.getY()), Math.max(pos1.getZ(), pos2.getZ()));
    }
    
    public static Stream<BlockPos> betweenClosedStream(final BlockPos pos1, final BlockPos pos2) {
        return StreamSupport.stream(betweenClosed(pos1, pos2).spliterator(), false);
    }
    
    public static Stream<BlockPos> betweenClosedStream(final BoundingBox box) {
        return betweenClosedStream(Math.min(box.minX(), box.maxX()), Math.min(box.minY(), box.maxY()), Math.min(box.minZ(), box.maxZ()), Math.max(box.minX(), box.maxX()), Math.max(box.minY(), box.maxY()), Math.max(box.minZ(), box.maxZ()));
    }
    
    public static Stream<BlockPos> betweenClosedStream(final AABB aabb) {
        return betweenClosedStream(Mth.floor(aabb.minX), Mth.floor(aabb.minY), Mth.floor(aabb.minZ), Mth.floor(aabb.maxX), Mth.floor(aabb.maxY), Mth.floor(aabb.maxZ));
    }
    
    public static Stream<BlockPos> betweenClosedStream(final int minX, final int minY, final int minZ, final int maxX, final int maxY, final int maxZ) {
        return StreamSupport.stream(betweenClosed(minX, minY, minZ, maxX, maxY, maxZ).spliterator(), false);
    }
    
    public static Iterable<BlockPos> betweenClosed(final int minX, final int minY, final int minZ, final int maxX, final int maxY, final int maxZ) {
        final int i = maxX - minX + 1;
        final int i2 = maxY - minY + 1;
        final int i3 = maxZ - minZ + 1;
        final int i4 = i * i2 * i3;
        return () -> new AbstractIterator<BlockPos>() {
            private final MutableBlockPos cursor;
            private int index;
            final /* synthetic */ int val$i3;
            final /* synthetic */ int val$i;
            final /* synthetic */ int val$i1;
            final /* synthetic */ int val$minX;
            final /* synthetic */ int val$minY;
            final /* synthetic */ int val$minZ;
            
            {
                this.cursor = new MutableBlockPos();
            }
            
            @Override
            protected BlockPos computeNext() {
                if (this.index == this.val$i3) {
                    return this.endOfData();
                }
                final int i4 = this.index % this.val$i;
                final int i5 = this.index / this.val$i;
                final int i6 = i5 % this.val$i1;
                final int i7 = i5 / this.val$i1;
                ++this.index;
                return this.cursor.set(this.val$minX + i4, this.val$minY + i6, this.val$minZ + i7);
            }
        };
    }
    
    public static Iterable<MutableBlockPos> spiralAround(final BlockPos center, final int size, final Direction rotationDirection, final Direction expansionDirection) {
        Validate.validState(rotationDirection.getAxis() != expansionDirection.getAxis(), "The two directions cannot be on the same axis", new Object[0]);
        return () -> new AbstractIterator<MutableBlockPos>() {
            private final Direction[] directions;
            private final MutableBlockPos cursor;
            private final int legs;
            private int leg;
            private int legSize;
            private int legIndex;
            private int lastX;
            private int lastY;
            private int lastZ;
            final /* synthetic */ Direction val$rotationDirection;
            final /* synthetic */ Direction val$expansionDirection;
            final /* synthetic */ int val$size;
            
            {
                this.directions = new Direction[] { this.val$rotationDirection, this.val$expansionDirection, this.val$rotationDirection.getOpposite(), this.val$expansionDirection.getOpposite() };
                this.cursor = BlockPos.this.mutable().move(this.val$expansionDirection);
                this.legs = 4 * this.val$size;
                this.leg = -1;
                this.lastX = this.cursor.getX();
                this.lastY = this.cursor.getY();
                this.lastZ = this.cursor.getZ();
            }
            
            @Override
            protected MutableBlockPos computeNext() {
                this.cursor.set(this.lastX, this.lastY, this.lastZ).move(this.directions[(this.leg + 4) % 4]);
                this.lastX = this.cursor.getX();
                this.lastY = this.cursor.getY();
                this.lastZ = this.cursor.getZ();
                if (this.legIndex >= this.legSize) {
                    if (this.leg >= this.legs) {
                        return this.endOfData();
                    }
                    ++this.leg;
                    this.legIndex = 0;
                    this.legSize = this.leg / 2 + 1;
                }
                ++this.legIndex;
                return this.cursor;
            }
        };
    }
    
    public static int breadthFirstTraversal(final BlockPos startPos, final int radius, final int maxBlocks, final BiConsumer<BlockPos, Consumer<BlockPos>> childrenGetter, final Function<BlockPos, TraversalNodeStatus> action) {
        final Queue<Pair<BlockPos, Integer>> queue = new ArrayDeque<Pair<BlockPos, Integer>>();
        final LongSet set = new LongOpenHashSet();
        queue.add(Pair.of(startPos, 0));
        int i = 0;
        while (!queue.isEmpty()) {
            final Pair<BlockPos, Integer> pair = queue.poll();
            final BlockPos blockPos = pair.getLeft();
            final int right = pair.getRight();
            final long packedBlockPos = blockPos.asLong();
            if (set.add(packedBlockPos)) {
                final TraversalNodeStatus traversalNodeStatus = action.apply(blockPos);
                if (traversalNodeStatus == TraversalNodeStatus.SKIP) {
                    continue;
                }
                if (traversalNodeStatus == TraversalNodeStatus.STOP) {
                    break;
                }
                if (++i >= maxBlocks) {
                    return i;
                }
                if (right >= radius) {
                    continue;
                }
                childrenGetter.accept(blockPos, pos -> queue.add(Pair.of(pos, right + 1)));
            }
        }
        return i;
    }
    
    public static Iterable<BlockPos> betweenCornersInDirection(final AABB aabb, final Vec3 direction) {
        final Vec3 minPosition = aabb.getMinPosition();
        final int floor = Mth.floor(minPosition.x());
        final int floor2 = Mth.floor(minPosition.y());
        final int floor3 = Mth.floor(minPosition.z());
        final Vec3 maxPosition = aabb.getMaxPosition();
        final int floor4 = Mth.floor(maxPosition.x());
        final int floor5 = Mth.floor(maxPosition.y());
        final int floor6 = Mth.floor(maxPosition.z());
        return betweenCornersInDirection(floor, floor2, floor3, floor4, floor5, floor6, direction);
    }
    
    public static Iterable<BlockPos> betweenCornersInDirection(final BlockPos pos1, final BlockPos pos2, final Vec3 direction) {
        return betweenCornersInDirection(pos1.getX(), pos1.getY(), pos1.getZ(), pos2.getX(), pos2.getY(), pos2.getZ(), direction);
    }
    
    public static Iterable<BlockPos> betweenCornersInDirection(final int x1, final int y1, final int z1, final int x2, final int y2, final int z2, final Vec3 direction) {
        final int min = Math.min(x1, x2);
        final int min2 = Math.min(y1, y2);
        final int min3 = Math.min(z1, z2);
        final int max = Math.max(x1, x2);
        final int max2 = Math.max(y1, y2);
        final int max3 = Math.max(z1, z2);
        final int i = max - min;
        final int i2 = max2 - min2;
        final int i3 = max3 - min3;
        final int i4 = (direction.x >= 0.0) ? min : max;
        final int i5 = (direction.y >= 0.0) ? min2 : max2;
        final int i6 = (direction.z >= 0.0) ? min3 : max3;
        final Direction.Axis[] list = Direction.axisStepOrder(direction);
        final Direction.Axis axis = list[0];
        final Direction.Axis axis2 = list[1];
        final Direction.Axis axis3 = list[2];
        final Direction direction2 = (direction.get(axis) >= 0.0) ? axis.getPositive() : axis.getNegative();
        final Direction direction3 = (direction.get(axis2) >= 0.0) ? axis2.getPositive() : axis2.getNegative();
        final Direction direction4 = (direction.get(axis3) >= 0.0) ? axis3.getPositive() : axis3.getNegative();
        final int i7 = axis.choose(i, i2, i3);
        final int i8 = axis2.choose(i, i2, i3);
        final int i9 = axis3.choose(i, i2, i3);
        return () -> new AbstractIterator<BlockPos>() {
            private final MutableBlockPos cursor;
            private int firstIndex;
            private int secondIndex;
            private int thirdIndex;
            private boolean end;
            private final int firstDirX;
            private final int firstDirY;
            private final int firstDirZ;
            private final int secondDirX;
            private final int secondDirY;
            private final int secondDirZ;
            private final int thirdDirX;
            private final int thirdDirY;
            private final int thirdDirZ;
            final /* synthetic */ Direction val$direction1;
            final /* synthetic */ Direction val$direction2;
            final /* synthetic */ Direction val$direction3;
            final /* synthetic */ int val$i3;
            final /* synthetic */ int val$i4;
            final /* synthetic */ int val$i5;
            final /* synthetic */ int val$i8;
            final /* synthetic */ int val$i7;
            final /* synthetic */ int val$i6;
            
            {
                this.cursor = new MutableBlockPos();
                this.firstDirX = this.val$direction1.getStepX();
                this.firstDirY = this.val$direction1.getStepY();
                this.firstDirZ = this.val$direction1.getStepZ();
                this.secondDirX = this.val$direction2.getStepX();
                this.secondDirY = this.val$direction2.getStepY();
                this.secondDirZ = this.val$direction2.getStepZ();
                this.thirdDirX = this.val$direction3.getStepX();
                this.thirdDirY = this.val$direction3.getStepY();
                this.thirdDirZ = this.val$direction3.getStepZ();
            }
            
            @Override
            protected BlockPos computeNext() {
                if (this.end) {
                    return this.endOfData();
                }
                this.cursor.set(this.val$i3 + this.firstDirX * this.firstIndex + this.secondDirX * this.secondIndex + this.thirdDirX * this.thirdIndex, this.val$i4 + this.firstDirY * this.firstIndex + this.secondDirY * this.secondIndex + this.thirdDirY * this.thirdIndex, this.val$i5 + this.firstDirZ * this.firstIndex + this.secondDirZ * this.secondIndex + this.thirdDirZ * this.thirdIndex);
                if (this.thirdIndex < this.val$i8) {
                    ++this.thirdIndex;
                }
                else if (this.secondIndex < this.val$i7) {
                    ++this.secondIndex;
                    this.thirdIndex = 0;
                }
                else if (this.firstIndex < this.val$i6) {
                    ++this.firstIndex;
                    this.thirdIndex = 0;
                    this.secondIndex = 0;
                }
                else {
                    this.end = true;
                }
                return this.cursor;
            }
        };
    }
    
    static {
        CODEC = Codec.INT_STREAM.comapFlatMap(positions -> Util.fixedSize(positions, 3).map(positions1 -> new BlockPos(positions1[0], positions1[1], positions1[2])), pos -> IntStream.of(pos.getX(), pos.getY(), pos.getZ())).stable();
        STREAM_CODEC = new StreamCodec<ByteBuf, BlockPos>() {
            @Override
            public BlockPos decode(final ByteBuf buffer) {
                return FriendlyByteBuf.readBlockPos(buffer);
            }
            
            @Override
            public void encode(final ByteBuf buffer, final BlockPos value) {
                FriendlyByteBuf.writeBlockPos(buffer, value);
            }
        };
        ZERO = new BlockPos(0, 0, 0);
        ITERATE_OUTWARDS_CACHE = new IterateOutwardsCache(50);
        HOGLIN_PIGLIN_CACHE = BlockPos.ITERATE_OUTWARDS_CACHE.getOrCompute(8, 4, 8);
    }
    
    public static class MutableBlockPos extends BlockPos
    {
        public MutableBlockPos() {
            this(0, 0, 0);
        }
        
        public MutableBlockPos(final int x, final int y, final int z) {
            super(x, y, z);
        }
        
        public MutableBlockPos(final double x, final double y, final double z) {
            this(Mth.floor(x), Mth.floor(y), Mth.floor(z));
        }
        
        @Override
        public BlockPos offset(final int dx, final int dy, final int dz) {
            return super.offset(dx, dy, dz).immutable();
        }
        
        @Override
        public BlockPos multiply(final int scalar) {
            return super.multiply(scalar).immutable();
        }
        
        @Override
        public BlockPos relative(final Direction direction, final int distance) {
            return super.relative(direction, distance).immutable();
        }
        
        @Override
        public BlockPos relative(final Direction.Axis axis, final int amount) {
            return super.relative(axis, amount).immutable();
        }
        
        @Override
        public BlockPos rotate(final Rotation rotation) {
            return super.rotate(rotation).immutable();
        }
        
        public MutableBlockPos set(final int x, final int y, final int z) {
            super.x = x;
            super.y = y;
            super.z = z;
            return this;
        }
        
        public MutableBlockPos set(final double x, final double y, final double z) {
            return this.set(Mth.floor(x), Mth.floor(y), Mth.floor(z));
        }
        
        public MutableBlockPos set(final Vec3i pos) {
            return this.set(pos.getX(), pos.getY(), pos.getZ());
        }
        
        public MutableBlockPos set(final long packedPos) {
            return this.set(BlockPos.getX(packedPos), BlockPos.getY(packedPos), BlockPos.getZ(packedPos));
        }
        
        public MutableBlockPos set(final AxisCycle cycle, final int x, final int y, final int z) {
            return this.set(cycle.cycle(x, y, z, Direction.Axis.X), cycle.cycle(x, y, z, Direction.Axis.Y), cycle.cycle(x, y, z, Direction.Axis.Z));
        }
        
        public MutableBlockPos setWithOffset(final Vec3i pos, final Direction direction) {
            return this.set(pos.getX() + direction.getStepX(), pos.getY() + direction.getStepY(), pos.getZ() + direction.getStepZ());
        }
        
        public MutableBlockPos setWithOffset(final Vec3i pos, final int offsetX, final int offsetY, final int offsetZ) {
            return this.set(pos.getX() + offsetX, pos.getY() + offsetY, pos.getZ() + offsetZ);
        }
        
        public MutableBlockPos setWithOffset(final Vec3i pos, final Vec3i offset) {
            return this.set(pos.getX() + offset.getX(), pos.getY() + offset.getY(), pos.getZ() + offset.getZ());
        }
        
        public MutableBlockPos move(final Direction direction) {
            return this.move(direction, 1);
        }
        
        public MutableBlockPos move(final Direction direction, final int n) {
            return this.set(this.getX() + direction.getStepX() * n, this.getY() + direction.getStepY() * n, this.getZ() + direction.getStepZ() * n);
        }
        
        public MutableBlockPos move(final int x, final int y, final int z) {
            return this.set(this.getX() + x, this.getY() + y, this.getZ() + z);
        }
        
        public MutableBlockPos move(final Vec3i offset) {
            return this.set(this.getX() + offset.getX(), this.getY() + offset.getY(), this.getZ() + offset.getZ());
        }
        
        public MutableBlockPos clamp(final Direction.Axis axis, final int min, final int max) {
            return switch (axis) {
                default -> throw new MatchException(null, null);
                case X -> this.set(Mth.clamp(this.getX(), min, max), this.getY(), this.getZ());
                case Y -> this.set(this.getX(), Mth.clamp(this.getY(), min, max), this.getZ());
                case Z -> this.set(this.getX(), this.getY(), Mth.clamp(this.getZ(), min, max));
            };
        }
        
        public MutableBlockPos setX(final int x) {
            super.x = x;
            return this;
        }
        
        public MutableBlockPos setY(final int y) {
            super.y = y;
            return this;
        }
        
        public MutableBlockPos setZ(final int z) {
            super.z = z;
            return this;
        }
        
        @Override
        public BlockPos immutable() {
            return new BlockPos(this);
        }
    }
    
    public enum TraversalNodeStatus
    {
        ACCEPT, 
        SKIP, 
        STOP;
    }
}
