// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.piston;

import java.util.Collection;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.PushReaction;
import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public class PistonStructureResolver
{
    public static final int MAX_PUSH_DEPTH = 12;
    private final Level level;
    private final BlockPos pistonPos;
    private final boolean extending;
    private final BlockPos startPos;
    private final Direction pushDirection;
    private final List<BlockPos> toPush;
    private final List<BlockPos> toDestroy;
    private final Direction pistonDirection;
    
    public PistonStructureResolver(final Level level, final BlockPos pistonPos, final Direction pistonDirection, final boolean extending) {
        this.toPush = (List<BlockPos>)Lists.newArrayList();
        this.toDestroy = (List<BlockPos>)Lists.newArrayList();
        this.level = level;
        this.pistonPos = pistonPos;
        this.pistonDirection = pistonDirection;
        this.extending = extending;
        if (extending) {
            this.pushDirection = pistonDirection;
            this.startPos = pistonPos.relative(pistonDirection);
        }
        else {
            this.pushDirection = pistonDirection.getOpposite();
            this.startPos = pistonPos.relative(pistonDirection, 2);
        }
    }
    
    public boolean resolve() {
        this.toPush.clear();
        this.toDestroy.clear();
        final BlockState blockState = this.level.getBlockState(this.startPos);
        if (!PistonBaseBlock.isPushable(blockState, this.level, this.startPos, this.pushDirection, false, this.pistonDirection)) {
            if (this.extending && blockState.getPistonPushReaction() == PushReaction.DESTROY) {
                this.toDestroy.add(this.startPos);
                return true;
            }
            return false;
        }
        else {
            if (!this.addBlockLine(this.startPos, this.pushDirection)) {
                return false;
            }
            for (int i = 0; i < this.toPush.size(); ++i) {
                final BlockPos blockPos = this.toPush.get(i);
                if (isSticky(this.level.getBlockState(blockPos)) && !this.addBranchingBlocks(blockPos)) {
                    return false;
                }
            }
            return true;
        }
    }
    
    private static boolean isSticky(final BlockState state) {
        return state.is(Blocks.SLIME_BLOCK) || state.is(Blocks.HONEY_BLOCK);
    }
    
    private static boolean canStickToEachOther(final BlockState state1, final BlockState state2) {
        return (!state1.is(Blocks.HONEY_BLOCK) || !state2.is(Blocks.SLIME_BLOCK)) && (!state1.is(Blocks.SLIME_BLOCK) || !state2.is(Blocks.HONEY_BLOCK)) && (isSticky(state1) || isSticky(state2));
    }
    
    private boolean addBlockLine(final BlockPos originPos, final Direction direction) {
        BlockState blockState = this.level.getBlockState(originPos);
        if (blockState.isAir()) {
            return true;
        }
        if (!PistonBaseBlock.isPushable(blockState, this.level, originPos, this.pushDirection, false, direction)) {
            return true;
        }
        if (originPos.equals(this.pistonPos)) {
            return true;
        }
        if (this.toPush.contains(originPos)) {
            return true;
        }
        int i = 1;
        if (i + this.toPush.size() > 12) {
            return false;
        }
        while (isSticky(blockState)) {
            final BlockPos blockPos = originPos.relative(this.pushDirection.getOpposite(), i);
            final BlockState blockState2 = blockState;
            blockState = this.level.getBlockState(blockPos);
            if (blockState.isAir() || !canStickToEachOther(blockState2, blockState) || !PistonBaseBlock.isPushable(blockState, this.level, blockPos, this.pushDirection, false, this.pushDirection.getOpposite())) {
                break;
            }
            if (blockPos.equals(this.pistonPos)) {
                break;
            }
            if (++i + this.toPush.size() > 12) {
                return false;
            }
        }
        int i2 = 0;
        for (int i3 = i - 1; i3 >= 0; --i3) {
            this.toPush.add(originPos.relative(this.pushDirection.getOpposite(), i3));
            ++i2;
        }
        int i3 = 1;
        while (true) {
            final BlockPos blockPos2 = originPos.relative(this.pushDirection, i3);
            final int index = this.toPush.indexOf(blockPos2);
            if (index > -1) {
                this.reorderListAtCollision(i2, index);
                for (int i4 = 0; i4 <= index + i2; ++i4) {
                    final BlockPos blockPos3 = this.toPush.get(i4);
                    if (isSticky(this.level.getBlockState(blockPos3)) && !this.addBranchingBlocks(blockPos3)) {
                        return false;
                    }
                }
                return true;
            }
            blockState = this.level.getBlockState(blockPos2);
            if (blockState.isAir()) {
                return true;
            }
            if (!PistonBaseBlock.isPushable(blockState, this.level, blockPos2, this.pushDirection, true, this.pushDirection) || blockPos2.equals(this.pistonPos)) {
                return false;
            }
            if (blockState.getPistonPushReaction() == PushReaction.DESTROY) {
                this.toDestroy.add(blockPos2);
                return true;
            }
            if (this.toPush.size() >= 12) {
                return false;
            }
            this.toPush.add(blockPos2);
            ++i2;
            ++i3;
        }
    }
    
    private void reorderListAtCollision(final int offsets, final int index) {
        final List<BlockPos> list = (List<BlockPos>)Lists.newArrayList();
        final List<BlockPos> list2 = (List<BlockPos>)Lists.newArrayList();
        final List<BlockPos> list3 = (List<BlockPos>)Lists.newArrayList();
        list.addAll(this.toPush.subList(0, index));
        list2.addAll(this.toPush.subList(this.toPush.size() - offsets, this.toPush.size()));
        list3.addAll(this.toPush.subList(index, this.toPush.size() - offsets));
        this.toPush.clear();
        this.toPush.addAll(list);
        this.toPush.addAll(list2);
        this.toPush.addAll(list3);
    }
    
    private boolean addBranchingBlocks(final BlockPos fromPos) {
        final BlockState blockState = this.level.getBlockState(fromPos);
        for (final Direction direction : Direction.VALUES) {
            if (direction.getAxis() != this.pushDirection.getAxis()) {
                final BlockPos blockPos = fromPos.relative(direction);
                final BlockState blockState2 = this.level.getBlockState(blockPos);
                if (canStickToEachOther(blockState2, blockState) && !this.addBlockLine(blockPos, direction)) {
                    return false;
                }
            }
        }
        return true;
    }
    
    public Direction getPushDirection() {
        return this.pushDirection;
    }
    
    public List<BlockPos> getToPush() {
        return this.toPush;
    }
    
    public List<BlockPos> getToDestroy() {
        return this.toDestroy;
    }
}
