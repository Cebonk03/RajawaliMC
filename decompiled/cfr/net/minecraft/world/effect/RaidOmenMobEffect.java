/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.effect;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

class RaidOmenMobEffect
extends MobEffect {
    private static transient /* synthetic */ String qGwyxzRvtp = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    protected RaidOmenMobEffect(MobEffectCategory category, int color, ParticleOptions particle) {
        super(category, color, particle);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration == 1;
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
        if (entity instanceof ServerPlayer) {
            BlockPos raidOmenPosition;
            ServerPlayer serverPlayer = (ServerPlayer)entity;
            if (!entity.isSpectator() && (raidOmenPosition = serverPlayer.getRaidOmenPosition()) != null) {
                level.getRaids().createOrExtendRaid(serverPlayer, raidOmenPosition);
                serverPlayer.clearRaidOmenPosition();
                return false;
            }
        }
        return true;
    }
}

