/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.tag;

import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.Tag;
import org.bukkit.damage.DamageType;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

@ApiStatus.Experimental
public final class DamageTypeTags {
    public static final Tag<DamageType> ALWAYS_HURTS_ENDER_DRAGONS = DamageTypeTags.getTag("always_hurts_ender_dragons");
    public static final Tag<DamageType> ALWAYS_KILLS_ARMOR_STANDS = DamageTypeTags.getTag("always_kills_armor_stands");
    public static final Tag<DamageType> ALWAYS_MOST_SIGNIFICANT_FALL = DamageTypeTags.getTag("always_most_significant_fall");
    public static final Tag<DamageType> ALWAYS_TRIGGERS_SILVERFISH = DamageTypeTags.getTag("always_triggers_silverfish");
    public static final Tag<DamageType> AVOIDS_GUARDIAN_THORNS = DamageTypeTags.getTag("avoids_guardian_thorns");
    public static final Tag<DamageType> BURN_FROM_STEPPING = DamageTypeTags.getTag("burn_from_stepping");
    public static final Tag<DamageType> BURNS_ARMOR_STANDS = DamageTypeTags.getTag("burns_armor_stands");
    public static final Tag<DamageType> BYPASSES_ARMOR = DamageTypeTags.getTag("bypasses_armor");
    public static final Tag<DamageType> BYPASSES_EFFECTS = DamageTypeTags.getTag("bypasses_effects");
    public static final Tag<DamageType> BYPASSES_ENCHANTMENTS = DamageTypeTags.getTag("bypasses_enchantments");
    public static final Tag<DamageType> BYPASSES_INVULNERABILITY = DamageTypeTags.getTag("bypasses_invulnerability");
    public static final Tag<DamageType> BYPASSES_RESISTANCE = DamageTypeTags.getTag("bypasses_resistance");
    public static final Tag<DamageType> BYPASSES_SHIELD = DamageTypeTags.getTag("bypasses_shield");
    public static final Tag<DamageType> BYPASSES_WOLF_ARMOR = DamageTypeTags.getTag("bypasses_wolf_armor");
    public static final Tag<DamageType> CAN_BREAK_ARMOR_STAND = DamageTypeTags.getTag("can_break_armor_stand");
    public static final Tag<DamageType> DAMAGES_HELMET = DamageTypeTags.getTag("damages_helmet");
    public static final Tag<DamageType> IGNITES_ARMOR_STANDS = DamageTypeTags.getTag("ignites_armor_stands");
    public static final Tag<DamageType> IS_DROWNING = DamageTypeTags.getTag("is_drowning");
    public static final Tag<DamageType> IS_EXPLOSION = DamageTypeTags.getTag("is_explosion");
    public static final Tag<DamageType> IS_FALL = DamageTypeTags.getTag("is_fall");
    public static final Tag<DamageType> IS_FIRE = DamageTypeTags.getTag("is_fire");
    public static final Tag<DamageType> IS_FREEZING = DamageTypeTags.getTag("is_freezing");
    public static final Tag<DamageType> IS_LIGHTNING = DamageTypeTags.getTag("is_lightning");
    public static final Tag<DamageType> IS_PLAYER_ATTACK = DamageTypeTags.getTag("is_player_attack");
    public static final Tag<DamageType> IS_PROJECTILE = DamageTypeTags.getTag("is_projectile");
    public static final Tag<DamageType> MACE_SMASH = DamageTypeTags.getTag("mace_smash");
    public static final Tag<DamageType> NO_ANGER = DamageTypeTags.getTag("no_anger");
    public static final Tag<DamageType> NO_IMPACT = DamageTypeTags.getTag("no_impact");
    public static final Tag<DamageType> NO_KNOCKBACK = DamageTypeTags.getTag("no_knockback");
    public static final Tag<DamageType> PANIC_CAUSES = DamageTypeTags.getTag("panic_causes");
    public static final Tag<DamageType> PANIC_ENVIRONMENTAL_CAUSES = DamageTypeTags.getTag("panic_environmental_causes");
    public static final Tag<DamageType> WITCH_RESISTANT_TO = DamageTypeTags.getTag("witch_resistant_to");
    public static final Tag<DamageType> WITHER_IMMUNE_TO = DamageTypeTags.getTag("wither_immune_to");
    @Deprecated(since="1.21.4", forRemoval=true)
    public static final Tag<DamageType> IS_MACE_SMASH = MACE_SMASH;
    @ApiStatus.Internal
    public static final String REGISTRY_DAMAGE_TYPES = "damage_types";
    private static transient /* synthetic */ String EMSSXLspPg = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Nullable
    private static Tag<DamageType> getTag(String key) {
        return Bukkit.getTag(REGISTRY_DAMAGE_TYPES, NamespacedKey.minecraft(key), DamageType.class);
    }

    private DamageTypeTags() {
    }
}

