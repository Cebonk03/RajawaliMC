/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.util;

import it.unimi.dsi.fastutil.objects.Object2BooleanOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.PoweredRailBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RailShape;
import org.bukkit.craftbukkit.event.CraftEventFactory;

public class OptimizedPoweredRails {
    private static final Direction[] EAST_WEST_DIR = new Direction[]{Direction.WEST, Direction.EAST};
    private static final Direction[] NORTH_SOUTH_DIR = new Direction[]{Direction.SOUTH, Direction.NORTH};
    private static final int UPDATE_FORCE_PLACE = 82;
    private static int RAIL_POWER_LIMIT = 8;
    private static transient /* synthetic */ String vaAiUgOmsY = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private static void giveShapeUpdate(Level level, BlockState state, BlockPos pos, BlockPos fromPos, Direction direction) {
        BlockState oldState = level.getBlockState(pos);
        Block.updateOrDestroy(oldState, oldState.updateShape(level, level, pos, direction.getOpposite(), fromPos, state, level.random), level, pos, 2, 0);
    }

    public static int getRailPowerLimit() {
        return RAIL_POWER_LIMIT;
    }

    public static void setRailPowerLimit(int powerLimit) {
        RAIL_POWER_LIMIT = powerLimit;
    }

    public static void updateState(PoweredRailBlock self, BlockState state, Level level, BlockPos pos) {
        boolean shouldBePowered;
        boolean bl = shouldBePowered = level.hasNeighborSignal(pos) || self.findPoweredRailSignal(level, pos, state, true, 0) || self.findPoweredRailSignal(level, pos, state, false, 0);
        if (shouldBePowered != state.getValue(PoweredRailBlock.POWERED)) {
            int power = shouldBePowered ? 15 : 0;
            int newPower = CraftEventFactory.callRedstoneChange(level, pos, power, 15 - power).getNewCurrent();
            if (newPower == power) {
                return;
            }
            RailShape railShape = state.getValue(PoweredRailBlock.SHAPE);
            if (railShape.isSlope()) {
                level.setBlock(pos, (BlockState)state.setValue(PoweredRailBlock.POWERED, shouldBePowered), 3);
                level.updateNeighborsAtExceptFromFacing(pos.below(), self, Direction.UP, null);
                level.updateNeighborsAtExceptFromFacing(pos.above(), self, Direction.DOWN, null);
            } else if (shouldBePowered) {
                OptimizedPoweredRails.powerLane(self, level, pos, state, railShape);
            } else {
                OptimizedPoweredRails.dePowerLane(self, level, pos, state, railShape);
            }
        }
    }

    private static boolean findPoweredRailSignalFaster(PoweredRailBlock self, Level world, BlockPos pos, boolean bl, int distance, RailShape shape, Object2BooleanOpenHashMap<BlockPos> checkedPos) {
        boolean speedCheck;
        BlockState blockState = world.getBlockState(pos);
        boolean bl2 = speedCheck = checkedPos.containsKey(pos) && checkedPos.get(pos) != false;
        if (speedCheck) {
            return world.hasNeighborSignal(pos) || OptimizedPoweredRails.findPoweredRailSignalFaster(self, world, pos, blockState, bl, distance + 1, checkedPos);
        }
        if (blockState.is(self)) {
            RailShape railShape = blockState.getValue(PoweredRailBlock.SHAPE);
            if (shape == RailShape.EAST_WEST && (railShape == RailShape.NORTH_SOUTH || railShape == RailShape.ASCENDING_NORTH || railShape == RailShape.ASCENDING_SOUTH) || shape == RailShape.NORTH_SOUTH && (railShape == RailShape.EAST_WEST || railShape == RailShape.ASCENDING_EAST || railShape == RailShape.ASCENDING_WEST)) {
                return false;
            }
            if (blockState.getValue(PoweredRailBlock.POWERED).booleanValue()) {
                return world.hasNeighborSignal(pos) || OptimizedPoweredRails.findPoweredRailSignalFaster(self, world, pos, blockState, bl, distance + 1, checkedPos);
            }
            return false;
        }
        return false;
    }

    private static boolean findPoweredRailSignalFaster(PoweredRailBlock self, Level level, BlockPos pos, BlockState state, boolean bl, int distance, Object2BooleanOpenHashMap<BlockPos> checkedPos) {
        if (distance >= RAIL_POWER_LIMIT - 1) {
            return false;
        }
        int i = pos.getX();
        int j = pos.getY();
        int k = pos.getZ();
        boolean bl2 = true;
        RailShape railShape = state.getValue(PoweredRailBlock.SHAPE);
        switch (railShape.ordinal()) {
            case 0: {
                if (bl) {
                    ++k;
                    break;
                }
                --k;
                break;
            }
            case 1: {
                if (bl) {
                    --i;
                    break;
                }
                ++i;
                break;
            }
            case 2: {
                if (bl) {
                    --i;
                } else {
                    ++i;
                    ++j;
                    bl2 = false;
                }
                railShape = RailShape.EAST_WEST;
                break;
            }
            case 3: {
                if (bl) {
                    --i;
                    ++j;
                    bl2 = false;
                } else {
                    ++i;
                }
                railShape = RailShape.EAST_WEST;
                break;
            }
            case 4: {
                if (bl) {
                    ++k;
                } else {
                    --k;
                    ++j;
                    bl2 = false;
                }
                railShape = RailShape.NORTH_SOUTH;
                break;
            }
            case 5: {
                if (bl) {
                    ++k;
                    ++j;
                    bl2 = false;
                } else {
                    --k;
                }
                railShape = RailShape.NORTH_SOUTH;
            }
        }
        return OptimizedPoweredRails.findPoweredRailSignalFaster(self, level, new BlockPos(i, j, k), bl, distance, railShape, checkedPos) || bl2 && OptimizedPoweredRails.findPoweredRailSignalFaster(self, level, new BlockPos(i, j - 1, k), bl, distance, railShape, checkedPos);
    }

    private static void powerLane(PoweredRailBlock self, Level world, BlockPos pos, BlockState mainState, RailShape railShape) {
        world.setBlock(pos, (BlockState)mainState.setValue(PoweredRailBlock.POWERED, true), 82);
        Object2BooleanOpenHashMap<BlockPos> checkedPos = new Object2BooleanOpenHashMap<BlockPos>();
        checkedPos.put(pos, true);
        int[] count = new int[2];
        if (railShape == RailShape.NORTH_SOUTH) {
            for (int i = 0; i < NORTH_SOUTH_DIR.length; ++i) {
                OptimizedPoweredRails.setRailPositionsPower(self, world, pos, checkedPos, count, i, NORTH_SOUTH_DIR[i]);
            }
            OptimizedPoweredRails.updateRails(self, false, world, pos, mainState, count);
        } else if (railShape == RailShape.EAST_WEST) {
            for (int i = 0; i < EAST_WEST_DIR.length; ++i) {
                OptimizedPoweredRails.setRailPositionsPower(self, world, pos, checkedPos, count, i, EAST_WEST_DIR[i]);
            }
            OptimizedPoweredRails.updateRails(self, true, world, pos, mainState, count);
        }
    }

    private static void dePowerLane(PoweredRailBlock self, Level world, BlockPos pos, BlockState mainState, RailShape railShape) {
        world.setBlock(pos, (BlockState)mainState.setValue(PoweredRailBlock.POWERED, false), 82);
        int[] count = new int[2];
        if (railShape == RailShape.NORTH_SOUTH) {
            for (int i = 0; i < NORTH_SOUTH_DIR.length; ++i) {
                OptimizedPoweredRails.setRailPositionsDePower(self, world, pos, count, i, NORTH_SOUTH_DIR[i]);
            }
            OptimizedPoweredRails.updateRails(self, false, world, pos, mainState, count);
        } else if (railShape == RailShape.EAST_WEST) {
            for (int i = 0; i < EAST_WEST_DIR.length; ++i) {
                OptimizedPoweredRails.setRailPositionsDePower(self, world, pos, count, i, EAST_WEST_DIR[i]);
            }
            OptimizedPoweredRails.updateRails(self, true, world, pos, mainState, count);
        }
    }

    private static void setRailPositionsPower(PoweredRailBlock self, Level world, BlockPos pos, Object2BooleanOpenHashMap<BlockPos> checkedPos, int[] count, int i, Direction dir) {
        for (int z = 1; z < RAIL_POWER_LIMIT; ++z) {
            BlockPos newPos = pos.relative(dir, z);
            BlockState state = world.getBlockState(newPos);
            if (checkedPos.containsKey(newPos)) {
                if (!checkedPos.getBoolean(newPos)) break;
                int n = i;
                count[n] = count[n] + 1;
                continue;
            }
            if (!state.is(self) || state.getValue(PoweredRailBlock.POWERED).booleanValue() || !world.hasNeighborSignal(newPos) && !OptimizedPoweredRails.findPoweredRailSignalFaster(self, world, newPos, state, true, 0, checkedPos) && !OptimizedPoweredRails.findPoweredRailSignalFaster(self, world, newPos, state, false, 0, checkedPos)) {
                checkedPos.put(newPos, false);
                break;
            }
            checkedPos.put(newPos, true);
            world.setBlock(newPos, (BlockState)state.setValue(PoweredRailBlock.POWERED, true), 82);
            int n = i;
            count[n] = count[n] + 1;
        }
    }

    private static void setRailPositionsDePower(PoweredRailBlock self, Level world, BlockPos pos, int[] count, int i, Direction dir) {
        BlockPos newPos;
        BlockState state;
        for (int z = 1; z < RAIL_POWER_LIMIT && (state = world.getBlockState(newPos = pos.relative(dir, z))).is(self) && state.getValue(PoweredRailBlock.POWERED).booleanValue() && !world.hasNeighborSignal(newPos) && !self.findPoweredRailSignal(world, newPos, state, true, 0) && !self.findPoweredRailSignal(world, newPos, state, false, 0); ++z) {
            world.setBlock(newPos, (BlockState)state.setValue(PoweredRailBlock.POWERED, false), 82);
            int n = i;
            count[n] = count[n] + 1;
        }
    }

    private static void shapeUpdateEnd(PoweredRailBlock self, Level world, BlockPos pos, BlockState mainState, int endPos, Direction direction, int currentPos, BlockPos blockPos) {
        if (currentPos == endPos) {
            BlockPos newPos = pos.relative(direction, currentPos + 1);
            OptimizedPoweredRails.giveShapeUpdate(world, mainState, newPos, pos, direction);
            BlockState state = world.getBlockState(blockPos);
            if (state.is(self) && state.getValue(PoweredRailBlock.SHAPE).isSlope()) {
                OptimizedPoweredRails.giveShapeUpdate(world, mainState, newPos.above(), pos, direction);
            }
        }
    }

    private static void neighborUpdateEnd(PoweredRailBlock self, Level world, BlockPos pos, int endPos, Direction direction, Block block, int currentPos, BlockPos blockPos) {
        if (currentPos == endPos) {
            BlockPos newPos = pos.relative(direction, currentPos + 1);
            world.neighborChanged(newPos, block, null);
            BlockState state = world.getBlockState(blockPos);
            if (state.is(self) && state.getValue(PoweredRailBlock.SHAPE).isSlope()) {
                world.neighborChanged(newPos.above(), block, null);
            }
        }
    }

    private static void updateRailsSectionEastWestShape(PoweredRailBlock self, Level world, BlockPos pos, int c, BlockState mainState, Direction dir, int[] count, int countAmt) {
        BlockPos pos1 = pos.relative(dir, c);
        if (c == 0 && count[1] == 0) {
            OptimizedPoweredRails.giveShapeUpdate(world, mainState, pos1.relative(dir.getOpposite()), pos, dir.getOpposite());
        }
        OptimizedPoweredRails.shapeUpdateEnd(self, world, pos, mainState, countAmt, dir, c, pos1);
        OptimizedPoweredRails.giveShapeUpdate(world, mainState, pos1.below(), pos, Direction.DOWN);
        OptimizedPoweredRails.giveShapeUpdate(world, mainState, pos1.above(), pos, Direction.UP);
        OptimizedPoweredRails.giveShapeUpdate(world, mainState, pos1.north(), pos, Direction.NORTH);
        OptimizedPoweredRails.giveShapeUpdate(world, mainState, pos1.south(), pos, Direction.SOUTH);
    }

    private static void updateRailsSectionNorthSouthShape(PoweredRailBlock self, Level world, BlockPos pos, int c, BlockState mainState, Direction dir, int[] count, int countAmt) {
        BlockPos pos1 = pos.relative(dir, c);
        OptimizedPoweredRails.giveShapeUpdate(world, mainState, pos1.west(), pos, Direction.WEST);
        OptimizedPoweredRails.giveShapeUpdate(world, mainState, pos1.east(), pos, Direction.EAST);
        OptimizedPoweredRails.giveShapeUpdate(world, mainState, pos1.below(), pos, Direction.DOWN);
        OptimizedPoweredRails.giveShapeUpdate(world, mainState, pos1.above(), pos, Direction.UP);
        OptimizedPoweredRails.shapeUpdateEnd(self, world, pos, mainState, countAmt, dir, c, pos1);
        if (c == 0 && count[1] == 0) {
            OptimizedPoweredRails.giveShapeUpdate(world, mainState, pos1.relative(dir.getOpposite()), pos, dir.getOpposite());
        }
    }

    private static void updateRails(PoweredRailBlock self, boolean eastWest, Level world, BlockPos pos, BlockState mainState, int[] count) {
        if (eastWest) {
            for (int i = 0; i < EAST_WEST_DIR.length; ++i) {
                int c;
                int countAmt = count[i];
                if (i == 1 && countAmt == 0) continue;
                Direction dir = EAST_WEST_DIR[i];
                Block block = mainState.getBlock();
                for (c = countAmt; c >= i; --c) {
                    BlockPos p = pos.relative(dir, c);
                    if (c == 0 && count[1] == 0) {
                        world.neighborChanged(p.relative(dir.getOpposite()), block, null);
                    }
                    OptimizedPoweredRails.neighborUpdateEnd(self, world, pos, countAmt, dir, block, c, p);
                    world.neighborChanged(p.below(), block, null);
                    world.neighborChanged(p.above(), block, null);
                    world.neighborChanged(p.north(), block, null);
                    world.neighborChanged(p.south(), block, null);
                    BlockPos pos2 = pos.relative(dir, c).below();
                    world.neighborChanged(pos2.below(), block, null);
                    world.neighborChanged(pos2.north(), block, null);
                    world.neighborChanged(pos2.south(), block, null);
                    if (c == countAmt) {
                        world.neighborChanged(pos.relative(dir, c + 1).below(), block, null);
                    }
                    if (c != 0 || count[1] != 0) continue;
                    world.neighborChanged(p.relative(dir.getOpposite()).below(), block, null);
                }
                for (c = countAmt; c >= i; --c) {
                    OptimizedPoweredRails.updateRailsSectionEastWestShape(self, world, pos, c, mainState, dir, count, countAmt);
                }
            }
        } else {
            for (int i = 0; i < NORTH_SOUTH_DIR.length; ++i) {
                int c;
                int countAmt = count[i];
                if (i == 1 && countAmt == 0) continue;
                Direction dir = NORTH_SOUTH_DIR[i];
                Block block = mainState.getBlock();
                for (c = countAmt; c >= i; --c) {
                    BlockPos p = pos.relative(dir, c);
                    world.neighborChanged(p.west(), block, null);
                    world.neighborChanged(p.east(), block, null);
                    world.neighborChanged(p.below(), block, null);
                    world.neighborChanged(p.above(), block, null);
                    OptimizedPoweredRails.neighborUpdateEnd(self, world, pos, countAmt, dir, block, c, p);
                    if (c == 0 && count[1] == 0) {
                        world.neighborChanged(p.relative(dir.getOpposite()), block, null);
                    }
                    BlockPos pos2 = pos.relative(dir, c).below();
                    world.neighborChanged(pos2.west(), block, null);
                    world.neighborChanged(pos2.east(), block, null);
                    world.neighborChanged(pos2.below(), block, null);
                    if (c == countAmt) {
                        world.neighborChanged(pos.relative(dir, c + 1).below(), block, null);
                    }
                    if (c != 0 || count[1] != 0) continue;
                    world.neighborChanged(p.relative(dir.getOpposite()).below(), block, null);
                }
                for (c = countAmt; c >= i; --c) {
                    OptimizedPoweredRails.updateRailsSectionNorthSouthShape(self, world, pos, c, mainState, dir, count, countAmt);
                }
            }
        }
    }
}

