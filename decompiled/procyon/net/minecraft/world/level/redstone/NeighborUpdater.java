// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.redstone;

import net.minecraft.ReportedException;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.CrashReportCategory;
import net.minecraft.core.registries.BuiltInRegistries;
import java.util.Locale;
import net.minecraft.CrashReport;
import org.bukkit.event.Event;
import org.bukkit.block.data.BlockData;
import org.bukkit.event.block.BlockPhysicsEvent;
import org.bukkit.craftbukkit.block.data.CraftBlockData;
import org.bukkit.craftbukkit.block.CraftBlock;
import com.universeprojects.util.EventUtils;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.Direction;

public interface NeighborUpdater
{
    public static final Direction[] UPDATE_ORDER = { Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH };
    
    void shapeUpdate(final Direction p0, final BlockState p1, final BlockPos p2, final BlockPos p3, @Block.UpdateFlags final int p4, final int p5);
    
    void neighborChanged(final BlockPos p0, final Block p1, final Orientation p2);
    
    void neighborChanged(final BlockState p0, final BlockPos p1, final Block p2, final Orientation p3, final boolean p4);
    
    default void updateNeighborsAtExceptFromFacing(final BlockPos pos, final Block block, final Direction facing, final Orientation orientation) {
        for (final Direction direction : NeighborUpdater.UPDATE_ORDER) {
            if (direction != facing) {
                this.neighborChanged(pos.relative(direction), block, null);
            }
        }
    }
    
    default void executeShapeUpdate(final LevelAccessor level, final Direction direction, final BlockPos pos, final BlockPos neighborPos, final BlockState neighborState, @Block.UpdateFlags final int flags, final int recursionLeft) {
        final BlockState blockState = level.getBlockState(pos);
        if ((flags & 0x80) == 0x0 || !blockState.is(Blocks.REDSTONE_WIRE)) {
            final BlockState blockState2 = blockState.updateShape(level, level, pos, direction, neighborPos, neighborState, level.getRandom());
            Block.updateOrDestroy(blockState, blockState2, level, pos, flags, recursionLeft);
        }
    }
    
    default void executeUpdate(final Level level, final BlockState state, final BlockPos pos, final Block neighborBlock, final Orientation orientation, final boolean movedByPiston) {
        executeUpdate(level, state, pos, neighborBlock, orientation, movedByPiston, pos);
    }
    
    default void executeUpdate(final Level level, final BlockState state, final BlockPos pos, final Block neighborBlock, final Orientation orientation, final boolean movedByPiston, final BlockPos sourcePos) {
        try {
            if (EventUtils.HAS_BLOCK_PHYSIC_LISTENERS) {
                final BlockPhysicsEvent event = new BlockPhysicsEvent(CraftBlock.at(level, pos), CraftBlockData.fromData(state), CraftBlock.at(level, sourcePos));
                level.getCraftServer().getPluginManager().callEvent(event);
                if (event.isCancelled()) {
                    return;
                }
            }
            state.handleNeighborChanged(level, pos, neighborBlock, orientation, movedByPiston);
        }
        catch (final StackOverflowError ex) {
            Level.lastPhysicsProblem = pos.immutable();
        }
        catch (final Throwable var9) {
            final CrashReport crashReport = CrashReport.forThrowable(var9, "Exception while updating neighbours");
            final CrashReportCategory crashReportCategory = crashReport.addCategory("Block being updated");
            crashReportCategory.setDetail("Source block type", () -> {
                try {
                    return String.format(Locale.ROOT, "ID #%s (%s // %s)", BuiltInRegistries.BLOCK.getKey(neighborBlock), neighborBlock.getDescriptionId(), neighborBlock.getClass().getCanonicalName());
                }
                catch (final Throwable var2x) {
                    return "ID #" + String.valueOf(BuiltInRegistries.BLOCK.getKey(neighborBlock));
                }
            });
            CrashReportCategory.populateBlockDetails(crashReportCategory, level, pos, state);
            throw new ReportedException(crashReport);
        }
    }
}
