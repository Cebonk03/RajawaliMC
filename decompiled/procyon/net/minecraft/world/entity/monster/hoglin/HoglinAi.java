// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.monster.hoglin;

import net.minecraft.util.TimeUtil;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.core.Vec3i;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import java.util.Optional;
import net.minecraft.sounds.SoundEvent;
import java.util.function.Consumer;
import java.util.Objects;
import java.util.List;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.behavior.DoNothing;
import net.minecraft.world.entity.ai.behavior.SetWalkTargetFromLookTarget;
import com.mojang.datafixers.util.Pair;
import net.minecraft.world.entity.ai.behavior.RandomStroll;
import net.minecraft.world.entity.ai.behavior.RunOne;
import net.minecraft.world.entity.ai.behavior.EraseMemoryIf;
import net.minecraft.world.entity.ai.behavior.StopAttackingIfTargetInvalid;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.ai.behavior.MeleeAttack;
import net.minecraft.world.entity.ai.behavior.SetWalkTargetFromAttackTargetIfTargetOutOfReach;
import net.minecraft.world.entity.ai.behavior.BabyFollowAdult;
import net.minecraft.world.entity.ai.behavior.SetEntityLookTargetSometimes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.OneShot;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.behavior.StartAttacking;
import net.minecraft.world.entity.ai.behavior.SetWalkTargetAwayFrom;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.ai.behavior.AnimalMakeLove;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.behavior.BecomePassiveIfMemoryPresent;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import com.google.common.collect.ImmutableList;
import net.minecraft.world.entity.ai.behavior.MoveToTargetSink;
import net.minecraft.world.entity.ai.behavior.LookAtTargetSink;
import java.util.Set;
import com.google.common.collect.ImmutableSet;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.util.valueproviders.UniformInt;

public class HoglinAi
{
    public static final int REPELLENT_DETECTION_RANGE_HORIZONTAL = 8;
    public static final int REPELLENT_DETECTION_RANGE_VERTICAL = 4;
    private static final UniformInt RETREAT_DURATION;
    private static final int ATTACK_DURATION = 200;
    private static final int DESIRED_DISTANCE_FROM_PIGLIN_WHEN_IDLING = 8;
    private static final int DESIRED_DISTANCE_FROM_PIGLIN_WHEN_RETREATING = 15;
    private static final int ATTACK_INTERVAL = 40;
    private static final int BABY_ATTACK_INTERVAL = 15;
    private static final int REPELLENT_PACIFY_TIME = 200;
    private static final UniformInt ADULT_FOLLOW_RANGE;
    private static final float SPEED_MULTIPLIER_WHEN_AVOIDING_REPELLENT = 1.0f;
    private static final float SPEED_MULTIPLIER_WHEN_RETREATING = 1.3f;
    private static final float SPEED_MULTIPLIER_WHEN_MAKING_LOVE = 0.6f;
    private static final float SPEED_MULTIPLIER_WHEN_IDLING = 0.4f;
    private static final float SPEED_MULTIPLIER_WHEN_FOLLOWING_ADULT = 0.6f;
    
    protected static Brain<?> makeBrain(final Brain<Hoglin> brain) {
        initCoreActivity(brain);
        initIdleActivity(brain);
        initFightActivity(brain);
        initRetreatActivity(brain);
        brain.setCoreActivities(ImmutableSet.of(Activity.CORE));
        brain.setDefaultActivity(Activity.IDLE);
        brain.useDefaultActivity();
        return brain;
    }
    
    private static void initCoreActivity(final Brain<Hoglin> brain) {
        brain.addActivity(Activity.CORE, 0, ImmutableList.of(new LookAtTargetSink(45, 90), new MoveToTargetSink()));
    }
    
    private static void initIdleActivity(final Brain<Hoglin> brain) {
        brain.addActivity(Activity.IDLE, 10, ImmutableList.of((BehaviorControl<? super Hoglin>)BecomePassiveIfMemoryPresent.create(MemoryModuleType.NEAREST_REPELLENT, 200), new AnimalMakeLove(EntityType.HOGLIN, 0.6f, 2), SetWalkTargetAwayFrom.pos(MemoryModuleType.NEAREST_REPELLENT, 1.0f, 8, true), StartAttacking.create(HoglinAi::findNearestValidAttackTarget), BehaviorBuilder.triggerIf(Hoglin::isAdult, (OneShot<? super LivingEntity>)SetWalkTargetAwayFrom.entity(MemoryModuleType.NEAREST_VISIBLE_ADULT_PIGLIN, 0.4f, 8, false)), SetEntityLookTargetSometimes.create(8.0f, UniformInt.of(30, 60)), BabyFollowAdult.create(HoglinAi.ADULT_FOLLOW_RANGE, 0.6f), createIdleMovementBehaviors()));
    }
    
    private static void initFightActivity(final Brain<Hoglin> brain) {
        brain.addActivityAndRemoveMemoryWhenStopped(Activity.FIGHT, 10, ImmutableList.of((BehaviorControl<? super Hoglin>)BecomePassiveIfMemoryPresent.create(MemoryModuleType.NEAREST_REPELLENT, 200), new AnimalMakeLove(EntityType.HOGLIN, 0.6f, 2), SetWalkTargetFromAttackTargetIfTargetOutOfReach.create(1.0f), BehaviorBuilder.triggerIf(Hoglin::isAdult, MeleeAttack.create(40)), BehaviorBuilder.triggerIf(AgeableMob::isBaby, MeleeAttack.create(15)), StopAttackingIfTargetInvalid.create(), EraseMemoryIf.create(HoglinAi::isBreeding, MemoryModuleType.ATTACK_TARGET)), MemoryModuleType.ATTACK_TARGET);
    }
    
    private static void initRetreatActivity(final Brain<Hoglin> brain) {
        brain.addActivityAndRemoveMemoryWhenStopped(Activity.AVOID, 10, ImmutableList.of(SetWalkTargetAwayFrom.entity(MemoryModuleType.AVOID_TARGET, 1.3f, 15, false), createIdleMovementBehaviors(), SetEntityLookTargetSometimes.create(8.0f, UniformInt.of(30, 60)), EraseMemoryIf.create(HoglinAi::wantsToStopFleeing, MemoryModuleType.AVOID_TARGET)), MemoryModuleType.AVOID_TARGET);
    }
    
    private static RunOne<Hoglin> createIdleMovementBehaviors() {
        return new RunOne<Hoglin>((List<Pair<? extends BehaviorControl<? super Hoglin>, Integer>>)ImmutableList.of(Pair.of(RandomStroll.stroll(0.4f), 2), (Pair<OneShot<PathfinderMob>, Integer>)Pair.of(SetWalkTargetFromLookTarget.create(0.4f, 3), 2), (Pair<OneShot<PathfinderMob>, Integer>)Pair.of(new DoNothing(30, 60), 1)));
    }
    
    protected static void updateActivity(final Hoglin hoglin) {
        final Brain<Hoglin> brain = hoglin.getBrain();
        final Activity activity = brain.getActiveNonCoreActivity().orElse(null);
        brain.setActiveActivityToFirstValid(ImmutableList.of(Activity.FIGHT, Activity.AVOID, Activity.IDLE));
        final Activity activity2 = brain.getActiveNonCoreActivity().orElse(null);
        if (activity != activity2) {
            final Optional<SoundEvent> soundForCurrentActivity = getSoundForCurrentActivity(hoglin);
            Objects.requireNonNull(hoglin);
            soundForCurrentActivity.ifPresent(hoglin::makeSound);
        }
        hoglin.setAggressive(brain.hasMemoryValue(MemoryModuleType.ATTACK_TARGET));
    }
    
    protected static void onHitTarget(final Hoglin hoglin, final LivingEntity target) {
        if (!hoglin.isBaby()) {
            if (target.getType() == EntityType.PIGLIN && piglinsOutnumberHoglins(hoglin)) {
                setAvoidTarget(hoglin, target);
                broadcastRetreat(hoglin, target);
            }
            else {
                broadcastAttackTarget(hoglin, target);
            }
        }
    }
    
    private static void broadcastRetreat(final Hoglin hoglin, final LivingEntity target) {
        getVisibleAdultHoglins(hoglin).forEach(adults -> retreatFromNearestTarget(adults, target));
    }
    
    private static void retreatFromNearestTarget(final Hoglin hoglin, final LivingEntity target) {
        final Brain<Hoglin> brain = hoglin.getBrain();
        LivingEntity livingEntity = BehaviorUtils.getNearestTarget(hoglin, brain.getMemory(MemoryModuleType.AVOID_TARGET), target);
        livingEntity = BehaviorUtils.getNearestTarget(hoglin, brain.getMemory(MemoryModuleType.ATTACK_TARGET), livingEntity);
        setAvoidTarget(hoglin, livingEntity);
    }
    
    private static void setAvoidTarget(final Hoglin hoglin, final LivingEntity target) {
        hoglin.getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET);
        hoglin.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        hoglin.getBrain().setMemoryWithExpiry(MemoryModuleType.AVOID_TARGET, target, HoglinAi.RETREAT_DURATION.sample(hoglin.level().random));
    }
    
    private static Optional<? extends LivingEntity> findNearestValidAttackTarget(final ServerLevel level, final Hoglin hoglin) {
        return (!isPacified(hoglin) && !isBreeding(hoglin)) ? hoglin.getBrain().getMemory(MemoryModuleType.NEAREST_VISIBLE_ATTACKABLE_PLAYER) : Optional.empty();
    }
    
    static boolean isPosNearNearestRepellent(final Hoglin hoglin, final BlockPos pos) {
        final Optional<BlockPos> memory = hoglin.getBrain().getMemory(MemoryModuleType.NEAREST_REPELLENT);
        return memory.isPresent() && memory.get().closerThan(pos, 8.0);
    }
    
    private static boolean wantsToStopFleeing(final Hoglin hoglin) {
        return hoglin.isAdult() && !piglinsOutnumberHoglins(hoglin);
    }
    
    private static boolean piglinsOutnumberHoglins(final Hoglin hoglin) {
        if (hoglin.isBaby()) {
            return false;
        }
        final int i = hoglin.getBrain().getMemory(MemoryModuleType.VISIBLE_ADULT_PIGLIN_COUNT).orElse(0);
        final int i2 = hoglin.getBrain().getMemory(MemoryModuleType.VISIBLE_ADULT_HOGLIN_COUNT).orElse(0) + 1;
        return i > i2;
    }
    
    protected static void wasHurtBy(final ServerLevel level, final Hoglin hoglin, final LivingEntity entity) {
        final Brain<Hoglin> brain = hoglin.getBrain();
        brain.eraseMemory(MemoryModuleType.PACIFIED);
        brain.eraseMemory(MemoryModuleType.BREED_TARGET);
        if (hoglin.isBaby()) {
            retreatFromNearestTarget(hoglin, entity);
        }
        else {
            maybeRetaliate(level, hoglin, entity);
        }
    }
    
    private static void maybeRetaliate(final ServerLevel level, final Hoglin hoglin, final LivingEntity entity) {
        if ((!hoglin.getBrain().isActive(Activity.AVOID) || entity.getType() != EntityType.PIGLIN) && entity.getType() != EntityType.HOGLIN && !BehaviorUtils.isOtherTargetMuchFurtherAwayThanCurrentAttackTarget(hoglin, entity, 4.0) && Sensor.isEntityAttackable(level, hoglin, entity)) {
            setAttackTarget(hoglin, entity);
            broadcastAttackTarget(hoglin, entity);
        }
    }
    
    private static void setAttackTarget(final Hoglin hoglin, final LivingEntity target) {
        final Brain<Hoglin> brain = hoglin.getBrain();
        brain.eraseMemory(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE);
        brain.eraseMemory(MemoryModuleType.BREED_TARGET);
        brain.setMemoryWithExpiry(MemoryModuleType.ATTACK_TARGET, target, 200L);
    }
    
    private static void broadcastAttackTarget(final Hoglin hoglin, final LivingEntity target) {
        getVisibleAdultHoglins(hoglin).forEach(adults -> setAttackTargetIfCloserThanCurrent(adults, target));
    }
    
    private static void setAttackTargetIfCloserThanCurrent(final Hoglin hoglin, final LivingEntity target) {
        if (!isPacified(hoglin)) {
            final Optional<LivingEntity> memory = hoglin.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET);
            final LivingEntity nearestTarget = BehaviorUtils.getNearestTarget(hoglin, memory, target);
            setAttackTarget(hoglin, nearestTarget);
        }
    }
    
    public static Optional<SoundEvent> getSoundForCurrentActivity(final Hoglin hoglin) {
        return hoglin.getBrain().getActiveNonCoreActivity().map(activity -> getSoundForActivity(hoglin, activity));
    }
    
    private static SoundEvent getSoundForActivity(final Hoglin hoglin, final Activity activity) {
        if (activity == Activity.AVOID || hoglin.isConverting()) {
            return SoundEvents.HOGLIN_RETREAT;
        }
        if (activity == Activity.FIGHT) {
            return SoundEvents.HOGLIN_ANGRY;
        }
        return isNearRepellent(hoglin) ? SoundEvents.HOGLIN_RETREAT : SoundEvents.HOGLIN_AMBIENT;
    }
    
    private static List<Hoglin> getVisibleAdultHoglins(final Hoglin hoglin) {
        return hoglin.getBrain().getMemory(MemoryModuleType.NEAREST_VISIBLE_ADULT_HOGLINS).orElse((List<Hoglin>)ImmutableList.of());
    }
    
    private static boolean isNearRepellent(final Hoglin hoglin) {
        return hoglin.getBrain().hasMemoryValue(MemoryModuleType.NEAREST_REPELLENT);
    }
    
    private static boolean isBreeding(final Hoglin hoglin) {
        return hoglin.getBrain().hasMemoryValue(MemoryModuleType.BREED_TARGET);
    }
    
    protected static boolean isPacified(final Hoglin hoglin) {
        return hoglin.getBrain().hasMemoryValue(MemoryModuleType.PACIFIED);
    }
    
    static {
        RETREAT_DURATION = TimeUtil.rangeOfSeconds(5, 20);
        ADULT_FOLLOW_RANGE = UniformInt.of(5, 16);
    }
}
