/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.util.pos;

import java.util.ArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class PositionUtil {
    public static final BlockPos[] ZOMBIE_MOVE_TO_BLOCK_GOAL_OFFSETS = PositionUtil.generateSpiralOffsets(0, 3, 24);
    public static final BlockPos[] SECONDARY_POI_SENSOR_OFFSETS;
    private static transient /* synthetic */ String ksVmxDGDLh = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private PositionUtil() {
    }

    private static BlockPos[] generateSpiralOffsets(int verticalSearchStart, int verticalSearchRange, int searchRange) {
        ArrayList<BlockPos> list = new ArrayList<BlockPos>();
        int y = verticalSearchStart;
        while (y <= verticalSearchRange) {
            for (int r = 0; r < searchRange; ++r) {
                int dx = 0;
                while (dx <= r) {
                    int dz;
                    int n = dz = dx < r && dx > -r ? r : 0;
                    while (dz <= r) {
                        list.add(new BlockPos(dx, y - 1, dz));
                        dz = dz > 0 ? -dz : 1 - dz;
                    }
                    dx = dx > 0 ? -dx : 1 - dx;
                }
            }
            y = y > 0 ? -y : 1 - y;
        }
        return list.toArray(new BlockPos[0]);
    }

    public static boolean collisionShapeMatchesAxis(VoxelShape collisionShape) {
        for (Direction.Axis axis : Direction.Axis.VALUES) {
            if (!(collisionShape.min(axis) < 0.0) && !(collisionShape.max(axis) > 1.0)) continue;
            return true;
        }
        return false;
    }

    public static SectionPos[] cube(SectionPos center, int radius) {
        return PositionUtil.betweenClosed(center.getX() - radius, center.getY() - radius, center.getZ() - radius, center.getX() + radius, center.getY() + radius, center.getZ() + radius);
    }

    public static SectionPos[] betweenClosed(int x1, int y1, int z1, int x2, int y2, int z2) {
        int size = (x2 - x1 + 1) * (y2 - y1 + 1) * (z2 - z1 + 1);
        SectionPos[] result = new SectionPos[size];
        int i = 0;
        for (int y = y1; y <= y2; ++y) {
            for (int z = z1; z <= z2; ++z) {
                for (int x = x1; x <= x2; ++x) {
                    result[i++] = SectionPos.of(x, y, z);
                }
            }
        }
        return result;
    }

    public static BlockPos[] betweenClosedBlockPos(int x1, int y1, int z1, int x2, int y2, int z2) {
        int size = (x2 - x1 + 1) * (y2 - y1 + 1) * (z2 - z1 + 1);
        BlockPos[] result = new BlockPos[size];
        int i = 0;
        for (int y = y1; y <= y2; ++y) {
            for (int z = z1; z <= z2; ++z) {
                for (int x = x1; x <= x2; ++x) {
                    result[i++] = new BlockPos(x, y, z);
                }
            }
        }
        return result;
    }

    public static BlockPos[] betweenClosedBlockPos(BlockPos start, BlockPos end) {
        int x1 = Math.min(start.getX(), end.getX());
        int y1 = Math.min(start.getY(), end.getY());
        int z1 = Math.min(start.getZ(), end.getZ());
        int x2 = Math.max(start.getX(), end.getX());
        int y2 = Math.max(start.getY(), end.getY());
        int z2 = Math.max(start.getZ(), end.getZ());
        int size = (x2 - x1 + 1) * (y2 - y1 + 1) * (z2 - z1 + 1);
        BlockPos[] result = new BlockPos[size];
        int i = 0;
        for (int y = y1; y <= y2; ++y) {
            for (int z = z1; z <= z2; ++z) {
                for (int x = x1; x <= x2; ++x) {
                    result[i++] = new BlockPos(x, y, z);
                }
            }
        }
        return result;
    }

    static {
        ArrayList<BlockPos> offsets = new ArrayList<BlockPos>(405);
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

