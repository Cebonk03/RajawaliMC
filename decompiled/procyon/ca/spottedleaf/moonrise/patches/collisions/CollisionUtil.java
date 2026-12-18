// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.patches.collisions;

import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.item.Item;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import java.util.function.Predicate;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkSource;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.server.level.TicketType;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import ca.spottedleaf.moonrise.common.util.WorldUtil;
import net.minecraft.util.Mth;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import java.util.function.BiPredicate;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.border.WorldBorder;
import java.util.List;
import java.util.Arrays;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.Vec3;
import ca.spottedleaf.moonrise.patches.collisions.shape.CachedShapeData;
import net.minecraft.world.phys.shapes.DiscreteVoxelShape;
import net.minecraft.world.phys.shapes.ArrayVoxelShape;
import net.minecraft.world.phys.shapes.BitSetDiscreteVoxelShape;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.OffsetDoubleList;
import it.unimi.dsi.fastutil.doubles.DoubleList;
import net.minecraft.world.phys.shapes.SliceShape;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import it.unimi.dsi.fastutil.doubles.DoubleArrayList;

public final class CollisionUtil
{
    public static final double COLLISION_EPSILON = 1.0E-7;
    public static final DoubleArrayList ZERO_ONE;
    private static final boolean DEBUG_SLICE_SHAPE = false;
    public static final int COLLISION_FLAG_LOAD_CHUNKS = 1;
    public static final int COLLISION_FLAG_COLLIDE_WITH_UNLOADED_CHUNKS = 2;
    public static final int COLLISION_FLAG_CHECK_BORDER = 4;
    public static final int COLLISION_FLAG_CHECK_ONLY = 8;
    public static final int COLLISION_FLAG_ADD_TICKET = 16;
    
    public static boolean isSpecialCollidingBlock(final BlockBehaviour.BlockStateBase block) {
        return block.hasLargeCollisionShape() || block.getBlock() == Blocks.MOVING_PISTON;
    }
    
    public static boolean isEmpty(final AABB aabb) {
        return aabb.maxX - aabb.minX < 1.0E-7 || aabb.maxY - aabb.minY < 1.0E-7 || aabb.maxZ - aabb.minZ < 1.0E-7;
    }
    
    public static boolean isEmpty(final double minX, final double minY, final double minZ, final double maxX, final double maxY, final double maxZ) {
        return maxX - minX < 1.0E-7 || maxY - minY < 1.0E-7 || maxZ - minZ < 1.0E-7;
    }
    
    public static AABB getBoxForChunk(final int chunkX, final int chunkZ) {
        final double x = chunkX << 4;
        final double z = chunkZ << 4;
        return new AABB(x - 3.0E-7, Double.NEGATIVE_INFINITY, z - 3.0E-7, x + 16.0000003, Double.POSITIVE_INFINITY, z + 16.0000003);
    }
    
    public static boolean voxelShapeIntersect(final double minX1, final double minY1, final double minZ1, final double maxX1, final double maxY1, final double maxZ1, final double minX2, final double minY2, final double minZ2, final double maxX2, final double maxY2, final double maxZ2) {
        return minX1 - maxX2 < -1.0E-7 && maxX1 - minX2 > 1.0E-7 && minY1 - maxY2 < -1.0E-7 && maxY1 - minY2 > 1.0E-7 && minZ1 - maxZ2 < -1.0E-7 && maxZ1 - minZ2 > 1.0E-7;
    }
    
    public static boolean voxelShapeIntersect(final AABB box, final double minX, final double minY, final double minZ, final double maxX, final double maxY, final double maxZ) {
        return box.minX - maxX < -1.0E-7 && box.maxX - minX > 1.0E-7 && box.minY - maxY < -1.0E-7 && box.maxY - minY > 1.0E-7 && box.minZ - maxZ < -1.0E-7 && box.maxZ - minZ > 1.0E-7;
    }
    
    public static boolean voxelShapeIntersect(final AABB box1, final AABB box2) {
        return box1.minX - box2.maxX < -1.0E-7 && box1.maxX - box2.minX > 1.0E-7 && box1.minY - box2.maxY < -1.0E-7 && box1.maxY - box2.minY > 1.0E-7 && box1.minZ - box2.maxZ < -1.0E-7 && box1.maxZ - box2.minZ > 1.0E-7;
    }
    
    public static double collideX(final AABB target, final AABB source, final double source_move) {
        if (source.minY - target.maxY >= -1.0E-7 || source.maxY - target.minY <= 1.0E-7 || source.minZ - target.maxZ >= -1.0E-7 || source.maxZ - target.minZ <= 1.0E-7) {
            return source_move;
        }
        if (source_move >= 0.0) {
            final double max_move = target.minX - source.maxX;
            if (max_move < -1.0E-7) {
                return source_move;
            }
            return Math.min(max_move, source_move);
        }
        else {
            final double max_move = target.maxX - source.minX;
            if (max_move > 1.0E-7) {
                return source_move;
            }
            return Math.max(max_move, source_move);
        }
    }
    
    public static double collideY(final AABB target, final AABB source, final double source_move) {
        if (source.minX - target.maxX >= -1.0E-7 || source.maxX - target.minX <= 1.0E-7 || source.minZ - target.maxZ >= -1.0E-7 || source.maxZ - target.minZ <= 1.0E-7) {
            return source_move;
        }
        if (source_move >= 0.0) {
            final double max_move = target.minY - source.maxY;
            if (max_move < -1.0E-7) {
                return source_move;
            }
            return Math.min(max_move, source_move);
        }
        else {
            final double max_move = target.maxY - source.minY;
            if (max_move > 1.0E-7) {
                return source_move;
            }
            return Math.max(max_move, source_move);
        }
    }
    
    public static double collideZ(final AABB target, final AABB source, final double source_move) {
        if (source.minX - target.maxX >= -1.0E-7 || source.maxX - target.minX <= 1.0E-7 || source.minY - target.maxY >= -1.0E-7 || source.maxY - target.minY <= 1.0E-7) {
            return source_move;
        }
        if (source_move >= 0.0) {
            final double max_move = target.minZ - source.maxZ;
            if (max_move < -1.0E-7) {
                return source_move;
            }
            return Math.min(max_move, source_move);
        }
        else {
            final double max_move = target.maxZ - source.minZ;
            if (max_move > 1.0E-7) {
                return source_move;
            }
            return Math.max(max_move, source_move);
        }
    }
    
    public static int findFloor(final double[] values, final double offset, final double value, int startIndex, int endIndex) {
        do {
            final int middle = startIndex + endIndex >>> 1;
            final double middleVal = values[middle] + offset;
            if (value < middleVal) {
                endIndex = middle - 1;
            }
            else {
                startIndex = middle + 1;
            }
        } while (startIndex <= endIndex);
        return startIndex - 1;
    }
    
    private static VoxelShape sliceShapeVanilla(final VoxelShape src, final Direction.Axis axis, final int index) {
        return new SliceShape(src, axis, index);
    }
    
    private static DoubleList offsetList(final double[] src, final double by) {
        final DoubleArrayList wrap = DoubleArrayList.wrap(src);
        if (by == 0.0) {
            return wrap;
        }
        return new OffsetDoubleList(src, by);
    }
    
    private static VoxelShape sliceShapeOptimised(final VoxelShape src, final Direction.Axis axis, final int index) {
        final double off_x = src.moonrise$offsetX();
        final double off_y = src.moonrise$offsetY();
        final double off_z = src.moonrise$offsetZ();
        final double[] coords_x = src.moonrise$rootCoordinatesX();
        final double[] coords_y = src.moonrise$rootCoordinatesY();
        final double[] coords_z = src.moonrise$rootCoordinatesZ();
        final CachedShapeData cached_shape_data = src.moonrise$getCachedVoxelData();
        final int size_x = cached_shape_data.sizeX();
        final int size_y = cached_shape_data.sizeY();
        final int size_z = cached_shape_data.sizeZ();
        final long[] bitset = cached_shape_data.voxelSet();
        int shape_sx = 0;
        int shape_ex = 0;
        int shape_sy = 0;
        int shape_ey = 0;
        int shape_sz = 0;
        int shape_ez = 0;
        switch (axis) {
            case X: {
                if (index < 0 || index >= size_x) {
                    return Shapes.empty();
                }
                if (coords_x.length == 2 && coords_x[0] + off_x == 0.0 && coords_x[1] + off_x == 1.0) {
                    return src;
                }
                if (coords_y.length == 2 && coords_z.length == 2 && coords_y[0] + off_y == 0.0 && coords_y[1] + off_y == 1.0 && coords_z[0] + off_z == 0.0 && coords_z[1] + off_z == 1.0) {
                    final int bitIdx = 0 + 0 * size_z + index * (size_z * size_y);
                    return ((bitset[bitIdx >>> 6] & 1L << bitIdx) == 0x0L) ? Shapes.empty() : Shapes.block();
                }
                final DoubleList list_x = CollisionUtil.ZERO_ONE;
                final DoubleList list_y = offsetList(coords_y, off_y);
                final DoubleList list_z = offsetList(coords_z, off_z);
                shape_sx = index;
                shape_ex = index + 1;
                shape_sy = 0;
                shape_ey = size_y;
                shape_sz = 0;
                shape_ez = size_z;
                break;
            }
            case Y: {
                if (index < 0 || index >= size_y) {
                    return Shapes.empty();
                }
                if (coords_y.length == 2 && coords_y[0] + off_y == 0.0 && coords_y[1] + off_y == 1.0) {
                    return src;
                }
                if (coords_x.length == 2 && coords_z.length == 2 && coords_x[0] + off_x == 0.0 && coords_x[1] + off_x == 1.0 && coords_z[0] + off_z == 0.0 && coords_z[1] + off_z == 1.0) {
                    final int bitIdx = 0 + index * size_z + 0 * (size_z * size_y);
                    return ((bitset[bitIdx >>> 6] & 1L << bitIdx) == 0x0L) ? Shapes.empty() : Shapes.block();
                }
                final DoubleList list_x = offsetList(coords_x, off_x);
                final DoubleList list_y = CollisionUtil.ZERO_ONE;
                final DoubleList list_z = offsetList(coords_z, off_z);
                shape_sx = 0;
                shape_ex = size_x;
                shape_sy = index;
                shape_ey = index + 1;
                shape_sz = 0;
                shape_ez = size_z;
                break;
            }
            case Z: {
                if (index < 0 || index >= size_z) {
                    return Shapes.empty();
                }
                if (coords_z.length == 2 && coords_z[0] + off_z == 0.0 && coords_z[1] + off_z == 1.0) {
                    return src;
                }
                if (coords_x.length == 2 && coords_y.length == 2 && coords_x[0] + off_x == 0.0 && coords_x[1] + off_x == 1.0 && coords_y[0] + off_y == 0.0 && coords_y[1] + off_y == 1.0) {
                    final int bitIdx = index + 0 * size_z + 0 * (size_z * size_y);
                    return ((bitset[bitIdx >>> 6] & 1L << bitIdx) == 0x0L) ? Shapes.empty() : Shapes.block();
                }
                final DoubleList list_x = offsetList(coords_x, off_x);
                final DoubleList list_y = offsetList(coords_y, off_y);
                final DoubleList list_z = CollisionUtil.ZERO_ONE;
                shape_sx = 0;
                shape_ex = size_x;
                shape_sy = 0;
                shape_ey = size_y;
                shape_sz = index;
                shape_ez = index + 1;
                break;
            }
            default: {
                throw new IllegalStateException("Unknown axis: " + String.valueOf(axis));
            }
        }
        final int local_len_x = shape_ex - shape_sx;
        final int local_len_y = shape_ey - shape_sy;
        final int local_len_z = shape_ez - shape_sz;
        final BitSetDiscreteVoxelShape shape = new BitSetDiscreteVoxelShape(local_len_x, local_len_y, local_len_z);
        final int bitset_mul_x = size_z * size_y;
        final int idx_off = shape_sz + shape_sy * size_z + shape_sx * bitset_mul_x;
        final int shape_mul_x = local_len_y * local_len_z;
        for (int x = 0; x < local_len_x; ++x) {
            boolean setX = false;
            for (int y = 0; y < local_len_y; ++y) {
                boolean setY = false;
                for (int z = 0; z < local_len_z; ++z) {
                    final int unslicedIdx = idx_off + z + y * size_z + x * bitset_mul_x;
                    if ((bitset[unslicedIdx >>> 6] & 1L << unslicedIdx) != 0x0L) {
                        setY = true;
                        setX = true;
                        shape.zMin = Math.min(shape.zMin, z);
                        shape.zMax = Math.max(shape.zMax, z + 1);
                        shape.storage.set(z + y * local_len_z + x * shape_mul_x);
                    }
                }
                if (setY) {
                    shape.yMin = Math.min(shape.yMin, y);
                    shape.yMax = Math.max(shape.yMax, y + 1);
                }
            }
            if (setX) {
                shape.xMin = Math.min(shape.xMin, x);
                shape.xMax = Math.max(shape.xMax, x + 1);
            }
        }
        DoubleList list_x;
        DoubleList list_y;
        DoubleList list_z;
        return shape.isEmpty() ? Shapes.empty() : new ArrayVoxelShape(shape, list_x, list_y, list_z);
    }
    
    public static VoxelShape sliceShape(final VoxelShape src, final Direction.Axis axis, final int index) {
        final VoxelShape ret = sliceShapeOptimised(src, axis, index);
        return ret;
    }
    
    public static boolean voxelShapeIntersectNoEmpty(final VoxelShape voxel, final AABB aabb) {
        if (voxel.isEmpty()) {
            return false;
        }
        final double off_x = voxel.moonrise$offsetX();
        final double off_y = voxel.moonrise$offsetY();
        final double off_z = voxel.moonrise$offsetZ();
        final double[] coords_x = voxel.moonrise$rootCoordinatesX();
        final double[] coords_y = voxel.moonrise$rootCoordinatesY();
        final double[] coords_z = voxel.moonrise$rootCoordinatesZ();
        final CachedShapeData cached_shape_data = voxel.moonrise$getCachedVoxelData();
        final int size_x = cached_shape_data.sizeX();
        final int size_y = cached_shape_data.sizeY();
        final int size_z = cached_shape_data.sizeZ();
        final int floor_min_x = Math.max(0, findFloor(coords_x, off_x, aabb.minX + 1.0E-7, 0, size_x));
        if (floor_min_x >= size_x) {
            return false;
        }
        final int ceil_max_x = Math.min(size_x, findFloor(coords_x, off_x, aabb.maxX - 1.0E-7, floor_min_x, size_x) + 1);
        if (floor_min_x >= ceil_max_x) {
            return false;
        }
        final int floor_min_y = Math.max(0, findFloor(coords_y, off_y, aabb.minY + 1.0E-7, 0, size_y));
        if (floor_min_y >= size_y) {
            return false;
        }
        final int ceil_max_y = Math.min(size_y, findFloor(coords_y, off_y, aabb.maxY - 1.0E-7, floor_min_y, size_y) + 1);
        if (floor_min_y >= ceil_max_y) {
            return false;
        }
        final int floor_min_z = Math.max(0, findFloor(coords_z, off_z, aabb.minZ + 1.0E-7, 0, size_z));
        if (floor_min_z >= size_z) {
            return false;
        }
        final int ceil_max_z = Math.min(size_z, findFloor(coords_z, off_z, aabb.maxZ - 1.0E-7, floor_min_z, size_z) + 1);
        if (floor_min_z >= ceil_max_z) {
            return false;
        }
        final long[] bitset = cached_shape_data.voxelSet();
        final int mul_x = size_y * size_z;
        for (int curr_x = floor_min_x; curr_x < ceil_max_x; ++curr_x) {
            for (int curr_y = floor_min_y; curr_y < ceil_max_y; ++curr_y) {
                for (int curr_z = floor_min_z; curr_z < ceil_max_z; ++curr_z) {
                    final int index = curr_z + curr_y * size_z + curr_x * mul_x;
                    if ((bitset[index >>> 6] & 1L << index) != 0x0L) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
    
    public static double collideX(final VoxelShape target, final AABB source, final double source_move) {
        final AABB single_aabb = target.moonrise$getSingleAABBRepresentation();
        if (single_aabb != null) {
            return collideX(single_aabb, source, source_move);
        }
        final double off_x = target.moonrise$offsetX();
        final double off_y = target.moonrise$offsetY();
        final double off_z = target.moonrise$offsetZ();
        final double[] coords_x = target.moonrise$rootCoordinatesX();
        final double[] coords_y = target.moonrise$rootCoordinatesY();
        final double[] coords_z = target.moonrise$rootCoordinatesZ();
        final CachedShapeData cached_shape_data = target.moonrise$getCachedVoxelData();
        final int size_x = cached_shape_data.sizeX();
        final int size_y = cached_shape_data.sizeY();
        final int size_z = cached_shape_data.sizeZ();
        final int floor_min_y = Math.max(0, findFloor(coords_y, off_y, source.minY + 1.0E-7, 0, size_y));
        if (floor_min_y >= size_y) {
            return source_move;
        }
        final int ceil_max_y = Math.min(size_y, findFloor(coords_y, off_y, source.maxY - 1.0E-7, floor_min_y, size_y) + 1);
        if (floor_min_y >= ceil_max_y) {
            return source_move;
        }
        final int floor_min_z = Math.max(0, findFloor(coords_z, off_z, source.minZ + 1.0E-7, 0, size_z));
        if (floor_min_z >= size_z) {
            return source_move;
        }
        final int ceil_max_z = Math.min(size_z, findFloor(coords_z, off_z, source.maxZ - 1.0E-7, floor_min_z, size_z) + 1);
        if (floor_min_z >= ceil_max_z) {
            return source_move;
        }
        final long[] bitset = cached_shape_data.voxelSet();
        if (source_move > 0.0) {
            final double source_max = source.maxX;
            final int ceil_max_x = findFloor(coords_x, off_x, source_max - 1.0E-7, 0, size_x) + 1;
            final int mul_x = size_y * size_z;
            for (int curr_x = ceil_max_x; curr_x < size_x; ++curr_x) {
                double max_dist = coords_x[curr_x] + off_x - source_max;
                if (max_dist >= source_move) {
                    return source_move;
                }
                if (max_dist >= -1.0E-7) {
                    max_dist = Math.min(max_dist, source_move);
                }
                for (int curr_y = floor_min_y; curr_y < ceil_max_y; ++curr_y) {
                    for (int curr_z = floor_min_z; curr_z < ceil_max_z; ++curr_z) {
                        final int index = curr_z + curr_y * size_z + curr_x * mul_x;
                        if ((bitset[index >>> 6] & 1L << index) != 0x0L) {
                            return max_dist;
                        }
                    }
                }
            }
            return source_move;
        }
        final double source_min = source.minX;
        final int floor_min_x = findFloor(coords_x, off_x, source_min + 1.0E-7, 0, size_x);
        final int mul_x = size_y * size_z;
        for (int curr_x = floor_min_x - 1; curr_x >= 0; --curr_x) {
            double max_dist = coords_x[curr_x + 1] + off_x - source_min;
            if (max_dist <= source_move) {
                return source_move;
            }
            if (max_dist <= 1.0E-7) {
                max_dist = Math.max(max_dist, source_move);
            }
            for (int curr_y = floor_min_y; curr_y < ceil_max_y; ++curr_y) {
                for (int curr_z = floor_min_z; curr_z < ceil_max_z; ++curr_z) {
                    final int index = curr_z + curr_y * size_z + curr_x * mul_x;
                    if ((bitset[index >>> 6] & 1L << index) != 0x0L) {
                        return max_dist;
                    }
                }
            }
        }
        return source_move;
    }
    
    public static double collideY(final VoxelShape target, final AABB source, final double source_move) {
        final AABB single_aabb = target.moonrise$getSingleAABBRepresentation();
        if (single_aabb != null) {
            return collideY(single_aabb, source, source_move);
        }
        final double off_x = target.moonrise$offsetX();
        final double off_y = target.moonrise$offsetY();
        final double off_z = target.moonrise$offsetZ();
        final double[] coords_x = target.moonrise$rootCoordinatesX();
        final double[] coords_y = target.moonrise$rootCoordinatesY();
        final double[] coords_z = target.moonrise$rootCoordinatesZ();
        final CachedShapeData cached_shape_data = target.moonrise$getCachedVoxelData();
        final int size_x = cached_shape_data.sizeX();
        final int size_y = cached_shape_data.sizeY();
        final int size_z = cached_shape_data.sizeZ();
        final int floor_min_x = Math.max(0, findFloor(coords_x, off_x, source.minX + 1.0E-7, 0, size_x));
        if (floor_min_x >= size_x) {
            return source_move;
        }
        final int ceil_max_x = Math.min(size_x, findFloor(coords_x, off_x, source.maxX - 1.0E-7, floor_min_x, size_x) + 1);
        if (floor_min_x >= ceil_max_x) {
            return source_move;
        }
        final int floor_min_z = Math.max(0, findFloor(coords_z, off_z, source.minZ + 1.0E-7, 0, size_z));
        if (floor_min_z >= size_z) {
            return source_move;
        }
        final int ceil_max_z = Math.min(size_z, findFloor(coords_z, off_z, source.maxZ - 1.0E-7, floor_min_z, size_z) + 1);
        if (floor_min_z >= ceil_max_z) {
            return source_move;
        }
        final long[] bitset = cached_shape_data.voxelSet();
        if (source_move > 0.0) {
            final double source_max = source.maxY;
            final int ceil_max_y = findFloor(coords_y, off_y, source_max - 1.0E-7, 0, size_y) + 1;
            final int mul_x = size_y * size_z;
            for (int curr_y = ceil_max_y; curr_y < size_y; ++curr_y) {
                double max_dist = coords_y[curr_y] + off_y - source_max;
                if (max_dist >= source_move) {
                    return source_move;
                }
                if (max_dist >= -1.0E-7) {
                    max_dist = Math.min(max_dist, source_move);
                }
                for (int curr_x = floor_min_x; curr_x < ceil_max_x; ++curr_x) {
                    for (int curr_z = floor_min_z; curr_z < ceil_max_z; ++curr_z) {
                        final int index = curr_z + curr_y * size_z + curr_x * mul_x;
                        if ((bitset[index >>> 6] & 1L << index) != 0x0L) {
                            return max_dist;
                        }
                    }
                }
            }
            return source_move;
        }
        final double source_min = source.minY;
        final int floor_min_y = findFloor(coords_y, off_y, source_min + 1.0E-7, 0, size_y);
        final int mul_x = size_y * size_z;
        for (int curr_y = floor_min_y - 1; curr_y >= 0; --curr_y) {
            double max_dist = coords_y[curr_y + 1] + off_y - source_min;
            if (max_dist <= source_move) {
                return source_move;
            }
            if (max_dist <= 1.0E-7) {
                max_dist = Math.max(max_dist, source_move);
            }
            for (int curr_x = floor_min_x; curr_x < ceil_max_x; ++curr_x) {
                for (int curr_z = floor_min_z; curr_z < ceil_max_z; ++curr_z) {
                    final int index = curr_z + curr_y * size_z + curr_x * mul_x;
                    if ((bitset[index >>> 6] & 1L << index) != 0x0L) {
                        return max_dist;
                    }
                }
            }
        }
        return source_move;
    }
    
    public static double collideZ(final VoxelShape target, final AABB source, final double source_move) {
        final AABB single_aabb = target.moonrise$getSingleAABBRepresentation();
        if (single_aabb != null) {
            return collideZ(single_aabb, source, source_move);
        }
        final double off_x = target.moonrise$offsetX();
        final double off_y = target.moonrise$offsetY();
        final double off_z = target.moonrise$offsetZ();
        final double[] coords_x = target.moonrise$rootCoordinatesX();
        final double[] coords_y = target.moonrise$rootCoordinatesY();
        final double[] coords_z = target.moonrise$rootCoordinatesZ();
        final CachedShapeData cached_shape_data = target.moonrise$getCachedVoxelData();
        final int size_x = cached_shape_data.sizeX();
        final int size_y = cached_shape_data.sizeY();
        final int size_z = cached_shape_data.sizeZ();
        final int floor_min_x = Math.max(0, findFloor(coords_x, off_x, source.minX + 1.0E-7, 0, size_x));
        if (floor_min_x >= size_x) {
            return source_move;
        }
        final int ceil_max_x = Math.min(size_x, findFloor(coords_x, off_x, source.maxX - 1.0E-7, floor_min_x, size_x) + 1);
        if (floor_min_x >= ceil_max_x) {
            return source_move;
        }
        final int floor_min_y = Math.max(0, findFloor(coords_y, off_y, source.minY + 1.0E-7, 0, size_y));
        if (floor_min_y >= size_y) {
            return source_move;
        }
        final int ceil_max_y = Math.min(size_y, findFloor(coords_y, off_y, source.maxY - 1.0E-7, floor_min_y, size_y) + 1);
        if (floor_min_y >= ceil_max_y) {
            return source_move;
        }
        final long[] bitset = cached_shape_data.voxelSet();
        if (source_move > 0.0) {
            final double source_max = source.maxZ;
            final int ceil_max_z = findFloor(coords_z, off_z, source_max - 1.0E-7, 0, size_z) + 1;
            final int mul_x = size_y * size_z;
            for (int curr_z = ceil_max_z; curr_z < size_z; ++curr_z) {
                double max_dist = coords_z[curr_z] + off_z - source_max;
                if (max_dist >= source_move) {
                    return source_move;
                }
                if (max_dist >= -1.0E-7) {
                    max_dist = Math.min(max_dist, source_move);
                }
                for (int curr_x = floor_min_x; curr_x < ceil_max_x; ++curr_x) {
                    for (int curr_y = floor_min_y; curr_y < ceil_max_y; ++curr_y) {
                        final int index = curr_z + curr_y * size_z + curr_x * mul_x;
                        if ((bitset[index >>> 6] & 1L << index) != 0x0L) {
                            return max_dist;
                        }
                    }
                }
            }
            return source_move;
        }
        final double source_min = source.minZ;
        final int floor_min_z = findFloor(coords_z, off_z, source_min + 1.0E-7, 0, size_z);
        final int mul_x = size_y * size_z;
        for (int curr_z = floor_min_z - 1; curr_z >= 0; --curr_z) {
            double max_dist = coords_z[curr_z + 1] + off_z - source_min;
            if (max_dist <= source_move) {
                return source_move;
            }
            if (max_dist <= 1.0E-7) {
                max_dist = Math.max(max_dist, source_move);
            }
            for (int curr_x = floor_min_x; curr_x < ceil_max_x; ++curr_x) {
                for (int curr_y = floor_min_y; curr_y < ceil_max_y; ++curr_y) {
                    final int index = curr_z + curr_y * size_z + curr_x * mul_x;
                    if ((bitset[index >>> 6] & 1L << index) != 0x0L) {
                        return max_dist;
                    }
                }
            }
        }
        return source_move;
    }
    
    public static boolean strictlyContains(final VoxelShape voxel, final Vec3 point) {
        return strictlyContains(voxel, point.x, point.y, point.z);
    }
    
    public static boolean strictlyContains(final VoxelShape voxel, final double x, final double y, final double z) {
        final AABB single_aabb = voxel.moonrise$getSingleAABBRepresentation();
        if (single_aabb != null) {
            return single_aabb.contains(x, y, z);
        }
        if (voxel.isEmpty()) {
            return false;
        }
        final double off_x = voxel.moonrise$offsetX();
        final double off_y = voxel.moonrise$offsetY();
        final double off_z = voxel.moonrise$offsetZ();
        final double[] coords_x = voxel.moonrise$rootCoordinatesX();
        final double[] coords_y = voxel.moonrise$rootCoordinatesY();
        final double[] coords_z = voxel.moonrise$rootCoordinatesZ();
        final CachedShapeData cached_shape_data = voxel.moonrise$getCachedVoxelData();
        final int size_x = cached_shape_data.sizeX();
        final int size_y = cached_shape_data.sizeY();
        final int size_z = cached_shape_data.sizeZ();
        final int index_x = findFloor(coords_x, off_x, x, 0, size_x);
        if (index_x < 0 || index_x >= size_x) {
            return false;
        }
        final int index_y = findFloor(coords_y, off_y, y, 0, size_y);
        if (index_y < 0 || index_y >= size_y) {
            return false;
        }
        final int index_z = findFloor(coords_z, off_z, z, 0, size_z);
        if (index_z < 0 || index_z >= size_z) {
            return false;
        }
        final int index = index_z + index_y * size_z + index_x * (size_z * size_y);
        final long[] bitset = cached_shape_data.voxelSet();
        return (bitset[index >>> 6] & 1L << index) != 0x0L;
    }
    
    private static int makeBitset(final boolean ft, final boolean tf, final boolean tt) {
        return (ft ? 1 : 0) << 1 | (tf ? 1 : 0) << 2 | (tt ? 1 : 0) << 3;
    }
    
    private static BitSetDiscreteVoxelShape merge(final CachedShapeData shapeDataFirst, final CachedShapeData shapeDataSecond, final MergedVoxelCoordinateList mergedX, final MergedVoxelCoordinateList mergedY, final MergedVoxelCoordinateList mergedZ, final int booleanOp) {
        final int sizeX = mergedX.voxels;
        final int sizeY = mergedY.voxels;
        final int sizeZ = mergedZ.voxels;
        final long[] s1Voxels = shapeDataFirst.voxelSet();
        final long[] s2Voxels = shapeDataSecond.voxelSet();
        final int s1Mul1 = shapeDataFirst.sizeZ();
        final int s1Mul2 = s1Mul1 * shapeDataFirst.sizeY();
        final int s2Mul1 = shapeDataSecond.sizeZ();
        final int s2Mul2 = s2Mul1 * shapeDataSecond.sizeY();
        final BitSetDiscreteVoxelShape ret = new BitSetDiscreteVoxelShape(sizeX, sizeY, sizeZ);
        boolean empty = true;
        int mergedIdx = 0;
        for (int idxX = 0; idxX < sizeX; ++idxX) {
            final int s1x = mergedX.firstIndices[idxX];
            final int s2x = mergedX.secondIndices[idxX];
            boolean setX = false;
            for (int idxY = 0; idxY < sizeY; ++idxY) {
                final int s1y = mergedY.firstIndices[idxY];
                final int s2y = mergedY.secondIndices[idxY];
                boolean setY = false;
                for (int idxZ = 0; idxZ < sizeZ; ++idxZ) {
                    final int s1z = mergedZ.firstIndices[idxZ];
                    final int s2z = mergedZ.secondIndices[idxZ];
                    int idx1;
                    final int isS1Full = ((s1x | s1y | s1z) < 0) ? 0 : ((int)(s1Voxels[(idx1 = s1z + s1y * s1Mul1 + s1x * s1Mul2) >>> 6] >>> idx1 & 0x1L));
                    int idx2;
                    final int isS2Full = ((s2x | s2y | s2z) < 0) ? 0 : ((int)(s2Voxels[(idx2 = s2z + s2y * s2Mul1 + s2x * s2Mul2) >>> 6] >>> idx2 & 0x1L));
                    final boolean res = (booleanOp & 1 << (isS2Full | isS1Full << 1)) != 0x0;
                    setY |= res;
                    setX |= res;
                    if (res) {
                        empty = false;
                        ret.zMin = Math.min(ret.zMin, idxZ);
                        ret.zMax = Math.max(ret.zMax, idxZ + 1);
                        ret.storage.set(mergedIdx);
                    }
                    ++mergedIdx;
                }
                if (setY) {
                    ret.yMin = Math.min(ret.yMin, idxY);
                    ret.yMax = Math.max(ret.yMax, idxY + 1);
                }
            }
            if (setX) {
                ret.xMin = Math.min(ret.xMin, idxX);
                ret.xMax = Math.max(ret.xMax, idxX + 1);
            }
        }
        return empty ? null : ret;
    }
    
    private static boolean isMergeEmpty(final CachedShapeData shapeDataFirst, final CachedShapeData shapeDataSecond, final MergedVoxelCoordinateList mergedX, final MergedVoxelCoordinateList mergedY, final MergedVoxelCoordinateList mergedZ, final int booleanOp) {
        final int sizeX = mergedX.voxels;
        final int sizeY = mergedY.voxels;
        final int sizeZ = mergedZ.voxels;
        final long[] s1Voxels = shapeDataFirst.voxelSet();
        final long[] s2Voxels = shapeDataSecond.voxelSet();
        final int s1Mul1 = shapeDataFirst.sizeZ();
        final int s1Mul2 = s1Mul1 * shapeDataFirst.sizeY();
        final int s2Mul1 = shapeDataSecond.sizeZ();
        final int s2Mul2 = s2Mul1 * shapeDataSecond.sizeY();
        for (int idxX = 0; idxX < sizeX; ++idxX) {
            final int s1x = mergedX.firstIndices[idxX];
            final int s2x = mergedX.secondIndices[idxX];
            for (int idxY = 0; idxY < sizeY; ++idxY) {
                final int s1y = mergedY.firstIndices[idxY];
                final int s2y = mergedY.secondIndices[idxY];
                for (int idxZ = 0; idxZ < sizeZ; ++idxZ) {
                    final int s1z = mergedZ.firstIndices[idxZ];
                    final int s2z = mergedZ.secondIndices[idxZ];
                    int idx1;
                    final int isS1Full = ((s1x | s1y | s1z) < 0) ? 0 : ((int)(s1Voxels[(idx1 = s1z + s1y * s1Mul1 + s1x * s1Mul2) >>> 6] >>> idx1 & 0x1L));
                    int idx2;
                    final int isS2Full = ((s2x | s2y | s2z) < 0) ? 0 : ((int)(s2Voxels[(idx2 = s2z + s2y * s2Mul1 + s2x * s2Mul2) >>> 6] >>> idx2 & 0x1L));
                    final boolean res = (booleanOp & 1 << (isS2Full | isS1Full << 1)) != 0x0;
                    if (res) {
                        return false;
                    }
                }
            }
        }
        return true;
    }
    
    public static VoxelShape joinOptimized(final VoxelShape first, final VoxelShape second, final BooleanOp operator) {
        return joinUnoptimized(first, second, operator).optimize();
    }
    
    public static VoxelShape joinUnoptimized(final VoxelShape first, final VoxelShape second, final BooleanOp operator) {
        final boolean ff = operator.apply(false, false);
        if (ff) {
            throw new UnsupportedOperationException("Ambiguous operator: (false, false) -> true");
        }
        final boolean tt = operator.apply(true, true);
        if (first == second) {
            return tt ? first : Shapes.empty();
        }
        final boolean ft = operator.apply(false, true);
        final boolean tf = operator.apply(true, false);
        if (first.isEmpty()) {
            return ft ? second : Shapes.empty();
        }
        if (second.isEmpty()) {
            return tf ? first : Shapes.empty();
        }
        if (!tt) {
            final AABB aabbF = first.moonrise$getSingleAABBRepresentation();
            final AABB aabbS = second.moonrise$getSingleAABBRepresentation();
            final boolean hasAABBF = aabbF != null;
            final boolean hasAABBS = aabbS != null;
            boolean intersect;
            if (hasAABBF | hasAABBS) {
                if (hasAABBF & hasAABBS) {
                    intersect = voxelShapeIntersect(aabbF, aabbS);
                }
                else if (hasAABBF) {
                    intersect = voxelShapeIntersectNoEmpty(second, aabbF);
                }
                else {
                    intersect = voxelShapeIntersectNoEmpty(first, aabbS);
                }
            }
            else {
                intersect = voxelShapeIntersect(first.bounds(), second.bounds());
            }
            if (!intersect) {
                if (!tf & !ft) {
                    return Shapes.empty();
                }
                if (!tf | !ft) {
                    return tf ? first : second;
                }
            }
        }
        final MergedVoxelCoordinateList mergedX = MergedVoxelCoordinateList.merge(first.moonrise$rootCoordinatesX(), first.moonrise$offsetX(), second.moonrise$rootCoordinatesX(), second.moonrise$offsetX(), ft, tf);
        if (mergedX == null) {
            return Shapes.empty();
        }
        final MergedVoxelCoordinateList mergedY = MergedVoxelCoordinateList.merge(first.moonrise$rootCoordinatesY(), first.moonrise$offsetY(), second.moonrise$rootCoordinatesY(), second.moonrise$offsetY(), ft, tf);
        if (mergedY == null) {
            return Shapes.empty();
        }
        final MergedVoxelCoordinateList mergedZ = MergedVoxelCoordinateList.merge(first.moonrise$rootCoordinatesZ(), first.moonrise$offsetZ(), second.moonrise$rootCoordinatesZ(), second.moonrise$offsetZ(), ft, tf);
        if (mergedZ == null) {
            return Shapes.empty();
        }
        final CachedShapeData shapeDataFirst = first.moonrise$getCachedVoxelData();
        final CachedShapeData shapeDataSecond = second.moonrise$getCachedVoxelData();
        final BitSetDiscreteVoxelShape mergedShape = merge(shapeDataFirst, shapeDataSecond, mergedX, mergedY, mergedZ, makeBitset(ft, tf, tt));
        if (mergedShape == null) {
            return Shapes.empty();
        }
        return new ArrayVoxelShape(mergedShape, mergedX.wrapCoords(), mergedY.wrapCoords(), mergedZ.wrapCoords());
    }
    
    public static boolean isJoinNonEmpty(final VoxelShape first, final VoxelShape second, final BooleanOp operator) {
        final boolean ff = operator.apply(false, false);
        if (ff) {
            throw new UnsupportedOperationException("Ambiguous operator: (false, false) -> true");
        }
        final boolean firstEmpty = first.isEmpty();
        final boolean secondEmpty = second.isEmpty();
        if (firstEmpty | secondEmpty) {
            return operator.apply(!firstEmpty, !secondEmpty);
        }
        final boolean tt = operator.apply(true, true);
        if (first == second) {
            return tt;
        }
        final boolean ft = operator.apply(false, true);
        final boolean tf = operator.apply(true, false);
        final AABB aabbF = first.moonrise$getSingleAABBRepresentation();
        final AABB aabbS = second.moonrise$getSingleAABBRepresentation();
        final boolean hasAABBF = aabbF != null;
        final boolean hasAABBS = aabbS != null;
        if (hasAABBF | hasAABBS) {
            boolean intersect;
            if (hasAABBF & hasAABBS) {
                intersect = voxelShapeIntersect(aabbF, aabbS);
            }
            else if (hasAABBF) {
                intersect = voxelShapeIntersectNoEmpty(second, aabbF);
            }
            else {
                intersect = voxelShapeIntersectNoEmpty(first, aabbS);
            }
            if (!intersect) {
                return tf | ft;
            }
            if (tt) {
                return true;
            }
        }
        else {
            final boolean intersect = voxelShapeIntersect(first.bounds(), second.bounds());
            if (!intersect) {
                return tf | ft;
            }
        }
        final MergedVoxelCoordinateList mergedX = MergedVoxelCoordinateList.merge(first.moonrise$rootCoordinatesX(), first.moonrise$offsetX(), second.moonrise$rootCoordinatesX(), second.moonrise$offsetX(), ft, tf);
        if (mergedX == null) {
            return false;
        }
        final MergedVoxelCoordinateList mergedY = MergedVoxelCoordinateList.merge(first.moonrise$rootCoordinatesY(), first.moonrise$offsetY(), second.moonrise$rootCoordinatesY(), second.moonrise$offsetY(), ft, tf);
        if (mergedY == null) {
            return false;
        }
        final MergedVoxelCoordinateList mergedZ = MergedVoxelCoordinateList.merge(first.moonrise$rootCoordinatesZ(), first.moonrise$offsetZ(), second.moonrise$rootCoordinatesZ(), second.moonrise$offsetZ(), ft, tf);
        if (mergedZ == null) {
            return false;
        }
        final CachedShapeData shapeDataFirst = first.moonrise$getCachedVoxelData();
        final CachedShapeData shapeDataSecond = second.moonrise$getCachedVoxelData();
        return !isMergeEmpty(shapeDataFirst, shapeDataSecond, mergedX, mergedY, mergedZ, makeBitset(ft, tf, tt));
    }
    
    public static boolean equals(final DiscreteVoxelShape shape1, final DiscreteVoxelShape shape2) {
        final CachedShapeData cachedShapeData1 = shape1.moonrise$getOrCreateCachedShapeData();
        final CachedShapeData cachedShapeData2 = shape2.moonrise$getOrCreateCachedShapeData();
        final boolean isEmpty1 = cachedShapeData1.isEmpty();
        final boolean isEmpty2 = cachedShapeData2.isEmpty();
        return (isEmpty1 & isEmpty2) || (!(isEmpty1 ^ isEmpty2) && cachedShapeData1.hasSingleAABB() == cachedShapeData2.hasSingleAABB() && cachedShapeData1.sizeX() == cachedShapeData2.sizeX() && cachedShapeData1.sizeY() == cachedShapeData2.sizeY() && cachedShapeData1.sizeZ() == cachedShapeData2.sizeZ() && Arrays.equals(cachedShapeData1.voxelSet(), cachedShapeData2.voxelSet()));
    }
    
    public static boolean equals(final VoxelShape shape1, final VoxelShape shape2) {
        return (shape1.isEmpty() & shape2.isEmpty()) || (!(shape1.isEmpty() ^ shape2.isEmpty()) && equals(shape1.shape, shape2.shape) && shape1.getCoords(Direction.Axis.X).equals(shape2.getCoords(Direction.Axis.X)) && shape1.getCoords(Direction.Axis.Y).equals(shape2.getCoords(Direction.Axis.Y)) && shape1.getCoords(Direction.Axis.Z).equals(shape2.getCoords(Direction.Axis.Z)));
    }
    
    public static boolean areAnyFull(final DiscreteVoxelShape shape) {
        if (shape.isEmpty()) {
            return false;
        }
        final int sizeX = shape.getXSize();
        final int sizeY = shape.getYSize();
        final int sizeZ = shape.getZSize();
        for (int x = 0; x < sizeX; ++x) {
            for (int y = 0; y < sizeY; ++y) {
                for (int z = 0; z < sizeZ; ++z) {
                    if (shape.isFull(x, y, z)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
    
    public static String shapeMismatch(final DiscreteVoxelShape shape1, final DiscreteVoxelShape shape2) {
        final CachedShapeData cachedShapeData1 = shape1.moonrise$getOrCreateCachedShapeData();
        final CachedShapeData cachedShapeData2 = shape2.moonrise$getOrCreateCachedShapeData();
        final boolean isEmpty1 = cachedShapeData1.isEmpty();
        final boolean isEmpty2 = cachedShapeData2.isEmpty();
        if (isEmpty1 & isEmpty2) {
            return null;
        }
        if (isEmpty1 ^ isEmpty2) {
            return null;
        }
        if (cachedShapeData1.sizeX() != cachedShapeData2.sizeX()) {
            return "size x: " + cachedShapeData1.sizeX() + " != " + cachedShapeData2.sizeX();
        }
        if (cachedShapeData1.sizeY() != cachedShapeData2.sizeY()) {
            return "size y: " + cachedShapeData1.sizeY() + " != " + cachedShapeData2.sizeY();
        }
        if (cachedShapeData1.sizeZ() != cachedShapeData2.sizeZ()) {
            return "size z: " + cachedShapeData1.sizeZ() + " != " + cachedShapeData2.sizeZ();
        }
        final StringBuilder ret = new StringBuilder();
        final int sizeX = cachedShapeData1.sizeX();
        final int sizeY = cachedShapeData1.sizeY();
        final int sizeZ = cachedShapeData1.sizeZ();
        boolean first = true;
        for (int x = 0; x < sizeX; ++x) {
            for (int y = 0; y < sizeY; ++y) {
                for (int z = 0; z < sizeZ; ++z) {
                    final boolean isFull1 = shape1.isFull(x, y, z);
                    final boolean isFull2 = shape2.isFull(x, y, z);
                    if (isFull1 != isFull2) {
                        if (first) {
                            first = false;
                        }
                        else {
                            ret.append(", ");
                        }
                        ret.append("(").append(x).append(",").append(y).append(",").append(z).append("): shape1: ").append(isFull1).append(", shape2: ").append(isFull2);
                    }
                }
            }
        }
        return ret.isEmpty() ? null : ret.toString();
    }
    
    public static AABB offsetX(final AABB box, final double dx) {
        return new AABB(box.minX + dx, box.minY, box.minZ, box.maxX + dx, box.maxY, box.maxZ);
    }
    
    public static AABB offsetY(final AABB box, final double dy) {
        return new AABB(box.minX, box.minY + dy, box.minZ, box.maxX, box.maxY + dy, box.maxZ);
    }
    
    public static AABB offsetZ(final AABB box, final double dz) {
        return new AABB(box.minX, box.minY, box.minZ + dz, box.maxX, box.maxY, box.maxZ + dz);
    }
    
    public static AABB expandRight(final AABB box, final double dx) {
        return new AABB(box.minX, box.minY, box.minZ, box.maxX + dx, box.maxY, box.maxZ);
    }
    
    public static AABB expandLeft(final AABB box, final double dx) {
        return new AABB(box.minX - dx, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ);
    }
    
    public static AABB expandUpwards(final AABB box, final double dy) {
        return new AABB(box.minX, box.minY, box.minZ, box.maxX, box.maxY + dy, box.maxZ);
    }
    
    public static AABB expandDownwards(final AABB box, final double dy) {
        return new AABB(box.minX, box.minY - dy, box.minZ, box.maxX, box.maxY, box.maxZ);
    }
    
    public static AABB expandForwards(final AABB box, final double dz) {
        return new AABB(box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ + dz);
    }
    
    public static AABB expandBackwards(final AABB box, final double dz) {
        return new AABB(box.minX, box.minY, box.minZ - dz, box.maxX, box.maxY, box.maxZ);
    }
    
    public static AABB cutRight(final AABB box, final double dx) {
        return new AABB(box.maxX, box.minY, box.minZ, box.maxX + dx, box.maxY, box.maxZ);
    }
    
    public static AABB cutLeft(final AABB box, final double dx) {
        return new AABB(box.minX + dx, box.minY, box.minZ, box.minX, box.maxY, box.maxZ);
    }
    
    public static AABB cutUpwards(final AABB box, final double dy) {
        return new AABB(box.minX, box.maxY, box.minZ, box.maxX, box.maxY + dy, box.maxZ);
    }
    
    public static AABB cutDownwards(final AABB box, final double dy) {
        return new AABB(box.minX, box.minY + dy, box.minZ, box.maxX, box.minY, box.maxZ);
    }
    
    public static AABB cutForwards(final AABB box, final double dz) {
        return new AABB(box.minX, box.minY, box.maxZ, box.maxX, box.maxY, box.maxZ + dz);
    }
    
    public static AABB cutBackwards(final AABB box, final double dz) {
        return new AABB(box.minX, box.minY, box.minZ + dz, box.maxX, box.maxY, box.minZ);
    }
    
    public static double performAABBCollisionsX(final AABB currentBoundingBox, double value, final List<AABB> potentialCollisions) {
        for (int i = 0, len = potentialCollisions.size(); i < len; ++i) {
            final AABB target = potentialCollisions.get(i);
            value = collideX(target, currentBoundingBox, value);
        }
        return value;
    }
    
    public static double performAABBCollisionsY(final AABB currentBoundingBox, double value, final List<AABB> potentialCollisions) {
        for (int i = 0, len = potentialCollisions.size(); i < len; ++i) {
            final AABB target = potentialCollisions.get(i);
            value = collideY(target, currentBoundingBox, value);
        }
        return value;
    }
    
    public static double performAABBCollisionsZ(final AABB currentBoundingBox, double value, final List<AABB> potentialCollisions) {
        for (int i = 0, len = potentialCollisions.size(); i < len; ++i) {
            final AABB target = potentialCollisions.get(i);
            value = collideZ(target, currentBoundingBox, value);
        }
        return value;
    }
    
    public static double performVoxelCollisionsX(final AABB currentBoundingBox, double value, final List<VoxelShape> potentialCollisions) {
        for (int i = 0, len = potentialCollisions.size(); i < len; ++i) {
            final VoxelShape target = potentialCollisions.get(i);
            value = collideX(target, currentBoundingBox, value);
        }
        return value;
    }
    
    public static double performVoxelCollisionsY(final AABB currentBoundingBox, double value, final List<VoxelShape> potentialCollisions) {
        for (int i = 0, len = potentialCollisions.size(); i < len; ++i) {
            final VoxelShape target = potentialCollisions.get(i);
            value = collideY(target, currentBoundingBox, value);
        }
        return value;
    }
    
    public static double performVoxelCollisionsZ(final AABB currentBoundingBox, double value, final List<VoxelShape> potentialCollisions) {
        for (int i = 0, len = potentialCollisions.size(); i < len; ++i) {
            final VoxelShape target = potentialCollisions.get(i);
            value = collideZ(target, currentBoundingBox, value);
        }
        return value;
    }
    
    public static Vec3 performVoxelCollisions(final Vec3 moveVector, AABB axisalignedbb, final List<VoxelShape> potentialCollisions) {
        double x = moveVector.x;
        double y = moveVector.y;
        double z = moveVector.z;
        if (y != 0.0) {
            y = performVoxelCollisionsY(axisalignedbb, y, potentialCollisions);
            if (y != 0.0) {
                axisalignedbb = offsetY(axisalignedbb, y);
            }
        }
        final boolean xSmaller = Math.abs(x) < Math.abs(z);
        if (xSmaller && z != 0.0) {
            z = performVoxelCollisionsZ(axisalignedbb, z, potentialCollisions);
            if (z != 0.0) {
                axisalignedbb = offsetZ(axisalignedbb, z);
            }
        }
        if (x != 0.0) {
            x = performVoxelCollisionsX(axisalignedbb, x, potentialCollisions);
            if (!xSmaller && x != 0.0) {
                axisalignedbb = offsetX(axisalignedbb, x);
            }
        }
        if (!xSmaller && z != 0.0) {
            z = performVoxelCollisionsZ(axisalignedbb, z, potentialCollisions);
        }
        return new Vec3(x, y, z);
    }
    
    public static Vec3 performAABBCollisions(final Vec3 moveVector, AABB axisalignedbb, final List<AABB> potentialCollisions) {
        double x = moveVector.x;
        double y = moveVector.y;
        double z = moveVector.z;
        if (y != 0.0) {
            y = performAABBCollisionsY(axisalignedbb, y, potentialCollisions);
            if (y != 0.0) {
                axisalignedbb = offsetY(axisalignedbb, y);
            }
        }
        final boolean xSmaller = Math.abs(x) < Math.abs(z);
        if (xSmaller && z != 0.0) {
            z = performAABBCollisionsZ(axisalignedbb, z, potentialCollisions);
            if (z != 0.0) {
                axisalignedbb = offsetZ(axisalignedbb, z);
            }
        }
        if (x != 0.0) {
            x = performAABBCollisionsX(axisalignedbb, x, potentialCollisions);
            if (!xSmaller && x != 0.0) {
                axisalignedbb = offsetX(axisalignedbb, x);
            }
        }
        if (!xSmaller && z != 0.0) {
            z = performAABBCollisionsZ(axisalignedbb, z, potentialCollisions);
        }
        return new Vec3(x, y, z);
    }
    
    public static Vec3 performCollisions(final Vec3 moveVector, AABB axisalignedbb, final List<VoxelShape> voxels, final List<AABB> aabbs) {
        if (voxels.isEmpty()) {
            return performAABBCollisions(moveVector, axisalignedbb, aabbs);
        }
        double x = moveVector.x;
        double y = moveVector.y;
        double z = moveVector.z;
        if (y != 0.0) {
            y = performAABBCollisionsY(axisalignedbb, y, aabbs);
            y = performVoxelCollisionsY(axisalignedbb, y, voxels);
            if (y != 0.0) {
                axisalignedbb = offsetY(axisalignedbb, y);
            }
        }
        final boolean xSmaller = Math.abs(x) < Math.abs(z);
        if (xSmaller && z != 0.0) {
            z = performAABBCollisionsZ(axisalignedbb, z, aabbs);
            z = performVoxelCollisionsZ(axisalignedbb, z, voxels);
            if (z != 0.0) {
                axisalignedbb = offsetZ(axisalignedbb, z);
            }
        }
        if (x != 0.0) {
            x = performAABBCollisionsX(axisalignedbb, x, aabbs);
            x = performVoxelCollisionsX(axisalignedbb, x, voxels);
            if (!xSmaller && x != 0.0) {
                axisalignedbb = offsetX(axisalignedbb, x);
            }
        }
        if (!xSmaller && z != 0.0) {
            z = performAABBCollisionsZ(axisalignedbb, z, aabbs);
            z = performVoxelCollisionsZ(axisalignedbb, z, voxels);
        }
        return new Vec3(x, y, z);
    }
    
    public static boolean isCollidingWithBorder(final WorldBorder worldborder, final AABB boundingBox) {
        return isCollidingWithBorder(worldborder, boundingBox.minX, boundingBox.maxX, boundingBox.minZ, boundingBox.maxZ);
    }
    
    public static boolean isCollidingWithBorder(final WorldBorder worldborder, final double boxMinX, final double boxMaxX, final double boxMinZ, final double boxMaxZ) {
        final double borderMinX = Math.floor(worldborder.getMinX());
        final double borderMaxX = Math.ceil(worldborder.getMaxX());
        final double borderMinZ = Math.floor(worldborder.getMinZ());
        final double borderMaxZ = Math.ceil(worldborder.getMaxZ());
        return borderMinX - boxMinX > 1.0E-7 || borderMaxX - boxMaxX < -1.0E-7 || borderMinZ - boxMinZ > 1.0E-7 || borderMaxZ - boxMaxZ < -1.0E-7;
    }
    
    private static double min(final double x, final double y) {
        return (x < y) ? x : y;
    }
    
    private static double max(final double x, final double y) {
        return (x > y) ? x : y;
    }
    
    public static boolean getCollisionsForBlocksOrWorldBorder(final Level world, final Entity entity, final AABB aabb, final List<VoxelShape> intoVoxel, final List<AABB> intoAABB, final int collisionFlags, final BiPredicate<BlockState, BlockPos> predicate) {
        final boolean checkOnly = (collisionFlags & 0x8) != 0x0;
        boolean ret = false;
        if ((collisionFlags & 0x4) != 0x0) {
            final WorldBorder worldBorder = world.getWorldBorder();
            if (isCollidingWithBorder(worldBorder, aabb) && entity != null && worldBorder.isInsideCloseToBorder(entity, aabb)) {
                if (checkOnly) {
                    return true;
                }
                final VoxelShape borderShape = worldBorder.getCollisionShape();
                intoVoxel.add(borderShape);
                ret = true;
            }
        }
        final int minSection = world.getMinSectionY();
        final int minBlockY = Math.max((minSection << 4) - 1, Mth.floor(aabb.minY - 1.0E-7) - 1);
        final int maxBlockY = Math.min((WorldUtil.getMaxSection(world) << 4) + 16, Mth.floor(aabb.maxY + 1.0E-7) + 1);
        if (minBlockY > maxBlockY) {
            return ret;
        }
        final int minBlockX = Mth.floor(aabb.minX - 1.0E-7) - 1;
        final int maxBlockX = Mth.floor(aabb.maxX + 1.0E-7) + 1;
        final int minBlockZ = Mth.floor(aabb.minZ - 1.0E-7) - 1;
        final int maxBlockZ = Mth.floor(aabb.maxZ + 1.0E-7) + 1;
        final BlockPos.MutableBlockPos mutablePos = new BlockPos.MutableBlockPos();
        final CollisionContext collisionShape = new LazyEntityCollisionContext(entity);
        final boolean useEntityCollisionShape = LazyEntityCollisionContext.useEntityCollisionShape(world, entity);
        final int minChunkX = minBlockX >> 4;
        final int maxChunkX = maxBlockX >> 4;
        final int minChunkY = minBlockY >> 4;
        final int maxChunkY = maxBlockY >> 4;
        final int minChunkZ = minBlockZ >> 4;
        final int maxChunkZ = maxBlockZ >> 4;
        final boolean loadChunks = (collisionFlags & 0x1) != 0x0;
        final boolean addTicket = (collisionFlags & 0x10) != 0x0;
        final boolean unloadedChunks = (collisionFlags & 0x2) != 0x0;
        final ChunkSource chunkSource = world.getChunkSource();
        for (int currChunkZ = minChunkZ; currChunkZ <= maxChunkZ; ++currChunkZ) {
            for (int currChunkX = minChunkX; currChunkX <= maxChunkX; ++currChunkX) {
                final ChunkAccess chunk = chunkSource.getChunk(currChunkX, currChunkZ, ChunkStatus.FULL, loadChunks);
                if (chunk == null) {
                    if (unloadedChunks) {
                        if (checkOnly) {
                            return true;
                        }
                        intoAABB.add(getBoxForChunk(currChunkX, currChunkZ));
                        ret = true;
                    }
                }
                else {
                    if (addTicket && chunk.movementTicketNeedsUpdate() && chunkSource instanceof ServerChunkCache) {
                        final ServerChunkCache chunkCache = (ServerChunkCache)chunkSource;
                        chunkCache.addTicketAtLevel(TicketType.ENTITY_MOVEMENT, chunk.getPos(), 31);
                        chunk.updatedMovementTicket();
                    }
                    final LevelChunkSection[] sections = chunk.sections;
                    final int sectionsLen = chunk.sectionsLen;
                    for (int currChunkY = minChunkY; currChunkY <= maxChunkY; ++currChunkY) {
                        final int sectionIdx = currChunkY - minSection;
                        if ((sectionIdx | sectionsLen - sectionIdx - 1) >= 0) {
                            final LevelChunkSection section = sections[sectionIdx];
                            if (!section.hasOnlyAir()) {
                                final boolean hasSpecial = section.moonrise$hasSpecialCollidingBlocks();
                                final int sectionAdjust = hasSpecial ? 0 : 1;
                                final PalettedContainer<BlockState> blocks = section.states;
                                final int minXIterate = (currChunkX == minChunkX) ? ((minBlockX & 0xF) + sectionAdjust) : 0;
                                final int maxXIterate = (currChunkX == maxChunkX) ? ((maxBlockX & 0xF) - sectionAdjust) : 15;
                                final int minZIterate = (currChunkZ == minChunkZ) ? ((minBlockZ & 0xF) + sectionAdjust) : 0;
                                final int maxZIterate = (currChunkZ == maxChunkZ) ? ((maxBlockZ & 0xF) - sectionAdjust) : 15;
                                final int minYIterate = (currChunkY == minChunkY) ? ((minBlockY & 0xF) + sectionAdjust) : 0;
                                for (int maxYIterate = (currChunkY == maxChunkY) ? ((maxBlockY & 0xF) - sectionAdjust) : 15, currY = minYIterate; currY <= maxYIterate; ++currY) {
                                    final int blockY = currY | currChunkY << 4;
                                    for (int currZ = minZIterate; currZ <= maxZIterate; ++currZ) {
                                        final int blockZ = currZ | currChunkZ << 4;
                                        for (int currX = minXIterate; currX <= maxXIterate; ++currX) {
                                            final int blockX = currX | currChunkX << 4;
                                            final int edgeCount = hasSpecial ? ((blockX == minBlockX || blockX == maxBlockX) + (blockY == minBlockY || blockY == maxBlockY) + (blockZ == minBlockZ || blockZ == maxBlockZ)) : 0;
                                            if (edgeCount != 3) {
                                                final BlockState blockData = blocks.get(currX | currZ << 4 | currY << 8);
                                                if (!blockData.moonrise$emptyContextCollisionShape()) {
                                                    VoxelShape blockCollision = blockData.moonrise$getConstantContextCollisionShape();
                                                    final Block block = (Block)blockData.owner;
                                                    if (edgeCount == 0 || ((edgeCount != 1 || blockData.hasLargeCollisionShape()) && (edgeCount != 2 || block == Blocks.MOVING_PISTON))) {
                                                        mutablePos.set(blockX, blockY, blockZ);
                                                        if (useEntityCollisionShape) {
                                                            blockCollision = collisionShape.getCollisionShape(blockData, world, mutablePos);
                                                        }
                                                        else if (blockCollision == null) {
                                                            blockCollision = block.getCollisionShape(blockData, world, mutablePos, collisionShape);
                                                        }
                                                        AABB singleAABB = blockCollision.moonrise$getSingleAABBRepresentation();
                                                        if (singleAABB != null) {
                                                            singleAABB = singleAABB.move(blockX, blockY, blockZ);
                                                            if (voxelShapeIntersect(aabb, singleAABB)) {
                                                                if (predicate == null || predicate.test(blockData, mutablePos)) {
                                                                    if (checkOnly) {
                                                                        return true;
                                                                    }
                                                                    ret = true;
                                                                    intoAABB.add(singleAABB);
                                                                }
                                                            }
                                                        }
                                                        else if (!blockCollision.isEmpty()) {
                                                            final VoxelShape blockCollisionOffset = blockCollision.move(blockX, blockY, blockZ);
                                                            if (voxelShapeIntersectNoEmpty(blockCollisionOffset, aabb)) {
                                                                if (predicate == null || predicate.test(blockData, mutablePos)) {
                                                                    if (checkOnly) {
                                                                        return true;
                                                                    }
                                                                    ret = true;
                                                                    intoVoxel.add(blockCollisionOffset);
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        return ret;
    }
    
    public static boolean getEntityHardCollisions(final Level world, final Entity entity, AABB aabb, final List<AABB> into, final int collisionFlags, final Predicate<Entity> predicate) {
        final boolean checkOnly = (collisionFlags & 0x8) != 0x0;
        boolean ret = false;
        aabb = aabb.inflate(-1.0E-7, -1.0E-7, -1.0E-7);
        List<Entity> entities;
        if (entity != null && entity.moonrise$isHardColliding()) {
            entities = world.getEntities(entity, aabb, predicate);
        }
        else {
            entities = world.moonrise$getHardCollidingEntities(entity, aabb, predicate);
        }
        for (int i = 0, len = entities.size(); i < len; ++i) {
            final Entity otherEntity = entities.get(i);
            if (!otherEntity.isSpectator()) {
                if ((entity == null && otherEntity.canBeCollidedWith(entity)) || (entity != null && entity.canCollideWith(otherEntity))) {
                    if (checkOnly) {
                        return true;
                    }
                    into.add(otherEntity.getBoundingBox());
                    ret = true;
                }
            }
        }
        return ret;
    }
    
    public static boolean getCollisions(final Level world, final Entity entity, final AABB aabb, final List<VoxelShape> intoVoxel, final List<AABB> intoAABB, final int collisionFlags, final BiPredicate<BlockState, BlockPos> blockPredicate, final Predicate<Entity> entityPredicate) {
        if ((collisionFlags & 0x8) != 0x0) {
            return getCollisionsForBlocksOrWorldBorder(world, entity, aabb, intoVoxel, intoAABB, collisionFlags, blockPredicate) || getEntityHardCollisions(world, entity, aabb, intoAABB, collisionFlags, entityPredicate);
        }
        return getCollisionsForBlocksOrWorldBorder(world, entity, aabb, intoVoxel, intoAABB, collisionFlags, blockPredicate) | getEntityHardCollisions(world, entity, aabb, intoAABB, collisionFlags, entityPredicate);
    }
    
    private CollisionUtil() {
        throw new RuntimeException();
    }
    
    static {
        ZERO_ONE = DoubleArrayList.wrap(new double[] { 0.0, 1.0 });
    }
    
    private static final class MergedVoxelCoordinateList
    {
        private static final int[][] SIMPLE_INDICES_CACHE;
        public final double[] coordinates;
        public final double coordinateOffset;
        public final int[] firstIndices;
        public final int[] secondIndices;
        public final int voxels;
        
        private static int[] getIndices(final int length) {
            final int[] ret = new int[length];
            for (int i = 1; i < length; ++i) {
                ret[i] = i;
            }
            return ret;
        }
        
        private MergedVoxelCoordinateList(final double[] coordinates, final double coordinateOffset, final int[] firstIndices, final int[] secondIndices, final int voxels) {
            this.coordinates = coordinates;
            this.coordinateOffset = coordinateOffset;
            this.firstIndices = firstIndices;
            this.secondIndices = secondIndices;
            this.voxels = voxels;
        }
        
        public DoubleList wrapCoords() {
            if (this.coordinateOffset == 0.0) {
                return DoubleArrayList.wrap(this.coordinates, this.voxels + 1);
            }
            return new OffsetDoubleList(this.coordinates, this.coordinateOffset, this.voxels + 1);
        }
        
        public static MergedVoxelCoordinateList getForSingle(final double[] coordinates, final double offset) {
            final int voxels = coordinates.length - 1;
            final int[] indices = (voxels < MergedVoxelCoordinateList.SIMPLE_INDICES_CACHE.length) ? MergedVoxelCoordinateList.SIMPLE_INDICES_CACHE[voxels] : getIndices(voxels);
            return new MergedVoxelCoordinateList(coordinates, offset, indices, indices, voxels);
        }
        
        public static MergedVoxelCoordinateList merge(final double[] firstCoordinates, final double firstOffset, final double[] secondCoordinates, final double secondOffset, final boolean ft, final boolean tf) {
            if (firstCoordinates == secondCoordinates && firstOffset == secondOffset) {
                return getForSingle(firstCoordinates, firstOffset);
            }
            final int firstCount = firstCoordinates.length;
            final int secondCount = secondCoordinates.length;
            final int voxelsFirst = firstCount - 1;
            final int voxelsSecond = secondCount - 1;
            final int maxCount = firstCount + secondCount;
            final double[] coordinates = new double[maxCount];
            final int[] firstIndices = new int[maxCount];
            final int[] secondIndices = new int[maxCount];
            final boolean notTF = !tf;
            final boolean notFT = !ft;
            int firstIndex = 0;
            int secondIndex = 0;
            int resultSize = 0;
            double last = Double.NaN;
            while (true) {
                final boolean noneLeftFirst = firstIndex >= firstCount;
                final boolean noneLeftSecond = secondIndex >= secondCount;
                if ((noneLeftFirst & noneLeftSecond) | (noneLeftSecond & notTF) | (noneLeftFirst & notFT)) {
                    break;
                }
                final boolean firstZero = firstIndex == 0;
                final boolean secondZero = secondIndex == 0;
                double select;
                if (noneLeftFirst) {
                    select = secondCoordinates[secondIndex] + secondOffset;
                    ++secondIndex;
                }
                else if (noneLeftSecond) {
                    select = firstCoordinates[firstIndex] + firstOffset;
                    ++firstIndex;
                }
                else {
                    final boolean breakFirst = notTF & secondZero;
                    final boolean breakSecond = notFT & firstZero;
                    final double first = firstCoordinates[firstIndex] + firstOffset;
                    final double second = secondCoordinates[secondIndex] + secondOffset;
                    final boolean useFirst = first < second + 1.0E-7;
                    final boolean cont = (useFirst & breakFirst) | (!useFirst & breakSecond);
                    select = (useFirst ? first : second);
                    firstIndex += (useFirst ? 1 : 0);
                    secondIndex += (0x1 ^ (useFirst ? 1 : 0));
                    if (cont) {
                        continue;
                    }
                }
                int prevFirst = firstIndex - 1;
                prevFirst = ((prevFirst >= voxelsFirst) ? -1 : prevFirst);
                int prevSecond = secondIndex - 1;
                prevSecond = ((prevSecond >= voxelsSecond) ? -1 : prevSecond);
                if (last >= select - 1.0E-7) {
                    firstIndices[resultSize - 1] = prevFirst;
                    secondIndices[resultSize - 1] = prevSecond;
                }
                else {
                    firstIndices[resultSize] = prevFirst;
                    secondIndices[resultSize] = prevSecond;
                    coordinates[resultSize] = select;
                    ++resultSize;
                    last = select;
                }
            }
            return (resultSize <= 1) ? null : new MergedVoxelCoordinateList(coordinates, 0.0, firstIndices, secondIndices, resultSize - 1);
        }
        
        static {
            SIMPLE_INDICES_CACHE = new int[64][];
            for (int i = 0; i < MergedVoxelCoordinateList.SIMPLE_INDICES_CACHE.length; ++i) {
                MergedVoxelCoordinateList.SIMPLE_INDICES_CACHE[i] = getIndices(i);
            }
        }
    }
    
    public static final class LazyEntityCollisionContext extends EntityCollisionContext
    {
        private CollisionContext delegate;
        private boolean delegated;
        
        public LazyEntityCollisionContext(final Entity entity) {
            super(false, false, 0.0, null, false, entity);
        }
        
        public static boolean useEntityCollisionShape(final Level world, final Entity entity) {
            return entity instanceof AbstractMinecart && AbstractMinecart.useExperimentalMovement(world);
        }
        
        public boolean isDelegated() {
            final boolean delegated = this.delegated;
            this.delegated = false;
            return delegated;
        }
        
        public CollisionContext getDelegate() {
            this.delegated = true;
            final Entity entity = super.getEntity();
            CollisionContext delegate;
            if (this.delegate == null) {
                delegate = ((entity == null) ? CollisionContext.empty() : CollisionContext.of(entity));
                this.delegate = delegate;
            }
            else {
                delegate = this.delegate;
            }
            return delegate;
        }
        
        @Override
        public Entity getEntity() {
            this.getDelegate();
            return super.getEntity();
        }
        
        @Override
        public boolean isDescending() {
            return this.getDelegate().isDescending();
        }
        
        @Override
        public boolean isPlacement() {
            return this.getDelegate().isPlacement();
        }
        
        @Override
        public boolean isAbove(final VoxelShape shape, final BlockPos pos, final boolean defaultValue) {
            return this.getDelegate().isAbove(shape, pos, defaultValue);
        }
        
        @Override
        public boolean isHoldingItem(final Item item) {
            return this.getDelegate().isHoldingItem(item);
        }
        
        @Override
        public boolean alwaysCollideWithFluid() {
            return this.getDelegate().alwaysCollideWithFluid();
        }
        
        @Override
        public boolean canStandOnFluid(final FluidState state, final FluidState fluidState) {
            return this.getDelegate().canStandOnFluid(state, fluidState);
        }
        
        @Override
        public VoxelShape getCollisionShape(final BlockState blockState, final CollisionGetter collisionGetter, final BlockPos blockPos) {
            return this.getDelegate().getCollisionShape(blockState, collisionGetter, blockPos);
        }
    }
}
