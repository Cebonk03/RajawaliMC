// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior.warden;

import java.util.Optional;
import java.util.function.Consumer;
import java.util.Objects;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.util.Unit;
import net.minecraft.server.level.ServerLevel;
import java.util.Map;
import net.minecraft.world.entity.monster.warden.WardenAi;
import net.minecraft.world.entity.LivingEntity;
import com.google.common.collect.ImmutableMap;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.ai.behavior.Behavior;

public class Roar extends Behavior<Warden>
{
    private static final int TICKS_BEFORE_PLAYING_ROAR_SOUND = 25;
    private static final int ROAR_ANGER_INCREASE = 20;
    
    public Roar() {
        super(ImmutableMap.of(MemoryModuleType.ROAR_TARGET, MemoryStatus.VALUE_PRESENT, MemoryModuleType.ATTACK_TARGET, MemoryStatus.VALUE_ABSENT, (MemoryModuleType<LivingEntity>)MemoryModuleType.ROAR_SOUND_COOLDOWN, MemoryStatus.REGISTERED, (MemoryModuleType<LivingEntity>)MemoryModuleType.ROAR_SOUND_DELAY, MemoryStatus.REGISTERED), WardenAi.ROAR_DURATION);
    }
    
    @Override
    protected void start(final ServerLevel level, final Warden entity, final long gameTime) {
        final Brain<Warden> brain = entity.getBrain();
        brain.setMemoryWithExpiry(MemoryModuleType.ROAR_SOUND_DELAY, Unit.INSTANCE, 25L);
        brain.eraseMemory(MemoryModuleType.WALK_TARGET);
        final LivingEntity livingEntity = entity.getBrain().getMemory(MemoryModuleType.ROAR_TARGET).get();
        BehaviorUtils.lookAtEntity(entity, livingEntity);
        entity.setPose(Pose.ROARING);
        entity.increaseAngerAt(livingEntity, 20, false);
    }
    
    @Override
    protected boolean canStillUse(final ServerLevel level, final Warden entity, final long gameTime) {
        return true;
    }
    
    @Override
    protected void tick(final ServerLevel level, final Warden owner, final long gameTime) {
        if (!owner.getBrain().hasMemoryValue(MemoryModuleType.ROAR_SOUND_DELAY) && !owner.getBrain().hasMemoryValue(MemoryModuleType.ROAR_SOUND_COOLDOWN)) {
            owner.getBrain().setMemoryWithExpiry(MemoryModuleType.ROAR_SOUND_COOLDOWN, Unit.INSTANCE, WardenAi.ROAR_DURATION - 25);
            owner.playSound(SoundEvents.WARDEN_ROAR, 3.0f, 1.0f);
        }
    }
    
    @Override
    protected void stop(final ServerLevel level, final Warden entity, final long gameTime) {
        if (entity.hasPose(Pose.ROARING)) {
            entity.setPose(Pose.STANDING);
        }
        final Optional<LivingEntity> memory = entity.getBrain().getMemory(MemoryModuleType.ROAR_TARGET);
        Objects.requireNonNull(entity);
        memory.ifPresent(entity::setAttackTarget);
        entity.getBrain().eraseMemory(MemoryModuleType.ROAR_TARGET);
    }
}
