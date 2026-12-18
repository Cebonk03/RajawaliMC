// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.potion;

import com.google.common.collect.ImmutableBiMap;
import org.bukkit.potion.PotionEffectType;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffectInstance;
import org.bukkit.potion.PotionEffect;
import com.google.common.base.Preconditions;
import org.bukkit.potion.PotionData;
import org.bukkit.potion.PotionType;
import com.google.common.collect.BiMap;

public class CraftPotionUtil
{
    private static final BiMap<PotionType, PotionType> upgradeable;
    private static final BiMap<PotionType, PotionType> extendable;
    
    public static PotionType fromBukkit(final PotionData data) {
        if (data == null) {
            return null;
        }
        PotionType type;
        if (data.isUpgraded()) {
            type = CraftPotionUtil.upgradeable.get(data.getType());
        }
        else if (data.isExtended()) {
            type = CraftPotionUtil.extendable.get(data.getType());
        }
        else {
            type = data.getType();
        }
        Preconditions.checkNotNull(type, "Unknown potion type from data " + String.valueOf(data));
        return type;
    }
    
    public static PotionData toBukkit(final PotionType type) {
        if (type == null) {
            return null;
        }
        PotionType potionType = CraftPotionUtil.extendable.inverse().get(type);
        if (potionType != null) {
            return new PotionData(potionType, true, false);
        }
        potionType = CraftPotionUtil.upgradeable.inverse().get(type);
        if (potionType != null) {
            return new PotionData(potionType, false, true);
        }
        return new PotionData(type, false, false);
    }
    
    public static MobEffectInstance fromBukkit(final PotionEffect effect) {
        final Holder<MobEffect> type = CraftPotionEffectType.bukkitToMinecraftHolder(effect.getType());
        return new MobEffectInstance(type, effect.getDuration(), effect.getAmplifier(), effect.isAmbient(), effect.hasParticles(), effect.hasIcon());
    }
    
    public static PotionEffect toBukkit(final MobEffectInstance effect) {
        final PotionEffectType type = CraftPotionEffectType.minecraftHolderToBukkit(effect.getEffect());
        final int amp = effect.getAmplifier();
        final int duration = effect.getDuration();
        final boolean ambient = effect.isAmbient();
        final boolean particles = effect.isVisible();
        return new PotionEffect(type, duration, amp, ambient, particles, effect.showIcon(), (effect.hiddenEffect == null) ? null : toBukkit(effect.hiddenEffect));
    }
    
    public static boolean equals(final Holder<MobEffect> mobEffect, final PotionEffectType type) {
        final PotionEffectType typeV = CraftPotionEffectType.minecraftHolderToBukkit(mobEffect);
        return typeV.equals(type);
    }
    
    static {
        upgradeable = ImmutableBiMap.builder().put(PotionType.HARMING, PotionType.STRONG_HARMING).put(PotionType.HEALING, PotionType.STRONG_HEALING).put(PotionType.LEAPING, PotionType.STRONG_LEAPING).put(PotionType.POISON, PotionType.STRONG_POISON).put(PotionType.REGENERATION, PotionType.STRONG_REGENERATION).put(PotionType.SLOWNESS, PotionType.STRONG_SLOWNESS).put(PotionType.STRENGTH, PotionType.STRONG_STRENGTH).put(PotionType.SWIFTNESS, PotionType.STRONG_SWIFTNESS).put(PotionType.TURTLE_MASTER, PotionType.STRONG_TURTLE_MASTER).build();
        extendable = ImmutableBiMap.builder().put(PotionType.FIRE_RESISTANCE, PotionType.LONG_FIRE_RESISTANCE).put(PotionType.INVISIBILITY, PotionType.LONG_INVISIBILITY).put(PotionType.LEAPING, PotionType.LONG_LEAPING).put(PotionType.NIGHT_VISION, PotionType.LONG_NIGHT_VISION).put(PotionType.POISON, PotionType.LONG_POISON).put(PotionType.REGENERATION, PotionType.LONG_REGENERATION).put(PotionType.SLOW_FALLING, PotionType.LONG_SLOW_FALLING).put(PotionType.SLOWNESS, PotionType.LONG_SLOWNESS).put(PotionType.STRENGTH, PotionType.LONG_STRENGTH).put(PotionType.SWIFTNESS, PotionType.LONG_SWIFTNESS).put(PotionType.TURTLE_MASTER, PotionType.LONG_TURTLE_MASTER).put(PotionType.WATER_BREATHING, PotionType.LONG_WATER_BREATHING).put(PotionType.WEAKNESS, PotionType.LONG_WEAKNESS).build();
    }
}
