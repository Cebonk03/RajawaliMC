// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.effect;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerLevel;

public class WitherMobEffect extends MobEffect
{
    public static final int DAMAGE_INTERVAL = 40;
    
    protected WitherMobEffect(final MobEffectCategory category, final int color) {
        super(category, color);
    }
    
    @Override
    public boolean applyEffectTick(final ServerLevel level, final LivingEntity entity, final int amplifier) {
        entity.hurtServer(level, entity.damageSources().wither(), 1.0f);
        return true;
    }
    
    @Override
    public boolean shouldApplyEffectTickThisTick(final int duration, final int amplifier) {
        final int i = 40 >> amplifier;
        return i <= 0 || duration % i == 0;
    }
}
