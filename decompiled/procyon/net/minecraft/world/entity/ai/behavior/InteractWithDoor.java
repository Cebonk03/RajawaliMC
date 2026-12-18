// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.world.entity.ai.behavior.declarative.Trigger;
import net.minecraft.world.level.block.state.BlockBehaviour;
import com.google.common.collect.Sets;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.core.Position;
import java.util.Iterator;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import java.util.Optional;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import com.mojang.datafixers.kinds.Applicative;
import java.util.List;
import net.minecraft.world.level.Level;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.event.entity.EntityInteractEvent;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.tags.BlockTags;
import java.util.Objects;
import net.minecraft.core.GlobalPos;
import java.util.Set;
import com.mojang.datafixers.kinds.OptionalBox;
import com.mojang.datafixers.kinds.IdF;
import net.minecraft.world.entity.ai.behavior.declarative.MemoryAccessor;
import net.minecraft.world.level.pathfinder.Path;
import com.mojang.datafixers.kinds.App;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import org.apache.commons.lang3.mutable.MutableInt;
import net.minecraft.world.level.pathfinder.Node;
import org.apache.commons.lang3.mutable.MutableObject;
import net.minecraft.world.entity.LivingEntity;

public class InteractWithDoor
{
    private static final int COOLDOWN_BEFORE_RERUNNING_IN_SAME_NODE = 20;
    private static final double SKIP_CLOSING_DOOR_IF_FURTHER_AWAY_THAN = 3.0;
    private static final double MAX_DISTANCE_TO_HOLD_DOOR_OPEN_FOR_OTHER_MOBS = 2.0;
    
    public static BehaviorControl<LivingEntity> create() {
        final MutableObject<Node> mutableObject = new MutableObject<Node>();
        final MutableInt mutableInt = new MutableInt(0);
        return BehaviorBuilder.create(instance -> instance.group(instance.present(MemoryModuleType.PATH), instance.registered(MemoryModuleType.DOORS_TO_CLOSE), instance.registered(MemoryModuleType.NEAREST_LIVING_ENTITIES)).apply(instance, (navigationPath, doorsToClose, nearestLivingEntities) -> (level, entity, gameTime) -> {
            final Path path = instance.get(navigationPath);
            Optional<Set<GlobalPos>> optional = instance.tryGet(doorsToClose);
            if (!path.notStarted() && !path.isDone()) {
                if (Objects.equals(mutableObject.get(), path.getNextNode())) {
                    mutableInt.setValue(20);
                }
                else if (mutableInt.decrementAndGet() > 0) {
                    return 0;
                }
                mutableObject.setValue(path.getNextNode());
                final Node previousNode = path.getPreviousNode();
                final Node nextNode = path.getNextNode();
                final BlockPos blockPos = previousNode.asBlockPos();
                final BlockState blockState = level.getBlockState(blockPos);
                if (blockState.is(BlockTags.MOB_INTERACTABLE_DOORS, state -> state.getBlock() instanceof DoorBlock)) {
                    final DoorBlock doorBlock = (DoorBlock)blockState.getBlock();
                    if (!doorBlock.isOpen(blockState)) {
                        final EntityInteractEvent event = new EntityInteractEvent(entity.getBukkitEntity(), CraftBlock.at(entity.level(), blockPos));
                        if (!event.callEvent()) {
                            return 0;
                        }
                        else {
                            doorBlock.setOpen(entity, level, blockState, blockPos, true);
                        }
                    }
                    optional = rememberDoorToClose(doorsToClose, optional, level, blockPos);
                }
                final BlockPos blockPos2 = nextNode.asBlockPos();
                final BlockState blockState2 = level.getBlockState(blockPos2);
                if (blockState2.is(BlockTags.MOB_INTERACTABLE_DOORS, state -> state.getBlock() instanceof DoorBlock)) {
                    final DoorBlock doorBlock2 = (DoorBlock)blockState2.getBlock();
                    if (!doorBlock2.isOpen(blockState2)) {
                        final EntityInteractEvent event2 = new EntityInteractEvent(entity.getBukkitEntity(), CraftBlock.at(entity.level(), blockPos2));
                        if (!event2.callEvent()) {
                            return 0;
                        }
                        else {
                            doorBlock2.setOpen(entity, level, blockState2, blockPos2, true);
                            optional = rememberDoorToClose(doorsToClose, optional, level, blockPos2);
                        }
                    }
                }
                optional.ifPresent(doorPositions -> closeDoorsThatIHaveOpenedOrPassedThrough(level, entity, previousNode, nextNode, doorPositions, instance.tryGet(nearestLivingEntities)));
                return 1;
            }
            else {
                return 0;
            }
        }));
    }
    
    public static void closeDoorsThatIHaveOpenedOrPassedThrough(final ServerLevel level, final LivingEntity entity, final Node previous, final Node next, final Set<GlobalPos> doorPositions, final Optional<List<LivingEntity>> nearestLivingEntities) {
        final Iterator<GlobalPos> iterator = doorPositions.iterator();
        while (iterator.hasNext()) {
            final GlobalPos globalPos = iterator.next();
            final BlockPos blockPos = globalPos.pos();
            if ((previous == null || !previous.asBlockPos().equals(blockPos)) && (next == null || !next.asBlockPos().equals(blockPos))) {
                if (isDoorTooFarAway(level, entity, globalPos)) {
                    iterator.remove();
                }
                else {
                    final BlockState blockState = level.getBlockState(blockPos);
                    if (!blockState.is(BlockTags.MOB_INTERACTABLE_DOORS, state -> state.getBlock() instanceof DoorBlock)) {
                        iterator.remove();
                    }
                    else {
                        final DoorBlock doorBlock = (DoorBlock)blockState.getBlock();
                        if (!doorBlock.isOpen(blockState)) {
                            iterator.remove();
                        }
                        else if (areOtherMobsComingThroughDoor(entity, blockPos, nearestLivingEntities)) {
                            iterator.remove();
                        }
                        else {
                            doorBlock.setOpen(entity, level, blockState, blockPos, false);
                            iterator.remove();
                        }
                    }
                }
            }
        }
    }
    
    private static boolean areOtherMobsComingThroughDoor(final LivingEntity entity, final BlockPos pos, final Optional<List<LivingEntity>> nearestLivingEntities) {
        if (nearestLivingEntities.isEmpty()) {
            return false;
        }
        final List<LivingEntity> mobs = nearestLivingEntities.get();
        for (int itr = 0, len = mobs.size(); itr < len; ++itr) {
            final LivingEntity nearEntity = mobs.get(itr);
            if (nearEntity.getType() == entity.getType() && pos.closerToCenterThan(nearEntity.position(), 2.0) && isMobComingThroughDoor(nearEntity.getBrain(), pos)) {
                return true;
            }
        }
        return false;
    }
    
    private static boolean isMobComingThroughDoor(final Brain<?> brain, final BlockPos pos) {
        if (!brain.hasMemoryValue(MemoryModuleType.PATH)) {
            return false;
        }
        final Path path = brain.getMemory(MemoryModuleType.PATH).get();
        if (path.isDone()) {
            return false;
        }
        final Node previousNode = path.getPreviousNode();
        if (previousNode == null) {
            return false;
        }
        final Node nextNode = path.getNextNode();
        return pos.equals(previousNode.asBlockPos()) || pos.equals(nextNode.asBlockPos());
    }
    
    private static boolean isDoorTooFarAway(final ServerLevel level, final LivingEntity entity, final GlobalPos pos) {
        return pos.dimension() != level.dimension() || !pos.pos().closerToCenterThan(entity.position(), 3.0);
    }
    
    private static Optional<Set<GlobalPos>> rememberDoorToClose(final MemoryAccessor<OptionalBox.Mu, Set<GlobalPos>> doorsToClose, final Optional<Set<GlobalPos>> doorPositions, final ServerLevel level, final BlockPos pos) {
        final GlobalPos globalPos = GlobalPos.of(level.dimension(), pos);
        return Optional.of((Set<GlobalPos>)doorPositions.map(set -> {
            set.add(globalPos);
            return set;
        }).orElseGet(() -> {
            final Set<GlobalPos> set2 = Sets.newHashSet(globalPos);
            doorsToClose.set(set2);
            return set2;
        }));
    }
}
