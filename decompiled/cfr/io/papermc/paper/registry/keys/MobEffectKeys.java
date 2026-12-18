/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.keys;

import io.papermc.paper.annotation.GeneratedClass;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import net.kyori.adventure.key.Key;
import org.bukkit.potion.PotionEffectType;
import org.jspecify.annotations.NullMarked;

@NullMarked
@GeneratedClass
public final class MobEffectKeys {
    public static final TypedKey<PotionEffectType> ABSORPTION = MobEffectKeys.create(Key.key("absorption"));
    public static final TypedKey<PotionEffectType> BAD_OMEN = MobEffectKeys.create(Key.key("bad_omen"));
    public static final TypedKey<PotionEffectType> BLINDNESS = MobEffectKeys.create(Key.key("blindness"));
    public static final TypedKey<PotionEffectType> BREATH_OF_THE_NAUTILUS = MobEffectKeys.create(Key.key("breath_of_the_nautilus"));
    public static final TypedKey<PotionEffectType> CONDUIT_POWER = MobEffectKeys.create(Key.key("conduit_power"));
    public static final TypedKey<PotionEffectType> DARKNESS = MobEffectKeys.create(Key.key("darkness"));
    public static final TypedKey<PotionEffectType> DOLPHINS_GRACE = MobEffectKeys.create(Key.key("dolphins_grace"));
    public static final TypedKey<PotionEffectType> FIRE_RESISTANCE = MobEffectKeys.create(Key.key("fire_resistance"));
    public static final TypedKey<PotionEffectType> GLOWING = MobEffectKeys.create(Key.key("glowing"));
    public static final TypedKey<PotionEffectType> HASTE = MobEffectKeys.create(Key.key("haste"));
    public static final TypedKey<PotionEffectType> HEALTH_BOOST = MobEffectKeys.create(Key.key("health_boost"));
    public static final TypedKey<PotionEffectType> HERO_OF_THE_VILLAGE = MobEffectKeys.create(Key.key("hero_of_the_village"));
    public static final TypedKey<PotionEffectType> HUNGER = MobEffectKeys.create(Key.key("hunger"));
    public static final TypedKey<PotionEffectType> INFESTED = MobEffectKeys.create(Key.key("infested"));
    public static final TypedKey<PotionEffectType> INSTANT_DAMAGE = MobEffectKeys.create(Key.key("instant_damage"));
    public static final TypedKey<PotionEffectType> INSTANT_HEALTH = MobEffectKeys.create(Key.key("instant_health"));
    public static final TypedKey<PotionEffectType> INVISIBILITY = MobEffectKeys.create(Key.key("invisibility"));
    public static final TypedKey<PotionEffectType> JUMP_BOOST = MobEffectKeys.create(Key.key("jump_boost"));
    public static final TypedKey<PotionEffectType> LEVITATION = MobEffectKeys.create(Key.key("levitation"));
    public static final TypedKey<PotionEffectType> LUCK = MobEffectKeys.create(Key.key("luck"));
    public static final TypedKey<PotionEffectType> MINING_FATIGUE = MobEffectKeys.create(Key.key("mining_fatigue"));
    public static final TypedKey<PotionEffectType> NAUSEA = MobEffectKeys.create(Key.key("nausea"));
    public static final TypedKey<PotionEffectType> NIGHT_VISION = MobEffectKeys.create(Key.key("night_vision"));
    public static final TypedKey<PotionEffectType> OOZING = MobEffectKeys.create(Key.key("oozing"));
    public static final TypedKey<PotionEffectType> POISON = MobEffectKeys.create(Key.key("poison"));
    public static final TypedKey<PotionEffectType> RAID_OMEN = MobEffectKeys.create(Key.key("raid_omen"));
    public static final TypedKey<PotionEffectType> REGENERATION = MobEffectKeys.create(Key.key("regeneration"));
    public static final TypedKey<PotionEffectType> RESISTANCE = MobEffectKeys.create(Key.key("resistance"));
    public static final TypedKey<PotionEffectType> SATURATION = MobEffectKeys.create(Key.key("saturation"));
    public static final TypedKey<PotionEffectType> SLOW_FALLING = MobEffectKeys.create(Key.key("slow_falling"));
    public static final TypedKey<PotionEffectType> SLOWNESS = MobEffectKeys.create(Key.key("slowness"));
    public static final TypedKey<PotionEffectType> SPEED = MobEffectKeys.create(Key.key("speed"));
    public static final TypedKey<PotionEffectType> STRENGTH = MobEffectKeys.create(Key.key("strength"));
    public static final TypedKey<PotionEffectType> TRIAL_OMEN = MobEffectKeys.create(Key.key("trial_omen"));
    public static final TypedKey<PotionEffectType> UNLUCK = MobEffectKeys.create(Key.key("unluck"));
    public static final TypedKey<PotionEffectType> WATER_BREATHING = MobEffectKeys.create(Key.key("water_breathing"));
    public static final TypedKey<PotionEffectType> WEAKNESS = MobEffectKeys.create(Key.key("weakness"));
    public static final TypedKey<PotionEffectType> WEAVING = MobEffectKeys.create(Key.key("weaving"));
    public static final TypedKey<PotionEffectType> WIND_CHARGED = MobEffectKeys.create(Key.key("wind_charged"));
    public static final TypedKey<PotionEffectType> WITHER = MobEffectKeys.create(Key.key("wither"));
    private static transient /* synthetic */ String HmBsJtvOVI = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private MobEffectKeys() {
    }

    private static TypedKey<PotionEffectType> create(Key key) {
        return TypedKey.create(RegistryKey.MOB_EFFECT, key);
    }
}

