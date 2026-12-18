/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.core;

import com.google.common.collect.AbstractIterator;
import com.mojang.serialization.Codec;
import com.universeprojects.util.collection.iterable.IterateOutwardsCache;
import com.universeprojects.util.collection.iterable.LongList2BlockPosMutableIterable;
import io.netty.buffer.ByteBuf;
import it.unimi.dsi.fastutil.longs.LongList;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayDeque;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import javax.annotation.concurrent.Immutable;
import net.minecraft.core.AxisCycle;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.Vec3i;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.apache.commons.lang3.Validate;
import org.apache.commons.lang3.tuple.Pair;

@Immutable
public class BlockPos
extends Vec3i {
    public static final Codec<BlockPos> CODEC = Codec.INT_STREAM.comapFlatMap(positions -> Util.fixedSize(positions, 3).map(positions1 -> new BlockPos(positions1[0], positions1[1], positions1[2])), pos -> IntStream.of(pos.getX(), pos.getY(), pos.getZ())).stable();
    public static final StreamCodec<ByteBuf, BlockPos> STREAM_CODEC = new StreamCodec<ByteBuf, BlockPos>(){
        private static transient /* synthetic */ String SuiJGQDzNE = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        @Override
        public BlockPos decode(ByteBuf buffer) {
            return FriendlyByteBuf.readBlockPos(buffer);
        }

        @Override
        public void encode(ByteBuf buffer, BlockPos value) {
            FriendlyByteBuf.writeBlockPos(buffer, value);
        }
    };
    public static final BlockPos ZERO = new BlockPos(0, 0, 0);
    public static final int PACKED_HORIZONTAL_LENGTH = 26;
    public static final int PACKED_Y_LENGTH = 12;
    private static final long PACKED_X_MASK = 0x3FFFFFFL;
    private static final long PACKED_Y_MASK = 4095L;
    private static final long PACKED_Z_MASK = 0x3FFFFFFL;
    private static final int Y_OFFSET = 0;
    private static final int Z_OFFSET = 12;
    private static final int X_OFFSET = 38;
    public static final int MAX_HORIZONTAL_COORDINATE = 0x1FFFFFF;
    private static final IterateOutwardsCache ITERATE_OUTWARDS_CACHE = new IterateOutwardsCache(50);
    private static final LongList HOGLIN_PIGLIN_CACHE = ITERATE_OUTWARDS_CACHE.getOrCompute(8, 4, 8);
    private static transient /* synthetic */ String naIhKNJilc = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public BlockPos(int x, int y, int z) {
        super(x, y, z);
    }

    public BlockPos(Vec3i vector) {
        this(vector.getX(), vector.getY(), vector.getZ());
    }

    public static long getAdjacent(int baseX, int baseY, int baseZ, Direction direction) {
        return BlockPos.asLong(baseX + direction.getStepX(), baseY + direction.getStepY(), baseZ + direction.getStepZ());
    }

    public static long offset(long pos, Direction direction) {
        return BlockPos.offset(pos, direction.getStepX(), direction.getStepY(), direction.getStepZ());
    }

    public static long offset(long pos, int dx, int dy, int dz) {
        return BlockPos.asLong((int)(pos >> 38) + dx, (int)(pos << 52 >> 52) + dy, (int)(pos << 26 >> 38) + dz);
    }

    public static int getX(long packedPos) {
        return (int)(packedPos >> 38);
    }

    public static int getY(long packedPos) {
        return (int)(packedPos << 52 >> 52);
    }

    public static int getZ(long packedPos) {
        return (int)(packedPos << 26 >> 38);
    }

    public static BlockPos of(long packedPos) {
        return new BlockPos((int)(packedPos >> 38), (int)(packedPos << 52 >> 52), (int)(packedPos << 26 >> 38));
    }

    public static BlockPos containing(double x, double y, double z) {
        return new BlockPos(Mth.floor(x), Mth.floor(y), Mth.floor(z));
    }

    public static BlockPos containing(Position position) {
        return BlockPos.containing(position.x(), position.y(), position.z());
    }

    public static BlockPos min(BlockPos pos1, BlockPos pos2) {
        return new BlockPos(Math.min(pos1.getX(), pos2.getX()), Math.min(pos1.getY(), pos2.getY()), Math.min(pos1.getZ(), pos2.getZ()));
    }

    public static BlockPos max(BlockPos pos1, BlockPos pos2) {
        return new BlockPos(Math.max(pos1.getX(), pos2.getX()), Math.max(pos1.getY(), pos2.getY()), Math.max(pos1.getZ(), pos2.getZ()));
    }

    public long asLong() {
        return BlockPos.asLong(this.getX(), this.getY(), this.getZ());
    }

    public static long asLong(int x, int y, int z) {
        return ((long)x & 0x3FFFFFFL) << 38 | (long)y & 0xFFFL | ((long)z & 0x3FFFFFFL) << 12;
    }

    public static long getFlatIndex(long packedPos) {
        return packedPos & 0xFFFFFFFFFFFFFFF0L;
    }

    @Override
    public BlockPos offset(int dx, int dy, int dz) {
        return dx == 0 && dy == 0 && dz == 0 ? this : new BlockPos(this.getX() + dx, this.getY() + dy, this.getZ() + dz);
    }

    public Vec3 getCenter() {
        return Vec3.atCenterOf(this);
    }

    public Vec3 getBottomCenter() {
        return Vec3.atBottomCenterOf(this);
    }

    @Override
    public BlockPos offset(Vec3i vector) {
        return this.offset(vector.getX(), vector.getY(), vector.getZ());
    }

    @Override
    public BlockPos subtract(Vec3i vector) {
        return this.offset(-vector.getX(), -vector.getY(), -vector.getZ());
    }

    @Override
    public BlockPos multiply(int scalar) {
        if (scalar == 1) {
            return this;
        }
        return scalar == 0 ? ZERO : new BlockPos(this.getX() * scalar, this.getY() * scalar, this.getZ() * scalar);
    }

    @Override
    public BlockPos above() {
        return new BlockPos(this.getX(), this.getY() + 1, this.getZ());
    }

    @Override
    public BlockPos above(int distance) {
        return distance == 0 ? this.immutable() : new BlockPos(this.getX(), this.getY() + distance, this.getZ());
    }

    @Override
    public BlockPos below() {
        return new BlockPos(this.getX(), this.getY() - 1, this.getZ());
    }

    @Override
    public BlockPos below(int distance) {
        return distance == 0 ? this.immutable() : new BlockPos(this.getX(), this.getY() - distance, this.getZ());
    }

    @Override
    public BlockPos north() {
        return new BlockPos(this.getX(), this.getY(), this.getZ() - 1);
    }

    @Override
    public BlockPos north(int distance) {
        return distance == 0 ? this.immutable() : new BlockPos(this.getX(), this.getY(), this.getZ() - distance);
    }

    @Override
    public BlockPos south() {
        return new BlockPos(this.getX(), this.getY(), this.getZ() + 1);
    }

    @Override
    public BlockPos south(int distance) {
        return distance == 0 ? this.immutable() : new BlockPos(this.getX(), this.getY(), this.getZ() + distance);
    }

    @Override
    public BlockPos west() {
        return new BlockPos(this.getX() - 1, this.getY(), this.getZ());
    }

    @Override
    public BlockPos west(int distance) {
        return distance == 0 ? this.immutable() : new BlockPos(this.getX() - distance, this.getY(), this.getZ());
    }

    @Override
    public BlockPos east() {
        return new BlockPos(this.getX() + 1, this.getY(), this.getZ());
    }

    @Override
    public BlockPos east(int distance) {
        return distance == 0 ? this.immutable() : new BlockPos(this.getX() + distance, this.getY(), this.getZ());
    }

    @Override
    public BlockPos relative(Direction direction) {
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
        }
        return new BlockPos(this.getX() + direction.getStepX(), this.getY() + direction.getStepY(), this.getZ() + direction.getStepZ());
    }

    @Override
    public BlockPos relative(Direction direction, int distance) {
        return distance == 0 ? this : new BlockPos(this.getX() + direction.getStepX() * distance, this.getY() + direction.getStepY() * distance, this.getZ() + direction.getStepZ() * distance);
    }

    @Override
    public BlockPos relative(Direction.Axis axis, int amount) {
        if (amount == 0) {
            return this;
        }
        int i = axis == Direction.Axis.X ? amount : 0;
        int i1 = axis == Direction.Axis.Y ? amount : 0;
        int i2 = axis == Direction.Axis.Z ? amount : 0;
        return new BlockPos(this.getX() + i, this.getY() + i1, this.getZ() + i2);
    }

    public BlockPos rotate(Rotation rotation) {
        return switch (rotation) {
            default -> throw new MatchException(null, null);
            case Rotation.CLOCKWISE_90 -> new BlockPos(-this.getZ(), this.getY(), this.getX());
            case Rotation.CLOCKWISE_180 -> new BlockPos(-this.getX(), this.getY(), -this.getZ());
            case Rotation.COUNTERCLOCKWISE_90 -> new BlockPos(this.getZ(), this.getY(), -this.getX());
            case Rotation.NONE -> this;
        };
    }

    @Override
    public BlockPos cross(Vec3i vector) {
        return new BlockPos(this.getY() * vector.getZ() - this.getZ() * vector.getY(), this.getZ() * vector.getX() - this.getX() * vector.getZ(), this.getX() * vector.getY() - this.getY() * vector.getX());
    }

    public BlockPos atY(int y) {
        return new BlockPos(this.getX(), y, this.getZ());
    }

    public BlockPos immutable() {
        return this;
    }

    public MutableBlockPos mutable() {
        return new MutableBlockPos(this.getX(), this.getY(), this.getZ());
    }

    public Vec3 clampLocationWithin(Vec3 pos) {
        return new Vec3(Mth.clamp(pos.x, (double)((float)this.getX() + 1.0E-5f), (double)this.getX() + 1.0 - (double)1.0E-5f), Mth.clamp(pos.y, (double)((float)this.getY() + 1.0E-5f), (double)this.getY() + 1.0 - (double)1.0E-5f), Mth.clamp(pos.z, (double)((float)this.getZ() + 1.0E-5f), (double)this.getZ() + 1.0 - (double)1.0E-5f));
    }

    public static Iterable<BlockPos> randomInCube(RandomSource random, int amount, BlockPos center, int radius) {
        return BlockPos.randomBetweenClosed(random, amount, center.getX() - radius, center.getY() - radius, center.getZ() - radius, center.getX() + radius, center.getY() + radius, center.getZ() + radius);
    }

    @Deprecated
    public static Stream<BlockPos> squareOutSouthEast(BlockPos pos) {
        return Stream.of(pos, pos.south(), pos.east(), pos.south().east());
    }

    public static Iterable<BlockPos> randomBetweenClosed(final RandomSource random, final int amount, final int minX, final int minY, final int minZ, int maxX, int maxY, int maxZ) {
        final int i = maxX - minX + 1;
        final int i1 = maxY - minY + 1;
        final int i2 = maxZ - minZ + 1;
        return () -> new AbstractIterator<BlockPos>(){
            final MutableBlockPos nextPos = new MutableBlockPos();
            int counter = amount;
            private static transient /* synthetic */ String vmLEwFskCh = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            protected BlockPos computeNext() {
                if (this.counter <= 0) {
                    return (BlockPos)this.endOfData();
                }
                MutableBlockPos blockPos = this.nextPos.set(minX + random.nextInt(i), minY + random.nextInt(i1), minZ + random.nextInt(i2));
                --this.counter;
                return blockPos;
            }
        };
    }

    public static Iterable<BlockPos> withinManhattan(BlockPos pos, final int xSize, final int ySize, final int zSize) {
        if (pos != IterateOutwardsCache.POS_ZERO) {
            return new LongList2BlockPosMutableIterable(pos, xSize == 8 && ySize == 4 && zSize == 8 ? HOGLIN_PIGLIN_CACHE : ITERATE_OUTWARDS_CACHE.getOrCompute(xSize, ySize, zSize));
        }
        final int i = xSize + ySize + zSize;
        final int x1 = pos.getX();
        final int y1 = pos.getY();
        final int z = pos.getZ();
        return () -> new AbstractIterator<BlockPos>(){
            private final MutableBlockPos cursor = new MutableBlockPos();
            private int currentDepth;
            private int maxX;
            private int maxY;
            private int x;
            private int y;
            private boolean zMirror;
            private static transient /* synthetic */ String cqeXkSqGWN = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            protected BlockPos computeNext() {
                if (this.zMirror) {
                    this.zMirror = false;
                    this.cursor.setZ(z - (this.cursor.getZ() - z));
                    return this.cursor;
                }
                MutableBlockPos blockPos = null;
                while (blockPos == null) {
                    if (this.y > this.maxY) {
                        ++this.x;
                        if (this.x > this.maxX) {
                            ++this.currentDepth;
                            if (this.currentDepth > i) {
                                return (BlockPos)this.endOfData();
                            }
                            this.maxX = Math.min(xSize, this.currentDepth);
                            this.x = -this.maxX;
                        }
                        this.maxY = Math.min(ySize, this.currentDepth - Math.abs(this.x));
                        this.y = -this.maxY;
                    }
                    int i1 = this.x;
                    int i2 = this.y;
                    int i3 = this.currentDepth - Math.abs(i1) - Math.abs(i2);
                    if (i3 <= zSize) {
                        this.zMirror = i3 != 0;
                        blockPos = this.cursor.set(x1 + i1, y1 + i2, z + i3);
                    }
                    ++this.y;
                }
                return blockPos;
            }
        };
    }

    public static Optional<BlockPos> findClosestMatch(BlockPos pos, int width, int height, Predicate<BlockPos> posFilter) {
        for (BlockPos blockPos : BlockPos.withinManhattan(pos, width, height, width)) {
            if (!posFilter.test(blockPos)) continue;
            return Optional.of(blockPos);
        }
        return Optional.empty();
    }

    public static Stream<BlockPos> withinManhattanStream(BlockPos pos, int xSize, int ySize, int zSize) {
        return StreamSupport.stream(BlockPos.withinManhattan(pos, xSize, ySize, zSize).spliterator(), false);
    }

    public static Iterable<BlockPos> betweenClosed(AABB box) {
        BlockPos blockPos = BlockPos.containing(box.minX, box.minY, box.minZ);
        BlockPos blockPos1 = BlockPos.containing(box.maxX, box.maxY, box.maxZ);
        return BlockPos.betweenClosed(blockPos, blockPos1);
    }

    public static Iterable<BlockPos> betweenClosed(BlockPos pos1, BlockPos pos2) {
        return BlockPos.betweenClosed(Math.min(pos1.getX(), pos2.getX()), Math.min(pos1.getY(), pos2.getY()), Math.min(pos1.getZ(), pos2.getZ()), Math.max(pos1.getX(), pos2.getX()), Math.max(pos1.getY(), pos2.getY()), Math.max(pos1.getZ(), pos2.getZ()));
    }

    public static Stream<BlockPos> betweenClosedStream(BlockPos pos1, BlockPos pos2) {
        return StreamSupport.stream(BlockPos.betweenClosed(pos1, pos2).spliterator(), false);
    }

    public static Stream<BlockPos> betweenClosedStream(BoundingBox box) {
        return BlockPos.betweenClosedStream(Math.min(box.minX(), box.maxX()), Math.min(box.minY(), box.maxY()), Math.min(box.minZ(), box.maxZ()), Math.max(box.minX(), box.maxX()), Math.max(box.minY(), box.maxY()), Math.max(box.minZ(), box.maxZ()));
    }

    public static Stream<BlockPos> betweenClosedStream(AABB aabb) {
        return BlockPos.betweenClosedStream(Mth.floor(aabb.minX), Mth.floor(aabb.minY), Mth.floor(aabb.minZ), Mth.floor(aabb.maxX), Mth.floor(aabb.maxY), Mth.floor(aabb.maxZ));
    }

    public static Stream<BlockPos> betweenClosedStream(int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
        return StreamSupport.stream(BlockPos.betweenClosed(minX, minY, minZ, maxX, maxY, maxZ).spliterator(), false);
    }

    public static Iterable<BlockPos> betweenClosed(final int minX, final int minY, final int minZ, int maxX, int maxY, int maxZ) {
        final int i = maxX - minX + 1;
        final int i1 = maxY - minY + 1;
        int i2 = maxZ - minZ + 1;
        final int i3 = i * i1 * i2;
        return () -> new AbstractIterator<BlockPos>(){
            private final MutableBlockPos cursor = new MutableBlockPos();
            private int index;
            private static transient /* synthetic */ String EybhiaYkTe = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            protected BlockPos computeNext() {
                if (this.index == i3) {
                    return (BlockPos)this.endOfData();
                }
                int i4 = this.index % i;
                int i5 = this.index / i;
                int i6 = i5 % i1;
                int i7 = i5 / i1;
                ++this.index;
                return this.cursor.set(minX + i4, minY + i6, minZ + i7);
            }
        };
    }

    public static Iterable<MutableBlockPos> spiralAround(final BlockPos center, final int size, final Direction rotationDirection, final Direction expansionDirection) {
        Validate.validState(rotationDirection.getAxis() != expansionDirection.getAxis(), "The two directions cannot be on the same axis", new Object[0]);
        return () -> new AbstractIterator<MutableBlockPos>(){
            private final Direction[] directions;
            private final MutableBlockPos cursor;
            private final int legs;
            private int leg;
            private int legSize;
            private int legIndex;
            private int lastX;
            private int lastY;
            private int lastZ;
            private static transient /* synthetic */ String PjGNQprScy = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";
            {
                this.directions = new Direction[]{rotationDirection, expansionDirection, rotationDirection.getOpposite(), expansionDirection.getOpposite()};
                this.cursor = center.mutable().move(expansionDirection);
                this.legs = 4 * size;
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
                        return (MutableBlockPos)this.endOfData();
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

    public static int breadthFirstTraversal(BlockPos startPos, int radius, int maxBlocks, BiConsumer<BlockPos, Consumer<BlockPos>> childrenGetter, Function<BlockPos, TraversalNodeStatus> action) {
        ArrayDeque<Pair<BlockPos, Integer>> queue = new ArrayDeque<Pair<BlockPos, Integer>>();
        LongOpenHashSet set = new LongOpenHashSet();
        queue.add(Pair.of(startPos, 0));
        int i = 0;
        while (!queue.isEmpty()) {
            TraversalNodeStatus traversalNodeStatus;
            Pair pair = (Pair)queue.poll();
            BlockPos blockPos = (BlockPos)pair.getLeft();
            int right = (Integer)pair.getRight();
            long packedBlockPos = blockPos.asLong();
            if (!set.add(packedBlockPos) || (traversalNodeStatus = action.apply(blockPos)) == TraversalNodeStatus.SKIP) continue;
            if (traversalNodeStatus == TraversalNodeStatus.STOP) break;
            if (++i >= maxBlocks) {
                return i;
            }
            if (right >= radius) continue;
            childrenGetter.accept(blockPos, pos -> queue.add(Pair.of(pos, right + 1)));
        }
        return i;
    }

    public static Iterable<BlockPos> betweenCornersInDirection(AABB aabb, Vec3 direction) {
        Vec3 minPosition = aabb.getMinPosition();
        int floor = Mth.floor(minPosition.x());
        int floor1 = Mth.floor(minPosition.y());
        int floor2 = Mth.floor(minPosition.z());
        Vec3 maxPosition = aabb.getMaxPosition();
        int floor3 = Mth.floor(maxPosition.x());
        int floor4 = Mth.floor(maxPosition.y());
        int floor5 = Mth.floor(maxPosition.z());
        return BlockPos.betweenCornersInDirection(floor, floor1, floor2, floor3, floor4, floor5, direction);
    }

    public static Iterable<BlockPos> betweenCornersInDirection(BlockPos pos1, BlockPos pos2, Vec3 direction) {
        return BlockPos.betweenCornersInDirection(pos1.getX(), pos1.getY(), pos1.getZ(), pos2.getX(), pos2.getY(), pos2.getZ(), direction);
    }

    public static Iterable<BlockPos> betweenCornersInDirection(int x1, int y1, int z1, int x2, int y2, int z2, Vec3 direction) {
        int min = Math.min(x1, x2);
        int min1 = Math.min(y1, y2);
        int min2 = Math.min(z1, z2);
        int max = Math.max(x1, x2);
        int max1 = Math.max(y1, y2);
        int max2 = Math.max(z1, z2);
        int i = max - min;
        int i1 = max1 - min1;
        int i2 = max2 - min2;
        final int i3 = direction.x >= 0.0 ? min : max;
        final int i4 = direction.y >= 0.0 ? min1 : max1;
        final int i5 = direction.z >= 0.0 ? min2 : max2;
        Direction.Axis[] list = Direction.axisStepOrder(direction);
        Direction.Axis axis = list[0];
        Direction.Axis axis1 = list[1];
        Direction.Axis axis2 = list[2];
        final Direction direction1 = direction.get(axis) >= 0.0 ? axis.getPositive() : axis.getNegative();
        final Direction direction2 = direction.get(axis1) >= 0.0 ? axis1.getPositive() : axis1.getNegative();
        final Direction direction3 = direction.get(axis2) >= 0.0 ? axis2.getPositive() : axis2.getNegative();
        final int i6 = axis.choose(i, i1, i2);
        final int i7 = axis1.choose(i, i1, i2);
        final int i8 = axis2.choose(i, i1, i2);
        return () -> new AbstractIterator<BlockPos>(){
            private final MutableBlockPos cursor = new MutableBlockPos();
            private int firstIndex;
            private int secondIndex;
            private int thirdIndex;
            private boolean end;
            private final int firstDirX = direction1.getStepX();
            private final int firstDirY = direction1.getStepY();
            private final int firstDirZ = direction1.getStepZ();
            private final int secondDirX = direction2.getStepX();
            private final int secondDirY = direction2.getStepY();
            private final int secondDirZ = direction2.getStepZ();
            private final int thirdDirX = direction3.getStepX();
            private final int thirdDirY = direction3.getStepY();
            private final int thirdDirZ = direction3.getStepZ();
            private static transient /* synthetic */ String lHglwaSmuT = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            protected BlockPos computeNext() {
                if (this.end) {
                    return (BlockPos)this.endOfData();
                }
                this.cursor.set(i3 + this.firstDirX * this.firstIndex + this.secondDirX * this.secondIndex + this.thirdDirX * this.thirdIndex, i4 + this.firstDirY * this.firstIndex + this.secondDirY * this.secondIndex + this.thirdDirY * this.thirdIndex, i5 + this.firstDirZ * this.firstIndex + this.secondDirZ * this.secondIndex + this.thirdDirZ * this.thirdIndex);
                if (this.thirdIndex < i8) {
                    ++this.thirdIndex;
                } else if (this.secondIndex < i7) {
                    ++this.secondIndex;
                    this.thirdIndex = 0;
                } else if (this.firstIndex < i6) {
                    ++this.firstIndex;
                    this.thirdIndex = 0;
                    this.secondIndex = 0;
                } else {
                    this.end = true;
                }
                return this.cursor;
            }
        };
    }

    public static class MutableBlockPos
    extends BlockPos {
        private static transient /* synthetic */ String nJtmLDXTfC = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public MutableBlockPos() {
            this(0, 0, 0);
        }

        public MutableBlockPos(int x, int y, int z) {
            super(x, y, z);
        }

        public MutableBlockPos(double x, double y, double z) {
            this(Mth.floor(x), Mth.floor(y), Mth.floor(z));
        }

        @Override
        public BlockPos offset(int dx, int dy, int dz) {
            return super.offset(dx, dy, dz).immutable();
        }

        @Override
        public BlockPos multiply(int scalar) {
            return super.multiply(scalar).immutable();
        }

        @Override
        public BlockPos relative(Direction direction, int distance) {
            return super.relative(direction, distance).immutable();
        }

        @Override
        public BlockPos relative(Direction.Axis axis, int amount) {
            return super.relative(axis, amount).immutable();
        }

        @Override
        public BlockPos rotate(Rotation rotation) {
            return super.rotate(rotation).immutable();
        }

        public MutableBlockPos set(int x, int y, int z) {
            this.x = x;
            this.y = y;
            this.z = z;
            return this;
        }

        public MutableBlockPos set(double x, double y, double z) {
            return this.set(Mth.floor(x), Mth.floor(y), Mth.floor(z));
        }

        public MutableBlockPos set(Vec3i pos) {
            return this.set(pos.getX(), pos.getY(), pos.getZ());
        }

        public MutableBlockPos set(long packedPos) {
            return this.set(MutableBlockPos.getX(packedPos), MutableBlockPos.getY(packedPos), MutableBlockPos.getZ(packedPos));
        }

        public MutableBlockPos set(AxisCycle cycle, int x, int y, int z) {
            return this.set(cycle.cycle(x, y, z, Direction.Axis.X), cycle.cycle(x, y, z, Direction.Axis.Y), cycle.cycle(x, y, z, Direction.Axis.Z));
        }

        public MutableBlockPos setWithOffset(Vec3i pos, Direction direction) {
            return this.set(pos.getX() + direction.getStepX(), pos.getY() + direction.getStepY(), pos.getZ() + direction.getStepZ());
        }

        public MutableBlockPos setWithOffset(Vec3i pos, int offsetX, int offsetY, int offsetZ) {
            return this.set(pos.getX() + offsetX, pos.getY() + offsetY, pos.getZ() + offsetZ);
        }

        public MutableBlockPos setWithOffset(Vec3i pos, Vec3i offset) {
            return this.set(pos.getX() + offset.getX(), pos.getY() + offset.getY(), pos.getZ() + offset.getZ());
        }

        public MutableBlockPos move(Direction direction) {
            return this.move(direction, 1);
        }

        public MutableBlockPos move(Direction direction, int n) {
            return this.set(this.getX() + direction.getStepX() * n, this.getY() + direction.getStepY() * n, this.getZ() + direction.getStepZ() * n);
        }

        public MutableBlockPos move(int x, int y, int z) {
            return this.set(this.getX() + x, this.getY() + y, this.getZ() + z);
        }

        public MutableBlockPos move(Vec3i offset) {
            return this.set(this.getX() + offset.getX(), this.getY() + offset.getY(), this.getZ() + offset.getZ());
        }

        public MutableBlockPos clamp(Direction.Axis axis, int min, int max) {
            return switch (axis) {
                default -> throw new MatchException(null, null);
                case Direction.Axis.X -> this.set(Mth.clamp(this.getX(), min, max), this.getY(), this.getZ());
                case Direction.Axis.Y -> this.set(this.getX(), Mth.clamp(this.getY(), min, max), this.getZ());
                case Direction.Axis.Z -> this.set(this.getX(), this.getY(), Mth.clamp(this.getZ(), min, max));
            };
        }

        @Override
        public MutableBlockPos setX(int x) {
            this.x = x;
            return this;
        }

        @Override
        public MutableBlockPos setY(int y) {
            this.y = y;
            return this;
        }

        @Override
        public MutableBlockPos setZ(int z) {
            this.z = z;
            return this;
        }

        @Override
        public BlockPos immutable() {
            return new BlockPos(this);
        }
    }

    public static enum TraversalNodeStatus {
        ACCEPT,
        SKIP,
        STOP;

    }
}

