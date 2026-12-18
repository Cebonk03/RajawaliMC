/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.keys;

import io.papermc.paper.annotation.GeneratedClass;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import net.kyori.adventure.key.Key;
import org.bukkit.enchantments.Enchantment;
import org.jspecify.annotations.NullMarked;

@NullMarked
@GeneratedClass
public final class EnchantmentKeys {
    public static final TypedKey<Enchantment> AQUA_AFFINITY = EnchantmentKeys.create(Key.key("aqua_affinity"));
    public static final TypedKey<Enchantment> BANE_OF_ARTHROPODS = EnchantmentKeys.create(Key.key("bane_of_arthropods"));
    public static final TypedKey<Enchantment> BINDING_CURSE = EnchantmentKeys.create(Key.key("binding_curse"));
    public static final TypedKey<Enchantment> BLAST_PROTECTION = EnchantmentKeys.create(Key.key("blast_protection"));
    public static final TypedKey<Enchantment> BREACH = EnchantmentKeys.create(Key.key("breach"));
    public static final TypedKey<Enchantment> CHANNELING = EnchantmentKeys.create(Key.key("channeling"));
    public static final TypedKey<Enchantment> DENSITY = EnchantmentKeys.create(Key.key("density"));
    public static final TypedKey<Enchantment> DEPTH_STRIDER = EnchantmentKeys.create(Key.key("depth_strider"));
    public static final TypedKey<Enchantment> EFFICIENCY = EnchantmentKeys.create(Key.key("efficiency"));
    public static final TypedKey<Enchantment> FEATHER_FALLING = EnchantmentKeys.create(Key.key("feather_falling"));
    public static final TypedKey<Enchantment> FIRE_ASPECT = EnchantmentKeys.create(Key.key("fire_aspect"));
    public static final TypedKey<Enchantment> FIRE_PROTECTION = EnchantmentKeys.create(Key.key("fire_protection"));
    public static final TypedKey<Enchantment> FLAME = EnchantmentKeys.create(Key.key("flame"));
    public static final TypedKey<Enchantment> FORTUNE = EnchantmentKeys.create(Key.key("fortune"));
    public static final TypedKey<Enchantment> FROST_WALKER = EnchantmentKeys.create(Key.key("frost_walker"));
    public static final TypedKey<Enchantment> IMPALING = EnchantmentKeys.create(Key.key("impaling"));
    public static final TypedKey<Enchantment> INFINITY = EnchantmentKeys.create(Key.key("infinity"));
    public static final TypedKey<Enchantment> KNOCKBACK = EnchantmentKeys.create(Key.key("knockback"));
    public static final TypedKey<Enchantment> LOOTING = EnchantmentKeys.create(Key.key("looting"));
    public static final TypedKey<Enchantment> LOYALTY = EnchantmentKeys.create(Key.key("loyalty"));
    public static final TypedKey<Enchantment> LUCK_OF_THE_SEA = EnchantmentKeys.create(Key.key("luck_of_the_sea"));
    public static final TypedKey<Enchantment> LUNGE = EnchantmentKeys.create(Key.key("lunge"));
    public static final TypedKey<Enchantment> LURE = EnchantmentKeys.create(Key.key("lure"));
    public static final TypedKey<Enchantment> MENDING = EnchantmentKeys.create(Key.key("mending"));
    public static final TypedKey<Enchantment> MULTISHOT = EnchantmentKeys.create(Key.key("multishot"));
    public static final TypedKey<Enchantment> PIERCING = EnchantmentKeys.create(Key.key("piercing"));
    public static final TypedKey<Enchantment> POWER = EnchantmentKeys.create(Key.key("power"));
    public static final TypedKey<Enchantment> PROJECTILE_PROTECTION = EnchantmentKeys.create(Key.key("projectile_protection"));
    public static final TypedKey<Enchantment> PROTECTION = EnchantmentKeys.create(Key.key("protection"));
    public static final TypedKey<Enchantment> PUNCH = EnchantmentKeys.create(Key.key("punch"));
    public static final TypedKey<Enchantment> QUICK_CHARGE = EnchantmentKeys.create(Key.key("quick_charge"));
    public static final TypedKey<Enchantment> RESPIRATION = EnchantmentKeys.create(Key.key("respiration"));
    public static final TypedKey<Enchantment> RIPTIDE = EnchantmentKeys.create(Key.key("riptide"));
    public static final TypedKey<Enchantment> SHARPNESS = EnchantmentKeys.create(Key.key("sharpness"));
    public static final TypedKey<Enchantment> SILK_TOUCH = EnchantmentKeys.create(Key.key("silk_touch"));
    public static final TypedKey<Enchantment> SMITE = EnchantmentKeys.create(Key.key("smite"));
    public static final TypedKey<Enchantment> SOUL_SPEED = EnchantmentKeys.create(Key.key("soul_speed"));
    public static final TypedKey<Enchantment> SWEEPING_EDGE = EnchantmentKeys.create(Key.key("sweeping_edge"));
    public static final TypedKey<Enchantment> SWIFT_SNEAK = EnchantmentKeys.create(Key.key("swift_sneak"));
    public static final TypedKey<Enchantment> THORNS = EnchantmentKeys.create(Key.key("thorns"));
    public static final TypedKey<Enchantment> UNBREAKING = EnchantmentKeys.create(Key.key("unbreaking"));
    public static final TypedKey<Enchantment> VANISHING_CURSE = EnchantmentKeys.create(Key.key("vanishing_curse"));
    public static final TypedKey<Enchantment> WIND_BURST = EnchantmentKeys.create(Key.key("wind_burst"));
    private static transient /* synthetic */ String uCEchOCiwA = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private EnchantmentKeys() {
    }

    public static TypedKey<Enchantment> create(Key key) {
        return TypedKey.create(RegistryKey.ENCHANTMENT, key);
    }
}

