// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.monster.warden;

import net.minecraft.world.entity.ai.sensing.PlayerSensor;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.behavior.declarative.Trigger;
import net.minecraft.world.entity.ai.behavior.declarative.MemoryAccessor;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.behavior.BlockPosTracker;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Unit;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.MeleeAttack;
import net.minecraft.world.entity.ai.behavior.warden.SonicBoom;
import net.minecraft.world.entity.ai.behavior.SetWalkTargetFromAttackTargetIfTargetOutOfReach;
import net.minecraft.world.entity.ai.behavior.SetEntityLookTarget;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.behavior.StopAttackingIfTargetInvalid;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.behavior.warden.Roar;
import net.minecraft.world.entity.ai.behavior.warden.Sniffing;
import net.minecraft.world.entity.ai.behavior.GoToTargetLocation;
import java.util.Map;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.behavior.OneShot;
import net.minecraft.world.entity.ai.behavior.DoNothing;
import net.minecraft.world.entity.ai.behavior.RandomStroll;
import com.google.common.collect.ImmutableMap;
import net.minecraft.world.entity.ai.behavior.warden.TryToSniff;
import net.minecraft.world.entity.ai.behavior.warden.SetRoarTarget;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.behavior.warden.Digging;
import com.mojang.datafixers.util.Pair;
import net.minecraft.world.entity.ai.behavior.warden.ForceUnmount;
import net.minecraft.world.entity.ai.behavior.warden.Emerging;
import net.minecraft.world.entity.ai.behavior.MoveToTargetSink;
import net.minecraft.world.entity.ai.behavior.LookAtTargetSink;
import net.minecraft.world.entity.ai.behavior.warden.SetWardenLookTarget;
import net.minecraft.world.entity.ai.behavior.Swim;
import java.util.Set;
import com.google.common.collect.ImmutableSet;
import java.util.Collection;
import net.minecraft.world.entity.ai.Brain;
import com.mojang.serialization.Dynamic;
import com.google.common.collect.ImmutableList;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.sensing.SensorType;
import java.util.List;

public class WardenAi
{
    private static final float SPEED_MULTIPLIER_WHEN_IDLING = 0.5f;
    private static final float SPEED_MULTIPLIER_WHEN_INVESTIGATING = 0.7f;
    private static final float SPEED_MULTIPLIER_WHEN_FIGHTING = 1.2f;
    private static final int MELEE_ATTACK_COOLDOWN = 18;
    private static final int DIGGING_DURATION;
    public static final int EMERGE_DURATION;
    public static final int ROAR_DURATION;
    private static final int SNIFFING_DURATION;
    public static final int DIGGING_COOLDOWN = 1200;
    private static final int DISTURBANCE_LOCATION_EXPIRY_TIME = 100;
    private static final List<SensorType<? extends Sensor<? super Warden>>> SENSOR_TYPES;
    private static final List<MemoryModuleType<?>> MEMORY_TYPES;
    private static final BehaviorControl<Warden> DIG_COOLDOWN_SETTER;
    
    public static void updateActivity(final Warden warden) {
        warden.getBrain().setActiveActivityToFirstValid(ImmutableList.of(Activity.EMERGE, Activity.DIG, Activity.ROAR, Activity.FIGHT, Activity.INVESTIGATE, Activity.SNIFF, Activity.IDLE));
    }
    
    protected static Brain<?> makeBrain(final Warden warden, final Dynamic<?> ops) {
        final Brain.Provider<Warden> provider = Brain.provider((Collection<? extends MemoryModuleType<?>>)WardenAi.MEMORY_TYPES, (Collection<? extends SensorType<? extends Sensor<? super Warden>>>)WardenAi.SENSOR_TYPES);
        final Brain<Warden> brain = provider.makeBrain(ops);
        initCoreActivity(brain);
        initEmergeActivity(brain);
        initDiggingActivity(brain);
        initIdleActivity(brain);
        initRoarActivity(brain);
        initFightActivity(warden, brain);
        initInvestigateActivity(brain);
        initSniffingActivity(brain);
        brain.setCoreActivities(ImmutableSet.of(Activity.CORE));
        brain.setDefaultActivity(Activity.IDLE);
        brain.useDefaultActivity();
        return brain;
    }
    
    private static void initCoreActivity(final Brain<Warden> brain) {
        brain.addActivity(Activity.CORE, 0, ImmutableList.of((BehaviorControl<? super Warden>)new Swim(0.8f), SetWardenLookTarget.create(), new LookAtTargetSink(45, 90), new MoveToTargetSink()));
    }
    
    private static void initEmergeActivity(final Brain<Warden> brain) {
        brain.addActivityAndRemoveMemoryWhenStopped(Activity.EMERGE, 5, ImmutableList.of(new Emerging(WardenAi.EMERGE_DURATION)), MemoryModuleType.IS_EMERGING);
    }
    
    private static void initDiggingActivity(final Brain<Warden> brain) {
        brain.addActivityWithConditions(Activity.DIG, ImmutableList.of((Pair<Integer, ? extends BehaviorControl<? super Warden>>)Pair.of(0, new ForceUnmount()), Pair.of(1, new Digging(WardenAi.DIGGING_DURATION))), (Set<Pair<MemoryModuleType<?>, MemoryStatus>>)ImmutableSet.of(Pair.of(MemoryModuleType.ROAR_TARGET, MemoryStatus.VALUE_ABSENT), (Pair<MemoryModuleType<LivingEntity>, MemoryStatus>)Pair.of(MemoryModuleType.DIG_COOLDOWN, MemoryStatus.VALUE_ABSENT)));
    }
    
    private static void initIdleActivity(final Brain<Warden> brain) {
        brain.addActivity(Activity.IDLE, 10, ImmutableList.of((BehaviorControl<? super Warden>)SetRoarTarget.create(Warden::getEntityAngryAt), TryToSniff.create(), (BehaviorControl<? super Warden>)new BehaviorControl((Map<MemoryModuleType<?>, MemoryStatus>)ImmutableMap.of(MemoryModuleType.IS_SNIFFING, MemoryStatus.VALUE_ABSENT), (List<Pair<? extends BehaviorControl<? super Warden>, Integer>>)ImmutableList.of(Pair.of(RandomStroll.stroll(0.5f), 2), (Pair<OneShot<PathfinderMob>, Integer>)Pair.of(new DoNothing(30, 60), 1)))));
    }
    
    private static void initInvestigateActivity(final Brain<Warden> brain) {
        brain.addActivityAndRemoveMemoryWhenStopped(Activity.INVESTIGATE, 5, ImmutableList.of((BehaviorControl<? super Warden>)SetRoarTarget.create(Warden::getEntityAngryAt), GoToTargetLocation.create(MemoryModuleType.DISTURBANCE_LOCATION, 2, 0.7f)), MemoryModuleType.DISTURBANCE_LOCATION);
    }
    
    private static void initSniffingActivity(final Brain<Warden> brain) {
        brain.addActivityAndRemoveMemoryWhenStopped(Activity.SNIFF, 5, ImmutableList.of((BehaviorControl<? super Warden>)SetRoarTarget.create(Warden::getEntityAngryAt), (BehaviorControl<? super Warden>)new Sniffing(WardenAi.SNIFFING_DURATION)), MemoryModuleType.IS_SNIFFING);
    }
    
    private static void initRoarActivity(final Brain<Warden> brain) {
        brain.addActivityAndRemoveMemoryWhenStopped(Activity.ROAR, 10, ImmutableList.of(new Roar()), MemoryModuleType.ROAR_TARGET);
    }
    
    private static void initFightActivity(final Warden warden, final Brain<Warden> brain) {
        brain.addActivityAndRemoveMemoryWhenStopped(Activity.FIGHT, 10, ImmutableList.of((BehaviorControl<? super Warden>)WardenAi.DIG_COOLDOWN_SETTER, StopAttackingIfTargetInvalid.create((level, entity) -> !warden.getAngerLevel().isAngry() || !warden.canTargetEntity(entity), WardenAi::onTargetInvalid, false), SetEntityLookTarget.create(entity -> isTarget(warden, entity), (float)warden.getAttributeValue(Attributes.FOLLOW_RANGE)), SetWalkTargetFromAttackTargetIfTargetOutOfReach.create(1.2f), new SonicBoom(), MeleeAttack.create(18)), MemoryModuleType.ATTACK_TARGET);
    }
    
    private static boolean isTarget(final Warden warden, final LivingEntity entity) {
        return warden.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).filter(attackTarget -> attackTarget == entity).isPresent();
    }
    
    private static void onTargetInvalid(final ServerLevel level, final Warden warden, final LivingEntity target) {
        if (!warden.canTargetEntity(target)) {
            warden.clearAnger(target);
        }
        setDigCooldown(warden);
    }
    
    public static void setDigCooldown(final LivingEntity entity) {
        if (entity.getBrain().hasMemoryValue(MemoryModuleType.DIG_COOLDOWN)) {
            entity.getBrain().setMemoryWithExpiry(MemoryModuleType.DIG_COOLDOWN, Unit.INSTANCE, 1200L);
        }
    }
    
    public static void setDisturbanceLocation(final Warden warden, final BlockPos disturbanceLocation) {
        if (warden.level().getWorldBorder().isWithinBounds(disturbanceLocation) && !warden.getEntityAngryAt().isPresent() && !warden.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).isPresent()) {
            setDigCooldown(warden);
            warden.getBrain().setMemoryWithExpiry(MemoryModuleType.SNIFF_COOLDOWN, Unit.INSTANCE, 100L);
            warden.getBrain().setMemoryWithExpiry((MemoryModuleType<BlockPosTracker>)MemoryModuleType.LOOK_TARGET, new BlockPosTracker(disturbanceLocation), 100L);
            warden.getBrain().setMemoryWithExpiry(MemoryModuleType.DISTURBANCE_LOCATION, disturbanceLocation, 100L);
            warden.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        }
    }
    
    static {
        DIGGING_DURATION = Mth.ceil(100.0f);
        EMERGE_DURATION = Mth.ceil(133.59999f);
        ROAR_DURATION = Mth.ceil(84.0f);
        SNIFFING_DURATION = Mth.ceil(83.2f);
        SENSOR_TYPES = List.of(SensorType.NEAREST_PLAYERS, (SensorType<PlayerSensor>)SensorType.WARDEN_ENTITY_SENSOR);
        MEMORY_TYPES = List.of((MemoryModuleType[])new MemoryModuleType[] { MemoryModuleType.NEAREST_LIVING_ENTITIES, MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES, MemoryModuleType.NEAREST_VISIBLE_PLAYER, MemoryModuleType.NEAREST_VISIBLE_ATTACKABLE_PLAYER, MemoryModuleType.NEAREST_VISIBLE_NEMESIS, MemoryModuleType.LOOK_TARGET, MemoryModuleType.WALK_TARGET, MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE, MemoryModuleType.PATH, MemoryModuleType.ATTACK_TARGET, MemoryModuleType.ATTACK_COOLING_DOWN, MemoryModuleType.NEAREST_ATTACKABLE, MemoryModuleType.ROAR_TARGET, MemoryModuleType.DISTURBANCE_LOCATION, MemoryModuleType.RECENT_PROJECTILE, MemoryModuleType.IS_SNIFFING, MemoryModuleType.IS_EMERGING, MemoryModuleType.ROAR_SOUND_DELAY, MemoryModuleType.DIG_COOLDOWN, MemoryModuleType.ROAR_SOUND_COOLDOWN, MemoryModuleType.SNIFF_COOLDOWN, MemoryModuleType.TOUCH_COOLDOWN, MemoryModuleType.VIBRATION_COOLDOWN, MemoryModuleType.SONIC_BOOM_COOLDOWN, MemoryModuleType.SONIC_BOOM_SOUND_COOLDOWN, MemoryModuleType.SONIC_BOOM_SOUND_DELAY });
        DIG_COOLDOWN_SETTER = BehaviorBuilder.create(instance -> instance.group(instance.registered(MemoryModuleType.DIG_COOLDOWN)).apply(instance, memoryAccessor -> (level, entity, gameTime) -> {
            if (instance.tryGet(memoryAccessor).isPresent()) {
                memoryAccessor.setWithExpiry(Unit.INSTANCE, 1200L);
            }
            return 1;
        }));
    }
}
