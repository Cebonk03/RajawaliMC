// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal.armadillo;

import net.minecraft.tags.TagKey;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.ai.behavior.AnimalPanic;
import net.minecraft.util.TimeUtil;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.sensing.NearestLivingEntitySensor;
import net.minecraft.world.entity.ai.behavior.declarative.Trigger;
import net.minecraft.world.entity.ai.behavior.declarative.MemoryAccessor;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import java.util.Map;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.behavior.DoNothing;
import net.minecraft.world.entity.ai.behavior.SetWalkTargetFromLookTarget;
import net.minecraft.world.entity.ai.behavior.RandomStroll;
import com.google.common.collect.ImmutableMap;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.entity.ai.behavior.RandomLookAround;
import java.util.List;
import net.minecraft.world.entity.ai.behavior.RunOne;
import net.minecraft.world.entity.ai.behavior.BabyFollowAdult;
import net.minecraft.world.entity.ai.behavior.FollowTemptation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.ai.behavior.AnimalMakeLove;
import com.mojang.datafixers.util.Pair;
import net.minecraft.world.entity.ai.behavior.SetEntityLookTargetSometimes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.behavior.CountDownCooldownTicks;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.MoveToTargetSink;
import net.minecraft.world.entity.ai.behavior.LookAtTargetSink;
import net.minecraft.world.entity.ai.behavior.Swim;
import java.util.Set;
import net.minecraft.world.entity.schedule.Activity;
import java.util.Collection;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.OneShot;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.sensing.SensorType;
import com.google.common.collect.ImmutableList;
import net.minecraft.util.valueproviders.UniformInt;

public class ArmadilloAi
{
    private static final float SPEED_MULTIPLIER_WHEN_PANICKING = 2.0f;
    private static final float SPEED_MULTIPLIER_WHEN_IDLING = 1.0f;
    private static final float SPEED_MULTIPLIER_WHEN_TEMPTED = 1.25f;
    private static final float SPEED_MULTIPLIER_WHEN_FOLLOWING_ADULT = 1.25f;
    private static final float SPEED_MULTIPLIER_WHEN_MAKING_LOVE = 1.0f;
    private static final double DEFAULT_CLOSE_ENOUGH_DIST = 2.0;
    private static final double BABY_CLOSE_ENOUGH_DIST = 1.0;
    private static final UniformInt ADULT_FOLLOW_RANGE;
    private static final ImmutableList<SensorType<? extends Sensor<? super Armadillo>>> SENSOR_TYPES;
    private static final ImmutableList<MemoryModuleType<?>> MEMORY_TYPES;
    private static final OneShot<Armadillo> ARMADILLO_ROLLING_OUT;
    
    public static Brain.Provider<Armadillo> brainProvider() {
        return Brain.provider((Collection<? extends MemoryModuleType<?>>)ArmadilloAi.MEMORY_TYPES, (Collection<? extends SensorType<? extends Sensor<? super Armadillo>>>)ArmadilloAi.SENSOR_TYPES);
    }
    
    protected static Brain<?> makeBrain(final Brain<Armadillo> brain) {
        initCoreActivity(brain);
        initIdleActivity(brain);
        initScaredActivity(brain);
        brain.setCoreActivities(Set.of(Activity.CORE));
        brain.setDefaultActivity(Activity.IDLE);
        brain.useDefaultActivity();
        return brain;
    }
    
    private static void initCoreActivity(final Brain<Armadillo> brain) {
        brain.addActivity(Activity.CORE, 0, ImmutableList.of(new Swim(0.8f), new ArmadilloPanic(2.0f), new LookAtTargetSink(45, 90), new MoveToTargetSink() {
            @Override
            protected boolean checkExtraStartConditions(final ServerLevel level, final Mob owner) {
                if (owner instanceof final Armadillo armadillo) {
                    if (armadillo.isScared()) {
                        return false;
                    }
                }
                if (super.checkExtraStartConditions(level, owner)) {
                    return true;
                }
                return false;
            }
        }, new CountDownCooldownTicks(MemoryModuleType.TEMPTATION_COOLDOWN_TICKS), new CountDownCooldownTicks(MemoryModuleType.GAZE_COOLDOWN_TICKS), ArmadilloAi.ARMADILLO_ROLLING_OUT));
    }
    
    private static void initIdleActivity(final Brain<Armadillo> brain) {
        brain.addActivity(Activity.IDLE, ImmutableList.of((Pair<Integer, ? extends BehaviorControl<? super Armadillo>>)Pair.of(0, SetEntityLookTargetSometimes.create(EntityType.PLAYER, 6.0f, UniformInt.of(30, 60))), Pair.of(1, new AnimalMakeLove(EntityType.ARMADILLO, 1.0f, 1)), Pair.of(2, new RunOne(ImmutableList.of(Pair.of(new FollowTemptation(livingEntity -> 1.25f, livingEntity -> livingEntity.isBaby() ? 1.0 : 2.0), 1), (Pair<FollowTemptation, Integer>)Pair.of(BabyFollowAdult.create(ArmadilloAi.ADULT_FOLLOW_RANGE, 1.25f), 1)))), Pair.of(3, new RandomLookAround(UniformInt.of(150, 250), 30.0f, 0.0f, 0.0f)), Pair.of(4, new RunOne(ImmutableMap.of(MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT), ImmutableList.of(Pair.of(RandomStroll.stroll(1.0f), 1), (Pair<OneShot<PathfinderMob>, Integer>)Pair.of(SetWalkTargetFromLookTarget.create(1.0f, 3), 1), (Pair<OneShot<PathfinderMob>, Integer>)Pair.of(new DoNothing(30, 60), 1))))));
    }
    
    private static void initScaredActivity(final Brain<Armadillo> brain) {
        brain.addActivityWithConditions(Activity.PANIC, ImmutableList.of(Pair.of(0, new ArmadilloBallUp())), Set.of((Pair<MemoryModuleType<?>, MemoryStatus>)Pair.of(MemoryModuleType.DANGER_DETECTED_RECENTLY, MemoryStatus.VALUE_PRESENT), (Pair<MemoryModuleType<?>, MemoryStatus>)Pair.of(MemoryModuleType.IS_PANICKING, MemoryStatus.VALUE_ABSENT)));
    }
    
    public static void updateActivity(final Armadillo armadillo) {
        armadillo.getBrain().setActiveActivityToFirstValid(ImmutableList.of(Activity.PANIC, Activity.IDLE));
    }
    
    static {
        ADULT_FOLLOW_RANGE = UniformInt.of(5, 16);
        SENSOR_TYPES = ImmutableList.of(SensorType.NEAREST_LIVING_ENTITIES, (SensorType<NearestLivingEntitySensor<LivingEntity>>)SensorType.HURT_BY, (SensorType<NearestLivingEntitySensor<LivingEntity>>)SensorType.ARMADILLO_TEMPTATIONS, (SensorType<NearestLivingEntitySensor<LivingEntity>>)SensorType.NEAREST_ADULT, (SensorType<NearestLivingEntitySensor<LivingEntity>>)SensorType.ARMADILLO_SCARE_DETECTED);
        MEMORY_TYPES = ImmutableList.of(MemoryModuleType.IS_PANICKING, (MemoryModuleType<Boolean>)MemoryModuleType.HURT_BY, (MemoryModuleType<Boolean>)MemoryModuleType.HURT_BY_ENTITY, (MemoryModuleType<Boolean>)MemoryModuleType.WALK_TARGET, (MemoryModuleType<Boolean>)MemoryModuleType.LOOK_TARGET, (MemoryModuleType<Boolean>)MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE, (MemoryModuleType<Boolean>)MemoryModuleType.PATH, (MemoryModuleType<Boolean>)MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES, (MemoryModuleType<Boolean>)MemoryModuleType.TEMPTING_PLAYER, (MemoryModuleType<Boolean>)MemoryModuleType.TEMPTATION_COOLDOWN_TICKS, (MemoryModuleType<Boolean>)MemoryModuleType.GAZE_COOLDOWN_TICKS, MemoryModuleType.IS_TEMPTED, MemoryModuleType.BREED_TARGET, MemoryModuleType.NEAREST_VISIBLE_ADULT, MemoryModuleType.DANGER_DETECTED_RECENTLY);
        ARMADILLO_ROLLING_OUT = BehaviorBuilder.create(instance -> instance.group(instance.absent(MemoryModuleType.DANGER_DETECTED_RECENTLY)).apply(instance, memoryAccessor -> (level, entity, gameTime) -> {
            if (entity.isScared()) {
                entity.rollOut();
                return 1;
            }
            else {
                return 0;
            }
        }));
    }
    
    public static class ArmadilloBallUp extends Behavior<Armadillo>
    {
        static final int BALL_UP_STAY_IN_STATE;
        static final int TICKS_DELAY_TO_DETERMINE_IF_DANGER_IS_STILL_AROUND = 5;
        static final int DANGER_DETECTED_RECENTLY_DANGER_THRESHOLD = 75;
        int nextPeekTimer;
        boolean dangerWasAround;
        
        public ArmadilloBallUp() {
            super(Map.of(), ArmadilloBallUp.BALL_UP_STAY_IN_STATE);
            this.nextPeekTimer = 0;
        }
        
        @Override
        protected void tick(final ServerLevel level, final Armadillo owner, final long gameTime) {
            super.tick(level, owner, gameTime);
            if (this.nextPeekTimer > 0) {
                --this.nextPeekTimer;
            }
            if (owner.shouldSwitchToScaredState()) {
                owner.switchToState(Armadillo.ArmadilloState.SCARED);
                if (owner.onGround()) {
                    owner.playSound(SoundEvents.ARMADILLO_LAND);
                }
            }
            else {
                final Armadillo.ArmadilloState state = owner.getState();
                final long timeUntilExpiry = owner.getBrain().getTimeUntilExpiry(MemoryModuleType.DANGER_DETECTED_RECENTLY);
                final boolean flag = timeUntilExpiry > 75L;
                if (flag != this.dangerWasAround) {
                    this.nextPeekTimer = this.pickNextPeekTimer(owner);
                }
                this.dangerWasAround = flag;
                if (state == Armadillo.ArmadilloState.SCARED) {
                    if (this.nextPeekTimer == 0 && owner.onGround() && flag) {
                        level.broadcastEntityEvent(owner, (byte)64);
                        this.nextPeekTimer = this.pickNextPeekTimer(owner);
                    }
                    if (timeUntilExpiry < Armadillo.ArmadilloState.UNROLLING.animationDuration()) {
                        owner.playSound(SoundEvents.ARMADILLO_UNROLL_START);
                        owner.switchToState(Armadillo.ArmadilloState.UNROLLING);
                    }
                }
                else if (state == Armadillo.ArmadilloState.UNROLLING && timeUntilExpiry > Armadillo.ArmadilloState.UNROLLING.animationDuration()) {
                    owner.switchToState(Armadillo.ArmadilloState.SCARED);
                }
            }
        }
        
        private int pickNextPeekTimer(final Armadillo armadillo) {
            return Armadillo.ArmadilloState.SCARED.animationDuration() + armadillo.getRandom().nextIntBetweenInclusive(100, 400);
        }
        
        @Override
        protected boolean checkExtraStartConditions(final ServerLevel level, final Armadillo owner) {
            return owner.onGround();
        }
        
        @Override
        protected boolean canStillUse(final ServerLevel level, final Armadillo entity, final long gameTime) {
            return entity.getState().isThreatened();
        }
        
        @Override
        protected void start(final ServerLevel level, final Armadillo entity, final long gameTime) {
            entity.rollUp();
        }
        
        @Override
        protected void stop(final ServerLevel level, final Armadillo entity, final long gameTime) {
            if (!entity.canStayRolledUp()) {
                entity.rollOut();
            }
        }
        
        static {
            BALL_UP_STAY_IN_STATE = 5 * TimeUtil.SECONDS_PER_MINUTE * 20;
        }
    }
    
    public static class ArmadilloPanic extends AnimalPanic<Armadillo>
    {
        public ArmadilloPanic(final float speedMultiplier) {
            super(speedMultiplier, pathfinderMob -> DamageTypeTags.PANIC_ENVIRONMENTAL_CAUSES);
        }
        
        @Override
        protected void start(final ServerLevel level, final Armadillo entity, final long gameTime) {
            entity.rollOut();
            super.start(level, entity, gameTime);
        }
    }
}
