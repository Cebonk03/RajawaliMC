/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.entity.ai.goal;

import java.util.EnumSet;
import java.util.Optional;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.component.KineticWeapon;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public class SpearUseGoal<T extends Monster>
extends Goal {
    static final int MIN_REPOSITION_DISTANCE = 6;
    static final int MAX_REPOSITION_DISTANCE = 7;
    static final int MIN_COOLDOWN_DISTANCE = 9;
    static final int MAX_COOLDOWN_DISTANCE = 11;
    static final double MAX_FLEEING_TIME = SpearUseGoal.reducedTickDelay(100);
    private final T mob;
    private @Nullable SpearUseState state;
    double speedModifierWhenCharging;
    double speedModifierWhenRepositioning;
    float approachDistanceSq;
    float targetInRangeRadiusSq;
    private static transient /* synthetic */ String OwwSTDdtOL = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public SpearUseGoal(T mob, double speedModifierWhenCharging, double speedModifierWhenRepositioning, float approachDistance, float targetInRangeRadius) {
        this.mob = mob;
        this.speedModifierWhenCharging = speedModifierWhenCharging;
        this.speedModifierWhenRepositioning = speedModifierWhenRepositioning;
        this.approachDistanceSq = approachDistance * approachDistance;
        this.targetInRangeRadiusSq = targetInRangeRadius * targetInRangeRadius;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        return this.ableToAttack() && !((LivingEntity)this.mob).isUsingItem();
    }

    private boolean ableToAttack() {
        return ((Mob)this.mob).getTarget() != null && ((LivingEntity)this.mob).getMainHandItem().has(DataComponents.KINETIC_WEAPON);
    }

    private int getKineticWeaponUseDuration() {
        int i = Optional.ofNullable(((LivingEntity)this.mob).getMainHandItem().get(DataComponents.KINETIC_WEAPON)).map(KineticWeapon::computeDamageUseDuration).orElse(0);
        return SpearUseGoal.reducedTickDelay(i);
    }

    @Override
    public boolean canContinueToUse() {
        return this.state != null && !this.state.done && this.ableToAttack();
    }

    @Override
    public void start() {
        super.start();
        ((Mob)this.mob).setAggressive(true);
        this.state = new SpearUseState();
    }

    @Override
    public void stop() {
        super.stop();
        ((Mob)this.mob).getNavigation().stop();
        ((Mob)this.mob).setAggressive(false);
        this.state = null;
        ((LivingEntity)this.mob).stopUsingItem();
    }

    @Override
    public void tick() {
        if (this.state != null) {
            double squareRoot;
            LivingEntity target = ((Mob)this.mob).getTarget();
            double d = ((Entity)this.mob).distanceToSqr(target.getX(), target.getY(), target.getZ());
            Entity rootVehicle = ((Entity)this.mob).getRootVehicle();
            float f = 1.0f;
            if (rootVehicle instanceof Mob) {
                Mob mob = (Mob)rootVehicle;
                f = mob.chargeSpeedModifier();
            }
            int i = ((Entity)this.mob).isPassenger() ? 2 : 0;
            ((Mob)this.mob).lookAt(target, 30.0f, 30.0f);
            ((Mob)this.mob).getLookControl().setLookAt(target, 30.0f, 30.0f);
            if (this.state.notEngagedYet()) {
                if (d > (double)this.approachDistanceSq) {
                    ((Mob)this.mob).getNavigation().moveTo(target, (double)f * this.speedModifierWhenRepositioning);
                    return;
                }
                this.state.startEngagement(this.getKineticWeaponUseDuration());
                ((LivingEntity)this.mob).startUsingItem(InteractionHand.MAIN_HAND);
            }
            if (this.state.tickAndCheckEngagement()) {
                ((LivingEntity)this.mob).stopUsingItem();
                squareRoot = Math.sqrt(d);
                this.state.awayPos = LandRandomPos.getPosAway(this.mob, Math.max(0.0, (double)(9 + i) - squareRoot), Math.max(1.0, (double)(11 + i) - squareRoot), 7, target.position());
                this.state.fleeingTime = 1;
            }
            if (!this.state.tickAndCheckFleeing()) {
                if (this.state.awayPos != null) {
                    ((Mob)this.mob).getNavigation().moveTo(this.state.awayPos.x, this.state.awayPos.y, this.state.awayPos.z, (double)f * this.speedModifierWhenRepositioning);
                    if (((Mob)this.mob).getNavigation().isDone()) {
                        if (this.state.fleeingTime > 0) {
                            this.state.done = true;
                            return;
                        }
                        this.state.awayPos = null;
                    }
                } else {
                    ((Mob)this.mob).getNavigation().moveTo(target, (double)f * this.speedModifierWhenCharging);
                    if (d < (double)this.targetInRangeRadiusSq || ((Mob)this.mob).getNavigation().isDone()) {
                        squareRoot = Math.sqrt(d);
                        this.state.awayPos = LandRandomPos.getPosAway(this.mob, (double)(6 + i) - squareRoot, (double)(7 + i) - squareRoot, 7, target.position());
                    }
                }
            }
        }
    }

    public static class SpearUseState {
        private int engageTime = -1;
        int fleeingTime = -1;
        @Nullable Vec3 awayPos;
        boolean done = false;
        private static transient /* synthetic */ String CdXGrzqCVh = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public boolean notEngagedYet() {
            return this.engageTime < 0;
        }

        public void startEngagement(int engageTime) {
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
                if ((double)this.fleeingTime > MAX_FLEEING_TIME) {
                    this.done = true;
                    return true;
                }
            }
            return false;
        }
    }
}

