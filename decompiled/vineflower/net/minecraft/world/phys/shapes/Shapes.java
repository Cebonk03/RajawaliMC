package net.minecraft.world.phys.shapes;

import ca.spottedleaf.moonrise.patches.collisions.CollisionUtil;
import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.Maps;
import com.google.common.math.IntMath;
import com.mojang.math.OctahedralGroup;
import it.unimi.dsi.fastutil.doubles.DoubleArrayList;
import it.unimi.dsi.fastutil.doubles.DoubleList;
import java.util.Arrays;
import java.util.Map;
import java.util.Objects;
import net.minecraft.core.Direction;
import net.minecraft.util.Util;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class Shapes {
   public static final double EPSILON = 1.0E-7;
   public static final double BIG_EPSILON = 1.0E-6;
   private static final VoxelShape BLOCK = Util.make(() -> {
      DiscreteVoxelShape shape = new BitSetDiscreteVoxelShape(1, 1, 1);
      shape.fill(0, 0, 0);
      return new ArrayVoxelShape(shape, CollisionUtil.ZERO_ONE, CollisionUtil.ZERO_ONE, CollisionUtil.ZERO_ONE);
   });
   private static final Vec3 BLOCK_CENTER = new Vec3(0.5, 0.5, 0.5);
   public static final VoxelShape INFINITY = box(
      Double.NEGATIVE_INFINITY,
      Double.NEGATIVE_INFINITY,
      Double.NEGATIVE_INFINITY,
      Double.POSITIVE_INFINITY,
      Double.POSITIVE_INFINITY,
      Double.POSITIVE_INFINITY
   );
   private static final VoxelShape EMPTY = new ArrayVoxelShape(
      new BitSetDiscreteVoxelShape(0, 0, 0),
      new DoubleArrayList(new double[]{0.0}),
      new DoubleArrayList(new double[]{0.0}),
      new DoubleArrayList(new double[]{0.0})
   );
   private static final DoubleArrayList[] PARTS_BY_BITS = new DoubleArrayList[]{
      DoubleArrayList.wrap(generateCubeParts(1)),
      DoubleArrayList.wrap(generateCubeParts(2)),
      DoubleArrayList.wrap(generateCubeParts(4)),
      DoubleArrayList.wrap(generateCubeParts(8))
   };

   public static VoxelShape empty() {
      return EMPTY;
   }

   public static VoxelShape block() {
      return BLOCK;
   }

   private static double[] generateCubeParts(int parts) {
      double inc = 1.0 / parts;
      double[] ret = new double[parts + 1];
      double val = 0.0;

      for (int i = 0; i <= parts; i++) {
         ret[i] = val;
         val += inc;
      }

      return ret;
   }

   public static VoxelShape box(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
      if (!(minX > maxX) && !(minY > maxY) && !(minZ > maxZ)) {
         return create(minX, minY, minZ, maxX, maxY, maxZ);
      } else {
         throw new IllegalArgumentException("The min values need to be smaller or equals to the max values");
      }
   }

   public static VoxelShape create(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
      if (!(maxX - minX < 1.0E-7) && !(maxY - minY < 1.0E-7) && !(maxZ - minZ < 1.0E-7)) {
         int bitsX = findBits(minX, maxX);
         int bitsY = findBits(minY, maxY);
         int bitsZ = findBits(minZ, maxZ);
         if (bitsX < 0 || bitsY < 0 || bitsZ < 0) {
            return new ArrayVoxelShape(
               BLOCK.shape,
               minX == 0.0 && maxX == 1.0 ? CollisionUtil.ZERO_ONE : DoubleArrayList.wrap(new double[]{minX, maxX}),
               minY == 0.0 && maxY == 1.0 ? CollisionUtil.ZERO_ONE : DoubleArrayList.wrap(new double[]{minY, maxY}),
               minZ == 0.0 && maxZ == 1.0 ? CollisionUtil.ZERO_ONE : DoubleArrayList.wrap(new double[]{minZ, maxZ})
            );
         }

         if (bitsX == 0 && bitsY == 0 && bitsZ == 0) {
            return BLOCK;
         }

         int sizeX = 1 << bitsX;
         int sizeY = 1 << bitsY;
         int sizeZ = 1 << bitsZ;
         BitSetDiscreteVoxelShape shape = BitSetDiscreteVoxelShape.withFilledBounds(
            sizeX,
            sizeY,
            sizeZ,
            (int)Math.round(minX * sizeX),
            (int)Math.round(minY * sizeY),
            (int)Math.round(minZ * sizeZ),
            (int)Math.round(maxX * sizeX),
            (int)Math.round(maxY * sizeY),
            (int)Math.round(maxZ * sizeZ)
         );
         return new ArrayVoxelShape(shape, PARTS_BY_BITS[bitsX], PARTS_BY_BITS[bitsY], PARTS_BY_BITS[bitsZ]);
      } else {
         return EMPTY;
      }
   }

   public static VoxelShape create(AABB aabb) {
      return create(aabb.minX, aabb.minY, aabb.minZ, aabb.maxX, aabb.maxY, aabb.maxZ);
   }

   @VisibleForTesting
   protected static int findBits(double minBits, double maxBits) {
      if (!(minBits < -1.0E-7) && !(maxBits > 1.0000001)) {
         for (int i = 0; i <= 3; i++) {
            int i1 = 1 << i;
            double d = minBits * i1;
            double d1 = maxBits * i1;
            boolean flag = Math.abs(d - Math.round(d)) < 1.0E-7 * i1;
            boolean flag1 = Math.abs(d1 - Math.round(d1)) < 1.0E-7 * i1;
            if (flag && flag1) {
               return i;
            }
         }

         return -1;
      } else {
         return -1;
      }
   }

   protected static long lcm(int aa, int bb) {
      return (long)aa * (bb / IntMath.gcd(aa, bb));
   }

   public static VoxelShape or(VoxelShape shape1, VoxelShape shape2) {
      return join(shape1, shape2, BooleanOp.OR);
   }

   public static VoxelShape or(VoxelShape shape1, VoxelShape... others) {
      int size = others.length;
      if (size == 0) {
         return shape1;
      }

      VoxelShape[] tmp = Arrays.copyOf(others, ++size);
      tmp[size - 1] = shape1;

      while (size > 1) {
         int newSize = 0;

         for (int i = 0; i < size; i += 2) {
            int next = i + 1;
            if (next >= size) {
               tmp[newSize++] = tmp[i];
               break;
            }

            VoxelShape first = tmp[i];
            VoxelShape second = tmp[next];
            tmp[newSize++] = joinUnoptimized(first, second, BooleanOp.OR);
         }

         size = newSize;
      }

      return tmp[0].optimize();
   }

   public static VoxelShape join(VoxelShape shape1, VoxelShape shape2, BooleanOp function) {
      return CollisionUtil.joinOptimized(shape1, shape2, function);
   }

   public static VoxelShape joinUnoptimized(VoxelShape shape1, VoxelShape shape2, BooleanOp function) {
      return CollisionUtil.joinUnoptimized(shape1, shape2, function);
   }

   public static boolean joinIsNotEmpty(VoxelShape shape1, VoxelShape shape2, BooleanOp resultOperator) {
      return CollisionUtil.isJoinNonEmpty(shape1, shape2, resultOperator);
   }

   private static boolean joinIsNotEmpty(
      IndexMerger mergerX,
      IndexMerger mergerY,
      IndexMerger mergerZ,
      DiscreteVoxelShape primaryShape,
      DiscreteVoxelShape secondaryShape,
      BooleanOp resultOperator
   ) {
      return !mergerX.forMergedIndexes(
         (x1, y1, z1) -> mergerY.forMergedIndexes(
            (x2, y2, z2) -> mergerZ.forMergedIndexes(
               (x3, y3, z3) -> !resultOperator.apply(primaryShape.isFullWide(x1, x2, x3), secondaryShape.isFullWide(y1, y2, y3))
            )
         )
      );
   }

   public static double collide(Direction.Axis movementAxis, AABB collisionBox, Iterable<VoxelShape> possibleHits, double desiredOffset) {
      for (VoxelShape voxelShape : possibleHits) {
         if (Math.abs(desiredOffset) < 1.0E-7) {
            return 0.0;
         }

         desiredOffset = voxelShape.collide(movementAxis, collisionBox, desiredOffset);
      }

      return desiredOffset;
   }

   public static boolean blockOccludes(VoxelShape first, VoxelShape second, Direction direction) {
      if (first == BLOCK & second == BLOCK) {
         return true;
      }

      if (first.isEmpty() | second.isEmpty()) {
         return false;
      }

      VoxelShape newFirst = first.moonrise$getFaceShapeClamped(direction);
      if (newFirst.isEmpty()) {
         return false;
      }

      VoxelShape newSecond = second.moonrise$getFaceShapeClamped(direction.getOpposite());
      return newSecond.isEmpty() ? false : !joinIsNotEmpty(newFirst, newSecond, BooleanOp.ONLY_FIRST);
   }

   private static boolean mergedMayOccludeBlock(VoxelShape shape1, VoxelShape shape2) {
      AABB bounds1 = shape1.bounds();
      AABB bounds2 = shape2.bounds();
      double minX = Math.min(bounds1.minX, bounds2.minX);
      double minY = Math.min(bounds1.minY, bounds2.minY);
      double minZ = Math.min(bounds1.minZ, bounds2.minZ);
      double maxX = Math.max(bounds1.maxX, bounds2.maxX);
      double maxY = Math.max(bounds1.maxY, bounds2.maxY);
      double maxZ = Math.max(bounds1.maxZ, bounds2.maxZ);
      return minX <= 1.0E-7 && maxX >= 0.9999999 && minY <= 1.0E-7 && maxY >= 0.9999999 && minZ <= 1.0E-7 && maxZ >= 0.9999999;
   }

   public static boolean mergedFaceOccludes(VoxelShape first, VoxelShape second, Direction direction) {
      if (!first.moonrise$occludesFullBlockIfCached() && !second.moonrise$occludesFullBlockIfCached()) {
         if (first.isEmpty() & second.isEmpty()) {
            return false;
         }

         VoxelShape newFirst = first.moonrise$getFaceShapeClamped(direction);
         VoxelShape newSecond = second.moonrise$getFaceShapeClamped(direction.getOpposite());
         if (!newFirst.moonrise$occludesFullBlockIfCached() && !newSecond.moonrise$occludesFullBlockIfCached()) {
            boolean firstEmpty = newFirst.isEmpty();
            boolean secondEmpty = newSecond.isEmpty();
            if (firstEmpty & secondEmpty) {
               return false;
            } else if (firstEmpty | secondEmpty) {
               return secondEmpty ? newFirst.moonrise$occludesFullBlock() : newSecond.moonrise$occludesFullBlock();
            } else {
               return newFirst == newSecond
                  ? newFirst.moonrise$occludesFullBlock()
                  : mergedMayOccludeBlock(newFirst, newSecond) && newFirst.moonrise$orUnoptimized(newSecond).moonrise$occludesFullBlock();
            }
         } else {
            return true;
         }
      } else {
         return true;
      }
   }

   public static boolean faceShapeOccludes(VoxelShape shape1, VoxelShape shape2) {
      if (!shape1.moonrise$occludesFullBlockIfCached() && !shape2.moonrise$occludesFullBlockIfCached()) {
         boolean s1Empty = shape1.isEmpty();
         boolean s2Empty = shape2.isEmpty();
         if (s1Empty & s2Empty) {
            return false;
         } else if (s1Empty | s2Empty) {
            return s2Empty ? shape1.moonrise$occludesFullBlock() : shape2.moonrise$occludesFullBlock();
         } else {
            return shape1 == shape2
               ? shape1.moonrise$occludesFullBlock()
               : mergedMayOccludeBlock(shape1, shape2) && shape1.moonrise$orUnoptimized(shape2).moonrise$occludesFullBlock();
         }
      } else {
         return true;
      }
   }

   @VisibleForTesting
   private static IndexMerger createIndexMerger(int size, DoubleList list1, DoubleList list2, boolean excludeUpper, boolean excludeLower) {
      return list1.getDouble(0) == Double.NEGATIVE_INFINITY && list1.getDouble(list1.size() - 1) == Double.POSITIVE_INFINITY
         ? new IndirectMerger(list1, list2, excludeUpper, excludeLower)
         : lessCommonMerge(size, list1, list2, excludeUpper, excludeLower);
   }

   private static IndexMerger lessCommonMerge(int size, DoubleList list1, DoubleList list2, boolean excludeUpper, boolean excludeLower) {
      int i = list1.size() - 1;
      int i1 = list2.size() - 1;
      if (list1 instanceof CubePointRange && list2 instanceof CubePointRange) {
         long l = lcm(i, i1);
         if (size * l <= 256L) {
            return new DiscreteCubeMerger(i, i1);
         }
      }

      if (i != i1 || !Objects.equals(list1, list2)) {
         if (list1.getDouble(i) < list2.getDouble(0) - 1.0E-7) {
            return new NonOverlappingMerger(list1, list2, false);
         } else {
            return list2.getDouble(i1) < list1.getDouble(0) - 1.0E-7
               ? new NonOverlappingMerger(list2, list1, true)
               : new IndirectMerger(list1, list2, excludeUpper, excludeLower);
         }
      } else if (list1 instanceof IdenticalMerger) {
         return (IndexMerger)list1;
      } else {
         return list2 instanceof IdenticalMerger ? (IndexMerger)list2 : new IdenticalMerger(list1);
      }
   }

   public static VoxelShape rotate(VoxelShape shape, OctahedralGroup rotation) {
      return rotate(shape, rotation, BLOCK_CENTER);
   }

   public static VoxelShape rotate(VoxelShape shape, OctahedralGroup rotation, Vec3 rotationPoint) {
      if (rotation == OctahedralGroup.IDENTITY) {
         return shape;
      }

      DiscreteVoxelShape discreteVoxelShape = shape.shape.rotate(rotation);
      if (shape instanceof CubeVoxelShape && BLOCK_CENTER.equals(rotationPoint)) {
         return new CubeVoxelShape(discreteVoxelShape);
      }

      Direction.Axis axis = rotation.permutation().permuteAxis(Direction.Axis.X);
      Direction.Axis axis1 = rotation.permutation().permuteAxis(Direction.Axis.Y);
      Direction.Axis axis2 = rotation.permutation().permuteAxis(Direction.Axis.Z);
      DoubleList coords = shape.getCoords(axis);
      DoubleList coords1 = shape.getCoords(axis1);
      DoubleList coords2 = shape.getCoords(axis2);
      boolean flag = rotation.inverts(Direction.Axis.X);
      boolean flag1 = rotation.inverts(Direction.Axis.Y);
      boolean flag2 = rotation.inverts(Direction.Axis.Z);
      return new ArrayVoxelShape(
         discreteVoxelShape,
         flipAxisIfNeeded(coords, flag, rotationPoint.get(axis), rotationPoint.x),
         flipAxisIfNeeded(coords1, flag1, rotationPoint.get(axis1), rotationPoint.y),
         flipAxisIfNeeded(coords2, flag2, rotationPoint.get(axis2), rotationPoint.z)
      );
   }

   @VisibleForTesting
   static DoubleList flipAxisIfNeeded(DoubleList coords, boolean invert, double from, double to) {
      if (!invert && from == to) {
         return coords;
      }

      int size = coords.size();
      DoubleList list = new DoubleArrayList(size);
      if (invert) {
         for (int i = size - 1; i >= 0; i--) {
            list.add(-(coords.getDouble(i) - from) + to);
         }
      } else {
         for (int i = 0; i >= 0 && i < size; i++) {
            list.add(coords.getDouble(i) - from + to);
         }
      }

      return list;
   }

   public static boolean equal(VoxelShape first, VoxelShape second) {
      return !joinIsNotEmpty(first, second, BooleanOp.NOT_SAME);
   }

   public static Map<Direction.Axis, VoxelShape> rotateHorizontalAxis(VoxelShape zAxis) {
      return rotateHorizontalAxis(zAxis, BLOCK_CENTER);
   }

   public static Map<Direction.Axis, VoxelShape> rotateHorizontalAxis(VoxelShape zAxis, Vec3 rotationCenter) {
      return Maps.newEnumMap(Map.of(Direction.Axis.Z, zAxis, Direction.Axis.X, rotate(zAxis, OctahedralGroup.BLOCK_ROT_Y_90, rotationCenter)));
   }

   public static Map<Direction.Axis, VoxelShape> rotateAllAxis(VoxelShape north) {
      return rotateAllAxis(north, BLOCK_CENTER);
   }

   public static Map<Direction.Axis, VoxelShape> rotateAllAxis(VoxelShape north, Vec3 rotationCenter) {
      return Maps.newEnumMap(
         Map.of(
            Direction.Axis.Z,
            north,
            Direction.Axis.X,
            rotate(north, OctahedralGroup.BLOCK_ROT_Y_90, rotationCenter),
            Direction.Axis.Y,
            rotate(north, OctahedralGroup.BLOCK_ROT_X_90, rotationCenter)
         )
      );
   }

   public static Map<Direction, VoxelShape> rotateHorizontal(VoxelShape north) {
      return rotateHorizontal(north, OctahedralGroup.IDENTITY, BLOCK_CENTER);
   }

   public static Map<Direction, VoxelShape> rotateHorizontal(VoxelShape north, OctahedralGroup initial) {
      return rotateHorizontal(north, initial, BLOCK_CENTER);
   }

   public static Map<Direction, VoxelShape> rotateHorizontal(VoxelShape north, OctahedralGroup initial, Vec3 rotationCenter) {
      return Maps.newEnumMap(
         Map.of(
            Direction.NORTH,
            rotate(north, initial),
            Direction.EAST,
            rotate(north, OctahedralGroup.BLOCK_ROT_Y_90.compose(initial), rotationCenter),
            Direction.SOUTH,
            rotate(north, OctahedralGroup.BLOCK_ROT_Y_180.compose(initial), rotationCenter),
            Direction.WEST,
            rotate(north, OctahedralGroup.BLOCK_ROT_Y_270.compose(initial), rotationCenter)
         )
      );
   }

   public static Map<Direction, VoxelShape> rotateAll(VoxelShape north) {
      return rotateAll(north, OctahedralGroup.IDENTITY, BLOCK_CENTER);
   }

   public static Map<Direction, VoxelShape> rotateAll(VoxelShape north, Vec3 rotationCenter) {
      return rotateAll(north, OctahedralGroup.IDENTITY, rotationCenter);
   }

   public static Map<Direction, VoxelShape> rotateAll(VoxelShape north, OctahedralGroup initial, Vec3 rotationCenter) {
      return Maps.newEnumMap(
         Map.of(
            Direction.NORTH,
            rotate(north, initial),
            Direction.EAST,
            rotate(north, OctahedralGroup.BLOCK_ROT_Y_90.compose(initial), rotationCenter),
            Direction.SOUTH,
            rotate(north, OctahedralGroup.BLOCK_ROT_Y_180.compose(initial), rotationCenter),
            Direction.WEST,
            rotate(north, OctahedralGroup.BLOCK_ROT_Y_270.compose(initial), rotationCenter),
            Direction.UP,
            rotate(north, OctahedralGroup.BLOCK_ROT_X_270.compose(initial), rotationCenter),
            Direction.DOWN,
            rotate(north, OctahedralGroup.BLOCK_ROT_X_90.compose(initial), rotationCenter)
         )
      );
   }

   public static Map<AttachFace, Map<Direction, VoxelShape>> rotateAttachFace(VoxelShape north) {
      return rotateAttachFace(north, OctahedralGroup.IDENTITY);
   }

   public static Map<AttachFace, Map<Direction, VoxelShape>> rotateAttachFace(VoxelShape north, OctahedralGroup initial) {
      return Map.of(
         AttachFace.WALL,
         rotateHorizontal(north, initial),
         AttachFace.FLOOR,
         rotateHorizontal(north, OctahedralGroup.BLOCK_ROT_X_270.compose(initial)),
         AttachFace.CEILING,
         rotateHorizontal(north, OctahedralGroup.BLOCK_ROT_Y_180.compose(OctahedralGroup.BLOCK_ROT_X_90).compose(initial))
      );
   }

   public interface DoubleLineConsumer {
      void consume(double var1, double var3, double var5, double var7, double var9, double var11);
   }
}
