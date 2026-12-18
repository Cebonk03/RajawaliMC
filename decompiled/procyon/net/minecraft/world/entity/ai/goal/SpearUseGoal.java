// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.goal;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import java.util.function.Function;
import net.minecraft.world.item.component.KineticWeapon;
import java.util.Optional;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import java.util.EnumSet;
import net.minecraft.world.entity.monster.Monster;

public class SpearUseGoal<T extends Monster> extends Goal
{
    static final int MIN_REPOSITION_DISTANCE = 6;
    static final int MAX_REPOSITION_DISTANCE = 7;
    static final int MIN_COOLDOWN_DISTANCE = 9;
    static final int MAX_COOLDOWN_DISTANCE = 11;
    static final double MAX_FLEEING_TIME;
    private final T mob;
    private SpearUseState state;
    double speedModifierWhenCharging;
    double speedModifierWhenRepositioning;
    float approachDistanceSq;
    float targetInRangeRadiusSq;
    
    public SpearUseGoal(final T mob, final double speedModifierWhenCharging, final double speedModifierWhenRepositioning, final float approachDistance, final float targetInRangeRadius) {
        this.mob = mob;
        this.speedModifierWhenCharging = speedModifierWhenCharging;
        this.speedModifierWhenRepositioning = speedModifierWhenRepositioning;
        this.approachDistanceSq = approachDistance * approachDistance;
        this.targetInRangeRadiusSq = targetInRangeRadius * targetInRangeRadius;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }
    
    @Override
    public boolean canUse() {
        return this.ableToAttack() && !this.mob.isUsingItem();
    }
    
    private boolean ableToAttack() {
        return this.mob.getTarget() != null && this.mob.getMainHandItem().has(DataComponents.KINETIC_WEAPON);
    }
    
    private int getKineticWeaponUseDuration() {
        final int i = Optional.ofNullable((Object)this.mob.getMainHandItem().get((DataComponentType<? extends T>)DataComponents.KINETIC_WEAPON)).map((Function<? super Object, ? extends Integer>)KineticWeapon::computeDamageUseDuration).orElse(0);
        return Goal.reducedTickDelay(i);
    }
    
    @Override
    public boolean canContinueToUse() {
        return this.state != null && !this.state.done && this.ableToAttack();
    }
    
    @Override
    public void start() {
        super.start();
        this.mob.setAggressive(true);
        this.state = new SpearUseState();
    }
    
    @Override
    public void stop() {
        super.stop();
        this.mob.getNavigation().stop();
        this.mob.setAggressive(false);
        this.state = null;
        this.mob.stopUsingItem();
    }
    
    @Override
    public void tick() {
        if (this.state != null) {
            final LivingEntity target = this.mob.getTarget();
            final double d = this.mob.distanceToSqr(target.getX(), target.getY(), target.getZ());
            final Entity rootVehicle = this.mob.getRootVehicle();
            float f = 1.0f;
            if (rootVehicle instanceof final Mob mob) {
                f = mob.chargeSpeedModifier();
            }
            final int i = this.mob.isPassenger() ? 2 : 0;
            this.mob.lookAt(target, 30.0f, 30.0f);
            this.mob.getLookControl().setLookAt(target, 30.0f, 30.0f);
            if (this.state.notEngagedYet()) {
                if (d > this.approachDistanceSq) {
                    this.mob.getNavigation().moveTo(target, f * this.speedModifierWhenRepositioning);
                    return;
                }
                this.state.startEngagement(this.getKineticWeaponUseDuration());
                this.mob.startUsingItem(InteractionHand.MAIN_HAND);
            }
            if (this.state.tickAndCheckEngagement()) {
                this.mob.stopUsingItem();
                final double squareRoot = Math.sqrt(d);
                this.state.awayPos = LandRandomPos.getPosAway(this.mob, Math.max(0.0, 9 + i - squareRoot), Math.max(1.0, 11 + i - squareRoot), 7, target.position());
                this.state.fleeingTime = 1;
            }
            if (!this.state.tickAndCheckFleeing()) {
                if (this.state.awayPos != null) {
                    this.mob.getNavigation().moveTo(this.state.awayPos.x, this.state.awayPos.y, this.state.awayPos.z, f * this.speedModifierWhenRepositioning);
                    if (this.mob.getNavigation().isDone()) {
                        if (this.state.fleeingTime > 0) {
                            this.state.done = true;
                            return;
                        }
                        this.state.awayPos = null;
                    }
                }
                else {
                    this.mob.getNavigation().moveTo(target, f * this.speedModifierWhenCharging);
                    if (d < this.targetInRangeRadiusSq || this.mob.getNavigation().isDone()) {
                        final double squareRoot = Math.sqrt(d);
                        this.state.awayPos = LandRandomPos.getPosAway(this.mob, 6 + i - squareRoot, 7 + i - squareRoot, 7, target.position());
                    }
                }
            }
        }
    }
    
    static {
        MAX_FLEEING_TIME = Goal.reducedTickDelay(100);
    }
    
    public static class SpearUseState
    {
        private int engageTime;
        int fleeingTime;
        Vec3 awayPos;
        boolean done;
        
        public SpearUseState() {
            this.engageTime = -1;
            this.fleeingTime = -1;
            this.done = false;
        }
        
        public boolean notEngagedYet() {
            return this.engageTime < 0;
        }
        
        public void startEngagement(final int engageTime) {
            this.engageTime = engageTime;
        }
        
        public boolean tickAndCheckEngagement() {
            if (this.engageTime > 0) {
                --this.engageTime;
                if (this.engageTime == 0) {
                    return true;
                }
            }
            return false;
        }
        
        public boolean tickAndCheckFleeing() {
            if (this.fleeingTime > 0) {
                ++this.fleeingTime;
                if (this.fleeingTime > SpearUseGoal.MAX_FLEEING_TIME) {
                    return this.done = true;
                }
            }
            return false;
        }
    }
}
