// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal.axolotl;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import java.util.Optional;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.ai.behavior.PositionTracker;
import java.util.Map;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.behavior.SetWalkTargetFromLookTarget;
import net.minecraft.world.entity.ai.behavior.RandomStroll;
import net.minecraft.world.entity.ai.behavior.GateBehavior;
import com.google.common.collect.ImmutableMap;
import net.minecraft.world.entity.ai.behavior.TryFindWater;
import net.minecraft.world.entity.ai.behavior.StartAttacking;
import java.util.List;
import net.minecraft.world.entity.ai.behavior.RunOne;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.BabyFollowAdult;
import net.minecraft.world.entity.ai.behavior.FollowTemptation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.ai.behavior.AnimalMakeLove;
import net.minecraft.world.entity.ai.behavior.SetEntityLookTargetSometimes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.behavior.CountDownCooldownTicks;
import net.minecraft.world.entity.ai.behavior.MoveToTargetSink;
import net.minecraft.world.entity.ai.behavior.LookAtTargetSink;
import net.minecraft.world.entity.ai.behavior.MeleeAttack;
import net.minecraft.world.entity.ai.behavior.SetWalkTargetFromAttackTargetIfTargetOutOfReach;
import net.minecraft.world.entity.ai.behavior.StopAttackingIfTargetInvalid;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import com.google.common.collect.ImmutableList;
import net.minecraft.world.entity.ai.behavior.EraseMemoryIf;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import com.mojang.datafixers.util.Pair;
import java.util.Set;
import com.google.common.collect.ImmutableSet;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.util.valueproviders.UniformInt;

public class AxolotlAi
{
    private static final UniformInt ADULT_FOLLOW_RANGE;
    private static final float SPEED_MULTIPLIER_WHEN_MAKING_LOVE = 0.2f;
    private static final float SPEED_MULTIPLIER_ON_LAND = 0.15f;
    private static final float SPEED_MULTIPLIER_WHEN_IDLING_IN_WATER = 0.5f;
    private static final float SPEED_MULTIPLIER_WHEN_CHASING_IN_WATER = 0.6f;
    private static final float SPEED_MULTIPLIER_WHEN_FOLLOWING_ADULT_IN_WATER = 0.6f;
    
    protected static Brain<?> makeBrain(final Brain<Axolotl> brain) {
        initCoreActivity(brain);
        initIdleActivity(brain);
        initFightActivity(brain);
        initPlayDeadActivity(brain);
        brain.setCoreActivities(ImmutableSet.of(Activity.CORE));
        brain.setDefaultActivity(Activity.IDLE);
        brain.useDefaultActivity();
        return brain;
    }
    
    private static void initPlayDeadActivity(final Brain<Axolotl> brain) {
        brain.addActivityAndRemoveMemoriesWhenStopped(Activity.PLAY_DEAD, ImmutableList.of((Pair<Integer, ? extends BehaviorControl<? super Axolotl>>)Pair.of(0, new PlayDead()), Pair.of(1, EraseMemoryIf.create(BehaviorUtils::isBreeding, MemoryModuleType.PLAY_DEAD_TICKS))), (Set<Pair<MemoryModuleType<?>, MemoryStatus>>)ImmutableSet.of(Pair.of(MemoryModuleType.PLAY_DEAD_TICKS, MemoryStatus.VALUE_PRESENT)), (Set<MemoryModuleType<?>>)ImmutableSet.of(MemoryModuleType.PLAY_DEAD_TICKS));
    }
    
    private static void initFightActivity(final Brain<Axolotl> brain) {
        brain.addActivityAndRemoveMemoryWhenStopped(Activity.FIGHT, 0, ImmutableList.of((BehaviorControl<? super Axolotl>)StopAttackingIfTargetInvalid.create(Axolotl::onStopAttacking), SetWalkTargetFromAttackTargetIfTargetOutOfReach.create(AxolotlAi::getSpeedModifierChasing), MeleeAttack.create(20), EraseMemoryIf.create(BehaviorUtils::isBreeding, MemoryModuleType.ATTACK_TARGET)), MemoryModuleType.ATTACK_TARGET);
    }
    
    private static void initCoreActivity(final Brain<Axolotl> brain) {
        brain.addActivity(Activity.CORE, 0, ImmutableList.of((BehaviorControl<? super Axolotl>)new LookAtTargetSink(45, 90), new MoveToTargetSink(), ValidatePlayDead.create(), new CountDownCooldownTicks(MemoryModuleType.TEMPTATION_COOLDOWN_TICKS)));
    }
    
    private static void initIdleActivity(final Brain<Axolotl> brain) {
        brain.addActivity(Activity.IDLE, ImmutableList.of((Pair<Integer, ? extends BehaviorControl<? super Axolotl>>)Pair.of(0, SetEntityLookTargetSometimes.create(EntityType.PLAYER, 6.0f, UniformInt.of(30, 60))), Pair.of(1, new AnimalMakeLove(EntityType.AXOLOTL, 0.2f, 2)), Pair.of(2, new RunOne(ImmutableList.of(Pair.of(new FollowTemptation(AxolotlAi::getSpeedModifier), 1), (Pair<FollowTemptation, Integer>)Pair.of(BabyFollowAdult.create(AxolotlAi.ADULT_FOLLOW_RANGE, AxolotlAi::getSpeedModifierFollowingAdult, MemoryModuleType.NEAREST_VISIBLE_ADULT, false), 1)))), Pair.of(3, StartAttacking.create(AxolotlAi::findNearestValidAttackTarget)), Pair.of(3, TryFindWater.create(6, 0.15f)), Pair.of(4, new GateBehavior(ImmutableMap.of(MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT), ImmutableSet.of(), GateBehavior.OrderPolicy.ORDERED, GateBehavior.RunningPolicy.TRY_ALL, ImmutableList.of(Pair.of(RandomStroll.swim(0.5f), 2), (Pair<BehaviorControl<PathfinderMob>, Integer>)Pair.of(RandomStroll.stroll(0.15f, false), 2), (Pair<BehaviorControl<PathfinderMob>, Integer>)Pair.of(SetWalkTargetFromLookTarget.create(AxolotlAi::canSetWalkTargetFromLookTarget, AxolotlAi::getSpeedModifier, 3), 3), (Pair<BehaviorControl<PathfinderMob>, Integer>)Pair.of(BehaviorBuilder.triggerIf(Entity::isInWater), 5), (Pair<BehaviorControl<PathfinderMob>, Integer>)Pair.of(BehaviorBuilder.triggerIf(Entity::onGround), 5))))));
    }
    
    private static boolean canSetWalkTargetFromLookTarget(final LivingEntity entity) {
        final Level level = entity.level();
        final Optional<PositionTracker> memory = entity.getBrain().getMemory(MemoryModuleType.LOOK_TARGET);
        if (memory.isPresent()) {
            final BlockPos blockPos = memory.get().currentBlockPosition();
            return level.isWaterAt(blockPos) == entity.isInWater();
        }
        return false;
    }
    
    public static void updateActivity(final Axolotl axolotl) {
        final Brain<Axolotl> brain = axolotl.getBrain();
        final Activity activity = brain.getActiveNonCoreActivity().orElse(null);
        if (activity != Activity.PLAY_DEAD) {
            brain.setActiveActivityToFirstValid(ImmutableList.of(Activity.PLAY_DEAD, Activity.FIGHT, Activity.IDLE));
            if (activity == Activity.FIGHT && brain.getActiveNonCoreActivity().orElse(null) != Activity.FIGHT) {
                brain.setMemoryWithExpiry(MemoryModuleType.HAS_HUNTING_COOLDOWN, true, 2400L);
            }
        }
    }
    
    private static float getSpeedModifierChasing(final LivingEntity entity) {
        return entity.isInWater() ? 0.6f : 0.15f;
    }
    
    private static float getSpeedModifierFollowingAdult(final LivingEntity entity) {
        return entity.isInWater() ? 0.6f : 0.15f;
    }
    
    private static float getSpeedModifier(final LivingEntity entity) {
        return entity.isInWater() ? 0.5f : 0.15f;
    }
    
    private static Optional<? extends LivingEntity> findNearestValidAttackTarget(final ServerLevel level, final Axolotl axolotl) {
        return BehaviorUtils.isBreeding(axolotl) ? Optional.empty() : axolotl.getBrain().getMemory(MemoryModuleType.NEAREST_ATTACKABLE);
    }
    
    static {
        ADULT_FOLLOW_RANGE = UniformInt.of(5, 16);
    }
}
