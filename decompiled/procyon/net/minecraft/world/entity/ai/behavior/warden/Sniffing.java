// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior.warden;

import java.util.Optional;
import net.minecraft.world.entity.monster.warden.WardenAi;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import java.util.function.Predicate;
import java.util.Objects;
import net.minecraft.world.entity.Pose;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.server.level.ServerLevel;
import java.util.Map;
import net.minecraft.util.Unit;
import com.google.common.collect.ImmutableMap;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.monster.warden.Warden;

public class Sniffing<E extends Warden> extends Behavior<E>
{
    private static final double ANGER_FROM_SNIFFING_MAX_DISTANCE_XZ = 6.0;
    private static final double ANGER_FROM_SNIFFING_MAX_DISTANCE_Y = 20.0;
    
    public Sniffing(final int duration) {
        super(ImmutableMap.of(MemoryModuleType.IS_SNIFFING, MemoryStatus.VALUE_PRESENT, (MemoryModuleType<Unit>)MemoryModuleType.ATTACK_TARGET, MemoryStatus.VALUE_ABSENT, (MemoryModuleType<Unit>)MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT, (MemoryModuleType<Unit>)MemoryModuleType.LOOK_TARGET, MemoryStatus.REGISTERED, (MemoryModuleType<Unit>)MemoryModuleType.NEAREST_ATTACKABLE, MemoryStatus.REGISTERED, (MemoryModuleType<Unit>)MemoryModuleType.DISTURBANCE_LOCATION, MemoryStatus.REGISTERED, MemoryModuleType.SNIFF_COOLDOWN, MemoryStatus.REGISTERED), duration);
    }
    
    @Override
    protected boolean canStillUse(final ServerLevel level, final E entity, final long gameTime) {
        return true;
    }
    
    @Override
    protected void start(final ServerLevel level, final E entity, final long gameTime) {
        entity.playSound(SoundEvents.WARDEN_SNIFF, 5.0f, 1.0f);
    }
    
    @Override
    protected void stop(final ServerLevel level, final E entity, final long gameTime) {
        if (entity.hasPose(Pose.SNIFFING)) {
            entity.setPose(Pose.STANDING);
        }
        entity.getBrain().eraseMemory(MemoryModuleType.IS_SNIFFING);
        final Optional<LivingEntity> memory = entity.getBrain().getMemory(MemoryModuleType.NEAREST_ATTACKABLE);
        Objects.requireNonNull(entity);
        memory.filter(entity::canTargetEntity).ifPresent(livingEntity -> {
            if (entity.closerThan(livingEntity, 6.0, 20.0)) {
                entity.increaseAngerAt(livingEntity);
            }
            if (!entity.getBrain().hasMemoryValue(MemoryModuleType.DISTURBANCE_LOCATION)) {
                WardenAi.setDisturbanceLocation(entity, livingEntity.blockPosition());
            }
        });
    }
}
