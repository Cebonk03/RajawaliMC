// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.tag;

import org.jetbrains.annotations.Nullable;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.damage.DamageType;
import org.bukkit.Tag;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Experimental
public final class DamageTypeTags
{
    public static final Tag<DamageType> ALWAYS_HURTS_ENDER_DRAGONS;
    public static final Tag<DamageType> ALWAYS_KILLS_ARMOR_STANDS;
    public static final Tag<DamageType> ALWAYS_MOST_SIGNIFICANT_FALL;
    public static final Tag<DamageType> ALWAYS_TRIGGERS_SILVERFISH;
    public static final Tag<DamageType> AVOIDS_GUARDIAN_THORNS;
    public static final Tag<DamageType> BURN_FROM_STEPPING;
    public static final Tag<DamageType> BURNS_ARMOR_STANDS;
    public static final Tag<DamageType> BYPASSES_ARMOR;
    public static final Tag<DamageType> BYPASSES_EFFECTS;
    public static final Tag<DamageType> BYPASSES_ENCHANTMENTS;
    public static final Tag<DamageType> BYPASSES_INVULNERABILITY;
    public static final Tag<DamageType> BYPASSES_RESISTANCE;
    public static final Tag<DamageType> BYPASSES_SHIELD;
    public static final Tag<DamageType> BYPASSES_WOLF_ARMOR;
    public static final Tag<DamageType> CAN_BREAK_ARMOR_STAND;
    public static final Tag<DamageType> DAMAGES_HELMET;
    public static final Tag<DamageType> IGNITES_ARMOR_STANDS;
    public static final Tag<DamageType> IS_DROWNING;
    public static final Tag<DamageType> IS_EXPLOSION;
    public static final Tag<DamageType> IS_FALL;
    public static final Tag<DamageType> IS_FIRE;
    public static final Tag<DamageType> IS_FREEZING;
    public static final Tag<DamageType> IS_LIGHTNING;
    public static final Tag<DamageType> IS_PLAYER_ATTACK;
    public static final Tag<DamageType> IS_PROJECTILE;
    public static final Tag<DamageType> MACE_SMASH;
    public static final Tag<DamageType> NO_ANGER;
    public static final Tag<DamageType> NO_IMPACT;
    public static final Tag<DamageType> NO_KNOCKBACK;
    public static final Tag<DamageType> PANIC_CAUSES;
    public static final Tag<DamageType> PANIC_ENVIRONMENTAL_CAUSES;
    public static final Tag<DamageType> WITCH_RESISTANT_TO;
    public static final Tag<DamageType> WITHER_IMMUNE_TO;
    @Deprecated(since = "1.21.4", forRemoval = true)
    public static final Tag<DamageType> IS_MACE_SMASH;
    @ApiStatus.Internal
    public static final String REGISTRY_DAMAGE_TYPES = "damage_types";
    
    @Nullable
    private static Tag<DamageType> getTag(final String key) {
        return Bukkit.getTag("damage_types", NamespacedKey.minecraft(key), DamageType.class);
    }
    
    private DamageTypeTags() {
    }
    
    static {
        ALWAYS_HURTS_ENDER_DRAGONS = getTag("always_hurts_ender_dragons");
        ALWAYS_KILLS_ARMOR_STANDS = getTag("always_kills_armor_stands");
        ALWAYS_MOST_SIGNIFICANT_FALL = getTag("always_most_significant_fall");
        ALWAYS_TRIGGERS_SILVERFISH = getTag("always_triggers_silverfish");
        AVOIDS_GUARDIAN_THORNS = getTag("avoids_guardian_thorns");
        BURN_FROM_STEPPING = getTag("burn_from_stepping");
        BURNS_ARMOR_STANDS = getTag("burns_armor_stands");
        BYPASSES_ARMOR = getTag("bypasses_armor");
        BYPASSES_EFFECTS = getTag("bypasses_effects");
        BYPASSES_ENCHANTMENTS = getTag("bypasses_enchantments");
        BYPASSES_INVULNERABILITY = getTag("bypasses_invulnerability");
        BYPASSES_RESISTANCE = getTag("bypasses_resistance");
        BYPASSES_SHIELD = getTag("bypasses_shield");
        BYPASSES_WOLF_ARMOR = getTag("bypasses_wolf_armor");
        CAN_BREAK_ARMOR_STAND = getTag("can_break_armor_stand");
        DAMAGES_HELMET = getTag("damages_helmet");
        IGNITES_ARMOR_STANDS = getTag("ignites_armor_stands");
        IS_DROWNING = getTag("is_drowning");
        IS_EXPLOSION = getTag("is_explosion");
        IS_FALL = getTag("is_fall");
        IS_FIRE = getTag("is_fire");
        IS_FREEZING = getTag("is_freezing");
        IS_LIGHTNING = getTag("is_lightning");
        IS_PLAYER_ATTACK = getTag("is_player_attack");
        IS_PROJECTILE = getTag("is_projectile");
        MACE_SMASH = getTag("mace_smash");
        NO_ANGER = getTag("no_anger");
        NO_IMPACT = getTag("no_impact");
        NO_KNOCKBACK = getTag("no_knockback");
        PANIC_CAUSES = getTag("panic_causes");
        PANIC_ENVIRONMENTAL_CAUSES = getTag("panic_environmental_causes");
        WITCH_RESISTANT_TO = getTag("witch_resistant_to");
        WITHER_IMMUNE_TO = getTag("wither_immune_to");
        IS_MACE_SMASH = DamageTypeTags.MACE_SMASH;
    }
}
