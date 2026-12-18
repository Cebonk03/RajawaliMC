// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal.happyghast;

import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.ai.sensing.NearestLivingEntitySensor;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import java.util.List;
import net.minecraft.world.entity.ai.behavior.RunOne;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.behavior.SetWalkTargetFromLookTarget;
import net.minecraft.world.entity.ai.behavior.RandomStroll;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.BabyFollowAdult;
import com.mojang.datafixers.util.Pair;
import net.minecraft.world.entity.ai.behavior.FollowTemptation;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.behavior.CountDownCooldownTicks;
import net.minecraft.world.entity.ai.behavior.MoveToTargetSink;
import net.minecraft.world.entity.ai.behavior.LookAtTargetSink;
import net.minecraft.world.entity.ai.behavior.AnimalPanic;
import net.minecraft.world.entity.ai.behavior.Swim;
import java.util.Set;
import net.minecraft.world.entity.schedule.Activity;
import java.util.Collection;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.sensing.SensorType;
import com.google.common.collect.ImmutableList;
import net.minecraft.util.valueproviders.UniformInt;

public class HappyGhastAi
{
    private static final float SPEED_MULTIPLIER_WHEN_IDLING = 1.0f;
    private static final float SPEED_MULTIPLIER_WHEN_TEMPTED = 1.25f;
    private static final float SPEED_MULTIPLIER_WHEN_FOLLOWING_ADULT = 1.1f;
    private static final double BABY_GHAST_CLOSE_ENOUGH_DIST = 3.0;
    private static final UniformInt ADULT_FOLLOW_RANGE;
    private static final ImmutableList<SensorType<? extends Sensor<? super HappyGhast>>> SENSOR_TYPES;
    private static final ImmutableList<MemoryModuleType<?>> MEMORY_TYPES;
    
    public static Brain.Provider<HappyGhast> brainProvider() {
        return Brain.provider((Collection<? extends MemoryModuleType<?>>)HappyGhastAi.MEMORY_TYPES, (Collection<? extends SensorType<? extends Sensor<? super HappyGhast>>>)HappyGhastAi.SENSOR_TYPES);
    }
    
    protected static Brain<?> makeBrain(final Brain<HappyGhast> brain) {
        initCoreActivity(brain);
        initIdleActivity(brain);
        initPanicActivity(brain);
        brain.setCoreActivities(Set.of(Activity.CORE));
        brain.setDefaultActivity(Activity.IDLE);
        brain.useDefaultActivity();
        return brain;
    }
    
    private static void initCoreActivity(final Brain<HappyGhast> brain) {
        brain.addActivity(Activity.CORE, 0, ImmutableList.of((BehaviorControl<? super HappyGhast>)new Swim(0.8f), (BehaviorControl<? super HappyGhast>)new AnimalPanic(2.0f, 0), new LookAtTargetSink(45, 90), new MoveToTargetSink(), new CountDownCooldownTicks(MemoryModuleType.TEMPTATION_COOLDOWN_TICKS)));
    }
    
    private static void initIdleActivity(final Brain<HappyGhast> brain) {
        brain.addActivity(Activity.IDLE, ImmutableList.of((Pair<Integer, ? extends BehaviorControl<? super HappyGhast>>)Pair.of(1, new FollowTemptation(livingEntity -> 1.25f, livingEntity -> 3.0, true)), Pair.of(2, BabyFollowAdult.create(HappyGhastAi.ADULT_FOLLOW_RANGE, livingEntity -> 1.1f, (MemoryModuleType<? extends LivingEntity>)MemoryModuleType.NEAREST_VISIBLE_PLAYER, true)), Pair.of(3, BabyFollowAdult.create(HappyGhastAi.ADULT_FOLLOW_RANGE, livingEntity -> 1.1f, (MemoryModuleType<? extends LivingEntity>)MemoryModuleType.NEAREST_VISIBLE_ADULT, true)), Pair.of(4, new RunOne(ImmutableList.of(Pair.of(RandomStroll.fly(1.0f), 1), (Pair<BehaviorControl<PathfinderMob>, Integer>)Pair.of(SetWalkTargetFromLookTarget.create(1.0f, 3), 1))))));
    }
    
    private static void initPanicActivity(final Brain<HappyGhast> brain) {
        brain.addActivityWithConditions(Activity.PANIC, ImmutableList.of(), Set.of((Pair<MemoryModuleType<?>, MemoryStatus>)Pair.of(MemoryModuleType.IS_PANICKING, MemoryStatus.VALUE_PRESENT)));
    }
    
    public static void updateActivity(final HappyGhast happyGhast) {
        happyGhast.getBrain().setActiveActivityToFirstValid(ImmutableList.of(Activity.PANIC, Activity.IDLE));
    }
    
    static {
        ADULT_FOLLOW_RANGE = UniformInt.of(3, 16);
        SENSOR_TYPES = ImmutableList.of(SensorType.NEAREST_LIVING_ENTITIES, (SensorType<NearestLivingEntitySensor<LivingEntity>>)SensorType.HURT_BY, (SensorType<NearestLivingEntitySensor<LivingEntity>>)SensorType.HAPPY_GHAST_TEMPTATIONS, (SensorType<NearestLivingEntitySensor<LivingEntity>>)SensorType.NEAREST_ADULT_ANY_TYPE, (SensorType<NearestLivingEntitySensor<LivingEntity>>)SensorType.NEAREST_PLAYERS);
        MEMORY_TYPES = ImmutableList.of(MemoryModuleType.WALK_TARGET, (MemoryModuleType<WalkTarget>)MemoryModuleType.LOOK_TARGET, (MemoryModuleType<WalkTarget>)MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE, (MemoryModuleType<WalkTarget>)MemoryModuleType.PATH, (MemoryModuleType<WalkTarget>)MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES, (MemoryModuleType<WalkTarget>)MemoryModuleType.TEMPTING_PLAYER, (MemoryModuleType<WalkTarget>)MemoryModuleType.TEMPTATION_COOLDOWN_TICKS, (MemoryModuleType<WalkTarget>)MemoryModuleType.IS_TEMPTED, (MemoryModuleType<WalkTarget>)MemoryModuleType.BREED_TARGET, (MemoryModuleType<WalkTarget>)MemoryModuleType.IS_PANICKING, (MemoryModuleType<WalkTarget>)MemoryModuleType.HURT_BY, (MemoryModuleType<WalkTarget>)MemoryModuleType.NEAREST_VISIBLE_ADULT, MemoryModuleType.NEAREST_PLAYERS, MemoryModuleType.NEAREST_VISIBLE_PLAYER, MemoryModuleType.NEAREST_VISIBLE_ATTACKABLE_PLAYER, MemoryModuleType.NEAREST_VISIBLE_ATTACKABLE_PLAYERS);
    }
}
