// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal.allay;

import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.behavior.EntityTracker;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.entity.ai.behavior.BlockPosTracker;
import net.minecraft.world.entity.ai.behavior.PositionTracker;
import java.util.Optional;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import java.util.List;
import net.minecraft.world.entity.ai.behavior.RunOne;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.behavior.DoNothing;
import net.minecraft.world.entity.ai.behavior.SetWalkTargetFromLookTarget;
import net.minecraft.world.entity.ai.behavior.RandomStroll;
import net.minecraft.world.entity.ai.behavior.SetEntityLookTargetSometimes;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.ai.behavior.StayCloseToTarget;
import net.minecraft.world.entity.LivingEntity;
import java.util.function.Predicate;
import java.util.function.Function;
import net.minecraft.world.entity.ai.behavior.GoAndGiveItemsToTarget;
import com.mojang.datafixers.util.Pair;
import net.minecraft.world.entity.ai.behavior.GoToWantedItem;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import com.google.common.collect.ImmutableList;
import net.minecraft.world.entity.ai.behavior.CountDownCooldownTicks;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.behavior.MoveToTargetSink;
import net.minecraft.world.entity.ai.behavior.LookAtTargetSink;
import net.minecraft.world.entity.ai.behavior.AnimalPanic;
import net.minecraft.world.entity.ai.behavior.Swim;
import java.util.Set;
import com.google.common.collect.ImmutableSet;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.entity.ai.Brain;

public class AllayAi
{
    private static final float SPEED_MULTIPLIER_WHEN_IDLING = 1.0f;
    private static final float SPEED_MULTIPLIER_WHEN_FOLLOWING_DEPOSIT_TARGET = 2.25f;
    private static final float SPEED_MULTIPLIER_WHEN_RETRIEVING_ITEM = 1.75f;
    private static final float SPEED_MULTIPLIER_WHEN_PANICKING = 2.5f;
    private static final int CLOSE_ENOUGH_TO_TARGET = 4;
    private static final int TOO_FAR_FROM_TARGET = 16;
    private static final int MAX_LOOK_DISTANCE = 6;
    private static final int MIN_WAIT_DURATION = 30;
    private static final int MAX_WAIT_DURATION = 60;
    private static final int TIME_TO_FORGET_NOTEBLOCK = 600;
    private static final int DISTANCE_TO_WANTED_ITEM = 32;
    private static final int GIVE_ITEM_TIMEOUT_DURATION = 20;
    
    protected static Brain<?> makeBrain(final Brain<Allay> brain) {
        initCoreActivity(brain);
        initIdleActivity(brain);
        brain.setCoreActivities(ImmutableSet.of(Activity.CORE));
        brain.setDefaultActivity(Activity.IDLE);
        brain.useDefaultActivity();
        return brain;
    }
    
    private static void initCoreActivity(final Brain<Allay> brain) {
        brain.addActivity(Activity.CORE, 0, ImmutableList.of((BehaviorControl<? super Allay>)new Swim(0.8f), (BehaviorControl<? super Allay>)new AnimalPanic(2.5f), new LookAtTargetSink(45, 90), new MoveToTargetSink(), new CountDownCooldownTicks(MemoryModuleType.LIKED_NOTEBLOCK_COOLDOWN_TICKS), new CountDownCooldownTicks(MemoryModuleType.ITEM_PICKUP_COOLDOWN_TICKS)));
    }
    
    private static void initIdleActivity(final Brain<Allay> brain) {
        brain.addActivityWithConditions(Activity.IDLE, ImmutableList.of((Pair<Integer, ? extends BehaviorControl<? super Allay>>)Pair.of(0, GoToWantedItem.create(allay -> true, 1.75f, true, 32)), Pair.of(1, new GoAndGiveItemsToTarget(AllayAi::getItemDepositPosition, 2.25f, 20)), Pair.of(2, StayCloseToTarget.create(AllayAi::getItemDepositPosition, Predicate.not((Predicate<? super LivingEntity>)AllayAi::hasWantedItem), 4, 16, 2.25f)), Pair.of(3, SetEntityLookTargetSometimes.create(6.0f, UniformInt.of(30, 60))), Pair.of(4, new RunOne(ImmutableList.of(Pair.of(RandomStroll.fly(1.0f), 2), (Pair<BehaviorControl<PathfinderMob>, Integer>)Pair.of(SetWalkTargetFromLookTarget.create(1.0f, 3), 2), (Pair<BehaviorControl<PathfinderMob>, Integer>)Pair.of(new DoNothing(30, 60), 1))))), (Set<Pair<MemoryModuleType<?>, MemoryStatus>>)ImmutableSet.of());
    }
    
    public static void updateActivity(final Allay allay) {
        allay.getBrain().setActiveActivityToFirstValid(ImmutableList.of(Activity.IDLE));
    }
    
    public static void hearNoteblock(final LivingEntity entity, final BlockPos pos) {
        final Brain<?> brain = entity.getBrain();
        final GlobalPos globalPos = GlobalPos.of(entity.level().dimension(), pos);
        final Optional<GlobalPos> memory = brain.getMemory(MemoryModuleType.LIKED_NOTEBLOCK_POSITION);
        if (memory.isEmpty()) {
            brain.setMemory(MemoryModuleType.LIKED_NOTEBLOCK_POSITION, globalPos);
            brain.setMemory(MemoryModuleType.LIKED_NOTEBLOCK_COOLDOWN_TICKS, 600);
        }
        else if (memory.get().equals(globalPos)) {
            brain.setMemory(MemoryModuleType.LIKED_NOTEBLOCK_COOLDOWN_TICKS, 600);
        }
    }
    
    private static Optional<PositionTracker> getItemDepositPosition(final LivingEntity entity) {
        final Brain<?> brain = entity.getBrain();
        final Optional<GlobalPos> memory = brain.getMemory(MemoryModuleType.LIKED_NOTEBLOCK_POSITION);
        if (memory.isPresent()) {
            final GlobalPos globalPos = memory.get();
            if (shouldDepositItemsAtLikedNoteblock(entity, brain, globalPos)) {
                return (Optional<PositionTracker>)Optional.of(new BlockPosTracker(globalPos.pos().above()));
            }
            brain.eraseMemory(MemoryModuleType.LIKED_NOTEBLOCK_POSITION);
        }
        return getLikedPlayerPositionTracker(entity);
    }
    
    private static boolean hasWantedItem(final LivingEntity entity) {
        final Brain<?> brain = entity.getBrain();
        return brain.hasMemoryValue(MemoryModuleType.NEAREST_VISIBLE_WANTED_ITEM);
    }
    
    private static boolean shouldDepositItemsAtLikedNoteblock(final LivingEntity entity, final Brain<?> brain, final GlobalPos pos) {
        final Optional<Integer> memory = brain.getMemory(MemoryModuleType.LIKED_NOTEBLOCK_COOLDOWN_TICKS);
        final Level level = entity.level();
        return pos.isCloseEnough(level.dimension(), entity.blockPosition(), 1024) && level.getBlockState(pos.pos()).is(Blocks.NOTE_BLOCK) && memory.isPresent();
    }
    
    private static Optional<PositionTracker> getLikedPlayerPositionTracker(final LivingEntity entity) {
        return getLikedPlayer(entity).map(serverPlayer -> new EntityTracker(serverPlayer, true));
    }
    
    public static Optional<ServerPlayer> getLikedPlayer(final LivingEntity entity) {
        final Level level = entity.level();
        if (!level.isClientSide() && level instanceof ServerLevel) {
            final ServerLevel serverLevel = (ServerLevel)level;
            final Optional<UUID> memory = entity.getBrain().getMemory(MemoryModuleType.LIKED_PLAYER);
            if (memory.isPresent()) {
                final Entity entity2 = serverLevel.getEntity(memory.get());
                if (entity2 instanceof final ServerPlayer serverPlayer) {
                    if ((serverPlayer.gameMode.isSurvival() || serverPlayer.gameMode.isCreative()) && serverPlayer.closerThan(entity, 64.0)) {
                        return Optional.of(serverPlayer);
                    }
                }
                return Optional.empty();
            }
        }
        return Optional.empty();
    }
}
