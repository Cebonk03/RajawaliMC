// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal.camel;

import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.AnimalPanic;
import net.minecraft.world.entity.ai.sensing.NearestLivingEntitySensor;
import java.util.Map;
import net.minecraft.world.entity.ai.behavior.DoNothing;
import net.minecraft.world.entity.ai.behavior.SetWalkTargetFromLookTarget;
import net.minecraft.world.entity.ai.behavior.RandomStroll;
import com.google.common.collect.ImmutableMap;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.entity.ai.behavior.RandomLookAround;
import java.util.List;
import net.minecraft.world.entity.ai.behavior.RunOne;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.OneShot;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.behavior.BabyFollowAdult;
import java.util.function.Predicate;
import net.minecraft.world.entity.ai.behavior.FollowTemptation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.ai.behavior.AnimalMakeLove;
import com.mojang.datafixers.util.Pair;
import net.minecraft.world.entity.ai.behavior.SetEntityLookTargetSometimes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.behavior.CountDownCooldownTicks;
import net.minecraft.world.entity.ai.behavior.MoveToTargetSink;
import net.minecraft.world.entity.ai.behavior.LookAtTargetSink;
import net.minecraft.world.entity.ai.behavior.Swim;
import java.util.Set;
import com.google.common.collect.ImmutableSet;
import net.minecraft.world.entity.schedule.Activity;
import java.util.Collection;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.sensing.SensorType;
import com.google.common.collect.ImmutableList;
import net.minecraft.util.valueproviders.UniformInt;

public class CamelAi
{
    private static final float SPEED_MULTIPLIER_WHEN_PANICKING = 4.0f;
    private static final float SPEED_MULTIPLIER_WHEN_IDLING = 2.0f;
    private static final float SPEED_MULTIPLIER_WHEN_TEMPTED = 2.5f;
    private static final float SPEED_MULTIPLIER_WHEN_FOLLOWING_ADULT = 2.5f;
    private static final float SPEED_MULTIPLIER_WHEN_MAKING_LOVE = 1.0f;
    private static final UniformInt ADULT_FOLLOW_RANGE;
    private static final ImmutableList<SensorType<? extends Sensor<? super Camel>>> SENSOR_TYPES;
    private static final ImmutableList<MemoryModuleType<?>> MEMORY_TYPES;
    
    protected static void initMemories(final Camel camel, final RandomSource random) {
    }
    
    public static Brain.Provider<Camel> brainProvider() {
        return Brain.provider((Collection<? extends MemoryModuleType<?>>)CamelAi.MEMORY_TYPES, (Collection<? extends SensorType<? extends Sensor<? super Camel>>>)CamelAi.SENSOR_TYPES);
    }
    
    protected static Brain<?> makeBrain(final Brain<Camel> brain) {
        initCoreActivity(brain);
        initIdleActivity(brain);
        brain.setCoreActivities(ImmutableSet.of(Activity.CORE));
        brain.setDefaultActivity(Activity.IDLE);
        brain.useDefaultActivity();
        return brain;
    }
    
    private static void initCoreActivity(final Brain<Camel> brain) {
        brain.addActivity(Activity.CORE, 0, ImmutableList.of(new Swim(0.8f), new CamelPanic(4.0f), new LookAtTargetSink(45, 90), new MoveToTargetSink(), new CountDownCooldownTicks(MemoryModuleType.TEMPTATION_COOLDOWN_TICKS), new CountDownCooldownTicks(MemoryModuleType.GAZE_COOLDOWN_TICKS)));
    }
    
    private static void initIdleActivity(final Brain<Camel> brain) {
        brain.addActivity(Activity.IDLE, ImmutableList.of((Pair<Integer, ? extends BehaviorControl<? super Camel>>)Pair.of(0, SetEntityLookTargetSometimes.create(EntityType.PLAYER, 6.0f, UniformInt.of(30, 60))), Pair.of(1, new AnimalMakeLove(EntityType.CAMEL)), Pair.of(2, new RunOne(ImmutableList.of(Pair.of(new FollowTemptation(livingEntity -> 2.5f, livingEntity -> livingEntity.isBaby() ? 2.5 : 3.5), 1), (Pair<FollowTemptation, Integer>)Pair.of(BehaviorBuilder.triggerIf(Predicate.not(Camel::refuseToMove), BabyFollowAdult.create(CamelAi.ADULT_FOLLOW_RANGE, 2.5f)), 1)))), Pair.of(3, new RandomLookAround(UniformInt.of(150, 250), 30.0f, 0.0f, 0.0f)), Pair.of(4, new RunOne(ImmutableMap.of(MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT), ImmutableList.of(Pair.of(BehaviorBuilder.triggerIf(Predicate.not(Camel::refuseToMove), (OneShot<? super LivingEntity>)RandomStroll.stroll(2.0f)), 1), Pair.of(BehaviorBuilder.triggerIf(Predicate.not(Camel::refuseToMove), SetWalkTargetFromLookTarget.create(2.0f, 3)), 1), (Pair<OneShot<LivingEntity>, Integer>)Pair.of(new RandomSitting(20), 1), (Pair<OneShot<LivingEntity>, Integer>)Pair.of(new DoNothing(30, 60), 1))))));
    }
    
    public static void updateActivity(final Camel camel) {
        camel.getBrain().setActiveActivityToFirstValid(ImmutableList.of(Activity.IDLE));
    }
    
    static {
        ADULT_FOLLOW_RANGE = UniformInt.of(5, 16);
        SENSOR_TYPES = ImmutableList.of(SensorType.NEAREST_LIVING_ENTITIES, (SensorType<NearestLivingEntitySensor<LivingEntity>>)SensorType.HURT_BY, (SensorType<NearestLivingEntitySensor<LivingEntity>>)SensorType.CAMEL_TEMPTATIONS, (SensorType<NearestLivingEntitySensor<LivingEntity>>)SensorType.NEAREST_ADULT);
        MEMORY_TYPES = ImmutableList.of(MemoryModuleType.IS_PANICKING, (MemoryModuleType<Boolean>)MemoryModuleType.HURT_BY, (MemoryModuleType<Boolean>)MemoryModuleType.HURT_BY_ENTITY, (MemoryModuleType<Boolean>)MemoryModuleType.WALK_TARGET, (MemoryModuleType<Boolean>)MemoryModuleType.LOOK_TARGET, (MemoryModuleType<Boolean>)MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE, (MemoryModuleType<Boolean>)MemoryModuleType.PATH, (MemoryModuleType<Boolean>)MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES, (MemoryModuleType<Boolean>)MemoryModuleType.TEMPTING_PLAYER, (MemoryModuleType<Boolean>)MemoryModuleType.TEMPTATION_COOLDOWN_TICKS, (MemoryModuleType<Boolean>)MemoryModuleType.GAZE_COOLDOWN_TICKS, MemoryModuleType.IS_TEMPTED, MemoryModuleType.BREED_TARGET, MemoryModuleType.NEAREST_VISIBLE_ADULT);
    }
    
    public static class CamelPanic extends AnimalPanic<Camel>
    {
        public CamelPanic(final float speedMultiplier) {
            super(speedMultiplier);
        }
        
        @Override
        protected boolean checkExtraStartConditions(final ServerLevel level, final Camel owner) {
            return super.checkExtraStartConditions(level, owner) && !owner.isMobControlled();
        }
        
        @Override
        protected void start(final ServerLevel level, final Camel entity, final long gameTime) {
            entity.standUpInstantly();
            super.start(level, entity, gameTime);
        }
    }
    
    public static class RandomSitting extends Behavior<Camel>
    {
        private final int minimalPoseTicks;
        
        public RandomSitting(final int minimalPoseSeconds) {
            super(ImmutableMap.of());
            this.minimalPoseTicks = minimalPoseSeconds * 20;
        }
        
        @Override
        protected boolean checkExtraStartConditions(final ServerLevel level, final Camel owner) {
            return !owner.isInWater() && owner.getPoseTime() >= this.minimalPoseTicks && !owner.isLeashed() && owner.onGround() && !owner.hasControllingPassenger() && owner.canCamelChangePose();
        }
        
        @Override
        protected void start(final ServerLevel level, final Camel entity, final long gameTime) {
            if (entity.isCamelSitting()) {
                entity.standUp();
            }
            else if (!entity.isPanicking()) {
                entity.sitDown();
            }
        }
    }
}
