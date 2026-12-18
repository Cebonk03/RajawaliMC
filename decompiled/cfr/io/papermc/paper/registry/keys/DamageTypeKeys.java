/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.keys;

import io.papermc.paper.annotation.GeneratedClass;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import net.kyori.adventure.key.Key;
import org.bukkit.damage.DamageType;
import org.jspecify.annotations.NullMarked;

@NullMarked
@GeneratedClass
public final class DamageTypeKeys {
    public static final TypedKey<DamageType> ARROW = DamageTypeKeys.create(Key.key("arrow"));
    public static final TypedKey<DamageType> BAD_RESPAWN_POINT = DamageTypeKeys.create(Key.key("bad_respawn_point"));
    public static final TypedKey<DamageType> CACTUS = DamageTypeKeys.create(Key.key("cactus"));
    public static final TypedKey<DamageType> CAMPFIRE = DamageTypeKeys.create(Key.key("campfire"));
    public static final TypedKey<DamageType> CRAMMING = DamageTypeKeys.create(Key.key("cramming"));
    public static final TypedKey<DamageType> DRAGON_BREATH = DamageTypeKeys.create(Key.key("dragon_breath"));
    public static final TypedKey<DamageType> DROWN = DamageTypeKeys.create(Key.key("drown"));
    public static final TypedKey<DamageType> DRY_OUT = DamageTypeKeys.create(Key.key("dry_out"));
    public static final TypedKey<DamageType> ENDER_PEARL = DamageTypeKeys.create(Key.key("ender_pearl"));
    public static final TypedKey<DamageType> EXPLOSION = DamageTypeKeys.create(Key.key("explosion"));
    public static final TypedKey<DamageType> FALL = DamageTypeKeys.create(Key.key("fall"));
    public static final TypedKey<DamageType> FALLING_ANVIL = DamageTypeKeys.create(Key.key("falling_anvil"));
    public static final TypedKey<DamageType> FALLING_BLOCK = DamageTypeKeys.create(Key.key("falling_block"));
    public static final TypedKey<DamageType> FALLING_STALACTITE = DamageTypeKeys.create(Key.key("falling_stalactite"));
    public static final TypedKey<DamageType> FIREBALL = DamageTypeKeys.create(Key.key("fireball"));
    public static final TypedKey<DamageType> FIREWORKS = DamageTypeKeys.create(Key.key("fireworks"));
    public static final TypedKey<DamageType> FLY_INTO_WALL = DamageTypeKeys.create(Key.key("fly_into_wall"));
    public static final TypedKey<DamageType> FREEZE = DamageTypeKeys.create(Key.key("freeze"));
    public static final TypedKey<DamageType> GENERIC = DamageTypeKeys.create(Key.key("generic"));
    public static final TypedKey<DamageType> GENERIC_KILL = DamageTypeKeys.create(Key.key("generic_kill"));
    public static final TypedKey<DamageType> HOT_FLOOR = DamageTypeKeys.create(Key.key("hot_floor"));
    public static final TypedKey<DamageType> IN_FIRE = DamageTypeKeys.create(Key.key("in_fire"));
    public static final TypedKey<DamageType> IN_WALL = DamageTypeKeys.create(Key.key("in_wall"));
    public static final TypedKey<DamageType> INDIRECT_MAGIC = DamageTypeKeys.create(Key.key("indirect_magic"));
    public static final TypedKey<DamageType> LAVA = DamageTypeKeys.create(Key.key("lava"));
    public static final TypedKey<DamageType> LIGHTNING_BOLT = DamageTypeKeys.create(Key.key("lightning_bolt"));
    public static final TypedKey<DamageType> MACE_SMASH = DamageTypeKeys.create(Key.key("mace_smash"));
    public static final TypedKey<DamageType> MAGIC = DamageTypeKeys.create(Key.key("magic"));
    public static final TypedKey<DamageType> MOB_ATTACK = DamageTypeKeys.create(Key.key("mob_attack"));
    public static final TypedKey<DamageType> MOB_ATTACK_NO_AGGRO = DamageTypeKeys.create(Key.key("mob_attack_no_aggro"));
    public static final TypedKey<DamageType> MOB_PROJECTILE = DamageTypeKeys.create(Key.key("mob_projectile"));
    public static final TypedKey<DamageType> ON_FIRE = DamageTypeKeys.create(Key.key("on_fire"));
    public static final TypedKey<DamageType> OUT_OF_WORLD = DamageTypeKeys.create(Key.key("out_of_world"));
    public static final TypedKey<DamageType> OUTSIDE_BORDER = DamageTypeKeys.create(Key.key("outside_border"));
    public static final TypedKey<DamageType> PLAYER_ATTACK = DamageTypeKeys.create(Key.key("player_attack"));
    public static final TypedKey<DamageType> PLAYER_EXPLOSION = DamageTypeKeys.create(Key.key("player_explosion"));
    public static final TypedKey<DamageType> SONIC_BOOM = DamageTypeKeys.create(Key.key("sonic_boom"));
    public static final TypedKey<DamageType> SPEAR = DamageTypeKeys.create(Key.key("spear"));
    public static final TypedKey<DamageType> SPIT = DamageTypeKeys.create(Key.key("spit"));
    public static final TypedKey<DamageType> STALAGMITE = DamageTypeKeys.create(Key.key("stalagmite"));
    public static final TypedKey<DamageType> STARVE = DamageTypeKeys.create(Key.key("starve"));
    public static final TypedKey<DamageType> STING = DamageTypeKeys.create(Key.key("sting"));
    public static final TypedKey<DamageType> SWEET_BERRY_BUSH = DamageTypeKeys.create(Key.key("sweet_berry_bush"));
    public static final TypedKey<DamageType> THORNS = DamageTypeKeys.create(Key.key("thorns"));
    public static final TypedKey<DamageType> THROWN = DamageTypeKeys.create(Key.key("thrown"));
    public static final TypedKey<DamageType> TRIDENT = DamageTypeKeys.create(Key.key("trident"));
    public static final TypedKey<DamageType> UNATTRIBUTED_FIREBALL = DamageTypeKeys.create(Key.key("unattributed_fireball"));
    public static final TypedKey<DamageType> WIND_CHARGE = DamageTypeKeys.create(Key.key("wind_charge"));
    public static final TypedKey<DamageType> WITHER = DamageTypeKeys.create(Key.key("wither"));
    public static final TypedKey<DamageType> WITHER_SKULL = DamageTypeKeys.create(Key.key("wither_skull"));
    private static transient /* synthetic */ String KOisBGKMAM = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private DamageTypeKeys() {
    }

    public static TypedKey<DamageType> create(Key key) {
        return TypedKey.create(RegistryKey.DAMAGE_TYPE, key);
    }
}

