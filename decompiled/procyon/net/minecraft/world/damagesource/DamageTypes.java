// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.damagesource;

import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;

public interface DamageTypes
{
    public static final ResourceKey<DamageType> IN_FIRE = ResourceKey.create((ResourceKey<? extends Registry<DamageType>>)Registries.DAMAGE_TYPE, Identifier.withDefaultNamespace("in_fire"));
    public static final ResourceKey<DamageType> CAMPFIRE = ResourceKey.create((ResourceKey<? extends Registry<DamageType>>)Registries.DAMAGE_TYPE, Identifier.withDefaultNamespace("campfire"));
    public static final ResourceKey<DamageType> LIGHTNING_BOLT = ResourceKey.create((ResourceKey<? extends Registry<DamageType>>)Registries.DAMAGE_TYPE, Identifier.withDefaultNamespace("lightning_bolt"));
    public static final ResourceKey<DamageType> ON_FIRE = ResourceKey.create((ResourceKey<? extends Registry<DamageType>>)Registries.DAMAGE_TYPE, Identifier.withDefaultNamespace("on_fire"));
    public static final ResourceKey<DamageType> LAVA = ResourceKey.create((ResourceKey<? extends Registry<DamageType>>)Registries.DAMAGE_TYPE, Identifier.withDefaultNamespace("lava"));
    public static final ResourceKey<DamageType> HOT_FLOOR = ResourceKey.create((ResourceKey<? extends Registry<DamageType>>)Registries.DAMAGE_TYPE, Identifier.withDefaultNamespace("hot_floor"));
    public static final ResourceKey<DamageType> IN_WALL = ResourceKey.create((ResourceKey<? extends Registry<DamageType>>)Registries.DAMAGE_TYPE, Identifier.withDefaultNamespace("in_wall"));
    public static final ResourceKey<DamageType> CRAMMING = ResourceKey.create((ResourceKey<? extends Registry<DamageType>>)Registries.DAMAGE_TYPE, Identifier.withDefaultNamespace("cramming"));
    public static final ResourceKey<DamageType> DROWN = ResourceKey.create((ResourceKey<? extends Registry<DamageType>>)Registries.DAMAGE_TYPE, Identifier.withDefaultNamespace("drown"));
    public static final ResourceKey<DamageType> STARVE = ResourceKey.create((ResourceKey<? extends Registry<DamageType>>)Registries.DAMAGE_TYPE, Identifier.withDefaultNamespace("starve"));
    public static final ResourceKey<DamageType> CACTUS = ResourceKey.create((ResourceKey<? extends Registry<DamageType>>)Registries.DAMAGE_TYPE, Identifier.withDefaultNamespace("cactus"));
    public static final ResourceKey<DamageType> FALL = ResourceKey.create((ResourceKey<? extends Registry<DamageType>>)Registries.DAMAGE_TYPE, Identifier.withDefaultNamespace("fall"));
    public static final ResourceKey<DamageType> ENDER_PEARL = ResourceKey.create((ResourceKey<? extends Registry<DamageType>>)Registries.DAMAGE_TYPE, Identifier.withDefaultNamespace("ender_pearl"));
    public static final ResourceKey<DamageType> FLY_INTO_WALL = ResourceKey.create((ResourceKey<? extends Registry<DamageType>>)Registries.DAMAGE_TYPE, Identifier.withDefaultNamespace("fly_into_wall"));
    public static final ResourceKey<DamageType> FELL_OUT_OF_WORLD = ResourceKey.create((ResourceKey<? extends Registry<DamageType>>)Registries.DAMAGE_TYPE, Identifier.withDefaultNamespace("out_of_world"));
    public static final ResourceKey<DamageType> GENERIC = ResourceKey.create((ResourceKey<? extends Registry<DamageType>>)Registries.DAMAGE_TYPE, Identifier.withDefaultNamespace("generic"));
    public static final ResourceKey<DamageType> MAGIC = ResourceKey.create((ResourceKey<? extends Registry<DamageType>>)Registries.DAMAGE_TYPE, Identifier.withDefaultNamespace("magic"));
    public static final ResourceKey<DamageType> WITHER = ResourceKey.create((ResourceKey<? extends Registry<DamageType>>)Registries.DAMAGE_TYPE, Identifier.withDefaultNamespace("wither"));
    public static final ResourceKey<DamageType> DRAGON_BREATH = ResourceKey.create((ResourceKey<? extends Registry<DamageType>>)Registries.DAMAGE_TYPE, Identifier.withDefaultNamespace("dragon_breath"));
    public static final ResourceKey<DamageType> DRY_OUT = ResourceKey.create((ResourceKey<? extends Registry<DamageType>>)Registries.DAMAGE_TYPE, Identifier.withDefaultNamespace("dry_out"));
    public static final ResourceKey<DamageType> SWEET_BERRY_BUSH = ResourceKey.create((ResourceKey<? extends Registry<DamageType>>)Registries.DAMAGE_TYPE, Identifier.withDefaultNamespace("sweet_berry_bush"));
    public static final ResourceKey<DamageType> FREEZE = ResourceKey.create((ResourceKey<? extends Registry<DamageType>>)Registries.DAMAGE_TYPE, Identifier.withDefaultNamespace("freeze"));
    public static final ResourceKey<DamageType> STALAGMITE = ResourceKey.create((ResourceKey<? extends Registry<DamageType>>)Registries.DAMAGE_TYPE, Identifier.withDefaultNamespace("stalagmite"));
    public static final ResourceKey<DamageType> FALLING_BLOCK = ResourceKey.create((ResourceKey<? extends Registry<DamageType>>)Registries.DAMAGE_TYPE, Identifier.withDefaultNamespace("falling_block"));
    public static final ResourceKey<DamageType> FALLING_ANVIL = ResourceKey.create((ResourceKey<? extends Registry<DamageType>>)Registries.DAMAGE_TYPE, Identifier.withDefaultNamespace("falling_anvil"));
    public static final ResourceKey<DamageType> FALLING_STALACTITE = ResourceKey.create((ResourceKey<? extends Registry<DamageType>>)Registries.DAMAGE_TYPE, Identifier.withDefaultNamespace("falling_stalactite"));
    public static final ResourceKey<DamageType> STING = ResourceKey.create((ResourceKey<? extends Registry<DamageType>>)Registries.DAMAGE_TYPE, Identifier.withDefaultNamespace("sting"));
    public static final ResourceKey<DamageType> MOB_ATTACK = ResourceKey.create((ResourceKey<? extends Registry<DamageType>>)Registries.DAMAGE_TYPE, Identifier.withDefaultNamespace("mob_attack"));
    public static final ResourceKey<DamageType> MOB_ATTACK_NO_AGGRO = ResourceKey.create((ResourceKey<? extends Registry<DamageType>>)Registries.DAMAGE_TYPE, Identifier.withDefaultNamespace("mob_attack_no_aggro"));
    public static final ResourceKey<DamageType> PLAYER_ATTACK = ResourceKey.create((ResourceKey<? extends Registry<DamageType>>)Registries.DAMAGE_TYPE, Identifier.withDefaultNamespace("player_attack"));
    public static final ResourceKey<DamageType> SPEAR = ResourceKey.create((ResourceKey<? extends Registry<DamageType>>)Registries.DAMAGE_TYPE, Identifier.withDefaultNamespace("spear"));
    public static final ResourceKey<DamageType> ARROW = ResourceKey.create((ResourceKey<? extends Registry<DamageType>>)Registries.DAMAGE_TYPE, Identifier.withDefaultNamespace("arrow"));
    public static final ResourceKey<DamageType> TRIDENT = ResourceKey.create((ResourceKey<? extends Registry<DamageType>>)Registries.DAMAGE_TYPE, Identifier.withDefaultNamespace("trident"));
    public static final ResourceKey<DamageType> MOB_PROJECTILE = ResourceKey.create((ResourceKey<? extends Registry<DamageType>>)Registries.DAMAGE_TYPE, Identifier.withDefaultNamespace("mob_projectile"));
    public static final ResourceKey<DamageType> SPIT = ResourceKey.create((ResourceKey<? extends Registry<DamageType>>)Registries.DAMAGE_TYPE, Identifier.withDefaultNamespace("spit"));
    public static final ResourceKey<DamageType> WIND_CHARGE = ResourceKey.create((ResourceKey<? extends Registry<DamageType>>)Registries.DAMAGE_TYPE, Identifier.withDefaultNamespace("wind_charge"));
    public static final ResourceKey<DamageType> FIREWORKS = ResourceKey.create((ResourceKey<? extends Registry<DamageType>>)Registries.DAMAGE_TYPE, Identifier.withDefaultNamespace("fireworks"));
    public static final ResourceKey<DamageType> FIREBALL = ResourceKey.create((ResourceKey<? extends Registry<DamageType>>)Registries.DAMAGE_TYPE, Identifier.withDefaultNamespace("fireball"));
    public static final ResourceKey<DamageType> UNATTRIBUTED_FIREBALL = ResourceKey.create((ResourceKey<? extends Registry<DamageType>>)Registries.DAMAGE_TYPE, Identifier.withDefaultNamespace("unattributed_fireball"));
    public static final ResourceKey<DamageType> WITHER_SKULL = ResourceKey.create((ResourceKey<? extends Registry<DamageType>>)Registries.DAMAGE_TYPE, Identifier.withDefaultNamespace("wither_skull"));
    public static final ResourceKey<DamageType> THROWN = ResourceKey.create((ResourceKey<? extends Registry<DamageType>>)Registries.DAMAGE_TYPE, Identifier.withDefaultNamespace("thrown"));
    public static final ResourceKey<DamageType> INDIRECT_MAGIC = ResourceKey.create((ResourceKey<? extends Registry<DamageType>>)Registries.DAMAGE_TYPE, Identifier.withDefaultNamespace("indirect_magic"));
    public static final ResourceKey<DamageType> THORNS = ResourceKey.create((ResourceKey<? extends Registry<DamageType>>)Registries.DAMAGE_TYPE, Identifier.withDefaultNamespace("thorns"));
    public static final ResourceKey<DamageType> EXPLOSION = ResourceKey.create((ResourceKey<? extends Registry<DamageType>>)Registries.DAMAGE_TYPE, Identifier.withDefaultNamespace("explosion"));
    public static final ResourceKey<DamageType> PLAYER_EXPLOSION = ResourceKey.create((ResourceKey<? extends Registry<DamageType>>)Registries.DAMAGE_TYPE, Identifier.withDefaultNamespace("player_explosion"));
    public static final ResourceKey<DamageType> SONIC_BOOM = ResourceKey.create((ResourceKey<? extends Registry<DamageType>>)Registries.DAMAGE_TYPE, Identifier.withDefaultNamespace("sonic_boom"));
    public static final ResourceKey<DamageType> BAD_RESPAWN_POINT = ResourceKey.create((ResourceKey<? extends Registry<DamageType>>)Registries.DAMAGE_TYPE, Identifier.withDefaultNamespace("bad_respawn_point"));
    public static final ResourceKey<DamageType> OUTSIDE_BORDER = ResourceKey.create((ResourceKey<? extends Registry<DamageType>>)Registries.DAMAGE_TYPE, Identifier.withDefaultNamespace("outside_border"));
    public static final ResourceKey<DamageType> GENERIC_KILL = ResourceKey.create((ResourceKey<? extends Registry<DamageType>>)Registries.DAMAGE_TYPE, Identifier.withDefaultNamespace("generic_kill"));
    public static final ResourceKey<DamageType> MACE_SMASH = ResourceKey.create((ResourceKey<? extends Registry<DamageType>>)Registries.DAMAGE_TYPE, Identifier.withDefaultNamespace("mace_smash"));
    
    default void bootstrap(final BootstrapContext<DamageType> context) {
        context.register(DamageTypes.IN_FIRE, new DamageType("inFire", 0.1f, DamageEffects.BURNING));
        context.register(DamageTypes.CAMPFIRE, new DamageType("inFire", 0.1f, DamageEffects.BURNING));
        context.register(DamageTypes.LIGHTNING_BOLT, new DamageType("lightningBolt", 0.1f));
        context.register(DamageTypes.ON_FIRE, new DamageType("onFire", 0.0f, DamageEffects.BURNING));
        context.register(DamageTypes.LAVA, new DamageType("lava", 0.1f, DamageEffects.BURNING));
        context.register(DamageTypes.HOT_FLOOR, new DamageType("hotFloor", 0.1f, DamageEffects.BURNING));
        context.register(DamageTypes.IN_WALL, new DamageType("inWall", 0.0f));
        context.register(DamageTypes.CRAMMING, new DamageType("cramming", 0.0f));
        context.register(DamageTypes.DROWN, new DamageType("drown", 0.0f, DamageEffects.DROWNING));
        context.register(DamageTypes.STARVE, new DamageType("starve", 0.0f));
        context.register(DamageTypes.CACTUS, new DamageType("cactus", 0.1f));
        context.register(DamageTypes.FALL, new DamageType("fall", DamageScaling.WHEN_CAUSED_BY_LIVING_NON_PLAYER, 0.0f, DamageEffects.HURT, DeathMessageType.FALL_VARIANTS));
        context.register(DamageTypes.ENDER_PEARL, new DamageType("fall", DamageScaling.WHEN_CAUSED_BY_LIVING_NON_PLAYER, 0.0f, DamageEffects.HURT, DeathMessageType.FALL_VARIANTS));
        context.register(DamageTypes.FLY_INTO_WALL, new DamageType("flyIntoWall", 0.0f));
        context.register(DamageTypes.FELL_OUT_OF_WORLD, new DamageType("outOfWorld", 0.0f));
        context.register(DamageTypes.GENERIC, new DamageType("generic", 0.0f));
        context.register(DamageTypes.MAGIC, new DamageType("magic", 0.0f));
        context.register(DamageTypes.WITHER, new DamageType("wither", 0.0f));
        context.register(DamageTypes.DRAGON_BREATH, new DamageType("dragonBreath", 0.0f));
        context.register(DamageTypes.DRY_OUT, new DamageType("dryout", 0.1f));
        context.register(DamageTypes.SWEET_BERRY_BUSH, new DamageType("sweetBerryBush", 0.1f, DamageEffects.POKING));
        context.register(DamageTypes.FREEZE, new DamageType("freeze", 0.0f, DamageEffects.FREEZING));
        context.register(DamageTypes.STALAGMITE, new DamageType("stalagmite", 0.0f));
        context.register(DamageTypes.FALLING_BLOCK, new DamageType("fallingBlock", 0.1f));
        context.register(DamageTypes.FALLING_ANVIL, new DamageType("anvil", 0.1f));
        context.register(DamageTypes.FALLING_STALACTITE, new DamageType("fallingStalactite", 0.1f));
        context.register(DamageTypes.STING, new DamageType("sting", 0.1f));
        context.register(DamageTypes.MOB_ATTACK, new DamageType("mob", 0.1f));
        context.register(DamageTypes.MOB_ATTACK_NO_AGGRO, new DamageType("mob", 0.1f));
        context.register(DamageTypes.PLAYER_ATTACK, new DamageType("player", 0.1f));
        context.register(DamageTypes.SPEAR, new DamageType("spear", 0.1f));
        context.register(DamageTypes.ARROW, new DamageType("arrow", 0.1f));
        context.register(DamageTypes.TRIDENT, new DamageType("trident", 0.1f));
        context.register(DamageTypes.MOB_PROJECTILE, new DamageType("mob", 0.1f));
        context.register(DamageTypes.SPIT, new DamageType("mob", 0.1f));
        context.register(DamageTypes.FIREWORKS, new DamageType("fireworks", 0.1f));
        context.register(DamageTypes.UNATTRIBUTED_FIREBALL, new DamageType("onFire", 0.1f, DamageEffects.BURNING));
        context.register(DamageTypes.FIREBALL, new DamageType("fireball", 0.1f, DamageEffects.BURNING));
        context.register(DamageTypes.WITHER_SKULL, new DamageType("witherSkull", 0.1f));
        context.register(DamageTypes.THROWN, new DamageType("thrown", 0.1f));
        context.register(DamageTypes.INDIRECT_MAGIC, new DamageType("indirectMagic", 0.0f));
        context.register(DamageTypes.THORNS, new DamageType("thorns", 0.1f, DamageEffects.THORNS));
        context.register(DamageTypes.EXPLOSION, new DamageType("explosion", DamageScaling.ALWAYS, 0.1f));
        context.register(DamageTypes.PLAYER_EXPLOSION, new DamageType("explosion.player", DamageScaling.ALWAYS, 0.1f));
        context.register(DamageTypes.SONIC_BOOM, new DamageType("sonic_boom", DamageScaling.ALWAYS, 0.0f));
        context.register(DamageTypes.BAD_RESPAWN_POINT, new DamageType("badRespawnPoint", DamageScaling.ALWAYS, 0.1f, DamageEffects.HURT, DeathMessageType.INTENTIONAL_GAME_DESIGN));
        context.register(DamageTypes.OUTSIDE_BORDER, new DamageType("outsideBorder", 0.0f));
        context.register(DamageTypes.GENERIC_KILL, new DamageType("genericKill", 0.0f));
        context.register(DamageTypes.WIND_CHARGE, new DamageType("mob", 0.1f));
        context.register(DamageTypes.MACE_SMASH, new DamageType("mace_smash", 0.1f));
    }
}
