// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.world.entity.LivingEntity;
import java.util.Optional;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.core.Position;
import net.minecraft.server.level.ServerLevel;
import java.util.Map;
import net.minecraft.core.GlobalPos;
import com.google.common.collect.ImmutableMap;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.villager.Villager;

public class WorkAtPoi extends Behavior<Villager>
{
    private static final int CHECK_COOLDOWN = 300;
    private static final double DISTANCE = 1.73;
    private long lastCheck;
    
    public WorkAtPoi() {
        super(ImmutableMap.of(MemoryModuleType.JOB_SITE, MemoryStatus.VALUE_PRESENT, (MemoryModuleType<GlobalPos>)MemoryModuleType.LOOK_TARGET, MemoryStatus.REGISTERED));
    }
    
    @Override
    protected boolean checkExtraStartConditions(final ServerLevel level, final Villager owner) {
        if (level.getGameTime() - this.lastCheck < 300L) {
            return false;
        }
        if (level.random.nextInt(2) != 0) {
            return false;
        }
        this.lastCheck = level.getGameTime();
        final GlobalPos globalPos = owner.getBrain().getMemory(MemoryModuleType.JOB_SITE).get();
        return globalPos.dimension() == level.dimension() && globalPos.pos().closerToCenterThan(owner.position(), 1.73);
    }
    
    @Override
    protected void start(final ServerLevel level, final Villager entity, final long gameTime) {
        final Brain<Villager> brain = entity.getBrain();
        brain.setMemory(MemoryModuleType.LAST_WORKED_AT_POI, gameTime);
        brain.getMemory(MemoryModuleType.JOB_SITE).ifPresent(global -> brain.setMemory(MemoryModuleType.LOOK_TARGET, new BlockPosTracker(global.pos())));
        entity.playWorkSound();
        this.useWorkstation(level, entity);
        if (entity.shouldRestock(level)) {
            entity.restock();
        }
    }
    
    protected void useWorkstation(final ServerLevel level, final Villager villager) {
    }
    
    @Override
    protected boolean canStillUse(final ServerLevel level, final Villager entity, final long gameTime) {
        final Optional<GlobalPos> memory = entity.getBrain().getMemory(MemoryModuleType.JOB_SITE);
        if (memory.isEmpty()) {
            return false;
        }
        final GlobalPos globalPos = memory.get();
        return globalPos.dimension() == level.dimension() && globalPos.pos().closerToCenterThan(entity.position(), 1.73);
    }
}
