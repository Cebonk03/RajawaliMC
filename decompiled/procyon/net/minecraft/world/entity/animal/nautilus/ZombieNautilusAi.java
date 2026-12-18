// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal.nautilus;

import net.minecraft.world.entity.ai.behavior.PositionTracker;
import net.minecraft.world.entity.ai.sensing.NearestLivingEntitySensor;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.ChargeAttack;
import net.minecraft.sounds.SoundEvents;
import java.util.List;
import java.util.Map;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.behavior.SetWalkTargetFromLookTarget;
import net.minecraft.world.entity.ai.behavior.RandomStroll;
import net.minecraft.world.entity.ai.behavior.GateBehavior;
import com.google.common.collect.ImmutableMap;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.behavior.StartAttacking;
import com.mojang.datafixers.util.Pair;
import net.minecraft.world.entity.ai.behavior.FollowTemptation;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.behavior.CountDownCooldownTicks;
import net.minecraft.world.entity.ai.behavior.MoveToTargetSink;
import net.minecraft.world.entity.ai.behavior.LookAtTargetSink;
import java.util.Set;
import com.google.common.collect.ImmutableSet;
import net.minecraft.world.entity.schedule.Activity;
import java.util.Collection;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.sensing.SensorType;
import com.google.common.collect.ImmutableList;

public class ZombieNautilusAi
{
    private static final float SPEED_MULTIPLIER_WHEN_IDLING_IN_WATER = 1.0f;
    private static final float SPEED_MULTIPLIER_WHEN_TEMPTED = 0.9f;
    private static final float SPEED_WHEN_ATTACKING = 0.5f;
    private static final float ATTACK_KNOCKBACK_FORCE = 2.0f;
    private static final int TIME_BETWEEN_ATTACKS = 80;
    private static final double MAX_CHARGE_DISTANCE = 12.0;
    private static final double MAX_TARGET_DETECTION_DISTANCE = 11.0;
    protected static final ImmutableList<SensorType<? extends Sensor<? super ZombieNautilus>>> SENSOR_TYPES;
    protected static final ImmutableList<MemoryModuleType<?>> MEMORY_TYPES;
    
    protected static Brain.Provider<ZombieNautilus> brainProvider() {
        return Brain.provider((Collection<? extends MemoryModuleType<?>>)ZombieNautilusAi.MEMORY_TYPES, (Collection<? extends SensorType<? extends Sensor<? super ZombieNautilus>>>)ZombieNautilusAi.SENSOR_TYPES);
    }
    
    protected static Brain<?> makeBrain(final Brain<ZombieNautilus> brain) {
        initCoreActivity(brain);
        initIdleActivity(brain);
        initFightActivity(brain);
        brain.setCoreActivities(ImmutableSet.of(Activity.CORE));
        brain.setDefaultActivity(Activity.IDLE);
        brain.useDefaultActivity();
        return brain;
    }
    
    private static void initCoreActivity(final Brain<ZombieNautilus> brain) {
        brain.addActivity(Activity.CORE, 0, ImmutableList.of((BehaviorControl<? super ZombieNautilus>)new LookAtTargetSink(45, 90), new MoveToTargetSink(), new CountDownCooldownTicks(MemoryModuleType.TEMPTATION_COOLDOWN_TICKS), new CountDownCooldownTicks(MemoryModuleType.CHARGE_COOLDOWN_TICKS), new CountDownCooldownTicks(MemoryModuleType.ATTACK_TARGET_COOLDOWN)));
    }
    
    private static void initIdleActivity(final Brain<ZombieNautilus> brain) {
        brain.addActivity(Activity.IDLE, ImmutableList.of((Pair<Integer, ? extends BehaviorControl<? super ZombieNautilus>>)Pair.of(1, new FollowTemptation(livingEntity -> 0.9f, livingEntity -> livingEntity.isBaby() ? 2.5 : 3.5)), Pair.of(2, StartAttacking.create(NautilusAi::findNearestValidAttackTarget)), Pair.of(3, new GateBehavior(ImmutableMap.of(MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT), ImmutableSet.of(), GateBehavior.OrderPolicy.ORDERED, GateBehavior.RunningPolicy.TRY_ALL, ImmutableList.of(Pair.of(RandomStroll.swim(1.0f), 2), (Pair<BehaviorControl<PathfinderMob>, Integer>)Pair.of(SetWalkTargetFromLookTarget.create(1.0f, 3), 3))))));
    }
    
    private static void initFightActivity(final Brain<ZombieNautilus> brain) {
        brain.addActivityWithConditions(Activity.FIGHT, ImmutableList.of(Pair.of(0, new ChargeAttack(80, NautilusAi.ATTACK_TARGET_CONDITIONS, 0.5f, 2.0f, 12.0, 11.0, SoundEvents.ZOMBIE_NAUTILUS_DASH))), (Set<Pair<MemoryModuleType<?>, MemoryStatus>>)ImmutableSet.of(Pair.of(MemoryModuleType.ATTACK_TARGET, MemoryStatus.VALUE_PRESENT), (Pair<MemoryModuleType<LivingEntity>, MemoryStatus>)Pair.of(MemoryModuleType.TEMPTING_PLAYER, MemoryStatus.VALUE_ABSENT), (Pair<MemoryModuleType<LivingEntity>, MemoryStatus>)Pair.of(MemoryModuleType.BREED_TARGET, MemoryStatus.VALUE_ABSENT), (Pair<MemoryModuleType<LivingEntity>, MemoryStatus>)Pair.of(MemoryModuleType.CHARGE_COOLDOWN_TICKS, MemoryStatus.VALUE_ABSENT)));
    }
    
    public static void updateActivity(final ZombieNautilus nautilus) {
        nautilus.getBrain().setActiveActivityToFirstValid(ImmutableList.of(Activity.FIGHT, Activity.IDLE));
    }
    
    static {
        SENSOR_TYPES = ImmutableList.of(SensorType.NEAREST_LIVING_ENTITIES, (SensorType<NearestLivingEntitySensor<LivingEntity>>)SensorType.NEAREST_ADULT, (SensorType<NearestLivingEntitySensor<LivingEntity>>)SensorType.NEAREST_PLAYERS, (SensorType<NearestLivingEntitySensor<LivingEntity>>)SensorType.HURT_BY, (SensorType<NearestLivingEntitySensor<LivingEntity>>)SensorType.NAUTILUS_TEMPTATIONS);
        MEMORY_TYPES = ImmutableList.of(MemoryModuleType.LOOK_TARGET, (MemoryModuleType<PositionTracker>)MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES, (MemoryModuleType<PositionTracker>)MemoryModuleType.WALK_TARGET, (MemoryModuleType<PositionTracker>)MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE, (MemoryModuleType<PositionTracker>)MemoryModuleType.PATH, (MemoryModuleType<PositionTracker>)MemoryModuleType.NEAREST_VISIBLE_ADULT, (MemoryModuleType<PositionTracker>)MemoryModuleType.TEMPTATION_COOLDOWN_TICKS, (MemoryModuleType<PositionTracker>)MemoryModuleType.IS_TEMPTED, (MemoryModuleType<PositionTracker>)MemoryModuleType.TEMPTING_PLAYER, (MemoryModuleType<PositionTracker>)MemoryModuleType.BREED_TARGET, (MemoryModuleType<PositionTracker>)MemoryModuleType.IS_PANICKING, (MemoryModuleType<PositionTracker>)MemoryModuleType.ATTACK_TARGET, MemoryModuleType.CHARGE_COOLDOWN_TICKS, MemoryModuleType.HURT_BY, MemoryModuleType.ANGRY_AT, MemoryModuleType.ATTACK_TARGET_COOLDOWN);
    }
}
