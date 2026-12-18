// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerLevel;
import java.util.Map;
import com.google.common.collect.ImmutableMap;
import net.minecraft.world.entity.npc.villager.Villager;

public class VillagerPanicTrigger extends Behavior<Villager>
{
    public VillagerPanicTrigger() {
        super(ImmutableMap.of());
    }
    
    @Override
    protected boolean canStillUse(final ServerLevel level, final Villager entity, final long gameTime) {
        return isHurt(entity) || hasHostile(entity);
    }
    
    @Override
    protected void start(final ServerLevel level, final Villager entity, final long gameTime) {
        if (isHurt(entity) || hasHostile(entity)) {
            final Brain<?> brain = entity.getBrain();
            if (!brain.isActive(Activity.PANIC)) {
                brain.eraseMemory(MemoryModuleType.PATH);
                brain.eraseMemory(MemoryModuleType.WALK_TARGET);
                brain.eraseMemory(MemoryModuleType.LOOK_TARGET);
                brain.eraseMemory(MemoryModuleType.BREED_TARGET);
                brain.eraseMemory(MemoryModuleType.INTERACTION_TARGET);
            }
            brain.setActiveActivityIfPossible(Activity.PANIC);
        }
    }
    
    @Override
    protected void tick(final ServerLevel level, final Villager owner, final long gameTime) {
        if (owner.nextGolemPanic < 0L) {
            owner.nextGolemPanic = gameTime + 100L;
        }
        final long nextGolemPanic = owner.nextGolemPanic - 1L;
        owner.nextGolemPanic = nextGolemPanic;
        if (nextGolemPanic < gameTime) {
            owner.nextGolemPanic = -1L;
            owner.spawnGolemIfNeeded(level, gameTime, 3);
        }
    }
    
    public static boolean hasHostile(final LivingEntity entity) {
        return entity.getBrain().hasMemoryValue(MemoryModuleType.NEAREST_HOSTILE);
    }
    
    public static boolean isHurt(final LivingEntity entity) {
        return entity.getBrain().hasMemoryValue(MemoryModuleType.HURT_BY);
    }
}
