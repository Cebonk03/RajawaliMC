// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.effect;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerLevel;

class AbsorptionMobEffect extends MobEffect
{
    protected AbsorptionMobEffect(final MobEffectCategory category, final int color) {
        super(category, color);
    }
    
    @Override
    public boolean applyEffectTick(final ServerLevel level, final LivingEntity entity, final int amplifier) {
        return entity.getAbsorptionAmount() > 0.0f;
    }
    
    @Override
    public boolean shouldApplyEffectTickThisTick(final int duration, final int amplifier) {
        return true;
    }
    
    @Override
    public void onEffectStarted(final LivingEntity entity, final int amplifier) {
        super.onEffectStarted(entity, amplifier);
        entity.setAbsorptionAmount(Math.max(entity.getAbsorptionAmount(), (float)(4 * (1 + amplifier))));
    }
}
