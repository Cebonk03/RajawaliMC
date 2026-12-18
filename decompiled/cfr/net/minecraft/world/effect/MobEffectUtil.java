/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.effect;

import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.StringUtil;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import org.jspecify.annotations.Nullable;

public final class MobEffectUtil {
    private static transient /* synthetic */ String drDzNVpCTe = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static Component formatDuration(MobEffectInstance effect, float durationFactor, float ticksPerSecond) {
        if (effect.isInfiniteDuration()) {
            return Component.translatable("effect.duration.infinite");
        }
        int floor = Mth.floor((float)effect.getDuration() * durationFactor);
        return Component.literal(StringUtil.formatTickDuration(floor, ticksPerSecond));
    }

    public static boolean hasDigSpeed(LivingEntity entity) {
        return entity.hasEffect(MobEffects.HASTE) || entity.hasEffect(MobEffects.CONDUIT_POWER);
    }

    public static int getDigSpeedAmplification(LivingEntity entity) {
        MobEffectInstance conduitEffect;
        int i = 0;
        int i1 = 0;
        MobEffectInstance hasteEffect = entity.getEffect(MobEffects.HASTE);
        if (hasteEffect != null) {
            i = hasteEffect.getAmplifier();
        }
        if ((conduitEffect = entity.getEffect(MobEffects.CONDUIT_POWER)) != null) {
            i1 = conduitEffect.getAmplifier();
        }
        return Math.max(i, i1);
    }

    public static boolean hasWaterBreathing(LivingEntity entity) {
        return entity.hasEffect(MobEffects.WATER_BREATHING) || entity.hasEffect(MobEffects.CONDUIT_POWER) || entity.hasEffect(MobEffects.BREATH_OF_THE_NAUTILUS);
    }

    public static boolean shouldEffectsRefillAirsupply(LivingEntity entity) {
        return !entity.hasEffect(MobEffects.BREATH_OF_THE_NAUTILUS) || entity.hasEffect(MobEffects.WATER_BREATHING) || entity.hasEffect(MobEffects.CONDUIT_POWER);
    }

    public static List<ServerPlayer> addEffectToPlayersAround(ServerLevel level, @Nullable Entity source, Vec3 pos, double radius, MobEffectInstance effect, int duration) {
        return MobEffectUtil.addEffectToPlayersAround(level, source, pos, radius, effect, duration, EntityPotionEffectEvent.Cause.UNKNOWN);
    }

    public static List<ServerPlayer> addEffectToPlayersAround(ServerLevel level, @Nullable Entity source, Vec3 pos, double radius, MobEffectInstance effect, int duration, EntityPotionEffectEvent.Cause cause) {
        return MobEffectUtil.addEffectToPlayersAround(level, source, pos, radius, effect, duration, cause, null);
    }

    public static List<ServerPlayer> addEffectToPlayersAround(ServerLevel level, @Nullable Entity source, Vec3 pos, double radius, MobEffectInstance effect, int duration, EntityPotionEffectEvent.Cause cause, @Nullable Predicate<ServerPlayer> playerPredicate) {
        Holder<MobEffect> effect1 = effect.getEffect();
        List<ServerPlayer> players = level.getPlayers(serverPlayer -> {
            MobEffectInstance effectInstance;
            boolean condition;
            boolean bl = condition = !(!serverPlayer.gameMode.isSurvival() || source != null && source.isAlliedTo((Entity)serverPlayer) || !pos.closerThan(serverPlayer.position(), radius) || (effectInstance = serverPlayer.getEffect(effect1)) != null && effectInstance.getAmplifier() >= effect.getAmplifier() && !effectInstance.endsWithin(duration - 1));
            if (condition) {
                return playerPredicate == null || playerPredicate.test((ServerPlayer)serverPlayer);
            }
            return false;
        });
        players.forEach(serverPlayer -> serverPlayer.addEffect(new MobEffectInstance(effect), source, cause));
        return players;
    }
}

