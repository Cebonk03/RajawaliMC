// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.util;

import net.minecraft.world.level.block.state.StateHolder;
import it.unimi.dsi.fastutil.objects.Object2BooleanOpenHashMap;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.level.block.state.properties.RailShape;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.PoweredRailBlock;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.LevelReader;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.Level;
import net.minecraft.core.Direction;

public class OptimizedPoweredRails
{
    private static final Direction[] EAST_WEST_DIR;
    private static final Direction[] NORTH_SOUTH_DIR;
    private static final int UPDATE_FORCE_PLACE = 82;
    private static int RAIL_POWER_LIMIT;
    
    private static void giveShapeUpdate(final Level level, final BlockState state, final BlockPos pos, final BlockPos fromPos, final Direction direction) {
        final BlockState oldState = level.getBlockState(pos);
        Block.updateOrDestroy(oldState, oldState.updateShape(level, level, pos, direction.getOpposite(), fromPos, state, level.random), level, pos, 2, 0);
    }
    
    public static int getRailPowerLimit() {
        return OptimizedPoweredRails.RAIL_POWER_LIMIT;
    }
    
    public static void setRailPowerLimit(final int powerLimit) {
        OptimizedPoweredRails.RAIL_POWER_LIMIT = powerLimit;
    }
    
    public static void updateState(final PoweredRailBlock self, final BlockState state, final Level level, final BlockPos pos) {
        final boolean shouldBePowered = level.hasNeighborSignal(pos) || self.findPoweredRailSignal(level, pos, state, true, 0) || self.findPoweredRailSignal(level, pos, state, false, 0);
        if (shouldBePowered != state.getValue((Property<Boolean>)PoweredRailBlock.POWERED)) {
            final int power = shouldBePowered ? 15 : 0;
            final int newPower = CraftEventFactory.callRedstoneChange(level, pos, power, 15 - power).getNewCurrent();
            if (newPower == power) {
                return;
            }
            final RailShape railShape = state.getValue(PoweredRailBlock.SHAPE);
            if (railShape.isSlope()) {
                level.setBlock(pos, ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)PoweredRailBlock.POWERED, shouldBePowered), 3);
                level.updateNeighborsAtExceptFromFacing(pos.below(), self, Direction.UP, null);
                level.updateNeighborsAtExceptFromFacing(pos.above(), self, Direction.DOWN, null);
            }
            else if (shouldBePowered) {
                powerLane(self, level, pos, state, railShape);
            }
            else {
                dePowerLane(self, level, pos, state, railShape);
            }
        }
    }
    
    private static boolean findPoweredRailSignalFaster(final PoweredRailBlock self, final Level world, final BlockPos pos, final boolean bl, final int distance, final RailShape shape, final Object2BooleanOpenHashMap<BlockPos> checkedPos) {
        final BlockState blockState = world.getBlockState(pos);
        final boolean speedCheck = checkedPos.containsKey(pos) && checkedPos.get((Object)pos);
        if (speedCheck) {
            return world.hasNeighborSignal(pos) || findPoweredRailSignalFaster(self, world, pos, blockState, bl, distance + 1, checkedPos);
        }
        if (blockState.is(self)) {
            final RailShape railShape = blockState.getValue(PoweredRailBlock.SHAPE);
            return (shape != RailShape.EAST_WEST || (railShape != RailShape.NORTH_SOUTH && railShape != RailShape.ASCENDING_NORTH && railShape != RailShape.ASCENDING_SOUTH)) && (shape != RailShape.NORTH_SOUTH || (railShape != RailShape.EAST_WEST && railShape != RailShape.ASCENDING_EAST && railShape != RailShape.ASCENDING_WEST)) && blockState.getValue((Property<Boolean>)PoweredRailBlock.POWERED) && (world.hasNeighborSignal(pos) || findPoweredRailSignalFaster(self, world, pos, blockState, bl, distance + 1, checkedPos));
        }
        return false;
    }
    
    private static boolean findPoweredRailSignalFaster(final PoweredRailBlock self, final Level level, final BlockPos pos, final BlockState state, final boolean bl, final int distance, final Object2BooleanOpenHashMap<BlockPos> checkedPos) {
        if (distance >= OptimizedPoweredRails.RAIL_POWER_LIMIT - 1) {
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
                }
                else {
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
                }
                else {
                    ++i;
                }
                railShape = RailShape.EAST_WEST;
                break;
            }
            case 4: {
                if (bl) {
                    ++k;
                }
                else {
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
                }
                else {
                    --k;
                }
                railShape = RailShape.NORTH_SOUTH;
                break;
            }
        }
        return findPoweredRailSignalFaster(self, level, new BlockPos(i, j, k), bl, distance, railShape, checkedPos) || (bl2 && findPoweredRailSignalFaster(self, level, new BlockPos(i, j - 1, k), bl, distance, railShape, checkedPos));
    }
    
    private static void powerLane(final PoweredRailBlock self, final Level world, final BlockPos pos, final BlockState mainState, final RailShape railShape) {
        world.setBlock(pos, ((StateHolder<O, BlockState>)mainState).setValue((Property<Comparable>)PoweredRailBlock.POWERED, true), 82);
        final Object2BooleanOpenHashMap<BlockPos> checkedPos = new Object2BooleanOpenHashMap<BlockPos>();
        checkedPos.put(pos, true);
        final int[] count = new int[2];
        if (railShape == RailShape.NORTH_SOUTH) {
            for (int i = 0; i < OptimizedPoweredRails.NORTH_SOUTH_DIR.length; ++i) {
                setRailPositionsPower(self, world, pos, checkedPos, count, i, OptimizedPoweredRails.NORTH_SOUTH_DIR[i]);
            }
            updateRails(self, false, world, pos, mainState, count);
        }
        else if (railShape == RailShape.EAST_WEST) {
            for (int i = 0; i < OptimizedPoweredRails.EAST_WEST_DIR.length; ++i) {
                setRailPositionsPower(self, world, pos, checkedPos, count, i, OptimizedPoweredRails.EAST_WEST_DIR[i]);
            }
            updateRails(self, true, world, pos, mainState, count);
        }
    }
    
    private static void dePowerLane(final PoweredRailBlock self, final Level world, final BlockPos pos, final BlockState mainState, final RailShape railShape) {
        world.setBlock(pos, ((StateHolder<O, BlockState>)mainState).setValue((Property<Comparable>)PoweredRailBlock.POWERED, false), 82);
        final int[] count = new int[2];
        if (railShape == RailShape.NORTH_SOUTH) {
            for (int i = 0; i < OptimizedPoweredRails.NORTH_SOUTH_DIR.length; ++i) {
                setRailPositionsDePower(self, world, pos, count, i, OptimizedPoweredRails.NORTH_SOUTH_DIR[i]);
            }
            updateRails(self, false, world, pos, mainState, count);
        }
        else if (railShape == RailShape.EAST_WEST) {
            for (int i = 0; i < OptimizedPoweredRails.EAST_WEST_DIR.length; ++i) {
                setRailPositionsDePower(self, world, pos, count, i, OptimizedPoweredRails.EAST_WEST_DIR[i]);
            }
            updateRails(self, true, world, pos, mainState, count);
        }
    }
    
    private static void setRailPositionsPower(final PoweredRailBlock self, final Level world, final BlockPos pos, final Object2BooleanOpenHashMap<BlockPos> checkedPos, final int[] count, final int i, final Direction dir) {
        for (int z = 1; z < OptimizedPoweredRails.RAIL_POWER_LIMIT; ++z) {
            final BlockPos newPos = pos.relative(dir, z);
            final BlockState state = world.getBlockState(newPos);
            if (checkedPos.containsKey(newPos)) {
                if (!checkedPos.getBoolean(newPos)) {
                    break;
                }
                ++count[i];
            }
            else {
                if (!state.is(self) || state.getValue((Property<Boolean>)PoweredRailBlock.POWERED) || (!world.hasNeighborSignal(newPos) && !findPoweredRailSignalFaster(self, world, newPos, state, true, 0, checkedPos) && !findPoweredRailSignalFaster(self, world, newPos, state, false, 0, checkedPos))) {
                    checkedPos.put(newPos, false);
                    break;
                }
                checkedPos.put(newPos, true);
                world.setBlock(newPos, ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)PoweredRailBlock.POWERED, true), 82);
                ++count[i];
            }
        }
    }
    
    private static void setRailPositionsDePower(final PoweredRailBlock self, final Level world, final BlockPos pos, final int[] count, final int i, final Direction dir) {
        for (int z = 1; z < OptimizedPoweredRails.RAIL_POWER_LIMIT; ++z) {
            final BlockPos newPos = pos.relative(dir, z);
            final BlockState state = world.getBlockState(newPos);
            if (!state.is(self) || !state.getValue((Property<Boolean>)PoweredRailBlock.POWERED) || world.hasNeighborSignal(newPos) || self.findPoweredRailSignal(world, newPos, state, true, 0)) {
                break;
            }
            if (self.findPoweredRailSignal(world, newPos, state, false, 0)) {
                break;
            }
            world.setBlock(newPos, ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)PoweredRailBlock.POWERED, false), 82);
            ++count[i];
        }
    }
    
    private static void shapeUpdateEnd(final PoweredRailBlock self, final Level world, final BlockPos pos, final BlockState mainState, final int endPos, final Direction direction, final int currentPos, final BlockPos blockPos) {
        if (currentPos == endPos) {
            final BlockPos newPos = pos.relative(direction, currentPos + 1);
            giveShapeUpdate(world, mainState, newPos, pos, direction);
            final BlockState state = world.getBlockState(blockPos);
            if (state.is(self) && state.getValue(PoweredRailBlock.SHAPE).isSlope()) {
                giveShapeUpdate(world, mainState, newPos.above(), pos, direction);
            }
        }
    }
    
    private static void neighborUpdateEnd(final PoweredRailBlock self, final Level world, final BlockPos pos, final int endPos, final Direction direction, final Block block, final int currentPos, final BlockPos blockPos) {
        if (currentPos == endPos) {
            final BlockPos newPos = pos.relative(direction, currentPos + 1);
            world.neighborChanged(newPos, block, null);
            final BlockState state = world.getBlockState(blockPos);
            if (state.is(self) && state.getValue(PoweredRailBlock.SHAPE).isSlope()) {
                world.neighborChanged(newPos.above(), block, null);
            }
        }
    }
    
    private static void updateRailsSectionEastWestShape(final PoweredRailBlock self, final Level world, final BlockPos pos, final int c, final BlockState mainState, final Direction dir, final int[] count, final int countAmt) {
        final BlockPos pos2 = pos.relative(dir, c);
        if (c == 0 && count[1] == 0) {
            giveShapeUpdate(world, mainState, pos2.relative(dir.getOpposite()), pos, dir.getOpposite());
        }
        shapeUpdateEnd(self, world, pos, mainState, countAmt, dir, c, pos2);
        giveShapeUpdate(world, mainState, pos2.below(), pos, Direction.DOWN);
        giveShapeUpdate(world, mainState, pos2.above(), pos, Direction.UP);
        giveShapeUpdate(world, mainState, pos2.north(), pos, Direction.NORTH);
        giveShapeUpdate(world, mainState, pos2.south(), pos, Direction.SOUTH);
    }
    
    private static void updateRailsSectionNorthSouthShape(final PoweredRailBlock self, final Level world, final BlockPos pos, final int c, final BlockState mainState, final Direction dir, final int[] count, final int countAmt) {
        final BlockPos pos2 = pos.relative(dir, c);
        giveShapeUpdate(world, mainState, pos2.west(), pos, Direction.WEST);
        giveShapeUpdate(world, mainState, pos2.east(), pos, Direction.EAST);
        giveShapeUpdate(world, mainState, pos2.below(), pos, Direction.DOWN);
        giveShapeUpdate(world, mainState, pos2.above(), pos, Direction.UP);
        shapeUpdateEnd(self, world, pos, mainState, countAmt, dir, c, pos2);
        if (c == 0 && count[1] == 0) {
            giveShapeUpdate(world, mainState, pos2.relative(dir.getOpposite()), pos, dir.getOpposite());
        }
    }
    
    private static void updateRails(final PoweredRailBlock self, final boolean eastWest, final Level world, final BlockPos pos, final BlockState mainState, final int[] count) {
        if (eastWest) {
            for (int i = 0; i < OptimizedPoweredRails.EAST_WEST_DIR.length; ++i) {
                final int countAmt = count[i];
                if (i != 1 || countAmt != 0) {
                    final Direction dir = OptimizedPoweredRails.EAST_WEST_DIR[i];
                    final Block block = mainState.getBlock();
                    for (int c = countAmt; c >= i; --c) {
                        final BlockPos p = pos.relative(dir, c);
                        if (c == 0 && count[1] == 0) {
                            world.neighborChanged(p.relative(dir.getOpposite()), block, null);
                        }
                        neighborUpdateEnd(self, world, pos, countAmt, dir, block, c, p);
                        world.neighborChanged(p.below(), block, null);
                        world.neighborChanged(p.above(), block, null);
                        world.neighborChanged(p.north(), block, null);
                        world.neighborChanged(p.south(), block, null);
                        final BlockPos pos2 = pos.relative(dir, c).below();
                        world.neighborChanged(pos2.below(), block, null);
                        world.neighborChanged(pos2.north(), block, null);
                        world.neighborChanged(pos2.south(), block, null);
                        if (c == countAmt) {
                            world.neighborChanged(pos.relative(dir, c + 1).below(), block, null);
                        }
                        if (c == 0 && count[1] == 0) {
                            world.neighborChanged(p.relative(dir.getOpposite()).below(), block, null);
                        }
                    }
                    for (int c = countAmt; c >= i; --c) {
                        updateRailsSectionEastWestShape(self, world, pos, c, mainState, dir, count, countAmt);
                    }
                }
            }
        }
        else {
            for (int i = 0; i < OptimizedPoweredRails.NORTH_SOUTH_DIR.length; ++i) {
                final int countAmt = count[i];
                if (i != 1 || countAmt != 0) {
                    final Direction dir = OptimizedPoweredRails.NORTH_SOUTH_DIR[i];
                    final Block block = mainState.getBlock();
                    for (int c = countAmt; c >= i; --c) {
                        final BlockPos p = pos.relative(dir, c);
                        world.neighborChanged(p.west(), block, null);
                        world.neighborChanged(p.east(), block, null);
                        world.neighborChanged(p.below(), block, null);
                        world.neighborChanged(p.above(), block, null);
                        neighborUpdateEnd(self, world, pos, countAmt, dir, block, c, p);
                        if (c == 0 && count[1] == 0) {
                            world.neighborChanged(p.relative(dir.getOpposite()), block, null);
                        }
                        final BlockPos pos2 = pos.relative(dir, c).below();
                        world.neighborChanged(pos2.west(), block, null);
                        world.neighborChanged(pos2.east(), block, null);
                        world.neighborChanged(pos2.below(), block, null);
                        if (c == countAmt) {
                            world.neighborChanged(pos.relative(dir, c + 1).below(), block, null);
                        }
                        if (c == 0 && count[1] == 0) {
                            world.neighborChanged(p.relative(dir.getOpposite()).below(), block, null);
                        }
                    }
                    for (int c = countAmt; c >= i; --c) {
                        updateRailsSectionNorthSouthShape(self, world, pos, c, mainState, dir, count, countAmt);
                    }
                }
            }
        }
    }
    
    static {
        EAST_WEST_DIR = new Direction[] { Direction.WEST, Direction.EAST };
        NORTH_SOUTH_DIR = new Direction[] { Direction.SOUTH, Direction.NORTH };
        OptimizedPoweredRails.RAIL_POWER_LIMIT = 8;
    }
}
