// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior.warden;

import org.bukkit.event.entity.EntityRemoveEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Pose;
import net.minecraft.server.level.ServerLevel;
import java.util.Map;
import net.minecraft.world.entity.LivingEntity;
import com.google.common.collect.ImmutableMap;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.monster.warden.Warden;

public class Digging<E extends Warden> extends Behavior<E>
{
    public Digging(final int duration) {
        super(ImmutableMap.of(MemoryModuleType.ATTACK_TARGET, MemoryStatus.VALUE_ABSENT, (MemoryModuleType<LivingEntity>)MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT), duration);
    }
    
    @Override
    protected boolean canStillUse(final ServerLevel level, final E entity, final long gameTime) {
        return entity.getRemovalReason() == null;
    }
    
    @Override
    protected boolean checkExtraStartConditions(final ServerLevel level, final E owner) {
        return owner.onGround() || owner.isInWater() || owner.isInLava();
    }
    
    @Override
    protected void start(final ServerLevel level, final E entity, final long gameTime) {
        if (entity.onGround()) {
            entity.setPose(Pose.DIGGING);
            entity.playSound(SoundEvents.WARDEN_DIG, 5.0f, 1.0f);
        }
        else {
            entity.playSound(SoundEvents.WARDEN_AGITATED, 5.0f, 1.0f);
            this.stop(level, entity, gameTime);
        }
    }
    
    @Override
    protected void stop(final ServerLevel level, final E entity, final long gameTime) {
        if (entity.getRemovalReason() == null) {
            entity.remove(Entity.RemovalReason.DISCARDED, EntityRemoveEvent.Cause.DESPAWN);
        }
    }
}
