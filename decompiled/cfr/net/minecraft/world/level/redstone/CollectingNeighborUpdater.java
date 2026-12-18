/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.redstone;

import com.mojang.logging.LogUtils;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.redstone.ExperimentalRedstoneUtils;
import net.minecraft.world.level.redstone.NeighborUpdater;
import net.minecraft.world.level.redstone.Orientation;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

public class CollectingNeighborUpdater
implements NeighborUpdater {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final Level level;
    private final int maxChainedNeighborUpdates;
    private NeighborUpdates[] stack = new NeighborUpdates[128];
    private int stackPointer = 0;
    private NeighborUpdates[] addedThisLayer = new NeighborUpdates[128];
    private int addedThisLayerSize = 0;
    private int count = 0;
    private @Nullable Consumer<BlockPos> debugListener;
    private static transient /* synthetic */ String GeeOQRvCFw = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CollectingNeighborUpdater(Level level, int maxChainedNeighborUpdates) {
        this.level = level;
        this.maxChainedNeighborUpdates = maxChainedNeighborUpdates;
    }

    public void setDebugListener(@Nullable Consumer<BlockPos> debugListener) {
        this.debugListener = debugListener;
    }

    @Override
    public void shapeUpdate(Direction direction, BlockState state, BlockPos pos, BlockPos neighborPos, @Block.UpdateFlags int flags, int recursionLeft) {
        this.addAndRun(pos, new ShapeUpdate(direction, state, pos.immutable(), neighborPos.immutable(), flags, recursionLeft));
    }

    @Override
    public void neighborChanged(BlockPos pos, Block neighborBlock, @Nullable Orientation orientation) {
        this.addAndRun(pos, new SimpleNeighborUpdate(pos, neighborBlock, orientation));
    }

    @Override
    public void neighborChanged(BlockState state, BlockPos pos, Block neighborBlock, @Nullable Orientation orientation, boolean movedByPiston) {
        this.addAndRun(pos, new FullNeighborUpdate(state, pos.immutable(), neighborBlock, orientation, movedByPiston));
    }

    @Override
    public void updateNeighborsAtExceptFromFacing(BlockPos pos, Block block, @Nullable Direction facing, @Nullable Orientation orientation) {
        this.addAndRun(pos, new MultiNeighborUpdate(pos.immutable(), block, orientation, facing));
    }

    private void addAndRun(BlockPos pos, NeighborUpdates updates) {
        boolean flag = this.count > 0;
        boolean flag1 = this.maxChainedNeighborUpdates >= 0 && this.count >= this.maxChainedNeighborUpdates;
        ++this.count;
        if (!flag1) {
            if (flag) {
                if (this.addedThisLayerSize >= this.addedThisLayer.length) {
                    NeighborUpdates[] copy = new NeighborUpdates[this.addedThisLayer.length * 2];
                    System.arraycopy(this.addedThisLayer, 0, copy, 0, this.addedThisLayer.length);
                    this.addedThisLayer = copy;
                }
                this.addedThisLayer[this.addedThisLayerSize++] = updates;
            } else {
                if (this.stackPointer >= this.stack.length) {
                    NeighborUpdates[] copy = new NeighborUpdates[this.stack.length * 2];
                    System.arraycopy(this.stack, 0, copy, 0, this.stack.length);
                    this.stack = copy;
                }
                this.stack[this.stackPointer++] = updates;
            }
        } else if (this.count - 1 == this.maxChainedNeighborUpdates) {
            LOGGER.error("Too many chained neighbor updates. Skipping the rest. First skipped position: {}", (Object)pos.toShortString());
        }
        if (!flag) {
            this.runUpdates();
        }
    }

    private void runUpdates() {
        int itr;
        try {
            block2: while (this.stackPointer > 0 || this.addedThisLayerSize > 0) {
                for (int i = this.addedThisLayerSize - 1; i >= 0; --i) {
                    if (this.stackPointer >= this.stack.length) {
                        NeighborUpdates[] copy = new NeighborUpdates[this.stack.length * 2];
                        System.arraycopy(this.stack, 0, copy, 0, this.stack.length);
                        this.stack = copy;
                    }
                    this.stack[this.stackPointer++] = this.addedThisLayer[i];
                    this.addedThisLayer[i] = null;
                }
                this.addedThisLayerSize = 0;
                if (this.stackPointer <= 0) continue;
                NeighborUpdates neighborUpdates = this.stack[this.stackPointer - 1];
                if (this.debugListener != null) {
                    neighborUpdates.forEachUpdatedPos(this.debugListener);
                }
                while (this.addedThisLayerSize == 0) {
                    if (neighborUpdates.runNext(this.level)) continue;
                    --this.stackPointer;
                    continue block2;
                }
            }
        }
        catch (Throwable throwable) {
            int itr2;
            for (itr2 = 0; itr2 < this.stackPointer; ++itr2) {
                this.stack[itr2] = null;
            }
            this.stackPointer = 0;
            for (itr2 = 0; itr2 < this.addedThisLayerSize; ++itr2) {
                this.addedThisLayer[itr2] = null;
            }
            this.addedThisLayerSize = 0;
            this.count = 0;
            throw throwable;
        }
        for (itr = 0; itr < this.stackPointer; ++itr) {
            this.stack[itr] = null;
        }
        this.stackPointer = 0;
        for (itr = 0; itr < this.addedThisLayerSize; ++itr) {
            this.addedThisLayer[itr] = null;
        }
        this.addedThisLayerSize = 0;
        this.count = 0;
    }

    static interface NeighborUpdates {
        public boolean runNext(Level var1);

        public void forEachUpdatedPos(Consumer<BlockPos> var1);
    }

    record ShapeUpdate(Direction direction, BlockState neighborState, BlockPos pos, BlockPos neighborPos, @Block.UpdateFlags int updateFlags, int updateLimit) implements NeighborUpdates
    {
        private static transient /* synthetic */ String GOBHlATYBX = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        @Override
        public boolean runNext(Level level) {
            NeighborUpdater.executeShapeUpdate(level, this.direction, this.pos, this.neighborPos, this.neighborState, this.updateFlags, this.updateLimit);
            return false;
        }

        @Override
        public void forEachUpdatedPos(Consumer<BlockPos> action) {
            action.accept(this.pos);
        }
    }

    record SimpleNeighborUpdate(BlockPos pos, Block block, @Nullable Orientation orientation) implements NeighborUpdates
    {
        private static transient /* synthetic */ String QnkrKKdgzz = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        @Override
        public boolean runNext(Level level) {
            BlockState blockState = level.getBlockState(this.pos);
            NeighborUpdater.executeUpdate(level, blockState, this.pos, this.block, this.orientation, false);
            return false;
        }

        @Override
        public void forEachUpdatedPos(Consumer<BlockPos> action) {
            action.accept(this.pos);
        }
    }

    record FullNeighborUpdate(BlockState state, BlockPos pos, Block block, @Nullable Orientation orientation, boolean movedByPiston) implements NeighborUpdates
    {
        private static transient /* synthetic */ String HFHNWNDPBz = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        @Override
        public boolean runNext(Level level) {
            NeighborUpdater.executeUpdate(level, this.state, this.pos, this.block, this.orientation, this.movedByPiston);
            return false;
        }

        @Override
        public void forEachUpdatedPos(Consumer<BlockPos> action) {
            action.accept(this.pos);
        }
    }

    static final class MultiNeighborUpdate
    implements NeighborUpdates {
        private final BlockPos sourcePos;
        private final Block sourceBlock;
        private @Nullable Orientation orientation;
        private final @Nullable Direction skipDirection;
        private int idx = 0;
        private static transient /* synthetic */ String HGxtSVNaxb = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        MultiNeighborUpdate(BlockPos sourcePos, Block sourceBlock, @Nullable Orientation orientation, @Nullable Direction skipDirection) {
            this.sourcePos = sourcePos;
            this.sourceBlock = sourceBlock;
            this.orientation = orientation;
            this.skipDirection = skipDirection;
            if (NeighborUpdater.UPDATE_ORDER[this.idx] == skipDirection) {
                ++this.idx;
            }
        }

        @Override
        public boolean runNext(Level level) {
            Direction direction = NeighborUpdater.UPDATE_ORDER[this.idx++];
            BlockPos blockPos = this.sourcePos.relative(direction);
            BlockState blockState = level.getBlockState(blockPos);
            Orientation orientation = null;
            if (level.enabledFeatures().contains(FeatureFlags.REDSTONE_EXPERIMENTS)) {
                if (this.orientation == null) {
                    this.orientation = ExperimentalRedstoneUtils.initialOrientation(level, this.skipDirection == null ? null : this.skipDirection.getOpposite(), null);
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
        public void forEachUpdatedPos(Consumer<BlockPos> action) {
            for (Direction direction : NeighborUpdater.UPDATE_ORDER) {
                if (direction == this.skipDirection) continue;
                BlockPos blockPos = this.sourcePos.relative(direction);
                action.accept(blockPos);
            }
        }
    }
}

