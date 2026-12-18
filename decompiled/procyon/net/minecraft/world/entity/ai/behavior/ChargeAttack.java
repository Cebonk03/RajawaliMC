// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.entity.ai.attributes.Attributes;
import java.util.List;
import net.minecraft.world.level.entity.EntityTypeTest;
import java.util.ArrayList;
import java.util.Optional;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerLevel;
import java.util.Map;
import com.google.common.collect.ImmutableMap;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.phys.Vec3;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.animal.Animal;

public class ChargeAttack extends Behavior<Animal>
{
    private final int timeBetweenAttacks;
    private final TargetingConditions chargeTargeting;
    private final float speed;
    private final float knockbackForce;
    private final double maxTargetDetectionDistance;
    private final double maxChargeDistance;
    private final SoundEvent chargeSound;
    private Vec3 chargeVelocityVector;
    private Vec3 startPosition;
    
    public ChargeAttack(final int timeBetweenAttacks, final TargetingConditions chargeTargeting, final float speed, final float knockbackForce, final double maxChargeDistance, final double maxTargetDetectionDistance, final SoundEvent chargeSound) {
        super(ImmutableMap.of(MemoryModuleType.CHARGE_COOLDOWN_TICKS, MemoryStatus.VALUE_ABSENT, (MemoryModuleType<Integer>)MemoryModuleType.ATTACK_TARGET, MemoryStatus.VALUE_PRESENT));
        this.timeBetweenAttacks = timeBetweenAttacks;
        this.chargeTargeting = chargeTargeting;
        this.speed = speed;
        this.knockbackForce = knockbackForce;
        this.maxChargeDistance = maxChargeDistance;
        this.maxTargetDetectionDistance = maxTargetDetectionDistance;
        this.chargeSound = chargeSound;
        this.chargeVelocityVector = Vec3.ZERO;
        this.startPosition = Vec3.ZERO;
    }
    
    @Override
    protected boolean checkExtraStartConditions(final ServerLevel level, final Animal owner) {
        return owner.getBrain().hasMemoryValue(MemoryModuleType.ATTACK_TARGET);
    }
    
    @Override
    protected boolean canStillUse(final ServerLevel level, final Animal entity, final long gameTime) {
        final Brain<?> brain = entity.getBrain();
        final Optional<LivingEntity> memory = brain.getMemory(MemoryModuleType.ATTACK_TARGET);
        if (memory.isEmpty()) {
            return false;
        }
        final LivingEntity livingEntity = memory.get();
        if (entity instanceof final TamableAnimal tamableAnimal) {
            if (tamableAnimal.isTame()) {
                return false;
            }
        }
        if (entity.position().subtract(this.startPosition).lengthSqr() < this.maxChargeDistance * this.maxChargeDistance && livingEntity.position().subtract(entity.position()).lengthSqr() < this.maxTargetDetectionDistance * this.maxTargetDetectionDistance && entity.hasLineOfSight(livingEntity) && !brain.hasMemoryValue(MemoryModuleType.CHARGE_COOLDOWN_TICKS)) {
            return true;
        }
        return false;
    }
    
    @Override
    protected void start(final ServerLevel level, final Animal entity, final long gameTime) {
        final Brain<?> brain = entity.getBrain();
        this.startPosition = entity.position();
        final LivingEntity livingEntity = brain.getMemory(MemoryModuleType.ATTACK_TARGET).get();
        final Vec3 vec3 = livingEntity.position().subtract(entity.position()).normalize();
        this.chargeVelocityVector = vec3.scale(this.speed);
        if (this.canStillUse(level, entity, gameTime)) {
            entity.playSound(this.chargeSound);
        }
    }
    
    @Override
    protected void tick(final ServerLevel level, final Animal owner, final long gameTime) {
        final Brain<?> brain = owner.getBrain();
        final LivingEntity livingEntity = brain.getMemory(MemoryModuleType.ATTACK_TARGET).orElseThrow();
        owner.lookAt(livingEntity, 360.0f, 360.0f);
        owner.setDeltaMovement(this.chargeVelocityVector);
        final List<LivingEntity> list = new ArrayList<LivingEntity>(1);
        LivingEntity livingEntity2 = null;
        level.getEntities((EntityTypeTest<Entity, Entity>)EntityTypeTest.forClass((Class<T>)LivingEntity.class), owner.getBoundingBox(), livingEntity2 -> this.chargeTargeting.test(level, owner, livingEntity2), (List<? super Entity>)list, 1);
        if (!list.isEmpty()) {
            livingEntity2 = list.get(0);
            if (owner.hasPassenger(livingEntity2)) {
                return;
            }
            this.dealDamageToTarget(level, owner, livingEntity2);
            this.dealKnockBack(owner, livingEntity2);
            this.stop(level, owner, gameTime);
        }
    }
    
    private void dealDamageToTarget(final ServerLevel level, final Animal animal, final LivingEntity target) {
        final DamageSource damageSource = level.damageSources().mobAttack(animal);
        final float f = (float)animal.getAttributeValue(Attributes.ATTACK_DAMAGE);
        if (target.hurtServer(level, damageSource, f)) {
            EnchantmentHelper.doPostAttackEffects(level, target, damageSource);
        }
    }
    
    private void dealKnockBack(final Animal animal, final LivingEntity target) {
        final int i = animal.hasEffect(MobEffects.SPEED) ? (animal.getEffect(MobEffects.SPEED).getAmplifier() + 1) : 0;
        final int i2 = animal.hasEffect(MobEffects.SLOWNESS) ? (animal.getEffect(MobEffects.SLOWNESS).getAmplifier() + 1) : 0;
        final float f = 0.25f * (i - i2);
        final float f2 = Mth.clamp(this.speed * (float)animal.getAttributeValue(Attributes.MOVEMENT_SPEED), 0.2f, 2.0f) + f;
        animal.causeExtraKnockback(target, f2 * this.knockbackForce, animal.getDeltaMovement());
    }
    
    @Override
    protected void stop(final ServerLevel level, final Animal entity, final long gameTime) {
        entity.getBrain().setMemory(MemoryModuleType.CHARGE_COOLDOWN_TICKS, this.timeBetweenAttacks);
        entity.getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET);
    }
}
