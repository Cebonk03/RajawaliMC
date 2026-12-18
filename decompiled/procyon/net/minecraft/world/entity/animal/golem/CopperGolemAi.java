// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal.golem;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.sensing.NearestLivingEntitySensor;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import java.util.function.Consumer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.ContainerUser;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import java.util.Map;
import net.minecraft.world.entity.ai.behavior.RunOne;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.behavior.DoNothing;
import net.minecraft.world.entity.ai.behavior.RandomStroll;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import com.google.common.collect.ImmutableMap;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.behavior.SetEntityLookTargetSometimes;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.EntityType;
import com.mojang.datafixers.util.Pair;
import net.minecraft.world.entity.ai.behavior.TransportItemsBetweenContainers;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.behavior.CountDownCooldownTicks;
import net.minecraft.world.entity.ai.behavior.InteractWithDoor;
import net.minecraft.world.entity.ai.behavior.MoveToTargetSink;
import net.minecraft.world.entity.ai.behavior.LookAtTargetSink;
import net.minecraft.world.entity.ai.behavior.AnimalPanic;
import java.util.List;
import java.util.Set;
import net.minecraft.world.entity.schedule.Activity;
import java.util.Collection;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.sensing.SensorType;
import com.google.common.collect.ImmutableList;
import net.minecraft.world.level.block.state.BlockState;
import java.util.function.Predicate;

public class CopperGolemAi
{
    private static final float SPEED_MULTIPLIER_WHEN_PANICKING = 1.5f;
    private static final float SPEED_MULTIPLIER_WHEN_IDLING = 1.0f;
    private static final int TRANSPORT_ITEM_HORIZONTAL_SEARCH_RADIUS = 32;
    private static final int TRANSPORT_ITEM_VERTICAL_SEARCH_RADIUS = 8;
    private static final int TICK_TO_START_ON_REACHED_INTERACTION = 1;
    private static final int TICK_TO_PLAY_ON_REACHED_SOUND = 9;
    private static final Predicate<BlockState> TRANSPORT_ITEM_SOURCE_BLOCK;
    private static final Predicate<BlockState> TRANSPORT_ITEM_DESTINATION_BLOCK;
    private static final ImmutableList<SensorType<? extends Sensor<? super CopperGolem>>> SENSOR_TYPES;
    private static final ImmutableList<MemoryModuleType<?>> MEMORY_TYPES;
    
    public static Brain.Provider<CopperGolem> brainProvider() {
        return Brain.provider((Collection<? extends MemoryModuleType<?>>)CopperGolemAi.MEMORY_TYPES, (Collection<? extends SensorType<? extends Sensor<? super CopperGolem>>>)CopperGolemAi.SENSOR_TYPES);
    }
    
    protected static Brain<?> makeBrain(final Brain<CopperGolem> brain) {
        initCoreActivity(brain);
        initIdleActivity(brain);
        brain.setCoreActivities(Set.of(Activity.CORE));
        brain.setDefaultActivity(Activity.IDLE);
        brain.useDefaultActivity();
        return brain;
    }
    
    public static void updateActivity(final CopperGolem copperGolem) {
        copperGolem.getBrain().setActiveActivityToFirstValid(ImmutableList.of(Activity.IDLE));
    }
    
    private static void initCoreActivity(final Brain<CopperGolem> brain) {
        brain.addActivity(Activity.CORE, 0, ImmutableList.of(new AnimalPanic(1.5f), new LookAtTargetSink(45, 90), new MoveToTargetSink(), InteractWithDoor.create(), new CountDownCooldownTicks(MemoryModuleType.GAZE_COOLDOWN_TICKS), new CountDownCooldownTicks(MemoryModuleType.TRANSPORT_ITEMS_COOLDOWN_TICKS)));
    }
    
    private static void initIdleActivity(final Brain<CopperGolem> brain) {
        brain.addActivity(Activity.IDLE, ImmutableList.of((Pair<Integer, ? extends BehaviorControl<? super CopperGolem>>)Pair.of(0, new TransportItemsBetweenContainers(1.0f, CopperGolemAi.TRANSPORT_ITEM_SOURCE_BLOCK, CopperGolemAi.TRANSPORT_ITEM_DESTINATION_BLOCK, 32, 8, getTargetReachedInteractions(), onTravelling(), shouldQueueForTarget())), Pair.of(1, SetEntityLookTargetSometimes.create(EntityType.PLAYER, 6.0f, UniformInt.of(40, 80))), Pair.of(2, new RunOne(ImmutableMap.of(MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT, (MemoryModuleType<WalkTarget>)MemoryModuleType.TRANSPORT_ITEMS_COOLDOWN_TICKS, MemoryStatus.VALUE_PRESENT), ImmutableList.of(Pair.of(RandomStroll.stroll(1.0f, 2, 2), 1), (Pair<BehaviorControl<PathfinderMob>, Integer>)Pair.of(new DoNothing(30, 60), 1))))));
    }
    
    private static Map<TransportItemsBetweenContainers.ContainerInteractionState, TransportItemsBetweenContainers.OnTargetReachedInteraction> getTargetReachedInteractions() {
        return Map.of(TransportItemsBetweenContainers.ContainerInteractionState.PICKUP_ITEM, onReachedTargetInteraction(CopperGolemState.GETTING_ITEM, SoundEvents.COPPER_GOLEM_ITEM_GET), TransportItemsBetweenContainers.ContainerInteractionState.PICKUP_NO_ITEM, onReachedTargetInteraction(CopperGolemState.GETTING_NO_ITEM, SoundEvents.COPPER_GOLEM_ITEM_NO_GET), TransportItemsBetweenContainers.ContainerInteractionState.PLACE_ITEM, onReachedTargetInteraction(CopperGolemState.DROPPING_ITEM, SoundEvents.COPPER_GOLEM_ITEM_DROP), TransportItemsBetweenContainers.ContainerInteractionState.PLACE_NO_ITEM, onReachedTargetInteraction(CopperGolemState.DROPPING_NO_ITEM, SoundEvents.COPPER_GOLEM_ITEM_NO_DROP));
    }
    
    private static TransportItemsBetweenContainers.OnTargetReachedInteraction onReachedTargetInteraction(final CopperGolemState state, final SoundEvent sound) {
        return (pathfinderMob, transportItemTarget, integer) -> {
            if (pathfinderMob instanceof final CopperGolem copperGolem) {
                final Container container = transportItemTarget.container();
                if (integer == 1) {
                    container.startOpen(copperGolem);
                    copperGolem.setOpenedChestPos(transportItemTarget.pos());
                    copperGolem.setState(state);
                }
                if (integer == 9 && sound != null) {
                    copperGolem.playSound(sound);
                }
                if (integer == 60) {
                    if (container.getEntitiesWithContainerOpen().contains(pathfinderMob)) {
                        container.stopOpen(copperGolem);
                    }
                    copperGolem.clearOpenedChestPos();
                }
            }
        };
    }
    
    private static Consumer<PathfinderMob> onTravelling() {
        return mob -> {
            if (mob instanceof final CopperGolem copperGolem) {
                copperGolem.clearOpenedChestPos();
                copperGolem.setState(CopperGolemState.IDLE);
            }
        };
    }
    
    private static Predicate<TransportItemsBetweenContainers.TransportItemTarget> shouldQueueForTarget() {
        return target -> {
            final BlockEntity patt0$temp = target.blockEntity();
            final boolean b;
            if (patt0$temp instanceof final ChestBlockEntity chestBlockEntity) {
                if (!chestBlockEntity.getEntitiesWithContainerOpen().isEmpty()) {
                    return b;
                }
            }
            return b;
        };
    }
    
    static {
        TRANSPORT_ITEM_SOURCE_BLOCK = (state -> state.is(BlockTags.COPPER_CHESTS));
        TRANSPORT_ITEM_DESTINATION_BLOCK = (state -> state.is(Blocks.CHEST) || state.is(Blocks.TRAPPED_CHEST));
        SENSOR_TYPES = ImmutableList.of(SensorType.NEAREST_LIVING_ENTITIES, (SensorType<NearestLivingEntitySensor<LivingEntity>>)SensorType.HURT_BY);
        MEMORY_TYPES = ImmutableList.of(MemoryModuleType.IS_PANICKING, (MemoryModuleType<Boolean>)MemoryModuleType.HURT_BY, (MemoryModuleType<Boolean>)MemoryModuleType.HURT_BY_ENTITY, (MemoryModuleType<Boolean>)MemoryModuleType.NEAREST_LIVING_ENTITIES, (MemoryModuleType<Boolean>)MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES, (MemoryModuleType<Boolean>)MemoryModuleType.WALK_TARGET, (MemoryModuleType<Boolean>)MemoryModuleType.LOOK_TARGET, (MemoryModuleType<Boolean>)MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE, (MemoryModuleType<Boolean>)MemoryModuleType.PATH, (MemoryModuleType<Boolean>)MemoryModuleType.GAZE_COOLDOWN_TICKS, (MemoryModuleType<Boolean>)MemoryModuleType.TRANSPORT_ITEMS_COOLDOWN_TICKS, (MemoryModuleType<Boolean>)MemoryModuleType.VISITED_BLOCK_POSITIONS, MemoryModuleType.UNREACHABLE_TRANSPORT_BLOCK_POSITIONS, MemoryModuleType.DOORS_TO_CLOSE);
    }
}
