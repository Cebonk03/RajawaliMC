// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.effect;

import net.minecraft.world.entity.raid.Raid;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.world.Difficulty;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerLevel;

class BadOmenMobEffect extends MobEffect
{
    protected BadOmenMobEffect(final MobEffectCategory category, final int color) {
        super(category, color);
    }
    
    @Override
    public boolean shouldApplyEffectTickThisTick(final int duration, final int amplifier) {
        return true;
    }
    
    @Override
    public boolean applyEffectTick(final ServerLevel level, final LivingEntity entity, final int amplifier) {
        if (entity instanceof final ServerPlayer serverPlayer) {
            if (!serverPlayer.isSpectator() && level.getDifficulty() != Difficulty.PEACEFUL && level.isVillage(serverPlayer.blockPosition())) {
                final Raid raidAt = level.getRaidAt(serverPlayer.blockPosition());
                if (UniverseConfig.oldRaidBehavior) {
                    level.getRaids().createOrExtendRaid(serverPlayer, serverPlayer.blockPosition());
                    return false;
                }
                if (raidAt == null || raidAt.getRaidOmenLevel() < raidAt.getMaxRaidOmenLevel()) {
                    serverPlayer.addEffect(new MobEffectInstance(MobEffects.RAID_OMEN, 600, amplifier));
                    serverPlayer.setRaidOmenPosition(serverPlayer.blockPosition());
                    return false;
                }
            }
        }
        return true;
    }
}
