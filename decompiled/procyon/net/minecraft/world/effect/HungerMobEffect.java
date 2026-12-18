// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.effect;

import org.bukkit.event.entity.EntityExhaustionEvent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerLevel;

class HungerMobEffect extends MobEffect
{
    protected HungerMobEffect(final MobEffectCategory category, final int color) {
        super(category, color);
    }
    
    @Override
    public boolean applyEffectTick(final ServerLevel level, final LivingEntity entity, final int amplifier) {
        if (entity instanceof final Player player) {
            player.causeFoodExhaustion(0.005f * (amplifier + 1), EntityExhaustionEvent.ExhaustionReason.HUNGER_EFFECT);
        }
        return true;
    }
    
    @Override
    public boolean shouldApplyEffectTickThisTick(final int duration, final int amplifier) {
        return true;
    }
}
