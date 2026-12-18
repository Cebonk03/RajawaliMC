// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.goal;

import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.entity.ai.util.GoalUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;

public abstract class DoorInteractGoal extends Goal
{
    protected Mob mob;
    protected BlockPos doorPos;
    protected boolean hasDoor;
    private boolean passed;
    private float doorOpenDirX;
    private float doorOpenDirZ;
    
    public DoorInteractGoal(final Mob mob) {
        this.doorPos = BlockPos.ZERO;
        this.mob = mob;
        if (!GoalUtils.hasGroundPathNavigation(mob)) {
            throw new IllegalArgumentException("Unsupported mob type for DoorInteractGoal");
        }
    }
    
    protected boolean isOpen() {
        if (!this.hasDoor) {
            return false;
        }
        final BlockState blockState = this.mob.level().getBlockState(this.doorPos);
        if (!(blockState.getBlock() instanceof DoorBlock)) {
            return this.hasDoor = false;
        }
        return blockState.getValue((Property<Boolean>)DoorBlock.OPEN);
    }
    
    protected void setOpen(final boolean _open) {
        if (this.hasDoor) {
            final BlockState blockState = this.mob.level().getBlockState(this.doorPos);
            if (blockState.getBlock() instanceof final DoorBlock doorBlock) {
                doorBlock.setOpen(this.mob, this.mob.level(), blockState, this.doorPos, _open);
            }
        }
    }
    
    @Override
    public boolean canUse() {
        if (!GoalUtils.hasGroundPathNavigation(this.mob)) {
            return false;
        }
        if (!this.mob.horizontalCollision) {
            return false;
        }
        final Path path = this.mob.getNavigation().getPath();
        if (path != null && path.isProcessed() && !path.isDone()) {
            for (int i = 0; i < Math.min(path.getNextNodeIndex() + 2, path.getNodeCount()); ++i) {
                final Node node = path.getNode(i);
                this.doorPos = new BlockPos(node.x, node.y + 1, node.z);
                if (this.mob.distanceToSqr(this.doorPos.getX(), this.mob.getY(), this.doorPos.getZ()) <= 2.25) {
                    this.hasDoor = DoorBlock.isWoodenDoor(this.mob.level(), this.doorPos);
                    if (this.hasDoor) {
                        return true;
                    }
                }
            }
            this.doorPos = this.mob.blockPosition().above();
            return this.hasDoor = DoorBlock.isWoodenDoor(this.mob.level(), this.doorPos);
        }
        return false;
    }
    
    @Override
    public boolean canContinueToUse() {
        return !this.passed;
    }
    
    @Override
    public void start() {
        this.passed = false;
        this.doorOpenDirX = (float)(this.doorPos.getX() + 0.5 - this.mob.getX());
        this.doorOpenDirZ = (float)(this.doorPos.getZ() + 0.5 - this.mob.getZ());
    }
    
    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }
    
    @Override
    public void tick() {
        final float f = (float)(this.doorPos.getX() + 0.5 - this.mob.getX());
        final float f2 = (float)(this.doorPos.getZ() + 0.5 - this.mob.getZ());
        final float f3 = this.doorOpenDirX * f + this.doorOpenDirZ * f2;
        if (f3 < 0.0f) {
            this.passed = true;
        }
    }
}
