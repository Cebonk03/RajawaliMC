// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.keys.tags;

import io.papermc.paper.registry.RegistryKey;
import net.kyori.adventure.key.Key;
import org.bukkit.damage.DamageType;
import io.papermc.paper.registry.tag.TagKey;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;

@NullMarked
@GeneratedClass
public final class DamageTypeTagKeys
{
    public static final TagKey<DamageType> ALWAYS_HURTS_ENDER_DRAGONS;
    public static final TagKey<DamageType> ALWAYS_KILLS_ARMOR_STANDS;
    public static final TagKey<DamageType> ALWAYS_MOST_SIGNIFICANT_FALL;
    public static final TagKey<DamageType> ALWAYS_TRIGGERS_SILVERFISH;
    public static final TagKey<DamageType> AVOIDS_GUARDIAN_THORNS;
    public static final TagKey<DamageType> BURN_FROM_STEPPING;
    public static final TagKey<DamageType> BURNS_ARMOR_STANDS;
    public static final TagKey<DamageType> BYPASSES_ARMOR;
    public static final TagKey<DamageType> BYPASSES_EFFECTS;
    public static final TagKey<DamageType> BYPASSES_ENCHANTMENTS;
    public static final TagKey<DamageType> BYPASSES_INVULNERABILITY;
    public static final TagKey<DamageType> BYPASSES_RESISTANCE;
    public static final TagKey<DamageType> BYPASSES_SHIELD;
    public static final TagKey<DamageType> BYPASSES_WOLF_ARMOR;
    public static final TagKey<DamageType> CAN_BREAK_ARMOR_STAND;
    public static final TagKey<DamageType> DAMAGES_HELMET;
    public static final TagKey<DamageType> IGNITES_ARMOR_STANDS;
    public static final TagKey<DamageType> IS_DROWNING;
    public static final TagKey<DamageType> IS_EXPLOSION;
    public static final TagKey<DamageType> IS_FALL;
    public static final TagKey<DamageType> IS_FIRE;
    public static final TagKey<DamageType> IS_FREEZING;
    public static final TagKey<DamageType> IS_LIGHTNING;
    public static final TagKey<DamageType> IS_PLAYER_ATTACK;
    public static final TagKey<DamageType> IS_PROJECTILE;
    public static final TagKey<DamageType> MACE_SMASH;
    public static final TagKey<DamageType> NO_ANGER;
    public static final TagKey<DamageType> NO_IMPACT;
    public static final TagKey<DamageType> NO_KNOCKBACK;
    public static final TagKey<DamageType> PANIC_CAUSES;
    public static final TagKey<DamageType> PANIC_ENVIRONMENTAL_CAUSES;
    public static final TagKey<DamageType> WITCH_RESISTANT_TO;
    public static final TagKey<DamageType> WITHER_IMMUNE_TO;
    
    private DamageTypeTagKeys() {
    }
    
    public static TagKey<DamageType> create(final Key key) {
        return TagKey.create(RegistryKey.DAMAGE_TYPE, key);
    }
    
    static {
        ALWAYS_HURTS_ENDER_DRAGONS = create(Key.key("always_hurts_ender_dragons"));
        ALWAYS_KILLS_ARMOR_STANDS = create(Key.key("always_kills_armor_stands"));
        ALWAYS_MOST_SIGNIFICANT_FALL = create(Key.key("always_most_significant_fall"));
        ALWAYS_TRIGGERS_SILVERFISH = create(Key.key("always_triggers_silverfish"));
        AVOIDS_GUARDIAN_THORNS = create(Key.key("avoids_guardian_thorns"));
        BURN_FROM_STEPPING = create(Key.key("burn_from_stepping"));
        BURNS_ARMOR_STANDS = create(Key.key("burns_armor_stands"));
        BYPASSES_ARMOR = create(Key.key("bypasses_armor"));
        BYPASSES_EFFECTS = create(Key.key("bypasses_effects"));
        BYPASSES_ENCHANTMENTS = create(Key.key("bypasses_enchantments"));
        BYPASSES_INVULNERABILITY = create(Key.key("bypasses_invulnerability"));
        BYPASSES_RESISTANCE = create(Key.key("bypasses_resistance"));
        BYPASSES_SHIELD = create(Key.key("bypasses_shield"));
        BYPASSES_WOLF_ARMOR = create(Key.key("bypasses_wolf_armor"));
        CAN_BREAK_ARMOR_STAND = create(Key.key("can_break_armor_stand"));
        DAMAGES_HELMET = create(Key.key("damages_helmet"));
        IGNITES_ARMOR_STANDS = create(Key.key("ignites_armor_stands"));
        IS_DROWNING = create(Key.key("is_drowning"));
        IS_EXPLOSION = create(Key.key("is_explosion"));
        IS_FALL = create(Key.key("is_fall"));
        IS_FIRE = create(Key.key("is_fire"));
        IS_FREEZING = create(Key.key("is_freezing"));
        IS_LIGHTNING = create(Key.key("is_lightning"));
        IS_PLAYER_ATTACK = create(Key.key("is_player_attack"));
        IS_PROJECTILE = create(Key.key("is_projectile"));
        MACE_SMASH = create(Key.key("mace_smash"));
        NO_ANGER = create(Key.key("no_anger"));
        NO_IMPACT = create(Key.key("no_impact"));
        NO_KNOCKBACK = create(Key.key("no_knockback"));
        PANIC_CAUSES = create(Key.key("panic_causes"));
        PANIC_ENVIRONMENTAL_CAUSES = create(Key.key("panic_environmental_causes"));
        WITCH_RESISTANT_TO = create(Key.key("witch_resistant_to"));
        WITHER_IMMUNE_TO = create(Key.key("wither_immune_to"));
    }
}
