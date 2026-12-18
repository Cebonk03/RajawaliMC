// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal.goat;

import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.ai.behavior.PrepareRamNearestTarget;
import net.minecraft.world.entity.ai.behavior.RamTarget;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.behavior.LongJumpToRandomPos;
import net.minecraft.world.entity.ai.behavior.LongJumpMidJump;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import java.util.List;
import net.minecraft.world.entity.ai.behavior.RunOne;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.behavior.OneShot;
import net.minecraft.world.entity.ai.behavior.DoNothing;
import net.minecraft.world.entity.ai.behavior.SetWalkTargetFromLookTarget;
import net.minecraft.world.entity.ai.behavior.RandomStroll;
import net.minecraft.world.entity.ai.behavior.BabyFollowAdult;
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
import net.minecraft.world.entity.ai.behavior.Swim;
import java.util.Set;
import com.google.common.collect.ImmutableSet;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.util.valueproviders.UniformInt;

public class GoatAi
{
    public static final int RAM_PREPARE_TIME = 20;
    public static final int RAM_MAX_DISTANCE = 7;
    private static final UniformInt ADULT_FOLLOW_RANGE;
    private static final float SPEED_MULTIPLIER_WHEN_IDLING = 1.0f;
    private static final float SPEED_MULTIPLIER_WHEN_FOLLOWING_ADULT = 1.25f;
    private static final float SPEED_MULTIPLIER_WHEN_TEMPTED = 1.25f;
    private static final float SPEED_MULTIPLIER_WHEN_PANICKING = 2.0f;
    private static final float SPEED_MULTIPLIER_WHEN_PREPARING_TO_RAM = 1.25f;
    private static final UniformInt TIME_BETWEEN_LONG_JUMPS;
    public static final int MAX_LONG_JUMP_HEIGHT = 5;
    public static final int MAX_LONG_JUMP_WIDTH = 5;
    public static final float MAX_JUMP_VELOCITY_MULTIPLIER = 3.5714288f;
    private static final UniformInt TIME_BETWEEN_RAMS;
    private static final UniformInt TIME_BETWEEN_RAMS_SCREAMER;
    private static final TargetingConditions RAM_TARGET_CONDITIONS;
    private static final float SPEED_MULTIPLIER_WHEN_RAMMING = 3.0f;
    public static final int RAM_MIN_DISTANCE = 4;
    public static final float ADULT_RAM_KNOCKBACK_FORCE = 2.5f;
    public static final float BABY_RAM_KNOCKBACK_FORCE = 1.0f;
    
    protected static void initMemories(final Goat goat, final RandomSource random) {
        goat.getBrain().setMemory(MemoryModuleType.LONG_JUMP_COOLDOWN_TICKS, GoatAi.TIME_BETWEEN_LONG_JUMPS.sample(random));
        goat.getBrain().setMemory(MemoryModuleType.RAM_COOLDOWN_TICKS, GoatAi.TIME_BETWEEN_RAMS.sample(random));
    }
    
    protected static Brain<?> makeBrain(final Brain<Goat> brain) {
        initCoreActivity(brain);
        initIdleActivity(brain);
        initLongJumpActivity(brain);
        initRamActivity(brain);
        brain.setCoreActivities(ImmutableSet.of(Activity.CORE));
        brain.setDefaultActivity(Activity.IDLE);
        brain.useDefaultActivity();
        return brain;
    }
    
    private static void initCoreActivity(final Brain<Goat> brain) {
        brain.addActivity(Activity.CORE, 0, ImmutableList.of((BehaviorControl<? super Goat>)new Swim(0.8f), (BehaviorControl<? super Goat>)new AnimalPanic(2.0f), new LookAtTargetSink(45, 90), new MoveToTargetSink(), new CountDownCooldownTicks(MemoryModuleType.TEMPTATION_COOLDOWN_TICKS), new CountDownCooldownTicks(MemoryModuleType.LONG_JUMP_COOLDOWN_TICKS), new CountDownCooldownTicks(MemoryModuleType.RAM_COOLDOWN_TICKS)));
    }
    
    private static void initIdleActivity(final Brain<Goat> brain) {
        brain.addActivityWithConditions(Activity.IDLE, ImmutableList.of((Pair<Integer, ? extends BehaviorControl<? super Goat>>)Pair.of(0, SetEntityLookTargetSometimes.create(EntityType.PLAYER, 6.0f, UniformInt.of(30, 60))), Pair.of(0, new AnimalMakeLove(EntityType.GOAT)), Pair.of(1, new FollowTemptation(livingEntity -> 1.25f)), Pair.of(2, BabyFollowAdult.create(GoatAi.ADULT_FOLLOW_RANGE, 1.25f)), Pair.of(3, new RunOne(ImmutableList.of(Pair.of(RandomStroll.stroll(1.0f), 2), (Pair<OneShot<PathfinderMob>, Integer>)Pair.of(SetWalkTargetFromLookTarget.create(1.0f, 3), 2), (Pair<OneShot<PathfinderMob>, Integer>)Pair.of(new DoNothing(30, 60), 1))))), (Set<Pair<MemoryModuleType<?>, MemoryStatus>>)ImmutableSet.of(Pair.of(MemoryModuleType.RAM_TARGET, MemoryStatus.VALUE_ABSENT), (Pair<MemoryModuleType<Vec3>, MemoryStatus>)Pair.of(MemoryModuleType.LONG_JUMP_MID_JUMP, MemoryStatus.VALUE_ABSENT)));
    }
    
    private static void initLongJumpActivity(final Brain<Goat> brain) {
        brain.addActivityWithConditions(Activity.LONG_JUMP, ImmutableList.of((Pair<Integer, ? extends BehaviorControl<? super Goat>>)Pair.of(0, new LongJumpMidJump(GoatAi.TIME_BETWEEN_LONG_JUMPS, SoundEvents.GOAT_STEP)), Pair.of(1, new LongJumpToRandomPos(GoatAi.TIME_BETWEEN_LONG_JUMPS, 5, 5, 3.5714288f, goat -> goat.isScreamingGoat() ? SoundEvents.GOAT_SCREAMING_LONG_JUMP : SoundEvents.GOAT_LONG_JUMP))), (Set<Pair<MemoryModuleType<?>, MemoryStatus>>)ImmutableSet.of(Pair.of(MemoryModuleType.TEMPTING_PLAYER, MemoryStatus.VALUE_ABSENT), (Pair<MemoryModuleType<Player>, MemoryStatus>)Pair.of(MemoryModuleType.BREED_TARGET, MemoryStatus.VALUE_ABSENT), (Pair<MemoryModuleType<Player>, MemoryStatus>)Pair.of(MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT), (Pair<MemoryModuleType<Player>, MemoryStatus>)Pair.of(MemoryModuleType.LONG_JUMP_COOLDOWN_TICKS, MemoryStatus.VALUE_ABSENT)));
    }
    
    private static void initRamActivity(final Brain<Goat> brain) {
        brain.addActivityWithConditions(Activity.RAM, ImmutableList.of((Pair<Integer, ? extends BehaviorControl<? super Goat>>)Pair.of(0, new RamTarget(goat -> goat.isScreamingGoat() ? GoatAi.TIME_BETWEEN_RAMS_SCREAMER : GoatAi.TIME_BETWEEN_RAMS, GoatAi.RAM_TARGET_CONDITIONS, 3.0f, goat -> goat.isBaby() ? 1.0 : 2.5, goat -> goat.isScreamingGoat() ? SoundEvents.GOAT_SCREAMING_RAM_IMPACT : SoundEvents.GOAT_RAM_IMPACT, goat -> SoundEvents.GOAT_HORN_BREAK)), Pair.of(1, new PrepareRamNearestTarget(goat -> goat.isScreamingGoat() ? GoatAi.TIME_BETWEEN_RAMS_SCREAMER.getMinValue() : GoatAi.TIME_BETWEEN_RAMS.getMinValue(), 4, 7, 1.25f, GoatAi.RAM_TARGET_CONDITIONS, 20, goat -> goat.isScreamingGoat() ? SoundEvents.GOAT_SCREAMING_PREPARE_RAM : SoundEvents.GOAT_PREPARE_RAM))), (Set<Pair<MemoryModuleType<?>, MemoryStatus>>)ImmutableSet.of(Pair.of(MemoryModuleType.TEMPTING_PLAYER, MemoryStatus.VALUE_ABSENT), (Pair<MemoryModuleType<Player>, MemoryStatus>)Pair.of(MemoryModuleType.BREED_TARGET, MemoryStatus.VALUE_ABSENT), (Pair<MemoryModuleType<Player>, MemoryStatus>)Pair.of(MemoryModuleType.RAM_COOLDOWN_TICKS, MemoryStatus.VALUE_ABSENT)));
    }
    
    public static void updateActivity(final Goat brain) {
        brain.getBrain().setActiveActivityToFirstValid(ImmutableList.of(Activity.RAM, Activity.LONG_JUMP, Activity.IDLE));
    }
    
    static {
        ADULT_FOLLOW_RANGE = UniformInt.of(5, 16);
        TIME_BETWEEN_LONG_JUMPS = UniformInt.of(600, 1200);
        TIME_BETWEEN_RAMS = UniformInt.of(600, 6000);
        TIME_BETWEEN_RAMS_SCREAMER = UniformInt.of(100, 300);
        RAM_TARGET_CONDITIONS = TargetingConditions.forCombat().selector((entity, level) -> !entity.getType().equals(EntityType.GOAT) && (level.getGameRules().get(GameRules.MOB_GRIEFING) || !entity.getType().equals(EntityType.ARMOR_STAND)) && level.getWorldBorder().isWithinBounds(entity.getBoundingBox()));
    }
}
