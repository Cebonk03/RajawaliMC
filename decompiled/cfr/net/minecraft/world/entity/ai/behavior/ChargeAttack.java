/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import java.util.ArrayList;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.Vec3;

public class ChargeAttack
extends Behavior<Animal> {
    private final int timeBetweenAttacks;
    private final TargetingConditions chargeTargeting;
    private final float speed;
    private final float knockbackForce;
    private final double maxTargetDetectionDistance;
    private final double maxChargeDistance;
    private final SoundEvent chargeSound;
    private Vec3 chargeVelocityVector;
    private Vec3 startPosition;
    private static transient /* synthetic */ String LfRcdIZFst = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public ChargeAttack(int timeBetweenAttacks, TargetingConditions chargeTargeting, float speed, float knockbackForce, double maxChargeDistance, double maxTargetDetectionDistance, SoundEvent chargeSound) {
        super(ImmutableMap.of(MemoryModuleType.CHARGE_COOLDOWN_TICKS, MemoryStatus.VALUE_ABSENT, MemoryModuleType.ATTACK_TARGET, MemoryStatus.VALUE_PRESENT));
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
    protected boolean checkExtraStartConditions(ServerLevel level, Animal owner) {
        return owner.getBrain().hasMemoryValue(MemoryModuleType.ATTACK_TARGET);
    }

    @Override
    protected boolean canStillUse(ServerLevel level, Animal entity, long gameTime) {
        TamableAnimal tamableAnimal;
        Brain<Integer> brain = entity.getBrain();
        Optional<LivingEntity> memory = brain.getMemory(MemoryModuleType.ATTACK_TARGET);
        if (memory.isEmpty()) {
            return false;
        }
        LivingEntity livingEntity = memory.get();
        return !(entity instanceof TamableAnimal && (tamableAnimal = (TamableAnimal)entity).isTame() || entity.position().subtract(this.startPosition).lengthSqr() >= this.maxChargeDistance * this.maxChargeDistance || livingEntity.position().subtract(entity.position()).lengthSqr() >= this.maxTargetDetectionDistance * this.maxTargetDetectionDistance || !entity.hasLineOfSight(livingEntity) || brain.hasMemoryValue(MemoryModuleType.CHARGE_COOLDOWN_TICKS));
    }

    @Override
    protected void start(ServerLevel level, Animal entity, long gameTime) {
        Brain<?> brain = entity.getBrain();
        this.startPosition = entity.position();
        LivingEntity livingEntity = brain.getMemory(MemoryModuleType.ATTACK_TARGET).get();
        Vec3 vec3 = livingEntity.position().subtract(entity.position()).normalize();
        this.chargeVelocityVector = vec3.scale(this.speed);
        if (this.canStillUse(level, entity, gameTime)) {
            entity.playSound(this.chargeSound);
        }
    }

    @Override
    protected void tick(ServerLevel level, Animal owner, long gameTime) {
        Brain<?> brain = owner.getBrain();
        LivingEntity livingEntity = brain.getMemory(MemoryModuleType.ATTACK_TARGET).orElseThrow();
        owner.lookAt(livingEntity, 360.0f, 360.0f);
        owner.setDeltaMovement(this.chargeVelocityVector);
        ArrayList list = new ArrayList(1);
        level.getEntities(EntityTypeTest.forClass(LivingEntity.class), owner.getBoundingBox(), livingEntity2 -> this.chargeTargeting.test(level, owner, (LivingEntity)livingEntity2), list, 1);
        if (!list.isEmpty()) {
            LivingEntity livingEntity1 = (LivingEntity)list.get(0);
            if (owner.hasPassenger(livingEntity1)) {
                return;
            }
            this.dealDamageToTarget(level, owner, livingEntity1);
            this.dealKnockBack(owner, livingEntity1);
            this.stop(level, owner, gameTime);
        }
    }

    private void dealDamageToTarget(ServerLevel level, Animal animal, LivingEntity target) {
        float f;
        DamageSource damageSource = level.damageSources().mobAttack(animal);
        if (target.hurtServer(level, damageSource, f = (float)animal.getAttributeValue(Attributes.ATTACK_DAMAGE))) {
            EnchantmentHelper.doPostAttackEffects(level, target, damageSource);
        }
    }

    private void dealKnockBack(Animal animal, LivingEntity target) {
        int i = animal.hasEffect(MobEffects.SPEED) ? animal.getEffect(MobEffects.SPEED).getAmplifier() + 1 : 0;
        int i1 = animal.hasEffect(MobEffects.SLOWNESS) ? animal.getEffect(MobEffects.SLOWNESS).getAmplifier() + 1 : 0;
        float f = 0.25f * (float)(i - i1);
        float f1 = Mth.clamp(this.speed * (float)animal.getAttributeValue(Attributes.MOVEMENT_SPEED), 0.2f, 2.0f) + f;
        animal.causeExtraKnockback(target, f1 * this.knockbackForce, animal.getDeltaMovement());
    }

    @Override
    protected void stop(ServerLevel level, Animal entity, long gameTime) {
        entity.getBrain().setMemory(MemoryModuleType.CHARGE_COOLDOWN_TICKS, this.timeBetweenAttacks);
        entity.getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET);
    }
}

