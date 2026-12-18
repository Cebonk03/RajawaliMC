// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.effect;

public class InstantenousMobEffect extends MobEffect
{
    public InstantenousMobEffect(final MobEffectCategory category, final int color) {
        super(category, color);
    }
    
    @Override
    public boolean isInstantenous() {
        return true;
    }
    
    @Override
    public boolean shouldApplyEffectTickThisTick(final int duration, final int amplifier) {
        return duration >= 1;
    }
}
