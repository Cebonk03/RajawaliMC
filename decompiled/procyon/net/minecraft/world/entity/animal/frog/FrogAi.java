// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal.frog;

import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import java.util.function.Predicate;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.ai.behavior.LongJumpToRandomPos;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.level.pathfinder.PathfindingContext;
import net.minecraft.world.entity.Mob;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.behavior.StopAttackingIfTargetInvalid;
import net.minecraft.world.entity.player.Player;
import java.util.function.BiPredicate;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.ai.behavior.LongJumpToPreferredBlock;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.ai.behavior.LongJumpMidJump;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.behavior.TryLaySpawnOnWaterNearLand;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.entity.ai.behavior.TryFindLandNearWater;
import net.minecraft.world.entity.ai.behavior.GateBehavior;
import java.util.List;
import java.util.Map;
import net.minecraft.world.entity.ai.behavior.RunOne;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.behavior.OneShot;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.behavior.Croak;
import net.minecraft.world.entity.ai.behavior.SetWalkTargetFromLookTarget;
import net.minecraft.world.entity.ai.behavior.RandomStroll;
import com.google.common.collect.ImmutableMap;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.behavior.TryFindLand;
import net.minecraft.world.entity.ai.behavior.StartAttacking;
import net.minecraft.world.entity.ai.behavior.FollowTemptation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.ai.behavior.AnimalMakeLove;
import com.mojang.datafixers.util.Pair;
import net.minecraft.world.entity.ai.behavior.SetEntityLookTargetSometimes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import com.google.common.collect.ImmutableList;
import net.minecraft.world.entity.ai.behavior.CountDownCooldownTicks;
import net.minecraft.world.entity.ai.behavior.MoveToTargetSink;
import net.minecraft.world.entity.ai.behavior.LookAtTargetSink;
import net.minecraft.world.entity.ai.behavior.AnimalPanic;
import java.util.Set;
import com.google.common.collect.ImmutableSet;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.UniformInt;

public class FrogAi
{
    private static final float SPEED_MULTIPLIER_WHEN_PANICKING = 2.0f;
    private static final float SPEED_MULTIPLIER_WHEN_IDLING = 1.0f;
    private static final float SPEED_MULTIPLIER_ON_LAND = 1.0f;
    private static final float SPEED_MULTIPLIER_IN_WATER = 0.75f;
    private static final UniformInt TIME_BETWEEN_LONG_JUMPS;
    private static final int MAX_LONG_JUMP_HEIGHT = 2;
    private static final int MAX_LONG_JUMP_WIDTH = 4;
    private static final float MAX_JUMP_VELOCITY_MULTIPLIER = 3.5714288f;
    private static final float SPEED_MULTIPLIER_WHEN_TEMPTED = 1.25f;
    
    protected static void initMemories(final Frog frog, final RandomSource random) {
        frog.getBrain().setMemory(MemoryModuleType.LONG_JUMP_COOLDOWN_TICKS, FrogAi.TIME_BETWEEN_LONG_JUMPS.sample(random));
    }
    
    protected static Brain<?> makeBrain(final Brain<Frog> brain) {
        initCoreActivity(brain);
        initIdleActivity(brain);
        initSwimActivity(brain);
        initLaySpawnActivity(brain);
        initTongueActivity(brain);
        initJumpActivity(brain);
        brain.setCoreActivities(ImmutableSet.of(Activity.CORE));
        brain.setDefaultActivity(Activity.IDLE);
        brain.useDefaultActivity();
        return brain;
    }
    
    private static void initCoreActivity(final Brain<Frog> brain) {
        brain.addActivity(Activity.CORE, 0, ImmutableList.of(new AnimalPanic(2.0f), new LookAtTargetSink(45, 90), new MoveToTargetSink(), new CountDownCooldownTicks(MemoryModuleType.TEMPTATION_COOLDOWN_TICKS), new CountDownCooldownTicks(MemoryModuleType.LONG_JUMP_COOLDOWN_TICKS)));
    }
    
    private static void initIdleActivity(final Brain<Frog> brain) {
        brain.addActivityWithConditions(Activity.IDLE, ImmutableList.of((Pair<Integer, ? extends BehaviorControl<? super Frog>>)Pair.of(0, SetEntityLookTargetSometimes.create(EntityType.PLAYER, 6.0f, UniformInt.of(30, 60))), Pair.of(0, new AnimalMakeLove(EntityType.FROG)), Pair.of(1, new FollowTemptation(livingEntity -> 1.25f)), Pair.of(2, StartAttacking.create((level, mob) -> canAttack(mob), (level, mob) -> mob.getBrain().getMemory(MemoryModuleType.NEAREST_ATTACKABLE))), Pair.of(3, TryFindLand.create(6, 1.0f)), Pair.of(4, new RunOne(ImmutableMap.of(MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT), ImmutableList.of(Pair.of(RandomStroll.stroll(1.0f), 1), (Pair<OneShot<PathfinderMob>, Integer>)Pair.of(SetWalkTargetFromLookTarget.create(1.0f, 3), 1), (Pair<OneShot<PathfinderMob>, Integer>)Pair.of(new Croak(), 3), (Pair<OneShot<PathfinderMob>, Integer>)Pair.of(BehaviorBuilder.triggerIf(Entity::onGround), 2))))), (Set<Pair<MemoryModuleType<?>, MemoryStatus>>)ImmutableSet.of(Pair.of(MemoryModuleType.LONG_JUMP_MID_JUMP, MemoryStatus.VALUE_ABSENT), (Pair<MemoryModuleType<Boolean>, MemoryStatus>)Pair.of(MemoryModuleType.IS_IN_WATER, MemoryStatus.VALUE_ABSENT)));
    }
    
    private static void initSwimActivity(final Brain<Frog> brain) {
        brain.addActivityWithConditions(Activity.SWIM, ImmutableList.of((Pair<Integer, ? extends BehaviorControl<? super Frog>>)Pair.of(0, SetEntityLookTargetSometimes.create(EntityType.PLAYER, 6.0f, UniformInt.of(30, 60))), Pair.of(1, new FollowTemptation(livingEntity -> 1.25f)), Pair.of(2, StartAttacking.create((level, mob) -> canAttack(mob), (level, mob) -> mob.getBrain().getMemory(MemoryModuleType.NEAREST_ATTACKABLE))), Pair.of(3, TryFindLand.create(8, 1.5f)), Pair.of(5, new GateBehavior(ImmutableMap.of(MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT), ImmutableSet.of(), GateBehavior.OrderPolicy.ORDERED, GateBehavior.RunningPolicy.TRY_ALL, ImmutableList.of(Pair.of(RandomStroll.swim(0.75f), 1), (Pair<BehaviorControl<PathfinderMob>, Integer>)Pair.of(RandomStroll.stroll(1.0f, true), 1), (Pair<BehaviorControl<PathfinderMob>, Integer>)Pair.of(SetWalkTargetFromLookTarget.create(1.0f, 3), 1), (Pair<BehaviorControl<PathfinderMob>, Integer>)Pair.of(BehaviorBuilder.triggerIf(Entity::isInWater), 5))))), (Set<Pair<MemoryModuleType<?>, MemoryStatus>>)ImmutableSet.of(Pair.of(MemoryModuleType.LONG_JUMP_MID_JUMP, MemoryStatus.VALUE_ABSENT), (Pair<MemoryModuleType<Boolean>, MemoryStatus>)Pair.of(MemoryModuleType.IS_IN_WATER, MemoryStatus.VALUE_PRESENT)));
    }
    
    private static void initLaySpawnActivity(final Brain<Frog> brain) {
        brain.addActivityWithConditions(Activity.LAY_SPAWN, ImmutableList.of((Pair<Integer, ? extends BehaviorControl<? super Frog>>)Pair.of(0, SetEntityLookTargetSometimes.create(EntityType.PLAYER, 6.0f, UniformInt.of(30, 60))), Pair.of(1, StartAttacking.create((level, mob) -> canAttack(mob), (level, mob) -> mob.getBrain().getMemory(MemoryModuleType.NEAREST_ATTACKABLE))), Pair.of(2, TryFindLandNearWater.create(8, 1.0f)), Pair.of(3, TryLaySpawnOnWaterNearLand.create(Blocks.FROGSPAWN)), Pair.of(4, new RunOne(ImmutableList.of(Pair.of(RandomStroll.stroll(1.0f), 2), (Pair<OneShot<PathfinderMob>, Integer>)Pair.of(SetWalkTargetFromLookTarget.create(1.0f, 3), 1), (Pair<OneShot<PathfinderMob>, Integer>)Pair.of(new Croak(), 2), (Pair<OneShot<PathfinderMob>, Integer>)Pair.of(BehaviorBuilder.triggerIf(Entity::onGround), 1))))), (Set<Pair<MemoryModuleType<?>, MemoryStatus>>)ImmutableSet.of(Pair.of(MemoryModuleType.LONG_JUMP_MID_JUMP, MemoryStatus.VALUE_ABSENT), (Pair<MemoryModuleType<Boolean>, MemoryStatus>)Pair.of(MemoryModuleType.IS_PREGNANT, MemoryStatus.VALUE_PRESENT)));
    }
    
    private static void initJumpActivity(final Brain<Frog> brain) {
        brain.addActivityWithConditions(Activity.LONG_JUMP, ImmutableList.of((Pair<Integer, ? extends BehaviorControl<? super Frog>>)Pair.of(0, new LongJumpMidJump(FrogAi.TIME_BETWEEN_LONG_JUMPS, SoundEvents.FROG_STEP)), Pair.of(1, new LongJumpToPreferredBlock(FrogAi.TIME_BETWEEN_LONG_JUMPS, 2, 4, 3.5714288f, frog -> SoundEvents.FROG_LONG_JUMP, BlockTags.FROG_PREFER_JUMP_TO, 0.5f, FrogAi::isAcceptableLandingSpot))), (Set<Pair<MemoryModuleType<?>, MemoryStatus>>)ImmutableSet.of(Pair.of(MemoryModuleType.TEMPTING_PLAYER, MemoryStatus.VALUE_ABSENT), (Pair<MemoryModuleType<Player>, MemoryStatus>)Pair.of(MemoryModuleType.BREED_TARGET, MemoryStatus.VALUE_ABSENT), (Pair<MemoryModuleType<Player>, MemoryStatus>)Pair.of(MemoryModuleType.LONG_JUMP_COOLDOWN_TICKS, MemoryStatus.VALUE_ABSENT), (Pair<MemoryModuleType<Player>, MemoryStatus>)Pair.of(MemoryModuleType.IS_IN_WATER, MemoryStatus.VALUE_ABSENT)));
    }
    
    private static void initTongueActivity(final Brain<Frog> brain) {
        brain.addActivityAndRemoveMemoryWhenStopped(Activity.TONGUE, 0, ImmutableList.of((BehaviorControl<? super Frog>)StopAttackingIfTargetInvalid.create(), new ShootTongue(SoundEvents.FROG_TONGUE, SoundEvents.FROG_EAT)), MemoryModuleType.ATTACK_TARGET);
    }
    
    private static <E extends Mob> boolean isAcceptableLandingSpot(final E mob, final BlockPos pos) {
        final Level level = mob.level();
        final BlockPos blockPos = pos.below();
        if (!level.getFluidState(pos).isEmpty() || !level.getFluidState(blockPos).isEmpty() || !level.getFluidState(pos.above()).isEmpty()) {
            return false;
        }
        final BlockState blockState = level.getBlockState(pos);
        final BlockState blockState2 = level.getBlockState(blockPos);
        if (!blockState.is(BlockTags.FROG_PREFER_JUMP_TO) && !blockState2.is(BlockTags.FROG_PREFER_JUMP_TO)) {
            final PathfindingContext pathfindingContext = new PathfindingContext(mob.level(), mob);
            final PathType pathTypeStatic = WalkNodeEvaluator.getPathTypeStatic(pathfindingContext, pos.mutable());
            final PathType pathTypeStatic2 = WalkNodeEvaluator.getPathTypeStatic(pathfindingContext, blockPos.mutable());
            return pathTypeStatic == PathType.TRAPDOOR || (blockState.isAir() && pathTypeStatic2 == PathType.TRAPDOOR) || LongJumpToRandomPos.defaultAcceptableLandingSpot(mob, pos);
        }
        return true;
    }
    
    private static boolean canAttack(final Frog frog) {
        return !BehaviorUtils.isBreeding(frog);
    }
    
    public static void updateActivity(final Frog frog) {
        frog.getBrain().setActiveActivityToFirstValid(ImmutableList.of(Activity.TONGUE, Activity.LAY_SPAWN, Activity.LONG_JUMP, Activity.SWIM, Activity.IDLE));
    }
    
    public static Predicate<ItemStack> getTemptations() {
        return itemStack -> itemStack.is(ItemTags.FROG_FOOD);
    }
    
    static {
        TIME_BETWEEN_LONG_JUMPS = UniformInt.of(100, 140);
    }
}
