// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.keys;

import io.papermc.paper.registry.RegistryKey;
import net.kyori.adventure.key.Key;
import org.bukkit.enchantments.Enchantment;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;

@NullMarked
@GeneratedClass
public final class EnchantmentKeys
{
    public static final TypedKey<Enchantment> AQUA_AFFINITY;
    public static final TypedKey<Enchantment> BANE_OF_ARTHROPODS;
    public static final TypedKey<Enchantment> BINDING_CURSE;
    public static final TypedKey<Enchantment> BLAST_PROTECTION;
    public static final TypedKey<Enchantment> BREACH;
    public static final TypedKey<Enchantment> CHANNELING;
    public static final TypedKey<Enchantment> DENSITY;
    public static final TypedKey<Enchantment> DEPTH_STRIDER;
    public static final TypedKey<Enchantment> EFFICIENCY;
    public static final TypedKey<Enchantment> FEATHER_FALLING;
    public static final TypedKey<Enchantment> FIRE_ASPECT;
    public static final TypedKey<Enchantment> FIRE_PROTECTION;
    public static final TypedKey<Enchantment> FLAME;
    public static final TypedKey<Enchantment> FORTUNE;
    public static final TypedKey<Enchantment> FROST_WALKER;
    public static final TypedKey<Enchantment> IMPALING;
    public static final TypedKey<Enchantment> INFINITY;
    public static final TypedKey<Enchantment> KNOCKBACK;
    public static final TypedKey<Enchantment> LOOTING;
    public static final TypedKey<Enchantment> LOYALTY;
    public static final TypedKey<Enchantment> LUCK_OF_THE_SEA;
    public static final TypedKey<Enchantment> LUNGE;
    public static final TypedKey<Enchantment> LURE;
    public static final TypedKey<Enchantment> MENDING;
    public static final TypedKey<Enchantment> MULTISHOT;
    public static final TypedKey<Enchantment> PIERCING;
    public static final TypedKey<Enchantment> POWER;
    public static final TypedKey<Enchantment> PROJECTILE_PROTECTION;
    public static final TypedKey<Enchantment> PROTECTION;
    public static final TypedKey<Enchantment> PUNCH;
    public static final TypedKey<Enchantment> QUICK_CHARGE;
    public static final TypedKey<Enchantment> RESPIRATION;
    public static final TypedKey<Enchantment> RIPTIDE;
    public static final TypedKey<Enchantment> SHARPNESS;
    public static final TypedKey<Enchantment> SILK_TOUCH;
    public static final TypedKey<Enchantment> SMITE;
    public static final TypedKey<Enchantment> SOUL_SPEED;
    public static final TypedKey<Enchantment> SWEEPING_EDGE;
    public static final TypedKey<Enchantment> SWIFT_SNEAK;
    public static final TypedKey<Enchantment> THORNS;
    public static final TypedKey<Enchantment> UNBREAKING;
    public static final TypedKey<Enchantment> VANISHING_CURSE;
    public static final TypedKey<Enchantment> WIND_BURST;
    
    private EnchantmentKeys() {
    }
    
    public static TypedKey<Enchantment> create(final Key key) {
        return TypedKey.create(RegistryKey.ENCHANTMENT, key);
    }
    
    static {
        AQUA_AFFINITY = create(Key.key("aqua_affinity"));
        BANE_OF_ARTHROPODS = create(Key.key("bane_of_arthropods"));
        BINDING_CURSE = create(Key.key("binding_curse"));
        BLAST_PROTECTION = create(Key.key("blast_protection"));
        BREACH = create(Key.key("breach"));
        CHANNELING = create(Key.key("channeling"));
        DENSITY = create(Key.key("density"));
        DEPTH_STRIDER = create(Key.key("depth_strider"));
        EFFICIENCY = create(Key.key("efficiency"));
        FEATHER_FALLING = create(Key.key("feather_falling"));
        FIRE_ASPECT = create(Key.key("fire_aspect"));
        FIRE_PROTECTION = create(Key.key("fire_protection"));
        FLAME = create(Key.key("flame"));
        FORTUNE = create(Key.key("fortune"));
        FROST_WALKER = create(Key.key("frost_walker"));
        IMPALING = create(Key.key("impaling"));
        INFINITY = create(Key.key("infinity"));
        KNOCKBACK = create(Key.key("knockback"));
        LOOTING = create(Key.key("looting"));
        LOYALTY = create(Key.key("loyalty"));
        LUCK_OF_THE_SEA = create(Key.key("luck_of_the_sea"));
        LUNGE = create(Key.key("lunge"));
        LURE = create(Key.key("lure"));
        MENDING = create(Key.key("mending"));
        MULTISHOT = create(Key.key("multishot"));
        PIERCING = create(Key.key("piercing"));
        POWER = create(Key.key("power"));
        PROJECTILE_PROTECTION = create(Key.key("projectile_protection"));
        PROTECTION = create(Key.key("protection"));
        PUNCH = create(Key.key("punch"));
        QUICK_CHARGE = create(Key.key("quick_charge"));
        RESPIRATION = create(Key.key("respiration"));
        RIPTIDE = create(Key.key("riptide"));
        SHARPNESS = create(Key.key("sharpness"));
        SILK_TOUCH = create(Key.key("silk_touch"));
        SMITE = create(Key.key("smite"));
        SOUL_SPEED = create(Key.key("soul_speed"));
        SWEEPING_EDGE = create(Key.key("sweeping_edge"));
        SWIFT_SNEAK = create(Key.key("swift_sneak"));
        THORNS = create(Key.key("thorns"));
        UNBREAKING = create(Key.key("unbreaking"));
        VANISHING_CURSE = create(Key.key("vanishing_curse"));
        WIND_BURST = create(Key.key("wind_burst"));
    }
}
