// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior.warden;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Pose;
import net.minecraft.server.level.ServerLevel;
import java.util.Map;
import net.minecraft.util.Unit;
import com.google.common.collect.ImmutableMap;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.monster.warden.Warden;

public class Emerging<E extends Warden> extends Behavior<E>
{
    public Emerging(final int duration) {
        super(ImmutableMap.of(MemoryModuleType.IS_EMERGING, MemoryStatus.VALUE_PRESENT, (MemoryModuleType<Unit>)MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT, (MemoryModuleType<Unit>)MemoryModuleType.LOOK_TARGET, MemoryStatus.REGISTERED), duration);
    }
    
    @Override
    protected boolean canStillUse(final ServerLevel level, final E entity, final long gameTime) {
        return true;
    }
    
    @Override
    protected void start(final ServerLevel level, final E entity, final long gameTime) {
        entity.setPose(Pose.EMERGING);
        entity.playSound(SoundEvents.WARDEN_EMERGE, 5.0f, 1.0f);
    }
    
    @Override
    protected void stop(final ServerLevel level, final E entity, final long gameTime) {
        if (entity.hasPose(Pose.EMERGING)) {
            entity.setPose(Pose.STANDING);
        }
    }
}
