/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.keys.tags;

import io.papermc.paper.annotation.GeneratedClass;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.tag.TagKey;
import net.kyori.adventure.key.Key;
import org.bukkit.damage.DamageType;
import org.jspecify.annotations.NullMarked;

@NullMarked
@GeneratedClass
public final class DamageTypeTagKeys {
    public static final TagKey<DamageType> ALWAYS_HURTS_ENDER_DRAGONS = DamageTypeTagKeys.create(Key.key("always_hurts_ender_dragons"));
    public static final TagKey<DamageType> ALWAYS_KILLS_ARMOR_STANDS = DamageTypeTagKeys.create(Key.key("always_kills_armor_stands"));
    public static final TagKey<DamageType> ALWAYS_MOST_SIGNIFICANT_FALL = DamageTypeTagKeys.create(Key.key("always_most_significant_fall"));
    public static final TagKey<DamageType> ALWAYS_TRIGGERS_SILVERFISH = DamageTypeTagKeys.create(Key.key("always_triggers_silverfish"));
    public static final TagKey<DamageType> AVOIDS_GUARDIAN_THORNS = DamageTypeTagKeys.create(Key.key("avoids_guardian_thorns"));
    public static final TagKey<DamageType> BURN_FROM_STEPPING = DamageTypeTagKeys.create(Key.key("burn_from_stepping"));
    public static final TagKey<DamageType> BURNS_ARMOR_STANDS = DamageTypeTagKeys.create(Key.key("burns_armor_stands"));
    public static final TagKey<DamageType> BYPASSES_ARMOR = DamageTypeTagKeys.create(Key.key("bypasses_armor"));
    public static final TagKey<DamageType> BYPASSES_EFFECTS = DamageTypeTagKeys.create(Key.key("bypasses_effects"));
    public static final TagKey<DamageType> BYPASSES_ENCHANTMENTS = DamageTypeTagKeys.create(Key.key("bypasses_enchantments"));
    public static final TagKey<DamageType> BYPASSES_INVULNERABILITY = DamageTypeTagKeys.create(Key.key("bypasses_invulnerability"));
    public static final TagKey<DamageType> BYPASSES_RESISTANCE = DamageTypeTagKeys.create(Key.key("bypasses_resistance"));
    public static final TagKey<DamageType> BYPASSES_SHIELD = DamageTypeTagKeys.create(Key.key("bypasses_shield"));
    public static final TagKey<DamageType> BYPASSES_WOLF_ARMOR = DamageTypeTagKeys.create(Key.key("bypasses_wolf_armor"));
    public static final TagKey<DamageType> CAN_BREAK_ARMOR_STAND = DamageTypeTagKeys.create(Key.key("can_break_armor_stand"));
    public static final TagKey<DamageType> DAMAGES_HELMET = DamageTypeTagKeys.create(Key.key("damages_helmet"));
    public static final TagKey<DamageType> IGNITES_ARMOR_STANDS = DamageTypeTagKeys.create(Key.key("ignites_armor_stands"));
    public static final TagKey<DamageType> IS_DROWNING = DamageTypeTagKeys.create(Key.key("is_drowning"));
    public static final TagKey<DamageType> IS_EXPLOSION = DamageTypeTagKeys.create(Key.key("is_explosion"));
    public static final TagKey<DamageType> IS_FALL = DamageTypeTagKeys.create(Key.key("is_fall"));
    public static final TagKey<DamageType> IS_FIRE = DamageTypeTagKeys.create(Key.key("is_fire"));
    public static final TagKey<DamageType> IS_FREEZING = DamageTypeTagKeys.create(Key.key("is_freezing"));
    public static final TagKey<DamageType> IS_LIGHTNING = DamageTypeTagKeys.create(Key.key("is_lightning"));
    public static final TagKey<DamageType> IS_PLAYER_ATTACK = DamageTypeTagKeys.create(Key.key("is_player_attack"));
    public static final TagKey<DamageType> IS_PROJECTILE = DamageTypeTagKeys.create(Key.key("is_projectile"));
    public static final TagKey<DamageType> MACE_SMASH = DamageTypeTagKeys.create(Key.key("mace_smash"));
    public static final TagKey<DamageType> NO_ANGER = DamageTypeTagKeys.create(Key.key("no_anger"));
    public static final TagKey<DamageType> NO_IMPACT = DamageTypeTagKeys.create(Key.key("no_impact"));
    public static final TagKey<DamageType> NO_KNOCKBACK = DamageTypeTagKeys.create(Key.key("no_knockback"));
    public static final TagKey<DamageType> PANIC_CAUSES = DamageTypeTagKeys.create(Key.key("panic_causes"));
    public static final TagKey<DamageType> PANIC_ENVIRONMENTAL_CAUSES = DamageTypeTagKeys.create(Key.key("panic_environmental_causes"));
    public static final TagKey<DamageType> WITCH_RESISTANT_TO = DamageTypeTagKeys.create(Key.key("witch_resistant_to"));
    public static final TagKey<DamageType> WITHER_IMMUNE_TO = DamageTypeTagKeys.create(Key.key("wither_immune_to"));
    private static transient /* synthetic */ String kfTiZqHYwn = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private DamageTypeTagKeys() {
    }

    public static TagKey<DamageType> create(Key key) {
        return TagKey.create(RegistryKey.DAMAGE_TYPE, key);
    }
}

