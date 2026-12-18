/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.damage;

import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import org.bukkit.Keyed;
import org.bukkit.NamespacedKey;
import org.bukkit.Translatable;
import org.bukkit.damage.DamageEffect;
import org.bukkit.damage.DamageScaling;
import org.bukkit.damage.DeathMessageType;
import org.jetbrains.annotations.NotNull;

public interface DamageType
extends Keyed,
Translatable {
    public static final DamageType ARROW = DamageType.getDamageType("arrow");
    public static final DamageType BAD_RESPAWN_POINT = DamageType.getDamageType("bad_respawn_point");
    public static final DamageType CACTUS = DamageType.getDamageType("cactus");
    public static final DamageType CAMPFIRE = DamageType.getDamageType("campfire");
    public static final DamageType CRAMMING = DamageType.getDamageType("cramming");
    public static final DamageType DRAGON_BREATH = DamageType.getDamageType("dragon_breath");
    public static final DamageType DROWN = DamageType.getDamageType("drown");
    public static final DamageType DRY_OUT = DamageType.getDamageType("dry_out");
    public static final DamageType ENDER_PEARL = DamageType.getDamageType("ender_pearl");
    public static final DamageType EXPLOSION = DamageType.getDamageType("explosion");
    public static final DamageType FALL = DamageType.getDamageType("fall");
    public static final DamageType FALLING_ANVIL = DamageType.getDamageType("falling_anvil");
    public static final DamageType FALLING_BLOCK = DamageType.getDamageType("falling_block");
    public static final DamageType FALLING_STALACTITE = DamageType.getDamageType("falling_stalactite");
    public static final DamageType FIREBALL = DamageType.getDamageType("fireball");
    public static final DamageType FIREWORKS = DamageType.getDamageType("fireworks");
    public static final DamageType FLY_INTO_WALL = DamageType.getDamageType("fly_into_wall");
    public static final DamageType FREEZE = DamageType.getDamageType("freeze");
    public static final DamageType GENERIC = DamageType.getDamageType("generic");
    public static final DamageType GENERIC_KILL = DamageType.getDamageType("generic_kill");
    public static final DamageType HOT_FLOOR = DamageType.getDamageType("hot_floor");
    public static final DamageType IN_FIRE = DamageType.getDamageType("in_fire");
    public static final DamageType IN_WALL = DamageType.getDamageType("in_wall");
    public static final DamageType INDIRECT_MAGIC = DamageType.getDamageType("indirect_magic");
    public static final DamageType LAVA = DamageType.getDamageType("lava");
    public static final DamageType LIGHTNING_BOLT = DamageType.getDamageType("lightning_bolt");
    public static final DamageType MACE_SMASH = DamageType.getDamageType("mace_smash");
    public static final DamageType MAGIC = DamageType.getDamageType("magic");
    public static final DamageType MOB_ATTACK = DamageType.getDamageType("mob_attack");
    public static final DamageType MOB_ATTACK_NO_AGGRO = DamageType.getDamageType("mob_attack_no_aggro");
    public static final DamageType MOB_PROJECTILE = DamageType.getDamageType("mob_projectile");
    public static final DamageType ON_FIRE = DamageType.getDamageType("on_fire");
    public static final DamageType OUT_OF_WORLD = DamageType.getDamageType("out_of_world");
    public static final DamageType OUTSIDE_BORDER = DamageType.getDamageType("outside_border");
    public static final DamageType PLAYER_ATTACK = DamageType.getDamageType("player_attack");
    public static final DamageType PLAYER_EXPLOSION = DamageType.getDamageType("player_explosion");
    public static final DamageType SONIC_BOOM = DamageType.getDamageType("sonic_boom");
    public static final DamageType SPEAR = DamageType.getDamageType("spear");
    public static final DamageType SPIT = DamageType.getDamageType("spit");
    public static final DamageType STALAGMITE = DamageType.getDamageType("stalagmite");
    public static final DamageType STARVE = DamageType.getDamageType("starve");
    public static final DamageType STING = DamageType.getDamageType("sting");
    public static final DamageType SWEET_BERRY_BUSH = DamageType.getDamageType("sweet_berry_bush");
    public static final DamageType THORNS = DamageType.getDamageType("thorns");
    public static final DamageType THROWN = DamageType.getDamageType("thrown");
    public static final DamageType TRIDENT = DamageType.getDamageType("trident");
    public static final DamageType UNATTRIBUTED_FIREBALL = DamageType.getDamageType("unattributed_fireball");
    public static final DamageType WIND_CHARGE = DamageType.getDamageType("wind_charge");
    public static final DamageType WITHER = DamageType.getDamageType("wither");
    public static final DamageType WITHER_SKULL = DamageType.getDamageType("wither_skull");

    @NotNull
    private static DamageType getDamageType(@NotNull String key) {
        return RegistryAccess.registryAccess().getRegistry(RegistryKey.DAMAGE_TYPE).getOrThrow(NamespacedKey.minecraft(key));
    }

    @Override
    @NotNull
    public String getTranslationKey();

    @NotNull
    public DamageScaling getDamageScaling();

    @NotNull
    public DamageEffect getDamageEffect();

    @NotNull
    public DeathMessageType getDeathMessageType();

    public float getExhaustion();
}

