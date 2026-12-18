// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.redstone;

import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.flag.FeatureFlags;
import com.mojang.logging.LogUtils;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import java.util.function.Consumer;
import net.minecraft.world.level.Level;
import org.slf4j.Logger;

public class CollectingNeighborUpdater implements NeighborUpdater
{
    private static final Logger LOGGER;
    private final Level level;
    private final int maxChainedNeighborUpdates;
    private NeighborUpdates[] stack;
    private int stackPointer;
    private NeighborUpdates[] addedThisLayer;
    private int addedThisLayerSize;
    private int count;
    private Consumer<BlockPos> debugListener;
    
    public CollectingNeighborUpdater(final Level level, final int maxChainedNeighborUpdates) {
        this.stack = new NeighborUpdates[128];
        this.stackPointer = 0;
        this.addedThisLayer = new NeighborUpdates[128];
        this.addedThisLayerSize = 0;
        this.count = 0;
        this.level = level;
        this.maxChainedNeighborUpdates = maxChainedNeighborUpdates;
    }
    
    public void setDebugListener(final Consumer<BlockPos> debugListener) {
        this.debugListener = debugListener;
    }
    
    @Override
    public void shapeUpdate(final Direction direction, final BlockState state, final BlockPos pos, final BlockPos neighborPos, @Block.UpdateFlags final int flags, final int recursionLeft) {
        this.addAndRun(pos, new ShapeUpdate(direction, state, pos.immutable(), neighborPos.immutable(), flags, recursionLeft));
    }
    
    @Override
    public void neighborChanged(final BlockPos pos, final Block neighborBlock, final Orientation orientation) {
        this.addAndRun(pos, new SimpleNeighborUpdate(pos, neighborBlock, orientation));
    }
    
    @Override
    public void neighborChanged(final BlockState state, final BlockPos pos, final Block neighborBlock, final Orientation orientation, final boolean movedByPiston) {
        this.addAndRun(pos, new FullNeighborUpdate(state, pos.immutable(), neighborBlock, orientation, movedByPiston));
    }
    
    @Override
    public void updateNeighborsAtExceptFromFacing(final BlockPos pos, final Block block, final Direction facing, final Orientation orientation) {
        this.addAndRun(pos, new MultiNeighborUpdate(pos.immutable(), block, orientation, facing));
    }
    
    private void addAndRun(final BlockPos pos, final NeighborUpdates updates) {
        final boolean flag = this.count > 0;
        final boolean flag2 = this.maxChainedNeighborUpdates >= 0 && this.count >= this.maxChainedNeighborUpdates;
        ++this.count;
        if (!flag2) {
            if (flag) {
                if (this.addedThisLayerSize >= this.addedThisLayer.length) {
                    final NeighborUpdates[] copy = new NeighborUpdates[this.addedThisLayer.length * 2];
                    System.arraycopy(this.addedThisLayer, 0, copy, 0, this.addedThisLayer.length);
                    this.addedThisLayer = copy;
                }
                this.addedThisLayer[this.addedThisLayerSize++] = updates;
            }
            else {
                if (this.stackPointer >= this.stack.length) {
                    final NeighborUpdates[] copy = new NeighborUpdates[this.stack.length * 2];
                    System.arraycopy(this.stack, 0, copy, 0, this.stack.length);
                    this.stack = copy;
                }
                this.stack[this.stackPointer++] = updates;
            }
        }
        else if (this.count - 1 == this.maxChainedNeighborUpdates) {
            CollectingNeighborUpdater.LOGGER.error("Too many chained neighbor updates. Skipping the rest. First skipped position: {}", pos.toShortString());
        }
        if (!flag) {
            this.runUpdates();
        }
    }
    
    private void runUpdates() {
        try {
            while (this.stackPointer > 0 || this.addedThisLayerSize > 0) {
                for (int i = this.addedThisLayerSize - 1; i >= 0; --i) {
                    if (this.stackPointer >= this.stack.length) {
                        final NeighborUpdates[] copy = new NeighborUpdates[this.stack.length * 2];
                        System.arraycopy(this.stack, 0, copy, 0, this.stack.length);
                        this.stack = copy;
                    }
                    this.stack[this.stackPointer++] = this.addedThisLayer[i];
                    this.addedThisLayer[i] = null;
                }
                this.addedThisLayerSize = 0;
                if (this.stackPointer > 0) {
                    final NeighborUpdates neighborUpdates = this.stack[this.stackPointer - 1];
                    if (this.debugListener != null) {
                        neighborUpdates.forEachUpdatedPos(this.debugListener);
                    }
                    while (this.addedThisLayerSize == 0) {
                        if (!neighborUpdates.runNext(this.level)) {
                            --this.stackPointer;
                            break;
                        }
                    }
                }
            }
        }
        finally {
            for (int itr = 0; itr < this.stackPointer; ++itr) {
                this.stack[itr] = null;
            }
            this.stackPointer = 0;
            for (int itr = 0; itr < this.addedThisLayerSize; ++itr) {
                this.addedThisLayer[itr] = null;
            }
            this.addedThisLayerSize = 0;
            this.count = 0;
        }
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
    
    record FullNeighborUpdate(BlockState state, BlockPos pos, Block block, Orientation orientation, boolean movedByPiston) implements NeighborUpdates {
        @Override
        public boolean runNext(final Level level) {
            NeighborUpdater.executeUpdate(level, this.state, this.pos, this.block, this.orientation, this.movedByPiston);
            return false;
        }
        
        @Override
        public void forEachUpdatedPos(final Consumer<BlockPos> action) {
            action.accept(this.pos);
        }
    }
    
    static final class MultiNeighborUpdate implements NeighborUpdates
    {
        private final BlockPos sourcePos;
        private final Block sourceBlock;
        private Orientation orientation;
        private final Direction skipDirection;
        private int idx;
        
        MultiNeighborUpdate(final BlockPos sourcePos, final Block sourceBlock, final Orientation orientation, final Direction skipDirection) {
            this.idx = 0;
            this.sourcePos = sourcePos;
            this.sourceBlock = sourceBlock;
            this.orientation = orientation;
            this.skipDirection = skipDirection;
            if (NeighborUpdater.UPDATE_ORDER[this.idx] == skipDirection) {
                ++this.idx;
            }
        }
        
        @Override
        public boolean runNext(final Level level) {
            final Direction direction = NeighborUpdater.UPDATE_ORDER[this.idx++];
            final BlockPos blockPos = this.sourcePos.relative(direction);
            final BlockState blockState = level.getBlockState(blockPos);
            Orientation orientation = null;
            if (level.enabledFeatures().contains(FeatureFlags.REDSTONE_EXPERIMENTS)) {
                if (this.orientation == null) {
                    this.orientation = ExperimentalRedstoneUtils.initialOrientation(level, (this.skipDirection == null) ? null : this.skipDirection.getOpposite(), null);
                }
                orientation = this.orientation.withFront(direction);
            }
            NeighborUpdater.executeUpdate(level, blockState, blockPos, this.sourceBlock, orientation, false, this.sourcePos);
            if (this.idx < NeighborUpdater.UPDATE_ORDER.length && NeighborUpdater.UPDATE_ORDER[this.idx] == this.skipDirection) {
                ++this.idx;
            }
            return this.idx < NeighborUpdater.UPDATE_ORDER.length;
        }
        
        @Override
        public void forEachUpdatedPos(final Consumer<BlockPos> action) {
            for (final Direction direction : NeighborUpdater.UPDATE_ORDER) {
                if (direction != this.skipDirection) {
                    final BlockPos blockPos = this.sourcePos.relative(direction);
                    action.accept(blockPos);
                }
            }
        }
    }
    
    record ShapeUpdate(Direction direction, BlockState neighborState, BlockPos pos, BlockPos neighborPos, @Block.UpdateFlags int updateFlags, int updateLimit) implements NeighborUpdates {
        @Override
        public boolean runNext(final Level level) {
            NeighborUpdater.executeShapeUpdate(level, this.direction, this.pos, this.neighborPos, this.neighborState, this.updateFlags, this.updateLimit);
            return false;
        }
        
        @Override
        public void forEachUpdatedPos(final Consumer<BlockPos> action) {
            action.accept(this.pos);
        }
        
        @Block.UpdateFlags
        public int updateFlags() {
            return this.updateFlags;
        }
    }
    
    record SimpleNeighborUpdate(BlockPos pos, Block block, Orientation orientation) implements NeighborUpdates {
        @Override
        public boolean runNext(final Level level) {
            final BlockState blockState = level.getBlockState(this.pos);
            NeighborUpdater.executeUpdate(level, blockState, this.pos, this.block, this.orientation, false);
            return false;
        }
        
        @Override
        public void forEachUpdatedPos(final Consumer<BlockPos> action) {
            action.accept(this.pos);
        }
    }
    
    interface NeighborUpdates
    {
        boolean runNext(final Level p0);
        
        void forEachUpdatedPos(final Consumer<BlockPos> p0);
    }
}
