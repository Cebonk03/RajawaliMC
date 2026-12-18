// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.effect;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.particles.ParticleOptions;

class RaidOmenMobEffect extends MobEffect
{
    protected RaidOmenMobEffect(final MobEffectCategory category, final int color, final ParticleOptions particle) {
        super(category, color, particle);
    }
    
    @Override
    public boolean shouldApplyEffectTickThisTick(final int duration, final int amplifier) {
        return duration == 1;
    }
    
    @Override
    public boolean applyEffectTick(final ServerLevel level, final LivingEntity entity, final int amplifier) {
        if (entity instanceof final ServerPlayer serverPlayer) {
            if (!entity.isSpectator()) {
                final BlockPos raidOmenPosition = serverPlayer.getRaidOmenPosition();
                if (raidOmenPosition != null) {
                    level.getRaids().createOrExtendRaid(serverPlayer, raidOmenPosition);
                    serverPlayer.clearRaidOmenPosition();
                    return false;
                }
            }
        }
        return true;
    }
}
