// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.potion;

import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import com.google.common.collect.HashBiMap;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.attribute.Attribute;
import java.util.Map;
import com.google.common.collect.Lists;
import java.util.Locale;
import com.google.common.base.Preconditions;
import org.jetbrains.annotations.ApiStatus;
import java.util.Iterator;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.Nullable;
import org.bukkit.Color;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.jetbrains.annotations.NotNull;
import com.google.common.collect.BiMap;
import io.papermc.paper.world.flag.FeatureDependant;
import org.bukkit.Translatable;
import org.bukkit.Keyed;

public abstract class PotionEffectType implements Keyed, Translatable, net.kyori.adventure.translation.Translatable, FeatureDependant
{
    private static final BiMap<Integer, PotionEffectType> ID_MAP;
    public static final PotionEffectType SPEED;
    public static final PotionEffectType SLOWNESS;
    public static final PotionEffectType HASTE;
    public static final PotionEffectType MINING_FATIGUE;
    public static final PotionEffectType STRENGTH;
    public static final PotionEffectType INSTANT_HEALTH;
    public static final PotionEffectType INSTANT_DAMAGE;
    public static final PotionEffectType JUMP_BOOST;
    public static final PotionEffectType NAUSEA;
    public static final PotionEffectType REGENERATION;
    public static final PotionEffectType RESISTANCE;
    public static final PotionEffectType FIRE_RESISTANCE;
    public static final PotionEffectType WATER_BREATHING;
    public static final PotionEffectType INVISIBILITY;
    public static final PotionEffectType BLINDNESS;
    public static final PotionEffectType NIGHT_VISION;
    public static final PotionEffectType HUNGER;
    public static final PotionEffectType WEAKNESS;
    public static final PotionEffectType POISON;
    public static final PotionEffectType WITHER;
    public static final PotionEffectType HEALTH_BOOST;
    public static final PotionEffectType ABSORPTION;
    public static final PotionEffectType SATURATION;
    public static final PotionEffectType GLOWING;
    public static final PotionEffectType LEVITATION;
    public static final PotionEffectType LUCK;
    public static final PotionEffectType UNLUCK;
    public static final PotionEffectType SLOW_FALLING;
    public static final PotionEffectType CONDUIT_POWER;
    public static final PotionEffectType DOLPHINS_GRACE;
    public static final PotionEffectType BAD_OMEN;
    public static final PotionEffectType HERO_OF_THE_VILLAGE;
    public static final PotionEffectType DARKNESS;
    public static final PotionEffectType TRIAL_OMEN;
    public static final PotionEffectType RAID_OMEN;
    public static final PotionEffectType WIND_CHARGED;
    public static final PotionEffectType WEAVING;
    public static final PotionEffectType OOZING;
    public static final PotionEffectType INFESTED;
    public static final PotionEffectType BREATH_OF_THE_NAUTILUS;
    
    @NotNull
    private static PotionEffectType getPotionEffectType(final int typeId, @NotNull final String key) {
        final PotionEffectType potionEffectType = Registry.EFFECT.getOrThrow(NamespacedKey.minecraft(key));
        if (typeId > 0) {
            PotionEffectType.ID_MAP.put(typeId, potionEffectType);
        }
        return potionEffectType;
    }
    
    @NotNull
    public abstract PotionEffect createEffect(final int p0, final int p1);
    
    public abstract boolean isInstant();
    
    @NotNull
    public abstract PotionEffectTypeCategory getCategory();
    
    @NotNull
    public abstract Color getColor();
    
    @Deprecated(since = "1.14", forRemoval = true)
    public abstract double getDurationModifier();
    
    @Deprecated(since = "1.6.2", forRemoval = true)
    public abstract int getId();
    
    @Deprecated(since = "1.20.3")
    @NotNull
    public abstract String getName();
    
    @Deprecated(since = "1.20.3")
    @Contract("null -> null")
    @Nullable
    public static PotionEffectType getByKey(@Nullable final NamespacedKey key) {
        if (key == null) {
            return null;
        }
        return Registry.EFFECT.get(key);
    }
    
    @ApiStatus.Internal
    @Nullable
    public static PotionEffectType getById(final int id) {
        final PotionEffectType type = PotionEffectType.ID_MAP.get(id);
        if (type != null) {
            return type;
        }
        for (final PotionEffectType other : Registry.EFFECT) {
            if (other.getId() == id) {
                PotionEffectType.ID_MAP.put(id, other);
                return other;
            }
        }
        return null;
    }
    
    @Deprecated(since = "1.20.3")
    @Nullable
    public static PotionEffectType getByName(@NotNull final String name) {
        Preconditions.checkArgument(name != null, (Object)"name cannot be null");
        return Registry.EFFECT.get(NamespacedKey.fromString(name.toLowerCase(Locale.ROOT)));
    }
    
    @Deprecated(since = "1.20.3")
    @NotNull
    public static PotionEffectType[] values() {
        return Lists.newArrayList((Iterable<?>)Registry.EFFECT).toArray(new PotionEffectType[0]);
    }
    
    @NotNull
    public abstract Map<Attribute, AttributeModifier> getEffectAttributes();
    
    public abstract double getAttributeModifierAmount(@NotNull final Attribute p0, final int p1);
    
    @NotNull
    public abstract Category getEffectCategory();
    
    static {
        ID_MAP = HashBiMap.create();
        SPEED = getPotionEffectType(1, "speed");
        SLOWNESS = getPotionEffectType(2, "slowness");
        HASTE = getPotionEffectType(3, "haste");
        MINING_FATIGUE = getPotionEffectType(4, "mining_fatigue");
        STRENGTH = getPotionEffectType(5, "strength");
        INSTANT_HEALTH = getPotionEffectType(6, "instant_health");
        INSTANT_DAMAGE = getPotionEffectType(7, "instant_damage");
        JUMP_BOOST = getPotionEffectType(8, "jump_boost");
        NAUSEA = getPotionEffectType(9, "nausea");
        REGENERATION = getPotionEffectType(10, "regeneration");
        RESISTANCE = getPotionEffectType(11, "resistance");
        FIRE_RESISTANCE = getPotionEffectType(12, "fire_resistance");
        WATER_BREATHING = getPotionEffectType(13, "water_breathing");
        INVISIBILITY = getPotionEffectType(14, "invisibility");
        BLINDNESS = getPotionEffectType(15, "blindness");
        NIGHT_VISION = getPotionEffectType(16, "night_vision");
        HUNGER = getPotionEffectType(17, "hunger");
        WEAKNESS = getPotionEffectType(18, "weakness");
        POISON = getPotionEffectType(19, "poison");
        WITHER = getPotionEffectType(20, "wither");
        HEALTH_BOOST = getPotionEffectType(21, "health_boost");
        ABSORPTION = getPotionEffectType(22, "absorption");
        SATURATION = getPotionEffectType(23, "saturation");
        GLOWING = getPotionEffectType(24, "glowing");
        LEVITATION = getPotionEffectType(25, "levitation");
        LUCK = getPotionEffectType(26, "luck");
        UNLUCK = getPotionEffectType(27, "unluck");
        SLOW_FALLING = getPotionEffectType(28, "slow_falling");
        CONDUIT_POWER = getPotionEffectType(29, "conduit_power");
        DOLPHINS_GRACE = getPotionEffectType(30, "dolphins_grace");
        BAD_OMEN = getPotionEffectType(31, "bad_omen");
        HERO_OF_THE_VILLAGE = getPotionEffectType(32, "hero_of_the_village");
        DARKNESS = getPotionEffectType(33, "darkness");
        TRIAL_OMEN = getPotionEffectType(34, "trial_omen");
        RAID_OMEN = getPotionEffectType(35, "raid_omen");
        WIND_CHARGED = getPotionEffectType(36, "wind_charged");
        WEAVING = getPotionEffectType(37, "weaving");
        OOZING = getPotionEffectType(38, "oozing");
        INFESTED = getPotionEffectType(39, "infested");
        BREATH_OF_THE_NAUTILUS = getPotionEffectType(40, "breath_of_the_nautilus");
    }
    
    public enum Category
    {
        BENEFICIAL((TextColor)NamedTextColor.BLUE), 
        HARMFUL((TextColor)NamedTextColor.RED), 
        NEUTRAL((TextColor)NamedTextColor.BLUE);
        
        private final TextColor color;
        
        private Category(final TextColor color) {
            this.color = color;
        }
        
        @NotNull
        public TextColor getColor() {
            return this.color;
        }
    }
}
