// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit;

import org.bukkit.entity.Armadillo;
import org.bukkit.entity.Sniffer;
import org.bukkit.entity.Goat;
import org.bukkit.entity.Fox;
import org.bukkit.entity.Player;
import org.bukkit.entity.Ocelot;
import org.bukkit.entity.Cat;
import org.bukkit.entity.Dolphin;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Guardian;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Squid;
import org.bukkit.entity.Allay;
import org.bukkit.entity.Animals;
import org.bukkit.entity.Firework;
import org.bukkit.entity.ZombieVillager;
import org.bukkit.entity.Witch;
import org.bukkit.entity.Villager;
import org.bukkit.entity.minecart.ExplosiveMinecart;
import org.bukkit.entity.Sheep;
import org.bukkit.entity.Wolf;
import org.bukkit.entity.Tameable;
import org.bukkit.entity.Creaking;
import org.bukkit.entity.Zoglin;
import org.bukkit.entity.Warden;
import org.bukkit.entity.Ravager;
import org.bukkit.entity.IronGolem;
import org.bukkit.entity.Hoglin;
import org.bukkit.entity.EvokerFangs;
import org.bukkit.entity.Snowball;
import org.bukkit.entity.Egg;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.minecart.SpawnerMinecart;
import org.bukkit.entity.Rabbit;
import org.bukkit.entity.Arrow;
import java.util.Iterator;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.ApiStatus;
import com.google.common.base.Preconditions;
import org.bukkit.entity.Entity;
import java.util.Set;

public enum EntityEffect
{
    ARROW_PARTICLES(0, (Class<? extends Entity>[])new Class[] { Arrow.class }), 
    RABBIT_JUMP(1, (Class<? extends Entity>[])new Class[] { Rabbit.class }), 
    RESET_SPAWNER_MINECART_DELAY(1, (Class<? extends Entity>[])new Class[] { SpawnerMinecart.class }), 
    HIT(2, (Class<? extends Entity>[])new Class[] { LivingEntity.class }), 
    @Deprecated(since = "1.20.1", forRemoval = true)
    HURT(2, (Class<? extends Entity>[])new Class[] { LivingEntity.class }), 
    @Deprecated(since = "1.12.2", forRemoval = true)
    DEATH(3, (Class<? extends Entity>[])new Class[] { Entity.class }), 
    @Deprecated(since = "1.21.4", forRemoval = true)
    EGG_BREAK(3, (Class<? extends Entity>[])new Class[] { Egg.class }), 
    @Deprecated(since = "1.21.4", forRemoval = true)
    SNOWBALL_BREAK(3, (Class<? extends Entity>[])new Class[] { Snowball.class }), 
    PROJECTILE_CRACK(3, (Class<? extends Entity>[])new Class[] { Egg.class, Snowball.class }), 
    ENTITY_DEATH(3, (Class<? extends Entity>[])new Class[] { LivingEntity.class }), 
    @Deprecated(since = "1.21.4", forRemoval = true)
    FANG_ATTACK(4, (Class<? extends Entity>[])new Class[] { EvokerFangs.class }), 
    @Deprecated(since = "1.21.4", forRemoval = true)
    HOGLIN_ATTACK(4, (Class<? extends Entity>[])new Class[] { Hoglin.class }), 
    @Deprecated(since = "1.21.4", forRemoval = true)
    IRON_GOLEN_ATTACK(4, (Class<? extends Entity>[])new Class[] { IronGolem.class }), 
    @Deprecated(since = "1.21.4", forRemoval = true)
    RAVAGER_ATTACK(4, (Class<? extends Entity>[])new Class[] { Ravager.class }), 
    @Deprecated(since = "1.21.4", forRemoval = true)
    WARDEN_ATTACK(4, (Class<? extends Entity>[])new Class[] { Warden.class }), 
    @Deprecated(since = "1.21.4", forRemoval = true)
    ZOGLIN_ATTACK(4, (Class<? extends Entity>[])new Class[] { Zoglin.class }), 
    ENTITY_ATTACK(4, (Class<? extends Entity>[])new Class[] { EvokerFangs.class, Hoglin.class, IronGolem.class, Ravager.class, Warden.class, Zoglin.class, Creaking.class }), 
    @Deprecated(since = "1.21", forRemoval = true)
    WOLF_SMOKE(6, (Class<? extends Entity>[])new Class[] { Tameable.class }), 
    @Deprecated(since = "1.21", forRemoval = true)
    WOLF_HEARTS(7, (Class<? extends Entity>[])new Class[] { Tameable.class }), 
    TAMING_FAILED(6, (Class<? extends Entity>[])new Class[] { Tameable.class }), 
    TAMING_SUCCEEDED(7, (Class<? extends Entity>[])new Class[] { Tameable.class }), 
    WOLF_SHAKE(8, (Class<? extends Entity>[])new Class[] { Wolf.class }), 
    @Deprecated(since = "1.12.2", forRemoval = true)
    SHEEP_EAT(10, (Class<? extends Entity>[])new Class[] { Entity.class }), 
    SHEEP_EAT_GRASS(10, (Class<? extends Entity>[])new Class[] { Sheep.class }), 
    TNT_MINECART_IGNITE(10, (Class<? extends Entity>[])new Class[] { ExplosiveMinecart.class }), 
    IRON_GOLEM_ROSE(11, (Class<? extends Entity>[])new Class[] { IronGolem.class }), 
    VILLAGER_HEART(12, (Class<? extends Entity>[])new Class[] { Villager.class }), 
    VILLAGER_ANGRY(13, (Class<? extends Entity>[])new Class[] { Villager.class }), 
    VILLAGER_HAPPY(14, (Class<? extends Entity>[])new Class[] { Villager.class }), 
    WITCH_MAGIC(15, (Class<? extends Entity>[])new Class[] { Witch.class }), 
    ZOMBIE_TRANSFORM(16, (Class<? extends Entity>[])new Class[] { ZombieVillager.class }), 
    FIREWORK_EXPLODE(17, (Class<? extends Entity>[])new Class[] { Firework.class }), 
    LOVE_HEARTS(18, (Class<? extends Entity>[])new Class[] { Animals.class, Allay.class }), 
    SQUID_ROTATE(19, (Class<? extends Entity>[])new Class[] { Squid.class }), 
    ENTITY_POOF(20, (Class<? extends Entity>[])new Class[] { Mob.class }), 
    GUARDIAN_TARGET(21, (Class<? extends Entity>[])new Class[] { Guardian.class }), 
    @Deprecated(since = "1.21.5", forRemoval = true)
    SHIELD_BLOCK(29, (Class<? extends Entity>[])new Class[] { LivingEntity.class }), 
    @Deprecated(since = "1.21.5", forRemoval = true)
    SHIELD_BREAK(30, (Class<? extends Entity>[])new Class[] { LivingEntity.class }), 
    ARMOR_STAND_HIT(32, (Class<? extends Entity>[])new Class[] { ArmorStand.class }), 
    @Deprecated(since = "1.19.4", forRemoval = true)
    THORNS_HURT(33, (Class<? extends Entity>[])new Class[] { LivingEntity.class }), 
    IRON_GOLEM_SHEATH(34, (Class<? extends Entity>[])new Class[] { IronGolem.class }), 
    @Deprecated(since = "1.21.2", forRemoval = true)
    TOTEM_RESURRECT(35, (Class<? extends Entity>[])new Class[] { LivingEntity.class }), 
    PROTECTED_FROM_DEATH(35, (Class<? extends Entity>[])new Class[] { Entity.class }), 
    @Deprecated(since = "1.19.4", forRemoval = true)
    HURT_DROWN(36, (Class<? extends Entity>[])new Class[] { LivingEntity.class }), 
    @Deprecated(since = "1.19.4", forRemoval = true)
    HURT_EXPLOSION(37, (Class<? extends Entity>[])new Class[] { LivingEntity.class }), 
    DOLPHIN_FED(38, (Class<? extends Entity>[])new Class[] { Dolphin.class }), 
    RAVAGER_STUNNED(39, (Class<? extends Entity>[])new Class[] { Ravager.class }), 
    @Deprecated(since = "1.14", forRemoval = true)
    CAT_TAME_FAIL(40, (Class<? extends Entity>[])new Class[] { Cat.class }), 
    @Deprecated(since = "1.14", forRemoval = true)
    CAT_TAME_SUCCESS(41, (Class<? extends Entity>[])new Class[] { Cat.class }), 
    TRUSTING_FAILED(40, (Class<? extends Entity>[])new Class[] { Ocelot.class }), 
    TRUSTING_SUCCEEDED(41, (Class<? extends Entity>[])new Class[] { Ocelot.class }), 
    VILLAGER_SPLASH(42, (Class<? extends Entity>[])new Class[] { Villager.class }), 
    @Deprecated(since = "1.20.5", forRemoval = true)
    PLAYER_BAD_OMEN_RAID(43, (Class<? extends Entity>[])new Class[] { Player.class }), 
    @Deprecated(since = "1.19.4", forRemoval = true)
    HURT_BERRY_BUSH(44, (Class<? extends Entity>[])new Class[] { LivingEntity.class }), 
    FOX_CHEW(45, (Class<? extends Entity>[])new Class[] { Fox.class }), 
    TELEPORT_ENDER(46, (Class<? extends Entity>[])new Class[] { LivingEntity.class }), 
    BREAK_EQUIPMENT_MAIN_HAND(47, (Class<? extends Entity>[])new Class[] { LivingEntity.class }), 
    BREAK_EQUIPMENT_OFF_HAND(48, (Class<? extends Entity>[])new Class[] { LivingEntity.class }), 
    BREAK_EQUIPMENT_HELMET(49, (Class<? extends Entity>[])new Class[] { LivingEntity.class }), 
    BREAK_EQUIPMENT_CHESTPLATE(50, (Class<? extends Entity>[])new Class[] { LivingEntity.class }), 
    BREAK_EQUIPMENT_LEGGINGS(51, (Class<? extends Entity>[])new Class[] { LivingEntity.class }), 
    BREAK_EQUIPMENT_BOOTS(52, (Class<? extends Entity>[])new Class[] { LivingEntity.class }), 
    HONEY_BLOCK_SLIDE_PARTICLES(53, (Class<? extends Entity>[])new Class[] { Entity.class }), 
    HONEY_BLOCK_FALL_PARTICLES(54, (Class<? extends Entity>[])new Class[] { LivingEntity.class }), 
    SWAP_HAND_ITEMS(55, (Class<? extends Entity>[])new Class[] { LivingEntity.class }), 
    WOLF_SHAKE_STOP(56, (Class<? extends Entity>[])new Class[] { Wolf.class }), 
    GOAT_LOWER_HEAD(58, (Class<? extends Entity>[])new Class[] { Goat.class }), 
    GOAT_RAISE_HEAD(59, (Class<? extends Entity>[])new Class[] { Goat.class }), 
    SPAWN_DEATH_SMOKE(60, (Class<? extends Entity>[])new Class[] { LivingEntity.class }), 
    WARDEN_TENDRIL_SHAKE(61, (Class<? extends Entity>[])new Class[] { Warden.class }), 
    WARDEN_SONIC_ATTACK(62, (Class<? extends Entity>[])new Class[] { Warden.class }), 
    SNIFFER_DIG(63, (Class<? extends Entity>[])new Class[] { Sniffer.class }), 
    ARMADILLO_PEEK(64, (Class<? extends Entity>[])new Class[] { Armadillo.class }), 
    @Deprecated(since = "1.21.4", forRemoval = true)
    BODY_BREAK(65, (Class<? extends Entity>[])new Class[] { LivingEntity.class }), 
    BREAK_EQUIPMENT_BODY(65, (Class<? extends Entity>[])new Class[] { LivingEntity.class }), 
    SHAKE(66, (Class<? extends Entity>[])new Class[] { Creaking.class }), 
    DROWN_PARTICLES(67, (Class<? extends Entity>[])new Class[] { LivingEntity.class }), 
    BREAK_EQUIPMENT_SADDLE(68, (Class<? extends Entity>[])new Class[] { LivingEntity.class }), 
    RAVAGER_ROARED(69, (Class<? extends Entity>[])new Class[] { Ravager.class });
    
    private final byte data;
    private final Set<Class<? extends Entity>> applicableClasses;
    
    private EntityEffect(final int data, final Class<? extends Entity>[] applicableClasses) {
        Preconditions.checkState(applicableClasses.length > 0, (Object)"Unknown applicable classes");
        this.data = (byte)data;
        this.applicableClasses = Set.of(applicableClasses);
    }
    
    @ApiStatus.Internal
    public byte getData() {
        return this.data;
    }
    
    @Deprecated(since = "1.21.4")
    @NotNull
    public Class<? extends Entity> getApplicable() {
        return this.applicableClasses.iterator().next();
    }
    
    @NotNull
    public Set<Class<? extends Entity>> getApplicableClasses() {
        return this.applicableClasses;
    }
    
    public boolean isApplicableTo(@NotNull final Entity entity) {
        Preconditions.checkArgument(entity != null, (Object)"Entity cannot be null");
        return this.isApplicableTo(entity.getClass());
    }
    
    public boolean isApplicableTo(@NotNull final Class<? extends Entity> clazz) {
        Preconditions.checkArgument(clazz != null, (Object)"Class cannot be null");
        for (final Class<? extends Entity> applicableClass : this.applicableClasses) {
            if (applicableClass.isAssignableFrom(clazz)) {
                return true;
            }
        }
        return false;
    }
}
