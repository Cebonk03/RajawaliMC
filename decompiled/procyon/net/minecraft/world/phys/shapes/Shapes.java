// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.phys.shapes;

import net.minecraft.util.Util;
import net.minecraft.world.level.block.state.properties.AttachFace;
import com.google.common.collect.Maps;
import java.util.Map;
import com.mojang.math.OctahedralGroup;
import java.util.Objects;
import java.util.Iterator;
import net.minecraft.core.Direction;
import java.util.Arrays;
import com.google.common.math.IntMath;
import com.google.common.annotations.VisibleForTesting;
import net.minecraft.world.phys.AABB;
import it.unimi.dsi.fastutil.doubles.DoubleList;
import ca.spottedleaf.moonrise.patches.collisions.CollisionUtil;
import it.unimi.dsi.fastutil.doubles.DoubleArrayList;
import net.minecraft.world.phys.Vec3;

public final class Shapes
{
    public static final double EPSILON = 1.0E-7;
    public static final double BIG_EPSILON = 1.0E-6;
    private static final VoxelShape BLOCK;
    private static final Vec3 BLOCK_CENTER;
    public static final VoxelShape INFINITY;
    private static final VoxelShape EMPTY;
    private static final DoubleArrayList[] PARTS_BY_BITS;
    
    public static VoxelShape empty() {
        return Shapes.EMPTY;
    }
    
    public static VoxelShape block() {
        return Shapes.BLOCK;
    }
    
    private static double[] generateCubeParts(final int parts) {
        final double inc = 1.0 / parts;
        final double[] ret = new double[parts + 1];
        double val = 0.0;
        for (int i = 0; i <= parts; ++i) {
            ret[i] = val;
            val += inc;
        }
        return ret;
    }
    
    public static VoxelShape box(final double minX, final double minY, final double minZ, final double maxX, final double maxY, final double maxZ) {
        if (minX <= maxX && minY <= maxY && minZ <= maxZ) {
            return create(minX, minY, minZ, maxX, maxY, maxZ);
        }
        throw new IllegalArgumentException("The min values need to be smaller or equals to the max values");
    }
    
    public static VoxelShape create(final double minX, final double minY, final double minZ, final double maxX, final double maxY, final double maxZ) {
        if (maxX - minX < 1.0E-7 || maxY - minY < 1.0E-7 || maxZ - minZ < 1.0E-7) {
            return Shapes.EMPTY;
        }
        final int bitsX = findBits(minX, maxX);
        final int bitsY = findBits(minY, maxY);
        final int bitsZ = findBits(minZ, maxZ);
        if (bitsX < 0 || bitsY < 0 || bitsZ < 0) {
            return new ArrayVoxelShape(Shapes.BLOCK.shape, (minX == 0.0 && maxX == 1.0) ? CollisionUtil.ZERO_ONE : DoubleArrayList.wrap(new double[] { minX, maxX }), (minY == 0.0 && maxY == 1.0) ? CollisionUtil.ZERO_ONE : DoubleArrayList.wrap(new double[] { minY, maxY }), (minZ == 0.0 && maxZ == 1.0) ? CollisionUtil.ZERO_ONE : DoubleArrayList.wrap(new double[] { minZ, maxZ }));
        }
        if (bitsX == 0 && bitsY == 0 && bitsZ == 0) {
            return Shapes.BLOCK;
        }
        final int sizeX = 1 << bitsX;
        final int sizeY = 1 << bitsY;
        final int sizeZ = 1 << bitsZ;
        final BitSetDiscreteVoxelShape shape = BitSetDiscreteVoxelShape.withFilledBounds(sizeX, sizeY, sizeZ, (int)Math.round(minX * sizeX), (int)Math.round(minY * sizeY), (int)Math.round(minZ * sizeZ), (int)Math.round(maxX * sizeX), (int)Math.round(maxY * sizeY), (int)Math.round(maxZ * sizeZ));
        return new ArrayVoxelShape(shape, Shapes.PARTS_BY_BITS[bitsX], Shapes.PARTS_BY_BITS[bitsY], Shapes.PARTS_BY_BITS[bitsZ]);
    }
    
    public static VoxelShape create(final AABB aabb) {
        return create(aabb.minX, aabb.minY, aabb.minZ, aabb.maxX, aabb.maxY, aabb.maxZ);
    }
    
    @VisibleForTesting
    protected static int findBits(final double minBits, final double maxBits) {
        if (minBits >= -1.0E-7 && maxBits <= 1.0000001) {
            for (int i = 0; i <= 3; ++i) {
                final int i2 = 1 << i;
                final double d = minBits * i2;
                final double d2 = maxBits * i2;
                final boolean flag = Math.abs(d - Math.round(d)) < 1.0E-7 * i2;
                final boolean flag2 = Math.abs(d2 - Math.round(d2)) < 1.0E-7 * i2;
                if (flag && flag2) {
                    return i;
                }
            }
            return -1;
        }
        return -1;
    }
    
    protected static long lcm(final int aa, final int bb) {
        return aa * (long)(bb / IntMath.gcd(aa, bb));
    }
    
    public static VoxelShape or(final VoxelShape shape1, final VoxelShape shape2) {
        return join(shape1, shape2, BooleanOp.OR);
    }
    
    public static VoxelShape or(final VoxelShape shape1, final VoxelShape... others) {
        int size = others.length;
        if (size == 0) {
            return shape1;
        }
        ++size;
        final VoxelShape[] tmp = Arrays.copyOf(others, size);
        tmp[size - 1] = shape1;
        while (size > 1) {
            int newSize = 0;
            for (int i = 0; i < size; i += 2) {
                final int next = i + 1;
                if (next >= size) {
                    tmp[newSize++] = tmp[i];
                    break;
                }
                final VoxelShape first = tmp[i];
                final VoxelShape second = tmp[next];
                tmp[newSize++] = joinUnoptimized(first, second, BooleanOp.OR);
            }
            size = newSize;
        }
        return tmp[0].optimize();
    }
    
    public static VoxelShape join(final VoxelShape shape1, final VoxelShape shape2, final BooleanOp function) {
        return CollisionUtil.joinOptimized(shape1, shape2, function);
    }
    
    public static VoxelShape joinUnoptimized(final VoxelShape shape1, final VoxelShape shape2, final BooleanOp function) {
        return CollisionUtil.joinUnoptimized(shape1, shape2, function);
    }
    
    public static boolean joinIsNotEmpty(final VoxelShape shape1, final VoxelShape shape2, final BooleanOp resultOperator) {
        return CollisionUtil.isJoinNonEmpty(shape1, shape2, resultOperator);
    }
    
    private static boolean joinIsNotEmpty(final IndexMerger mergerX, final IndexMerger mergerY, final IndexMerger mergerZ, final DiscreteVoxelShape primaryShape, final DiscreteVoxelShape secondaryShape, final BooleanOp resultOperator) {
        return !mergerX.forMergedIndexes((x1, y1, z1) -> mergerY.forMergedIndexes((x2, y2, z2) -> mergerZ.forMergedIndexes((x3, y3, z3) -> !resultOperator.apply(primaryShape.isFullWide(x1, x2, x3), secondaryShape.isFullWide(y1, y2, y3)))));
    }
    
    public static double collide(final Direction.Axis movementAxis, final AABB collisionBox, final Iterable<VoxelShape> possibleHits, double desiredOffset) {
        for (final VoxelShape voxelShape : possibleHits) {
            if (Math.abs(desiredOffset) < 1.0E-7) {
                return 0.0;
            }
            desiredOffset = voxelShape.collide(movementAxis, collisionBox, desiredOffset);
        }
        return desiredOffset;
    }
    
    public static boolean blockOccludes(final VoxelShape first, final VoxelShape second, final Direction direction) {
        if (first == Shapes.BLOCK & second == Shapes.BLOCK) {
            return true;
        }
        if (first.isEmpty() | second.isEmpty()) {
            return false;
        }
        final VoxelShape newFirst = first.moonrise$getFaceShapeClamped(direction);
        if (newFirst.isEmpty()) {
            return false;
        }
        final VoxelShape newSecond = second.moonrise$getFaceShapeClamped(direction.getOpposite());
        return !newSecond.isEmpty() && !joinIsNotEmpty(newFirst, newSecond, BooleanOp.ONLY_FIRST);
    }
    
    private static boolean mergedMayOccludeBlock(final VoxelShape shape1, final VoxelShape shape2) {
        final AABB bounds1 = shape1.bounds();
        final AABB bounds2 = shape2.bounds();
        final double minX = Math.min(bounds1.minX, bounds2.minX);
        final double minY = Math.min(bounds1.minY, bounds2.minY);
        final double minZ = Math.min(bounds1.minZ, bounds2.minZ);
        final double maxX = Math.max(bounds1.maxX, bounds2.maxX);
        final double maxY = Math.max(bounds1.maxY, bounds2.maxY);
        final double maxZ = Math.max(bounds1.maxZ, bounds2.maxZ);
        return minX <= 1.0E-7 && maxX >= 0.9999999 && minY <= 1.0E-7 && maxY >= 0.9999999 && minZ <= 1.0E-7 && maxZ >= 0.9999999;
    }
    
    public static boolean mergedFaceOccludes(final VoxelShape first, final VoxelShape second, final Direction direction) {
        if (first.moonrise$occludesFullBlockIfCached() || second.moonrise$occludesFullBlockIfCached()) {
            return true;
        }
        if (first.isEmpty() & second.isEmpty()) {
            return false;
        }
        final VoxelShape newFirst = first.moonrise$getFaceShapeClamped(direction);
        final VoxelShape newSecond = second.moonrise$getFaceShapeClamped(direction.getOpposite());
        if (newFirst.moonrise$occludesFullBlockIfCached() || newSecond.moonrise$occludesFullBlockIfCached()) {
            return true;
        }
        final boolean firstEmpty = newFirst.isEmpty();
        final boolean secondEmpty = newSecond.isEmpty();
        if (firstEmpty & secondEmpty) {
            return false;
        }
        if (firstEmpty | secondEmpty) {
            return secondEmpty ? newFirst.moonrise$occludesFullBlock() : newSecond.moonrise$occludesFullBlock();
        }
        if (newFirst == newSecond) {
            return newFirst.moonrise$occludesFullBlock();
        }
        return mergedMayOccludeBlock(newFirst, newSecond) && newFirst.moonrise$orUnoptimized(newSecond).moonrise$occludesFullBlock();
    }
    
    public static boolean faceShapeOccludes(final VoxelShape shape1, final VoxelShape shape2) {
        if (shape1.moonrise$occludesFullBlockIfCached() || shape2.moonrise$occludesFullBlockIfCached()) {
            return true;
        }
        final boolean s1Empty = shape1.isEmpty();
        final boolean s2Empty = shape2.isEmpty();
        if (s1Empty & s2Empty) {
            return false;
        }
        if (s1Empty | s2Empty) {
            return s2Empty ? shape1.moonrise$occludesFullBlock() : shape2.moonrise$occludesFullBlock();
        }
        if (shape1 == shape2) {
            return shape1.moonrise$occludesFullBlock();
        }
        return mergedMayOccludeBlock(shape1, shape2) && shape1.moonrise$orUnoptimized(shape2).moonrise$occludesFullBlock();
    }
    
    @VisibleForTesting
    private static IndexMerger createIndexMerger(final int size, final DoubleList list1, final DoubleList list2, final boolean excludeUpper, final boolean excludeLower) {
        if (list1.getDouble(0) == Double.NEGATIVE_INFINITY && list1.getDouble(list1.size() - 1) == Double.POSITIVE_INFINITY) {
            return new IndirectMerger(list1, list2, excludeUpper, excludeLower);
        }
        return lessCommonMerge(size, list1, list2, excludeUpper, excludeLower);
    }
    
    private static IndexMerger lessCommonMerge(final int size, final DoubleList list1, final DoubleList list2, final boolean excludeUpper, final boolean excludeLower) {
        final int i = list1.size() - 1;
        final int i2 = list2.size() - 1;
        if (list1 instanceof CubePointRange && list2 instanceof CubePointRange) {
            final long l = lcm(i, i2);
            if (size * l <= 256L) {
                return new DiscreteCubeMerger(i, i2);
            }
        }
        if (i == i2 && Objects.equals(list1, list2)) {
            if (list1 instanceof IdenticalMerger) {
                return (IndexMerger)list1;
            }
            if (list2 instanceof IdenticalMerger) {
                return (IndexMerger)list2;
            }
            return new IdenticalMerger(list1);
        }
        else {
            if (list1.getDouble(i) < list2.getDouble(0) - 1.0E-7) {
                return new NonOverlappingMerger(list1, list2, false);
            }
            if (list2.getDouble(i2) < list1.getDouble(0) - 1.0E-7) {
                return new NonOverlappingMerger(list2, list1, true);
            }
            return new IndirectMerger(list1, list2, excludeUpper, excludeLower);
        }
    }
    
    public static VoxelShape rotate(final VoxelShape shape, final OctahedralGroup rotation) {
        return rotate(shape, rotation, Shapes.BLOCK_CENTER);
    }
    
    public static VoxelShape rotate(final VoxelShape shape, final OctahedralGroup rotation, final Vec3 rotationPoint) {
        if (rotation == OctahedralGroup.IDENTITY) {
            return shape;
        }
        final DiscreteVoxelShape discreteVoxelShape = shape.shape.rotate(rotation);
        if (shape instanceof CubeVoxelShape && Shapes.BLOCK_CENTER.equals(rotationPoint)) {
            return new CubeVoxelShape(discreteVoxelShape);
        }
        final Direction.Axis axis = rotation.permutation().permuteAxis(Direction.Axis.X);
        final Direction.Axis axis2 = rotation.permutation().permuteAxis(Direction.Axis.Y);
        final Direction.Axis axis3 = rotation.permutation().permuteAxis(Direction.Axis.Z);
        final DoubleList coords = shape.getCoords(axis);
        final DoubleList coords2 = shape.getCoords(axis2);
        final DoubleList coords3 = shape.getCoords(axis3);
        final boolean flag = rotation.inverts(Direction.Axis.X);
        final boolean flag2 = rotation.inverts(Direction.Axis.Y);
        final boolean flag3 = rotation.inverts(Direction.Axis.Z);
        return new ArrayVoxelShape(discreteVoxelShape, flipAxisIfNeeded(coords, flag, rotationPoint.get(axis), rotationPoint.x), flipAxisIfNeeded(coords2, flag2, rotationPoint.get(axis2), rotationPoint.y), flipAxisIfNeeded(coords3, flag3, rotationPoint.get(axis3), rotationPoint.z));
    }
    
    @VisibleForTesting
    static DoubleList flipAxisIfNeeded(final DoubleList coords, final boolean invert, final double from, final double to) {
        if (!invert && from == to) {
            return coords;
        }
        final int size = coords.size();
        final DoubleList list = new DoubleArrayList(size);
        if (invert) {
            for (int i = size - 1; i >= 0; --i) {
                list.add(-(coords.getDouble(i) - from) + to);
            }
        }
        else {
            for (int i = 0; i >= 0 && i < size; ++i) {
                list.add(coords.getDouble(i) - from + to);
            }
        }
        return list;
    }
    
    public static boolean equal(final VoxelShape first, final VoxelShape second) {
        return !joinIsNotEmpty(first, second, BooleanOp.NOT_SAME);
    }
    
    public static Map<Direction.Axis, VoxelShape> rotateHorizontalAxis(final VoxelShape zAxis) {
        return rotateHorizontalAxis(zAxis, Shapes.BLOCK_CENTER);
    }
    
    public static Map<Direction.Axis, VoxelShape> rotateHorizontalAxis(final VoxelShape zAxis, final Vec3 rotationCenter) {
        return (Map<Direction.Axis, VoxelShape>)Maps.newEnumMap((Map<Enum, ?>)Map.of(Direction.Axis.Z, zAxis, (K)Direction.Axis.X, rotate(zAxis, OctahedralGroup.BLOCK_ROT_Y_90, rotationCenter)));
    }
    
    public static Map<Direction.Axis, VoxelShape> rotateAllAxis(final VoxelShape north) {
        return rotateAllAxis(north, Shapes.BLOCK_CENTER);
    }
    
    public static Map<Direction.Axis, VoxelShape> rotateAllAxis(final VoxelShape north, final Vec3 rotationCenter) {
        return (Map<Direction.Axis, VoxelShape>)Maps.newEnumMap((Map<Enum, ?>)Map.of(Direction.Axis.Z, north, Direction.Axis.X, rotate(north, OctahedralGroup.BLOCK_ROT_Y_90, rotationCenter), (K)Direction.Axis.Y, rotate(north, OctahedralGroup.BLOCK_ROT_X_90, rotationCenter)));
    }
    
    public static Map<Direction, VoxelShape> rotateHorizontal(final VoxelShape north) {
        return rotateHorizontal(north, OctahedralGroup.IDENTITY, Shapes.BLOCK_CENTER);
    }
    
    public static Map<Direction, VoxelShape> rotateHorizontal(final VoxelShape north, final OctahedralGroup initial) {
        return rotateHorizontal(north, initial, Shapes.BLOCK_CENTER);
    }
    
    public static Map<Direction, VoxelShape> rotateHorizontal(final VoxelShape north, final OctahedralGroup initial, final Vec3 rotationCenter) {
        return (Map<Direction, VoxelShape>)Maps.newEnumMap((Map<Enum, ?>)Map.of(Direction.NORTH, rotate(north, initial), Direction.EAST, rotate(north, OctahedralGroup.BLOCK_ROT_Y_90.compose(initial), rotationCenter), Direction.SOUTH, rotate(north, OctahedralGroup.BLOCK_ROT_Y_180.compose(initial), rotationCenter), (K)Direction.WEST, rotate(north, OctahedralGroup.BLOCK_ROT_Y_270.compose(initial), rotationCenter)));
    }
    
    public static Map<Direction, VoxelShape> rotateAll(final VoxelShape north) {
        return rotateAll(north, OctahedralGroup.IDENTITY, Shapes.BLOCK_CENTER);
    }
    
    public static Map<Direction, VoxelShape> rotateAll(final VoxelShape north, final Vec3 rotationCenter) {
        return rotateAll(north, OctahedralGroup.IDENTITY, rotationCenter);
    }
    
    public static Map<Direction, VoxelShape> rotateAll(final VoxelShape north, final OctahedralGroup initial, final Vec3 rotationCenter) {
        return (Map<Direction, VoxelShape>)Maps.newEnumMap((Map<Enum, ?>)Map.of(Direction.NORTH, rotate(north, initial), Direction.EAST, rotate(north, OctahedralGroup.BLOCK_ROT_Y_90.compose(initial), rotationCenter), Direction.SOUTH, rotate(north, OctahedralGroup.BLOCK_ROT_Y_180.compose(initial), rotationCenter), Direction.WEST, rotate(north, OctahedralGroup.BLOCK_ROT_Y_270.compose(initial), rotationCenter), Direction.UP, rotate(north, OctahedralGroup.BLOCK_ROT_X_270.compose(initial), rotationCenter), (K)Direction.DOWN, rotate(north, OctahedralGroup.BLOCK_ROT_X_90.compose(initial), rotationCenter)));
    }
    
    public static Map<AttachFace, Map<Direction, VoxelShape>> rotateAttachFace(final VoxelShape north) {
        return rotateAttachFace(north, OctahedralGroup.IDENTITY);
    }
    
    public static Map<AttachFace, Map<Direction, VoxelShape>> rotateAttachFace(final VoxelShape north, final OctahedralGroup initial) {
        return Map.of(AttachFace.WALL, rotateHorizontal(north, initial), AttachFace.FLOOR, rotateHorizontal(north, OctahedralGroup.BLOCK_ROT_X_270.compose(initial)), AttachFace.CEILING, rotateHorizontal(north, OctahedralGroup.BLOCK_ROT_Y_180.compose(OctahedralGroup.BLOCK_ROT_X_90).compose(initial)));
    }
    
    static {
        BLOCK = Util.make(() -> {
            final BitSetDiscreteVoxelShape shape = new BitSetDiscreteVoxelShape(1, 1, 1);
            shape.fill(0, 0, 0);
            return new ArrayVoxelShape(shape, CollisionUtil.ZERO_ONE, CollisionUtil.ZERO_ONE, CollisionUtil.ZERO_ONE);
        });
        BLOCK_CENTER = new Vec3(0.5, 0.5, 0.5);
        INFINITY = box(Double.NEGATIVE_INFINITY, Double.NEGATIVE_INFINITY, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY);
        EMPTY = new ArrayVoxelShape(new BitSetDiscreteVoxelShape(0, 0, 0), new DoubleArrayList(new double[] { 0.0 }), new DoubleArrayList(new double[] { 0.0 }), new DoubleArrayList(new double[] { 0.0 }));
        PARTS_BY_BITS = new DoubleArrayList[] { DoubleArrayList.wrap(generateCubeParts(1)), DoubleArrayList.wrap(generateCubeParts(2)), DoubleArrayList.wrap(generateCubeParts(4)), DoubleArrayList.wrap(generateCubeParts(8)) };
    }
    
    public interface DoubleLineConsumer
    {
        void consume(final double p0, final double p1, final double p2, final double p3, final double p4, final double p5);
    }
}
