// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.monster.skeleton;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;

public class Parched extends AbstractSkeleton
{
    public Parched(final EntityType<? extends AbstractSkeleton> type, final Level level) {
        super(type, level);
    }
    
    @Override
    protected AbstractArrow getArrow(final ItemStack arrow, final float velocity, final ItemStack weapon) {
        final AbstractArrow abstractArrow = super.getArrow(arrow, velocity, weapon);
        if (abstractArrow instanceof final Arrow arrow2) {
            arrow2.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 600));
        }
        return abstractArrow;
    }
    
    public static AttributeSupplier.Builder createAttributes() {
        return AbstractSkeleton.createAttributes().add(Attributes.MAX_HEALTH, 16.0);
    }
    
    @Override
    public SoundEvent getAmbientSound() {
        return SoundEvents.PARCHED_AMBIENT;
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return SoundEvents.PARCHED_HURT;
    }
    
    @Override
    public SoundEvent getDeathSound() {
        return SoundEvents.PARCHED_DEATH;
    }
    
    @Override
    SoundEvent getStepSound() {
        return SoundEvents.PARCHED_STEP;
    }
    
    @Override
    protected int getHardAttackInterval() {
        return 50;
    }
    
    @Override
    protected int getAttackInterval() {
        return 70;
    }
    
    @Override
    public boolean canBeAffected(final MobEffectInstance effectInstance) {
        return effectInstance.getEffect() != MobEffects.WEAKNESS && super.canBeAffected(effectInstance);
    }
}
