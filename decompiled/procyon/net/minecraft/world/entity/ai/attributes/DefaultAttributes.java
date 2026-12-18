// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.attributes;

import net.minecraft.world.entity.monster.zombie.ZombifiedPiglin;
import net.minecraft.world.entity.animal.nautilus.ZombieNautilus;
import net.minecraft.world.entity.animal.equine.ZombieHorse;
import net.minecraft.world.entity.monster.Zoglin;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.monster.illager.Vindicator;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.animal.turtle.Turtle;
import net.minecraft.world.entity.animal.frog.Tadpole;
import net.minecraft.world.entity.monster.Strider;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.entity.animal.golem.SnowGolem;
import net.minecraft.world.entity.animal.sniffer.Sniffer;
import net.minecraft.world.entity.animal.equine.SkeletonHorse;
import net.minecraft.world.entity.monster.skeleton.AbstractSkeleton;
import net.minecraft.world.entity.monster.Silverfish;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.monster.Ravager;
import net.minecraft.world.entity.animal.rabbit.Rabbit;
import net.minecraft.world.entity.animal.polarbear.PolarBear;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.monster.illager.Pillager;
import net.minecraft.world.entity.monster.piglin.PiglinBrute;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.animal.parrot.Parrot;
import net.minecraft.world.entity.monster.skeleton.Parched;
import net.minecraft.world.entity.animal.panda.Panda;
import net.minecraft.world.entity.animal.feline.Ocelot;
import net.minecraft.world.entity.animal.nautilus.AbstractNautilus;
import net.minecraft.world.entity.monster.MagmaCube;
import net.minecraft.world.entity.animal.equine.Llama;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.monster.illager.Illusioner;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.monster.hoglin.Hoglin;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.entity.animal.goat.Goat;
import net.minecraft.world.entity.animal.squid.Squid;
import net.minecraft.world.entity.monster.Giant;
import net.minecraft.world.entity.animal.happyghast.HappyGhast;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.animal.frog.Frog;
import net.minecraft.world.entity.animal.fox.Fox;
import net.minecraft.world.entity.monster.breeze.Breeze;
import net.minecraft.world.entity.monster.illager.Evoker;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.monster.Endermite;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.ElderGuardian;
import net.minecraft.world.entity.monster.zombie.Drowned;
import net.minecraft.world.entity.animal.equine.AbstractChestedHorse;
import net.minecraft.world.entity.animal.dolphin.Dolphin;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.creaking.Creaking;
import net.minecraft.world.entity.animal.cow.AbstractCow;
import net.minecraft.world.entity.animal.golem.CopperGolem;
import net.minecraft.world.entity.animal.fish.AbstractFish;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.monster.spider.CaveSpider;
import net.minecraft.world.entity.animal.camel.Camel;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.monster.skeleton.Bogged;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.animal.bee.Bee;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.animal.armadillo.Armadillo;
import net.minecraft.world.entity.animal.allay.Allay;
import com.google.common.collect.ImmutableMap;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.Identifier;
import net.minecraft.core.DefaultedRegistry;
import java.util.stream.Stream;
import net.minecraft.util.Util;
import java.util.function.Function;
import java.util.Objects;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntityType;
import java.util.Map;
import org.slf4j.Logger;

public class DefaultAttributes
{
    private static final Logger LOGGER;
    private static final Map<EntityType<? extends LivingEntity>, AttributeSupplier> SUPPLIERS;
    
    public static AttributeSupplier getSupplier(final EntityType<? extends LivingEntity> entityType) {
        return DefaultAttributes.SUPPLIERS.get(entityType);
    }
    
    public static boolean hasSupplier(final EntityType<?> entityType) {
        return DefaultAttributes.SUPPLIERS.containsKey(entityType);
    }
    
    public static void validate() {
        final Stream<Object> filter = BuiltInRegistries.ENTITY_TYPE.stream().filter(entityType -> entityType.getCategory() != MobCategory.MISC).filter(entityType -> !hasSupplier(entityType));
        final DefaultedRegistry<EntityType<?>> entity_TYPE = BuiltInRegistries.ENTITY_TYPE;
        Objects.requireNonNull(entity_TYPE);
        filter.map((Function<? super Object, ?>)entity_TYPE::getKey).forEach(key -> Util.logAndPauseIfInIde("Entity " + String.valueOf(key) + " has no attributes"));
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        SUPPLIERS = ImmutableMap.builder().put(EntityType.ALLAY, Allay.createAttributes().build()).put((EntityType<Allay>)EntityType.ARMADILLO, Armadillo.createAttributes().build()).put((EntityType<Allay>)EntityType.ARMOR_STAND, ArmorStand.createAttributes().build()).put((EntityType<Allay>)EntityType.AXOLOTL, Axolotl.createAttributes().build()).put((EntityType<Allay>)EntityType.BAT, Bat.createAttributes().build()).put((EntityType<Allay>)EntityType.BEE, Bee.createAttributes().build()).put((EntityType<Allay>)EntityType.BLAZE, Blaze.createAttributes().build()).put((EntityType<Allay>)EntityType.BOGGED, Bogged.createAttributes().build()).put((EntityType<Allay>)EntityType.CAT, Cat.createAttributes().build()).put((EntityType<Allay>)EntityType.CAMEL, Camel.createAttributes().build()).put((EntityType<Allay>)EntityType.CAMEL_HUSK, Camel.createAttributes().build()).put((EntityType<Allay>)EntityType.CAVE_SPIDER, CaveSpider.createCaveSpider().build()).put((EntityType<Allay>)EntityType.CHICKEN, Chicken.createAttributes().build()).put((EntityType<Allay>)EntityType.COD, AbstractFish.createAttributes().build()).put((EntityType<Allay>)EntityType.COPPER_GOLEM, CopperGolem.createAttributes().build()).put((EntityType<Allay>)EntityType.COW, AbstractCow.createAttributes().build()).put((EntityType<Allay>)EntityType.CREAKING, Creaking.createAttributes().build()).put((EntityType<Allay>)EntityType.CREEPER, Creeper.createAttributes().build()).put((EntityType<Allay>)EntityType.DOLPHIN, Dolphin.createAttributes().build()).put((EntityType<Allay>)EntityType.DONKEY, AbstractChestedHorse.createBaseChestedHorseAttributes().build()).put((EntityType<Allay>)EntityType.DROWNED, Drowned.createAttributes().build()).put((EntityType<Allay>)EntityType.ELDER_GUARDIAN, ElderGuardian.createAttributes().build()).put((EntityType<Allay>)EntityType.ENDERMAN, EnderMan.createAttributes().build()).put((EntityType<Allay>)EntityType.ENDERMITE, Endermite.createAttributes().build()).put((EntityType<Allay>)EntityType.ENDER_DRAGON, EnderDragon.createAttributes().build()).put((EntityType<Allay>)EntityType.EVOKER, Evoker.createAttributes().build()).put((EntityType<Allay>)EntityType.BREEZE, Breeze.createAttributes().build()).put((EntityType<Allay>)EntityType.FOX, Fox.createAttributes().build()).put((EntityType<Allay>)EntityType.FROG, Frog.createAttributes().build()).put((EntityType<Allay>)EntityType.GHAST, Ghast.createAttributes().build()).put((EntityType<Allay>)EntityType.HAPPY_GHAST, HappyGhast.createAttributes().build()).put((EntityType<Allay>)EntityType.GIANT, Giant.createAttributes().build()).put((EntityType<Allay>)EntityType.GLOW_SQUID, Squid.createAttributes().build()).put((EntityType<Allay>)EntityType.GOAT, Goat.createAttributes().build()).put((EntityType<Allay>)EntityType.GUARDIAN, Guardian.createAttributes().build()).put((EntityType<Allay>)EntityType.HOGLIN, Hoglin.createAttributes().build()).put((EntityType<Allay>)EntityType.HORSE, AbstractHorse.createBaseHorseAttributes().build()).put((EntityType<Allay>)EntityType.HUSK, Zombie.createAttributes().build()).put((EntityType<Allay>)EntityType.ILLUSIONER, Illusioner.createAttributes().build()).put((EntityType<Allay>)EntityType.IRON_GOLEM, IronGolem.createAttributes().build()).put((EntityType<Allay>)EntityType.LLAMA, Llama.createAttributes().build()).put((EntityType<Allay>)EntityType.MAGMA_CUBE, MagmaCube.createAttributes().build()).put((EntityType<Allay>)EntityType.MANNEQUIN, LivingEntity.createLivingAttributes().build()).put((EntityType<Allay>)EntityType.MOOSHROOM, AbstractCow.createAttributes().build()).put((EntityType<Allay>)EntityType.MULE, AbstractChestedHorse.createBaseChestedHorseAttributes().build()).put((EntityType<Allay>)EntityType.NAUTILUS, AbstractNautilus.createAttributes().build()).put((EntityType<Allay>)EntityType.OCELOT, Ocelot.createAttributes().build()).put((EntityType<Allay>)EntityType.PANDA, Panda.createAttributes().build()).put((EntityType<Allay>)EntityType.PARCHED, Parched.createAttributes().build()).put((EntityType<Allay>)EntityType.PARROT, Parrot.createAttributes().build()).put((EntityType<Allay>)EntityType.PHANTOM, Monster.createMonsterAttributes().build()).put((EntityType<Allay>)EntityType.PIG, Pig.createAttributes().build()).put((EntityType<Allay>)EntityType.PIGLIN, Piglin.createAttributes().build()).put((EntityType<Allay>)EntityType.PIGLIN_BRUTE, PiglinBrute.createAttributes().build()).put((EntityType<Allay>)EntityType.PILLAGER, Pillager.createAttributes().build()).put((EntityType<Allay>)EntityType.PLAYER, Player.createAttributes().build()).put((EntityType<Allay>)EntityType.POLAR_BEAR, PolarBear.createAttributes().build()).put((EntityType<Allay>)EntityType.PUFFERFISH, AbstractFish.createAttributes().build()).put((EntityType<Allay>)EntityType.RABBIT, Rabbit.createAttributes().build()).put((EntityType<Allay>)EntityType.RAVAGER, Ravager.createAttributes().build()).put((EntityType<Allay>)EntityType.SALMON, AbstractFish.createAttributes().build()).put((EntityType<Allay>)EntityType.SHEEP, Sheep.createAttributes().build()).put((EntityType<Allay>)EntityType.SHULKER, Shulker.createAttributes().build()).put((EntityType<Allay>)EntityType.SILVERFISH, Silverfish.createAttributes().build()).put((EntityType<Allay>)EntityType.SKELETON, AbstractSkeleton.createAttributes().build()).put((EntityType<Allay>)EntityType.SKELETON_HORSE, SkeletonHorse.createAttributes().build()).put((EntityType<Allay>)EntityType.SLIME, Monster.createMonsterAttributes().build()).put((EntityType<Allay>)EntityType.SNIFFER, Sniffer.createAttributes().build()).put((EntityType<Allay>)EntityType.SNOW_GOLEM, SnowGolem.createAttributes().build()).put((EntityType<Allay>)EntityType.SPIDER, Spider.createAttributes().build()).put((EntityType<Allay>)EntityType.SQUID, Squid.createAttributes().build()).put((EntityType<Allay>)EntityType.STRAY, AbstractSkeleton.createAttributes().build()).put((EntityType<Allay>)EntityType.STRIDER, Strider.createAttributes().build()).put((EntityType<Allay>)EntityType.TADPOLE, Tadpole.createAttributes().build()).put((EntityType<Allay>)EntityType.TRADER_LLAMA, Llama.createAttributes().build()).put((EntityType<Allay>)EntityType.TROPICAL_FISH, AbstractFish.createAttributes().build()).put((EntityType<Allay>)EntityType.TURTLE, Turtle.createAttributes().build()).put((EntityType<Allay>)EntityType.VEX, Vex.createAttributes().build()).put((EntityType<Allay>)EntityType.VILLAGER, Villager.createAttributes().build()).put((EntityType<Allay>)EntityType.VINDICATOR, Vindicator.createAttributes().build()).put((EntityType<Allay>)EntityType.WARDEN, Warden.createAttributes().build()).put((EntityType<Allay>)EntityType.WANDERING_TRADER, Mob.createMobAttributes().build()).put((EntityType<Allay>)EntityType.WITCH, Witch.createAttributes().build()).put((EntityType<Allay>)EntityType.WITHER, WitherBoss.createAttributes().build()).put((EntityType<Allay>)EntityType.WITHER_SKELETON, AbstractSkeleton.createAttributes().build()).put((EntityType<Allay>)EntityType.WOLF, Wolf.createAttributes().build()).put((EntityType<Allay>)EntityType.ZOGLIN, Zoglin.createAttributes().build()).put((EntityType<Allay>)EntityType.ZOMBIE, Zombie.createAttributes().build()).put((EntityType<Allay>)EntityType.ZOMBIE_HORSE, ZombieHorse.createAttributes().build()).put((EntityType<Allay>)EntityType.ZOMBIE_NAUTILUS, ZombieNautilus.createAttributes().build()).put((EntityType<Allay>)EntityType.ZOMBIE_VILLAGER, Zombie.createAttributes().build()).put((EntityType<Allay>)EntityType.ZOMBIFIED_PIGLIN, ZombifiedPiglin.createAttributes().build()).build();
    }
}
