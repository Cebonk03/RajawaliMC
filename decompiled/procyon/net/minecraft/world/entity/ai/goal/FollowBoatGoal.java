// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.goal;

import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.LivingEntity;
import java.util.Iterator;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.PathfinderMob;

public class FollowBoatGoal extends Goal
{
    private int timeToRecalcPath;
    private final PathfinderMob mob;
    private Player following;
    private BoatGoals currentGoal;
    
    public FollowBoatGoal(final PathfinderMob mob) {
        this.mob = mob;
    }
    
    @Override
    public boolean canUse() {
        if (this.following != null && this.following.hasMovedHorizontallyRecently()) {
            return true;
        }
        for (final AbstractBoat abstractBoat : this.mob.level().getEntitiesOfClass(AbstractBoat.class, this.mob.getBoundingBox().inflate(5.0))) {
            final LivingEntity controllingPassenger = abstractBoat.getControllingPassenger();
            if (controllingPassenger instanceof final Player player) {
                if (player.hasMovedHorizontallyRecently()) {
                    return true;
                }
                continue;
            }
        }
        return false;
    }
    
    @Override
    public boolean isInterruptable() {
        return true;
    }
    
    @Override
    public boolean canContinueToUse() {
        return this.following != null && this.following.isPassenger() && this.following.hasMovedHorizontallyRecently();
    }
    
    @Override
    public void start() {
        for (final AbstractBoat abstractBoat : this.mob.level().getEntitiesOfClass(AbstractBoat.class, this.mob.getBoundingBox().inflate(5.0))) {
            final LivingEntity controllingPassenger = abstractBoat.getControllingPassenger();
            if (controllingPassenger instanceof final Player player) {
                this.following = player;
                break;
            }
        }
        this.timeToRecalcPath = 0;
        this.currentGoal = BoatGoals.GO_TO_BOAT;
    }
    
    @Override
    public void stop() {
        this.following = null;
    }
    
    @Override
    public void tick() {
        final float f = (this.currentGoal == BoatGoals.GO_IN_BOAT_DIRECTION) ? 0.01f : 0.015f;
        this.mob.moveRelative(f, new Vec3(this.mob.xxa, this.mob.yya, this.mob.zza));
        this.mob.move(MoverType.SELF, this.mob.getDeltaMovement());
        final int timeToRecalcPath = this.timeToRecalcPath - 1;
        this.timeToRecalcPath = timeToRecalcPath;
        if (timeToRecalcPath <= 0) {
            this.timeToRecalcPath = this.adjustedTickDelay(10);
            if (this.currentGoal == BoatGoals.GO_TO_BOAT) {
                BlockPos blockPos = this.following.blockPosition().relative(this.following.getDirection().getOpposite());
                blockPos = blockPos.offset(0, -1, 0);
                this.mob.getNavigation().moveTo(blockPos.getX(), blockPos.getY(), blockPos.getZ(), 1.0);
                if (this.mob.distanceTo(this.following) < 4.0f) {
                    this.timeToRecalcPath = 0;
                    this.currentGoal = BoatGoals.GO_IN_BOAT_DIRECTION;
                }
            }
            else if (this.currentGoal == BoatGoals.GO_IN_BOAT_DIRECTION) {
                final Direction motionDirection = this.following.getMotionDirection();
                final BlockPos blockPos2 = this.following.blockPosition().relative(motionDirection, 10);
                this.mob.getNavigation().moveTo(blockPos2.getX(), blockPos2.getY() - 1, blockPos2.getZ(), 1.0);
                if (this.mob.distanceTo(this.following) > 12.0f) {
                    this.timeToRecalcPath = 0;
                    this.currentGoal = BoatGoals.GO_TO_BOAT;
                }
            }
        }
    }
}
