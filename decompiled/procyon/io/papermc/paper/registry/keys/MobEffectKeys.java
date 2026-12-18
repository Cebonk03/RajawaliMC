// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.keys;

import io.papermc.paper.registry.RegistryKey;
import net.kyori.adventure.key.Key;
import org.bukkit.potion.PotionEffectType;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;

@NullMarked
@GeneratedClass
public final class MobEffectKeys
{
    public static final TypedKey<PotionEffectType> ABSORPTION;
    public static final TypedKey<PotionEffectType> BAD_OMEN;
    public static final TypedKey<PotionEffectType> BLINDNESS;
    public static final TypedKey<PotionEffectType> BREATH_OF_THE_NAUTILUS;
    public static final TypedKey<PotionEffectType> CONDUIT_POWER;
    public static final TypedKey<PotionEffectType> DARKNESS;
    public static final TypedKey<PotionEffectType> DOLPHINS_GRACE;
    public static final TypedKey<PotionEffectType> FIRE_RESISTANCE;
    public static final TypedKey<PotionEffectType> GLOWING;
    public static final TypedKey<PotionEffectType> HASTE;
    public static final TypedKey<PotionEffectType> HEALTH_BOOST;
    public static final TypedKey<PotionEffectType> HERO_OF_THE_VILLAGE;
    public static final TypedKey<PotionEffectType> HUNGER;
    public static final TypedKey<PotionEffectType> INFESTED;
    public static final TypedKey<PotionEffectType> INSTANT_DAMAGE;
    public static final TypedKey<PotionEffectType> INSTANT_HEALTH;
    public static final TypedKey<PotionEffectType> INVISIBILITY;
    public static final TypedKey<PotionEffectType> JUMP_BOOST;
    public static final TypedKey<PotionEffectType> LEVITATION;
    public static final TypedKey<PotionEffectType> LUCK;
    public static final TypedKey<PotionEffectType> MINING_FATIGUE;
    public static final TypedKey<PotionEffectType> NAUSEA;
    public static final TypedKey<PotionEffectType> NIGHT_VISION;
    public static final TypedKey<PotionEffectType> OOZING;
    public static final TypedKey<PotionEffectType> POISON;
    public static final TypedKey<PotionEffectType> RAID_OMEN;
    public static final TypedKey<PotionEffectType> REGENERATION;
    public static final TypedKey<PotionEffectType> RESISTANCE;
    public static final TypedKey<PotionEffectType> SATURATION;
    public static final TypedKey<PotionEffectType> SLOW_FALLING;
    public static final TypedKey<PotionEffectType> SLOWNESS;
    public static final TypedKey<PotionEffectType> SPEED;
    public static final TypedKey<PotionEffectType> STRENGTH;
    public static final TypedKey<PotionEffectType> TRIAL_OMEN;
    public static final TypedKey<PotionEffectType> UNLUCK;
    public static final TypedKey<PotionEffectType> WATER_BREATHING;
    public static final TypedKey<PotionEffectType> WEAKNESS;
    public static final TypedKey<PotionEffectType> WEAVING;
    public static final TypedKey<PotionEffectType> WIND_CHARGED;
    public static final TypedKey<PotionEffectType> WITHER;
    
    private MobEffectKeys() {
    }
    
    private static TypedKey<PotionEffectType> create(final Key key) {
        return TypedKey.create(RegistryKey.MOB_EFFECT, key);
    }
    
    static {
        ABSORPTION = create(Key.key("absorption"));
        BAD_OMEN = create(Key.key("bad_omen"));
        BLINDNESS = create(Key.key("blindness"));
        BREATH_OF_THE_NAUTILUS = create(Key.key("breath_of_the_nautilus"));
        CONDUIT_POWER = create(Key.key("conduit_power"));
        DARKNESS = create(Key.key("darkness"));
        DOLPHINS_GRACE = create(Key.key("dolphins_grace"));
        FIRE_RESISTANCE = create(Key.key("fire_resistance"));
        GLOWING = create(Key.key("glowing"));
        HASTE = create(Key.key("haste"));
        HEALTH_BOOST = create(Key.key("health_boost"));
        HERO_OF_THE_VILLAGE = create(Key.key("hero_of_the_village"));
        HUNGER = create(Key.key("hunger"));
        INFESTED = create(Key.key("infested"));
        INSTANT_DAMAGE = create(Key.key("instant_damage"));
        INSTANT_HEALTH = create(Key.key("instant_health"));
        INVISIBILITY = create(Key.key("invisibility"));
        JUMP_BOOST = create(Key.key("jump_boost"));
        LEVITATION = create(Key.key("levitation"));
        LUCK = create(Key.key("luck"));
        MINING_FATIGUE = create(Key.key("mining_fatigue"));
        NAUSEA = create(Key.key("nausea"));
        NIGHT_VISION = create(Key.key("night_vision"));
        OOZING = create(Key.key("oozing"));
        POISON = create(Key.key("poison"));
        RAID_OMEN = create(Key.key("raid_omen"));
        REGENERATION = create(Key.key("regeneration"));
        RESISTANCE = create(Key.key("resistance"));
        SATURATION = create(Key.key("saturation"));
        SLOW_FALLING = create(Key.key("slow_falling"));
        SLOWNESS = create(Key.key("slowness"));
        SPEED = create(Key.key("speed"));
        STRENGTH = create(Key.key("strength"));
        TRIAL_OMEN = create(Key.key("trial_omen"));
        UNLUCK = create(Key.key("unluck"));
        WATER_BREATHING = create(Key.key("water_breathing"));
        WEAKNESS = create(Key.key("weakness"));
        WEAVING = create(Key.key("weaving"));
        WIND_CHARGED = create(Key.key("wind_charged"));
        WITHER = create(Key.key("wither"));
    }
}
