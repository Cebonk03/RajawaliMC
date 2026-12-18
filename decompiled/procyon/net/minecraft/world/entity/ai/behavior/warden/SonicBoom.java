// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior.warden;

import net.minecraft.world.phys.Vec3;
import java.util.Optional;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityAttachment;
import java.util.function.Predicate;
import java.util.Objects;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerLevel;
import java.util.Map;
import net.minecraft.world.entity.LivingEntity;
import com.google.common.collect.ImmutableMap;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.ai.behavior.Behavior;

public class SonicBoom extends Behavior<Warden>
{
    private static final int DISTANCE_XZ = 15;
    private static final int DISTANCE_Y = 20;
    private static final double KNOCKBACK_VERTICAL = 0.5;
    private static final double KNOCKBACK_HORIZONTAL = 2.5;
    public static final int COOLDOWN = 40;
    private static final int TICKS_BEFORE_PLAYING_SOUND;
    private static final int DURATION;
    
    public SonicBoom() {
        super(ImmutableMap.of(MemoryModuleType.ATTACK_TARGET, MemoryStatus.VALUE_PRESENT, (MemoryModuleType<LivingEntity>)MemoryModuleType.SONIC_BOOM_COOLDOWN, MemoryStatus.VALUE_ABSENT, (MemoryModuleType<LivingEntity>)MemoryModuleType.SONIC_BOOM_SOUND_COOLDOWN, MemoryStatus.REGISTERED, (MemoryModuleType<LivingEntity>)MemoryModuleType.SONIC_BOOM_SOUND_DELAY, MemoryStatus.REGISTERED), SonicBoom.DURATION);
    }
    
    @Override
    protected boolean checkExtraStartConditions(final ServerLevel level, final Warden owner) {
        return owner.closerThan(owner.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).get(), 15.0, 20.0);
    }
    
    @Override
    protected boolean canStillUse(final ServerLevel level, final Warden entity, final long gameTime) {
        return true;
    }
    
    @Override
    protected void start(final ServerLevel level, final Warden entity, final long gameTime) {
        entity.getBrain().setMemoryWithExpiry(MemoryModuleType.ATTACK_COOLING_DOWN, true, SonicBoom.DURATION);
        entity.getBrain().setMemoryWithExpiry(MemoryModuleType.SONIC_BOOM_SOUND_DELAY, Unit.INSTANCE, SonicBoom.TICKS_BEFORE_PLAYING_SOUND);
        level.broadcastEntityEvent(entity, (byte)62);
        entity.playSound(SoundEvents.WARDEN_SONIC_CHARGE, 3.0f, 1.0f);
    }
    
    @Override
    protected void tick(final ServerLevel level, final Warden owner, final long gameTime) {
        owner.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).ifPresent(livingEntity -> owner.getLookControl().setLookAt(livingEntity.position()));
        if (!owner.getBrain().hasMemoryValue(MemoryModuleType.SONIC_BOOM_SOUND_DELAY) && !owner.getBrain().hasMemoryValue(MemoryModuleType.SONIC_BOOM_SOUND_COOLDOWN)) {
            owner.getBrain().setMemoryWithExpiry(MemoryModuleType.SONIC_BOOM_SOUND_COOLDOWN, Unit.INSTANCE, SonicBoom.DURATION - SonicBoom.TICKS_BEFORE_PLAYING_SOUND);
            final Optional<LivingEntity> memory = owner.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET);
            Objects.requireNonNull(owner);
            memory.filter(owner::canTargetEntity).filter(livingEntity -> owner.closerThan(livingEntity, 15.0, 20.0)).ifPresent(livingEntity -> {
                final Vec3 vec3 = owner.position().add(owner.getAttachments().get(EntityAttachment.WARDEN_CHEST, 0, owner.getYRot()));
                final Vec3 vec4 = livingEntity.getEyePosition().subtract(vec3);
                final Vec3 vec5 = vec4.normalize();
                for (int i = Mth.floor(vec4.length()) + 7, i2 = 1; i2 < i; ++i2) {
                    final Vec3 vec6 = vec3.add(vec5.scale(i2));
                    level.sendParticles(ParticleTypes.SONIC_BOOM, vec6.x, vec6.y, vec6.z, 1, 0.0, 0.0, 0.0, 0.0);
                }
                owner.playSound(SoundEvents.WARDEN_SONIC_BOOM, 3.0f, 1.0f);
                if (livingEntity.hurtServer(level, level.damageSources().sonicBoom(owner), 10.0f)) {
                    final double d = 0.5 * (1.0 - livingEntity.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
                    final double d2 = 2.5 * (1.0 - livingEntity.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
                    livingEntity.push(vec5.x() * d2, vec5.y() * d, vec5.z() * d2, owner);
                }
            });
        }
    }
    
    @Override
    protected void stop(final ServerLevel level, final Warden entity, final long gameTime) {
        setCooldown(entity, 40);
    }
    
    public static void setCooldown(final LivingEntity entity, final int cooldown) {
        entity.getBrain().setMemoryWithExpiry(MemoryModuleType.SONIC_BOOM_COOLDOWN, Unit.INSTANCE, cooldown);
    }
    
    static {
        TICKS_BEFORE_PLAYING_SOUND = Mth.ceil(34.0);
        DURATION = Mth.ceil(60.0f);
    }
}
