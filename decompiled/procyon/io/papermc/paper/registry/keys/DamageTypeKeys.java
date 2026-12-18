// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.keys;

import io.papermc.paper.registry.RegistryKey;
import net.kyori.adventure.key.Key;
import org.bukkit.damage.DamageType;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;

@NullMarked
@GeneratedClass
public final class DamageTypeKeys
{
    public static final TypedKey<DamageType> ARROW;
    public static final TypedKey<DamageType> BAD_RESPAWN_POINT;
    public static final TypedKey<DamageType> CACTUS;
    public static final TypedKey<DamageType> CAMPFIRE;
    public static final TypedKey<DamageType> CRAMMING;
    public static final TypedKey<DamageType> DRAGON_BREATH;
    public static final TypedKey<DamageType> DROWN;
    public static final TypedKey<DamageType> DRY_OUT;
    public static final TypedKey<DamageType> ENDER_PEARL;
    public static final TypedKey<DamageType> EXPLOSION;
    public static final TypedKey<DamageType> FALL;
    public static final TypedKey<DamageType> FALLING_ANVIL;
    public static final TypedKey<DamageType> FALLING_BLOCK;
    public static final TypedKey<DamageType> FALLING_STALACTITE;
    public static final TypedKey<DamageType> FIREBALL;
    public static final TypedKey<DamageType> FIREWORKS;
    public static final TypedKey<DamageType> FLY_INTO_WALL;
    public static final TypedKey<DamageType> FREEZE;
    public static final TypedKey<DamageType> GENERIC;
    public static final TypedKey<DamageType> GENERIC_KILL;
    public static final TypedKey<DamageType> HOT_FLOOR;
    public static final TypedKey<DamageType> IN_FIRE;
    public static final TypedKey<DamageType> IN_WALL;
    public static final TypedKey<DamageType> INDIRECT_MAGIC;
    public static final TypedKey<DamageType> LAVA;
    public static final TypedKey<DamageType> LIGHTNING_BOLT;
    public static final TypedKey<DamageType> MACE_SMASH;
    public static final TypedKey<DamageType> MAGIC;
    public static final TypedKey<DamageType> MOB_ATTACK;
    public static final TypedKey<DamageType> MOB_ATTACK_NO_AGGRO;
    public static final TypedKey<DamageType> MOB_PROJECTILE;
    public static final TypedKey<DamageType> ON_FIRE;
    public static final TypedKey<DamageType> OUT_OF_WORLD;
    public static final TypedKey<DamageType> OUTSIDE_BORDER;
    public static final TypedKey<DamageType> PLAYER_ATTACK;
    public static final TypedKey<DamageType> PLAYER_EXPLOSION;
    public static final TypedKey<DamageType> SONIC_BOOM;
    public static final TypedKey<DamageType> SPEAR;
    public static final TypedKey<DamageType> SPIT;
    public static final TypedKey<DamageType> STALAGMITE;
    public static final TypedKey<DamageType> STARVE;
    public static final TypedKey<DamageType> STING;
    public static final TypedKey<DamageType> SWEET_BERRY_BUSH;
    public static final TypedKey<DamageType> THORNS;
    public static final TypedKey<DamageType> THROWN;
    public static final TypedKey<DamageType> TRIDENT;
    public static final TypedKey<DamageType> UNATTRIBUTED_FIREBALL;
    public static final TypedKey<DamageType> WIND_CHARGE;
    public static final TypedKey<DamageType> WITHER;
    public static final TypedKey<DamageType> WITHER_SKULL;
    
    private DamageTypeKeys() {
    }
    
    public static TypedKey<DamageType> create(final Key key) {
        return TypedKey.create(RegistryKey.DAMAGE_TYPE, key);
    }
    
    static {
        ARROW = create(Key.key("arrow"));
        BAD_RESPAWN_POINT = create(Key.key("bad_respawn_point"));
        CACTUS = create(Key.key("cactus"));
        CAMPFIRE = create(Key.key("campfire"));
        CRAMMING = create(Key.key("cramming"));
        DRAGON_BREATH = create(Key.key("dragon_breath"));
        DROWN = create(Key.key("drown"));
        DRY_OUT = create(Key.key("dry_out"));
        ENDER_PEARL = create(Key.key("ender_pearl"));
        EXPLOSION = create(Key.key("explosion"));
        FALL = create(Key.key("fall"));
        FALLING_ANVIL = create(Key.key("falling_anvil"));
        FALLING_BLOCK = create(Key.key("falling_block"));
        FALLING_STALACTITE = create(Key.key("falling_stalactite"));
        FIREBALL = create(Key.key("fireball"));
        FIREWORKS = create(Key.key("fireworks"));
        FLY_INTO_WALL = create(Key.key("fly_into_wall"));
        FREEZE = create(Key.key("freeze"));
        GENERIC = create(Key.key("generic"));
        GENERIC_KILL = create(Key.key("generic_kill"));
        HOT_FLOOR = create(Key.key("hot_floor"));
        IN_FIRE = create(Key.key("in_fire"));
        IN_WALL = create(Key.key("in_wall"));
        INDIRECT_MAGIC = create(Key.key("indirect_magic"));
        LAVA = create(Key.key("lava"));
        LIGHTNING_BOLT = create(Key.key("lightning_bolt"));
        MACE_SMASH = create(Key.key("mace_smash"));
        MAGIC = create(Key.key("magic"));
        MOB_ATTACK = create(Key.key("mob_attack"));
        MOB_ATTACK_NO_AGGRO = create(Key.key("mob_attack_no_aggro"));
        MOB_PROJECTILE = create(Key.key("mob_projectile"));
        ON_FIRE = create(Key.key("on_fire"));
        OUT_OF_WORLD = create(Key.key("out_of_world"));
        OUTSIDE_BORDER = create(Key.key("outside_border"));
        PLAYER_ATTACK = create(Key.key("player_attack"));
        PLAYER_EXPLOSION = create(Key.key("player_explosion"));
        SONIC_BOOM = create(Key.key("sonic_boom"));
        SPEAR = create(Key.key("spear"));
        SPIT = create(Key.key("spit"));
        STALAGMITE = create(Key.key("stalagmite"));
        STARVE = create(Key.key("starve"));
        STING = create(Key.key("sting"));
        SWEET_BERRY_BUSH = create(Key.key("sweet_berry_bush"));
        THORNS = create(Key.key("thorns"));
        THROWN = create(Key.key("thrown"));
        TRIDENT = create(Key.key("trident"));
        UNATTRIBUTED_FIREBALL = create(Key.key("unattributed_fireball"));
        WIND_CHARGE = create(Key.key("wind_charge"));
        WITHER = create(Key.key("wither"));
        WITHER_SKULL = create(Key.key("wither_skull"));
    }
}
