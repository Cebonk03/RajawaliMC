// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.control;

import net.minecraft.world.level.pathfinder.NodeEvaluator;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.Mob;

public class MoveControl implements Control
{
    public static final float MIN_SPEED = 5.0E-4f;
    public static final float MIN_SPEED_SQR = 2.5000003E-7f;
    protected static final int MAX_TURN = 90;
    protected final Mob mob;
    protected double wantedX;
    protected double wantedY;
    protected double wantedZ;
    protected double speedModifier;
    protected float strafeForwards;
    protected float strafeRight;
    protected Operation operation;
    
    public MoveControl(final Mob mob) {
        this.operation = Operation.WAIT;
        this.mob = mob;
    }
    
    public boolean hasWanted() {
        return this.operation == Operation.MOVE_TO;
    }
    
    public double getSpeedModifier() {
        return this.speedModifier;
    }
    
    public void setWantedPosition(final double x, final double y, final double z, final double speedModifier) {
        this.wantedX = x;
        this.wantedY = y;
        this.wantedZ = z;
        this.speedModifier = speedModifier;
        if (this.operation != Operation.JUMPING) {
            this.operation = Operation.MOVE_TO;
        }
    }
    
    public void strafe(final float forward, final float strafe) {
        this.operation = Operation.STRAFE;
        this.strafeForwards = forward;
        this.strafeRight = strafe;
        this.speedModifier = 0.25;
    }
    
    public void tick() {
        if (this.operation == Operation.STRAFE) {
            final float f = (float)this.mob.getAttributeValue(Attributes.MOVEMENT_SPEED);
            final float f2 = (float)this.speedModifier * f;
            float f3 = this.strafeForwards;
            float f4 = this.strafeRight;
            float squareRoot = Mth.sqrt(f3 * f3 + f4 * f4);
            if (squareRoot < 1.0f) {
                squareRoot = 1.0f;
            }
            squareRoot = f2 / squareRoot;
            f3 *= squareRoot;
            f4 *= squareRoot;
            final float sin = Mth.sin(this.mob.getYRot() * 0.017453292f);
            final float cos = Mth.cos(this.mob.getYRot() * 0.017453292f);
            final float f5 = f3 * cos - f4 * sin;
            final float f6 = f4 * cos + f3 * sin;
            if (!this.isWalkable(f5, f6)) {
                this.strafeForwards = 1.0f;
                this.strafeRight = 0.0f;
            }
            this.mob.setSpeed(f2);
            this.mob.setZza(this.strafeForwards);
            this.mob.setXxa(this.strafeRight);
            this.operation = Operation.WAIT;
        }
        else if (this.operation == Operation.MOVE_TO) {
            this.operation = Operation.WAIT;
            final double d = this.wantedX - this.mob.getX();
            final double d2 = this.wantedZ - this.mob.getZ();
            final double d3 = this.wantedY - this.mob.getY();
            final double d4 = d * d + d3 * d3 + d2 * d2;
            if (d4 < 2.500000277905201E-7) {
                this.mob.setZza(0.0f);
                return;
            }
            final float f6 = (float)(Mth.atan2(d2, d) * 180.0 / 3.1415927410125732) - 90.0f;
            this.mob.setYRot(this.rotlerp(this.mob.getYRot(), f6, 90.0f));
            this.mob.setSpeed((float)(this.speedModifier * this.mob.getAttributeValue(Attributes.MOVEMENT_SPEED)));
            final BlockPos blockPos = this.mob.blockPosition();
            final BlockState blockState = this.mob.level().getBlockState(blockPos);
            final VoxelShape collisionShape = blockState.getCollisionShape(this.mob.level(), blockPos);
            if ((d3 > this.mob.maxUpStep() && d * d + d2 * d2 < Math.max(1.0f, this.mob.getBbWidth())) || (!collisionShape.isEmpty() && this.mob.getY() < collisionShape.max(Direction.Axis.Y) + blockPos.getY() && !blockState.is(BlockTags.DOORS) && !blockState.is(BlockTags.FENCES))) {
                this.mob.getJumpControl().jump();
                this.operation = Operation.JUMPING;
            }
        }
        else if (this.operation == Operation.JUMPING) {
            this.mob.setSpeed((float)(this.speedModifier * this.mob.getAttributeValue(Attributes.MOVEMENT_SPEED)));
            if (this.mob.onGround() || (this.mob.isInLiquid() && this.mob.isAffectedByFluids())) {
                this.operation = Operation.WAIT;
            }
        }
        else {
            this.mob.setZza(0.0f);
        }
    }
    
    private boolean isWalkable(final float relativeX, final float relativeZ) {
        final PathNavigation navigation = this.mob.getNavigation();
        if (navigation != null) {
            final NodeEvaluator nodeEvaluator = navigation.getNodeEvaluator();
            if (nodeEvaluator != null && nodeEvaluator.getPathType(this.mob, BlockPos.containing(this.mob.getX() + relativeX, this.mob.getBlockY(), this.mob.getZ() + relativeZ)) != PathType.WALKABLE) {
                return false;
            }
        }
        return true;
    }
    
    protected float rotlerp(final float sourceAngle, final float targetAngle, final float maximumChange) {
        float f = Mth.wrapDegrees(targetAngle - sourceAngle);
        if (f > maximumChange) {
            f = maximumChange;
        }
        if (f < -maximumChange) {
            f = -maximumChange;
        }
        float f2 = sourceAngle + f;
        if (f2 < 0.0f) {
            f2 += 360.0f;
        }
        else if (f2 > 360.0f) {
            f2 -= 360.0f;
        }
        return f2;
    }
    
    public double getWantedX() {
        return this.wantedX;
    }
    
    public double getWantedY() {
        return this.wantedY;
    }
    
    public double getWantedZ() {
        return this.wantedZ;
    }
    
    public void setWait() {
        this.operation = Operation.WAIT;
    }
    
    public enum Operation
    {
        WAIT, 
        MOVE_TO, 
        STRAFE, 
        JUMPING;
    }
}
