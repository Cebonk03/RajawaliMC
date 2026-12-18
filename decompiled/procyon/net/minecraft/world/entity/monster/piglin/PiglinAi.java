// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.monster.piglin;

import net.minecraft.util.TimeUtil;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.entity.ai.behavior.SetEntityLookTargetSometimes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.gamerules.GameRules;
import java.util.function.Predicate;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.Mob;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import java.util.Iterator;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.player.Player;
import org.bukkit.event.entity.PiglinBarterEvent;
import java.util.Collections;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.function.Function;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.bukkit.event.entity.EntityRemoveEvent;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.monster.hoglin.Hoglin;
import java.util.Optional;
import net.minecraft.sounds.SoundEvent;
import java.util.function.Consumer;
import java.util.Objects;
import net.minecraft.world.entity.ai.behavior.CopyMemoryWithExpiry;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.behavior.SetWalkTargetFromLookTarget;
import net.minecraft.world.entity.ai.behavior.InteractWith;
import net.minecraft.world.entity.ai.behavior.RunOne;
import net.minecraft.world.entity.ai.behavior.DismountOrSkipMounting;
import net.minecraft.world.entity.ai.behavior.declarative.Trigger;
import net.minecraft.world.entity.ai.behavior.TriggerGate;
import net.minecraft.world.entity.ai.behavior.Mount;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.behavior.SetWalkTargetAwayFrom;
import net.minecraft.world.entity.ai.behavior.GoToWantedItem;
import java.util.List;
import net.minecraft.world.entity.ai.behavior.DoNothing;
import net.minecraft.world.entity.ai.behavior.RandomStroll;
import com.mojang.datafixers.util.Pair;
import net.minecraft.world.entity.ai.behavior.GoToTargetLocation;
import net.minecraft.world.entity.ai.behavior.EraseMemoryIf;
import net.minecraft.world.entity.ai.behavior.CrossbowAttack;
import net.minecraft.world.entity.ai.behavior.MeleeAttack;
import net.minecraft.world.entity.ai.behavior.SpearRetreat;
import net.minecraft.world.entity.ai.behavior.SpearAttack;
import net.minecraft.world.entity.ai.behavior.SpearApproach;
import net.minecraft.world.entity.ai.behavior.SetWalkTargetFromAttackTargetIfTargetOutOfReach;
import net.minecraft.world.entity.ai.behavior.BackUpIfTooClose;
import net.minecraft.world.entity.ai.behavior.StopAttackingIfTargetInvalid;
import net.minecraft.world.entity.ai.behavior.SetLookAndInteract;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.OneShot;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.behavior.StartAttacking;
import net.minecraft.world.entity.ai.behavior.SetEntityLookTarget;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import com.google.common.collect.ImmutableList;
import net.minecraft.world.entity.ai.behavior.StopBeingAngryIfTargetDead;
import net.minecraft.world.entity.ai.behavior.StartCelebratingIfTargetDead;
import net.minecraft.world.entity.ai.behavior.InteractWithDoor;
import net.minecraft.world.entity.ai.behavior.MoveToTargetSink;
import net.minecraft.world.entity.ai.behavior.LookAtTargetSink;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.util.RandomSource;
import java.util.Set;
import com.google.common.collect.ImmutableSet;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.item.Item;

public class PiglinAi
{
    public static final int REPELLENT_DETECTION_RANGE_HORIZONTAL = 8;
    public static final int REPELLENT_DETECTION_RANGE_VERTICAL = 4;
    public static final Item BARTERING_ITEM;
    private static final int PLAYER_ANGER_RANGE = 16;
    private static final int ANGER_DURATION = 600;
    private static final int ADMIRE_DURATION = 119;
    private static final int MAX_DISTANCE_TO_WALK_TO_ITEM = 9;
    private static final int MAX_TIME_TO_WALK_TO_ITEM = 200;
    private static final int HOW_LONG_TIME_TO_DISABLE_ADMIRE_WALKING_IF_CANT_REACH_ITEM = 200;
    private static final int CELEBRATION_TIME = 300;
    protected static final UniformInt TIME_BETWEEN_HUNTS;
    private static final int BABY_FLEE_DURATION_AFTER_GETTING_HIT = 100;
    private static final int HIT_BY_PLAYER_MEMORY_TIMEOUT = 400;
    private static final int MAX_WALK_DISTANCE_TO_START_RIDING = 8;
    private static final UniformInt RIDE_START_INTERVAL;
    private static final UniformInt RIDE_DURATION;
    private static final UniformInt RETREAT_DURATION;
    private static final int MELEE_ATTACK_COOLDOWN = 20;
    private static final int EAT_COOLDOWN = 200;
    private static final int DESIRED_DISTANCE_FROM_ENTITY_WHEN_AVOIDING = 12;
    private static final int MAX_LOOK_DIST = 8;
    private static final int MAX_LOOK_DIST_FOR_PLAYER_HOLDING_LOVED_ITEM = 14;
    private static final int INTERACTION_RANGE = 8;
    private static final int MIN_DESIRED_DIST_FROM_TARGET_WHEN_HOLDING_CROSSBOW = 5;
    private static final float SPEED_WHEN_STRAFING_BACK_FROM_TARGET = 0.75f;
    private static final int DESIRED_DISTANCE_FROM_ZOMBIFIED = 6;
    private static final UniformInt AVOID_ZOMBIFIED_DURATION;
    private static final UniformInt BABY_AVOID_NEMESIS_DURATION;
    private static final float PROBABILITY_OF_CELEBRATION_DANCE = 0.1f;
    private static final float SPEED_MULTIPLIER_WHEN_AVOIDING = 1.0f;
    private static final float SPEED_MULTIPLIER_WHEN_RETREATING = 1.0f;
    private static final float SPEED_MULTIPLIER_WHEN_MOUNTING = 0.8f;
    private static final float SPEED_MULTIPLIER_WHEN_GOING_TO_WANTED_ITEM = 1.0f;
    private static final float SPEED_MULTIPLIER_WHEN_GOING_TO_CELEBRATE_LOCATION = 1.0f;
    private static final float SPEED_MULTIPLIER_WHEN_DANCING = 0.6f;
    private static final float SPEED_MULTIPLIER_WHEN_IDLING = 0.6f;
    
    protected static Brain<?> makeBrain(final Piglin piglin, final Brain<Piglin> brain) {
        initCoreActivity(brain);
        initIdleActivity(brain);
        initAdmireItemActivity(brain);
        initFightActivity(piglin, brain);
        initCelebrateActivity(brain);
        initRetreatActivity(brain);
        initRideHoglinActivity(brain);
        brain.setCoreActivities(ImmutableSet.of(Activity.CORE));
        brain.setDefaultActivity(Activity.IDLE);
        brain.useDefaultActivity();
        return brain;
    }
    
    protected static void initMemories(final Piglin piglin, final RandomSource random) {
        final int i = PiglinAi.TIME_BETWEEN_HUNTS.sample(random);
        piglin.getBrain().setMemoryWithExpiry(MemoryModuleType.HUNTED_RECENTLY, true, i);
    }
    
    private static void initCoreActivity(final Brain<Piglin> brain) {
        brain.addActivity(Activity.CORE, 0, ImmutableList.of((BehaviorControl<? super Piglin>)new LookAtTargetSink(45, 90), new MoveToTargetSink(), InteractWithDoor.create(), babyAvoidNemesis(), avoidZombified(), StopHoldingItemIfNoLongerAdmiring.create(), StartAdmiringItemIfSeen.create(119), StartCelebratingIfTargetDead.create(300, PiglinAi::wantsToDance), StopBeingAngryIfTargetDead.create()));
    }
    
    private static void initIdleActivity(final Brain<Piglin> brain) {
        brain.addActivity(Activity.IDLE, 10, ImmutableList.of((BehaviorControl<? super Piglin>)SetEntityLookTarget.create(PiglinAi::isPlayerHoldingLovedItem, 14.0f), StartAttacking.create((level, piglin) -> piglin.isAdult(), PiglinAi::findNearestValidAttackTarget), BehaviorBuilder.triggerIf(Piglin::canHunt, (OneShot<? super LivingEntity>)StartHuntingHoglin.create()), avoidRepellent(), babySometimesRideBabyHoglin(), createIdleLookBehaviors(), createIdleMovementBehaviors(), SetLookAndInteract.create(EntityType.PLAYER, 4)));
    }
    
    private static void initFightActivity(final Piglin piglin, final Brain<Piglin> brain) {
        brain.addActivityAndRemoveMemoryWhenStopped(Activity.FIGHT, 10, ImmutableList.of((BehaviorControl<? super Piglin>)StopAttackingIfTargetInvalid.create((level, entity) -> !isNearestValidAttackTarget(level, piglin, entity)), BehaviorBuilder.triggerIf(PiglinAi::hasCrossbow, (OneShot<? super LivingEntity>)BackUpIfTooClose.create(5, 0.75f)), SetWalkTargetFromAttackTargetIfTargetOutOfReach.create(1.0f), new SpearApproach(1.0, 10.0f), new SpearAttack(1.0, 1.0, 10.0f, 2.0f), new SpearRetreat(1.0), MeleeAttack.create(20), (BehaviorControl<? super Piglin>)new CrossbowAttack(), RememberIfHoglinWasKilled.create(), EraseMemoryIf.create(PiglinAi::isNearZombified, MemoryModuleType.ATTACK_TARGET)), MemoryModuleType.ATTACK_TARGET);
    }
    
    private static void initCelebrateActivity(final Brain<Piglin> brain) {
        brain.addActivityAndRemoveMemoryWhenStopped(Activity.CELEBRATE, 10, ImmutableList.of((BehaviorControl<? super Piglin>)avoidRepellent(), SetEntityLookTarget.create(PiglinAi::isPlayerHoldingLovedItem, 14.0f), StartAttacking.create((level, piglin) -> piglin.isAdult(), PiglinAi::findNearestValidAttackTarget), BehaviorBuilder.triggerIf(level -> !level.isDancing(), GoToTargetLocation.create(MemoryModuleType.CELEBRATE_LOCATION, 2, 1.0f)), BehaviorBuilder.triggerIf(Piglin::isDancing, GoToTargetLocation.create(MemoryModuleType.CELEBRATE_LOCATION, 4, 0.6f)), (BehaviorControl<? super Piglin>)new BehaviorControl((List<Pair<? extends BehaviorControl<? super Piglin>, Integer>>)ImmutableList.of(Pair.of(SetEntityLookTarget.create(EntityType.PIGLIN, 8.0f), 1), (Pair<OneShot<LivingEntity>, Integer>)Pair.of(RandomStroll.stroll(0.6f, 2, 1), 1), (Pair<OneShot<LivingEntity>, Integer>)Pair.of(new DoNothing(10, 20), 1)))), MemoryModuleType.CELEBRATE_LOCATION);
    }
    
    private static void initAdmireItemActivity(final Brain<Piglin> brain) {
        brain.addActivityAndRemoveMemoryWhenStopped(Activity.ADMIRE_ITEM, 10, ImmutableList.of((BehaviorControl<? super Piglin>)GoToWantedItem.create(PiglinAi::isNotHoldingLovedItemInOffHand, 1.0f, true, 9), StopAdmiringIfItemTooFarAway.create(9), StopAdmiringIfTiredOfTryingToReachItem.create(200, 200)), MemoryModuleType.ADMIRING_ITEM);
    }
    
    private static void initRetreatActivity(final Brain<Piglin> brain) {
        brain.addActivityAndRemoveMemoryWhenStopped(Activity.AVOID, 10, ImmutableList.of(SetWalkTargetAwayFrom.entity(MemoryModuleType.AVOID_TARGET, 1.0f, 12, true), createIdleLookBehaviors(), createIdleMovementBehaviors(), EraseMemoryIf.create(PiglinAi::wantsToStopFleeing, MemoryModuleType.AVOID_TARGET)), MemoryModuleType.AVOID_TARGET);
    }
    
    private static void initRideHoglinActivity(final Brain<Piglin> brain) {
        brain.addActivityAndRemoveMemoryWhenStopped(Activity.RIDE, 10, ImmutableList.of((BehaviorControl<? super Piglin>)Mount.create(0.8f), SetEntityLookTarget.create(PiglinAi::isPlayerHoldingLovedItem, 8.0f), BehaviorBuilder.sequence(BehaviorBuilder.triggerIf(Entity::isPassenger), TriggerGate.triggerOneShuffled((List<Pair<? extends Trigger<? super LivingEntity>, Integer>>)ImmutableList.builder().addAll(createLookBehaviors()).add(Pair.of(BehaviorBuilder.triggerIf(piglin -> true), 1)).build())), DismountOrSkipMounting.create(8, PiglinAi::wantsToStopRiding)), MemoryModuleType.RIDE_TARGET);
    }
    
    private static ImmutableList<Pair<OneShot<LivingEntity>, Integer>> createLookBehaviors() {
        return ImmutableList.of(Pair.of(SetEntityLookTarget.create(EntityType.PLAYER, 8.0f), 1), Pair.of(SetEntityLookTarget.create(EntityType.PIGLIN, 8.0f), 1), Pair.of(SetEntityLookTarget.create(8.0f), 1));
    }
    
    private static RunOne<LivingEntity> createIdleLookBehaviors() {
        return new RunOne<LivingEntity>((List<Pair<? extends BehaviorControl<? super LivingEntity>, Integer>>)ImmutableList.builder().addAll((Iterable<? extends Pair<DoNothing, Integer>>)createLookBehaviors()).add(Pair.of(new DoNothing(30, 60), 1)).build());
    }
    
    private static RunOne<Piglin> createIdleMovementBehaviors() {
        return new RunOne<Piglin>((List<Pair<? extends BehaviorControl<? super Piglin>, Integer>>)ImmutableList.of(Pair.of(RandomStroll.stroll(0.6f), 2), (Pair<OneShot<PathfinderMob>, Integer>)Pair.of(InteractWith.of(EntityType.PIGLIN, 8, MemoryModuleType.INTERACTION_TARGET, 0.6f, 2), 2), (Pair<OneShot<PathfinderMob>, Integer>)Pair.of(BehaviorBuilder.triggerIf(PiglinAi::doesntSeeAnyPlayerHoldingLovedItem, SetWalkTargetFromLookTarget.create(0.6f, 3)), 2), (Pair<OneShot<PathfinderMob>, Integer>)Pair.of(new DoNothing(30, 60), 1)));
    }
    
    private static BehaviorControl<PathfinderMob> avoidRepellent() {
        return SetWalkTargetAwayFrom.pos(MemoryModuleType.NEAREST_REPELLENT, 1.0f, 8, false);
    }
    
    private static BehaviorControl<Piglin> babyAvoidNemesis() {
        return CopyMemoryWithExpiry.create(Piglin::isBaby, MemoryModuleType.NEAREST_VISIBLE_NEMESIS, MemoryModuleType.AVOID_TARGET, PiglinAi.BABY_AVOID_NEMESIS_DURATION);
    }
    
    private static BehaviorControl<Piglin> avoidZombified() {
        return CopyMemoryWithExpiry.create(PiglinAi::isNearZombified, MemoryModuleType.NEAREST_VISIBLE_ZOMBIFIED, MemoryModuleType.AVOID_TARGET, PiglinAi.AVOID_ZOMBIFIED_DURATION);
    }
    
    protected static void updateActivity(final Piglin piglin) {
        final Brain<Piglin> brain = piglin.getBrain();
        final Activity activity = brain.getActiveNonCoreActivity().orElse(null);
        brain.setActiveActivityToFirstValid(ImmutableList.of(Activity.ADMIRE_ITEM, Activity.FIGHT, Activity.AVOID, Activity.CELEBRATE, Activity.RIDE, Activity.IDLE));
        final Activity activity2 = brain.getActiveNonCoreActivity().orElse(null);
        if (activity != activity2) {
            final Optional<SoundEvent> soundForCurrentActivity = getSoundForCurrentActivity(piglin);
            Objects.requireNonNull(piglin);
            soundForCurrentActivity.ifPresent(piglin::makeSound);
        }
        piglin.setAggressive(brain.hasMemoryValue(MemoryModuleType.ATTACK_TARGET));
        if (!brain.hasMemoryValue(MemoryModuleType.RIDE_TARGET) && isBabyRidingBaby(piglin)) {
            piglin.stopRiding();
        }
        if (!brain.hasMemoryValue(MemoryModuleType.CELEBRATE_LOCATION)) {
            brain.eraseMemory(MemoryModuleType.DANCING);
        }
        piglin.setDancing(brain.hasMemoryValue(MemoryModuleType.DANCING));
    }
    
    private static boolean isBabyRidingBaby(final Piglin passenger) {
        if (!passenger.isBaby()) {
            return false;
        }
        final Entity vehicle = passenger.getVehicle();
        return (vehicle instanceof Piglin && ((Piglin)vehicle).isBaby()) || (vehicle instanceof Hoglin && ((Hoglin)vehicle).isBaby());
    }
    
    protected static void pickUpItem(final ServerLevel level, final Piglin piglin, final ItemEntity itemEntity) {
        stopWalking(piglin);
        if (CraftEventFactory.callEntityPickupItemEvent(piglin, itemEntity, itemEntity.getItem().is(Items.GOLD_NUGGET) ? 0 : (itemEntity.getItem().getCount() - 1)).isCancelled()) {
            return;
        }
        piglin.onItemPickup(itemEntity);
        ItemStack item;
        if (itemEntity.getItem().is(Items.GOLD_NUGGET)) {
            piglin.take(itemEntity, itemEntity.getItem().getCount());
            item = itemEntity.getItem();
            itemEntity.discard(EntityRemoveEvent.Cause.PICKUP);
        }
        else {
            piglin.take(itemEntity, 1);
            item = removeOneItemFromItemEntity(itemEntity);
        }
        if (isLovedItem(item, piglin)) {
            piglin.getBrain().eraseMemory(MemoryModuleType.TIME_TRYING_TO_REACH_ADMIRE_ITEM);
            holdInOffhand(level, piglin, item);
            admireGoldItem(piglin);
        }
        else if (isFood(item) && !hasEatenRecently(piglin)) {
            eat(piglin);
        }
        else {
            final boolean flag = !piglin.equipItemIfPossible(level, item, null).equals(ItemStack.EMPTY);
            if (!flag) {
                putInInventory(piglin, item);
            }
        }
    }
    
    private static void holdInOffhand(final ServerLevel level, final Piglin piglin, final ItemStack stack) {
        if (isHoldingItemInOffHand(piglin)) {
            piglin.forceDrops = true;
            piglin.spawnAtLocation(level, piglin.getItemInHand(InteractionHand.OFF_HAND));
            piglin.forceDrops = false;
        }
        piglin.holdInOffHand(stack);
    }
    
    private static ItemStack removeOneItemFromItemEntity(final ItemEntity itemEntity) {
        final ItemStack item = itemEntity.getItem();
        final ItemStack itemStack = item.split(1);
        if (item.isEmpty()) {
            itemEntity.discard(EntityRemoveEvent.Cause.PICKUP);
        }
        else {
            itemEntity.setItem(item);
        }
        return itemStack;
    }
    
    protected static void stopHoldingOffHandItem(final ServerLevel level, final Piglin piglin, final boolean barter) {
        final ItemStack itemInHand = piglin.getItemInHand(InteractionHand.OFF_HAND);
        piglin.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
        if (piglin.isAdult()) {
            final boolean isBarterCurrency = isBarterCurrency(itemInHand, piglin);
            if (barter && isBarterCurrency) {
                final PiglinBarterEvent event = CraftEventFactory.callPiglinBarterEvent(piglin, getBarterResponseItems(piglin), itemInHand);
                if (!event.isCancelled()) {
                    throwItems(piglin, (List<ItemStack>)event.getOutcome().stream().map((Function<? super Object, ?>)CraftItemStack::asNMSCopy).collect((Collector<? super Object, ?, List<? super Object>>)Collectors.toList()));
                }
            }
            else if (!isBarterCurrency) {
                final boolean flag = !piglin.equipItemIfPossible(level, itemInHand).isEmpty();
                if (!flag) {
                    putInInventory(piglin, itemInHand);
                }
            }
        }
        else {
            final boolean isBarterCurrency = !piglin.equipItemIfPossible(level, itemInHand).isEmpty();
            if (!isBarterCurrency) {
                final ItemStack mainHandItem = piglin.getMainHandItem();
                if (isLovedItem(mainHandItem, piglin)) {
                    putInInventory(piglin, mainHandItem);
                }
                else {
                    throwItems(piglin, Collections.singletonList(mainHandItem));
                }
                piglin.holdInMainHand(itemInHand);
            }
        }
    }
    
    protected static void cancelAdmiring(final ServerLevel level, final Piglin piglin) {
        if (isAdmiringItem(piglin) && !piglin.getOffhandItem().isEmpty()) {
            piglin.forceDrops = true;
            piglin.spawnAtLocation(level, piglin.getOffhandItem());
            piglin.forceDrops = false;
            piglin.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
        }
    }
    
    private static void putInInventory(final Piglin piglin, final ItemStack stack) {
        final ItemStack itemStack = piglin.addToInventory(stack);
        throwItemsTowardRandomPos(piglin, Collections.singletonList(itemStack));
    }
    
    private static void throwItems(final Piglin pilgin, final List<ItemStack> stacks) {
        final Optional<Player> memory = pilgin.getBrain().getMemory(MemoryModuleType.NEAREST_VISIBLE_PLAYER);
        if (memory.isPresent()) {
            throwItemsTowardPlayer(pilgin, memory.get(), stacks);
        }
        else {
            throwItemsTowardRandomPos(pilgin, stacks);
        }
    }
    
    private static void throwItemsTowardRandomPos(final Piglin piglin, final List<ItemStack> stacks) {
        throwItemsTowardPos(piglin, stacks, getRandomNearbyPos(piglin));
    }
    
    private static void throwItemsTowardPlayer(final Piglin piglin, final Player player, final List<ItemStack> stacks) {
        throwItemsTowardPos(piglin, stacks, player.position());
    }
    
    private static void throwItemsTowardPos(final Piglin piglin, final List<ItemStack> stacks, final Vec3 pos) {
        if (!stacks.isEmpty()) {
            piglin.swing(InteractionHand.OFF_HAND);
            for (final ItemStack itemStack : stacks) {
                BehaviorUtils.throwItem(piglin, itemStack, pos.add(0.0, 1.0, 0.0));
            }
        }
    }
    
    private static List<ItemStack> getBarterResponseItems(final Piglin piglin) {
        final LootTable lootTable = piglin.level().getServer().reloadableRegistries().getLootTable(BuiltInLootTables.PIGLIN_BARTERING);
        final List<ItemStack> randomItems = lootTable.getRandomItems(new LootParams.Builder((ServerLevel)piglin.level()).withParameter(LootContextParams.THIS_ENTITY, piglin).create(LootContextParamSets.PIGLIN_BARTER));
        return randomItems;
    }
    
    private static boolean wantsToDance(final LivingEntity piglin, final LivingEntity target) {
        return target.getType() == EntityType.HOGLIN && RandomSource.create(piglin.level().getGameTime()).nextFloat() < 0.1f;
    }
    
    protected static boolean wantsToPickup(final Piglin piglin, final ItemStack stack) {
        if (piglin.isBaby() && stack.is(ItemTags.IGNORED_BY_PIGLIN_BABIES)) {
            return false;
        }
        if (stack.is(ItemTags.PIGLIN_REPELLENTS)) {
            return false;
        }
        if (isAdmiringDisabled(piglin) && piglin.getBrain().hasMemoryValue(MemoryModuleType.ATTACK_TARGET)) {
            return false;
        }
        if (isBarterCurrency(stack, piglin)) {
            return isNotHoldingLovedItemInOffHand(piglin);
        }
        final boolean canAddToInventory = piglin.canAddToInventory(stack);
        if (stack.is(Items.GOLD_NUGGET)) {
            return canAddToInventory;
        }
        if (isFood(stack)) {
            return !hasEatenRecently(piglin) && canAddToInventory;
        }
        return isLovedItem(stack, piglin) ? (isNotHoldingLovedItemInOffHand(piglin) && canAddToInventory) : piglin.canReplaceCurrentItem(stack);
    }
    
    protected static boolean isLovedItem(final ItemStack item, final Piglin piglin) {
        return isLovedItem(item) || piglin.interestItems.contains(item.getItem()) || piglin.allowedBarterItems.contains(item.getItem());
    }
    
    protected static boolean isLovedItem(final ItemStack item) {
        return item.is(ItemTags.PIGLIN_LOVED);
    }
    
    private static boolean wantsToStopRiding(final Piglin piglin, final Entity vehicle) {
        if (vehicle instanceof final Mob mob) {
            if (!mob.isBaby() || !mob.isAlive() || wasHurtRecently(piglin) || wasHurtRecently(mob) || (mob instanceof Piglin && mob.getVehicle() == null)) {
                return true;
            }
        }
        return false;
    }
    
    private static boolean isNearestValidAttackTarget(final ServerLevel level, final Piglin piglin, final LivingEntity target) {
        return findNearestValidAttackTarget(level, piglin).filter(livingEntity -> livingEntity == target).isPresent();
    }
    
    private static boolean isNearZombified(final Piglin piglin) {
        final Brain<Piglin> brain = piglin.getBrain();
        if (brain.hasMemoryValue(MemoryModuleType.NEAREST_VISIBLE_ZOMBIFIED)) {
            final LivingEntity livingEntity = brain.getMemory(MemoryModuleType.NEAREST_VISIBLE_ZOMBIFIED).get();
            return piglin.closerThan(livingEntity, 6.0);
        }
        return false;
    }
    
    private static Optional<? extends LivingEntity> findNearestValidAttackTarget(final ServerLevel level, final Piglin piglin) {
        final Brain<Piglin> brain = piglin.getBrain();
        if (isNearZombified(piglin)) {
            return Optional.empty();
        }
        final Optional<LivingEntity> livingEntityFromUuidMemory = BehaviorUtils.getLivingEntityFromUUIDMemory(piglin, MemoryModuleType.ANGRY_AT);
        if (livingEntityFromUuidMemory.isPresent() && Sensor.isEntityAttackableIgnoringLineOfSight(level, piglin, livingEntityFromUuidMemory.get())) {
            return livingEntityFromUuidMemory;
        }
        if (brain.hasMemoryValue(MemoryModuleType.UNIVERSAL_ANGER)) {
            final Optional<Player> memory = brain.getMemory(MemoryModuleType.NEAREST_VISIBLE_ATTACKABLE_PLAYER);
            if (memory.isPresent()) {
                return memory;
            }
        }
        final Optional<Mob> memory2 = brain.getMemory(MemoryModuleType.NEAREST_VISIBLE_NEMESIS);
        if (memory2.isPresent()) {
            return memory2;
        }
        final Optional<Player> memory3 = brain.getMemory(MemoryModuleType.NEAREST_TARGETABLE_PLAYER_NOT_WEARING_GOLD);
        return (memory3.isPresent() && Sensor.isEntityAttackable(level, piglin, memory3.get())) ? memory3 : Optional.empty();
    }
    
    public static void angerNearbyPiglins(final ServerLevel level, final Player player, final boolean requireLineOfSight) {
        if (!player.level().paperConfig().entities.behavior.piglinsGuardChests) {
            return;
        }
        final List<Piglin> entitiesOfClass = player.level().getEntitiesOfClass(Piglin.class, player.getBoundingBox().inflate(16.0));
        entitiesOfClass.stream().filter((Predicate<? super Object>)PiglinAi::isIdle).filter(piglin -> !requireLineOfSight || BehaviorUtils.canSee(piglin, player)).forEach(piglin -> {
            if (level.getGameRules().get(GameRules.UNIVERSAL_ANGER)) {
                setAngerTargetToNearestTargetablePlayerIfFound(level, piglin, player);
            }
            else {
                setAngerTarget(level, piglin, player);
            }
        });
    }
    
    public static InteractionResult mobInteract(final ServerLevel level, final Piglin piglin, final Player player, final InteractionHand hand) {
        final ItemStack itemInHand = player.getItemInHand(hand);
        if (canAdmire(piglin, itemInHand)) {
            final ItemStack itemStack = itemInHand.consumeAndReturn(1, player);
            holdInOffhand(level, piglin, itemStack);
            admireGoldItem(piglin);
            stopWalking(piglin);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }
    
    protected static boolean canAdmire(final Piglin piglin, final ItemStack stack) {
        return !isAdmiringDisabled(piglin) && !isAdmiringItem(piglin) && piglin.isAdult() && isBarterCurrency(stack, piglin);
    }
    
    protected static void wasHurtBy(final ServerLevel level, final Piglin piglin, final LivingEntity entity) {
        if (!(entity instanceof Piglin)) {
            if (isHoldingItemInOffHand(piglin)) {
                stopHoldingOffHandItem(level, piglin, false);
            }
            final Brain<Piglin> brain = piglin.getBrain();
            brain.eraseMemory(MemoryModuleType.CELEBRATE_LOCATION);
            brain.eraseMemory(MemoryModuleType.DANCING);
            brain.eraseMemory(MemoryModuleType.ADMIRING_ITEM);
            if (entity instanceof Player) {
                brain.setMemoryWithExpiry(MemoryModuleType.ADMIRING_DISABLED, true, 400L);
            }
            getAvoidTarget(piglin).ifPresent(avoidTarget -> {
                if (avoidTarget.getType() != entity.getType()) {
                    brain.eraseMemory(MemoryModuleType.AVOID_TARGET);
                }
                return;
            });
            if (piglin.isBaby()) {
                brain.setMemoryWithExpiry(MemoryModuleType.AVOID_TARGET, entity, 100L);
                if (Sensor.isEntityAttackableIgnoringLineOfSight(level, piglin, entity)) {
                    broadcastAngerTarget(level, piglin, entity);
                }
            }
            else if (entity.getType() == EntityType.HOGLIN && hoglinsOutnumberPiglins(piglin)) {
                setAvoidTargetAndDontHuntForAWhile(piglin, entity);
                broadcastRetreat(piglin, entity);
            }
            else {
                maybeRetaliate(level, piglin, entity);
            }
        }
    }
    
    protected static void maybeRetaliate(final ServerLevel level, final AbstractPiglin piglin, final LivingEntity entity) {
        if (!piglin.getBrain().isActive(Activity.AVOID) && Sensor.isEntityAttackableIgnoringLineOfSight(level, piglin, entity) && !BehaviorUtils.isOtherTargetMuchFurtherAwayThanCurrentAttackTarget(piglin, entity, 4.0)) {
            if (entity.getType() == EntityType.PLAYER && level.getGameRules().get(GameRules.UNIVERSAL_ANGER)) {
                setAngerTargetToNearestTargetablePlayerIfFound(level, piglin, entity);
                broadcastUniversalAnger(level, piglin);
            }
            else {
                setAngerTarget(level, piglin, entity);
                broadcastAngerTarget(level, piglin, entity);
            }
        }
    }
    
    public static Optional<SoundEvent> getSoundForCurrentActivity(final Piglin piglin) {
        return piglin.getBrain().getActiveNonCoreActivity().map(activity -> getSoundForActivity(piglin, activity));
    }
    
    private static SoundEvent getSoundForActivity(final Piglin piglin, final Activity activity) {
        if (activity == Activity.FIGHT) {
            return SoundEvents.PIGLIN_ANGRY;
        }
        if (piglin.isConverting()) {
            return SoundEvents.PIGLIN_RETREAT;
        }
        if (activity == Activity.AVOID && isNearAvoidTarget(piglin)) {
            return SoundEvents.PIGLIN_RETREAT;
        }
        if (activity == Activity.ADMIRE_ITEM) {
            return SoundEvents.PIGLIN_ADMIRING_ITEM;
        }
        if (activity == Activity.CELEBRATE) {
            return SoundEvents.PIGLIN_CELEBRATE;
        }
        if (seesPlayerHoldingLovedItem(piglin)) {
            return SoundEvents.PIGLIN_JEALOUS;
        }
        return isNearRepellent(piglin) ? SoundEvents.PIGLIN_RETREAT : SoundEvents.PIGLIN_AMBIENT;
    }
    
    private static boolean isNearAvoidTarget(final Piglin piglin) {
        final Brain<Piglin> brain = piglin.getBrain();
        return brain.hasMemoryValue(MemoryModuleType.AVOID_TARGET) && brain.getMemory(MemoryModuleType.AVOID_TARGET).get().closerThan(piglin, 12.0);
    }
    
    protected static List<AbstractPiglin> getVisibleAdultPiglins(final Piglin piglin) {
        return piglin.getBrain().getMemory(MemoryModuleType.NEAREST_VISIBLE_ADULT_PIGLINS).orElse((List<AbstractPiglin>)ImmutableList.of());
    }
    
    private static List<AbstractPiglin> getAdultPiglins(final AbstractPiglin piglin) {
        return piglin.getBrain().getMemory(MemoryModuleType.NEARBY_ADULT_PIGLINS).orElse((List<AbstractPiglin>)ImmutableList.of());
    }
    
    public static boolean isWearingSafeArmor(final LivingEntity entity) {
        for (final EquipmentSlot equipmentSlot : EquipmentSlotGroup.ARMOR) {
            if (entity.getItemBySlot(equipmentSlot).is(ItemTags.PIGLIN_SAFE_ARMOR)) {
                return true;
            }
        }
        return false;
    }
    
    private static void stopWalking(final Piglin piglin) {
        piglin.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        piglin.getNavigation().stop();
    }
    
    private static BehaviorControl<LivingEntity> babySometimesRideBabyHoglin() {
        final SetEntityLookTargetSometimes.Ticker ticker = new SetEntityLookTargetSometimes.Ticker(PiglinAi.RIDE_START_INTERVAL);
        return CopyMemoryWithExpiry.create(entity -> entity.isBaby() && ticker.tickDownAndCheck(entity.level().random), MemoryModuleType.NEAREST_VISIBLE_BABY_HOGLIN, MemoryModuleType.RIDE_TARGET, PiglinAi.RIDE_DURATION);
    }
    
    protected static void broadcastAngerTarget(final ServerLevel level, final AbstractPiglin piglin, final LivingEntity angerTarget) {
        getAdultPiglins(piglin).forEach(abstractPiglin -> {
            if (angerTarget.getType() != EntityType.HOGLIN || (abstractPiglin.canHunt() && ((Hoglin)angerTarget).canBeHunted())) {
                setAngerTargetIfCloserThanCurrent(level, abstractPiglin, angerTarget);
            }
        });
    }
    
    protected static void broadcastUniversalAnger(final ServerLevel level, final AbstractPiglin piglin) {
        getAdultPiglins(piglin).forEach(abstractPiglin -> getNearestVisibleTargetablePlayer(abstractPiglin).ifPresent(player -> setAngerTarget(level, abstractPiglin, player)));
    }
    
    protected static void setAngerTarget(final ServerLevel level, final AbstractPiglin piglin, final LivingEntity angerTarget) {
        if (Sensor.isEntityAttackableIgnoringLineOfSight(level, piglin, angerTarget)) {
            piglin.getBrain().eraseMemory(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE);
            piglin.getBrain().setMemoryWithExpiry(MemoryModuleType.ANGRY_AT, angerTarget.getUUID(), 600L);
            if (angerTarget.getType() == EntityType.HOGLIN && piglin.canHunt()) {
                dontKillAnyMoreHoglinsForAWhile(piglin);
            }
            if (angerTarget.getType() == EntityType.PLAYER && level.getGameRules().get(GameRules.UNIVERSAL_ANGER)) {
                piglin.getBrain().setMemoryWithExpiry(MemoryModuleType.UNIVERSAL_ANGER, true, 600L);
            }
        }
    }
    
    private static void setAngerTargetToNearestTargetablePlayerIfFound(final ServerLevel level, final AbstractPiglin piglin, final LivingEntity entity) {
        final Optional<Player> nearestVisibleTargetablePlayer = getNearestVisibleTargetablePlayer(piglin);
        if (nearestVisibleTargetablePlayer.isPresent()) {
            setAngerTarget(level, piglin, nearestVisibleTargetablePlayer.get());
        }
        else {
            setAngerTarget(level, piglin, entity);
        }
    }
    
    private static void setAngerTargetIfCloserThanCurrent(final ServerLevel level, final AbstractPiglin piglin, final LivingEntity angerTarget) {
        final Optional<LivingEntity> angerTarget2 = getAngerTarget(piglin);
        final LivingEntity nearestTarget = BehaviorUtils.getNearestTarget(piglin, angerTarget2, angerTarget);
        if (!angerTarget2.isPresent() || angerTarget2.get() != nearestTarget) {
            setAngerTarget(level, piglin, nearestTarget);
        }
    }
    
    private static Optional<LivingEntity> getAngerTarget(final AbstractPiglin piglin) {
        return BehaviorUtils.getLivingEntityFromUUIDMemory(piglin, MemoryModuleType.ANGRY_AT);
    }
    
    public static Optional<LivingEntity> getAvoidTarget(final Piglin piglin) {
        return piglin.getBrain().hasMemoryValue(MemoryModuleType.AVOID_TARGET) ? piglin.getBrain().getMemory(MemoryModuleType.AVOID_TARGET) : Optional.empty();
    }
    
    public static Optional<Player> getNearestVisibleTargetablePlayer(final AbstractPiglin piglin) {
        return piglin.getBrain().hasMemoryValue(MemoryModuleType.NEAREST_VISIBLE_ATTACKABLE_PLAYER) ? piglin.getBrain().getMemory(MemoryModuleType.NEAREST_VISIBLE_ATTACKABLE_PLAYER) : Optional.empty();
    }
    
    private static void broadcastRetreat(final Piglin piglin, final LivingEntity target) {
        getVisibleAdultPiglins(piglin).stream().filter(abstractPiglin -> abstractPiglin instanceof Piglin).forEach(abstractPiglin -> retreatFromNearestTarget((Piglin)abstractPiglin, target));
    }
    
    private static void retreatFromNearestTarget(final Piglin piglin, final LivingEntity target) {
        final Brain<Piglin> brain = piglin.getBrain();
        LivingEntity livingEntity = BehaviorUtils.getNearestTarget(piglin, brain.getMemory(MemoryModuleType.AVOID_TARGET), target);
        livingEntity = BehaviorUtils.getNearestTarget(piglin, brain.getMemory(MemoryModuleType.ATTACK_TARGET), livingEntity);
        setAvoidTargetAndDontHuntForAWhile(piglin, livingEntity);
    }
    
    private static boolean wantsToStopFleeing(final Piglin piglin) {
        final Brain<Piglin> brain = piglin.getBrain();
        if (!brain.hasMemoryValue(MemoryModuleType.AVOID_TARGET)) {
            return true;
        }
        final LivingEntity livingEntity = brain.getMemory(MemoryModuleType.AVOID_TARGET).get();
        final EntityType<?> type = livingEntity.getType();
        return (type == EntityType.HOGLIN) ? piglinsEqualOrOutnumberHoglins(piglin) : (isZombified(type) && !brain.isMemoryValue(MemoryModuleType.NEAREST_VISIBLE_ZOMBIFIED, livingEntity));
    }
    
    private static boolean piglinsEqualOrOutnumberHoglins(final Piglin piglin) {
        return !hoglinsOutnumberPiglins(piglin);
    }
    
    private static boolean hoglinsOutnumberPiglins(final Piglin piglin) {
        final int i = piglin.getBrain().getMemory(MemoryModuleType.VISIBLE_ADULT_PIGLIN_COUNT).orElse(0) + 1;
        final int i2 = piglin.getBrain().getMemory(MemoryModuleType.VISIBLE_ADULT_HOGLIN_COUNT).orElse(0);
        return i2 > i;
    }
    
    private static void setAvoidTargetAndDontHuntForAWhile(final Piglin piglin, final LivingEntity target) {
        piglin.getBrain().eraseMemory(MemoryModuleType.ANGRY_AT);
        piglin.getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET);
        piglin.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        piglin.getBrain().setMemoryWithExpiry(MemoryModuleType.AVOID_TARGET, target, PiglinAi.RETREAT_DURATION.sample(piglin.level().random));
        dontKillAnyMoreHoglinsForAWhile(piglin);
    }
    
    protected static void dontKillAnyMoreHoglinsForAWhile(final AbstractPiglin piglin) {
        piglin.getBrain().setMemoryWithExpiry(MemoryModuleType.HUNTED_RECENTLY, true, PiglinAi.TIME_BETWEEN_HUNTS.sample(piglin.level().random));
    }
    
    private static void eat(final Piglin piglin) {
        piglin.getBrain().setMemoryWithExpiry(MemoryModuleType.ATE_RECENTLY, true, 200L);
    }
    
    private static Vec3 getRandomNearbyPos(final Piglin piglin) {
        final Vec3 pos = LandRandomPos.getPos(piglin, 4, 2);
        return (pos == null) ? piglin.position() : pos;
    }
    
    private static boolean hasEatenRecently(final Piglin piglin) {
        return piglin.getBrain().hasMemoryValue(MemoryModuleType.ATE_RECENTLY);
    }
    
    protected static boolean isIdle(final AbstractPiglin piglin) {
        return piglin.getBrain().isActive(Activity.IDLE);
    }
    
    private static boolean hasCrossbow(final LivingEntity piglin) {
        return piglin.isHolding(Items.CROSSBOW);
    }
    
    private static void admireGoldItem(final LivingEntity piglin) {
        piglin.getBrain().setMemoryWithExpiry(MemoryModuleType.ADMIRING_ITEM, true, 119L);
    }
    
    private static boolean isAdmiringItem(final Piglin piglin) {
        return piglin.getBrain().hasMemoryValue(MemoryModuleType.ADMIRING_ITEM);
    }
    
    private static boolean isBarterCurrency(final ItemStack item, final Piglin piglin) {
        return isBarterCurrency(item) || piglin.allowedBarterItems.contains(item.getItem());
    }
    
    private static boolean isBarterCurrency(final ItemStack stack) {
        return stack.is(PiglinAi.BARTERING_ITEM);
    }
    
    private static boolean isFood(final ItemStack stack) {
        return stack.is(ItemTags.PIGLIN_FOOD);
    }
    
    private static boolean isNearRepellent(final Piglin piglin) {
        return piglin.getBrain().hasMemoryValue(MemoryModuleType.NEAREST_REPELLENT);
    }
    
    private static boolean seesPlayerHoldingLovedItem(final LivingEntity piglin) {
        return piglin.getBrain().hasMemoryValue(MemoryModuleType.NEAREST_PLAYER_HOLDING_WANTED_ITEM);
    }
    
    private static boolean doesntSeeAnyPlayerHoldingLovedItem(final LivingEntity piglin) {
        return !seesPlayerHoldingLovedItem(piglin);
    }
    
    public static boolean isPlayerHoldingLovedItem(final LivingEntity player) {
        return player.getType() == EntityType.PLAYER && player.isHolding(PiglinAi::isLovedItem);
    }
    
    private static boolean isAdmiringDisabled(final Piglin piglin) {
        return piglin.getBrain().hasMemoryValue(MemoryModuleType.ADMIRING_DISABLED);
    }
    
    private static boolean wasHurtRecently(final LivingEntity piglin) {
        return piglin.getBrain().hasMemoryValue(MemoryModuleType.HURT_BY);
    }
    
    private static boolean isHoldingItemInOffHand(final Piglin piglin) {
        return !piglin.getOffhandItem().isEmpty();
    }
    
    private static boolean isNotHoldingLovedItemInOffHand(final Piglin piglin) {
        return piglin.getOffhandItem().isEmpty() || !isLovedItem(piglin.getOffhandItem(), piglin);
    }
    
    public static boolean isZombified(final EntityType<?> entityType) {
        return entityType == EntityType.ZOMBIFIED_PIGLIN || entityType == EntityType.ZOGLIN;
    }
    
    static {
        BARTERING_ITEM = Items.GOLD_INGOT;
        TIME_BETWEEN_HUNTS = TimeUtil.rangeOfSeconds(30, 120);
        RIDE_START_INTERVAL = TimeUtil.rangeOfSeconds(10, 40);
        RIDE_DURATION = TimeUtil.rangeOfSeconds(10, 30);
        RETREAT_DURATION = TimeUtil.rangeOfSeconds(5, 20);
        AVOID_ZOMBIFIED_DURATION = TimeUtil.rangeOfSeconds(5, 7);
        BABY_AVOID_NEMESIS_DURATION = TimeUtil.rangeOfSeconds(5, 7);
    }
}
