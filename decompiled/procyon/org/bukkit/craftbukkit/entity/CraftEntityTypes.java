// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.level.Level;
import org.bukkit.Location;
import net.minecraft.world.level.WorldGenLevel;
import org.bukkit.entity.FishHook;
import org.bukkit.entity.minecart.SpawnerMinecart;
import org.bukkit.entity.minecart.HopperMinecart;
import org.bukkit.entity.minecart.ExplosiveMinecart;
import org.bukkit.entity.minecart.PoweredMinecart;
import org.bukkit.entity.minecart.StorageMinecart;
import org.bukkit.entity.minecart.RideableMinecart;
import org.bukkit.entity.minecart.CommandMinecart;
import org.bukkit.entity.Firework;
import org.bukkit.entity.FallingBlock;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.entity.LingeringPotion;
import org.bukkit.entity.SplashPotion;
import org.bukkit.entity.EnderSignal;
import org.bukkit.entity.LeashHitch;
import org.bukkit.entity.Egg;
import org.bukkit.entity.AreaEffectCloud;
import org.bukkit.entity.Item;
import org.bukkit.entity.TextDisplay;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Interaction;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Marker;
import org.bukkit.craftbukkit.entity.boat.CraftSpruceChestBoat;
import org.bukkit.entity.boat.SpruceChestBoat;
import org.bukkit.craftbukkit.entity.boat.CraftSpruceBoat;
import org.bukkit.entity.boat.SpruceBoat;
import org.bukkit.craftbukkit.entity.boat.CraftPaleOakChestBoat;
import org.bukkit.entity.boat.PaleOakChestBoat;
import org.bukkit.craftbukkit.entity.boat.CraftPaleOakBoat;
import org.bukkit.entity.boat.PaleOakBoat;
import org.bukkit.craftbukkit.entity.boat.CraftOakChestBoat;
import org.bukkit.entity.boat.OakChestBoat;
import org.bukkit.craftbukkit.entity.boat.CraftOakBoat;
import org.bukkit.entity.boat.OakBoat;
import org.bukkit.craftbukkit.entity.boat.CraftMangroveChestBoat;
import org.bukkit.entity.boat.MangroveChestBoat;
import org.bukkit.craftbukkit.entity.boat.CraftMangroveBoat;
import org.bukkit.entity.boat.MangroveBoat;
import org.bukkit.craftbukkit.entity.boat.CraftJungleChestBoat;
import org.bukkit.entity.boat.JungleChestBoat;
import org.bukkit.craftbukkit.entity.boat.CraftJungleBoat;
import org.bukkit.entity.boat.JungleBoat;
import org.bukkit.craftbukkit.entity.boat.CraftDarkOakChestBoat;
import org.bukkit.entity.boat.DarkOakChestBoat;
import org.bukkit.craftbukkit.entity.boat.CraftDarkOakBoat;
import org.bukkit.entity.boat.DarkOakBoat;
import org.bukkit.craftbukkit.entity.boat.CraftCherryChestBoat;
import org.bukkit.entity.boat.CherryChestBoat;
import org.bukkit.craftbukkit.entity.boat.CraftCherryBoat;
import org.bukkit.entity.boat.CherryBoat;
import org.bukkit.craftbukkit.entity.boat.CraftBirchChestBoat;
import org.bukkit.entity.boat.BirchChestBoat;
import org.bukkit.craftbukkit.entity.boat.CraftBirchBoat;
import org.bukkit.entity.boat.BirchBoat;
import org.bukkit.craftbukkit.entity.boat.CraftBambooChestRaft;
import org.bukkit.entity.boat.BambooChestRaft;
import org.bukkit.craftbukkit.entity.boat.CraftBambooRaft;
import org.bukkit.entity.boat.BambooRaft;
import org.bukkit.craftbukkit.entity.boat.CraftAcaciaChestBoat;
import org.bukkit.entity.boat.AcaciaChestBoat;
import org.bukkit.craftbukkit.entity.boat.CraftAcaciaBoat;
import org.bukkit.entity.boat.AcaciaBoat;
import org.bukkit.entity.OminousItemSpawner;
import org.bukkit.entity.LlamaSpit;
import org.bukkit.entity.ShulkerBullet;
import org.bukkit.entity.LightningStrike;
import org.bukkit.entity.Trident;
import org.bukkit.entity.EnderCrystal;
import org.bukkit.entity.SpectralArrow;
import org.bukkit.entity.ThrownExpBottle;
import org.bukkit.entity.EnderPearl;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.BreezeWindCharge;
import org.bukkit.entity.WindCharge;
import org.bukkit.entity.DragonFireball;
import org.bukkit.entity.WitherSkull;
import org.bukkit.entity.SmallFireball;
import org.bukkit.entity.LargeFireball;
import org.bukkit.entity.Parched;
import org.bukkit.entity.CamelHusk;
import org.bukkit.entity.ZombieNautilus;
import org.bukkit.entity.Nautilus;
import org.bukkit.entity.Mannequin;
import org.bukkit.entity.CopperGolem;
import org.bukkit.entity.HappyGhast;
import org.bukkit.entity.Creaking;
import org.bukkit.entity.Armadillo;
import org.bukkit.entity.Breeze;
import org.bukkit.entity.Sniffer;
import org.bukkit.entity.Camel;
import org.bukkit.entity.Warden;
import org.bukkit.entity.Tadpole;
import org.bukkit.entity.Frog;
import org.bukkit.entity.Allay;
import org.bukkit.entity.Goat;
import org.bukkit.entity.GlowSquid;
import org.bukkit.entity.Axolotl;
import org.bukkit.entity.PiglinBrute;
import org.bukkit.entity.Zoglin;
import org.bukkit.entity.Strider;
import org.bukkit.entity.Piglin;
import org.bukkit.entity.Hoglin;
import org.bukkit.entity.Bee;
import org.bukkit.entity.Fox;
import org.bukkit.entity.WanderingTrader;
import org.bukkit.entity.TraderLlama;
import org.bukkit.entity.Ravager;
import org.bukkit.entity.Pillager;
import org.bukkit.entity.Panda;
import org.bukkit.entity.Cat;
import org.bukkit.entity.Dolphin;
import org.bukkit.entity.Drowned;
import org.bukkit.entity.TropicalFish;
import org.bukkit.entity.PufferFish;
import org.bukkit.entity.Salmon;
import org.bukkit.entity.Cod;
import org.bukkit.entity.Phantom;
import org.bukkit.entity.Turtle;
import org.bukkit.entity.Villager;
import org.bukkit.entity.Parrot;
import org.bukkit.entity.Llama;
import org.bukkit.entity.PolarBear;
import org.bukkit.entity.Rabbit;
import org.bukkit.entity.Horse;
import org.bukkit.entity.IronGolem;
import org.bukkit.entity.Ocelot;
import org.bukkit.entity.Snowman;
import org.bukkit.entity.MushroomCow;
import org.bukkit.entity.Wolf;
import org.bukkit.entity.Squid;
import org.bukkit.entity.Chicken;
import org.bukkit.entity.Cow;
import org.bukkit.entity.Sheep;
import org.bukkit.entity.Pig;
import org.bukkit.entity.Shulker;
import org.bukkit.entity.Guardian;
import org.bukkit.entity.Endermite;
import org.bukkit.entity.Witch;
import org.bukkit.entity.Bat;
import org.bukkit.entity.Wither;
import org.bukkit.entity.MagmaCube;
import org.bukkit.entity.Blaze;
import org.bukkit.entity.Silverfish;
import org.bukkit.entity.CaveSpider;
import org.bukkit.entity.Enderman;
import org.bukkit.entity.PigZombie;
import org.bukkit.entity.Ghast;
import org.bukkit.entity.Slime;
import org.bukkit.entity.Zombie;
import org.bukkit.entity.Giant;
import org.bukkit.entity.Spider;
import org.bukkit.entity.Skeleton;
import org.bukkit.entity.Creeper;
import org.bukkit.entity.Illusioner;
import org.bukkit.entity.Vindicator;
import org.bukkit.entity.Vex;
import org.bukkit.entity.Evoker;
import org.bukkit.entity.Mule;
import org.bukkit.entity.Donkey;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.ZombieHorse;
import org.bukkit.entity.SkeletonHorse;
import org.bukkit.entity.ZombieVillager;
import org.bukkit.entity.Husk;
import org.bukkit.entity.Bogged;
import org.bukkit.entity.Stray;
import org.bukkit.entity.WitherSkeleton;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.ElderGuardian;
import java.util.HashMap;
import org.bukkit.util.Vector;
import net.minecraft.world.phys.Vec3;
import com.google.common.base.Preconditions;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.decoration.GlowItemFrame;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEgg;
import net.minecraft.world.entity.decoration.LeashFenceKnotEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball;
import net.minecraft.world.entity.projectile.EyeOfEnder;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownSplashPotion;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownLingeringPotion;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.entity.projectile.EvokerFangs;
import net.minecraft.core.Direction;
import java.util.Iterator;
import java.util.List;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.decoration.painting.Painting;
import net.minecraft.world.level.block.DiodeBlock;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.core.BlockPos;
import org.bukkit.entity.ItemFrame;
import org.bukkit.block.BlockFace;
import net.minecraft.world.entity.decoration.HangingEntity;
import org.bukkit.entity.Hanging;
import java.util.function.BiFunction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntitySpawnReason;
import java.util.function.Function;
import org.bukkit.Bukkit;
import org.bukkit.entity.EntityType;
import java.util.Map;
import net.minecraft.world.entity.projectile.hurtingprojectile.AbstractHurtingProjectile;
import net.minecraft.world.entity.Entity;
import java.util.function.BiConsumer;

public final class CraftEntityTypes
{
    private static final BiConsumer<SpawnData, Entity> POS;
    private static final BiConsumer<SpawnData, Entity> ABS_MOVE;
    private static final BiConsumer<SpawnData, Entity> MOVE;
    private static final BiConsumer<SpawnData, Entity> MOVE_EMPTY_ROT;
    private static final BiConsumer<SpawnData, AbstractHurtingProjectile> DIRECTION;
    private static final BiConsumer<SpawnData, Entity> ROT;
    private static final BiConsumer<SpawnData, Entity> CLEAR_MOVE_IF_NOT_RANDOMIZED;
    private static final Map<Class<?>, EntityTypeData<?, ?>> CLASS_TYPE_DATA;
    private static final Map<EntityType, EntityTypeData<?, ?>> ENTITY_TYPE_DATA;
    
    private static void register(final EntityTypeData<?, ?> typeData) {
        EntityTypeData<?, ?> other = CraftEntityTypes.CLASS_TYPE_DATA.put(typeData.entityClass(), typeData);
        if (other != null) {
            Bukkit.getLogger().warning(String.format("Found multiple entity type data for class %s, replacing '%s' with new value '%s'", typeData.entityClass().getName(), other, typeData));
        }
        other = CraftEntityTypes.ENTITY_TYPE_DATA.put(typeData.entityType(), typeData);
        if (other != null) {
            Bukkit.getLogger().warning(String.format("Found multiple entity type data for entity type %s, replacing '%s' with new value '%s'", typeData.entityType().getKey(), other, typeData));
        }
    }
    
    private static <R extends Entity> Function<SpawnData, R> fromEntityType(final net.minecraft.world.entity.EntityType<R> entityTypes) {
        return (Function<SpawnData, R>)(spawnData -> entityTypes.create(spawnData.minecraftWorld(), EntitySpawnReason.COMMAND));
    }
    
    private static <R extends LivingEntity> Function<SpawnData, R> createLiving(final net.minecraft.world.entity.EntityType<R> entityTypes) {
        return combine((Function<SpawnData, R>)fromEntityType((net.minecraft.world.entity.EntityType<R>)entityTypes), CraftEntityTypes.ABS_MOVE);
    }
    
    private static <R extends AbstractHurtingProjectile> Function<SpawnData, R> createFireball(final net.minecraft.world.entity.EntityType<R> entityTypes) {
        return combine((Function<SpawnData, R>)createAndMove((net.minecraft.world.entity.EntityType<R>)entityTypes), CraftEntityTypes.DIRECTION);
    }
    
    private static <R extends AbstractMinecart> Function<SpawnData, R> createMinecart(final net.minecraft.world.entity.EntityType<R> entityTypes) {
        return (Function<SpawnData, R>)(spawnData -> {
            if (spawnData.normalWorld()) {
                return AbstractMinecart.createMinecart(spawnData.minecraftWorld(), spawnData.x(), spawnData.y(), spawnData.z(), (net.minecraft.world.entity.EntityType<AbstractMinecart>)entityTypes, EntitySpawnReason.TRIGGERED, ItemStack.EMPTY, null);
            }
            else {
                return (AbstractMinecart)combine((Function<SpawnData, AbstractMinecart>)fromEntityType((net.minecraft.world.entity.EntityType<R>)entityTypes), (spawnData2, entity) -> entity.setInitialPos(spawnData.x(), spawnData.y(), spawnData.z())).apply(spawnData);
            }
        });
    }
    
    private static <R extends Entity> Function<SpawnData, R> createAndMove(final net.minecraft.world.entity.EntityType<R> entityTypes) {
        return combine((Function<SpawnData, R>)fromEntityType((net.minecraft.world.entity.EntityType<R>)entityTypes), CraftEntityTypes.MOVE);
    }
    
    private static <R extends Entity> Function<SpawnData, R> createAndMoveEmptyRot(final net.minecraft.world.entity.EntityType<R> entityTypes) {
        return combine((Function<SpawnData, R>)fromEntityType((net.minecraft.world.entity.EntityType<R>)entityTypes), CraftEntityTypes.MOVE_EMPTY_ROT);
    }
    
    private static <R extends Entity> Function<SpawnData, R> createAndSetPos(final net.minecraft.world.entity.EntityType<R> entityTypes) {
        return combine((Function<SpawnData, R>)fromEntityType((net.minecraft.world.entity.EntityType<R>)entityTypes), CraftEntityTypes.POS);
    }
    
    private static <E extends Hanging, R extends HangingEntity> Function<SpawnData, R> createHanging(final Class<E> clazz, final BiFunction<SpawnData, HangingData, R> spawnFunction) {
        return (Function<SpawnData, R>)(spawnData -> {
            boolean randomizeData = spawnData.randomizeData();
            BlockFace face = BlockFace.SELF;
            BlockFace[] faces = { BlockFace.EAST, BlockFace.NORTH, BlockFace.WEST, BlockFace.SOUTH };
            int width = 16;
            int height = 16;
            if (ItemFrame.class.isAssignableFrom(clazz)) {
                width = 12;
                height = 12;
                faces = new BlockFace[] { BlockFace.EAST, BlockFace.NORTH, BlockFace.WEST, BlockFace.SOUTH, BlockFace.UP, BlockFace.DOWN };
            }
            final BlockPos pos = BlockPos.containing(spawnData.x(), spawnData.y(), spawnData.z());
            final BlockFace[] array;
            int i = 0;
            for (int length = array.length; i < length; ++i) {
                final BlockFace dir = array[i];
                final BlockState nmsBlock = spawnData.world().getBlockState(pos.relative(CraftBlock.blockFaceToNotch(dir)));
                if (nmsBlock.isSolid() || DiodeBlock.isDiode(nmsBlock)) {
                    boolean taken = false;
                    final AABB bb = ItemFrame.class.isAssignableFrom(clazz) ? net.minecraft.world.entity.decoration.ItemFrame.createBoundingBoxStatic(pos, CraftBlock.blockFaceToNotch(dir).getOpposite(), false) : Painting.calculateBoundingBoxStatic(pos, CraftBlock.blockFaceToNotch(dir).getOpposite(), width, height);
                    if (!(!spawnData.world.noCollision(bb))) {
                        final List<Entity> list = spawnData.world().getEntities(null, bb);
                        for (Iterator<Entity> it = list.iterator(); !taken && it.hasNext(); taken = true) {
                            final Entity e = it.next();
                            if (e instanceof HangingEntity) {}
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
            final Direction dir2 = CraftBlock.blockFaceToNotch(face).getOpposite();
            return (HangingEntity)spawnFunction.apply(spawnData, new HangingData(randomizeData, pos, dir2));
        });
    }
    
    private static <T, R> Function<T, R> combine(final Function<T, R> before, final BiConsumer<T, ? super R> after) {
        return (Function<T, R>)(t -> {
            final Object r = before.apply(t);
            after.accept(t, r);
            return r;
        });
    }
    
    public static <E extends org.bukkit.entity.Entity, M extends Entity> EntityTypeData<E, M> getEntityTypeData(final EntityType entityType) {
        return (EntityTypeData)CraftEntityTypes.ENTITY_TYPE_DATA.get(entityType);
    }
    
    public static <E extends org.bukkit.entity.Entity, M extends Entity> EntityTypeData<E, M> getEntityTypeData(final Class<E> entityClass) {
        return (EntityTypeData)CraftEntityTypes.CLASS_TYPE_DATA.get(entityClass);
    }
    
    private CraftEntityTypes() {
    }
    
    static {
        POS = ((spawnData, entity) -> entity.setPos(spawnData.x(), spawnData.y(), spawnData.z()));
        ABS_MOVE = ((spawnData, entity) -> {
            entity.absSnapTo(spawnData.x(), spawnData.y(), spawnData.z(), spawnData.yaw(), spawnData.pitch());
            entity.setYHeadRot(spawnData.yaw());
            return;
        });
        MOVE = ((spawnData, entity) -> entity.snapTo(spawnData.x(), spawnData.y(), spawnData.z(), spawnData.yaw(), spawnData.pitch()));
        MOVE_EMPTY_ROT = ((spawnData, entity) -> entity.snapTo(spawnData.x(), spawnData.y(), spawnData.z(), 0.0f, 0.0f));
        DIRECTION = ((spawnData, entity) -> {
            final Vector direction = spawnData.location().getDirection();
            entity.assignDirectionalMovement(new Vec3(direction.getX(), direction.getY(), direction.getZ()), 1.0);
            return;
        });
        ROT = ((spawnData, entity) -> entity.setRot(spawnData.yaw(), spawnData.pitch()));
        CLEAR_MOVE_IF_NOT_RANDOMIZED = ((spawnData, entity) -> {
            if (!spawnData.randomizeData()) {
                entity.setDeltaMovement(Vec3.ZERO);
            }
            return;
        });
        CLASS_TYPE_DATA = new HashMap<Class<?>, EntityTypeData<?, ?>>();
        ENTITY_TYPE_DATA = new HashMap<EntityType, EntityTypeData<?, ?>>();
        register(new EntityTypeData<Object, Object>(EntityType.ELDER_GUARDIAN, ElderGuardian.class, CraftElderGuardian::new, createLiving(net.minecraft.world.entity.EntityType.ELDER_GUARDIAN)));
        register(new EntityTypeData<Object, Object>(EntityType.WITHER_SKELETON, WitherSkeleton.class, CraftWitherSkeleton::new, createLiving(net.minecraft.world.entity.EntityType.WITHER_SKELETON)));
        register(new EntityTypeData<Object, Object>(EntityType.STRAY, Stray.class, CraftStray::new, createLiving(net.minecraft.world.entity.EntityType.STRAY)));
        register(new EntityTypeData<Object, Object>(EntityType.BOGGED, Bogged.class, CraftBogged::new, createLiving(net.minecraft.world.entity.EntityType.BOGGED)));
        register(new EntityTypeData<Object, Object>(EntityType.HUSK, Husk.class, CraftHusk::new, createLiving(net.minecraft.world.entity.EntityType.HUSK)));
        register(new EntityTypeData<Object, Object>(EntityType.ZOMBIE_VILLAGER, ZombieVillager.class, CraftVillagerZombie::new, createLiving(net.minecraft.world.entity.EntityType.ZOMBIE_VILLAGER)));
        register(new EntityTypeData<Object, Object>(EntityType.SKELETON_HORSE, SkeletonHorse.class, CraftSkeletonHorse::new, createLiving(net.minecraft.world.entity.EntityType.SKELETON_HORSE)));
        register(new EntityTypeData<Object, Object>(EntityType.ZOMBIE_HORSE, ZombieHorse.class, CraftZombieHorse::new, createLiving(net.minecraft.world.entity.EntityType.ZOMBIE_HORSE)));
        register(new EntityTypeData<Object, Object>(EntityType.ARMOR_STAND, ArmorStand.class, CraftArmorStand::new, createLiving(net.minecraft.world.entity.EntityType.ARMOR_STAND)));
        register(new EntityTypeData<Object, Object>(EntityType.DONKEY, Donkey.class, CraftDonkey::new, createLiving(net.minecraft.world.entity.EntityType.DONKEY)));
        register(new EntityTypeData<Object, Object>(EntityType.MULE, Mule.class, CraftMule::new, createLiving(net.minecraft.world.entity.EntityType.MULE)));
        register(new EntityTypeData<Object, Object>(EntityType.EVOKER, Evoker.class, CraftEvoker::new, createLiving(net.minecraft.world.entity.EntityType.EVOKER)));
        register(new EntityTypeData<Object, Object>(EntityType.VEX, Vex.class, CraftVex::new, createLiving(net.minecraft.world.entity.EntityType.VEX)));
        register(new EntityTypeData<Object, Object>(EntityType.VINDICATOR, Vindicator.class, CraftVindicator::new, createLiving(net.minecraft.world.entity.EntityType.VINDICATOR)));
        register(new EntityTypeData<Object, Object>(EntityType.ILLUSIONER, Illusioner.class, CraftIllusioner::new, createLiving(net.minecraft.world.entity.EntityType.ILLUSIONER)));
        register(new EntityTypeData<Object, Object>(EntityType.CREEPER, Creeper.class, CraftCreeper::new, createLiving(net.minecraft.world.entity.EntityType.CREEPER)));
        register(new EntityTypeData<Object, Object>(EntityType.SKELETON, Skeleton.class, CraftSkeleton::new, createLiving(net.minecraft.world.entity.EntityType.SKELETON)));
        register(new EntityTypeData<Object, Object>(EntityType.SPIDER, Spider.class, CraftSpider::new, createLiving(net.minecraft.world.entity.EntityType.SPIDER)));
        register(new EntityTypeData<Object, Object>(EntityType.GIANT, Giant.class, CraftGiant::new, createLiving(net.minecraft.world.entity.EntityType.GIANT)));
        register(new EntityTypeData<Object, Object>(EntityType.ZOMBIE, Zombie.class, CraftZombie::new, createLiving(net.minecraft.world.entity.EntityType.ZOMBIE)));
        register(new EntityTypeData<Object, Object>(EntityType.SLIME, Slime.class, CraftSlime::new, createLiving(net.minecraft.world.entity.EntityType.SLIME)));
        register(new EntityTypeData<Object, Object>(EntityType.GHAST, Ghast.class, CraftGhast::new, createLiving(net.minecraft.world.entity.EntityType.GHAST)));
        register(new EntityTypeData<Object, Object>(EntityType.ZOMBIFIED_PIGLIN, PigZombie.class, CraftPigZombie::new, createLiving(net.minecraft.world.entity.EntityType.ZOMBIFIED_PIGLIN)));
        register(new EntityTypeData<Object, Object>(EntityType.ENDERMAN, Enderman.class, CraftEnderman::new, createLiving(net.minecraft.world.entity.EntityType.ENDERMAN)));
        register(new EntityTypeData<Object, Object>(EntityType.CAVE_SPIDER, CaveSpider.class, CraftCaveSpider::new, createLiving(net.minecraft.world.entity.EntityType.CAVE_SPIDER)));
        register(new EntityTypeData<Object, Object>(EntityType.SILVERFISH, Silverfish.class, CraftSilverfish::new, createLiving(net.minecraft.world.entity.EntityType.SILVERFISH)));
        register(new EntityTypeData<Object, Object>(EntityType.BLAZE, Blaze.class, CraftBlaze::new, createLiving(net.minecraft.world.entity.EntityType.BLAZE)));
        register(new EntityTypeData<Object, Object>(EntityType.MAGMA_CUBE, MagmaCube.class, CraftMagmaCube::new, createLiving(net.minecraft.world.entity.EntityType.MAGMA_CUBE)));
        register(new EntityTypeData<Object, Object>(EntityType.WITHER, Wither.class, CraftWither::new, createLiving(net.minecraft.world.entity.EntityType.WITHER)));
        register(new EntityTypeData<Object, Object>(EntityType.BAT, Bat.class, CraftBat::new, createLiving(net.minecraft.world.entity.EntityType.BAT)));
        register(new EntityTypeData<Object, Object>(EntityType.WITCH, Witch.class, CraftWitch::new, createLiving(net.minecraft.world.entity.EntityType.WITCH)));
        register(new EntityTypeData<Object, Object>(EntityType.ENDERMITE, Endermite.class, CraftEndermite::new, createLiving(net.minecraft.world.entity.EntityType.ENDERMITE)));
        register(new EntityTypeData<Object, Object>(EntityType.GUARDIAN, Guardian.class, CraftGuardian::new, createLiving(net.minecraft.world.entity.EntityType.GUARDIAN)));
        register(new EntityTypeData<Object, Object>(EntityType.SHULKER, Shulker.class, CraftShulker::new, createLiving(net.minecraft.world.entity.EntityType.SHULKER)));
        register(new EntityTypeData<Object, Object>(EntityType.PIG, Pig.class, CraftPig::new, createLiving(net.minecraft.world.entity.EntityType.PIG)));
        register(new EntityTypeData<Object, Object>(EntityType.SHEEP, Sheep.class, CraftSheep::new, createLiving(net.minecraft.world.entity.EntityType.SHEEP)));
        register(new EntityTypeData<Object, Object>(EntityType.COW, Cow.class, CraftCow::new, createLiving(net.minecraft.world.entity.EntityType.COW)));
        register(new EntityTypeData<Object, Object>(EntityType.CHICKEN, Chicken.class, CraftChicken::new, createLiving(net.minecraft.world.entity.EntityType.CHICKEN)));
        register(new EntityTypeData<Object, Object>(EntityType.SQUID, Squid.class, CraftSquid::new, createLiving(net.minecraft.world.entity.EntityType.SQUID)));
        register(new EntityTypeData<Object, Object>(EntityType.WOLF, Wolf.class, CraftWolf::new, createLiving(net.minecraft.world.entity.EntityType.WOLF)));
        register(new EntityTypeData<Object, Object>(EntityType.MOOSHROOM, MushroomCow.class, CraftMushroomCow::new, createLiving(net.minecraft.world.entity.EntityType.MOOSHROOM)));
        register(new EntityTypeData<Object, Object>(EntityType.SNOW_GOLEM, Snowman.class, CraftSnowman::new, createLiving(net.minecraft.world.entity.EntityType.SNOW_GOLEM)));
        register(new EntityTypeData<Object, Object>(EntityType.OCELOT, Ocelot.class, CraftOcelot::new, createLiving(net.minecraft.world.entity.EntityType.OCELOT)));
        register(new EntityTypeData<Object, Object>(EntityType.IRON_GOLEM, IronGolem.class, CraftIronGolem::new, createLiving(net.minecraft.world.entity.EntityType.IRON_GOLEM)));
        register(new EntityTypeData<Object, Object>(EntityType.HORSE, Horse.class, CraftHorse::new, createLiving(net.minecraft.world.entity.EntityType.HORSE)));
        register(new EntityTypeData<Object, Object>(EntityType.RABBIT, Rabbit.class, CraftRabbit::new, createLiving(net.minecraft.world.entity.EntityType.RABBIT)));
        register(new EntityTypeData<Object, Object>(EntityType.POLAR_BEAR, PolarBear.class, CraftPolarBear::new, createLiving(net.minecraft.world.entity.EntityType.POLAR_BEAR)));
        register(new EntityTypeData<Object, Object>(EntityType.LLAMA, Llama.class, CraftLlama::new, createLiving(net.minecraft.world.entity.EntityType.LLAMA)));
        register(new EntityTypeData<Object, Object>(EntityType.PARROT, Parrot.class, CraftParrot::new, createLiving(net.minecraft.world.entity.EntityType.PARROT)));
        register(new EntityTypeData<Object, Object>(EntityType.VILLAGER, Villager.class, CraftVillager::new, createLiving(net.minecraft.world.entity.EntityType.VILLAGER)));
        register(new EntityTypeData<Object, Object>(EntityType.TURTLE, Turtle.class, CraftTurtle::new, createLiving(net.minecraft.world.entity.EntityType.TURTLE)));
        register(new EntityTypeData<Object, Object>(EntityType.PHANTOM, Phantom.class, CraftPhantom::new, createLiving(net.minecraft.world.entity.EntityType.PHANTOM)));
        register(new EntityTypeData<Object, Object>(EntityType.COD, Cod.class, CraftCod::new, createLiving(net.minecraft.world.entity.EntityType.COD)));
        register(new EntityTypeData<Object, Object>(EntityType.SALMON, Salmon.class, CraftSalmon::new, createLiving(net.minecraft.world.entity.EntityType.SALMON)));
        register(new EntityTypeData<Object, Object>(EntityType.PUFFERFISH, PufferFish.class, CraftPufferFish::new, createLiving(net.minecraft.world.entity.EntityType.PUFFERFISH)));
        register(new EntityTypeData<Object, Object>(EntityType.TROPICAL_FISH, TropicalFish.class, CraftTropicalFish::new, createLiving(net.minecraft.world.entity.EntityType.TROPICAL_FISH)));
        register(new EntityTypeData<Object, Object>(EntityType.DROWNED, Drowned.class, CraftDrowned::new, createLiving(net.minecraft.world.entity.EntityType.DROWNED)));
        register(new EntityTypeData<Object, Object>(EntityType.DOLPHIN, Dolphin.class, CraftDolphin::new, createLiving(net.minecraft.world.entity.EntityType.DOLPHIN)));
        register(new EntityTypeData<Object, Object>(EntityType.CAT, Cat.class, CraftCat::new, createLiving(net.minecraft.world.entity.EntityType.CAT)));
        register(new EntityTypeData<Object, Object>(EntityType.PANDA, Panda.class, CraftPanda::new, createLiving(net.minecraft.world.entity.EntityType.PANDA)));
        register(new EntityTypeData<Object, Object>(EntityType.PILLAGER, Pillager.class, CraftPillager::new, createLiving(net.minecraft.world.entity.EntityType.PILLAGER)));
        register(new EntityTypeData<Object, Object>(EntityType.RAVAGER, Ravager.class, CraftRavager::new, createLiving(net.minecraft.world.entity.EntityType.RAVAGER)));
        register(new EntityTypeData<Object, Object>(EntityType.TRADER_LLAMA, TraderLlama.class, CraftTraderLlama::new, createLiving(net.minecraft.world.entity.EntityType.TRADER_LLAMA)));
        register(new EntityTypeData<Object, Object>(EntityType.WANDERING_TRADER, WanderingTrader.class, CraftWanderingTrader::new, createLiving(net.minecraft.world.entity.EntityType.WANDERING_TRADER)));
        register(new EntityTypeData<Object, Object>(EntityType.FOX, Fox.class, CraftFox::new, createLiving(net.minecraft.world.entity.EntityType.FOX)));
        register(new EntityTypeData<Object, Object>(EntityType.BEE, Bee.class, CraftBee::new, createLiving(net.minecraft.world.entity.EntityType.BEE)));
        register(new EntityTypeData<Object, Object>(EntityType.HOGLIN, Hoglin.class, CraftHoglin::new, createLiving(net.minecraft.world.entity.EntityType.HOGLIN)));
        register(new EntityTypeData<Object, Object>(EntityType.PIGLIN, Piglin.class, CraftPiglin::new, createLiving(net.minecraft.world.entity.EntityType.PIGLIN)));
        register(new EntityTypeData<Object, Object>(EntityType.STRIDER, Strider.class, CraftStrider::new, createLiving(net.minecraft.world.entity.EntityType.STRIDER)));
        register(new EntityTypeData<Object, Object>(EntityType.ZOGLIN, Zoglin.class, CraftZoglin::new, createLiving(net.minecraft.world.entity.EntityType.ZOGLIN)));
        register(new EntityTypeData<Object, Object>(EntityType.PIGLIN_BRUTE, PiglinBrute.class, CraftPiglinBrute::new, createLiving(net.minecraft.world.entity.EntityType.PIGLIN_BRUTE)));
        register(new EntityTypeData<Object, Object>(EntityType.AXOLOTL, Axolotl.class, CraftAxolotl::new, createLiving(net.minecraft.world.entity.EntityType.AXOLOTL)));
        register(new EntityTypeData<Object, Object>(EntityType.GLOW_SQUID, GlowSquid.class, CraftGlowSquid::new, createLiving(net.minecraft.world.entity.EntityType.GLOW_SQUID)));
        register(new EntityTypeData<Object, Object>(EntityType.GOAT, Goat.class, CraftGoat::new, createLiving(net.minecraft.world.entity.EntityType.GOAT)));
        register(new EntityTypeData<Object, Object>(EntityType.ALLAY, Allay.class, CraftAllay::new, createLiving(net.minecraft.world.entity.EntityType.ALLAY)));
        register(new EntityTypeData<Object, Object>(EntityType.FROG, Frog.class, CraftFrog::new, createLiving(net.minecraft.world.entity.EntityType.FROG)));
        register(new EntityTypeData<Object, Object>(EntityType.TADPOLE, Tadpole.class, CraftTadpole::new, createLiving(net.minecraft.world.entity.EntityType.TADPOLE)));
        register(new EntityTypeData<Object, Object>(EntityType.WARDEN, Warden.class, CraftWarden::new, createLiving(net.minecraft.world.entity.EntityType.WARDEN)));
        register(new EntityTypeData<Object, Object>(EntityType.CAMEL, Camel.class, CraftCamel::new, createLiving(net.minecraft.world.entity.EntityType.CAMEL)));
        register(new EntityTypeData<Object, Object>(EntityType.SNIFFER, Sniffer.class, CraftSniffer::new, createLiving(net.minecraft.world.entity.EntityType.SNIFFER)));
        register(new EntityTypeData<Object, Object>(EntityType.BREEZE, Breeze.class, CraftBreeze::new, createLiving(net.minecraft.world.entity.EntityType.BREEZE)));
        register(new EntityTypeData<Object, Object>(EntityType.ARMADILLO, Armadillo.class, CraftArmadillo::new, createLiving(net.minecraft.world.entity.EntityType.ARMADILLO)));
        register(new EntityTypeData<Object, Object>(EntityType.CREAKING, Creaking.class, CraftCreaking::new, createLiving(net.minecraft.world.entity.EntityType.CREAKING)));
        register(new EntityTypeData<Object, Object>(EntityType.HAPPY_GHAST, HappyGhast.class, CraftHappyGhast::new, createLiving(net.minecraft.world.entity.EntityType.HAPPY_GHAST)));
        register(new EntityTypeData<Object, Object>(EntityType.COPPER_GOLEM, CopperGolem.class, CraftCopperGolem::new, createLiving(net.minecraft.world.entity.EntityType.COPPER_GOLEM)));
        register(new EntityTypeData<Object, Object>(EntityType.MANNEQUIN, Mannequin.class, CraftMannequin::new, createLiving(net.minecraft.world.entity.EntityType.MANNEQUIN)));
        register(new EntityTypeData<Object, Object>(EntityType.NAUTILUS, Nautilus.class, CraftNautilus::new, createLiving(net.minecraft.world.entity.EntityType.NAUTILUS)));
        register(new EntityTypeData<Object, Object>(EntityType.ZOMBIE_NAUTILUS, ZombieNautilus.class, CraftZombieNautilus::new, createLiving(net.minecraft.world.entity.EntityType.ZOMBIE_NAUTILUS)));
        register(new EntityTypeData<Object, Object>(EntityType.CAMEL_HUSK, CamelHusk.class, CraftCamelHusk::new, createLiving(net.minecraft.world.entity.EntityType.CAMEL_HUSK)));
        register(new EntityTypeData<Object, Object>(EntityType.PARCHED, Parched.class, CraftParched::new, createLiving(net.minecraft.world.entity.EntityType.PARCHED)));
        final Function<SpawnData, EnderDragon> dragonFunction = createLiving(net.minecraft.world.entity.EntityType.ENDER_DRAGON);
        register(new EntityTypeData<Object, Object>(EntityType.ENDER_DRAGON, (Class<?>)org.bukkit.entity.EnderDragon.class, (BiFunction<CraftServer, ?, ?>)CraftEnderDragon::new, spawnData -> {
            Preconditions.checkArgument(spawnData.normalWorld(), "Cannot spawn entity %s during world generation", org.bukkit.entity.EnderDragon.class.getName());
            return (EnderDragon)dragonFunction.apply(spawnData);
        }));
        register(new EntityTypeData<Object, Object>(EntityType.FIREBALL, LargeFireball.class, CraftLargeFireball::new, createFireball(net.minecraft.world.entity.EntityType.FIREBALL)));
        register(new EntityTypeData<Object, Object>(EntityType.SMALL_FIREBALL, SmallFireball.class, CraftSmallFireball::new, createFireball(net.minecraft.world.entity.EntityType.SMALL_FIREBALL)));
        register(new EntityTypeData<Object, Object>(EntityType.WITHER_SKULL, WitherSkull.class, CraftWitherSkull::new, createFireball(net.minecraft.world.entity.EntityType.WITHER_SKULL)));
        register(new EntityTypeData<Object, Object>(EntityType.DRAGON_FIREBALL, DragonFireball.class, CraftDragonFireball::new, createFireball(net.minecraft.world.entity.EntityType.DRAGON_FIREBALL)));
        register(new EntityTypeData<Object, Object>(EntityType.WIND_CHARGE, WindCharge.class, CraftWindCharge::new, createFireball(net.minecraft.world.entity.EntityType.WIND_CHARGE)));
        register(new EntityTypeData<Object, Object>(EntityType.BREEZE_WIND_CHARGE, BreezeWindCharge.class, CraftBreezeWindCharge::new, createFireball(net.minecraft.world.entity.EntityType.BREEZE_WIND_CHARGE)));
        register(new EntityTypeData<Object, Object>(EntityType.PAINTING, org.bukkit.entity.Painting.class, CraftPainting::new, createHanging(org.bukkit.entity.Painting.class, (spawnData, hangingData) -> {
            if (spawnData.normalWorld && hangingData.randomize()) {
                final Painting entity2 = Painting.create(spawnData.minecraftWorld(), hangingData.position(), hangingData.direction()).orElse(null);
                if (entity2 != null) {
                    return entity2;
                }
            }
            final Painting entity3 = new Painting(net.minecraft.world.entity.EntityType.PAINTING, spawnData.minecraftWorld());
            entity3.absSnapTo(spawnData.x(), spawnData.y(), spawnData.z(), spawnData.yaw(), spawnData.pitch());
            entity3.setDirection(hangingData.direction());
            return entity3;
        })));
        register(new EntityTypeData<Object, Object>(EntityType.ITEM_FRAME, ItemFrame.class, CraftItemFrame::new, createHanging(ItemFrame.class, (spawnData, hangingData) -> new net.minecraft.world.entity.decoration.ItemFrame(spawnData.minecraftWorld(), hangingData.position(), hangingData.direction()))));
        register(new EntityTypeData<Object, Object>(EntityType.GLOW_ITEM_FRAME, org.bukkit.entity.GlowItemFrame.class, CraftGlowItemFrame::new, createHanging(org.bukkit.entity.GlowItemFrame.class, (spawnData, hangingData) -> new GlowItemFrame(spawnData.minecraftWorld(), hangingData.position(), hangingData.direction()))));
        register(new EntityTypeData<Object, Object>(EntityType.ARROW, Arrow.class, CraftArrow::new, createAndMoveEmptyRot(net.minecraft.world.entity.EntityType.ARROW)));
        register(new EntityTypeData<Object, Object>(EntityType.ENDER_PEARL, EnderPearl.class, CraftEnderPearl::new, createAndMoveEmptyRot(net.minecraft.world.entity.EntityType.ENDER_PEARL)));
        register(new EntityTypeData<Object, Object>(EntityType.EXPERIENCE_BOTTLE, ThrownExpBottle.class, CraftThrownExpBottle::new, createAndMoveEmptyRot(net.minecraft.world.entity.EntityType.EXPERIENCE_BOTTLE)));
        register(new EntityTypeData<Object, Object>(EntityType.SPECTRAL_ARROW, SpectralArrow.class, CraftSpectralArrow::new, createAndMoveEmptyRot(net.minecraft.world.entity.EntityType.SPECTRAL_ARROW)));
        register(new EntityTypeData<Object, Object>(EntityType.END_CRYSTAL, EnderCrystal.class, CraftEnderCrystal::new, createAndMoveEmptyRot(net.minecraft.world.entity.EntityType.END_CRYSTAL)));
        register(new EntityTypeData<Object, Object>(EntityType.TRIDENT, Trident.class, CraftTrident::new, createAndMoveEmptyRot(net.minecraft.world.entity.EntityType.TRIDENT)));
        register(new EntityTypeData<Object, Object>(EntityType.LIGHTNING_BOLT, LightningStrike.class, CraftLightningStrike::new, createAndMoveEmptyRot(net.minecraft.world.entity.EntityType.LIGHTNING_BOLT)));
        register(new EntityTypeData<Object, Object>(EntityType.SHULKER_BULLET, ShulkerBullet.class, CraftShulkerBullet::new, createAndMove(net.minecraft.world.entity.EntityType.SHULKER_BULLET)));
        register(new EntityTypeData<Object, Object>(EntityType.LLAMA_SPIT, LlamaSpit.class, CraftLlamaSpit::new, createAndMove(net.minecraft.world.entity.EntityType.LLAMA_SPIT)));
        register(new EntityTypeData<Object, Object>(EntityType.OMINOUS_ITEM_SPAWNER, OminousItemSpawner.class, CraftOminousItemSpawner::new, createAndMove(net.minecraft.world.entity.EntityType.OMINOUS_ITEM_SPAWNER)));
        register(new EntityTypeData<Object, Object>(EntityType.ACACIA_BOAT, AcaciaBoat.class, CraftAcaciaBoat::new, createAndMove(net.minecraft.world.entity.EntityType.ACACIA_BOAT)));
        register(new EntityTypeData<Object, Object>(EntityType.ACACIA_CHEST_BOAT, AcaciaChestBoat.class, CraftAcaciaChestBoat::new, createAndMove(net.minecraft.world.entity.EntityType.ACACIA_CHEST_BOAT)));
        register(new EntityTypeData<Object, Object>(EntityType.BAMBOO_RAFT, BambooRaft.class, CraftBambooRaft::new, createAndMove(net.minecraft.world.entity.EntityType.BAMBOO_RAFT)));
        register(new EntityTypeData<Object, Object>(EntityType.BAMBOO_CHEST_RAFT, BambooChestRaft.class, CraftBambooChestRaft::new, createAndMove(net.minecraft.world.entity.EntityType.BAMBOO_CHEST_RAFT)));
        register(new EntityTypeData<Object, Object>(EntityType.BIRCH_BOAT, BirchBoat.class, CraftBirchBoat::new, createAndMove(net.minecraft.world.entity.EntityType.BIRCH_BOAT)));
        register(new EntityTypeData<Object, Object>(EntityType.BIRCH_CHEST_BOAT, BirchChestBoat.class, CraftBirchChestBoat::new, createAndMove(net.minecraft.world.entity.EntityType.BIRCH_CHEST_BOAT)));
        register(new EntityTypeData<Object, Object>(EntityType.CHERRY_BOAT, CherryBoat.class, CraftCherryBoat::new, createAndMove(net.minecraft.world.entity.EntityType.CHERRY_BOAT)));
        register(new EntityTypeData<Object, Object>(EntityType.CHERRY_CHEST_BOAT, CherryChestBoat.class, CraftCherryChestBoat::new, createAndMove(net.minecraft.world.entity.EntityType.CHERRY_CHEST_BOAT)));
        register(new EntityTypeData<Object, Object>(EntityType.DARK_OAK_BOAT, DarkOakBoat.class, CraftDarkOakBoat::new, createAndMove(net.minecraft.world.entity.EntityType.DARK_OAK_BOAT)));
        register(new EntityTypeData<Object, Object>(EntityType.DARK_OAK_CHEST_BOAT, DarkOakChestBoat.class, CraftDarkOakChestBoat::new, createAndMove(net.minecraft.world.entity.EntityType.DARK_OAK_CHEST_BOAT)));
        register(new EntityTypeData<Object, Object>(EntityType.JUNGLE_BOAT, JungleBoat.class, CraftJungleBoat::new, createAndMove(net.minecraft.world.entity.EntityType.JUNGLE_BOAT)));
        register(new EntityTypeData<Object, Object>(EntityType.JUNGLE_CHEST_BOAT, JungleChestBoat.class, CraftJungleChestBoat::new, createAndMove(net.minecraft.world.entity.EntityType.JUNGLE_CHEST_BOAT)));
        register(new EntityTypeData<Object, Object>(EntityType.MANGROVE_BOAT, MangroveBoat.class, CraftMangroveBoat::new, createAndMove(net.minecraft.world.entity.EntityType.MANGROVE_BOAT)));
        register(new EntityTypeData<Object, Object>(EntityType.MANGROVE_CHEST_BOAT, MangroveChestBoat.class, CraftMangroveChestBoat::new, createAndMove(net.minecraft.world.entity.EntityType.MANGROVE_CHEST_BOAT)));
        register(new EntityTypeData<Object, Object>(EntityType.OAK_BOAT, OakBoat.class, CraftOakBoat::new, createAndMove(net.minecraft.world.entity.EntityType.OAK_BOAT)));
        register(new EntityTypeData<Object, Object>(EntityType.OAK_CHEST_BOAT, OakChestBoat.class, CraftOakChestBoat::new, createAndMove(net.minecraft.world.entity.EntityType.OAK_CHEST_BOAT)));
        register(new EntityTypeData<Object, Object>(EntityType.PALE_OAK_BOAT, PaleOakBoat.class, CraftPaleOakBoat::new, createAndMove(net.minecraft.world.entity.EntityType.PALE_OAK_BOAT)));
        register(new EntityTypeData<Object, Object>(EntityType.PALE_OAK_CHEST_BOAT, PaleOakChestBoat.class, CraftPaleOakChestBoat::new, createAndMove(net.minecraft.world.entity.EntityType.PALE_OAK_CHEST_BOAT)));
        register(new EntityTypeData<Object, Object>(EntityType.SPRUCE_BOAT, SpruceBoat.class, CraftSpruceBoat::new, createAndMove(net.minecraft.world.entity.EntityType.SPRUCE_BOAT)));
        register(new EntityTypeData<Object, Object>(EntityType.SPRUCE_CHEST_BOAT, SpruceChestBoat.class, CraftSpruceChestBoat::new, createAndMove(net.minecraft.world.entity.EntityType.SPRUCE_CHEST_BOAT)));
        register(new EntityTypeData<Object, Object>(EntityType.MARKER, Marker.class, CraftMarker::new, createAndSetPos(net.minecraft.world.entity.EntityType.MARKER)));
        register(new EntityTypeData<Object, Object>(EntityType.BLOCK_DISPLAY, BlockDisplay.class, CraftBlockDisplay::new, combine((Function<SpawnData, Object>)createAndSetPos((net.minecraft.world.entity.EntityType<R>)net.minecraft.world.entity.EntityType.BLOCK_DISPLAY), (BiConsumer<SpawnData, ? super Object>)CraftEntityTypes.ROT)));
        register(new EntityTypeData<Object, Object>(EntityType.INTERACTION, Interaction.class, CraftInteraction::new, createAndSetPos(net.minecraft.world.entity.EntityType.INTERACTION)));
        register(new EntityTypeData<Object, Object>(EntityType.ITEM_DISPLAY, ItemDisplay.class, CraftItemDisplay::new, combine((Function<SpawnData, Object>)createAndSetPos((net.minecraft.world.entity.EntityType<R>)net.minecraft.world.entity.EntityType.ITEM_DISPLAY), (BiConsumer<SpawnData, ? super Object>)CraftEntityTypes.ROT)));
        register(new EntityTypeData<Object, Object>(EntityType.TEXT_DISPLAY, TextDisplay.class, CraftTextDisplay::new, combine((Function<SpawnData, Object>)createAndSetPos((net.minecraft.world.entity.EntityType<R>)net.minecraft.world.entity.EntityType.TEXT_DISPLAY), (BiConsumer<SpawnData, ? super Object>)CraftEntityTypes.ROT)));
        register(new EntityTypeData<Object, Object>(EntityType.ITEM, (Class<?>)Item.class, (BiFunction<CraftServer, ?, ?>)CraftItem::new, spawnData -> {
            final ItemStack itemStack = new ItemStack(Items.STONE);
            final ItemEntity item = new ItemEntity(spawnData.minecraftWorld(), spawnData.x(), spawnData.y(), spawnData.z(), itemStack);
            item.setPickUpDelay(10);
            CraftEntityTypes.CLEAR_MOVE_IF_NOT_RANDOMIZED.accept(spawnData, item);
            return item;
        }));
        register(new EntityTypeData<Object, Object>(EntityType.EXPERIENCE_ORB, org.bukkit.entity.ExperienceOrb.class, CraftExperienceOrb::new, combine(combine(spawnData -> new ExperienceOrb(spawnData.minecraftWorld(), spawnData.x(), spawnData.y(), spawnData.z(), 0, org.bukkit.entity.ExperienceOrb.SpawnReason.CUSTOM, null, null), (BiConsumer<SpawnData, ? super ExperienceOrb>)CraftEntityTypes.CLEAR_MOVE_IF_NOT_RANDOMIZED), (spawnData, experienceOrb) -> {
            if (!spawnData.randomizeData()) {
                experienceOrb.setYRot(0.0f);
            }
            return;
        })));
        register(new EntityTypeData<Object, Object>(EntityType.AREA_EFFECT_CLOUD, AreaEffectCloud.class, CraftAreaEffectCloud::new, createAndMove(net.minecraft.world.entity.EntityType.AREA_EFFECT_CLOUD)));
        register(new EntityTypeData<Object, Object>(EntityType.EGG, (Class<?>)Egg.class, (BiFunction<CraftServer, ?, ?>)CraftEgg::new, spawnData -> {
            new ThrownEgg(spawnData.minecraftWorld(), spawnData.x(), spawnData.y(), spawnData.z(), new ItemStack(Items.EGG));
            return;
        }));
        register(new EntityTypeData<Object, Object>(EntityType.LEASH_KNOT, (Class<?>)LeashHitch.class, (BiFunction<CraftServer, ?, ?>)CraftLeash::new, spawnData -> new LeashFenceKnotEntity(spawnData.minecraftWorld(), BlockPos.containing(spawnData.x(), spawnData.y(), spawnData.z()))));
        register(new EntityTypeData<Object, Object>(EntityType.SNOWBALL, (Class<?>)org.bukkit.entity.Snowball.class, (BiFunction<CraftServer, ?, ?>)CraftSnowball::new, spawnData -> {
            new Snowball(spawnData.minecraftWorld(), spawnData.x(), spawnData.y(), spawnData.z(), new ItemStack(Items.SNOWBALL));
            return;
        }));
        register(new EntityTypeData<Object, Object>(EntityType.EYE_OF_ENDER, (Class<?>)EnderSignal.class, (BiFunction<CraftServer, ?, ?>)CraftEnderSignal::new, spawnData -> new EyeOfEnder(spawnData.minecraftWorld(), spawnData.x(), spawnData.y(), spawnData.z())));
        register(new EntityTypeData<Object, Object>(EntityType.SPLASH_POTION, (Class<?>)SplashPotion.class, (BiFunction<CraftServer, ?, ?>)CraftThrownSplashPotion::new, spawnData -> {
            new ThrownSplashPotion(spawnData.minecraftWorld(), spawnData.x(), spawnData.y(), spawnData.z(), new ItemStack(Items.SPLASH_POTION));
            return;
        }));
        register(new EntityTypeData<Object, Object>(EntityType.LINGERING_POTION, (Class<?>)LingeringPotion.class, (BiFunction<CraftServer, ?, ?>)CraftThrownLingeringPotion::new, spawnData -> {
            new ThrownLingeringPotion(spawnData.minecraftWorld(), spawnData.x(), spawnData.y(), spawnData.z(), new ItemStack(Items.LINGERING_POTION));
            return;
        }));
        register(new EntityTypeData<Object, Object>(EntityType.TNT, TNTPrimed.class, CraftTNTPrimed::new, combine(spawnData -> new PrimedTnt(spawnData.minecraftWorld(), spawnData.x(), spawnData.y(), spawnData.z(), null), (BiConsumer<SpawnData, ? super PrimedTnt>)CraftEntityTypes.CLEAR_MOVE_IF_NOT_RANDOMIZED)));
        register(new EntityTypeData<Object, Object>(EntityType.FALLING_BLOCK, (Class<?>)FallingBlock.class, (BiFunction<CraftServer, ?, ?>)CraftFallingBlock::new, spawnData -> {
            final BlockPos pos = BlockPos.containing(spawnData.x(), spawnData.y(), spawnData.z());
            return new FallingBlockEntity(spawnData.minecraftWorld(), spawnData.x(), spawnData.y(), spawnData.z(), spawnData.world().getBlockState(pos));
        }));
        register(new EntityTypeData<Object, Object>(EntityType.FIREWORK_ROCKET, (Class<?>)Firework.class, (BiFunction<CraftServer, ?, ?>)CraftFirework::new, spawnData -> {
            final FireworkRocketEntity entity4 = new FireworkRocketEntity(spawnData.minecraftWorld(), spawnData.x(), spawnData.y(), spawnData.z(), FireworkRocketEntity.getDefaultItem());
            if (!spawnData.randomizeData()) {
                entity4.setDeltaMovement(0.0, 0.05, 0.0);
                entity4.lifetime = 16;
            }
            return entity4;
        }));
        register(new EntityTypeData<Object, Object>(EntityType.EVOKER_FANGS, (Class<?>)org.bukkit.entity.EvokerFangs.class, (BiFunction<CraftServer, ?, ?>)CraftEvokerFangs::new, spawnData -> new EvokerFangs(spawnData.minecraftWorld(), spawnData.x(), spawnData.y(), spawnData.z(), (float)Math.toRadians(spawnData.yaw()), 0, null)));
        register(new EntityTypeData<Object, Object>(EntityType.COMMAND_BLOCK_MINECART, CommandMinecart.class, CraftMinecartCommand::new, createMinecart(net.minecraft.world.entity.EntityType.COMMAND_BLOCK_MINECART)));
        register(new EntityTypeData<Object, Object>(EntityType.MINECART, RideableMinecart.class, CraftMinecartRideable::new, createMinecart(net.minecraft.world.entity.EntityType.MINECART)));
        register(new EntityTypeData<Object, Object>(EntityType.CHEST_MINECART, StorageMinecart.class, CraftMinecartChest::new, createMinecart(net.minecraft.world.entity.EntityType.CHEST_MINECART)));
        register(new EntityTypeData<Object, Object>(EntityType.FURNACE_MINECART, PoweredMinecart.class, CraftMinecartFurnace::new, createMinecart(net.minecraft.world.entity.EntityType.FURNACE_MINECART)));
        register(new EntityTypeData<Object, Object>(EntityType.TNT_MINECART, ExplosiveMinecart.class, CraftMinecartTNT::new, createMinecart(net.minecraft.world.entity.EntityType.TNT_MINECART)));
        register(new EntityTypeData<Object, Object>(EntityType.HOPPER_MINECART, HopperMinecart.class, CraftMinecartHopper::new, createMinecart(net.minecraft.world.entity.EntityType.HOPPER_MINECART)));
        register(new EntityTypeData<Object, Object>(EntityType.SPAWNER_MINECART, SpawnerMinecart.class, CraftMinecartMobSpawner::new, createMinecart(net.minecraft.world.entity.EntityType.SPAWNER_MINECART)));
        register(new EntityTypeData<Object, Object>(EntityType.FISHING_BOBBER, FishHook.class, CraftFishHook::new, null));
        register(new EntityTypeData<Object, Object>(EntityType.PLAYER, org.bukkit.entity.Player.class, CraftPlayer::new, null));
    }
    
    record EntityTypeData<E extends org.bukkit.entity.Entity, M extends Entity>(EntityType entityType, Class<E> entityClass, BiFunction<CraftServer, M, E> convertFunction, Function<SpawnData, M> spawnFunction) {}
    
    record SpawnData(WorldGenLevel world, Location location, boolean randomizeData, boolean normalWorld) {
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
    
    record HangingData(boolean randomize, BlockPos position, Direction direction) {}
}
