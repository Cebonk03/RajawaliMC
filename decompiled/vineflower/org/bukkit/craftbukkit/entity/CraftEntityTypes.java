package org.bukkit.craftbukkit.entity;

import com.google.common.base.Preconditions;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.entity.decoration.LeashFenceKnotEntity;
import net.minecraft.world.entity.decoration.painting.Painting;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.projectile.EyeOfEnder;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.entity.projectile.hurtingprojectile.AbstractHurtingProjectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEgg;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownLingeringPotion;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownSplashPotion;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.DiodeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.block.BlockFace;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.block.CraftBlock;
import org.bukkit.craftbukkit.entity.boat.CraftAcaciaBoat;
import org.bukkit.craftbukkit.entity.boat.CraftAcaciaChestBoat;
import org.bukkit.craftbukkit.entity.boat.CraftBambooChestRaft;
import org.bukkit.craftbukkit.entity.boat.CraftBambooRaft;
import org.bukkit.craftbukkit.entity.boat.CraftBirchBoat;
import org.bukkit.craftbukkit.entity.boat.CraftBirchChestBoat;
import org.bukkit.craftbukkit.entity.boat.CraftCherryBoat;
import org.bukkit.craftbukkit.entity.boat.CraftCherryChestBoat;
import org.bukkit.craftbukkit.entity.boat.CraftDarkOakBoat;
import org.bukkit.craftbukkit.entity.boat.CraftDarkOakChestBoat;
import org.bukkit.craftbukkit.entity.boat.CraftJungleBoat;
import org.bukkit.craftbukkit.entity.boat.CraftJungleChestBoat;
import org.bukkit.craftbukkit.entity.boat.CraftMangroveBoat;
import org.bukkit.craftbukkit.entity.boat.CraftMangroveChestBoat;
import org.bukkit.craftbukkit.entity.boat.CraftOakBoat;
import org.bukkit.craftbukkit.entity.boat.CraftOakChestBoat;
import org.bukkit.craftbukkit.entity.boat.CraftPaleOakBoat;
import org.bukkit.craftbukkit.entity.boat.CraftPaleOakChestBoat;
import org.bukkit.craftbukkit.entity.boat.CraftSpruceBoat;
import org.bukkit.craftbukkit.entity.boat.CraftSpruceChestBoat;
import org.bukkit.entity.Allay;
import org.bukkit.entity.AreaEffectCloud;
import org.bukkit.entity.Armadillo;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Axolotl;
import org.bukkit.entity.Bat;
import org.bukkit.entity.Bee;
import org.bukkit.entity.Blaze;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Bogged;
import org.bukkit.entity.Breeze;
import org.bukkit.entity.BreezeWindCharge;
import org.bukkit.entity.Camel;
import org.bukkit.entity.CamelHusk;
import org.bukkit.entity.Cat;
import org.bukkit.entity.CaveSpider;
import org.bukkit.entity.Chicken;
import org.bukkit.entity.Cod;
import org.bukkit.entity.CopperGolem;
import org.bukkit.entity.Cow;
import org.bukkit.entity.Creaking;
import org.bukkit.entity.Creeper;
import org.bukkit.entity.Dolphin;
import org.bukkit.entity.Donkey;
import org.bukkit.entity.DragonFireball;
import org.bukkit.entity.Drowned;
import org.bukkit.entity.Egg;
import org.bukkit.entity.ElderGuardian;
import org.bukkit.entity.EnderCrystal;
import org.bukkit.entity.EnderPearl;
import org.bukkit.entity.EnderSignal;
import org.bukkit.entity.Enderman;
import org.bukkit.entity.Endermite;
import org.bukkit.entity.Evoker;
import org.bukkit.entity.EvokerFangs;
import org.bukkit.entity.ExperienceOrb;
import org.bukkit.entity.FallingBlock;
import org.bukkit.entity.Firework;
import org.bukkit.entity.FishHook;
import org.bukkit.entity.Fox;
import org.bukkit.entity.Frog;
import org.bukkit.entity.Ghast;
import org.bukkit.entity.Giant;
import org.bukkit.entity.GlowItemFrame;
import org.bukkit.entity.GlowSquid;
import org.bukkit.entity.Goat;
import org.bukkit.entity.Guardian;
import org.bukkit.entity.Hanging;
import org.bukkit.entity.HappyGhast;
import org.bukkit.entity.Hoglin;
import org.bukkit.entity.Horse;
import org.bukkit.entity.Husk;
import org.bukkit.entity.Illusioner;
import org.bukkit.entity.Interaction;
import org.bukkit.entity.IronGolem;
import org.bukkit.entity.Item;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.LargeFireball;
import org.bukkit.entity.LeashHitch;
import org.bukkit.entity.LightningStrike;
import org.bukkit.entity.LingeringPotion;
import org.bukkit.entity.Llama;
import org.bukkit.entity.LlamaSpit;
import org.bukkit.entity.MagmaCube;
import org.bukkit.entity.Mannequin;
import org.bukkit.entity.Marker;
import org.bukkit.entity.Mule;
import org.bukkit.entity.MushroomCow;
import org.bukkit.entity.Nautilus;
import org.bukkit.entity.Ocelot;
import org.bukkit.entity.OminousItemSpawner;
import org.bukkit.entity.Panda;
import org.bukkit.entity.Parched;
import org.bukkit.entity.Parrot;
import org.bukkit.entity.Phantom;
import org.bukkit.entity.Pig;
import org.bukkit.entity.PigZombie;
import org.bukkit.entity.Piglin;
import org.bukkit.entity.PiglinBrute;
import org.bukkit.entity.Pillager;
import org.bukkit.entity.Player;
import org.bukkit.entity.PolarBear;
import org.bukkit.entity.PufferFish;
import org.bukkit.entity.Rabbit;
import org.bukkit.entity.Ravager;
import org.bukkit.entity.Salmon;
import org.bukkit.entity.Sheep;
import org.bukkit.entity.Shulker;
import org.bukkit.entity.ShulkerBullet;
import org.bukkit.entity.Silverfish;
import org.bukkit.entity.Skeleton;
import org.bukkit.entity.SkeletonHorse;
import org.bukkit.entity.Slime;
import org.bukkit.entity.SmallFireball;
import org.bukkit.entity.Sniffer;
import org.bukkit.entity.Snowball;
import org.bukkit.entity.Snowman;
import org.bukkit.entity.SpectralArrow;
import org.bukkit.entity.Spider;
import org.bukkit.entity.SplashPotion;
import org.bukkit.entity.Squid;
import org.bukkit.entity.Stray;
import org.bukkit.entity.Strider;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.entity.Tadpole;
import org.bukkit.entity.TextDisplay;
import org.bukkit.entity.ThrownExpBottle;
import org.bukkit.entity.TraderLlama;
import org.bukkit.entity.Trident;
import org.bukkit.entity.TropicalFish;
import org.bukkit.entity.Turtle;
import org.bukkit.entity.Vex;
import org.bukkit.entity.Villager;
import org.bukkit.entity.Vindicator;
import org.bukkit.entity.WanderingTrader;
import org.bukkit.entity.Warden;
import org.bukkit.entity.WindCharge;
import org.bukkit.entity.Witch;
import org.bukkit.entity.Wither;
import org.bukkit.entity.WitherSkeleton;
import org.bukkit.entity.WitherSkull;
import org.bukkit.entity.Wolf;
import org.bukkit.entity.Zoglin;
import org.bukkit.entity.Zombie;
import org.bukkit.entity.ZombieHorse;
import org.bukkit.entity.ZombieNautilus;
import org.bukkit.entity.ZombieVillager;
import org.bukkit.entity.boat.AcaciaBoat;
import org.bukkit.entity.boat.AcaciaChestBoat;
import org.bukkit.entity.boat.BambooChestRaft;
import org.bukkit.entity.boat.BambooRaft;
import org.bukkit.entity.boat.BirchBoat;
import org.bukkit.entity.boat.BirchChestBoat;
import org.bukkit.entity.boat.CherryBoat;
import org.bukkit.entity.boat.CherryChestBoat;
import org.bukkit.entity.boat.DarkOakBoat;
import org.bukkit.entity.boat.DarkOakChestBoat;
import org.bukkit.entity.boat.JungleBoat;
import org.bukkit.entity.boat.JungleChestBoat;
import org.bukkit.entity.boat.MangroveBoat;
import org.bukkit.entity.boat.MangroveChestBoat;
import org.bukkit.entity.boat.OakBoat;
import org.bukkit.entity.boat.OakChestBoat;
import org.bukkit.entity.boat.PaleOakBoat;
import org.bukkit.entity.boat.PaleOakChestBoat;
import org.bukkit.entity.boat.SpruceBoat;
import org.bukkit.entity.boat.SpruceChestBoat;
import org.bukkit.entity.minecart.CommandMinecart;
import org.bukkit.entity.minecart.ExplosiveMinecart;
import org.bukkit.entity.minecart.HopperMinecart;
import org.bukkit.entity.minecart.PoweredMinecart;
import org.bukkit.entity.minecart.RideableMinecart;
import org.bukkit.entity.minecart.SpawnerMinecart;
import org.bukkit.entity.minecart.StorageMinecart;
import org.bukkit.util.Vector;

public final class CraftEntityTypes {
   private static final BiConsumer<CraftEntityTypes.SpawnData, Entity> POS = (spawnData, entity) -> entity.setPos(spawnData.x(), spawnData.y(), spawnData.z());
   private static final BiConsumer<CraftEntityTypes.SpawnData, Entity> ABS_MOVE = (spawnData, entity) -> {
      entity.absSnapTo(spawnData.x(), spawnData.y(), spawnData.z(), spawnData.yaw(), spawnData.pitch());
      entity.setYHeadRot(spawnData.yaw());
   };
   private static final BiConsumer<CraftEntityTypes.SpawnData, Entity> MOVE = (spawnData, entity) -> entity.snapTo(
      spawnData.x(), spawnData.y(), spawnData.z(), spawnData.yaw(), spawnData.pitch()
   );
   private static final BiConsumer<CraftEntityTypes.SpawnData, Entity> MOVE_EMPTY_ROT = (spawnData, entity) -> entity.snapTo(
      spawnData.x(), spawnData.y(), spawnData.z(), 0.0F, 0.0F
   );
   private static final BiConsumer<CraftEntityTypes.SpawnData, AbstractHurtingProjectile> DIRECTION = (spawnData, entity) -> {
      Vector direction = spawnData.location().getDirection();
      entity.assignDirectionalMovement(new Vec3(direction.getX(), direction.getY(), direction.getZ()), 1.0);
   };
   private static final BiConsumer<CraftEntityTypes.SpawnData, Entity> ROT = (spawnData, entity) -> entity.setRot(spawnData.yaw(), spawnData.pitch());
   private static final BiConsumer<CraftEntityTypes.SpawnData, Entity> CLEAR_MOVE_IF_NOT_RANDOMIZED = (spawnData, entity) -> {
      if (!spawnData.randomizeData()) {
         entity.setDeltaMovement(Vec3.ZERO);
      }
   };
   private static final Map<Class<?>, CraftEntityTypes.EntityTypeData<?, ?>> CLASS_TYPE_DATA = new HashMap<>();
   private static final Map<org.bukkit.entity.EntityType, CraftEntityTypes.EntityTypeData<?, ?>> ENTITY_TYPE_DATA = new HashMap<>();

   private static void register(CraftEntityTypes.EntityTypeData<?, ?> typeData) {
      CraftEntityTypes.EntityTypeData<?, ?> other = CLASS_TYPE_DATA.put(typeData.entityClass(), typeData);
      if (other != null) {
         Bukkit.getLogger()
            .warning(
               String.format(
                  "Found multiple entity type data for class %s, replacing '%s' with new value '%s'", typeData.entityClass().getName(), other, typeData
               )
            );
      }

      other = ENTITY_TYPE_DATA.put(typeData.entityType(), typeData);
      if (other != null) {
         Bukkit.getLogger()
            .warning(
               String.format(
                  "Found multiple entity type data for entity type %s, replacing '%s' with new value '%s'", typeData.entityType().getKey(), other, typeData
               )
            );
      }
   }

   private static <R extends Entity> Function<CraftEntityTypes.SpawnData, R> fromEntityType(EntityType<R> entityTypes) {
      return spawnData -> entityTypes.create(spawnData.minecraftWorld(), EntitySpawnReason.COMMAND);
   }

   private static <R extends LivingEntity> Function<CraftEntityTypes.SpawnData, R> createLiving(EntityType<R> entityTypes) {
      return combine(fromEntityType(entityTypes), ABS_MOVE);
   }

   private static <R extends AbstractHurtingProjectile> Function<CraftEntityTypes.SpawnData, R> createFireball(EntityType<R> entityTypes) {
      return combine(createAndMove(entityTypes), DIRECTION);
   }

   private static <R extends AbstractMinecart> Function<CraftEntityTypes.SpawnData, R> createMinecart(EntityType<R> entityTypes) {
      return spawnData -> spawnData.normalWorld()
         ? AbstractMinecart.createMinecart(
            spawnData.minecraftWorld(), spawnData.x(), spawnData.y(), spawnData.z(), entityTypes, EntitySpawnReason.TRIGGERED, ItemStack.EMPTY, null
         )
         : combine(fromEntityType(entityTypes), (spawnData2, entity) -> entity.setInitialPos(spawnData.x(), spawnData.y(), spawnData.z())).apply(spawnData);
   }

   private static <R extends Entity> Function<CraftEntityTypes.SpawnData, R> createAndMove(EntityType<R> entityTypes) {
      return combine(fromEntityType(entityTypes), MOVE);
   }

   private static <R extends Entity> Function<CraftEntityTypes.SpawnData, R> createAndMoveEmptyRot(EntityType<R> entityTypes) {
      return combine(fromEntityType(entityTypes), MOVE_EMPTY_ROT);
   }

   private static <R extends Entity> Function<CraftEntityTypes.SpawnData, R> createAndSetPos(EntityType<R> entityTypes) {
      return combine(fromEntityType(entityTypes), POS);
   }

   private static <E extends Hanging, R extends HangingEntity> Function<CraftEntityTypes.SpawnData, R> createHanging(
      Class<E> clazz, BiFunction<CraftEntityTypes.SpawnData, CraftEntityTypes.HangingData, R> spawnFunction
   ) {
      return spawnData -> {
         boolean randomizeData = spawnData.randomizeData();
         BlockFace face = BlockFace.SELF;
         BlockFace[] faces = new BlockFace[]{BlockFace.EAST, BlockFace.NORTH, BlockFace.WEST, BlockFace.SOUTH};
         int width = 16;
         int height = 16;
         if (ItemFrame.class.isAssignableFrom(clazz)) {
            width = 12;
            height = 12;
            faces = new BlockFace[]{BlockFace.EAST, BlockFace.NORTH, BlockFace.WEST, BlockFace.SOUTH, BlockFace.UP, BlockFace.DOWN};
         }

         BlockPos pos = BlockPos.containing(spawnData.x(), spawnData.y(), spawnData.z());

         for (BlockFace dir : faces) {
            BlockState nmsBlock = spawnData.world().getBlockState(pos.relative(CraftBlock.blockFaceToNotch(dir)));
            if (nmsBlock.isSolid() || DiodeBlock.isDiode(nmsBlock)) {
               boolean taken = false;
               AABB bb = ItemFrame.class.isAssignableFrom(clazz)
                  ? net.minecraft.world.entity.decoration.ItemFrame.createBoundingBoxStatic(pos, CraftBlock.blockFaceToNotch(dir).getOpposite(), false)
                  : Painting.calculateBoundingBoxStatic(pos, CraftBlock.blockFaceToNotch(dir).getOpposite(), width, height);
               if (spawnData.world.noCollision(bb)) {
                  List<Entity> list = spawnData.world().getEntities(null, bb);
                  Iterator<Entity> it = list.iterator();

                  while (!taken && it.hasNext()) {
                     Entity e = it.next();
                     if (e instanceof HangingEntity) {
                        taken = true;
                     }
                  }

                  if (!taken) {
                     face = dir;
                     break;
                  }
               }
            }
         }

         if (face == BlockFace.SELF) {
            face = BlockFace.SOUTH;
            randomizeData = false;
         }

         Direction dir = CraftBlock.blockFaceToNotch(face).getOpposite();
         return spawnFunction.apply(spawnData, new CraftEntityTypes.HangingData(randomizeData, pos, dir));
      };
   }

   private static <T, R> Function<T, R> combine(Function<T, R> before, BiConsumer<T, ? super R> after) {
      return t -> {
         R r = before.apply(t);
         after.accept(t, r);
         return r;
      };
   }

   public static <E extends org.bukkit.entity.Entity, M extends Entity> CraftEntityTypes.EntityTypeData<E, M> getEntityTypeData(
      org.bukkit.entity.EntityType entityType
   ) {
      return (CraftEntityTypes.EntityTypeData<E, M>)ENTITY_TYPE_DATA.get(entityType);
   }

   public static <E extends org.bukkit.entity.Entity, M extends Entity> CraftEntityTypes.EntityTypeData<E, M> getEntityTypeData(Class<E> entityClass) {
      return (CraftEntityTypes.EntityTypeData<E, M>)CLASS_TYPE_DATA.get(entityClass);
   }

   private CraftEntityTypes() {
   }

   static {
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.ELDER_GUARDIAN, ElderGuardian.class, CraftElderGuardian::new, createLiving(EntityType.ELDER_GUARDIAN)
         )
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.WITHER_SKELETON, WitherSkeleton.class, CraftWitherSkeleton::new, createLiving(EntityType.WITHER_SKELETON)
         )
      );
      register(new CraftEntityTypes.EntityTypeData<>(org.bukkit.entity.EntityType.STRAY, Stray.class, CraftStray::new, createLiving(EntityType.STRAY)));
      register(new CraftEntityTypes.EntityTypeData<>(org.bukkit.entity.EntityType.BOGGED, Bogged.class, CraftBogged::new, createLiving(EntityType.BOGGED)));
      register(new CraftEntityTypes.EntityTypeData<>(org.bukkit.entity.EntityType.HUSK, Husk.class, CraftHusk::new, createLiving(EntityType.HUSK)));
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.ZOMBIE_VILLAGER, ZombieVillager.class, CraftVillagerZombie::new, createLiving(EntityType.ZOMBIE_VILLAGER)
         )
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.SKELETON_HORSE, SkeletonHorse.class, CraftSkeletonHorse::new, createLiving(EntityType.SKELETON_HORSE)
         )
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.ZOMBIE_HORSE, ZombieHorse.class, CraftZombieHorse::new, createLiving(EntityType.ZOMBIE_HORSE)
         )
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.ARMOR_STAND, ArmorStand.class, CraftArmorStand::new, createLiving(EntityType.ARMOR_STAND)
         )
      );
      register(new CraftEntityTypes.EntityTypeData<>(org.bukkit.entity.EntityType.DONKEY, Donkey.class, CraftDonkey::new, createLiving(EntityType.DONKEY)));
      register(new CraftEntityTypes.EntityTypeData<>(org.bukkit.entity.EntityType.MULE, Mule.class, CraftMule::new, createLiving(EntityType.MULE)));
      register(new CraftEntityTypes.EntityTypeData<>(org.bukkit.entity.EntityType.EVOKER, Evoker.class, CraftEvoker::new, createLiving(EntityType.EVOKER)));
      register(new CraftEntityTypes.EntityTypeData<>(org.bukkit.entity.EntityType.VEX, Vex.class, CraftVex::new, createLiving(EntityType.VEX)));
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.VINDICATOR, Vindicator.class, CraftVindicator::new, createLiving(EntityType.VINDICATOR)
         )
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.ILLUSIONER, Illusioner.class, CraftIllusioner::new, createLiving(EntityType.ILLUSIONER)
         )
      );
      register(new CraftEntityTypes.EntityTypeData<>(org.bukkit.entity.EntityType.CREEPER, Creeper.class, CraftCreeper::new, createLiving(EntityType.CREEPER)));
      register(
         new CraftEntityTypes.EntityTypeData<>(org.bukkit.entity.EntityType.SKELETON, Skeleton.class, CraftSkeleton::new, createLiving(EntityType.SKELETON))
      );
      register(new CraftEntityTypes.EntityTypeData<>(org.bukkit.entity.EntityType.SPIDER, Spider.class, CraftSpider::new, createLiving(EntityType.SPIDER)));
      register(new CraftEntityTypes.EntityTypeData<>(org.bukkit.entity.EntityType.GIANT, Giant.class, CraftGiant::new, createLiving(EntityType.GIANT)));
      register(new CraftEntityTypes.EntityTypeData<>(org.bukkit.entity.EntityType.ZOMBIE, Zombie.class, CraftZombie::new, createLiving(EntityType.ZOMBIE)));
      register(new CraftEntityTypes.EntityTypeData<>(org.bukkit.entity.EntityType.SLIME, Slime.class, CraftSlime::new, createLiving(EntityType.SLIME)));
      register(new CraftEntityTypes.EntityTypeData<>(org.bukkit.entity.EntityType.GHAST, Ghast.class, CraftGhast::new, createLiving(EntityType.GHAST)));
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.ZOMBIFIED_PIGLIN, PigZombie.class, CraftPigZombie::new, createLiving(EntityType.ZOMBIFIED_PIGLIN)
         )
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(org.bukkit.entity.EntityType.ENDERMAN, Enderman.class, CraftEnderman::new, createLiving(EntityType.ENDERMAN))
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.CAVE_SPIDER, CaveSpider.class, CraftCaveSpider::new, createLiving(EntityType.CAVE_SPIDER)
         )
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.SILVERFISH, Silverfish.class, CraftSilverfish::new, createLiving(EntityType.SILVERFISH)
         )
      );
      register(new CraftEntityTypes.EntityTypeData<>(org.bukkit.entity.EntityType.BLAZE, Blaze.class, CraftBlaze::new, createLiving(EntityType.BLAZE)));
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.MAGMA_CUBE, MagmaCube.class, CraftMagmaCube::new, createLiving(EntityType.MAGMA_CUBE)
         )
      );
      register(new CraftEntityTypes.EntityTypeData<>(org.bukkit.entity.EntityType.WITHER, Wither.class, CraftWither::new, createLiving(EntityType.WITHER)));
      register(new CraftEntityTypes.EntityTypeData<>(org.bukkit.entity.EntityType.BAT, Bat.class, CraftBat::new, createLiving(EntityType.BAT)));
      register(new CraftEntityTypes.EntityTypeData<>(org.bukkit.entity.EntityType.WITCH, Witch.class, CraftWitch::new, createLiving(EntityType.WITCH)));
      register(
         new CraftEntityTypes.EntityTypeData<>(org.bukkit.entity.EntityType.ENDERMITE, Endermite.class, CraftEndermite::new, createLiving(EntityType.ENDERMITE))
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(org.bukkit.entity.EntityType.GUARDIAN, Guardian.class, CraftGuardian::new, createLiving(EntityType.GUARDIAN))
      );
      register(new CraftEntityTypes.EntityTypeData<>(org.bukkit.entity.EntityType.SHULKER, Shulker.class, CraftShulker::new, createLiving(EntityType.SHULKER)));
      register(new CraftEntityTypes.EntityTypeData<>(org.bukkit.entity.EntityType.PIG, Pig.class, CraftPig::new, createLiving(EntityType.PIG)));
      register(new CraftEntityTypes.EntityTypeData<>(org.bukkit.entity.EntityType.SHEEP, Sheep.class, CraftSheep::new, createLiving(EntityType.SHEEP)));
      register(new CraftEntityTypes.EntityTypeData<>(org.bukkit.entity.EntityType.COW, Cow.class, CraftCow::new, createLiving(EntityType.COW)));
      register(new CraftEntityTypes.EntityTypeData<>(org.bukkit.entity.EntityType.CHICKEN, Chicken.class, CraftChicken::new, createLiving(EntityType.CHICKEN)));
      register(new CraftEntityTypes.EntityTypeData<>(org.bukkit.entity.EntityType.SQUID, Squid.class, CraftSquid::new, createLiving(EntityType.SQUID)));
      register(new CraftEntityTypes.EntityTypeData<>(org.bukkit.entity.EntityType.WOLF, Wolf.class, CraftWolf::new, createLiving(EntityType.WOLF)));
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.MOOSHROOM, MushroomCow.class, CraftMushroomCow::new, createLiving(EntityType.MOOSHROOM)
         )
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(org.bukkit.entity.EntityType.SNOW_GOLEM, Snowman.class, CraftSnowman::new, createLiving(EntityType.SNOW_GOLEM))
      );
      register(new CraftEntityTypes.EntityTypeData<>(org.bukkit.entity.EntityType.OCELOT, Ocelot.class, CraftOcelot::new, createLiving(EntityType.OCELOT)));
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.IRON_GOLEM, IronGolem.class, CraftIronGolem::new, createLiving(EntityType.IRON_GOLEM)
         )
      );
      register(new CraftEntityTypes.EntityTypeData<>(org.bukkit.entity.EntityType.HORSE, Horse.class, CraftHorse::new, createLiving(EntityType.HORSE)));
      register(new CraftEntityTypes.EntityTypeData<>(org.bukkit.entity.EntityType.RABBIT, Rabbit.class, CraftRabbit::new, createLiving(EntityType.RABBIT)));
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.POLAR_BEAR, PolarBear.class, CraftPolarBear::new, createLiving(EntityType.POLAR_BEAR)
         )
      );
      register(new CraftEntityTypes.EntityTypeData<>(org.bukkit.entity.EntityType.LLAMA, Llama.class, CraftLlama::new, createLiving(EntityType.LLAMA)));
      register(new CraftEntityTypes.EntityTypeData<>(org.bukkit.entity.EntityType.PARROT, Parrot.class, CraftParrot::new, createLiving(EntityType.PARROT)));
      register(
         new CraftEntityTypes.EntityTypeData<>(org.bukkit.entity.EntityType.VILLAGER, Villager.class, CraftVillager::new, createLiving(EntityType.VILLAGER))
      );
      register(new CraftEntityTypes.EntityTypeData<>(org.bukkit.entity.EntityType.TURTLE, Turtle.class, CraftTurtle::new, createLiving(EntityType.TURTLE)));
      register(new CraftEntityTypes.EntityTypeData<>(org.bukkit.entity.EntityType.PHANTOM, Phantom.class, CraftPhantom::new, createLiving(EntityType.PHANTOM)));
      register(new CraftEntityTypes.EntityTypeData<>(org.bukkit.entity.EntityType.COD, Cod.class, CraftCod::new, createLiving(EntityType.COD)));
      register(new CraftEntityTypes.EntityTypeData<>(org.bukkit.entity.EntityType.SALMON, Salmon.class, CraftSalmon::new, createLiving(EntityType.SALMON)));
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.PUFFERFISH, PufferFish.class, CraftPufferFish::new, createLiving(EntityType.PUFFERFISH)
         )
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.TROPICAL_FISH, TropicalFish.class, CraftTropicalFish::new, createLiving(EntityType.TROPICAL_FISH)
         )
      );
      register(new CraftEntityTypes.EntityTypeData<>(org.bukkit.entity.EntityType.DROWNED, Drowned.class, CraftDrowned::new, createLiving(EntityType.DROWNED)));
      register(new CraftEntityTypes.EntityTypeData<>(org.bukkit.entity.EntityType.DOLPHIN, Dolphin.class, CraftDolphin::new, createLiving(EntityType.DOLPHIN)));
      register(new CraftEntityTypes.EntityTypeData<>(org.bukkit.entity.EntityType.CAT, Cat.class, CraftCat::new, createLiving(EntityType.CAT)));
      register(new CraftEntityTypes.EntityTypeData<>(org.bukkit.entity.EntityType.PANDA, Panda.class, CraftPanda::new, createLiving(EntityType.PANDA)));
      register(
         new CraftEntityTypes.EntityTypeData<>(org.bukkit.entity.EntityType.PILLAGER, Pillager.class, CraftPillager::new, createLiving(EntityType.PILLAGER))
      );
      register(new CraftEntityTypes.EntityTypeData<>(org.bukkit.entity.EntityType.RAVAGER, Ravager.class, CraftRavager::new, createLiving(EntityType.RAVAGER)));
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.TRADER_LLAMA, TraderLlama.class, CraftTraderLlama::new, createLiving(EntityType.TRADER_LLAMA)
         )
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.WANDERING_TRADER, WanderingTrader.class, CraftWanderingTrader::new, createLiving(EntityType.WANDERING_TRADER)
         )
      );
      register(new CraftEntityTypes.EntityTypeData<>(org.bukkit.entity.EntityType.FOX, Fox.class, CraftFox::new, createLiving(EntityType.FOX)));
      register(new CraftEntityTypes.EntityTypeData<>(org.bukkit.entity.EntityType.BEE, Bee.class, CraftBee::new, createLiving(EntityType.BEE)));
      register(new CraftEntityTypes.EntityTypeData<>(org.bukkit.entity.EntityType.HOGLIN, Hoglin.class, CraftHoglin::new, createLiving(EntityType.HOGLIN)));
      register(new CraftEntityTypes.EntityTypeData<>(org.bukkit.entity.EntityType.PIGLIN, Piglin.class, CraftPiglin::new, createLiving(EntityType.PIGLIN)));
      register(new CraftEntityTypes.EntityTypeData<>(org.bukkit.entity.EntityType.STRIDER, Strider.class, CraftStrider::new, createLiving(EntityType.STRIDER)));
      register(new CraftEntityTypes.EntityTypeData<>(org.bukkit.entity.EntityType.ZOGLIN, Zoglin.class, CraftZoglin::new, createLiving(EntityType.ZOGLIN)));
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.PIGLIN_BRUTE, PiglinBrute.class, CraftPiglinBrute::new, createLiving(EntityType.PIGLIN_BRUTE)
         )
      );
      register(new CraftEntityTypes.EntityTypeData<>(org.bukkit.entity.EntityType.AXOLOTL, Axolotl.class, CraftAxolotl::new, createLiving(EntityType.AXOLOTL)));
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.GLOW_SQUID, GlowSquid.class, CraftGlowSquid::new, createLiving(EntityType.GLOW_SQUID)
         )
      );
      register(new CraftEntityTypes.EntityTypeData<>(org.bukkit.entity.EntityType.GOAT, Goat.class, CraftGoat::new, createLiving(EntityType.GOAT)));
      register(new CraftEntityTypes.EntityTypeData<>(org.bukkit.entity.EntityType.ALLAY, Allay.class, CraftAllay::new, createLiving(EntityType.ALLAY)));
      register(new CraftEntityTypes.EntityTypeData<>(org.bukkit.entity.EntityType.FROG, Frog.class, CraftFrog::new, createLiving(EntityType.FROG)));
      register(new CraftEntityTypes.EntityTypeData<>(org.bukkit.entity.EntityType.TADPOLE, Tadpole.class, CraftTadpole::new, createLiving(EntityType.TADPOLE)));
      register(new CraftEntityTypes.EntityTypeData<>(org.bukkit.entity.EntityType.WARDEN, Warden.class, CraftWarden::new, createLiving(EntityType.WARDEN)));
      register(new CraftEntityTypes.EntityTypeData<>(org.bukkit.entity.EntityType.CAMEL, Camel.class, CraftCamel::new, createLiving(EntityType.CAMEL)));
      register(new CraftEntityTypes.EntityTypeData<>(org.bukkit.entity.EntityType.SNIFFER, Sniffer.class, CraftSniffer::new, createLiving(EntityType.SNIFFER)));
      register(new CraftEntityTypes.EntityTypeData<>(org.bukkit.entity.EntityType.BREEZE, Breeze.class, CraftBreeze::new, createLiving(EntityType.BREEZE)));
      register(
         new CraftEntityTypes.EntityTypeData<>(org.bukkit.entity.EntityType.ARMADILLO, Armadillo.class, CraftArmadillo::new, createLiving(EntityType.ARMADILLO))
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(org.bukkit.entity.EntityType.CREAKING, Creaking.class, CraftCreaking::new, createLiving(EntityType.CREAKING))
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.HAPPY_GHAST, HappyGhast.class, CraftHappyGhast::new, createLiving(EntityType.HAPPY_GHAST)
         )
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.COPPER_GOLEM, CopperGolem.class, CraftCopperGolem::new, createLiving(EntityType.COPPER_GOLEM)
         )
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(org.bukkit.entity.EntityType.MANNEQUIN, Mannequin.class, CraftMannequin::new, createLiving(EntityType.MANNEQUIN))
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(org.bukkit.entity.EntityType.NAUTILUS, Nautilus.class, CraftNautilus::new, createLiving(EntityType.NAUTILUS))
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.ZOMBIE_NAUTILUS, ZombieNautilus.class, CraftZombieNautilus::new, createLiving(EntityType.ZOMBIE_NAUTILUS)
         )
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.CAMEL_HUSK, CamelHusk.class, CraftCamelHusk::new, createLiving(EntityType.CAMEL_HUSK)
         )
      );
      register(new CraftEntityTypes.EntityTypeData<>(org.bukkit.entity.EntityType.PARCHED, Parched.class, CraftParched::new, createLiving(EntityType.PARCHED)));
      Function<CraftEntityTypes.SpawnData, EnderDragon> dragonFunction = createLiving(EntityType.ENDER_DRAGON);
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.ENDER_DRAGON,
            org.bukkit.entity.EnderDragon.class,
            CraftEnderDragon::new,
            spawnData -> {
               Preconditions.checkArgument(
                  spawnData.normalWorld(), "Cannot spawn entity %s during world generation", org.bukkit.entity.EnderDragon.class.getName()
               );
               return dragonFunction.apply(spawnData);
            }
         )
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.FIREBALL, LargeFireball.class, CraftLargeFireball::new, createFireball(EntityType.FIREBALL)
         )
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.SMALL_FIREBALL, SmallFireball.class, CraftSmallFireball::new, createFireball(EntityType.SMALL_FIREBALL)
         )
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.WITHER_SKULL, WitherSkull.class, CraftWitherSkull::new, createFireball(EntityType.WITHER_SKULL)
         )
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.DRAGON_FIREBALL, DragonFireball.class, CraftDragonFireball::new, createFireball(EntityType.DRAGON_FIREBALL)
         )
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.WIND_CHARGE, WindCharge.class, CraftWindCharge::new, createFireball(EntityType.WIND_CHARGE)
         )
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.BREEZE_WIND_CHARGE, BreezeWindCharge.class, CraftBreezeWindCharge::new, createFireball(EntityType.BREEZE_WIND_CHARGE)
         )
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.PAINTING,
            org.bukkit.entity.Painting.class,
            CraftPainting::new,
            createHanging(org.bukkit.entity.Painting.class, (spawnData, hangingData) -> {
               if (spawnData.normalWorld && hangingData.randomize()) {
                  Painting entity = Painting.create(spawnData.minecraftWorld(), hangingData.position(), hangingData.direction()).orElse(null);
                  if (entity != null) {
                     return entity;
                  }
               }

               Painting entity = new Painting(EntityType.PAINTING, spawnData.minecraftWorld());
               entity.absSnapTo(spawnData.x(), spawnData.y(), spawnData.z(), spawnData.yaw(), spawnData.pitch());
               entity.setDirection(hangingData.direction());
               return entity;
            })
         )
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.ITEM_FRAME,
            ItemFrame.class,
            CraftItemFrame::new,
            createHanging(
               ItemFrame.class,
               (spawnData, hangingData) -> new net.minecraft.world.entity.decoration.ItemFrame(
                  spawnData.minecraftWorld(), hangingData.position(), hangingData.direction()
               )
            )
         )
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.GLOW_ITEM_FRAME,
            GlowItemFrame.class,
            CraftGlowItemFrame::new,
            createHanging(
               GlowItemFrame.class,
               (spawnData, hangingData) -> new net.minecraft.world.entity.decoration.GlowItemFrame(
                  spawnData.minecraftWorld(), hangingData.position(), hangingData.direction()
               )
            )
         )
      );
      register(new CraftEntityTypes.EntityTypeData<>(org.bukkit.entity.EntityType.ARROW, Arrow.class, CraftArrow::new, createAndMoveEmptyRot(EntityType.ARROW)));
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.ENDER_PEARL, EnderPearl.class, CraftEnderPearl::new, createAndMoveEmptyRot(EntityType.ENDER_PEARL)
         )
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.EXPERIENCE_BOTTLE,
            ThrownExpBottle.class,
            CraftThrownExpBottle::new,
            createAndMoveEmptyRot(EntityType.EXPERIENCE_BOTTLE)
         )
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.SPECTRAL_ARROW, SpectralArrow.class, CraftSpectralArrow::new, createAndMoveEmptyRot(EntityType.SPECTRAL_ARROW)
         )
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.END_CRYSTAL, EnderCrystal.class, CraftEnderCrystal::new, createAndMoveEmptyRot(EntityType.END_CRYSTAL)
         )
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.TRIDENT, Trident.class, CraftTrident::new, createAndMoveEmptyRot(EntityType.TRIDENT)
         )
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.LIGHTNING_BOLT, LightningStrike.class, CraftLightningStrike::new, createAndMoveEmptyRot(EntityType.LIGHTNING_BOLT)
         )
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.SHULKER_BULLET, ShulkerBullet.class, CraftShulkerBullet::new, createAndMove(EntityType.SHULKER_BULLET)
         )
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.LLAMA_SPIT, LlamaSpit.class, CraftLlamaSpit::new, createAndMove(EntityType.LLAMA_SPIT)
         )
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.OMINOUS_ITEM_SPAWNER,
            OminousItemSpawner.class,
            CraftOminousItemSpawner::new,
            createAndMove(EntityType.OMINOUS_ITEM_SPAWNER)
         )
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.ACACIA_BOAT, AcaciaBoat.class, CraftAcaciaBoat::new, createAndMove(EntityType.ACACIA_BOAT)
         )
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.ACACIA_CHEST_BOAT, AcaciaChestBoat.class, CraftAcaciaChestBoat::new, createAndMove(EntityType.ACACIA_CHEST_BOAT)
         )
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.BAMBOO_RAFT, BambooRaft.class, CraftBambooRaft::new, createAndMove(EntityType.BAMBOO_RAFT)
         )
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.BAMBOO_CHEST_RAFT, BambooChestRaft.class, CraftBambooChestRaft::new, createAndMove(EntityType.BAMBOO_CHEST_RAFT)
         )
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.BIRCH_BOAT, BirchBoat.class, CraftBirchBoat::new, createAndMove(EntityType.BIRCH_BOAT)
         )
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.BIRCH_CHEST_BOAT, BirchChestBoat.class, CraftBirchChestBoat::new, createAndMove(EntityType.BIRCH_CHEST_BOAT)
         )
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.CHERRY_BOAT, CherryBoat.class, CraftCherryBoat::new, createAndMove(EntityType.CHERRY_BOAT)
         )
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.CHERRY_CHEST_BOAT, CherryChestBoat.class, CraftCherryChestBoat::new, createAndMove(EntityType.CHERRY_CHEST_BOAT)
         )
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.DARK_OAK_BOAT, DarkOakBoat.class, CraftDarkOakBoat::new, createAndMove(EntityType.DARK_OAK_BOAT)
         )
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.DARK_OAK_CHEST_BOAT, DarkOakChestBoat.class, CraftDarkOakChestBoat::new, createAndMove(EntityType.DARK_OAK_CHEST_BOAT)
         )
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.JUNGLE_BOAT, JungleBoat.class, CraftJungleBoat::new, createAndMove(EntityType.JUNGLE_BOAT)
         )
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.JUNGLE_CHEST_BOAT, JungleChestBoat.class, CraftJungleChestBoat::new, createAndMove(EntityType.JUNGLE_CHEST_BOAT)
         )
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.MANGROVE_BOAT, MangroveBoat.class, CraftMangroveBoat::new, createAndMove(EntityType.MANGROVE_BOAT)
         )
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.MANGROVE_CHEST_BOAT,
            MangroveChestBoat.class,
            CraftMangroveChestBoat::new,
            createAndMove(EntityType.MANGROVE_CHEST_BOAT)
         )
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(org.bukkit.entity.EntityType.OAK_BOAT, OakBoat.class, CraftOakBoat::new, createAndMove(EntityType.OAK_BOAT))
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.OAK_CHEST_BOAT, OakChestBoat.class, CraftOakChestBoat::new, createAndMove(EntityType.OAK_CHEST_BOAT)
         )
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.PALE_OAK_BOAT, PaleOakBoat.class, CraftPaleOakBoat::new, createAndMove(EntityType.PALE_OAK_BOAT)
         )
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.PALE_OAK_CHEST_BOAT, PaleOakChestBoat.class, CraftPaleOakChestBoat::new, createAndMove(EntityType.PALE_OAK_CHEST_BOAT)
         )
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.SPRUCE_BOAT, SpruceBoat.class, CraftSpruceBoat::new, createAndMove(EntityType.SPRUCE_BOAT)
         )
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.SPRUCE_CHEST_BOAT, SpruceChestBoat.class, CraftSpruceChestBoat::new, createAndMove(EntityType.SPRUCE_CHEST_BOAT)
         )
      );
      register(new CraftEntityTypes.EntityTypeData<>(org.bukkit.entity.EntityType.MARKER, Marker.class, CraftMarker::new, createAndSetPos(EntityType.MARKER)));
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.BLOCK_DISPLAY, BlockDisplay.class, CraftBlockDisplay::new, combine(createAndSetPos(EntityType.BLOCK_DISPLAY), ROT)
         )
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.INTERACTION, Interaction.class, CraftInteraction::new, createAndSetPos(EntityType.INTERACTION)
         )
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.ITEM_DISPLAY, ItemDisplay.class, CraftItemDisplay::new, combine(createAndSetPos(EntityType.ITEM_DISPLAY), ROT)
         )
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.TEXT_DISPLAY, TextDisplay.class, CraftTextDisplay::new, combine(createAndSetPos(EntityType.TEXT_DISPLAY), ROT)
         )
      );
      register(new CraftEntityTypes.EntityTypeData<>(org.bukkit.entity.EntityType.ITEM, Item.class, CraftItem::new, spawnData -> {
         ItemStack itemStack = new ItemStack(Items.STONE);
         ItemEntity item = new ItemEntity(spawnData.minecraftWorld(), spawnData.x(), spawnData.y(), spawnData.z(), itemStack);
         item.setPickUpDelay(10);
         CLEAR_MOVE_IF_NOT_RANDOMIZED.accept(spawnData, item);
         return item;
      }));
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.EXPERIENCE_ORB,
            ExperienceOrb.class,
            CraftExperienceOrb::new,
            combine(
               combine(
                  spawnData -> new net.minecraft.world.entity.ExperienceOrb(
                     spawnData.minecraftWorld(), spawnData.x(), spawnData.y(), spawnData.z(), 0, ExperienceOrb.SpawnReason.CUSTOM, null, null
                  ),
                  CLEAR_MOVE_IF_NOT_RANDOMIZED
               ),
               (spawnData, experienceOrb) -> {
                  if (!spawnData.randomizeData()) {
                     experienceOrb.setYRot(0.0F);
                  }
               }
            )
         )
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.AREA_EFFECT_CLOUD, AreaEffectCloud.class, CraftAreaEffectCloud::new, createAndMove(EntityType.AREA_EFFECT_CLOUD)
         )
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.EGG,
            Egg.class,
            CraftEgg::new,
            spawnData -> new ThrownEgg(spawnData.minecraftWorld(), spawnData.x(), spawnData.y(), spawnData.z(), new ItemStack(Items.EGG))
         )
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.LEASH_KNOT,
            LeashHitch.class,
            CraftLeash::new,
            spawnData -> new LeashFenceKnotEntity(spawnData.minecraftWorld(), BlockPos.containing(spawnData.x(), spawnData.y(), spawnData.z()))
         )
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.SNOWBALL,
            Snowball.class,
            CraftSnowball::new,
            spawnData -> new net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball(
               spawnData.minecraftWorld(), spawnData.x(), spawnData.y(), spawnData.z(), new ItemStack(Items.SNOWBALL)
            )
         )
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.EYE_OF_ENDER,
            EnderSignal.class,
            CraftEnderSignal::new,
            spawnData -> new EyeOfEnder(spawnData.minecraftWorld(), spawnData.x(), spawnData.y(), spawnData.z())
         )
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.SPLASH_POTION,
            SplashPotion.class,
            CraftThrownSplashPotion::new,
            spawnData -> new ThrownSplashPotion(spawnData.minecraftWorld(), spawnData.x(), spawnData.y(), spawnData.z(), new ItemStack(Items.SPLASH_POTION))
         )
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.LINGERING_POTION,
            LingeringPotion.class,
            CraftThrownLingeringPotion::new,
            spawnData -> new ThrownLingeringPotion(
               spawnData.minecraftWorld(), spawnData.x(), spawnData.y(), spawnData.z(), new ItemStack(Items.LINGERING_POTION)
            )
         )
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.TNT,
            TNTPrimed.class,
            CraftTNTPrimed::new,
            combine(spawnData -> new PrimedTnt(spawnData.minecraftWorld(), spawnData.x(), spawnData.y(), spawnData.z(), null), CLEAR_MOVE_IF_NOT_RANDOMIZED)
         )
      );
      register(new CraftEntityTypes.EntityTypeData<>(org.bukkit.entity.EntityType.FALLING_BLOCK, FallingBlock.class, CraftFallingBlock::new, spawnData -> {
         BlockPos pos = BlockPos.containing(spawnData.x(), spawnData.y(), spawnData.z());
         return new FallingBlockEntity(spawnData.minecraftWorld(), spawnData.x(), spawnData.y(), spawnData.z(), spawnData.world().getBlockState(pos));
      }));
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.FIREWORK_ROCKET,
            Firework.class,
            CraftFirework::new,
            spawnData -> {
               FireworkRocketEntity entity = new FireworkRocketEntity(
                  spawnData.minecraftWorld(), spawnData.x(), spawnData.y(), spawnData.z(), FireworkRocketEntity.getDefaultItem()
               );
               if (!spawnData.randomizeData()) {
                  entity.setDeltaMovement(0.0, 0.05, 0.0);
                  entity.lifetime = 16;
               }

               return entity;
            }
         )
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.EVOKER_FANGS,
            EvokerFangs.class,
            CraftEvokerFangs::new,
            spawnData -> new net.minecraft.world.entity.projectile.EvokerFangs(
               spawnData.minecraftWorld(), spawnData.x(), spawnData.y(), spawnData.z(), (float)Math.toRadians(spawnData.yaw()), 0, null
            )
         )
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.COMMAND_BLOCK_MINECART,
            CommandMinecart.class,
            CraftMinecartCommand::new,
            createMinecart(EntityType.COMMAND_BLOCK_MINECART)
         )
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.MINECART, RideableMinecart.class, CraftMinecartRideable::new, createMinecart(EntityType.MINECART)
         )
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.CHEST_MINECART, StorageMinecart.class, CraftMinecartChest::new, createMinecart(EntityType.CHEST_MINECART)
         )
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.FURNACE_MINECART, PoweredMinecart.class, CraftMinecartFurnace::new, createMinecart(EntityType.FURNACE_MINECART)
         )
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.TNT_MINECART, ExplosiveMinecart.class, CraftMinecartTNT::new, createMinecart(EntityType.TNT_MINECART)
         )
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.HOPPER_MINECART, HopperMinecart.class, CraftMinecartHopper::new, createMinecart(EntityType.HOPPER_MINECART)
         )
      );
      register(
         new CraftEntityTypes.EntityTypeData<>(
            org.bukkit.entity.EntityType.SPAWNER_MINECART, SpawnerMinecart.class, CraftMinecartMobSpawner::new, createMinecart(EntityType.SPAWNER_MINECART)
         )
      );
      register(new CraftEntityTypes.EntityTypeData<>(org.bukkit.entity.EntityType.FISHING_BOBBER, FishHook.class, CraftFishHook::new, null));
      register(new CraftEntityTypes.EntityTypeData<>(org.bukkit.entity.EntityType.PLAYER, Player.class, CraftPlayer::new, null));
   }

   public record EntityTypeData<E extends org.bukkit.entity.Entity, M extends Entity>(
      org.bukkit.entity.EntityType entityType,
      Class<E> entityClass,
      BiFunction<CraftServer, M, E> convertFunction,
      Function<CraftEntityTypes.SpawnData, M> spawnFunction
   ) {
   }

   private record HangingData(boolean randomize, BlockPos position, Direction direction) {
   }

   public record SpawnData(WorldGenLevel world, Location location, boolean randomizeData, boolean normalWorld) {
      double x() {
         return this.location().getX();
      }

      double y() {
         return this.location().getY();
      }

      double z() {
         return this.location().getZ();
      }

      float yaw() {
         return this.location().getYaw();
      }

      float pitch() {
         return this.location().getPitch();
      }

      Level minecraftWorld() {
         return this.world().getMinecraftWorld();
      }
   }
}
