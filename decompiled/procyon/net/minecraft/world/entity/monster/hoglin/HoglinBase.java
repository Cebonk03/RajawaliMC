// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.monster.hoglin;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerLevel;

public interface HoglinBase
{
    public static final int ATTACK_ANIMATION_DURATION = 10;
    public static final float PROBABILITY_OF_SPAWNING_AS_BABY = 0.2f;
    
    int getAttackAnimationRemainingTicks();
    
    default boolean hurtAndThrowTarget(final ServerLevel level, final LivingEntity entity, final LivingEntity target) {
        final float f = (float)entity.getAttributeValue(Attributes.ATTACK_DAMAGE);
        float f2;
        if (!entity.isBaby() && (int)f > 0) {
            f2 = f / 2.0f + level.random.nextInt((int)f);
        }
        else {
            f2 = f;
        }
        final DamageSource damageSource = entity.damageSources().mobAttack(entity);
        final boolean flag = target.hurtServer(level, damageSource, f2);
        if (flag) {
            EnchantmentHelper.doPostAttackEffects(level, target, damageSource);
            if (!entity.isBaby()) {
                throwTarget(entity, target);
            }
        }
        return flag;
    }
    
    default void throwTarget(final LivingEntity hoglin, final LivingEntity target) {
        final double attributeValue = hoglin.getAttributeValue(Attributes.ATTACK_KNOCKBACK);
        final double attributeValue2 = target.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE);
        final double d = attributeValue - attributeValue2;
        if (d > 0.0) {
            final double d2 = target.getX() - hoglin.getX();
            final double d3 = target.getZ() - hoglin.getZ();
            final float f = (float)(hoglin.level().random.nextInt(21) - 10);
            final double d4 = d * (hoglin.level().random.nextFloat() * 0.5f + 0.2f);
            final Vec3 vec3 = new Vec3(d2, 0.0, d3).normalize().scale(d4).yRot(f);
            final double d5 = d * hoglin.level().random.nextFloat() * 0.5;
            target.push(vec3.x, d5, vec3.z, hoglin);
            target.hurtMarked = true;
        }
    }
}
