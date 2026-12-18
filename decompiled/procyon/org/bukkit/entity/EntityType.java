// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import java.util.HashMap;
import org.bukkit.entity.minecart.ExplosiveMinecart;
import org.bukkit.entity.boat.SpruceChestBoat;
import org.bukkit.entity.boat.SpruceBoat;
import org.bukkit.entity.minecart.SpawnerMinecart;
import org.bukkit.entity.boat.PaleOakChestBoat;
import org.bukkit.entity.boat.PaleOakBoat;
import org.bukkit.entity.boat.OakChestBoat;
import org.bukkit.entity.boat.OakBoat;
import org.bukkit.entity.minecart.RideableMinecart;
import org.bukkit.entity.boat.MangroveChestBoat;
import org.bukkit.entity.boat.MangroveBoat;
import org.bukkit.entity.boat.JungleChestBoat;
import org.bukkit.entity.boat.JungleBoat;
import org.bukkit.entity.minecart.HopperMinecart;
import org.bukkit.entity.minecart.PoweredMinecart;
import org.bukkit.entity.boat.DarkOakChestBoat;
import org.bukkit.entity.boat.DarkOakBoat;
import org.bukkit.entity.minecart.CommandMinecart;
import org.bukkit.entity.minecart.StorageMinecart;
import org.bukkit.entity.boat.CherryChestBoat;
import org.bukkit.entity.boat.CherryBoat;
import org.bukkit.entity.boat.BirchChestBoat;
import org.bukkit.entity.boat.BirchBoat;
import org.bukkit.entity.boat.BambooRaft;
import org.bukkit.entity.boat.BambooChestRaft;
import org.bukkit.entity.boat.AcaciaChestBoat;
import org.bukkit.entity.boat.AcaciaBoat;
import org.bukkit.attribute.Attributable;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.ApiStatus;
import java.util.Locale;
import org.jetbrains.annotations.NotNull;
import com.google.common.base.Preconditions;
import org.jetbrains.annotations.Nullable;
import java.util.Map;
import org.bukkit.NamespacedKey;
import io.papermc.paper.world.flag.FeatureDependant;
import org.bukkit.Translatable;
import org.bukkit.Keyed;

public enum EntityType implements Keyed, Translatable, net.kyori.adventure.translation.Translatable, FeatureDependant
{
    ACACIA_BOAT("acacia_boat", (Class<? extends Entity>)AcaciaBoat.class, -1), 
    ACACIA_CHEST_BOAT("acacia_chest_boat", (Class<? extends Entity>)AcaciaChestBoat.class, -1), 
    ALLAY("allay", (Class<? extends Entity>)Allay.class, -1), 
    AREA_EFFECT_CLOUD("area_effect_cloud", (Class<? extends Entity>)AreaEffectCloud.class, 3), 
    ARMADILLO("armadillo", (Class<? extends Entity>)Armadillo.class, -1), 
    ARMOR_STAND("armor_stand", (Class<? extends Entity>)ArmorStand.class, 30), 
    ARROW("arrow", (Class<? extends Entity>)Arrow.class, 10), 
    AXOLOTL("axolotl", (Class<? extends Entity>)Axolotl.class, -1), 
    BAMBOO_CHEST_RAFT("bamboo_chest_raft", (Class<? extends Entity>)BambooChestRaft.class, -1), 
    BAMBOO_RAFT("bamboo_raft", (Class<? extends Entity>)BambooRaft.class, -1), 
    BAT("bat", (Class<? extends Entity>)Bat.class, 65), 
    BEE("bee", (Class<? extends Entity>)Bee.class, -1), 
    BIRCH_BOAT("birch_boat", (Class<? extends Entity>)BirchBoat.class, -1), 
    BIRCH_CHEST_BOAT("birch_chest_boat", (Class<? extends Entity>)BirchChestBoat.class, -1), 
    BLAZE("blaze", (Class<? extends Entity>)Blaze.class, 61), 
    BLOCK_DISPLAY("block_display", (Class<? extends Entity>)BlockDisplay.class, -1), 
    BOGGED("bogged", (Class<? extends Entity>)Bogged.class, -1), 
    BREEZE("breeze", (Class<? extends Entity>)Breeze.class, -1), 
    BREEZE_WIND_CHARGE("breeze_wind_charge", (Class<? extends Entity>)BreezeWindCharge.class, -1), 
    CAMEL("camel", (Class<? extends Entity>)Camel.class, -1), 
    CAMEL_HUSK("camel_husk", (Class<? extends Entity>)CamelHusk.class, -1), 
    CAT("cat", (Class<? extends Entity>)Cat.class, -1), 
    CAVE_SPIDER("cave_spider", (Class<? extends Entity>)CaveSpider.class, 59), 
    CHERRY_BOAT("cherry_boat", (Class<? extends Entity>)CherryBoat.class, -1), 
    CHERRY_CHEST_BOAT("cherry_chest_boat", (Class<? extends Entity>)CherryChestBoat.class, -1), 
    CHEST_MINECART("chest_minecart", (Class<? extends Entity>)StorageMinecart.class, 43), 
    CHICKEN("chicken", (Class<? extends Entity>)Chicken.class, 93), 
    COD("cod", (Class<? extends Entity>)Cod.class, -1), 
    COMMAND_BLOCK_MINECART("command_block_minecart", (Class<? extends Entity>)CommandMinecart.class, 40), 
    COPPER_GOLEM("copper_golem", (Class<? extends Entity>)CopperGolem.class, -1), 
    COW("cow", (Class<? extends Entity>)Cow.class, 92), 
    CREAKING("creaking", (Class<? extends Entity>)Creaking.class, -1), 
    CREEPER("creeper", (Class<? extends Entity>)Creeper.class, 50), 
    DARK_OAK_BOAT("dark_oak_boat", (Class<? extends Entity>)DarkOakBoat.class, -1), 
    DARK_OAK_CHEST_BOAT("dark_oak_chest_boat", (Class<? extends Entity>)DarkOakChestBoat.class, -1), 
    DOLPHIN("dolphin", (Class<? extends Entity>)Dolphin.class, -1), 
    DONKEY("donkey", (Class<? extends Entity>)Donkey.class, 31), 
    DRAGON_FIREBALL("dragon_fireball", (Class<? extends Entity>)DragonFireball.class, 26), 
    DROWNED("drowned", (Class<? extends Entity>)Drowned.class, -1), 
    EGG("egg", (Class<? extends Entity>)Egg.class, 7), 
    ELDER_GUARDIAN("elder_guardian", (Class<? extends Entity>)ElderGuardian.class, 4), 
    END_CRYSTAL("end_crystal", (Class<? extends Entity>)EnderCrystal.class, 200), 
    ENDER_DRAGON("ender_dragon", (Class<? extends Entity>)EnderDragon.class, 63), 
    ENDER_PEARL("ender_pearl", (Class<? extends Entity>)EnderPearl.class, 14), 
    ENDERMAN("enderman", (Class<? extends Entity>)Enderman.class, 58), 
    ENDERMITE("endermite", (Class<? extends Entity>)Endermite.class, 67), 
    EVOKER("evoker", (Class<? extends Entity>)Evoker.class, 34), 
    EVOKER_FANGS("evoker_fangs", (Class<? extends Entity>)EvokerFangs.class, 33), 
    EXPERIENCE_BOTTLE("experience_bottle", (Class<? extends Entity>)ThrownExpBottle.class, 17), 
    EXPERIENCE_ORB("experience_orb", (Class<? extends Entity>)ExperienceOrb.class, 2), 
    EYE_OF_ENDER("eye_of_ender", (Class<? extends Entity>)EnderSignal.class, 15), 
    FALLING_BLOCK("falling_block", (Class<? extends Entity>)FallingBlock.class, 21), 
    FIREBALL("fireball", (Class<? extends Entity>)Fireball.class, 12), 
    FIREWORK_ROCKET("firework_rocket", (Class<? extends Entity>)Firework.class, 22), 
    FISHING_BOBBER("fishing_bobber", (Class<? extends Entity>)FishHook.class, -1, false), 
    FOX("fox", (Class<? extends Entity>)Fox.class, -1), 
    FROG("frog", (Class<? extends Entity>)Frog.class, -1), 
    FURNACE_MINECART("furnace_minecart", (Class<? extends Entity>)PoweredMinecart.class, 44), 
    GHAST("ghast", (Class<? extends Entity>)Ghast.class, 56), 
    GIANT("giant", (Class<? extends Entity>)Giant.class, 53), 
    GLOW_ITEM_FRAME("glow_item_frame", (Class<? extends Entity>)GlowItemFrame.class, -1), 
    GLOW_SQUID("glow_squid", (Class<? extends Entity>)GlowSquid.class, -1), 
    GOAT("goat", (Class<? extends Entity>)Goat.class, -1), 
    GUARDIAN("guardian", (Class<? extends Entity>)Guardian.class, 68), 
    HAPPY_GHAST("happy_ghast", (Class<? extends Entity>)HappyGhast.class, -1), 
    HOGLIN("hoglin", (Class<? extends Entity>)Hoglin.class, -1), 
    HOPPER_MINECART("hopper_minecart", (Class<? extends Entity>)HopperMinecart.class, 46), 
    HORSE("horse", (Class<? extends Entity>)Horse.class, 100), 
    HUSK("husk", (Class<? extends Entity>)Husk.class, 23), 
    ILLUSIONER("illusioner", (Class<? extends Entity>)Illusioner.class, 37), 
    INTERACTION("interaction", (Class<? extends Entity>)Interaction.class, -1), 
    IRON_GOLEM("iron_golem", (Class<? extends Entity>)IronGolem.class, 99), 
    ITEM("item", (Class<? extends Entity>)Item.class, 1), 
    ITEM_DISPLAY("item_display", (Class<? extends Entity>)ItemDisplay.class, -1), 
    ITEM_FRAME("item_frame", (Class<? extends Entity>)ItemFrame.class, 18), 
    JUNGLE_BOAT("jungle_boat", (Class<? extends Entity>)JungleBoat.class, -1), 
    JUNGLE_CHEST_BOAT("jungle_chest_boat", (Class<? extends Entity>)JungleChestBoat.class, -1), 
    LEASH_KNOT("leash_knot", (Class<? extends Entity>)LeashHitch.class, 8), 
    LIGHTNING_BOLT("lightning_bolt", (Class<? extends Entity>)LightningStrike.class, -1), 
    LINGERING_POTION("lingering_potion", (Class<? extends Entity>)LingeringPotion.class, -1), 
    LLAMA("llama", (Class<? extends Entity>)Llama.class, 103), 
    LLAMA_SPIT("llama_spit", (Class<? extends Entity>)LlamaSpit.class, 104), 
    MAGMA_CUBE("magma_cube", (Class<? extends Entity>)MagmaCube.class, 62), 
    MANGROVE_BOAT("mangrove_boat", (Class<? extends Entity>)MangroveBoat.class, -1), 
    MANGROVE_CHEST_BOAT("mangrove_chest_boat", (Class<? extends Entity>)MangroveChestBoat.class, -1), 
    MANNEQUIN("mannequin", (Class<? extends Entity>)Mannequin.class, -1), 
    MARKER("marker", (Class<? extends Entity>)Marker.class, -1), 
    MINECART("minecart", (Class<? extends Entity>)RideableMinecart.class, 42), 
    MOOSHROOM("mooshroom", (Class<? extends Entity>)MushroomCow.class, 96), 
    MULE("mule", (Class<? extends Entity>)Mule.class, 32), 
    NAUTILUS("nautilus", (Class<? extends Entity>)Nautilus.class, -1), 
    OAK_BOAT("oak_boat", (Class<? extends Entity>)OakBoat.class, -1), 
    OAK_CHEST_BOAT("oak_chest_boat", (Class<? extends Entity>)OakChestBoat.class, -1), 
    OCELOT("ocelot", (Class<? extends Entity>)Ocelot.class, 98), 
    OMINOUS_ITEM_SPAWNER("ominous_item_spawner", (Class<? extends Entity>)OminousItemSpawner.class, -1), 
    PAINTING("painting", (Class<? extends Entity>)Painting.class, 9), 
    PALE_OAK_BOAT("pale_oak_boat", (Class<? extends Entity>)PaleOakBoat.class, -1), 
    PALE_OAK_CHEST_BOAT("pale_oak_chest_boat", (Class<? extends Entity>)PaleOakChestBoat.class, -1), 
    PANDA("panda", (Class<? extends Entity>)Panda.class, -1), 
    PARCHED("parched", (Class<? extends Entity>)Parched.class, -1), 
    PARROT("parrot", (Class<? extends Entity>)Parrot.class, 105), 
    PHANTOM("phantom", (Class<? extends Entity>)Phantom.class, -1), 
    PIG("pig", (Class<? extends Entity>)Pig.class, 90), 
    PIGLIN("piglin", (Class<? extends Entity>)Piglin.class, -1), 
    PIGLIN_BRUTE("piglin_brute", (Class<? extends Entity>)PiglinBrute.class, -1), 
    PILLAGER("pillager", (Class<? extends Entity>)Pillager.class, -1), 
    PLAYER("player", (Class<? extends Entity>)Player.class, -1, false), 
    POLAR_BEAR("polar_bear", (Class<? extends Entity>)PolarBear.class, 102), 
    PUFFERFISH("pufferfish", (Class<? extends Entity>)PufferFish.class, -1), 
    RABBIT("rabbit", (Class<? extends Entity>)Rabbit.class, 101), 
    RAVAGER("ravager", (Class<? extends Entity>)Ravager.class, -1), 
    SALMON("salmon", (Class<? extends Entity>)Salmon.class, -1), 
    SHEEP("sheep", (Class<? extends Entity>)Sheep.class, 91), 
    SHULKER("shulker", (Class<? extends Entity>)Shulker.class, 69), 
    SHULKER_BULLET("shulker_bullet", (Class<? extends Entity>)ShulkerBullet.class, 25), 
    SILVERFISH("silverfish", (Class<? extends Entity>)Silverfish.class, 60), 
    SKELETON("skeleton", (Class<? extends Entity>)Skeleton.class, 51), 
    SKELETON_HORSE("skeleton_horse", (Class<? extends Entity>)SkeletonHorse.class, 28), 
    SLIME("slime", (Class<? extends Entity>)Slime.class, 55), 
    SMALL_FIREBALL("small_fireball", (Class<? extends Entity>)SmallFireball.class, 13), 
    SNIFFER("sniffer", (Class<? extends Entity>)Sniffer.class, -1), 
    SNOW_GOLEM("snow_golem", (Class<? extends Entity>)Snowman.class, 97), 
    SNOWBALL("snowball", (Class<? extends Entity>)Snowball.class, 11), 
    SPAWNER_MINECART("spawner_minecart", (Class<? extends Entity>)SpawnerMinecart.class, 47), 
    SPECTRAL_ARROW("spectral_arrow", (Class<? extends Entity>)SpectralArrow.class, 24), 
    SPIDER("spider", (Class<? extends Entity>)Spider.class, 52), 
    SPLASH_POTION("splash_potion", (Class<? extends Entity>)SplashPotion.class, 16), 
    SPRUCE_BOAT("spruce_boat", (Class<? extends Entity>)SpruceBoat.class, -1), 
    SPRUCE_CHEST_BOAT("spruce_chest_boat", (Class<? extends Entity>)SpruceChestBoat.class, -1), 
    SQUID("squid", (Class<? extends Entity>)Squid.class, 94), 
    STRAY("stray", (Class<? extends Entity>)Stray.class, 6), 
    STRIDER("strider", (Class<? extends Entity>)Strider.class, -1), 
    TADPOLE("tadpole", (Class<? extends Entity>)Tadpole.class, -1), 
    TEXT_DISPLAY("text_display", (Class<? extends Entity>)TextDisplay.class, -1), 
    TNT("tnt", (Class<? extends Entity>)TNTPrimed.class, 20), 
    TNT_MINECART("tnt_minecart", (Class<? extends Entity>)ExplosiveMinecart.class, 45), 
    TRADER_LLAMA("trader_llama", (Class<? extends Entity>)TraderLlama.class, -1), 
    TRIDENT("trident", (Class<? extends Entity>)Trident.class, -1), 
    TROPICAL_FISH("tropical_fish", (Class<? extends Entity>)TropicalFish.class, -1), 
    TURTLE("turtle", (Class<? extends Entity>)Turtle.class, -1), 
    VEX("vex", (Class<? extends Entity>)Vex.class, 35), 
    VILLAGER("villager", (Class<? extends Entity>)Villager.class, 120), 
    VINDICATOR("vindicator", (Class<? extends Entity>)Vindicator.class, 36), 
    WANDERING_TRADER("wandering_trader", (Class<? extends Entity>)WanderingTrader.class, -1), 
    WARDEN("warden", (Class<? extends Entity>)Warden.class, -1), 
    WIND_CHARGE("wind_charge", (Class<? extends Entity>)WindCharge.class, -1), 
    WITCH("witch", (Class<? extends Entity>)Witch.class, 66), 
    WITHER("wither", (Class<? extends Entity>)Wither.class, 64), 
    WITHER_SKELETON("wither_skeleton", (Class<? extends Entity>)WitherSkeleton.class, 5), 
    WITHER_SKULL("wither_skull", (Class<? extends Entity>)WitherSkull.class, 19), 
    WOLF("wolf", (Class<? extends Entity>)Wolf.class, 95), 
    ZOGLIN("zoglin", (Class<? extends Entity>)Zoglin.class, -1), 
    ZOMBIE("zombie", (Class<? extends Entity>)Zombie.class, 54), 
    ZOMBIE_HORSE("zombie_horse", (Class<? extends Entity>)ZombieHorse.class, 29), 
    ZOMBIE_NAUTILUS("zombie_nautilus", (Class<? extends Entity>)ZombieNautilus.class, -1), 
    ZOMBIE_VILLAGER("zombie_villager", (Class<? extends Entity>)ZombieVillager.class, 27), 
    ZOMBIFIED_PIGLIN("zombified_piglin", (Class<? extends Entity>)PigZombie.class, 57), 
    UNKNOWN((String)null, (Class<? extends Entity>)null, -1, false);
    
    private final String name;
    private final Class<? extends Entity> clazz;
    private final short typeId;
    private final boolean independent;
    private final boolean living;
    private final NamespacedKey key;
    private static final Map<String, EntityType> NAME_MAP;
    private static final Map<Short, EntityType> ID_MAP;
    
    private EntityType(final String name, final Class<? extends Entity> clazz, final int typeId) {
        this(name, clazz, typeId, true);
    }
    
    private EntityType(final String name, final Class<? extends Entity> clazz, final int typeId, final boolean independent) {
        this.name = name;
        this.clazz = clazz;
        this.typeId = (short)typeId;
        this.independent = independent;
        this.living = (clazz != null && LivingEntity.class.isAssignableFrom(clazz));
        this.key = ((name == null) ? null : NamespacedKey.minecraft(name));
    }
    
    @Deprecated(since = "1.6.2")
    @Nullable
    public String getName() {
        return this.name;
    }
    
    @NotNull
    @Override
    public NamespacedKey getKey() {
        Preconditions.checkArgument(this.key != null, (Object)"EntityType doesn't have key! Is it UNKNOWN?");
        return this.key;
    }
    
    @Nullable
    public Class<? extends Entity> getEntityClass() {
        return this.clazz;
    }
    
    @Deprecated(since = "1.6.2", forRemoval = true)
    public short getTypeId() {
        return this.typeId;
    }
    
    @ApiStatus.Internal
    @Contract("null -> null")
    @Nullable
    public static EntityType fromName(@Nullable final String name) {
        if (name == null) {
            return null;
        }
        return EntityType.NAME_MAP.get(name.toLowerCase(Locale.ROOT));
    }
    
    @Deprecated(since = "1.6.2", forRemoval = true)
    @Nullable
    public static EntityType fromId(final int id) {
        if (id > 32767) {
            return null;
        }
        return EntityType.ID_MAP.get((short)id);
    }
    
    public boolean isSpawnable() {
        return this.independent;
    }
    
    public boolean isAlive() {
        return this.living;
    }
    
    @Deprecated(forRemoval = true)
    @NotNull
    @Override
    public String getTranslationKey() {
        return Bukkit.getUnsafe().getTranslationKey(this);
    }
    
    @NotNull
    @Override
    public String translationKey() {
        Preconditions.checkArgument(this != EntityType.UNKNOWN, (Object)"UNKNOWN entities do not have translation keys");
        return Bukkit.getUnsafe().getTranslationKey(this);
    }
    
    public boolean hasDefaultAttributes() {
        return Bukkit.getUnsafe().hasDefaultEntityAttributes(this.key);
    }
    
    @NotNull
    public Attributable getDefaultAttributes() {
        return Bukkit.getUnsafe().getDefaultEntityAttributes(this.key);
    }
    
    static {
        NAME_MAP = new HashMap<String, EntityType>();
        ID_MAP = new HashMap<Short, EntityType>();
        for (final EntityType type : values()) {
            if (type.name != null) {
                EntityType.NAME_MAP.put(type.name.toLowerCase(Locale.ROOT), type);
            }
            if (type.typeId > 0) {
                EntityType.ID_MAP.put(type.typeId, type);
            }
        }
    }
}
