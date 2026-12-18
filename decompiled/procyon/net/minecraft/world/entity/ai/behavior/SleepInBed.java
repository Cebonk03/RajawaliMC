// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import java.util.List;
import net.minecraft.world.level.pathfinder.Node;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.level.block.state.BlockState;
import java.util.Optional;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.tags.BlockTags;
import net.minecraft.core.Position;
import net.minecraft.server.level.ServerLevel;
import java.util.Map;
import net.minecraft.core.GlobalPos;
import com.google.common.collect.ImmutableMap;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.LivingEntity;

public class SleepInBed extends Behavior<LivingEntity>
{
    public static final int COOLDOWN_AFTER_BEING_WOKEN = 100;
    private long nextOkStartTime;
    
    public SleepInBed() {
        super(ImmutableMap.of(MemoryModuleType.HOME, MemoryStatus.VALUE_PRESENT, (MemoryModuleType<GlobalPos>)MemoryModuleType.LAST_WOKEN, MemoryStatus.REGISTERED));
    }
    
    @Override
    protected boolean checkExtraStartConditions(final ServerLevel level, final LivingEntity owner) {
        if (owner.isPassenger()) {
            return false;
        }
        final Brain<?> brain = owner.getBrain();
        final GlobalPos globalPos = brain.getMemory(MemoryModuleType.HOME).get();
        if (level.dimension() != globalPos.dimension()) {
            return false;
        }
        final Optional<Long> memory = brain.getMemory(MemoryModuleType.LAST_WOKEN);
        if (memory.isPresent()) {
            final long l = level.getGameTime() - memory.get();
            if (l > 0L && l < 100L) {
                return false;
            }
        }
        final BlockState blockState = level.getBlockStateIfLoaded(globalPos.pos());
        return blockState != null && globalPos.pos().closerToCenterThan(owner.position(), 2.0) && blockState.is(BlockTags.BEDS) && !blockState.getValue((Property<Boolean>)BedBlock.OCCUPIED);
    }
    
    @Override
    protected boolean canStillUse(final ServerLevel level, final LivingEntity entity, final long gameTime) {
        final Optional<GlobalPos> memory = entity.getBrain().getMemory(MemoryModuleType.HOME);
        if (memory.isEmpty()) {
            return false;
        }
        final BlockPos blockPos = memory.get().pos();
        return entity.getBrain().isActive(Activity.REST) && entity.getY() > blockPos.getY() + 0.4 && blockPos.closerToCenterThan(entity.position(), 1.14);
    }
    
    @Override
    protected void start(final ServerLevel level, final LivingEntity entity, final long gameTime) {
        if (gameTime > this.nextOkStartTime) {
            final Brain<?> brain = entity.getBrain();
            if (brain.hasMemoryValue(MemoryModuleType.DOORS_TO_CLOSE)) {
                final Set<GlobalPos> set = brain.getMemory(MemoryModuleType.DOORS_TO_CLOSE).get();
                Optional<List<LivingEntity>> memory;
                if (brain.hasMemoryValue(MemoryModuleType.NEAREST_LIVING_ENTITIES)) {
                    memory = brain.getMemory(MemoryModuleType.NEAREST_LIVING_ENTITIES);
                }
                else {
                    memory = Optional.empty();
                }
                InteractWithDoor.closeDoorsThatIHaveOpenedOrPassedThrough(level, entity, null, null, set, memory);
            }
            entity.startSleeping(entity.getBrain().getMemory(MemoryModuleType.HOME).get().pos());
        }
    }
    
    @Override
    protected boolean timedOut(final long gameTime) {
        return false;
    }
    
    @Override
    protected void stop(final ServerLevel level, final LivingEntity entity, final long gameTime) {
        if (entity.isSleeping()) {
            entity.stopSleeping();
            this.nextOkStartTime = gameTime + 40L;
        }
    }
}
