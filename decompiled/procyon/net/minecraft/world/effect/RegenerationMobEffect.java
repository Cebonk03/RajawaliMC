// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.effect;

import org.bukkit.event.entity.EntityRegainHealthEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerLevel;

class RegenerationMobEffect extends MobEffect
{
    protected RegenerationMobEffect(final MobEffectCategory category, final int color) {
        super(category, color);
    }
    
    @Override
    public boolean applyEffectTick(final ServerLevel level, final LivingEntity entity, final int amplifier) {
        if (entity.getHealth() < entity.getMaxHealth()) {
            entity.heal(1.0f, EntityRegainHealthEvent.RegainReason.MAGIC_REGEN);
        }
        return true;
    }
    
    @Override
    public boolean shouldApplyEffectTickThisTick(final int duration, final int amplifier) {
        final int i = 50 >> amplifier;
        return i <= 0 || duration % i == 0;
    }
    
    public boolean shouldApplyEffectTickThisTick(final LivingEntity entity, final int duration, final int amplifier) {
        final int i = (amplifier == 0) ? entity.regenProperties.regen1TickRate() : (50 >> amplifier);
        return i <= 0 || duration % i == 0;
    }
}
