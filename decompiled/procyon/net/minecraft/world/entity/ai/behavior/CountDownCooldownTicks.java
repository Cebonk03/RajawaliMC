// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.server.level.ServerLevel;
import java.util.Optional;
import java.util.Map;
import com.google.common.collect.ImmutableMap;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.LivingEntity;

public class CountDownCooldownTicks extends Behavior<LivingEntity>
{
    private final MemoryModuleType<Integer> cooldownTicks;
    
    public CountDownCooldownTicks(final MemoryModuleType<Integer> cooldownTicks) {
        super(ImmutableMap.of(cooldownTicks, MemoryStatus.VALUE_PRESENT));
        this.cooldownTicks = cooldownTicks;
    }
    
    private Optional<Integer> getCooldownTickMemory(final LivingEntity entity) {
        return entity.getBrain().getMemory(this.cooldownTicks);
    }
    
    @Override
    protected boolean timedOut(final long gameTime) {
        return false;
    }
    
    @Override
    protected boolean canStillUse(final ServerLevel level, final LivingEntity entity, final long gameTime) {
        final Optional<Integer> cooldownTickMemory = this.getCooldownTickMemory(entity);
        return cooldownTickMemory.isPresent() && cooldownTickMemory.get() > 0;
    }
    
    @Override
    protected void tick(final ServerLevel level, final LivingEntity owner, final long gameTime) {
        final Optional<Integer> cooldownTickMemory = this.getCooldownTickMemory(owner);
        owner.getBrain().setMemory(this.cooldownTicks, cooldownTickMemory.get() - 1);
    }
    
    @Override
    protected void stop(final ServerLevel level, final LivingEntity entity, final long gameTime) {
        entity.getBrain().eraseMemory(this.cooldownTicks);
    }
}
