// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.effect;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.core.Holder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.AbstractWindCharge;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;

class WindChargedMobEffect extends MobEffect
{
    protected WindChargedMobEffect(final MobEffectCategory category, final int color) {
        super(category, color, ParticleTypes.SMALL_GUST);
    }
    
    @Override
    public void onMobRemoved(final ServerLevel level, final LivingEntity entity, final int amplifier, final Entity.RemovalReason reason) {
        if (reason == Entity.RemovalReason.KILLED) {
            final double x = entity.getX();
            final double d = entity.getY() + entity.getBbHeight() / 2.0f;
            final double z = entity.getZ();
            final float f = 3.0f + entity.getRandom().nextFloat() * 2.0f;
            level.explode(entity, null, AbstractWindCharge.EXPLOSION_DAMAGE_CALCULATOR, x, d, z, f, false, Level.ExplosionInteraction.TRIGGER, ParticleTypes.GUST_EMITTER_SMALL, ParticleTypes.GUST_EMITTER_LARGE, WeightedList.of(), SoundEvents.BREEZE_WIND_CHARGE_BURST);
        }
    }
}
