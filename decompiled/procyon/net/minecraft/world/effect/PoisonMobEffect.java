// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.effect;

import org.bukkit.event.entity.EntityDamageEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerLevel;

public class PoisonMobEffect extends MobEffect
{
    public static final int DAMAGE_INTERVAL = 25;
    
    protected PoisonMobEffect(final MobEffectCategory category, final int color) {
        super(category, color);
    }
    
    @Override
    public boolean applyEffectTick(final ServerLevel level, final LivingEntity entity, final int amplifier) {
        if (entity.getHealth() > 1.0f) {
            entity.hurtServer(level, entity.damageSources().magic().knownCause(EntityDamageEvent.DamageCause.POISON), 1.0f);
        }
        return true;
    }
    
    @Override
    public boolean shouldApplyEffectTickThisTick(final int duration, final int amplifier) {
        final int i = 25 >> amplifier;
        return i <= 0 || duration % i == 0;
    }
}
