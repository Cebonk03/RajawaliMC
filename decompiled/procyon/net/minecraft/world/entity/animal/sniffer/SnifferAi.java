// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal.sniffer;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.util.Unit;
import java.util.Map;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.behavior.PositionTracker;
import net.minecraft.world.entity.ai.sensing.NearestLivingEntitySensor;
import com.mojang.logging.LogUtils;
import net.minecraft.world.entity.ai.behavior.RunOne;
import net.minecraft.world.entity.ai.behavior.OneShot;
import net.minecraft.world.entity.ai.behavior.DoNothing;
import net.minecraft.world.entity.ai.behavior.RandomStroll;
import net.minecraft.world.entity.ai.behavior.SetEntityLookTarget;
import net.minecraft.world.entity.ai.behavior.SetWalkTargetFromLookTarget;
import net.minecraft.world.entity.ai.behavior.LookAtTargetSink;
import java.util.function.Function;
import net.minecraft.world.entity.ai.behavior.FollowTemptation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.ai.behavior.AnimalMakeLove;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import com.mojang.datafixers.util.Pair;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import com.google.common.collect.ImmutableList;
import net.minecraft.world.entity.ai.behavior.CountDownCooldownTicks;
import net.minecraft.world.entity.ai.behavior.MoveToTargetSink;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.AnimalPanic;
import net.minecraft.world.entity.ai.behavior.Swim;
import java.util.Set;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.sensing.SensorType;
import java.util.List;
import org.slf4j.Logger;

public class SnifferAi
{
    private static final Logger LOGGER;
    private static final int MAX_LOOK_DISTANCE = 6;
    static final List<SensorType<? extends Sensor<? super Sniffer>>> SENSOR_TYPES;
    static final List<MemoryModuleType<?>> MEMORY_TYPES;
    private static final int SNIFFING_COOLDOWN_TICKS = 9600;
    private static final float SPEED_MULTIPLIER_WHEN_IDLING = 1.0f;
    private static final float SPEED_MULTIPLIER_WHEN_PANICKING = 2.0f;
    private static final float SPEED_MULTIPLIER_WHEN_SNIFFING = 1.25f;
    private static final float SPEED_MULTIPLIER_WHEN_TEMPTED = 1.25f;
    
    protected static Brain<?> makeBrain(final Brain<Sniffer> brain) {
        initCoreActivity(brain);
        initIdleActivity(brain);
        initSniffingActivity(brain);
        initDigActivity(brain);
        brain.setCoreActivities(Set.of(Activity.CORE));
        brain.setDefaultActivity(Activity.IDLE);
        brain.useDefaultActivity();
        return brain;
    }
    
    static Sniffer resetSniffing(final Sniffer sniffer) {
        sniffer.getBrain().eraseMemory(MemoryModuleType.SNIFFER_DIGGING);
        sniffer.getBrain().eraseMemory(MemoryModuleType.SNIFFER_SNIFFING_TARGET);
        return sniffer.transitionTo(Sniffer.State.IDLING);
    }
    
    private static void initCoreActivity(final Brain<Sniffer> brain) {
        brain.addActivity(Activity.CORE, 0, ImmutableList.of(new Swim(0.8f), new AnimalPanic<Sniffer>(2.0f) {
            @Override
            protected void start(final ServerLevel level, final Sniffer entity, final long gameTime) {
                SnifferAi.resetSniffing(entity);
                super.start(level, entity, gameTime);
            }
        }, new MoveToTargetSink(500, 700), new CountDownCooldownTicks(MemoryModuleType.TEMPTATION_COOLDOWN_TICKS)));
    }
    
    private static void initSniffingActivity(final Brain<Sniffer> brain) {
        brain.addActivityWithConditions(Activity.SNIFF, ImmutableList.of(Pair.of(0, new Searching())), Set.of((Pair<MemoryModuleType<?>, MemoryStatus>)Pair.of(MemoryModuleType.IS_PANICKING, MemoryStatus.VALUE_ABSENT), (Pair<MemoryModuleType<?>, MemoryStatus>)Pair.of(MemoryModuleType.SNIFFER_SNIFFING_TARGET, MemoryStatus.VALUE_PRESENT), (Pair<MemoryModuleType<?>, MemoryStatus>)Pair.of(MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_PRESENT)));
    }
    
    private static void initDigActivity(final Brain<Sniffer> brain) {
        brain.addActivityWithConditions(Activity.DIG, ImmutableList.of((Pair<Integer, ? extends BehaviorControl<? super Sniffer>>)Pair.of(0, new Digging(160, 180)), Pair.of(0, new FinishedDigging(40))), Set.of((Pair<MemoryModuleType<?>, MemoryStatus>)Pair.of(MemoryModuleType.IS_PANICKING, MemoryStatus.VALUE_ABSENT), (Pair<MemoryModuleType<?>, MemoryStatus>)Pair.of(MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT), (Pair<MemoryModuleType<?>, MemoryStatus>)Pair.of(MemoryModuleType.SNIFFER_DIGGING, MemoryStatus.VALUE_PRESENT)));
    }
    
    private static void initIdleActivity(final Brain<Sniffer> brain) {
        brain.addActivityWithConditions(Activity.IDLE, ImmutableList.of((Pair<Integer, ? extends BehaviorControl<? super Sniffer>>)Pair.of(0, new AnimalMakeLove(EntityType.SNIFFER) {
            @Override
            protected void start(final ServerLevel level, final Animal entity, final long gameTime) {
                SnifferAi.resetSniffing((Sniffer)entity);
                super.start(level, entity, gameTime);
            }
        }), Pair.of(1, new FollowTemptation(livingEntity -> 1.25f, livingEntity -> livingEntity.isBaby() ? 2.5 : 3.5) {
            @Override
            protected void start(final ServerLevel level, final PathfinderMob entity, final long gameTime) {
                SnifferAi.resetSniffing((Sniffer)entity);
                super.start(level, entity, gameTime);
            }
        }), Pair.of(2, new LookAtTargetSink(45, 90)), Pair.of(3, new FeelingHappy(40, 100)), Pair.of(4, new RunOne(ImmutableList.of(Pair.of(SetWalkTargetFromLookTarget.create(1.0f, 3), 2), (Pair<OneShot<LivingEntity>, Integer>)Pair.of(new Scenting(40, 80), 1), (Pair<OneShot<LivingEntity>, Integer>)Pair.of(new Sniffing(40, 80), 1), Pair.of(SetEntityLookTarget.create(EntityType.PLAYER, 6.0f), 1), (Pair<OneShot<LivingEntity>, Integer>)Pair.of(RandomStroll.stroll(1.0f), 1), (Pair<OneShot<LivingEntity>, Integer>)Pair.of(new DoNothing(5, 20), 2))))), Set.of((Pair<MemoryModuleType<?>, MemoryStatus>)Pair.of(MemoryModuleType.SNIFFER_DIGGING, MemoryStatus.VALUE_ABSENT)));
    }
    
    static void updateActivity(final Sniffer sniffer) {
        sniffer.getBrain().setActiveActivityToFirstValid(ImmutableList.of(Activity.DIG, Activity.SNIFF, Activity.IDLE));
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        SENSOR_TYPES = ImmutableList.of(SensorType.NEAREST_LIVING_ENTITIES, (SensorType<NearestLivingEntitySensor<LivingEntity>>)SensorType.HURT_BY, (SensorType<NearestLivingEntitySensor<LivingEntity>>)SensorType.NEAREST_PLAYERS, (SensorType<NearestLivingEntitySensor<LivingEntity>>)SensorType.SNIFFER_TEMPTATIONS);
        MEMORY_TYPES = ImmutableList.of(MemoryModuleType.LOOK_TARGET, (MemoryModuleType<PositionTracker>)MemoryModuleType.WALK_TARGET, (MemoryModuleType<PositionTracker>)MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE, (MemoryModuleType<PositionTracker>)MemoryModuleType.PATH, (MemoryModuleType<PositionTracker>)MemoryModuleType.IS_PANICKING, (MemoryModuleType<PositionTracker>)MemoryModuleType.SNIFFER_SNIFFING_TARGET, (MemoryModuleType<PositionTracker>)MemoryModuleType.SNIFFER_DIGGING, (MemoryModuleType<PositionTracker>)MemoryModuleType.SNIFFER_HAPPY, (MemoryModuleType<PositionTracker>)MemoryModuleType.SNIFF_COOLDOWN, (MemoryModuleType<PositionTracker>)MemoryModuleType.SNIFFER_EXPLORED_POSITIONS, (MemoryModuleType<PositionTracker>)MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES, (MemoryModuleType<PositionTracker>)MemoryModuleType.BREED_TARGET, MemoryModuleType.TEMPTING_PLAYER, MemoryModuleType.TEMPTATION_COOLDOWN_TICKS, MemoryModuleType.IS_TEMPTED);
    }
    
    static class Digging extends Behavior<Sniffer>
    {
        Digging(final int minDuration, final int maxDuration) {
            super(Map.of(MemoryModuleType.IS_PANICKING, MemoryStatus.VALUE_ABSENT, (MemoryModuleType<Boolean>)MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT, MemoryModuleType.SNIFFER_DIGGING, MemoryStatus.VALUE_PRESENT, (MemoryModuleType<Boolean>)MemoryModuleType.SNIFF_COOLDOWN, MemoryStatus.VALUE_ABSENT), minDuration, maxDuration);
        }
        
        @Override
        protected boolean checkExtraStartConditions(final ServerLevel level, final Sniffer owner) {
            return owner.canSniff();
        }
        
        @Override
        protected boolean canStillUse(final ServerLevel level, final Sniffer entity, final long gameTime) {
            return entity.getBrain().getMemory(MemoryModuleType.SNIFFER_DIGGING).isPresent() && entity.canDig() && !entity.isInLove();
        }
        
        @Override
        protected void start(final ServerLevel level, final Sniffer entity, final long gameTime) {
            entity.transitionTo(Sniffer.State.DIGGING);
        }
        
        @Override
        protected void stop(final ServerLevel level, final Sniffer entity, final long gameTime) {
            final boolean flag = this.timedOut(gameTime);
            if (flag) {
                entity.getBrain().setMemoryWithExpiry(MemoryModuleType.SNIFF_COOLDOWN, Unit.INSTANCE, 9600L);
            }
            else {
                SnifferAi.resetSniffing(entity);
            }
        }
    }
    
    static class FeelingHappy extends Behavior<Sniffer>
    {
        FeelingHappy(final int minDuration, final int maxDuration) {
            super(Map.of(MemoryModuleType.SNIFFER_HAPPY, MemoryStatus.VALUE_PRESENT), minDuration, maxDuration);
        }
        
        @Override
        protected boolean canStillUse(final ServerLevel level, final Sniffer entity, final long gameTime) {
            return true;
        }
        
        @Override
        protected void start(final ServerLevel level, final Sniffer entity, final long gameTime) {
            entity.transitionTo(Sniffer.State.FEELING_HAPPY);
        }
        
        @Override
        protected void stop(final ServerLevel level, final Sniffer entity, final long gameTime) {
            entity.transitionTo(Sniffer.State.IDLING);
            entity.getBrain().eraseMemory(MemoryModuleType.SNIFFER_HAPPY);
        }
    }
    
    static class FinishedDigging extends Behavior<Sniffer>
    {
        FinishedDigging(final int duration) {
            super(Map.of(MemoryModuleType.IS_PANICKING, MemoryStatus.VALUE_ABSENT, (MemoryModuleType<Boolean>)MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT, MemoryModuleType.SNIFFER_DIGGING, MemoryStatus.VALUE_PRESENT, (MemoryModuleType<Boolean>)MemoryModuleType.SNIFF_COOLDOWN, MemoryStatus.VALUE_PRESENT), duration, duration);
        }
        
        @Override
        protected boolean checkExtraStartConditions(final ServerLevel level, final Sniffer owner) {
            return true;
        }
        
        @Override
        protected boolean canStillUse(final ServerLevel level, final Sniffer entity, final long gameTime) {
            return entity.getBrain().getMemory(MemoryModuleType.SNIFFER_DIGGING).isPresent();
        }
        
        @Override
        protected void start(final ServerLevel level, final Sniffer entity, final long gameTime) {
            entity.transitionTo(Sniffer.State.RISING);
        }
        
        @Override
        protected void stop(final ServerLevel level, final Sniffer entity, final long gameTime) {
            final boolean flag = this.timedOut(gameTime);
            entity.transitionTo(Sniffer.State.IDLING).onDiggingComplete(flag);
            entity.getBrain().eraseMemory(MemoryModuleType.SNIFFER_DIGGING);
            entity.getBrain().setMemory(MemoryModuleType.SNIFFER_HAPPY, true);
        }
    }
    
    static class Scenting extends Behavior<Sniffer>
    {
        Scenting(final int minDuration, final int maxDuration) {
            super(Map.of(MemoryModuleType.IS_PANICKING, MemoryStatus.VALUE_ABSENT, MemoryModuleType.SNIFFER_DIGGING, MemoryStatus.VALUE_ABSENT, (MemoryModuleType<Boolean>)MemoryModuleType.SNIFFER_SNIFFING_TARGET, MemoryStatus.VALUE_ABSENT, MemoryModuleType.SNIFFER_HAPPY, MemoryStatus.VALUE_ABSENT, (MemoryModuleType<Boolean>)MemoryModuleType.BREED_TARGET, MemoryStatus.VALUE_ABSENT), minDuration, maxDuration);
        }
        
        @Override
        protected boolean checkExtraStartConditions(final ServerLevel level, final Sniffer owner) {
            return !owner.isTempted();
        }
        
        @Override
        protected boolean canStillUse(final ServerLevel level, final Sniffer entity, final long gameTime) {
            return true;
        }
        
        @Override
        protected void start(final ServerLevel level, final Sniffer entity, final long gameTime) {
            entity.transitionTo(Sniffer.State.SCENTING);
        }
        
        @Override
        protected void stop(final ServerLevel level, final Sniffer entity, final long gameTime) {
            entity.transitionTo(Sniffer.State.IDLING);
        }
    }
    
    static class Searching extends Behavior<Sniffer>
    {
        Searching() {
            super(Map.of(MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_PRESENT, (MemoryModuleType<WalkTarget>)MemoryModuleType.IS_PANICKING, MemoryStatus.VALUE_ABSENT, (MemoryModuleType<WalkTarget>)MemoryModuleType.SNIFFER_SNIFFING_TARGET, MemoryStatus.VALUE_PRESENT), 600);
        }
        
        @Override
        protected boolean checkExtraStartConditions(final ServerLevel level, final Sniffer owner) {
            return owner.canSniff();
        }
        
        @Override
        protected boolean canStillUse(final ServerLevel level, final Sniffer entity, final long gameTime) {
            if (!entity.canSniff()) {
                entity.transitionTo(Sniffer.State.IDLING);
                return false;
            }
            final Optional<BlockPos> optional = entity.getBrain().getMemory(MemoryModuleType.WALK_TARGET).map((Function<? super WalkTarget, ?>)WalkTarget::getTarget).map((Function<? super Object, ? extends BlockPos>)PositionTracker::currentBlockPosition);
            final Optional<BlockPos> memory = entity.getBrain().getMemory(MemoryModuleType.SNIFFER_SNIFFING_TARGET);
            return !optional.isEmpty() && !memory.isEmpty() && memory.get().equals(optional.get());
        }
        
        @Override
        protected void start(final ServerLevel level, final Sniffer entity, final long gameTime) {
            entity.transitionTo(Sniffer.State.SEARCHING);
        }
        
        @Override
        protected void stop(final ServerLevel level, final Sniffer entity, final long gameTime) {
            if (entity.canDig() && entity.canSniff()) {
                entity.getBrain().setMemory(MemoryModuleType.SNIFFER_DIGGING, true);
            }
            entity.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
            entity.getBrain().eraseMemory(MemoryModuleType.SNIFFER_SNIFFING_TARGET);
        }
    }
    
    static class Sniffing extends Behavior<Sniffer>
    {
        Sniffing(final int minDuration, final int maxDuration) {
            super(Map.of(MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT, (MemoryModuleType<WalkTarget>)MemoryModuleType.SNIFFER_SNIFFING_TARGET, MemoryStatus.VALUE_ABSENT, (MemoryModuleType<WalkTarget>)MemoryModuleType.SNIFF_COOLDOWN, MemoryStatus.VALUE_ABSENT), minDuration, maxDuration);
        }
        
        @Override
        protected boolean checkExtraStartConditions(final ServerLevel level, final Sniffer owner) {
            return !owner.isBaby() && owner.canSniff();
        }
        
        @Override
        protected boolean canStillUse(final ServerLevel level, final Sniffer entity, final long gameTime) {
            return entity.canSniff();
        }
        
        @Override
        protected void start(final ServerLevel level, final Sniffer entity, final long gameTime) {
            entity.transitionTo(Sniffer.State.SNIFFING);
        }
        
        @Override
        protected void stop(final ServerLevel level, final Sniffer entity, final long gameTime) {
            final boolean flag = this.timedOut(gameTime);
            entity.transitionTo(Sniffer.State.IDLING);
            if (flag) {
                entity.calculateDigPosition().ifPresent(blockPos -> {
                    entity.getBrain().setMemory(MemoryModuleType.SNIFFER_SNIFFING_TARGET, blockPos);
                    entity.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(blockPos, 1.25f, 0));
                });
            }
        }
    }
}
