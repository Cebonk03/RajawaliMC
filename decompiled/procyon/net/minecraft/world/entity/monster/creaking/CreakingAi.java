// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.monster.creaking;

import java.util.Collection;
import java.util.Optional;
import net.minecraft.world.entity.player.Player;
import java.util.Set;
import com.google.common.collect.ImmutableSet;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.behavior.StopAttackingIfTargetInvalid;
import net.minecraft.world.entity.ai.behavior.MeleeAttack;
import net.minecraft.world.entity.ai.behavior.SetWalkTargetFromAttackTargetIfTargetOutOfReach;
import java.util.List;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.behavior.OneShot;
import net.minecraft.world.entity.ai.behavior.DoNothing;
import net.minecraft.world.entity.ai.behavior.SetWalkTargetFromLookTarget;
import com.mojang.datafixers.util.Pair;
import net.minecraft.world.entity.ai.behavior.RandomStroll;
import net.minecraft.world.entity.ai.behavior.SetEntityLookTargetSometimes;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.ai.behavior.StartAttacking;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.behavior.MoveToTargetSink;
import net.minecraft.world.entity.ai.behavior.LookAtTargetSink;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.Swim;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.sensing.SensorType;
import com.google.common.collect.ImmutableList;

public class CreakingAi
{
    protected static final ImmutableList<? extends SensorType<? extends Sensor<? super Creaking>>> SENSOR_TYPES;
    protected static final ImmutableList<? extends MemoryModuleType<?>> MEMORY_TYPES;
    
    static void initCoreActivity(final Brain<Creaking> brain) {
        brain.addActivity(Activity.CORE, 0, ImmutableList.of(new Swim<Creaking>(0.8f) {
            @Override
            protected boolean checkExtraStartConditions(final ServerLevel level, final Creaking owner) {
                return owner.canMove() && super.checkExtraStartConditions();
            }
        }, new LookAtTargetSink(45, 90), new MoveToTargetSink()));
    }
    
    static void initIdleActivity(final Brain<Creaking> brain) {
        brain.addActivity(Activity.IDLE, 10, ImmutableList.of((BehaviorControl<? super Creaking>)StartAttacking.create((level, creaking) -> creaking.isActive(), (level, creaking) -> creaking.getBrain().getMemory(MemoryModuleType.NEAREST_VISIBLE_ATTACKABLE_PLAYER)), SetEntityLookTargetSometimes.create(8.0f, UniformInt.of(30, 60)), (BehaviorControl<? super Creaking>)new BehaviorControl((List<Pair<? extends BehaviorControl<? super Creaking>, Integer>>)ImmutableList.of(Pair.of(RandomStroll.stroll(0.3f), 2), (Pair<OneShot<PathfinderMob>, Integer>)Pair.of(SetWalkTargetFromLookTarget.create(0.3f, 3), 2), (Pair<OneShot<PathfinderMob>, Integer>)Pair.of(new DoNothing(30, 60), 1)))));
    }
    
    static void initFightActivity(final Creaking creaking, final Brain<Creaking> brain) {
        brain.addActivityWithConditions(Activity.FIGHT, 10, ImmutableList.of(SetWalkTargetFromAttackTargetIfTargetOutOfReach.create(1.0f), MeleeAttack.create(Creaking::canMove, 40), StopAttackingIfTargetInvalid.create((level, entity) -> !isAttackTargetStillReachable(creaking, entity))), (Set<Pair<MemoryModuleType<?>, MemoryStatus>>)ImmutableSet.of(Pair.of(MemoryModuleType.ATTACK_TARGET, MemoryStatus.VALUE_PRESENT)));
    }
    
    private static boolean isAttackTargetStillReachable(final Creaking creaking, final LivingEntity target) {
        final Optional<List<Player>> memory = creaking.getBrain().getMemory(MemoryModuleType.NEAREST_VISIBLE_ATTACKABLE_PLAYERS);
        return memory.map(list -> {
            final boolean b;
            if (target instanceof final Player player) {
                if (list.contains(player)) {
                    return (Boolean)b;
                }
            }
            return (Boolean)b;
        }).orElse(false);
    }
    
    public static Brain.Provider<Creaking> brainProvider() {
        return Brain.provider((Collection<? extends MemoryModuleType<?>>)CreakingAi.MEMORY_TYPES, (Collection<? extends SensorType<? extends Sensor<? super Creaking>>>)CreakingAi.SENSOR_TYPES);
    }
    
    public static Brain<Creaking> makeBrain(final Creaking creaking, final Brain<Creaking> brain) {
        initCoreActivity(brain);
        initIdleActivity(brain);
        initFightActivity(creaking, brain);
        brain.setCoreActivities(ImmutableSet.of(Activity.CORE));
        brain.setDefaultActivity(Activity.IDLE);
        brain.useDefaultActivity();
        return brain;
    }
    
    public static void updateActivity(final Creaking creaking) {
        if (!creaking.canMove()) {
            creaking.getBrain().useDefaultActivity();
        }
        else {
            creaking.getBrain().setActiveActivityToFirstValid(ImmutableList.of(Activity.FIGHT, Activity.IDLE));
        }
    }
    
    static {
        SENSOR_TYPES = ImmutableList.of((SensorType<? extends Sensor<? super Creaking>>)SensorType.NEAREST_LIVING_ENTITIES, SensorType.NEAREST_PLAYERS);
        MEMORY_TYPES = ImmutableList.of((MemoryModuleType<?>)MemoryModuleType.NEAREST_LIVING_ENTITIES, MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES, MemoryModuleType.NEAREST_VISIBLE_PLAYER, MemoryModuleType.NEAREST_VISIBLE_ATTACKABLE_PLAYER, MemoryModuleType.NEAREST_VISIBLE_ATTACKABLE_PLAYERS, MemoryModuleType.LOOK_TARGET, MemoryModuleType.WALK_TARGET, MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE, MemoryModuleType.PATH, MemoryModuleType.ATTACK_TARGET, MemoryModuleType.ATTACK_COOLING_DOWN);
    }
}
