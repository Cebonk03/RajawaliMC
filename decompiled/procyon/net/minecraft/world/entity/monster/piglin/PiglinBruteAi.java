// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.monster.piglin;

import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.StrollAroundPoi;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.behavior.StrollToPoi;
import net.minecraft.world.entity.ai.behavior.InteractWith;
import net.minecraft.world.entity.ai.behavior.RandomStroll;
import java.util.List;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.OneShot;
import net.minecraft.world.entity.ai.behavior.DoNothing;
import com.mojang.datafixers.util.Pair;
import net.minecraft.world.entity.ai.behavior.SetEntityLookTarget;
import net.minecraft.world.entity.ai.behavior.RunOne;
import net.minecraft.world.entity.ai.behavior.MeleeAttack;
import net.minecraft.world.entity.ai.behavior.SetWalkTargetFromAttackTargetIfTargetOutOfReach;
import net.minecraft.world.entity.ai.behavior.StopAttackingIfTargetInvalid;
import net.minecraft.world.entity.ai.behavior.SetLookAndInteract;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.behavior.StartAttacking;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import com.google.common.collect.ImmutableList;
import net.minecraft.world.entity.ai.behavior.StopBeingAngryIfTargetDead;
import net.minecraft.world.entity.ai.behavior.InteractWithDoor;
import net.minecraft.world.entity.ai.behavior.MoveToTargetSink;
import net.minecraft.world.entity.ai.behavior.LookAtTargetSink;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.core.GlobalPos;
import java.util.Set;
import com.google.common.collect.ImmutableSet;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.entity.ai.Brain;

public class PiglinBruteAi
{
    private static final int ANGER_DURATION = 600;
    private static final int MELEE_ATTACK_COOLDOWN = 20;
    private static final double ACTIVITY_SOUND_LIKELIHOOD_PER_TICK = 0.0125;
    private static final int MAX_LOOK_DIST = 8;
    private static final int INTERACTION_RANGE = 8;
    private static final float SPEED_MULTIPLIER_WHEN_IDLING = 0.6f;
    private static final int HOME_CLOSE_ENOUGH_DISTANCE = 2;
    private static final int HOME_TOO_FAR_DISTANCE = 100;
    private static final int HOME_STROLL_AROUND_DISTANCE = 5;
    
    protected static Brain<?> makeBrain(final PiglinBrute piglinBrute, final Brain<PiglinBrute> brain) {
        initCoreActivity(piglinBrute, brain);
        initIdleActivity(piglinBrute, brain);
        initFightActivity(piglinBrute, brain);
        brain.setCoreActivities(ImmutableSet.of(Activity.CORE));
        brain.setDefaultActivity(Activity.IDLE);
        brain.useDefaultActivity();
        return brain;
    }
    
    protected static void initMemories(final PiglinBrute piglinBrute) {
        final GlobalPos globalPos = GlobalPos.of(piglinBrute.level().dimension(), piglinBrute.blockPosition());
        piglinBrute.getBrain().setMemory(MemoryModuleType.HOME, globalPos);
    }
    
    private static void initCoreActivity(final PiglinBrute piglinBrute, final Brain<PiglinBrute> brain) {
        brain.addActivity(Activity.CORE, 0, ImmutableList.of((BehaviorControl<? super PiglinBrute>)new LookAtTargetSink(45, 90), new MoveToTargetSink(), InteractWithDoor.create(), StopBeingAngryIfTargetDead.create()));
    }
    
    private static void initIdleActivity(final PiglinBrute piglinBrute, final Brain<PiglinBrute> brain) {
        brain.addActivity(Activity.IDLE, 10, ImmutableList.of((BehaviorControl<? super PiglinBrute>)StartAttacking.create(PiglinBruteAi::findNearestValidAttackTarget), createIdleLookBehaviors(), createIdleMovementBehaviors(), SetLookAndInteract.create(EntityType.PLAYER, 4)));
    }
    
    private static void initFightActivity(final PiglinBrute piglinBrute, final Brain<PiglinBrute> brain) {
        brain.addActivityAndRemoveMemoryWhenStopped(Activity.FIGHT, 10, ImmutableList.of(StopAttackingIfTargetInvalid.create((level, entity) -> !isNearestValidAttackTarget(level, piglinBrute, entity)), SetWalkTargetFromAttackTargetIfTargetOutOfReach.create(1.0f), MeleeAttack.create(20)), MemoryModuleType.ATTACK_TARGET);
    }
    
    private static RunOne<PiglinBrute> createIdleLookBehaviors() {
        return new RunOne<PiglinBrute>((List<Pair<? extends BehaviorControl<? super PiglinBrute>, Integer>>)ImmutableList.of(Pair.of(SetEntityLookTarget.create(EntityType.PLAYER, 8.0f), 1), Pair.of(SetEntityLookTarget.create(EntityType.PIGLIN, 8.0f), 1), Pair.of(SetEntityLookTarget.create(EntityType.PIGLIN_BRUTE, 8.0f), 1), Pair.of(SetEntityLookTarget.create(8.0f), 1), (Pair<OneShot<LivingEntity>, Integer>)Pair.of(new DoNothing(30, 60), 1)));
    }
    
    private static RunOne<PiglinBrute> createIdleMovementBehaviors() {
        return new RunOne<PiglinBrute>((List<Pair<? extends BehaviorControl<? super PiglinBrute>, Integer>>)ImmutableList.of(Pair.of(RandomStroll.stroll(0.6f), 2), (Pair<OneShot<PathfinderMob>, Integer>)Pair.of(InteractWith.of(EntityType.PIGLIN, 8, MemoryModuleType.INTERACTION_TARGET, 0.6f, 2), 2), (Pair<OneShot<PathfinderMob>, Integer>)Pair.of(InteractWith.of(EntityType.PIGLIN_BRUTE, 8, MemoryModuleType.INTERACTION_TARGET, 0.6f, 2), 2), Pair.of(StrollToPoi.create(MemoryModuleType.HOME, 0.6f, 2, 100), 2), Pair.of(StrollAroundPoi.create(MemoryModuleType.HOME, 0.6f, 5), 2), (Pair<OneShot<PathfinderMob>, Integer>)Pair.of(new DoNothing(30, 60), 1)));
    }
    
    protected static void updateActivity(final PiglinBrute piglinBrute) {
        final Brain<PiglinBrute> brain = piglinBrute.getBrain();
        final Activity activity = brain.getActiveNonCoreActivity().orElse(null);
        brain.setActiveActivityToFirstValid(ImmutableList.of(Activity.FIGHT, Activity.IDLE));
        final Activity activity2 = brain.getActiveNonCoreActivity().orElse(null);
        if (activity != activity2) {
            playActivitySound(piglinBrute);
        }
        piglinBrute.setAggressive(brain.hasMemoryValue(MemoryModuleType.ATTACK_TARGET));
    }
    
    private static boolean isNearestValidAttackTarget(final ServerLevel level, final AbstractPiglin piglin, final LivingEntity entity) {
        return findNearestValidAttackTarget(level, piglin).filter(entity1 -> entity1 == entity).isPresent();
    }
    
    private static Optional<? extends LivingEntity> findNearestValidAttackTarget(final ServerLevel level, final AbstractPiglin piglin) {
        final Optional<LivingEntity> livingEntityFromUuidMemory = BehaviorUtils.getLivingEntityFromUUIDMemory(piglin, MemoryModuleType.ANGRY_AT);
        if (livingEntityFromUuidMemory.isPresent() && Sensor.isEntityAttackableIgnoringLineOfSight(level, piglin, livingEntityFromUuidMemory.get())) {
            return livingEntityFromUuidMemory;
        }
        final Optional<? extends LivingEntity> memory = piglin.getBrain().getMemory((MemoryModuleType<? extends LivingEntity>)MemoryModuleType.NEAREST_VISIBLE_ATTACKABLE_PLAYER);
        return memory.isPresent() ? memory : piglin.getBrain().getMemory(MemoryModuleType.NEAREST_VISIBLE_NEMESIS);
    }
    
    protected static void wasHurtBy(final ServerLevel level, final PiglinBrute piglinBrute, final LivingEntity entity) {
        if (!(entity instanceof AbstractPiglin)) {
            PiglinAi.maybeRetaliate(level, piglinBrute, entity);
        }
    }
    
    protected static void setAngerTarget(final PiglinBrute piglinBrute, final LivingEntity angerTarget) {
        piglinBrute.getBrain().eraseMemory(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE);
        piglinBrute.getBrain().setMemoryWithExpiry(MemoryModuleType.ANGRY_AT, angerTarget.getUUID(), 600L);
    }
    
    protected static void maybePlayActivitySound(final PiglinBrute piglinBrute) {
        if (piglinBrute.level().random.nextFloat() < 0.0125) {
            playActivitySound(piglinBrute);
        }
    }
    
    private static void playActivitySound(final PiglinBrute piglinBrute) {
        piglinBrute.getBrain().getActiveNonCoreActivity().ifPresent(activity -> {
            if (activity == Activity.FIGHT) {
                piglinBrute.playAngrySound();
            }
        });
    }
}
