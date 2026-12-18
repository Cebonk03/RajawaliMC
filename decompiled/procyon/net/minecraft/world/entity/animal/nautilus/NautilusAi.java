// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal.nautilus;

import net.minecraft.world.entity.ai.behavior.PositionTracker;
import net.minecraft.world.entity.ai.sensing.NearestLivingEntitySensor;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import java.util.function.Predicate;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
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
import net.minecraft.world.entity.ai.behavior.FollowTemptation;
import com.mojang.datafixers.util.Pair;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.ai.behavior.AnimalMakeLove;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.behavior.CountDownCooldownTicks;
import net.minecraft.world.entity.ai.behavior.MoveToTargetSink;
import net.minecraft.world.entity.ai.behavior.LookAtTargetSink;
import net.minecraft.world.entity.ai.behavior.AnimalPanic;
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
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.util.valueproviders.UniformInt;

public class NautilusAi
{
    private static final float SPEED_MULTIPLIER_WHEN_IDLING_IN_WATER = 1.0f;
    private static final float SPEED_MULTIPLIER_WHEN_TEMPTED = 1.3f;
    private static final float SPEED_MULTIPLIER_WHEN_MAKING_LOVE = 0.4f;
    private static final float SPEED_MULTIPLIER_WHEN_PANICKING = 1.6f;
    private static final UniformInt TIME_BETWEEN_NON_PLAYER_ATTACKS;
    private static final float SPEED_WHEN_ATTACKING = 0.6f;
    private static final float ATTACK_KNOCKBACK_FORCE = 2.0f;
    private static final int ANGER_DURATION = 400;
    private static final int TIME_BETWEEN_ATTACKS = 80;
    private static final double MAX_CHARGE_DISTANCE = 12.0;
    private static final double MAX_TARGET_DETECTION_DISTANCE = 11.0;
    protected static final TargetingConditions ATTACK_TARGET_CONDITIONS;
    protected static final ImmutableList<SensorType<? extends Sensor<? super Nautilus>>> SENSOR_TYPES;
    protected static final ImmutableList<MemoryModuleType<?>> MEMORY_TYPES;
    
    protected static void initMemories(final AbstractNautilus nautilus, final RandomSource random) {
        nautilus.getBrain().setMemory(MemoryModuleType.ATTACK_TARGET_COOLDOWN, NautilusAi.TIME_BETWEEN_NON_PLAYER_ATTACKS.sample(random));
    }
    
    protected static Brain.Provider<Nautilus> brainProvider() {
        return Brain.provider((Collection<? extends MemoryModuleType<?>>)NautilusAi.MEMORY_TYPES, (Collection<? extends SensorType<? extends Sensor<? super Nautilus>>>)NautilusAi.SENSOR_TYPES);
    }
    
    protected static Brain<?> makeBrain(final Brain<Nautilus> brain) {
        initCoreActivity(brain);
        initIdleActivity(brain);
        initFightActivity(brain);
        brain.setCoreActivities(ImmutableSet.of(Activity.CORE));
        brain.setDefaultActivity(Activity.IDLE);
        brain.useDefaultActivity();
        return brain;
    }
    
    private static void initCoreActivity(final Brain<Nautilus> brain) {
        brain.addActivity(Activity.CORE, 0, ImmutableList.of(new AnimalPanic(1.6f), new LookAtTargetSink(45, 90), new MoveToTargetSink(), new CountDownCooldownTicks(MemoryModuleType.TEMPTATION_COOLDOWN_TICKS), new CountDownCooldownTicks(MemoryModuleType.CHARGE_COOLDOWN_TICKS), new CountDownCooldownTicks(MemoryModuleType.ATTACK_TARGET_COOLDOWN)));
    }
    
    private static void initIdleActivity(final Brain<Nautilus> brain) {
        brain.addActivity(Activity.IDLE, ImmutableList.of((Pair<Integer, ? extends BehaviorControl<? super Nautilus>>)Pair.of(1, new AnimalMakeLove(EntityType.NAUTILUS, 0.4f, 2)), Pair.of(2, new FollowTemptation(livingEntity -> 1.3f, livingEntity -> livingEntity.isBaby() ? 2.5 : 3.5)), Pair.of(3, StartAttacking.create(NautilusAi::findNearestValidAttackTarget)), Pair.of(4, new GateBehavior(ImmutableMap.of(MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT), ImmutableSet.of(), GateBehavior.OrderPolicy.ORDERED, GateBehavior.RunningPolicy.TRY_ALL, ImmutableList.of(Pair.of(RandomStroll.swim(1.0f), 2), (Pair<BehaviorControl<PathfinderMob>, Integer>)Pair.of(SetWalkTargetFromLookTarget.create(1.0f, 3), 3))))));
    }
    
    private static void initFightActivity(final Brain<Nautilus> brain) {
        brain.addActivityWithConditions(Activity.FIGHT, ImmutableList.of(Pair.of(0, new ChargeAttack(80, NautilusAi.ATTACK_TARGET_CONDITIONS, 0.6f, 2.0f, 12.0, 11.0, SoundEvents.NAUTILUS_DASH))), (Set<Pair<MemoryModuleType<?>, MemoryStatus>>)ImmutableSet.of(Pair.of(MemoryModuleType.ATTACK_TARGET, MemoryStatus.VALUE_PRESENT), (Pair<MemoryModuleType<LivingEntity>, MemoryStatus>)Pair.of(MemoryModuleType.TEMPTING_PLAYER, MemoryStatus.VALUE_ABSENT), (Pair<MemoryModuleType<LivingEntity>, MemoryStatus>)Pair.of(MemoryModuleType.BREED_TARGET, MemoryStatus.VALUE_ABSENT), (Pair<MemoryModuleType<LivingEntity>, MemoryStatus>)Pair.of(MemoryModuleType.CHARGE_COOLDOWN_TICKS, MemoryStatus.VALUE_ABSENT)));
    }
    
    protected static Optional<? extends LivingEntity> findNearestValidAttackTarget(final ServerLevel level, final AbstractNautilus nautilus) {
        if (BehaviorUtils.isBreeding(nautilus) || !nautilus.isInWater() || nautilus.isBaby() || nautilus.isTame()) {
            return Optional.empty();
        }
        final Optional<LivingEntity> optional = BehaviorUtils.getLivingEntityFromUUIDMemory(nautilus, MemoryModuleType.ANGRY_AT).filter(livingEntity -> livingEntity.isInWater() && Sensor.isEntityAttackableIgnoringLineOfSight(level, nautilus, livingEntity));
        if (optional.isPresent()) {
            return optional;
        }
        if (nautilus.getBrain().hasMemoryValue(MemoryModuleType.ATTACK_TARGET_COOLDOWN)) {
            return Optional.empty();
        }
        nautilus.getBrain().setMemory(MemoryModuleType.ATTACK_TARGET_COOLDOWN, NautilusAi.TIME_BETWEEN_NON_PLAYER_ATTACKS.sample(level.random));
        return (level.random.nextFloat() < 0.5f) ? Optional.empty() : nautilus.getBrain().getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES).orElse(NearestVisibleLivingEntities.empty()).findClosest(NautilusAi::isHostileTarget);
    }
    
    protected static void setAngerTarget(final ServerLevel level, final AbstractNautilus nautilus, final LivingEntity target) {
        if (Sensor.isEntityAttackableIgnoringLineOfSight(level, nautilus, target)) {
            nautilus.getBrain().eraseMemory(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE);
            nautilus.getBrain().setMemoryWithExpiry(MemoryModuleType.ANGRY_AT, target.getUUID(), 400L);
        }
    }
    
    private static boolean isHostileTarget(final LivingEntity target) {
        return target.isInWater() && target.getType().is(EntityTypeTags.NAUTILUS_HOSTILES);
    }
    
    public static void updateActivity(final Nautilus nautilus) {
        nautilus.getBrain().setActiveActivityToFirstValid(ImmutableList.of(Activity.FIGHT, Activity.IDLE));
    }
    
    public static Predicate<ItemStack> getTemptations() {
        return itemStack -> itemStack.is(ItemTags.NAUTILUS_FOOD);
    }
    
    static {
        TIME_BETWEEN_NON_PLAYER_ATTACKS = UniformInt.of(2400, 3600);
        ATTACK_TARGET_CONDITIONS = TargetingConditions.forCombat().selector((entity, level) -> (level.getGameRules().get(GameRules.MOB_GRIEFING) || !entity.getType().equals(EntityType.ARMOR_STAND)) && level.getWorldBorder().isWithinBounds(entity.getBoundingBox()));
        SENSOR_TYPES = ImmutableList.of(SensorType.NEAREST_LIVING_ENTITIES, (SensorType<NearestLivingEntitySensor<LivingEntity>>)SensorType.NEAREST_ADULT, (SensorType<NearestLivingEntitySensor<LivingEntity>>)SensorType.NEAREST_PLAYERS, (SensorType<NearestLivingEntitySensor<LivingEntity>>)SensorType.HURT_BY, (SensorType<NearestLivingEntitySensor<LivingEntity>>)SensorType.NAUTILUS_TEMPTATIONS);
        MEMORY_TYPES = ImmutableList.of(MemoryModuleType.LOOK_TARGET, (MemoryModuleType<PositionTracker>)MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES, (MemoryModuleType<PositionTracker>)MemoryModuleType.WALK_TARGET, (MemoryModuleType<PositionTracker>)MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE, (MemoryModuleType<PositionTracker>)MemoryModuleType.PATH, (MemoryModuleType<PositionTracker>)MemoryModuleType.NEAREST_VISIBLE_ADULT, (MemoryModuleType<PositionTracker>)MemoryModuleType.TEMPTATION_COOLDOWN_TICKS, (MemoryModuleType<PositionTracker>)MemoryModuleType.IS_TEMPTED, (MemoryModuleType<PositionTracker>)MemoryModuleType.TEMPTING_PLAYER, (MemoryModuleType<PositionTracker>)MemoryModuleType.BREED_TARGET, (MemoryModuleType<PositionTracker>)MemoryModuleType.IS_PANICKING, (MemoryModuleType<PositionTracker>)MemoryModuleType.ATTACK_TARGET, MemoryModuleType.CHARGE_COOLDOWN_TICKS, MemoryModuleType.HURT_BY, MemoryModuleType.ANGRY_AT, MemoryModuleType.ATTACK_TARGET_COOLDOWN);
    }
}
