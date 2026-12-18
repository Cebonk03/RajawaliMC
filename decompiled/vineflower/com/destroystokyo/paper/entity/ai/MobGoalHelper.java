package com.destroystokyo.paper.entity.ai;

import com.destroystokyo.paper.entity.RangedEntity;
import com.google.common.base.CaseFormat;
import io.papermc.paper.entity.SchoolableFish;
import io.papermc.paper.util.MappingEnvironment;
import io.papermc.paper.util.ObfHelper;
import it.unimi.dsi.fastutil.ints.Int2BooleanFunction;
import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.util.Util;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ambient.AmbientCreature;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.animal.AgeableWaterCreature;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.allay.Allay;
import net.minecraft.world.entity.animal.armadillo.Armadillo;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.entity.animal.bee.Bee;
import net.minecraft.world.entity.animal.camel.Camel;
import net.minecraft.world.entity.animal.camel.CamelHusk;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.animal.cow.AbstractCow;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.entity.animal.cow.MushroomCow;
import net.minecraft.world.entity.animal.dolphin.Dolphin;
import net.minecraft.world.entity.animal.equine.AbstractChestedHorse;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.animal.equine.Donkey;
import net.minecraft.world.entity.animal.equine.Horse;
import net.minecraft.world.entity.animal.equine.Llama;
import net.minecraft.world.entity.animal.equine.Mule;
import net.minecraft.world.entity.animal.equine.SkeletonHorse;
import net.minecraft.world.entity.animal.equine.TraderLlama;
import net.minecraft.world.entity.animal.equine.ZombieHorse;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.animal.feline.Ocelot;
import net.minecraft.world.entity.animal.fish.AbstractFish;
import net.minecraft.world.entity.animal.fish.AbstractSchoolingFish;
import net.minecraft.world.entity.animal.fish.Cod;
import net.minecraft.world.entity.animal.fish.Pufferfish;
import net.minecraft.world.entity.animal.fish.Salmon;
import net.minecraft.world.entity.animal.fish.TropicalFish;
import net.minecraft.world.entity.animal.fish.WaterAnimal;
import net.minecraft.world.entity.animal.fox.Fox;
import net.minecraft.world.entity.animal.frog.Frog;
import net.minecraft.world.entity.animal.frog.Tadpole;
import net.minecraft.world.entity.animal.goat.Goat;
import net.minecraft.world.entity.animal.golem.AbstractGolem;
import net.minecraft.world.entity.animal.golem.CopperGolem;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.animal.golem.SnowGolem;
import net.minecraft.world.entity.animal.happyghast.HappyGhast;
import net.minecraft.world.entity.animal.nautilus.AbstractNautilus;
import net.minecraft.world.entity.animal.nautilus.Nautilus;
import net.minecraft.world.entity.animal.nautilus.ZombieNautilus;
import net.minecraft.world.entity.animal.panda.Panda;
import net.minecraft.world.entity.animal.parrot.Parrot;
import net.minecraft.world.entity.animal.parrot.ShoulderRidingEntity;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.animal.polarbear.PolarBear;
import net.minecraft.world.entity.animal.rabbit.Rabbit;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.animal.sniffer.Sniffer;
import net.minecraft.world.entity.animal.squid.GlowSquid;
import net.minecraft.world.entity.animal.squid.Squid;
import net.minecraft.world.entity.animal.turtle.Turtle;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.ElderGuardian;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Endermite;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.monster.Giant;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.entity.monster.MagmaCube;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.PatrollingMonster;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.monster.Ravager;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.entity.monster.Silverfish;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.entity.monster.Strider;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.entity.monster.Zoglin;
import net.minecraft.world.entity.monster.breeze.Breeze;
import net.minecraft.world.entity.monster.creaking.Creaking;
import net.minecraft.world.entity.monster.hoglin.Hoglin;
import net.minecraft.world.entity.monster.illager.AbstractIllager;
import net.minecraft.world.entity.monster.illager.Evoker;
import net.minecraft.world.entity.monster.illager.Illusioner;
import net.minecraft.world.entity.monster.illager.Pillager;
import net.minecraft.world.entity.monster.illager.SpellcasterIllager;
import net.minecraft.world.entity.monster.illager.Vindicator;
import net.minecraft.world.entity.monster.piglin.AbstractPiglin;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.monster.piglin.PiglinBrute;
import net.minecraft.world.entity.monster.skeleton.AbstractSkeleton;
import net.minecraft.world.entity.monster.skeleton.Bogged;
import net.minecraft.world.entity.monster.skeleton.Parched;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.monster.skeleton.Stray;
import net.minecraft.world.entity.monster.skeleton.WitherSkeleton;
import net.minecraft.world.entity.monster.spider.CaveSpider;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.monster.zombie.Drowned;
import net.minecraft.world.entity.monster.zombie.Husk;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.monster.zombie.ZombieVillager;
import net.minecraft.world.entity.monster.zombie.ZombifiedPiglin;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import org.apache.commons.lang3.math.NumberUtils;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Ageable;
import org.bukkit.entity.Ambient;
import org.bukkit.entity.Animals;
import org.bukkit.entity.ChestedHorse;
import org.bukkit.entity.Creature;
import org.bukkit.entity.Enderman;
import org.bukkit.entity.Fish;
import org.bukkit.entity.Golem;
import org.bukkit.entity.Illager;
import org.bukkit.entity.Mob;
import org.bukkit.entity.PigZombie;
import org.bukkit.entity.PiglinAbstract;
import org.bukkit.entity.PufferFish;
import org.bukkit.entity.Raider;
import org.bukkit.entity.Snowman;
import org.bukkit.entity.Spellcaster;
import org.bukkit.entity.Tameable;
import org.bukkit.entity.WaterMob;
import org.bukkit.entity.Wither;

public class MobGoalHelper {
   private static final Map<Class<? extends net.minecraft.world.entity.ai.goal.Goal>, Class<? extends Mob>> GENERIC_TYPE_CACHE = new HashMap<>();
   public static final Map<Class<? extends net.minecraft.world.entity.Mob>, Class<? extends Mob>> BUKKIT_BRIDGE = Util.make(new LinkedHashMap<>(), map -> {
      map.put(net.minecraft.world.entity.Mob.class, Mob.class);
      map.put(AgeableMob.class, Ageable.class);
      map.put(AmbientCreature.class, Ambient.class);
      map.put(Animal.class, Animals.class);
      map.put(Bat.class, org.bukkit.entity.Bat.class);
      map.put(Bee.class, org.bukkit.entity.Bee.class);
      map.put(Blaze.class, org.bukkit.entity.Blaze.class);
      map.put(Cat.class, org.bukkit.entity.Cat.class);
      map.put(CaveSpider.class, org.bukkit.entity.CaveSpider.class);
      map.put(Chicken.class, org.bukkit.entity.Chicken.class);
      map.put(Cod.class, org.bukkit.entity.Cod.class);
      map.put(Cow.class, org.bukkit.entity.Cow.class);
      map.put(PathfinderMob.class, Creature.class);
      map.put(Creeper.class, org.bukkit.entity.Creeper.class);
      map.put(Dolphin.class, org.bukkit.entity.Dolphin.class);
      map.put(Drowned.class, org.bukkit.entity.Drowned.class);
      map.put(EnderDragon.class, org.bukkit.entity.EnderDragon.class);
      map.put(EnderMan.class, Enderman.class);
      map.put(Endermite.class, org.bukkit.entity.Endermite.class);
      map.put(Evoker.class, org.bukkit.entity.Evoker.class);
      map.put(AbstractFish.class, Fish.class);
      map.put(AbstractSchoolingFish.class, SchoolableFish.class);
      map.put(Fox.class, org.bukkit.entity.Fox.class);
      map.put(Ghast.class, org.bukkit.entity.Ghast.class);
      map.put(Giant.class, org.bukkit.entity.Giant.class);
      map.put(AbstractGolem.class, Golem.class);
      map.put(Guardian.class, org.bukkit.entity.Guardian.class);
      map.put(ElderGuardian.class, org.bukkit.entity.ElderGuardian.class);
      map.put(Horse.class, org.bukkit.entity.Horse.class);
      map.put(AbstractHorse.class, org.bukkit.entity.AbstractHorse.class);
      map.put(AbstractChestedHorse.class, ChestedHorse.class);
      map.put(Donkey.class, org.bukkit.entity.Donkey.class);
      map.put(Mule.class, org.bukkit.entity.Mule.class);
      map.put(SkeletonHorse.class, org.bukkit.entity.SkeletonHorse.class);
      map.put(ZombieHorse.class, org.bukkit.entity.ZombieHorse.class);
      map.put(Camel.class, org.bukkit.entity.Camel.class);
      map.put(AbstractIllager.class, Illager.class);
      map.put(Illusioner.class, org.bukkit.entity.Illusioner.class);
      map.put(SpellcasterIllager.class, Spellcaster.class);
      map.put(IronGolem.class, org.bukkit.entity.IronGolem.class);
      map.put(Llama.class, org.bukkit.entity.Llama.class);
      map.put(TraderLlama.class, org.bukkit.entity.TraderLlama.class);
      map.put(MagmaCube.class, org.bukkit.entity.MagmaCube.class);
      map.put(Monster.class, org.bukkit.entity.Monster.class);
      map.put(PatrollingMonster.class, Raider.class);
      map.put(MushroomCow.class, org.bukkit.entity.MushroomCow.class);
      map.put(Ocelot.class, org.bukkit.entity.Ocelot.class);
      map.put(Panda.class, org.bukkit.entity.Panda.class);
      map.put(Parrot.class, org.bukkit.entity.Parrot.class);
      map.put(ShoulderRidingEntity.class, org.bukkit.entity.Parrot.class);
      map.put(Phantom.class, org.bukkit.entity.Phantom.class);
      map.put(Pig.class, org.bukkit.entity.Pig.class);
      map.put(ZombifiedPiglin.class, PigZombie.class);
      map.put(Pillager.class, org.bukkit.entity.Pillager.class);
      map.put(PolarBear.class, org.bukkit.entity.PolarBear.class);
      map.put(Pufferfish.class, PufferFish.class);
      map.put(Rabbit.class, org.bukkit.entity.Rabbit.class);
      map.put(net.minecraft.world.entity.raid.Raider.class, Raider.class);
      map.put(Ravager.class, org.bukkit.entity.Ravager.class);
      map.put(Salmon.class, org.bukkit.entity.Salmon.class);
      map.put(Sheep.class, org.bukkit.entity.Sheep.class);
      map.put(Shulker.class, org.bukkit.entity.Shulker.class);
      map.put(Silverfish.class, org.bukkit.entity.Silverfish.class);
      map.put(Skeleton.class, org.bukkit.entity.Skeleton.class);
      map.put(AbstractSkeleton.class, org.bukkit.entity.AbstractSkeleton.class);
      map.put(Stray.class, org.bukkit.entity.Stray.class);
      map.put(WitherSkeleton.class, org.bukkit.entity.WitherSkeleton.class);
      map.put(Slime.class, org.bukkit.entity.Slime.class);
      map.put(SnowGolem.class, Snowman.class);
      map.put(Spider.class, org.bukkit.entity.Spider.class);
      map.put(Squid.class, org.bukkit.entity.Squid.class);
      map.put(TamableAnimal.class, Tameable.class);
      map.put(TropicalFish.class, org.bukkit.entity.TropicalFish.class);
      map.put(Turtle.class, org.bukkit.entity.Turtle.class);
      map.put(Vex.class, org.bukkit.entity.Vex.class);
      map.put(Villager.class, org.bukkit.entity.Villager.class);
      map.put(AbstractVillager.class, org.bukkit.entity.AbstractVillager.class);
      map.put(WanderingTrader.class, org.bukkit.entity.WanderingTrader.class);
      map.put(Vindicator.class, org.bukkit.entity.Vindicator.class);
      map.put(WaterAnimal.class, WaterMob.class);
      map.put(Witch.class, org.bukkit.entity.Witch.class);
      map.put(WitherBoss.class, Wither.class);
      map.put(Wolf.class, org.bukkit.entity.Wolf.class);
      map.put(Zombie.class, org.bukkit.entity.Zombie.class);
      map.put(Husk.class, org.bukkit.entity.Husk.class);
      map.put(ZombieVillager.class, org.bukkit.entity.ZombieVillager.class);
      map.put(Hoglin.class, org.bukkit.entity.Hoglin.class);
      map.put(Piglin.class, org.bukkit.entity.Piglin.class);
      map.put(AbstractPiglin.class, PiglinAbstract.class);
      map.put(PiglinBrute.class, org.bukkit.entity.PiglinBrute.class);
      map.put(Strider.class, org.bukkit.entity.Strider.class);
      map.put(Zoglin.class, org.bukkit.entity.Zoglin.class);
      map.put(GlowSquid.class, org.bukkit.entity.GlowSquid.class);
      map.put(Axolotl.class, org.bukkit.entity.Axolotl.class);
      map.put(Goat.class, org.bukkit.entity.Goat.class);
      map.put(Frog.class, org.bukkit.entity.Frog.class);
      map.put(Tadpole.class, org.bukkit.entity.Tadpole.class);
      map.put(Warden.class, org.bukkit.entity.Warden.class);
      map.put(Allay.class, org.bukkit.entity.Allay.class);
      map.put(Sniffer.class, org.bukkit.entity.Sniffer.class);
      map.put(Breeze.class, org.bukkit.entity.Breeze.class);
      map.put(Armadillo.class, org.bukkit.entity.Armadillo.class);
      map.put(Bogged.class, org.bukkit.entity.Bogged.class);
      map.put(Creaking.class, org.bukkit.entity.Creaking.class);
      map.put(AgeableWaterCreature.class, org.bukkit.entity.Squid.class);
      map.put(AbstractCow.class, org.bukkit.entity.AbstractCow.class);
      map.put(HappyGhast.class, org.bukkit.entity.HappyGhast.class);
      map.put(CopperGolem.class, org.bukkit.entity.CopperGolem.class);
      map.put(AbstractNautilus.class, org.bukkit.entity.AbstractNautilus.class);
      map.put(Nautilus.class, org.bukkit.entity.Nautilus.class);
      map.put(ZombieNautilus.class, org.bukkit.entity.ZombieNautilus.class);
      map.put(CamelHusk.class, org.bukkit.entity.CamelHusk.class);
      map.put(Parched.class, org.bukkit.entity.Parched.class);
   });
   private static final Map<String, String> RENAMES = Util.make(new HashMap<>(), map -> {
      map.put("AbstractSkeleton$1", "AbstractSkeletonMelee");
      map.put("TraderLlama$TraderLlamaDefendWanderingTraderGoal", "TraderLlamaDefendWanderingTraderGoal");
      map.put("AbstractIllager$RaiderOpenDoorGoal", "RaiderOpenDoorGoal");
   });
   private static final Set<Class<? extends Mob>> NO_SPECIFIER = Set.of(
      Mob.class, Creature.class, Animals.class, RangedEntity.class, Tameable.class, org.bukkit.entity.Monster.class, PufferFish.class
   );
   private static final Int2BooleanFunction[] VISIBILITY_SEARCH_STEP = new Int2BooleanFunction[]{
      Modifier::isPublic, Modifier::isProtected, mod -> (mod & 7) == 0, Modifier::isPrivate
   };
   private static final Comparator<Constructor<?>> VISIBILITY_ORDER = Comparator.comparingInt(constructor -> {
      int mod = constructor.getModifiers();

      for (int i = 0; i < VISIBILITY_SEARCH_STEP.length; i++) {
         Int2BooleanFunction visibility = VISIBILITY_SEARCH_STEP[i];
         if (visibility.test(mod)) {
            return i;
         }
      }

      throw new UnsupportedOperationException("Unknown visibility: " + mod);
   });

   private static String getPathName(Class<? extends Mob> type, Class<?> holderClass, String name) {
      String pathName = name.substring(name.lastIndexOf(46) + 1);
      boolean needRename = false;
      int firstInnerDelimiter = pathName.indexOf(36);
      if (firstInnerDelimiter != -1) {
         String innerClassNames = pathName.substring(firstInnerDelimiter + 1);

         for (String innerClassName : innerClassNames.split("\\$")) {
            if (NumberUtils.isDigits(innerClassName)) {
               needRename = true;
               break;
            }
         }

         if (!needRename && !RENAMES.containsKey(pathName)) {
            pathName = innerClassNames;
         }
      }

      if (!RENAMES.containsKey(pathName)) {
         if (needRename) {
            throw new IllegalStateException("need to map " + name + " (" + pathName + ")");
         }

         String prefix = null;
         if (!NO_SPECIFIER.contains(type)) {
            prefix = type.getSimpleName();
         } else if (!net.minecraft.world.entity.Mob.class.isAssignableFrom(holderClass)) {
            prefix = holderClass.getSimpleName();
         }

         if (prefix != null && !pathName.startsWith(prefix)) {
            pathName = prefix + pathName;
         }
      } else {
         pathName = RENAMES.get(pathName);
      }

      pathName = pathName.replace("TargetGoal", "");
      pathName = pathName.replace("Goal", "");
      pathName = pathName.replace("Abstract", "");
      return CaseFormat.UPPER_CAMEL.to(CaseFormat.LOWER_UNDERSCORE, pathName);
   }

   public static EnumSet<GoalType> vanillaToPaper(net.minecraft.world.entity.ai.goal.Goal goal) {
      EnumSet<GoalType> goals = EnumSet.noneOf(GoalType.class);

      for (GoalType type : GoalType.values()) {
         if (goal.hasFlag(paperToVanilla(type))) {
            goals.add(type);
         }
      }

      return goals;
   }

   public static GoalType vanillaToPaper(net.minecraft.world.entity.ai.goal.Goal.Flag type) {
      return switch (type) {
         case MOVE -> GoalType.MOVE;
         case LOOK -> GoalType.LOOK;
         case JUMP -> GoalType.JUMP;
         case UNKNOWN_BEHAVIOR -> GoalType.UNKNOWN_BEHAVIOR;
         case TARGET -> GoalType.TARGET;
      };
   }

   public static EnumSet<net.minecraft.world.entity.ai.goal.Goal.Flag> paperToVanilla(EnumSet<GoalType> types) {
      EnumSet<net.minecraft.world.entity.ai.goal.Goal.Flag> goals = EnumSet.noneOf(net.minecraft.world.entity.ai.goal.Goal.Flag.class);

      for (GoalType type : types) {
         goals.add(paperToVanilla(type));
      }

      return goals;
   }

   public static net.minecraft.world.entity.ai.goal.Goal.Flag paperToVanilla(GoalType type) {
      return switch (type) {
         case MOVE -> net.minecraft.world.entity.ai.goal.Goal.Flag.MOVE;
         case LOOK -> net.minecraft.world.entity.ai.goal.Goal.Flag.LOOK;
         case JUMP -> net.minecraft.world.entity.ai.goal.Goal.Flag.JUMP;
         case UNKNOWN_BEHAVIOR -> net.minecraft.world.entity.ai.goal.Goal.Flag.UNKNOWN_BEHAVIOR;
         case TARGET -> net.minecraft.world.entity.ai.goal.Goal.Flag.TARGET;
      };
   }

   public static <T extends Mob> GoalKey<T> getKey(Class<? extends net.minecraft.world.entity.ai.goal.Goal> goalClass) {
      Class<T> type = getGenericType(goalClass);
      String name = goalClass.getName();
      if (MappingEnvironment.reobf()) {
         name = ObfHelper.INSTANCE.deobfClassName(name);
      }

      Class<?> holderClass = getTopLevelClass(goalClass);
      name = getPathName(type, holderClass, name);
      return GoalKey.of(type, NamespacedKey.minecraft(name));
   }

   private static <T extends Mob> Class<T> getGenericType(Class<? extends net.minecraft.world.entity.ai.goal.Goal> goalClass) {
      return (Class<T>)GENERIC_TYPE_CACHE.computeIfAbsent(goalClass, key -> {
         Constructor<?>[] constructors = key.getDeclaredConstructors();
         Arrays.sort(constructors, VISIBILITY_ORDER);

         for (Constructor<?> constructor : constructors) {
            for (Class<?> paramType : constructor.getParameterTypes()) {
               if (net.minecraft.world.entity.Mob.class.isAssignableFrom(paramType)) {
                  return toBukkitClass((Class<? extends net.minecraft.world.entity.Mob>)paramType);
               }

               if (RangedAttackMob.class.isAssignableFrom(paramType)) {
                  return RangedEntity.class;
               }
            }
         }

         throw new RuntimeException("Can't figure out applicable entity for mob goal " + goalClass);
      });
   }

   private static Class<?> getTopLevelClass(Class<?> clazz) {
      Class<?> topLevelClass = clazz;
      Class<?> upperClass = clazz;

      while (true) {
         upperClass = upperClass.getEnclosingClass();
         if (upperClass == null) {
            return topLevelClass;
         }

         topLevelClass = upperClass;
      }
   }

   public static Class<? extends Mob> toBukkitClass(Class<? extends net.minecraft.world.entity.Mob> internalClass) {
      Class<? extends Mob> bukkitClass = BUKKIT_BRIDGE.get(internalClass);
      if (bukkitClass == null) {
         throw new RuntimeException("Can't figure out applicable bukkit entity for internal entity " + internalClass);
      } else {
         return bukkitClass;
      }
   }
}
