// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.effect;

import net.minecraft.core.Holder;
import net.minecraft.core.Position;
import java.util.function.Predicate;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import net.minecraft.server.level.ServerPlayer;
import java.util.List;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.util.StringUtil;
import net.minecraft.util.Mth;
import net.minecraft.network.chat.Component;

public final class MobEffectUtil
{
    public static Component formatDuration(final MobEffectInstance effect, final float durationFactor, final float ticksPerSecond) {
        if (effect.isInfiniteDuration()) {
            return Component.translatable("effect.duration.infinite");
        }
        final int floor = Mth.floor(effect.getDuration() * durationFactor);
        return Component.literal(StringUtil.formatTickDuration(floor, ticksPerSecond));
    }
    
    public static boolean hasDigSpeed(final LivingEntity entity) {
        return entity.hasEffect(MobEffects.HASTE) || entity.hasEffect(MobEffects.CONDUIT_POWER);
    }
    
    public static int getDigSpeedAmplification(final LivingEntity entity) {
        int i = 0;
        int i2 = 0;
        final MobEffectInstance hasteEffect = entity.getEffect(MobEffects.HASTE);
        if (hasteEffect != null) {
            i = hasteEffect.getAmplifier();
        }
        final MobEffectInstance conduitEffect = entity.getEffect(MobEffects.CONDUIT_POWER);
        if (conduitEffect != null) {
            i2 = conduitEffect.getAmplifier();
        }
        return Math.max(i, i2);
    }
    
    public static boolean hasWaterBreathing(final LivingEntity entity) {
        return entity.hasEffect(MobEffects.WATER_BREATHING) || entity.hasEffect(MobEffects.CONDUIT_POWER) || entity.hasEffect(MobEffects.BREATH_OF_THE_NAUTILUS);
    }
    
    public static boolean shouldEffectsRefillAirsupply(final LivingEntity entity) {
        return !entity.hasEffect(MobEffects.BREATH_OF_THE_NAUTILUS) || entity.hasEffect(MobEffects.WATER_BREATHING) || entity.hasEffect(MobEffects.CONDUIT_POWER);
    }
    
    public static List<ServerPlayer> addEffectToPlayersAround(final ServerLevel level, final Entity source, final Vec3 pos, final double radius, final MobEffectInstance effect, final int duration) {
        return addEffectToPlayersAround(level, source, pos, radius, effect, duration, EntityPotionEffectEvent.Cause.UNKNOWN);
    }
    
    public static List<ServerPlayer> addEffectToPlayersAround(final ServerLevel level, final Entity source, final Vec3 pos, final double radius, final MobEffectInstance effect, final int duration, final EntityPotionEffectEvent.Cause cause) {
        return addEffectToPlayersAround(level, source, pos, radius, effect, duration, cause, null);
    }
    
    public static List<ServerPlayer> addEffectToPlayersAround(final ServerLevel level, final Entity source, final Vec3 pos, final double radius, final MobEffectInstance effect, final int duration, final EntityPotionEffectEvent.Cause cause, final Predicate<ServerPlayer> playerPredicate) {
        final Holder<MobEffect> effect2 = effect.getEffect();
        final List<ServerPlayer> players = level.getPlayers(serverPlayer -> {
            Label_0080_2: {
                if (serverPlayer.gameMode.isSurvival() && (source == null || !source.isAlliedTo(serverPlayer)) && pos.closerThan(serverPlayer.position(), radius)) {
                    final MobEffectInstance effectInstance = serverPlayer.getEffect(effect1);
                    final Object o;
                    if (o == null || effectInstance.getAmplifier() < effect.getAmplifier() || effectInstance.endsWithin(duration - 1)) {
                        break Label_0080_2;
                    }
                }
            }
            final boolean b;
            final boolean condition = b;
            if (condition) {
                return playerPredicate == null || playerPredicate.test(serverPlayer);
            }
            else {
                return false;
            }
        });
        players.forEach(serverPlayer -> serverPlayer.addEffect(new MobEffectInstance(effect), source, cause));
        return players;
    }
}
