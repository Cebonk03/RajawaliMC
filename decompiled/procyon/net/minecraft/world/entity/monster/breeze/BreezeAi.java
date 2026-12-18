// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.monster.breeze;

import net.minecraft.util.Unit;
import net.minecraft.world.entity.Pose;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Mob;
import com.google.common.annotations.VisibleForTesting;
import net.minecraft.world.entity.ai.behavior.MoveToTargetSink;
import net.minecraft.world.entity.ai.behavior.PositionTracker;
import net.minecraft.world.entity.ai.sensing.NearestLivingEntitySensor;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import java.util.function.BiPredicate;
import com.google.common.collect.ImmutableSet;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.behavior.StopAttackingIfTargetInvalid;
import java.util.Objects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.RunOne;
import net.minecraft.world.entity.ai.behavior.RandomStroll;
import net.minecraft.world.entity.ai.behavior.DoNothing;
import com.mojang.datafixers.util.Pair;
import net.minecraft.world.entity.ai.behavior.StartAttacking;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import com.google.common.collect.ImmutableList;
import net.minecraft.world.entity.ai.behavior.LookAtTargetSink;
import net.minecraft.world.entity.ai.behavior.Swim;
import java.util.Set;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.sensing.SensorType;
import java.util.List;

public class BreezeAi
{
    public static final float SPEED_MULTIPLIER_WHEN_SLIDING = 0.6f;
    public static final float JUMP_CIRCLE_INNER_RADIUS = 4.0f;
    public static final float JUMP_CIRCLE_MIDDLE_RADIUS = 8.0f;
    public static final float JUMP_CIRCLE_OUTER_RADIUS = 24.0f;
    static final List<SensorType<? extends Sensor<? super Breeze>>> SENSOR_TYPES;
    static final List<MemoryModuleType<?>> MEMORY_TYPES;
    private static final int TICKS_TO_REMEMBER_SEEN_TARGET = 100;
    
    protected static Brain<?> makeBrain(final Breeze breeze, final Brain<Breeze> brain) {
        initCoreActivity(brain);
        initIdleActivity(brain);
        initFightActivity(breeze, brain);
        brain.setCoreActivities(Set.of(Activity.CORE));
        brain.setDefaultActivity(Activity.FIGHT);
        brain.useDefaultActivity();
        return brain;
    }
    
    private static void initCoreActivity(final Brain<Breeze> brain) {
        brain.addActivity(Activity.CORE, 0, ImmutableList.of(new Swim(0.8f), new LookAtTargetSink(45, 90)));
    }
    
    private static void initIdleActivity(final Brain<Breeze> brain) {
        brain.addActivity(Activity.IDLE, ImmutableList.of((Pair<Integer, ? extends BehaviorControl<? super Breeze>>)Pair.of(0, StartAttacking.create((level, mob) -> mob.getBrain().getMemory(MemoryModuleType.NEAREST_ATTACKABLE))), Pair.of(1, StartAttacking.create((level, mob) -> mob.getHurtBy())), Pair.of(2, new SlideToTargetSink(20, 40)), Pair.of(3, new RunOne(ImmutableList.of(Pair.of(new DoNothing(20, 100), 1), (Pair<DoNothing, Integer>)Pair.of(RandomStroll.stroll(0.6f), 2))))));
    }
    
    private static void initFightActivity(final Breeze breeze, final Brain<Breeze> brain) {
        final Activity fight = Activity.FIGHT;
        final Integer value = 0;
        final BiPredicate<ServerLevel, LivingEntity> negate = Sensor.wasEntityAttackableLastNTicks(breeze, 100).negate();
        Objects.requireNonNull(negate);
        brain.addActivityWithConditions(fight, ImmutableList.of((Pair<Integer, ? extends BehaviorControl<? super Breeze>>)Pair.of(value, StopAttackingIfTargetInvalid.create(negate::test)), Pair.of(1, new Shoot()), Pair.of(2, new LongJump()), Pair.of(3, new ShootWhenStuck()), Pair.of(4, new Slide())), (Set<Pair<MemoryModuleType<?>, MemoryStatus>>)ImmutableSet.of(Pair.of(MemoryModuleType.ATTACK_TARGET, MemoryStatus.VALUE_PRESENT), (Pair<MemoryModuleType<LivingEntity>, MemoryStatus>)Pair.of(MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT)));
    }
    
    static void updateActivity(final Breeze breeze) {
        breeze.getBrain().setActiveActivityToFirstValid(ImmutableList.of(Activity.FIGHT, Activity.IDLE));
    }
    
    static {
        SENSOR_TYPES = ImmutableList.of(SensorType.NEAREST_LIVING_ENTITIES, (SensorType<NearestLivingEntitySensor<LivingEntity>>)SensorType.HURT_BY, (SensorType<NearestLivingEntitySensor<LivingEntity>>)SensorType.NEAREST_PLAYERS, (SensorType<NearestLivingEntitySensor<LivingEntity>>)SensorType.BREEZE_ATTACK_ENTITY_SENSOR);
        MEMORY_TYPES = ImmutableList.of(MemoryModuleType.LOOK_TARGET, (MemoryModuleType<PositionTracker>)MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES, (MemoryModuleType<PositionTracker>)MemoryModuleType.NEAREST_ATTACKABLE, (MemoryModuleType<PositionTracker>)MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE, (MemoryModuleType<PositionTracker>)MemoryModuleType.ATTACK_TARGET, (MemoryModuleType<PositionTracker>)MemoryModuleType.WALK_TARGET, (MemoryModuleType<PositionTracker>)MemoryModuleType.BREEZE_JUMP_COOLDOWN, (MemoryModuleType<PositionTracker>)MemoryModuleType.BREEZE_JUMP_INHALING, (MemoryModuleType<PositionTracker>)MemoryModuleType.BREEZE_SHOOT, (MemoryModuleType<PositionTracker>)MemoryModuleType.BREEZE_SHOOT_CHARGING, (MemoryModuleType<PositionTracker>)MemoryModuleType.BREEZE_SHOOT_RECOVERING, (MemoryModuleType<PositionTracker>)MemoryModuleType.BREEZE_SHOOT_COOLDOWN, MemoryModuleType.BREEZE_JUMP_TARGET, MemoryModuleType.BREEZE_LEAVING_WATER, MemoryModuleType.HURT_BY, MemoryModuleType.HURT_BY_ENTITY, MemoryModuleType.PATH);
    }
    
    public static class SlideToTargetSink extends MoveToTargetSink
    {
        @VisibleForTesting
        public SlideToTargetSink(final int minDuration, final int maxDuration) {
            super(minDuration, maxDuration);
        }
        
        @Override
        protected void start(final ServerLevel level, final Mob entity, final long gameTime) {
            super.start(level, entity, gameTime);
            entity.playSound(SoundEvents.BREEZE_SLIDE);
            entity.setPose(Pose.SLIDING);
        }
        
        @Override
        protected void stop(final ServerLevel level, final Mob entity, final long gameTime) {
            super.stop(level, entity, gameTime);
            entity.setPose(Pose.STANDING);
            if (entity.getBrain().hasMemoryValue(MemoryModuleType.ATTACK_TARGET)) {
                entity.getBrain().setMemoryWithExpiry(MemoryModuleType.BREEZE_SHOOT, Unit.INSTANCE, 60L);
            }
        }
    }
}
