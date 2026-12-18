// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.util.pos;

import net.minecraft.core.SectionPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.shapes.VoxelShape;
import java.util.List;
import java.util.ArrayList;
import net.minecraft.core.BlockPos;

public final class PositionUtil
{
    public static final BlockPos[] ZOMBIE_MOVE_TO_BLOCK_GOAL_OFFSETS;
    public static final BlockPos[] SECONDARY_POI_SENSOR_OFFSETS;
    
    private PositionUtil() {
    }
    
    private static BlockPos[] generateSpiralOffsets(final int verticalSearchStart, final int verticalSearchRange, final int searchRange) {
        final List<BlockPos> list = new ArrayList<BlockPos>();
        for (int y = verticalSearchStart; y <= verticalSearchRange; y = ((y > 0) ? (-y) : (1 - y))) {
            for (int r = 0; r < searchRange; ++r) {
                for (int dx = 0; dx <= r; dx = ((dx > 0) ? (-dx) : (1 - dx))) {
                    for (int dz = (dx < r && dx > -r) ? r : 0; dz <= r; dz = ((dz > 0) ? (-dz) : (1 - dz))) {
                        list.add(new BlockPos(dx, y - 1, dz));
                    }
                }
            }
        }
        return list.toArray(new BlockPos[0]);
    }
    
    public static boolean collisionShapeMatchesAxis(final VoxelShape collisionShape) {
        for (final Direction.Axis axis : Direction.Axis.VALUES) {
            if (collisionShape.min(axis) < 0.0 || collisionShape.max(axis) > 1.0) {
                return true;
            }
        }
        return false;
    }
    
    public static SectionPos[] cube(final SectionPos center, final int radius) {
        return betweenClosed(center.getX() - radius, center.getY() - radius, center.getZ() - radius, center.getX() + radius, center.getY() + radius, center.getZ() + radius);
    }
    
    public static SectionPos[] betweenClosed(final int x1, final int y1, final int z1, final int x2, final int y2, final int z2) {
        final int size = (x2 - x1 + 1) * (y2 - y1 + 1) * (z2 - z1 + 1);
        final SectionPos[] result = new SectionPos[size];
        int i = 0;
        for (int y3 = y1; y3 <= y2; ++y3) {
            for (int z3 = z1; z3 <= z2; ++z3) {
                for (int x3 = x1; x3 <= x2; ++x3) {
                    result[i++] = SectionPos.of(x3, y3, z3);
                }
            }
        }
        return result;
    }
    
    public static BlockPos[] betweenClosedBlockPos(final int x1, final int y1, final int z1, final int x2, final int y2, final int z2) {
        final int size = (x2 - x1 + 1) * (y2 - y1 + 1) * (z2 - z1 + 1);
        final BlockPos[] result = new BlockPos[size];
        int i = 0;
        for (int y3 = y1; y3 <= y2; ++y3) {
            for (int z3 = z1; z3 <= z2; ++z3) {
                for (int x3 = x1; x3 <= x2; ++x3) {
                    result[i++] = new BlockPos(x3, y3, z3);
                }
            }
        }
        return result;
    }
    
    public static BlockPos[] betweenClosedBlockPos(final BlockPos start, final BlockPos end) {
        final int x1 = Math.min(start.getX(), end.getX());
        final int y1 = Math.min(start.getY(), end.getY());
        final int z1 = Math.min(start.getZ(), end.getZ());
        final int x2 = Math.max(start.getX(), end.getX());
        final int y2 = Math.max(start.getY(), end.getY());
        final int z2 = Math.max(start.getZ(), end.getZ());
        final int size = (x2 - x1 + 1) * (y2 - y1 + 1) * (z2 - z1 + 1);
        final BlockPos[] result = new BlockPos[size];
        int i = 0;
        for (int y3 = y1; y3 <= y2; ++y3) {
            for (int z3 = z1; z3 <= z2; ++z3) {
                for (int x3 = x1; x3 <= x2; ++x3) {
                    result[i++] = new BlockPos(x3, y3, z3);
                }
            }
        }
        return result;
    }
    
    static {
        ZOMBIE_MOVE_TO_BLOCK_GOAL_OFFSETS = generateSpiralOffsets(0, 3, 24);
        final List<BlockPos> offsets = new ArrayList<BlockPos>(405);
        for (int dx = -4; dx <= 4; ++dx) {
            for (int dy = -2; dy <= 2; ++dy) {
                for (int dz = -4; dz <= 4; ++dz) {
                    offsets.add(new BlockPos(dx, dy, dz));
                }
            }
        }
        SECONDARY_POI_SENSOR_OFFSETS = offsets.toArray(new BlockPos[0]);
    }
}
