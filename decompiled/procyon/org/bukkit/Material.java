// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit;

import com.google.common.collect.Maps;
import org.bukkit.material.SpawnEgg;
import org.bukkit.material.Dye;
import org.bukkit.material.Coal;
import org.bukkit.material.Banner;
import org.bukkit.material.FlowerPot;
import org.bukkit.material.Command;
import org.bukkit.material.CocoaPlant;
import org.bukkit.material.WoodenStep;
import org.bukkit.material.Cauldron;
import org.bukkit.material.NetherWarts;
import org.bukkit.material.Vine;
import org.bukkit.material.Mushroom;
import org.bukkit.material.SmoothBrick;
import org.bukkit.material.MonsterEggs;
import org.bukkit.material.Diode;
import org.bukkit.material.Pumpkin;
import org.bukkit.material.Button;
import org.bukkit.material.RedstoneTorch;
import org.bukkit.material.PressurePlate;
import org.bukkit.material.Lever;
import org.bukkit.material.Rails;
import org.bukkit.material.Crops;
import org.bukkit.material.Torch;
import org.bukkit.material.Step;
import org.bukkit.material.Wool;
import org.bukkit.material.PistonExtensionMaterial;
import org.bukkit.material.LongGrass;
import org.bukkit.material.PistonBaseMaterial;
import org.bukkit.material.DetectorRail;
import org.bukkit.material.PoweredRail;
import org.bukkit.material.Sandstone;
import org.bukkit.material.Tree;
import org.bukkit.material.Wood;
import org.bukkit.block.data.type.Vault;
import org.bukkit.block.data.type.TurtleEgg;
import org.bukkit.block.data.type.TripwireHook;
import org.bukkit.block.data.type.Tripwire;
import org.bukkit.block.data.type.TrialSpawner;
import org.bukkit.block.data.type.TNT;
import org.bukkit.block.data.type.TestBlock;
import org.bukkit.block.data.Brushable;
import org.bukkit.block.data.type.StructureBlock;
import org.bukkit.block.data.type.Snow;
import org.bukkit.block.data.Hatchable;
import org.bukkit.block.data.type.SmallDripleaf;
import org.bukkit.block.data.type.SeaPickle;
import org.bukkit.block.data.type.SculkVein;
import org.bukkit.block.data.type.SculkShrieker;
import org.bukkit.block.data.type.SculkSensor;
import org.bukkit.block.data.type.SculkCatalyst;
import org.bukkit.block.data.type.Scaffolding;
import org.bukkit.block.data.type.RespawnAnchor;
import org.bukkit.block.data.type.ResinClump;
import org.bukkit.block.data.type.Repeater;
import org.bukkit.block.data.type.RedstoneWire;
import org.bukkit.block.data.type.RedstoneWallTorch;
import org.bukkit.block.data.Rail;
import org.bukkit.block.data.type.PointedDripstone;
import org.bukkit.block.data.type.PitcherCrop;
import org.bukkit.block.data.type.PistonHead;
import org.bukkit.block.data.type.Piston;
import org.bukkit.block.data.type.FlowerBed;
import org.bukkit.block.data.type.MossyCarpet;
import org.bukkit.block.data.type.HangingMoss;
import org.bukkit.block.data.type.Observer;
import org.bukkit.block.data.type.NoteBlock;
import org.bukkit.block.data.type.TechnicalPiston;
import org.bukkit.block.data.type.MangrovePropagule;
import org.bukkit.block.data.type.Light;
import org.bukkit.block.data.type.Lectern;
import org.bukkit.block.data.type.LeafLitter;
import org.bukkit.block.data.Bisected;
import org.bukkit.block.data.type.Ladder;
import org.bukkit.block.data.type.Jukebox;
import org.bukkit.block.data.type.Jigsaw;
import org.bukkit.block.data.type.Hopper;
import org.bukkit.block.data.AnaloguePowerable;
import org.bukkit.block.data.type.Grindstone;
import org.bukkit.block.data.Snowable;
import org.bukkit.block.data.type.GlowLichen;
import org.bukkit.block.data.type.Fire;
import org.bukkit.block.data.type.Farmland;
import org.bukkit.block.data.type.LightningRod;
import org.bukkit.block.data.type.EnderChest;
import org.bukkit.block.data.type.EndPortalFrame;
import org.bukkit.block.data.type.DriedGhast;
import org.bukkit.block.data.type.Dispenser;
import org.bukkit.block.data.type.DecoratedPot;
import org.bukkit.block.data.type.DaylightDetector;
import org.bukkit.block.data.type.WallSkull;
import org.bukkit.block.data.type.Skull;
import org.bukkit.block.data.type.CreakingHeart;
import org.bukkit.block.data.type.Crafter;
import org.bukkit.block.data.type.Lantern;
import org.bukkit.block.data.type.CopperGolemStatue;
import org.bukkit.block.data.type.Chain;
import org.bukkit.block.data.type.CopperBulb;
import org.bukkit.block.data.Levelled;
import org.bukkit.block.data.type.Comparator;
import org.bukkit.block.data.type.Cocoa;
import org.bukkit.block.data.type.ChiseledBookshelf;
import org.bukkit.block.data.type.Chest;
import org.bukkit.block.data.type.CommandBlock;
import org.bukkit.block.data.type.CaveVinesPlant;
import org.bukkit.block.data.type.CaveVines;
import org.bukkit.block.data.type.Campfire;
import org.bukkit.block.data.type.CalibratedSculkSensor;
import org.bukkit.block.data.type.Cake;
import org.bukkit.block.data.type.BubbleColumn;
import org.bukkit.block.data.MultipleFacing;
import org.bukkit.block.data.type.BrewingStand;
import org.bukkit.block.data.type.CoralWallFan;
import org.bukkit.block.data.type.Furnace;
import org.bukkit.block.data.type.GlassPane;
import org.bukkit.block.data.Lightable;
import org.bukkit.block.data.type.Candle;
import org.bukkit.block.data.type.Bed;
import org.bukkit.block.data.Rotatable;
import org.bukkit.block.data.type.Dripleaf;
import org.bukkit.block.data.type.BigDripleaf;
import org.bukkit.block.data.type.Bell;
import org.bukkit.block.data.Ageable;
import org.bukkit.block.data.type.Beehive;
import org.bukkit.block.data.Waterlogged;
import org.bukkit.block.data.type.Barrel;
import org.bukkit.block.data.type.Bamboo;
import org.bukkit.block.data.Directional;
import org.bukkit.block.data.type.Wall;
import org.bukkit.block.data.type.AmethystCluster;
import org.bukkit.block.data.type.RedstoneRail;
import org.bukkit.block.data.type.WallSign;
import org.bukkit.block.data.type.WallHangingSign;
import org.bukkit.block.data.type.TrapDoor;
import org.bukkit.block.data.type.Stairs;
import org.bukkit.block.data.type.Slab;
import org.bukkit.block.data.type.Sign;
import org.bukkit.block.data.type.Shelf;
import org.bukkit.block.data.type.Sapling;
import org.bukkit.block.data.Powerable;
import org.bukkit.block.data.Orientable;
import org.bukkit.block.data.type.Leaves;
import org.bukkit.block.data.type.HangingSign;
import org.bukkit.block.data.type.Gate;
import org.bukkit.block.data.type.Fence;
import org.bukkit.block.data.type.Door;
import org.bukkit.block.data.type.Switch;
import java.util.Set;
import io.papermc.paper.datacomponent.DataComponentType;
import org.jetbrains.annotations.Contract;
import org.bukkit.inventory.CreativeCategory;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.Equippable;
import com.universeprojects.util.StringUtil;
import org.jetbrains.annotations.Nullable;
import java.util.function.Consumer;
import org.bukkit.block.data.BlockData;
import org.jetbrains.annotations.ApiStatus;
import com.google.common.base.Preconditions;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.attribute.Attribute;
import com.google.common.collect.Multimap;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import io.papermc.paper.inventory.ItemRarity;
import org.jetbrains.annotations.NotNull;
import java.util.Objects;
import com.google.common.base.Suppliers;
import java.util.Locale;
import org.bukkit.block.BlockType;
import org.bukkit.inventory.ItemType;
import java.util.function.Supplier;
import java.util.Map;
import org.bukkit.material.MaterialData;
import java.lang.reflect.Constructor;

public enum Material implements Keyed, Translatable, net.kyori.adventure.translation.Translatable
{
    ACACIA_BOAT(-1), 
    ACACIA_CHEST_BOAT(-1), 
    AIR(-1), 
    ALLAY_SPAWN_EGG(-1), 
    AMETHYST_SHARD(-1), 
    ANGLER_POTTERY_SHERD(-1), 
    APPLE(-1), 
    ARCHER_POTTERY_SHERD(-1), 
    ARMADILLO_SCUTE(-1), 
    ARMADILLO_SPAWN_EGG(-1), 
    ARMOR_STAND(-1), 
    ARMS_UP_POTTERY_SHERD(-1), 
    ARROW(-1), 
    AXOLOTL_BUCKET(-1), 
    AXOLOTL_SPAWN_EGG(-1), 
    BAKED_POTATO(-1), 
    BAMBOO_CHEST_RAFT(-1), 
    BAMBOO_RAFT(-1), 
    BAT_SPAWN_EGG(-1), 
    BEE_SPAWN_EGG(-1), 
    BEEF(-1), 
    BEETROOT(-1), 
    BEETROOT_SEEDS(-1), 
    BEETROOT_SOUP(-1), 
    BIRCH_BOAT(-1), 
    BIRCH_CHEST_BOAT(-1), 
    BLACK_BUNDLE(-1), 
    BLACK_DYE(-1), 
    BLACK_HARNESS(-1), 
    BLADE_POTTERY_SHERD(-1), 
    BLAZE_POWDER(-1), 
    BLAZE_ROD(-1), 
    BLAZE_SPAWN_EGG(-1), 
    BLUE_BUNDLE(-1), 
    BLUE_DYE(-1), 
    BLUE_EGG(-1), 
    BLUE_HARNESS(-1), 
    BOGGED_SPAWN_EGG(-1), 
    BOLT_ARMOR_TRIM_SMITHING_TEMPLATE(-1), 
    BONE(-1), 
    BONE_MEAL(-1), 
    BOOK(-1), 
    BORDURE_INDENTED_BANNER_PATTERN(-1), 
    BOW(-1), 
    BOWL(-1), 
    BREAD(-1), 
    BREEZE_ROD(-1), 
    BREEZE_SPAWN_EGG(-1), 
    BREWER_POTTERY_SHERD(-1), 
    BRICK(-1), 
    BROWN_BUNDLE(-1), 
    BROWN_DYE(-1), 
    BROWN_EGG(-1), 
    BROWN_HARNESS(-1), 
    BRUSH(-1), 
    BUCKET(-1), 
    BUNDLE(-1), 
    BURN_POTTERY_SHERD(-1), 
    CAMEL_HUSK_SPAWN_EGG(-1), 
    CAMEL_SPAWN_EGG(-1), 
    CARROT(-1), 
    CARROT_ON_A_STICK(-1), 
    CAT_SPAWN_EGG(-1), 
    CAVE_SPIDER_SPAWN_EGG(-1), 
    CHAINMAIL_BOOTS(-1), 
    CHAINMAIL_CHESTPLATE(-1), 
    CHAINMAIL_HELMET(-1), 
    CHAINMAIL_LEGGINGS(-1), 
    CHARCOAL(-1), 
    CHERRY_BOAT(-1), 
    CHERRY_CHEST_BOAT(-1), 
    CHEST_MINECART(-1), 
    CHICKEN(-1), 
    CHICKEN_SPAWN_EGG(-1), 
    CHORUS_FRUIT(-1), 
    CLAY_BALL(-1), 
    CLOCK(-1), 
    COAL(-1), 
    COAST_ARMOR_TRIM_SMITHING_TEMPLATE(-1), 
    COCOA_BEANS(-1), 
    COD(-1), 
    COD_BUCKET(-1), 
    COD_SPAWN_EGG(-1), 
    COMMAND_BLOCK_MINECART(-1), 
    COMPASS(-1), 
    COOKED_BEEF(-1), 
    COOKED_CHICKEN(-1), 
    COOKED_COD(-1), 
    COOKED_MUTTON(-1), 
    COOKED_PORKCHOP(-1), 
    COOKED_RABBIT(-1), 
    COOKED_SALMON(-1), 
    COOKIE(-1), 
    COPPER_AXE(-1), 
    COPPER_BOOTS(-1), 
    COPPER_CHESTPLATE(-1), 
    COPPER_GOLEM_SPAWN_EGG(-1), 
    COPPER_HELMET(-1), 
    COPPER_HOE(-1), 
    COPPER_HORSE_ARMOR(-1), 
    COPPER_INGOT(-1), 
    COPPER_LEGGINGS(-1), 
    COPPER_NAUTILUS_ARMOR(-1), 
    COPPER_NUGGET(-1), 
    COPPER_PICKAXE(-1), 
    COPPER_SHOVEL(-1), 
    COPPER_SPEAR(-1), 
    COPPER_SWORD(-1), 
    COW_SPAWN_EGG(-1), 
    CREAKING_SPAWN_EGG(-1), 
    CREEPER_BANNER_PATTERN(-1), 
    CREEPER_SPAWN_EGG(-1), 
    CROSSBOW(-1), 
    CYAN_BUNDLE(-1), 
    CYAN_DYE(-1), 
    CYAN_HARNESS(-1), 
    DANGER_POTTERY_SHERD(-1), 
    DARK_OAK_BOAT(-1), 
    DARK_OAK_CHEST_BOAT(-1), 
    DEBUG_STICK(-1), 
    DIAMOND(-1), 
    DIAMOND_AXE(-1), 
    DIAMOND_BOOTS(-1), 
    DIAMOND_CHESTPLATE(-1), 
    DIAMOND_HELMET(-1), 
    DIAMOND_HOE(-1), 
    DIAMOND_HORSE_ARMOR(-1), 
    DIAMOND_LEGGINGS(-1), 
    DIAMOND_NAUTILUS_ARMOR(-1), 
    DIAMOND_PICKAXE(-1), 
    DIAMOND_SHOVEL(-1), 
    DIAMOND_SPEAR(-1), 
    DIAMOND_SWORD(-1), 
    DISC_FRAGMENT_5(-1), 
    DOLPHIN_SPAWN_EGG(-1), 
    DONKEY_SPAWN_EGG(-1), 
    DRAGON_BREATH(-1), 
    DRIED_KELP(-1), 
    DROWNED_SPAWN_EGG(-1), 
    DUNE_ARMOR_TRIM_SMITHING_TEMPLATE(-1), 
    ECHO_SHARD(-1), 
    EGG(-1), 
    ELDER_GUARDIAN_SPAWN_EGG(-1), 
    ELYTRA(-1), 
    EMERALD(-1), 
    ENCHANTED_BOOK(-1), 
    ENCHANTED_GOLDEN_APPLE(-1), 
    END_CRYSTAL(-1), 
    ENDER_DRAGON_SPAWN_EGG(-1), 
    ENDER_EYE(-1), 
    ENDER_PEARL(-1), 
    ENDERMAN_SPAWN_EGG(-1), 
    ENDERMITE_SPAWN_EGG(-1), 
    EVOKER_SPAWN_EGG(-1), 
    EXPERIENCE_BOTTLE(-1), 
    EXPLORER_POTTERY_SHERD(-1), 
    EYE_ARMOR_TRIM_SMITHING_TEMPLATE(-1), 
    FEATHER(-1), 
    FERMENTED_SPIDER_EYE(-1), 
    FIELD_MASONED_BANNER_PATTERN(-1), 
    FILLED_MAP(-1), 
    FIRE_CHARGE(-1), 
    FIREWORK_ROCKET(-1), 
    FIREWORK_STAR(-1), 
    FISHING_ROD(-1), 
    FLINT(-1), 
    FLINT_AND_STEEL(-1), 
    FLOW_ARMOR_TRIM_SMITHING_TEMPLATE(-1), 
    FLOW_BANNER_PATTERN(-1), 
    FLOW_POTTERY_SHERD(-1), 
    FLOWER_BANNER_PATTERN(-1), 
    FOX_SPAWN_EGG(-1), 
    FRIEND_POTTERY_SHERD(-1), 
    FROG_SPAWN_EGG(-1), 
    FURNACE_MINECART(-1), 
    GHAST_SPAWN_EGG(-1), 
    GHAST_TEAR(-1), 
    GLASS_BOTTLE(-1), 
    GLISTERING_MELON_SLICE(-1), 
    GLOBE_BANNER_PATTERN(-1), 
    GLOW_BERRIES(-1), 
    GLOW_INK_SAC(-1), 
    GLOW_ITEM_FRAME(-1), 
    GLOW_SQUID_SPAWN_EGG(-1), 
    GLOWSTONE_DUST(-1), 
    GOAT_HORN(-1), 
    GOAT_SPAWN_EGG(-1), 
    GOLD_INGOT(-1), 
    GOLD_NUGGET(-1), 
    GOLDEN_APPLE(-1), 
    GOLDEN_AXE(-1), 
    GOLDEN_BOOTS(-1), 
    GOLDEN_CARROT(-1), 
    GOLDEN_CHESTPLATE(-1), 
    GOLDEN_HELMET(-1), 
    GOLDEN_HOE(-1), 
    GOLDEN_HORSE_ARMOR(-1), 
    GOLDEN_LEGGINGS(-1), 
    GOLDEN_NAUTILUS_ARMOR(-1), 
    GOLDEN_PICKAXE(-1), 
    GOLDEN_SHOVEL(-1), 
    GOLDEN_SPEAR(-1), 
    GOLDEN_SWORD(-1), 
    GRAY_BUNDLE(-1), 
    GRAY_DYE(-1), 
    GRAY_HARNESS(-1), 
    GREEN_BUNDLE(-1), 
    GREEN_DYE(-1), 
    GREEN_HARNESS(-1), 
    GUARDIAN_SPAWN_EGG(-1), 
    GUNPOWDER(-1), 
    GUSTER_BANNER_PATTERN(-1), 
    GUSTER_POTTERY_SHERD(-1), 
    HAPPY_GHAST_SPAWN_EGG(-1), 
    HEART_OF_THE_SEA(-1), 
    HEART_POTTERY_SHERD(-1), 
    HEARTBREAK_POTTERY_SHERD(-1), 
    HOGLIN_SPAWN_EGG(-1), 
    HONEY_BOTTLE(-1), 
    HONEYCOMB(-1), 
    HOPPER_MINECART(-1), 
    HORSE_SPAWN_EGG(-1), 
    HOST_ARMOR_TRIM_SMITHING_TEMPLATE(-1), 
    HOWL_POTTERY_SHERD(-1), 
    HUSK_SPAWN_EGG(-1), 
    INK_SAC(-1), 
    IRON_AXE(-1), 
    IRON_BOOTS(-1), 
    IRON_CHESTPLATE(-1), 
    IRON_GOLEM_SPAWN_EGG(-1), 
    IRON_HELMET(-1), 
    IRON_HOE(-1), 
    IRON_HORSE_ARMOR(-1), 
    IRON_INGOT(-1), 
    IRON_LEGGINGS(-1), 
    IRON_NAUTILUS_ARMOR(-1), 
    IRON_NUGGET(-1), 
    IRON_PICKAXE(-1), 
    IRON_SHOVEL(-1), 
    IRON_SPEAR(-1), 
    IRON_SWORD(-1), 
    ITEM_FRAME(-1), 
    JUNGLE_BOAT(-1), 
    JUNGLE_CHEST_BOAT(-1), 
    KNOWLEDGE_BOOK(-1), 
    LAPIS_LAZULI(-1), 
    LAVA_BUCKET(-1), 
    LEAD(-1), 
    LEATHER(-1), 
    LEATHER_BOOTS(-1), 
    LEATHER_CHESTPLATE(-1), 
    LEATHER_HELMET(-1), 
    LEATHER_HORSE_ARMOR(-1), 
    LEATHER_LEGGINGS(-1), 
    LIGHT_BLUE_BUNDLE(-1), 
    LIGHT_BLUE_DYE(-1), 
    LIGHT_BLUE_HARNESS(-1), 
    LIGHT_GRAY_BUNDLE(-1), 
    LIGHT_GRAY_DYE(-1), 
    LIGHT_GRAY_HARNESS(-1), 
    LIME_BUNDLE(-1), 
    LIME_DYE(-1), 
    LIME_HARNESS(-1), 
    LINGERING_POTION(-1), 
    LLAMA_SPAWN_EGG(-1), 
    MACE(-1), 
    MAGENTA_BUNDLE(-1), 
    MAGENTA_DYE(-1), 
    MAGENTA_HARNESS(-1), 
    MAGMA_CREAM(-1), 
    MAGMA_CUBE_SPAWN_EGG(-1), 
    MANGROVE_BOAT(-1), 
    MANGROVE_CHEST_BOAT(-1), 
    MAP(-1), 
    MELON_SEEDS(-1), 
    MELON_SLICE(-1), 
    MILK_BUCKET(-1), 
    MINECART(-1), 
    MINER_POTTERY_SHERD(-1), 
    MOJANG_BANNER_PATTERN(-1), 
    MOOSHROOM_SPAWN_EGG(-1), 
    MOURNER_POTTERY_SHERD(-1), 
    MULE_SPAWN_EGG(-1), 
    MUSHROOM_STEW(-1), 
    MUSIC_DISC_5(-1), 
    MUSIC_DISC_11(-1), 
    MUSIC_DISC_13(-1), 
    MUSIC_DISC_BLOCKS(-1), 
    MUSIC_DISC_CAT(-1), 
    MUSIC_DISC_CHIRP(-1), 
    MUSIC_DISC_CREATOR(-1), 
    MUSIC_DISC_CREATOR_MUSIC_BOX(-1), 
    MUSIC_DISC_FAR(-1), 
    MUSIC_DISC_LAVA_CHICKEN(-1), 
    MUSIC_DISC_MALL(-1), 
    MUSIC_DISC_MELLOHI(-1), 
    MUSIC_DISC_OTHERSIDE(-1), 
    MUSIC_DISC_PIGSTEP(-1), 
    MUSIC_DISC_PRECIPICE(-1), 
    MUSIC_DISC_RELIC(-1), 
    MUSIC_DISC_STAL(-1), 
    MUSIC_DISC_STRAD(-1), 
    MUSIC_DISC_TEARS(-1), 
    MUSIC_DISC_WAIT(-1), 
    MUSIC_DISC_WARD(-1), 
    MUTTON(-1), 
    NAME_TAG(-1), 
    NAUTILUS_SHELL(-1), 
    NAUTILUS_SPAWN_EGG(-1), 
    NETHER_BRICK(-1), 
    NETHER_STAR(-1), 
    NETHERITE_AXE(-1), 
    NETHERITE_BOOTS(-1), 
    NETHERITE_CHESTPLATE(-1), 
    NETHERITE_HELMET(-1), 
    NETHERITE_HOE(-1), 
    NETHERITE_HORSE_ARMOR(-1), 
    NETHERITE_INGOT(-1), 
    NETHERITE_LEGGINGS(-1), 
    NETHERITE_NAUTILUS_ARMOR(-1), 
    NETHERITE_PICKAXE(-1), 
    NETHERITE_SCRAP(-1), 
    NETHERITE_SHOVEL(-1), 
    NETHERITE_SPEAR(-1), 
    NETHERITE_SWORD(-1), 
    NETHERITE_UPGRADE_SMITHING_TEMPLATE(-1), 
    OAK_BOAT(-1), 
    OAK_CHEST_BOAT(-1), 
    OCELOT_SPAWN_EGG(-1), 
    OMINOUS_BOTTLE(-1), 
    OMINOUS_TRIAL_KEY(-1), 
    ORANGE_BUNDLE(-1), 
    ORANGE_DYE(-1), 
    ORANGE_HARNESS(-1), 
    PAINTING(-1), 
    PALE_OAK_BOAT(-1), 
    PALE_OAK_CHEST_BOAT(-1), 
    PANDA_SPAWN_EGG(-1), 
    PAPER(-1), 
    PARCHED_SPAWN_EGG(-1), 
    PARROT_SPAWN_EGG(-1), 
    PHANTOM_MEMBRANE(-1), 
    PHANTOM_SPAWN_EGG(-1), 
    PIG_SPAWN_EGG(-1), 
    PIGLIN_BANNER_PATTERN(-1), 
    PIGLIN_BRUTE_SPAWN_EGG(-1), 
    PIGLIN_SPAWN_EGG(-1), 
    PILLAGER_SPAWN_EGG(-1), 
    PINK_BUNDLE(-1), 
    PINK_DYE(-1), 
    PINK_HARNESS(-1), 
    PITCHER_POD(-1), 
    PLENTY_POTTERY_SHERD(-1), 
    POISONOUS_POTATO(-1), 
    POLAR_BEAR_SPAWN_EGG(-1), 
    POPPED_CHORUS_FRUIT(-1), 
    PORKCHOP(-1), 
    POTATO(-1), 
    POTION(-1), 
    POWDER_SNOW_BUCKET(-1), 
    PRISMARINE_CRYSTALS(-1), 
    PRISMARINE_SHARD(-1), 
    PRIZE_POTTERY_SHERD(-1), 
    PUFFERFISH(-1), 
    PUFFERFISH_BUCKET(-1), 
    PUFFERFISH_SPAWN_EGG(-1), 
    PUMPKIN_PIE(-1), 
    PUMPKIN_SEEDS(-1), 
    PURPLE_BUNDLE(-1), 
    PURPLE_DYE(-1), 
    PURPLE_HARNESS(-1), 
    QUARTZ(-1), 
    RABBIT(-1), 
    RABBIT_FOOT(-1), 
    RABBIT_HIDE(-1), 
    RABBIT_SPAWN_EGG(-1), 
    RABBIT_STEW(-1), 
    RAISER_ARMOR_TRIM_SMITHING_TEMPLATE(-1), 
    RAVAGER_SPAWN_EGG(-1), 
    RAW_COPPER(-1), 
    RAW_GOLD(-1), 
    RAW_IRON(-1), 
    RECOVERY_COMPASS(-1), 
    RED_BUNDLE(-1), 
    RED_DYE(-1), 
    RED_HARNESS(-1), 
    REDSTONE(-1), 
    RESIN_BRICK(-1), 
    RIB_ARMOR_TRIM_SMITHING_TEMPLATE(-1), 
    ROTTEN_FLESH(-1), 
    SADDLE(-1), 
    SALMON(-1), 
    SALMON_BUCKET(-1), 
    SALMON_SPAWN_EGG(-1), 
    SCRAPE_POTTERY_SHERD(-1), 
    SENTRY_ARMOR_TRIM_SMITHING_TEMPLATE(-1), 
    SHAPER_ARMOR_TRIM_SMITHING_TEMPLATE(-1), 
    SHEAF_POTTERY_SHERD(-1), 
    SHEARS(-1), 
    SHEEP_SPAWN_EGG(-1), 
    SHELTER_POTTERY_SHERD(-1), 
    SHIELD(-1), 
    SHULKER_SHELL(-1), 
    SHULKER_SPAWN_EGG(-1), 
    SILENCE_ARMOR_TRIM_SMITHING_TEMPLATE(-1), 
    SILVERFISH_SPAWN_EGG(-1), 
    SKELETON_HORSE_SPAWN_EGG(-1), 
    SKELETON_SPAWN_EGG(-1), 
    SKULL_BANNER_PATTERN(-1), 
    SKULL_POTTERY_SHERD(-1), 
    SLIME_BALL(-1), 
    SLIME_SPAWN_EGG(-1), 
    SNIFFER_SPAWN_EGG(-1), 
    SNORT_POTTERY_SHERD(-1), 
    SNOUT_ARMOR_TRIM_SMITHING_TEMPLATE(-1), 
    SNOW_GOLEM_SPAWN_EGG(-1), 
    SNOWBALL(-1), 
    SPECTRAL_ARROW(-1), 
    SPIDER_EYE(-1), 
    SPIDER_SPAWN_EGG(-1), 
    SPIRE_ARMOR_TRIM_SMITHING_TEMPLATE(-1), 
    SPLASH_POTION(-1), 
    SPRUCE_BOAT(-1), 
    SPRUCE_CHEST_BOAT(-1), 
    SPYGLASS(-1), 
    SQUID_SPAWN_EGG(-1), 
    STICK(-1), 
    STONE_AXE(-1), 
    STONE_HOE(-1), 
    STONE_PICKAXE(-1), 
    STONE_SHOVEL(-1), 
    STONE_SPEAR(-1), 
    STONE_SWORD(-1), 
    STRAY_SPAWN_EGG(-1), 
    STRIDER_SPAWN_EGG(-1), 
    STRING(-1), 
    SUGAR(-1), 
    SUSPICIOUS_STEW(-1), 
    SWEET_BERRIES(-1), 
    TADPOLE_BUCKET(-1), 
    TADPOLE_SPAWN_EGG(-1), 
    TIDE_ARMOR_TRIM_SMITHING_TEMPLATE(-1), 
    TIPPED_ARROW(-1), 
    TNT_MINECART(-1), 
    TORCHFLOWER_SEEDS(-1), 
    TOTEM_OF_UNDYING(-1), 
    TRADER_LLAMA_SPAWN_EGG(-1), 
    TRIAL_KEY(-1), 
    TRIDENT(-1), 
    TROPICAL_FISH(-1), 
    TROPICAL_FISH_BUCKET(-1), 
    TROPICAL_FISH_SPAWN_EGG(-1), 
    TURTLE_HELMET(-1), 
    TURTLE_SCUTE(-1), 
    TURTLE_SPAWN_EGG(-1), 
    VEX_ARMOR_TRIM_SMITHING_TEMPLATE(-1), 
    VEX_SPAWN_EGG(-1), 
    VILLAGER_SPAWN_EGG(-1), 
    VINDICATOR_SPAWN_EGG(-1), 
    WANDERING_TRADER_SPAWN_EGG(-1), 
    WARD_ARMOR_TRIM_SMITHING_TEMPLATE(-1), 
    WARDEN_SPAWN_EGG(-1), 
    WARPED_FUNGUS_ON_A_STICK(-1), 
    WATER_BUCKET(-1), 
    WAYFINDER_ARMOR_TRIM_SMITHING_TEMPLATE(-1), 
    WHEAT_SEEDS(-1), 
    WHITE_BUNDLE(-1), 
    WHITE_DYE(-1), 
    WHITE_HARNESS(-1), 
    WILD_ARMOR_TRIM_SMITHING_TEMPLATE(-1), 
    WIND_CHARGE(-1), 
    WITCH_SPAWN_EGG(-1), 
    WITHER_SKELETON_SPAWN_EGG(-1), 
    WITHER_SPAWN_EGG(-1), 
    WOLF_ARMOR(-1), 
    WOLF_SPAWN_EGG(-1), 
    WOODEN_AXE(-1), 
    WOODEN_HOE(-1), 
    WOODEN_PICKAXE(-1), 
    WOODEN_SHOVEL(-1), 
    WOODEN_SPEAR(-1), 
    WOODEN_SWORD(-1), 
    WRITABLE_BOOK(-1), 
    WRITTEN_BOOK(-1), 
    YELLOW_BUNDLE(-1), 
    YELLOW_DYE(-1), 
    YELLOW_HARNESS(-1), 
    ZOGLIN_SPAWN_EGG(-1), 
    ZOMBIE_HORSE_SPAWN_EGG(-1), 
    ZOMBIE_NAUTILUS_SPAWN_EGG(-1), 
    ZOMBIE_SPAWN_EGG(-1), 
    ZOMBIE_VILLAGER_SPAWN_EGG(-1), 
    ZOMBIFIED_PIGLIN_SPAWN_EGG(-1), 
    ACACIA_BUTTON(-1, (Class<?>)Switch.class), 
    ACACIA_DOOR(-1, (Class<?>)Door.class), 
    ACACIA_FENCE(-1, (Class<?>)Fence.class), 
    ACACIA_FENCE_GATE(-1, (Class<?>)Gate.class), 
    ACACIA_HANGING_SIGN(-1, (Class<?>)HangingSign.class), 
    ACACIA_LEAVES(-1, (Class<?>)Leaves.class), 
    ACACIA_LOG(-1, (Class<?>)Orientable.class), 
    ACACIA_PLANKS(-1), 
    ACACIA_PRESSURE_PLATE(-1, (Class<?>)Powerable.class), 
    ACACIA_SAPLING(-1, (Class<?>)Sapling.class), 
    ACACIA_SHELF(-1, (Class<?>)Shelf.class), 
    ACACIA_SIGN(-1, (Class<?>)Sign.class), 
    ACACIA_SLAB(-1, (Class<?>)Slab.class), 
    ACACIA_STAIRS(-1, (Class<?>)Stairs.class), 
    ACACIA_TRAPDOOR(-1, (Class<?>)TrapDoor.class), 
    ACACIA_WALL_HANGING_SIGN(-1, (Class<?>)WallHangingSign.class), 
    ACACIA_WALL_SIGN(-1, (Class<?>)WallSign.class), 
    ACACIA_WOOD(-1, (Class<?>)Orientable.class), 
    ACTIVATOR_RAIL(-1, (Class<?>)RedstoneRail.class), 
    ALLIUM(-1), 
    AMETHYST_BLOCK(-1), 
    AMETHYST_CLUSTER(-1, (Class<?>)AmethystCluster.class), 
    ANCIENT_DEBRIS(-1), 
    ANDESITE(-1), 
    ANDESITE_SLAB(-1, (Class<?>)Slab.class), 
    ANDESITE_STAIRS(-1, (Class<?>)Stairs.class), 
    ANDESITE_WALL(-1, (Class<?>)Wall.class), 
    ANVIL(-1, (Class<?>)Directional.class), 
    ATTACHED_MELON_STEM(-1, (Class<?>)Directional.class), 
    ATTACHED_PUMPKIN_STEM(-1, (Class<?>)Directional.class), 
    AZALEA(-1), 
    AZALEA_LEAVES(-1, (Class<?>)Leaves.class), 
    AZURE_BLUET(-1), 
    BAMBOO(-1, (Class<?>)Bamboo.class), 
    BAMBOO_BLOCK(-1, (Class<?>)Orientable.class), 
    BAMBOO_BUTTON(-1, (Class<?>)Switch.class), 
    BAMBOO_DOOR(-1, (Class<?>)Door.class), 
    BAMBOO_FENCE(-1, (Class<?>)Fence.class), 
    BAMBOO_FENCE_GATE(-1, (Class<?>)Gate.class), 
    BAMBOO_HANGING_SIGN(-1, (Class<?>)HangingSign.class), 
    BAMBOO_MOSAIC(-1), 
    BAMBOO_MOSAIC_SLAB(-1, (Class<?>)Slab.class), 
    BAMBOO_MOSAIC_STAIRS(-1, (Class<?>)Stairs.class), 
    BAMBOO_PLANKS(-1), 
    BAMBOO_PRESSURE_PLATE(-1, (Class<?>)Powerable.class), 
    BAMBOO_SAPLING(-1), 
    BAMBOO_SHELF(-1, (Class<?>)Shelf.class), 
    BAMBOO_SIGN(-1, (Class<?>)Sign.class), 
    BAMBOO_SLAB(-1, (Class<?>)Slab.class), 
    BAMBOO_STAIRS(-1, (Class<?>)Stairs.class), 
    BAMBOO_TRAPDOOR(-1, (Class<?>)TrapDoor.class), 
    BAMBOO_WALL_HANGING_SIGN(-1, (Class<?>)WallHangingSign.class), 
    BAMBOO_WALL_SIGN(-1, (Class<?>)WallSign.class), 
    BARREL(-1, (Class<?>)Barrel.class), 
    BARRIER(-1, (Class<?>)Waterlogged.class), 
    BASALT(-1, (Class<?>)Orientable.class), 
    BEACON(-1), 
    BEDROCK(-1), 
    BEE_NEST(-1, (Class<?>)Beehive.class), 
    BEEHIVE(-1, (Class<?>)Beehive.class), 
    BEETROOTS(-1, (Class<?>)Ageable.class), 
    BELL(-1, (Class<?>)Bell.class), 
    BIG_DRIPLEAF(-1, (Class<?>)BigDripleaf.class), 
    BIG_DRIPLEAF_STEM(-1, (Class<?>)Dripleaf.class), 
    BIRCH_BUTTON(-1, (Class<?>)Switch.class), 
    BIRCH_DOOR(-1, (Class<?>)Door.class), 
    BIRCH_FENCE(-1, (Class<?>)Fence.class), 
    BIRCH_FENCE_GATE(-1, (Class<?>)Gate.class), 
    BIRCH_HANGING_SIGN(-1, (Class<?>)HangingSign.class), 
    BIRCH_LEAVES(-1, (Class<?>)Leaves.class), 
    BIRCH_LOG(-1, (Class<?>)Orientable.class), 
    BIRCH_PLANKS(-1), 
    BIRCH_PRESSURE_PLATE(-1, (Class<?>)Powerable.class), 
    BIRCH_SAPLING(-1, (Class<?>)Sapling.class), 
    BIRCH_SHELF(-1, (Class<?>)Shelf.class), 
    BIRCH_SIGN(-1, (Class<?>)Sign.class), 
    BIRCH_SLAB(-1, (Class<?>)Slab.class), 
    BIRCH_STAIRS(-1, (Class<?>)Stairs.class), 
    BIRCH_TRAPDOOR(-1, (Class<?>)TrapDoor.class), 
    BIRCH_WALL_HANGING_SIGN(-1, (Class<?>)WallHangingSign.class), 
    BIRCH_WALL_SIGN(-1, (Class<?>)WallSign.class), 
    BIRCH_WOOD(-1, (Class<?>)Orientable.class), 
    BLACK_BANNER(-1, (Class<?>)Rotatable.class), 
    BLACK_BED(-1, (Class<?>)Bed.class), 
    BLACK_CANDLE(-1, (Class<?>)Candle.class), 
    BLACK_CANDLE_CAKE(-1, (Class<?>)Lightable.class), 
    BLACK_CARPET(-1), 
    BLACK_CONCRETE(-1), 
    BLACK_CONCRETE_POWDER(-1), 
    BLACK_GLAZED_TERRACOTTA(-1, (Class<?>)Directional.class), 
    BLACK_SHULKER_BOX(-1, (Class<?>)Directional.class), 
    BLACK_STAINED_GLASS(-1), 
    BLACK_STAINED_GLASS_PANE(-1, (Class<?>)GlassPane.class), 
    BLACK_TERRACOTTA(-1), 
    BLACK_WALL_BANNER(-1, (Class<?>)Directional.class), 
    BLACK_WOOL(-1), 
    BLACKSTONE(-1), 
    BLACKSTONE_SLAB(-1, (Class<?>)Slab.class), 
    BLACKSTONE_STAIRS(-1, (Class<?>)Stairs.class), 
    BLACKSTONE_WALL(-1, (Class<?>)Wall.class), 
    BLAST_FURNACE(-1, (Class<?>)Furnace.class), 
    BLUE_BANNER(-1, (Class<?>)Rotatable.class), 
    BLUE_BED(-1, (Class<?>)Bed.class), 
    BLUE_CANDLE(-1, (Class<?>)Candle.class), 
    BLUE_CANDLE_CAKE(-1, (Class<?>)Lightable.class), 
    BLUE_CARPET(-1), 
    BLUE_CONCRETE(-1), 
    BLUE_CONCRETE_POWDER(-1), 
    BLUE_GLAZED_TERRACOTTA(-1, (Class<?>)Directional.class), 
    BLUE_ICE(-1), 
    BLUE_ORCHID(-1), 
    BLUE_SHULKER_BOX(-1, (Class<?>)Directional.class), 
    BLUE_STAINED_GLASS(-1), 
    BLUE_STAINED_GLASS_PANE(-1, (Class<?>)GlassPane.class), 
    BLUE_TERRACOTTA(-1), 
    BLUE_WALL_BANNER(-1, (Class<?>)Directional.class), 
    BLUE_WOOL(-1), 
    BONE_BLOCK(-1, (Class<?>)Orientable.class), 
    BOOKSHELF(-1), 
    BRAIN_CORAL(-1, (Class<?>)Waterlogged.class), 
    BRAIN_CORAL_BLOCK(-1), 
    BRAIN_CORAL_FAN(-1, (Class<?>)Waterlogged.class), 
    BRAIN_CORAL_WALL_FAN(-1, (Class<?>)CoralWallFan.class), 
    BREWING_STAND(-1, (Class<?>)BrewingStand.class), 
    BRICK_SLAB(-1, (Class<?>)Slab.class), 
    BRICK_STAIRS(-1, (Class<?>)Stairs.class), 
    BRICK_WALL(-1, (Class<?>)Wall.class), 
    BRICKS(-1), 
    BROWN_BANNER(-1, (Class<?>)Rotatable.class), 
    BROWN_BED(-1, (Class<?>)Bed.class), 
    BROWN_CANDLE(-1, (Class<?>)Candle.class), 
    BROWN_CANDLE_CAKE(-1, (Class<?>)Lightable.class), 
    BROWN_CARPET(-1), 
    BROWN_CONCRETE(-1), 
    BROWN_CONCRETE_POWDER(-1), 
    BROWN_GLAZED_TERRACOTTA(-1, (Class<?>)Directional.class), 
    BROWN_MUSHROOM(-1), 
    BROWN_MUSHROOM_BLOCK(-1, (Class<?>)MultipleFacing.class), 
    BROWN_SHULKER_BOX(-1, (Class<?>)Directional.class), 
    BROWN_STAINED_GLASS(-1), 
    BROWN_STAINED_GLASS_PANE(-1, (Class<?>)GlassPane.class), 
    BROWN_TERRACOTTA(-1), 
    BROWN_WALL_BANNER(-1, (Class<?>)Directional.class), 
    BROWN_WOOL(-1), 
    BUBBLE_COLUMN(-1, (Class<?>)BubbleColumn.class), 
    BUBBLE_CORAL(-1, (Class<?>)Waterlogged.class), 
    BUBBLE_CORAL_BLOCK(-1), 
    BUBBLE_CORAL_FAN(-1, (Class<?>)Waterlogged.class), 
    BUBBLE_CORAL_WALL_FAN(-1, (Class<?>)CoralWallFan.class), 
    BUDDING_AMETHYST(-1), 
    BUSH(-1), 
    CACTUS(-1, (Class<?>)Ageable.class), 
    CACTUS_FLOWER(-1), 
    CAKE(-1, (Class<?>)Cake.class), 
    CALCITE(-1), 
    CALIBRATED_SCULK_SENSOR(-1, (Class<?>)CalibratedSculkSensor.class), 
    CAMPFIRE(-1, (Class<?>)Campfire.class), 
    CANDLE(-1, (Class<?>)Candle.class), 
    CANDLE_CAKE(-1, (Class<?>)Lightable.class), 
    CARROTS(-1, (Class<?>)Ageable.class), 
    CARTOGRAPHY_TABLE(-1), 
    CARVED_PUMPKIN(-1, (Class<?>)Directional.class), 
    CAULDRON(-1), 
    CAVE_AIR(-1), 
    CAVE_VINES(-1, (Class<?>)CaveVines.class), 
    CAVE_VINES_PLANT(-1, (Class<?>)CaveVinesPlant.class), 
    CHAIN_COMMAND_BLOCK(-1, (Class<?>)CommandBlock.class), 
    CHERRY_BUTTON(-1, (Class<?>)Switch.class), 
    CHERRY_DOOR(-1, (Class<?>)Door.class), 
    CHERRY_FENCE(-1, (Class<?>)Fence.class), 
    CHERRY_FENCE_GATE(-1, (Class<?>)Gate.class), 
    CHERRY_HANGING_SIGN(-1, (Class<?>)HangingSign.class), 
    CHERRY_LEAVES(-1, (Class<?>)Leaves.class), 
    CHERRY_LOG(-1, (Class<?>)Orientable.class), 
    CHERRY_PLANKS(-1), 
    CHERRY_PRESSURE_PLATE(-1, (Class<?>)Powerable.class), 
    CHERRY_SAPLING(-1, (Class<?>)Sapling.class), 
    CHERRY_SHELF(-1, (Class<?>)Shelf.class), 
    CHERRY_SIGN(-1, (Class<?>)Sign.class), 
    CHERRY_SLAB(-1, (Class<?>)Slab.class), 
    CHERRY_STAIRS(-1, (Class<?>)Stairs.class), 
    CHERRY_TRAPDOOR(-1, (Class<?>)TrapDoor.class), 
    CHERRY_WALL_HANGING_SIGN(-1, (Class<?>)WallHangingSign.class), 
    CHERRY_WALL_SIGN(-1, (Class<?>)WallSign.class), 
    CHERRY_WOOD(-1, (Class<?>)Orientable.class), 
    CHEST(-1, (Class<?>)Chest.class), 
    CHIPPED_ANVIL(-1, (Class<?>)Directional.class), 
    CHISELED_BOOKSHELF(-1, (Class<?>)ChiseledBookshelf.class), 
    CHISELED_COPPER(-1), 
    CHISELED_DEEPSLATE(-1), 
    CHISELED_NETHER_BRICKS(-1), 
    CHISELED_POLISHED_BLACKSTONE(-1), 
    CHISELED_QUARTZ_BLOCK(-1), 
    CHISELED_RED_SANDSTONE(-1), 
    CHISELED_RESIN_BRICKS(-1), 
    CHISELED_SANDSTONE(-1), 
    CHISELED_STONE_BRICKS(-1), 
    CHISELED_TUFF(-1), 
    CHISELED_TUFF_BRICKS(-1), 
    CHORUS_FLOWER(-1, (Class<?>)Ageable.class), 
    CHORUS_PLANT(-1, (Class<?>)MultipleFacing.class), 
    CLAY(-1), 
    CLOSED_EYEBLOSSOM(-1), 
    COAL_BLOCK(-1), 
    COAL_ORE(-1), 
    COARSE_DIRT(-1), 
    COBBLED_DEEPSLATE(-1), 
    COBBLED_DEEPSLATE_SLAB(-1, (Class<?>)Slab.class), 
    COBBLED_DEEPSLATE_STAIRS(-1, (Class<?>)Stairs.class), 
    COBBLED_DEEPSLATE_WALL(-1, (Class<?>)Wall.class), 
    COBBLESTONE(-1), 
    COBBLESTONE_SLAB(-1, (Class<?>)Slab.class), 
    COBBLESTONE_STAIRS(-1, (Class<?>)Stairs.class), 
    COBBLESTONE_WALL(-1, (Class<?>)Wall.class), 
    COBWEB(-1), 
    COCOA(-1, (Class<?>)Cocoa.class), 
    COMMAND_BLOCK(-1, (Class<?>)CommandBlock.class), 
    COMPARATOR(-1, (Class<?>)Comparator.class), 
    COMPOSTER(-1, (Class<?>)Levelled.class), 
    CONDUIT(-1, (Class<?>)Waterlogged.class), 
    COPPER_BARS(-1, (Class<?>)Fence.class), 
    COPPER_BLOCK(-1), 
    COPPER_BULB(-1, (Class<?>)CopperBulb.class), 
    COPPER_CHAIN(-1, (Class<?>)Chain.class), 
    COPPER_CHEST(-1, (Class<?>)Chest.class), 
    COPPER_DOOR(-1, (Class<?>)Door.class), 
    COPPER_GOLEM_STATUE(-1, (Class<?>)CopperGolemStatue.class), 
    COPPER_GRATE(-1, (Class<?>)Waterlogged.class), 
    COPPER_LANTERN(-1, (Class<?>)Lantern.class), 
    COPPER_ORE(-1), 
    COPPER_TORCH(-1), 
    COPPER_TRAPDOOR(-1, (Class<?>)TrapDoor.class), 
    COPPER_WALL_TORCH(-1, (Class<?>)Directional.class), 
    CORNFLOWER(-1), 
    CRACKED_DEEPSLATE_BRICKS(-1), 
    CRACKED_DEEPSLATE_TILES(-1), 
    CRACKED_NETHER_BRICKS(-1), 
    CRACKED_POLISHED_BLACKSTONE_BRICKS(-1), 
    CRACKED_STONE_BRICKS(-1), 
    CRAFTER(-1, (Class<?>)Crafter.class), 
    CRAFTING_TABLE(-1), 
    CREAKING_HEART(-1, (Class<?>)CreakingHeart.class), 
    CREEPER_HEAD(-1, (Class<?>)Skull.class), 
    CREEPER_WALL_HEAD(-1, (Class<?>)WallSkull.class), 
    CRIMSON_BUTTON(-1, (Class<?>)Switch.class), 
    CRIMSON_DOOR(-1, (Class<?>)Door.class), 
    CRIMSON_FENCE(-1, (Class<?>)Fence.class), 
    CRIMSON_FENCE_GATE(-1, (Class<?>)Gate.class), 
    CRIMSON_FUNGUS(-1), 
    CRIMSON_HANGING_SIGN(-1, (Class<?>)HangingSign.class), 
    CRIMSON_HYPHAE(-1, (Class<?>)Orientable.class), 
    CRIMSON_NYLIUM(-1), 
    CRIMSON_PLANKS(-1), 
    CRIMSON_PRESSURE_PLATE(-1, (Class<?>)Powerable.class), 
    CRIMSON_ROOTS(-1), 
    CRIMSON_SHELF(-1, (Class<?>)Shelf.class), 
    CRIMSON_SIGN(-1, (Class<?>)Sign.class), 
    CRIMSON_SLAB(-1, (Class<?>)Slab.class), 
    CRIMSON_STAIRS(-1, (Class<?>)Stairs.class), 
    CRIMSON_STEM(-1, (Class<?>)Orientable.class), 
    CRIMSON_TRAPDOOR(-1, (Class<?>)TrapDoor.class), 
    CRIMSON_WALL_HANGING_SIGN(-1, (Class<?>)WallHangingSign.class), 
    CRIMSON_WALL_SIGN(-1, (Class<?>)WallSign.class), 
    CRYING_OBSIDIAN(-1), 
    CUT_COPPER(-1), 
    CUT_COPPER_SLAB(-1, (Class<?>)Slab.class), 
    CUT_COPPER_STAIRS(-1, (Class<?>)Stairs.class), 
    CUT_RED_SANDSTONE(-1), 
    CUT_RED_SANDSTONE_SLAB(-1, (Class<?>)Slab.class), 
    CUT_SANDSTONE(-1), 
    CUT_SANDSTONE_SLAB(-1, (Class<?>)Slab.class), 
    CYAN_BANNER(-1, (Class<?>)Rotatable.class), 
    CYAN_BED(-1, (Class<?>)Bed.class), 
    CYAN_CANDLE(-1, (Class<?>)Candle.class), 
    CYAN_CANDLE_CAKE(-1, (Class<?>)Lightable.class), 
    CYAN_CARPET(-1), 
    CYAN_CONCRETE(-1), 
    CYAN_CONCRETE_POWDER(-1), 
    CYAN_GLAZED_TERRACOTTA(-1, (Class<?>)Directional.class), 
    CYAN_SHULKER_BOX(-1, (Class<?>)Directional.class), 
    CYAN_STAINED_GLASS(-1), 
    CYAN_STAINED_GLASS_PANE(-1, (Class<?>)GlassPane.class), 
    CYAN_TERRACOTTA(-1), 
    CYAN_WALL_BANNER(-1, (Class<?>)Directional.class), 
    CYAN_WOOL(-1), 
    DAMAGED_ANVIL(-1, (Class<?>)Directional.class), 
    DANDELION(-1), 
    DARK_OAK_BUTTON(-1, (Class<?>)Switch.class), 
    DARK_OAK_DOOR(-1, (Class<?>)Door.class), 
    DARK_OAK_FENCE(-1, (Class<?>)Fence.class), 
    DARK_OAK_FENCE_GATE(-1, (Class<?>)Gate.class), 
    DARK_OAK_HANGING_SIGN(-1, (Class<?>)HangingSign.class), 
    DARK_OAK_LEAVES(-1, (Class<?>)Leaves.class), 
    DARK_OAK_LOG(-1, (Class<?>)Orientable.class), 
    DARK_OAK_PLANKS(-1), 
    DARK_OAK_PRESSURE_PLATE(-1, (Class<?>)Powerable.class), 
    DARK_OAK_SAPLING(-1, (Class<?>)Sapling.class), 
    DARK_OAK_SHELF(-1, (Class<?>)Shelf.class), 
    DARK_OAK_SIGN(-1, (Class<?>)Sign.class), 
    DARK_OAK_SLAB(-1, (Class<?>)Slab.class), 
    DARK_OAK_STAIRS(-1, (Class<?>)Stairs.class), 
    DARK_OAK_TRAPDOOR(-1, (Class<?>)TrapDoor.class), 
    DARK_OAK_WALL_HANGING_SIGN(-1, (Class<?>)WallHangingSign.class), 
    DARK_OAK_WALL_SIGN(-1, (Class<?>)WallSign.class), 
    DARK_OAK_WOOD(-1, (Class<?>)Orientable.class), 
    DARK_PRISMARINE(-1), 
    DARK_PRISMARINE_SLAB(-1, (Class<?>)Slab.class), 
    DARK_PRISMARINE_STAIRS(-1, (Class<?>)Stairs.class), 
    DAYLIGHT_DETECTOR(-1, (Class<?>)DaylightDetector.class), 
    DEAD_BRAIN_CORAL(-1, (Class<?>)Waterlogged.class), 
    DEAD_BRAIN_CORAL_BLOCK(-1), 
    DEAD_BRAIN_CORAL_FAN(-1, (Class<?>)Waterlogged.class), 
    DEAD_BRAIN_CORAL_WALL_FAN(-1, (Class<?>)CoralWallFan.class), 
    DEAD_BUBBLE_CORAL(-1, (Class<?>)Waterlogged.class), 
    DEAD_BUBBLE_CORAL_BLOCK(-1), 
    DEAD_BUBBLE_CORAL_FAN(-1, (Class<?>)Waterlogged.class), 
    DEAD_BUBBLE_CORAL_WALL_FAN(-1, (Class<?>)CoralWallFan.class), 
    DEAD_BUSH(-1), 
    DEAD_FIRE_CORAL(-1, (Class<?>)Waterlogged.class), 
    DEAD_FIRE_CORAL_BLOCK(-1), 
    DEAD_FIRE_CORAL_FAN(-1, (Class<?>)Waterlogged.class), 
    DEAD_FIRE_CORAL_WALL_FAN(-1, (Class<?>)CoralWallFan.class), 
    DEAD_HORN_CORAL(-1, (Class<?>)Waterlogged.class), 
    DEAD_HORN_CORAL_BLOCK(-1), 
    DEAD_HORN_CORAL_FAN(-1, (Class<?>)Waterlogged.class), 
    DEAD_HORN_CORAL_WALL_FAN(-1, (Class<?>)CoralWallFan.class), 
    DEAD_TUBE_CORAL(-1, (Class<?>)Waterlogged.class), 
    DEAD_TUBE_CORAL_BLOCK(-1), 
    DEAD_TUBE_CORAL_FAN(-1, (Class<?>)Waterlogged.class), 
    DEAD_TUBE_CORAL_WALL_FAN(-1, (Class<?>)CoralWallFan.class), 
    DECORATED_POT(-1, (Class<?>)DecoratedPot.class), 
    DEEPSLATE(-1, (Class<?>)Orientable.class), 
    DEEPSLATE_BRICK_SLAB(-1, (Class<?>)Slab.class), 
    DEEPSLATE_BRICK_STAIRS(-1, (Class<?>)Stairs.class), 
    DEEPSLATE_BRICK_WALL(-1, (Class<?>)Wall.class), 
    DEEPSLATE_BRICKS(-1), 
    DEEPSLATE_COAL_ORE(-1), 
    DEEPSLATE_COPPER_ORE(-1), 
    DEEPSLATE_DIAMOND_ORE(-1), 
    DEEPSLATE_EMERALD_ORE(-1), 
    DEEPSLATE_GOLD_ORE(-1), 
    DEEPSLATE_IRON_ORE(-1), 
    DEEPSLATE_LAPIS_ORE(-1), 
    DEEPSLATE_REDSTONE_ORE(-1, (Class<?>)Lightable.class), 
    DEEPSLATE_TILE_SLAB(-1, (Class<?>)Slab.class), 
    DEEPSLATE_TILE_STAIRS(-1, (Class<?>)Stairs.class), 
    DEEPSLATE_TILE_WALL(-1, (Class<?>)Wall.class), 
    DEEPSLATE_TILES(-1), 
    DETECTOR_RAIL(-1, (Class<?>)RedstoneRail.class), 
    DIAMOND_BLOCK(-1), 
    DIAMOND_ORE(-1), 
    DIORITE(-1), 
    DIORITE_SLAB(-1, (Class<?>)Slab.class), 
    DIORITE_STAIRS(-1, (Class<?>)Stairs.class), 
    DIORITE_WALL(-1, (Class<?>)Wall.class), 
    DIRT(-1), 
    DIRT_PATH(-1), 
    DISPENSER(-1, (Class<?>)Dispenser.class), 
    DRAGON_EGG(-1), 
    DRAGON_HEAD(-1, (Class<?>)Skull.class), 
    DRAGON_WALL_HEAD(-1, (Class<?>)WallSkull.class), 
    DRIED_GHAST(-1, (Class<?>)DriedGhast.class), 
    DRIED_KELP_BLOCK(-1), 
    DRIPSTONE_BLOCK(-1), 
    DROPPER(-1, (Class<?>)Dispenser.class), 
    EMERALD_BLOCK(-1), 
    EMERALD_ORE(-1), 
    ENCHANTING_TABLE(-1), 
    END_GATEWAY(-1), 
    END_PORTAL(-1), 
    END_PORTAL_FRAME(-1, (Class<?>)EndPortalFrame.class), 
    END_ROD(-1, (Class<?>)Directional.class), 
    END_STONE(-1), 
    END_STONE_BRICK_SLAB(-1, (Class<?>)Slab.class), 
    END_STONE_BRICK_STAIRS(-1, (Class<?>)Stairs.class), 
    END_STONE_BRICK_WALL(-1, (Class<?>)Wall.class), 
    END_STONE_BRICKS(-1), 
    ENDER_CHEST(-1, (Class<?>)EnderChest.class), 
    EXPOSED_CHISELED_COPPER(-1), 
    EXPOSED_COPPER(-1), 
    EXPOSED_COPPER_BARS(-1, (Class<?>)Fence.class), 
    EXPOSED_COPPER_BULB(-1, (Class<?>)CopperBulb.class), 
    EXPOSED_COPPER_CHAIN(-1, (Class<?>)Chain.class), 
    EXPOSED_COPPER_CHEST(-1, (Class<?>)Chest.class), 
    EXPOSED_COPPER_DOOR(-1, (Class<?>)Door.class), 
    EXPOSED_COPPER_GOLEM_STATUE(-1, (Class<?>)CopperGolemStatue.class), 
    EXPOSED_COPPER_GRATE(-1, (Class<?>)Waterlogged.class), 
    EXPOSED_COPPER_LANTERN(-1, (Class<?>)Lantern.class), 
    EXPOSED_COPPER_TRAPDOOR(-1, (Class<?>)TrapDoor.class), 
    EXPOSED_CUT_COPPER(-1), 
    EXPOSED_CUT_COPPER_SLAB(-1, (Class<?>)Slab.class), 
    EXPOSED_CUT_COPPER_STAIRS(-1, (Class<?>)Stairs.class), 
    EXPOSED_LIGHTNING_ROD(-1, (Class<?>)LightningRod.class), 
    FARMLAND(-1, (Class<?>)Farmland.class), 
    FERN(-1), 
    FIRE(-1, (Class<?>)Fire.class), 
    FIRE_CORAL(-1, (Class<?>)Waterlogged.class), 
    FIRE_CORAL_BLOCK(-1), 
    FIRE_CORAL_FAN(-1, (Class<?>)Waterlogged.class), 
    FIRE_CORAL_WALL_FAN(-1, (Class<?>)CoralWallFan.class), 
    FIREFLY_BUSH(-1), 
    FLETCHING_TABLE(-1), 
    FLOWER_POT(-1), 
    FLOWERING_AZALEA(-1), 
    FLOWERING_AZALEA_LEAVES(-1, (Class<?>)Leaves.class), 
    FROGSPAWN(-1), 
    FROSTED_ICE(-1, (Class<?>)Ageable.class), 
    FURNACE(-1, (Class<?>)Furnace.class), 
    GILDED_BLACKSTONE(-1), 
    GLASS(-1), 
    GLASS_PANE(-1, (Class<?>)Fence.class), 
    GLOW_LICHEN(-1, (Class<?>)GlowLichen.class), 
    GLOWSTONE(-1), 
    GOLD_BLOCK(-1), 
    GOLD_ORE(-1), 
    GRANITE(-1), 
    GRANITE_SLAB(-1, (Class<?>)Slab.class), 
    GRANITE_STAIRS(-1, (Class<?>)Stairs.class), 
    GRANITE_WALL(-1, (Class<?>)Wall.class), 
    GRASS_BLOCK(-1, (Class<?>)Snowable.class), 
    GRAVEL(-1), 
    GRAY_BANNER(-1, (Class<?>)Rotatable.class), 
    GRAY_BED(-1, (Class<?>)Bed.class), 
    GRAY_CANDLE(-1, (Class<?>)Candle.class), 
    GRAY_CANDLE_CAKE(-1, (Class<?>)Lightable.class), 
    GRAY_CARPET(-1), 
    GRAY_CONCRETE(-1), 
    GRAY_CONCRETE_POWDER(-1), 
    GRAY_GLAZED_TERRACOTTA(-1, (Class<?>)Directional.class), 
    GRAY_SHULKER_BOX(-1, (Class<?>)Directional.class), 
    GRAY_STAINED_GLASS(-1), 
    GRAY_STAINED_GLASS_PANE(-1, (Class<?>)GlassPane.class), 
    GRAY_TERRACOTTA(-1), 
    GRAY_WALL_BANNER(-1, (Class<?>)Directional.class), 
    GRAY_WOOL(-1), 
    GREEN_BANNER(-1, (Class<?>)Rotatable.class), 
    GREEN_BED(-1, (Class<?>)Bed.class), 
    GREEN_CANDLE(-1, (Class<?>)Candle.class), 
    GREEN_CANDLE_CAKE(-1, (Class<?>)Lightable.class), 
    GREEN_CARPET(-1), 
    GREEN_CONCRETE(-1), 
    GREEN_CONCRETE_POWDER(-1), 
    GREEN_GLAZED_TERRACOTTA(-1, (Class<?>)Directional.class), 
    GREEN_SHULKER_BOX(-1, (Class<?>)Directional.class), 
    GREEN_STAINED_GLASS(-1), 
    GREEN_STAINED_GLASS_PANE(-1, (Class<?>)GlassPane.class), 
    GREEN_TERRACOTTA(-1), 
    GREEN_WALL_BANNER(-1, (Class<?>)Directional.class), 
    GREEN_WOOL(-1), 
    GRINDSTONE(-1, (Class<?>)Grindstone.class), 
    HANGING_ROOTS(-1, (Class<?>)Waterlogged.class), 
    HAY_BLOCK(-1, (Class<?>)Orientable.class), 
    HEAVY_CORE(-1, (Class<?>)Waterlogged.class), 
    HEAVY_WEIGHTED_PRESSURE_PLATE(-1, (Class<?>)AnaloguePowerable.class), 
    HONEY_BLOCK(-1), 
    HONEYCOMB_BLOCK(-1), 
    HOPPER(-1, (Class<?>)Hopper.class), 
    HORN_CORAL(-1, (Class<?>)Waterlogged.class), 
    HORN_CORAL_BLOCK(-1), 
    HORN_CORAL_FAN(-1, (Class<?>)Waterlogged.class), 
    HORN_CORAL_WALL_FAN(-1, (Class<?>)CoralWallFan.class), 
    ICE(-1), 
    INFESTED_CHISELED_STONE_BRICKS(-1), 
    INFESTED_COBBLESTONE(-1), 
    INFESTED_CRACKED_STONE_BRICKS(-1), 
    INFESTED_DEEPSLATE(-1, (Class<?>)Orientable.class), 
    INFESTED_MOSSY_STONE_BRICKS(-1), 
    INFESTED_STONE(-1), 
    INFESTED_STONE_BRICKS(-1), 
    IRON_BARS(-1, (Class<?>)Fence.class), 
    IRON_BLOCK(-1), 
    IRON_CHAIN(-1, (Class<?>)Chain.class), 
    IRON_DOOR(-1, (Class<?>)Door.class), 
    IRON_ORE(-1), 
    IRON_TRAPDOOR(-1, (Class<?>)TrapDoor.class), 
    JACK_O_LANTERN(-1, (Class<?>)Directional.class), 
    JIGSAW(-1, (Class<?>)Jigsaw.class), 
    JUKEBOX(-1, (Class<?>)Jukebox.class), 
    JUNGLE_BUTTON(-1, (Class<?>)Switch.class), 
    JUNGLE_DOOR(-1, (Class<?>)Door.class), 
    JUNGLE_FENCE(-1, (Class<?>)Fence.class), 
    JUNGLE_FENCE_GATE(-1, (Class<?>)Gate.class), 
    JUNGLE_HANGING_SIGN(-1, (Class<?>)HangingSign.class), 
    JUNGLE_LEAVES(-1, (Class<?>)Leaves.class), 
    JUNGLE_LOG(-1, (Class<?>)Orientable.class), 
    JUNGLE_PLANKS(-1), 
    JUNGLE_PRESSURE_PLATE(-1, (Class<?>)Powerable.class), 
    JUNGLE_SAPLING(-1, (Class<?>)Sapling.class), 
    JUNGLE_SHELF(-1, (Class<?>)Shelf.class), 
    JUNGLE_SIGN(-1, (Class<?>)Sign.class), 
    JUNGLE_SLAB(-1, (Class<?>)Slab.class), 
    JUNGLE_STAIRS(-1, (Class<?>)Stairs.class), 
    JUNGLE_TRAPDOOR(-1, (Class<?>)TrapDoor.class), 
    JUNGLE_WALL_HANGING_SIGN(-1, (Class<?>)WallHangingSign.class), 
    JUNGLE_WALL_SIGN(-1, (Class<?>)WallSign.class), 
    JUNGLE_WOOD(-1, (Class<?>)Orientable.class), 
    KELP(-1, (Class<?>)Ageable.class), 
    KELP_PLANT(-1), 
    LADDER(-1, (Class<?>)Ladder.class), 
    LANTERN(-1, (Class<?>)Lantern.class), 
    LAPIS_BLOCK(-1), 
    LAPIS_ORE(-1), 
    LARGE_AMETHYST_BUD(-1, (Class<?>)AmethystCluster.class), 
    LARGE_FERN(-1, (Class<?>)Bisected.class), 
    LAVA(-1, (Class<?>)Levelled.class), 
    LAVA_CAULDRON(-1), 
    LEAF_LITTER(-1, (Class<?>)LeafLitter.class), 
    LECTERN(-1, (Class<?>)Lectern.class), 
    LEVER(-1, (Class<?>)Switch.class), 
    LIGHT(-1, (Class<?>)Light.class), 
    LIGHT_BLUE_BANNER(-1, (Class<?>)Rotatable.class), 
    LIGHT_BLUE_BED(-1, (Class<?>)Bed.class), 
    LIGHT_BLUE_CANDLE(-1, (Class<?>)Candle.class), 
    LIGHT_BLUE_CANDLE_CAKE(-1, (Class<?>)Lightable.class), 
    LIGHT_BLUE_CARPET(-1), 
    LIGHT_BLUE_CONCRETE(-1), 
    LIGHT_BLUE_CONCRETE_POWDER(-1), 
    LIGHT_BLUE_GLAZED_TERRACOTTA(-1, (Class<?>)Directional.class), 
    LIGHT_BLUE_SHULKER_BOX(-1, (Class<?>)Directional.class), 
    LIGHT_BLUE_STAINED_GLASS(-1), 
    LIGHT_BLUE_STAINED_GLASS_PANE(-1, (Class<?>)GlassPane.class), 
    LIGHT_BLUE_TERRACOTTA(-1), 
    LIGHT_BLUE_WALL_BANNER(-1, (Class<?>)Directional.class), 
    LIGHT_BLUE_WOOL(-1), 
    LIGHT_GRAY_BANNER(-1, (Class<?>)Rotatable.class), 
    LIGHT_GRAY_BED(-1, (Class<?>)Bed.class), 
    LIGHT_GRAY_CANDLE(-1, (Class<?>)Candle.class), 
    LIGHT_GRAY_CANDLE_CAKE(-1, (Class<?>)Lightable.class), 
    LIGHT_GRAY_CARPET(-1), 
    LIGHT_GRAY_CONCRETE(-1), 
    LIGHT_GRAY_CONCRETE_POWDER(-1), 
    LIGHT_GRAY_GLAZED_TERRACOTTA(-1, (Class<?>)Directional.class), 
    LIGHT_GRAY_SHULKER_BOX(-1, (Class<?>)Directional.class), 
    LIGHT_GRAY_STAINED_GLASS(-1), 
    LIGHT_GRAY_STAINED_GLASS_PANE(-1, (Class<?>)GlassPane.class), 
    LIGHT_GRAY_TERRACOTTA(-1), 
    LIGHT_GRAY_WALL_BANNER(-1, (Class<?>)Directional.class), 
    LIGHT_GRAY_WOOL(-1), 
    LIGHT_WEIGHTED_PRESSURE_PLATE(-1, (Class<?>)AnaloguePowerable.class), 
    LIGHTNING_ROD(-1, (Class<?>)LightningRod.class), 
    LILAC(-1, (Class<?>)Bisected.class), 
    LILY_OF_THE_VALLEY(-1), 
    LILY_PAD(-1), 
    LIME_BANNER(-1, (Class<?>)Rotatable.class), 
    LIME_BED(-1, (Class<?>)Bed.class), 
    LIME_CANDLE(-1, (Class<?>)Candle.class), 
    LIME_CANDLE_CAKE(-1, (Class<?>)Lightable.class), 
    LIME_CARPET(-1), 
    LIME_CONCRETE(-1), 
    LIME_CONCRETE_POWDER(-1), 
    LIME_GLAZED_TERRACOTTA(-1, (Class<?>)Directional.class), 
    LIME_SHULKER_BOX(-1, (Class<?>)Directional.class), 
    LIME_STAINED_GLASS(-1), 
    LIME_STAINED_GLASS_PANE(-1, (Class<?>)GlassPane.class), 
    LIME_TERRACOTTA(-1), 
    LIME_WALL_BANNER(-1, (Class<?>)Directional.class), 
    LIME_WOOL(-1), 
    LODESTONE(-1), 
    LOOM(-1, (Class<?>)Directional.class), 
    MAGENTA_BANNER(-1, (Class<?>)Rotatable.class), 
    MAGENTA_BED(-1, (Class<?>)Bed.class), 
    MAGENTA_CANDLE(-1, (Class<?>)Candle.class), 
    MAGENTA_CANDLE_CAKE(-1, (Class<?>)Lightable.class), 
    MAGENTA_CARPET(-1), 
    MAGENTA_CONCRETE(-1), 
    MAGENTA_CONCRETE_POWDER(-1), 
    MAGENTA_GLAZED_TERRACOTTA(-1, (Class<?>)Directional.class), 
    MAGENTA_SHULKER_BOX(-1, (Class<?>)Directional.class), 
    MAGENTA_STAINED_GLASS(-1), 
    MAGENTA_STAINED_GLASS_PANE(-1, (Class<?>)GlassPane.class), 
    MAGENTA_TERRACOTTA(-1), 
    MAGENTA_WALL_BANNER(-1, (Class<?>)Directional.class), 
    MAGENTA_WOOL(-1), 
    MAGMA_BLOCK(-1), 
    MANGROVE_BUTTON(-1, (Class<?>)Switch.class), 
    MANGROVE_DOOR(-1, (Class<?>)Door.class), 
    MANGROVE_FENCE(-1, (Class<?>)Fence.class), 
    MANGROVE_FENCE_GATE(-1, (Class<?>)Gate.class), 
    MANGROVE_HANGING_SIGN(-1, (Class<?>)HangingSign.class), 
    MANGROVE_LEAVES(-1, (Class<?>)Leaves.class), 
    MANGROVE_LOG(-1, (Class<?>)Orientable.class), 
    MANGROVE_PLANKS(-1), 
    MANGROVE_PRESSURE_PLATE(-1, (Class<?>)Powerable.class), 
    MANGROVE_PROPAGULE(-1, (Class<?>)MangrovePropagule.class), 
    MANGROVE_ROOTS(-1, (Class<?>)Waterlogged.class), 
    MANGROVE_SHELF(-1, (Class<?>)Shelf.class), 
    MANGROVE_SIGN(-1, (Class<?>)Sign.class), 
    MANGROVE_SLAB(-1, (Class<?>)Slab.class), 
    MANGROVE_STAIRS(-1, (Class<?>)Stairs.class), 
    MANGROVE_TRAPDOOR(-1, (Class<?>)TrapDoor.class), 
    MANGROVE_WALL_HANGING_SIGN(-1, (Class<?>)WallHangingSign.class), 
    MANGROVE_WALL_SIGN(-1, (Class<?>)WallSign.class), 
    MANGROVE_WOOD(-1, (Class<?>)Orientable.class), 
    MEDIUM_AMETHYST_BUD(-1, (Class<?>)AmethystCluster.class), 
    MELON(-1), 
    MELON_STEM(-1, (Class<?>)Ageable.class), 
    MOSS_BLOCK(-1), 
    MOSS_CARPET(-1), 
    MOSSY_COBBLESTONE(-1), 
    MOSSY_COBBLESTONE_SLAB(-1, (Class<?>)Slab.class), 
    MOSSY_COBBLESTONE_STAIRS(-1, (Class<?>)Stairs.class), 
    MOSSY_COBBLESTONE_WALL(-1, (Class<?>)Wall.class), 
    MOSSY_STONE_BRICK_SLAB(-1, (Class<?>)Slab.class), 
    MOSSY_STONE_BRICK_STAIRS(-1, (Class<?>)Stairs.class), 
    MOSSY_STONE_BRICK_WALL(-1, (Class<?>)Wall.class), 
    MOSSY_STONE_BRICKS(-1), 
    MOVING_PISTON(-1, (Class<?>)TechnicalPiston.class), 
    MUD(-1), 
    MUD_BRICK_SLAB(-1, (Class<?>)Slab.class), 
    MUD_BRICK_STAIRS(-1, (Class<?>)Stairs.class), 
    MUD_BRICK_WALL(-1, (Class<?>)Wall.class), 
    MUD_BRICKS(-1), 
    MUDDY_MANGROVE_ROOTS(-1, (Class<?>)Orientable.class), 
    MUSHROOM_STEM(-1, (Class<?>)MultipleFacing.class), 
    MYCELIUM(-1, (Class<?>)Snowable.class), 
    NETHER_BRICK_FENCE(-1, (Class<?>)Fence.class), 
    NETHER_BRICK_SLAB(-1, (Class<?>)Slab.class), 
    NETHER_BRICK_STAIRS(-1, (Class<?>)Stairs.class), 
    NETHER_BRICK_WALL(-1, (Class<?>)Wall.class), 
    NETHER_BRICKS(-1), 
    NETHER_GOLD_ORE(-1), 
    NETHER_PORTAL(-1, (Class<?>)Orientable.class), 
    NETHER_QUARTZ_ORE(-1), 
    NETHER_SPROUTS(-1), 
    NETHER_WART(-1, (Class<?>)Ageable.class), 
    NETHER_WART_BLOCK(-1), 
    NETHERITE_BLOCK(-1), 
    NETHERRACK(-1), 
    NOTE_BLOCK(-1, (Class<?>)NoteBlock.class), 
    OAK_BUTTON(-1, (Class<?>)Switch.class), 
    OAK_DOOR(-1, (Class<?>)Door.class), 
    OAK_FENCE(-1, (Class<?>)Fence.class), 
    OAK_FENCE_GATE(-1, (Class<?>)Gate.class), 
    OAK_HANGING_SIGN(-1, (Class<?>)HangingSign.class), 
    OAK_LEAVES(-1, (Class<?>)Leaves.class), 
    OAK_LOG(-1, (Class<?>)Orientable.class), 
    OAK_PLANKS(-1), 
    OAK_PRESSURE_PLATE(-1, (Class<?>)Powerable.class), 
    OAK_SAPLING(-1, (Class<?>)Sapling.class), 
    OAK_SHELF(-1, (Class<?>)Shelf.class), 
    OAK_SIGN(-1, (Class<?>)Sign.class), 
    OAK_SLAB(-1, (Class<?>)Slab.class), 
    OAK_STAIRS(-1, (Class<?>)Stairs.class), 
    OAK_TRAPDOOR(-1, (Class<?>)TrapDoor.class), 
    OAK_WALL_HANGING_SIGN(-1, (Class<?>)WallHangingSign.class), 
    OAK_WALL_SIGN(-1, (Class<?>)WallSign.class), 
    OAK_WOOD(-1, (Class<?>)Orientable.class), 
    OBSERVER(-1, (Class<?>)Observer.class), 
    OBSIDIAN(-1), 
    OCHRE_FROGLIGHT(-1, (Class<?>)Orientable.class), 
    OPEN_EYEBLOSSOM(-1), 
    ORANGE_BANNER(-1, (Class<?>)Rotatable.class), 
    ORANGE_BED(-1, (Class<?>)Bed.class), 
    ORANGE_CANDLE(-1, (Class<?>)Candle.class), 
    ORANGE_CANDLE_CAKE(-1, (Class<?>)Lightable.class), 
    ORANGE_CARPET(-1), 
    ORANGE_CONCRETE(-1), 
    ORANGE_CONCRETE_POWDER(-1), 
    ORANGE_GLAZED_TERRACOTTA(-1, (Class<?>)Directional.class), 
    ORANGE_SHULKER_BOX(-1, (Class<?>)Directional.class), 
    ORANGE_STAINED_GLASS(-1), 
    ORANGE_STAINED_GLASS_PANE(-1, (Class<?>)GlassPane.class), 
    ORANGE_TERRACOTTA(-1), 
    ORANGE_TULIP(-1), 
    ORANGE_WALL_BANNER(-1, (Class<?>)Directional.class), 
    ORANGE_WOOL(-1), 
    OXEYE_DAISY(-1), 
    OXIDIZED_CHISELED_COPPER(-1), 
    OXIDIZED_COPPER(-1), 
    OXIDIZED_COPPER_BARS(-1, (Class<?>)Fence.class), 
    OXIDIZED_COPPER_BULB(-1, (Class<?>)CopperBulb.class), 
    OXIDIZED_COPPER_CHAIN(-1, (Class<?>)Chain.class), 
    OXIDIZED_COPPER_CHEST(-1, (Class<?>)Chest.class), 
    OXIDIZED_COPPER_DOOR(-1, (Class<?>)Door.class), 
    OXIDIZED_COPPER_GOLEM_STATUE(-1, (Class<?>)CopperGolemStatue.class), 
    OXIDIZED_COPPER_GRATE(-1, (Class<?>)Waterlogged.class), 
    OXIDIZED_COPPER_LANTERN(-1, (Class<?>)Lantern.class), 
    OXIDIZED_COPPER_TRAPDOOR(-1, (Class<?>)TrapDoor.class), 
    OXIDIZED_CUT_COPPER(-1), 
    OXIDIZED_CUT_COPPER_SLAB(-1, (Class<?>)Slab.class), 
    OXIDIZED_CUT_COPPER_STAIRS(-1, (Class<?>)Stairs.class), 
    OXIDIZED_LIGHTNING_ROD(-1, (Class<?>)LightningRod.class), 
    PACKED_ICE(-1), 
    PACKED_MUD(-1), 
    PALE_HANGING_MOSS(-1, (Class<?>)HangingMoss.class), 
    PALE_MOSS_BLOCK(-1), 
    PALE_MOSS_CARPET(-1, (Class<?>)MossyCarpet.class), 
    PALE_OAK_BUTTON(-1, (Class<?>)Switch.class), 
    PALE_OAK_DOOR(-1, (Class<?>)Door.class), 
    PALE_OAK_FENCE(-1, (Class<?>)Fence.class), 
    PALE_OAK_FENCE_GATE(-1, (Class<?>)Gate.class), 
    PALE_OAK_HANGING_SIGN(-1, (Class<?>)HangingSign.class), 
    PALE_OAK_LEAVES(-1, (Class<?>)Leaves.class), 
    PALE_OAK_LOG(-1, (Class<?>)Orientable.class), 
    PALE_OAK_PLANKS(-1), 
    PALE_OAK_PRESSURE_PLATE(-1, (Class<?>)Powerable.class), 
    PALE_OAK_SAPLING(-1, (Class<?>)Sapling.class), 
    PALE_OAK_SHELF(-1, (Class<?>)Shelf.class), 
    PALE_OAK_SIGN(-1, (Class<?>)Sign.class), 
    PALE_OAK_SLAB(-1, (Class<?>)Slab.class), 
    PALE_OAK_STAIRS(-1, (Class<?>)Stairs.class), 
    PALE_OAK_TRAPDOOR(-1, (Class<?>)TrapDoor.class), 
    PALE_OAK_WALL_HANGING_SIGN(-1, (Class<?>)WallHangingSign.class), 
    PALE_OAK_WALL_SIGN(-1, (Class<?>)WallSign.class), 
    PALE_OAK_WOOD(-1, (Class<?>)Orientable.class), 
    PEARLESCENT_FROGLIGHT(-1, (Class<?>)Orientable.class), 
    PEONY(-1, (Class<?>)Bisected.class), 
    PETRIFIED_OAK_SLAB(-1, (Class<?>)Slab.class), 
    PIGLIN_HEAD(-1, (Class<?>)Skull.class), 
    PIGLIN_WALL_HEAD(-1, (Class<?>)WallSkull.class), 
    PINK_BANNER(-1, (Class<?>)Rotatable.class), 
    PINK_BED(-1, (Class<?>)Bed.class), 
    PINK_CANDLE(-1, (Class<?>)Candle.class), 
    PINK_CANDLE_CAKE(-1, (Class<?>)Lightable.class), 
    PINK_CARPET(-1), 
    PINK_CONCRETE(-1), 
    PINK_CONCRETE_POWDER(-1), 
    PINK_GLAZED_TERRACOTTA(-1, (Class<?>)Directional.class), 
    PINK_PETALS(-1, (Class<?>)FlowerBed.class), 
    PINK_SHULKER_BOX(-1, (Class<?>)Directional.class), 
    PINK_STAINED_GLASS(-1), 
    PINK_STAINED_GLASS_PANE(-1, (Class<?>)GlassPane.class), 
    PINK_TERRACOTTA(-1), 
    PINK_TULIP(-1), 
    PINK_WALL_BANNER(-1, (Class<?>)Directional.class), 
    PINK_WOOL(-1), 
    PISTON(-1, (Class<?>)Piston.class), 
    PISTON_HEAD(-1, (Class<?>)PistonHead.class), 
    PITCHER_CROP(-1, (Class<?>)PitcherCrop.class), 
    PITCHER_PLANT(-1, (Class<?>)Bisected.class), 
    PLAYER_HEAD(-1, (Class<?>)Skull.class), 
    PLAYER_WALL_HEAD(-1, (Class<?>)WallSkull.class), 
    PODZOL(-1, (Class<?>)Snowable.class), 
    POINTED_DRIPSTONE(-1, (Class<?>)PointedDripstone.class), 
    POLISHED_ANDESITE(-1), 
    POLISHED_ANDESITE_SLAB(-1, (Class<?>)Slab.class), 
    POLISHED_ANDESITE_STAIRS(-1, (Class<?>)Stairs.class), 
    POLISHED_BASALT(-1, (Class<?>)Orientable.class), 
    POLISHED_BLACKSTONE(-1), 
    POLISHED_BLACKSTONE_BRICK_SLAB(-1, (Class<?>)Slab.class), 
    POLISHED_BLACKSTONE_BRICK_STAIRS(-1, (Class<?>)Stairs.class), 
    POLISHED_BLACKSTONE_BRICK_WALL(-1, (Class<?>)Wall.class), 
    POLISHED_BLACKSTONE_BRICKS(-1), 
    POLISHED_BLACKSTONE_BUTTON(-1, (Class<?>)Switch.class), 
    POLISHED_BLACKSTONE_PRESSURE_PLATE(-1, (Class<?>)Powerable.class), 
    POLISHED_BLACKSTONE_SLAB(-1, (Class<?>)Slab.class), 
    POLISHED_BLACKSTONE_STAIRS(-1, (Class<?>)Stairs.class), 
    POLISHED_BLACKSTONE_WALL(-1, (Class<?>)Wall.class), 
    POLISHED_DEEPSLATE(-1), 
    POLISHED_DEEPSLATE_SLAB(-1, (Class<?>)Slab.class), 
    POLISHED_DEEPSLATE_STAIRS(-1, (Class<?>)Stairs.class), 
    POLISHED_DEEPSLATE_WALL(-1, (Class<?>)Wall.class), 
    POLISHED_DIORITE(-1), 
    POLISHED_DIORITE_SLAB(-1, (Class<?>)Slab.class), 
    POLISHED_DIORITE_STAIRS(-1, (Class<?>)Stairs.class), 
    POLISHED_GRANITE(-1), 
    POLISHED_GRANITE_SLAB(-1, (Class<?>)Slab.class), 
    POLISHED_GRANITE_STAIRS(-1, (Class<?>)Stairs.class), 
    POLISHED_TUFF(-1), 
    POLISHED_TUFF_SLAB(-1, (Class<?>)Slab.class), 
    POLISHED_TUFF_STAIRS(-1, (Class<?>)Stairs.class), 
    POLISHED_TUFF_WALL(-1, (Class<?>)Wall.class), 
    POPPY(-1), 
    POTATOES(-1, (Class<?>)Ageable.class), 
    POTTED_ACACIA_SAPLING(-1), 
    POTTED_ALLIUM(-1), 
    POTTED_AZALEA_BUSH(-1), 
    POTTED_AZURE_BLUET(-1), 
    POTTED_BAMBOO(-1), 
    POTTED_BIRCH_SAPLING(-1), 
    POTTED_BLUE_ORCHID(-1), 
    POTTED_BROWN_MUSHROOM(-1), 
    POTTED_CACTUS(-1), 
    POTTED_CHERRY_SAPLING(-1), 
    POTTED_CLOSED_EYEBLOSSOM(-1), 
    POTTED_CORNFLOWER(-1), 
    POTTED_CRIMSON_FUNGUS(-1), 
    POTTED_CRIMSON_ROOTS(-1), 
    POTTED_DANDELION(-1), 
    POTTED_DARK_OAK_SAPLING(-1), 
    POTTED_DEAD_BUSH(-1), 
    POTTED_FERN(-1), 
    POTTED_FLOWERING_AZALEA_BUSH(-1), 
    POTTED_JUNGLE_SAPLING(-1), 
    POTTED_LILY_OF_THE_VALLEY(-1), 
    POTTED_MANGROVE_PROPAGULE(-1), 
    POTTED_OAK_SAPLING(-1), 
    POTTED_OPEN_EYEBLOSSOM(-1), 
    POTTED_ORANGE_TULIP(-1), 
    POTTED_OXEYE_DAISY(-1), 
    POTTED_PALE_OAK_SAPLING(-1), 
    POTTED_PINK_TULIP(-1), 
    POTTED_POPPY(-1), 
    POTTED_RED_MUSHROOM(-1), 
    POTTED_RED_TULIP(-1), 
    POTTED_SPRUCE_SAPLING(-1), 
    POTTED_TORCHFLOWER(-1), 
    POTTED_WARPED_FUNGUS(-1), 
    POTTED_WARPED_ROOTS(-1), 
    POTTED_WHITE_TULIP(-1), 
    POTTED_WITHER_ROSE(-1), 
    POWDER_SNOW(-1), 
    POWDER_SNOW_CAULDRON(-1, (Class<?>)Levelled.class), 
    POWERED_RAIL(-1, (Class<?>)RedstoneRail.class), 
    PRISMARINE(-1), 
    PRISMARINE_BRICK_SLAB(-1, (Class<?>)Slab.class), 
    PRISMARINE_BRICK_STAIRS(-1, (Class<?>)Stairs.class), 
    PRISMARINE_BRICKS(-1), 
    PRISMARINE_SLAB(-1, (Class<?>)Slab.class), 
    PRISMARINE_STAIRS(-1, (Class<?>)Stairs.class), 
    PRISMARINE_WALL(-1, (Class<?>)Wall.class), 
    PUMPKIN(-1), 
    PUMPKIN_STEM(-1, (Class<?>)Ageable.class), 
    PURPLE_BANNER(-1, (Class<?>)Rotatable.class), 
    PURPLE_BED(-1, (Class<?>)Bed.class), 
    PURPLE_CANDLE(-1, (Class<?>)Candle.class), 
    PURPLE_CANDLE_CAKE(-1, (Class<?>)Lightable.class), 
    PURPLE_CARPET(-1), 
    PURPLE_CONCRETE(-1), 
    PURPLE_CONCRETE_POWDER(-1), 
    PURPLE_GLAZED_TERRACOTTA(-1, (Class<?>)Directional.class), 
    PURPLE_SHULKER_BOX(-1, (Class<?>)Directional.class), 
    PURPLE_STAINED_GLASS(-1), 
    PURPLE_STAINED_GLASS_PANE(-1, (Class<?>)GlassPane.class), 
    PURPLE_TERRACOTTA(-1), 
    PURPLE_WALL_BANNER(-1, (Class<?>)Directional.class), 
    PURPLE_WOOL(-1), 
    PURPUR_BLOCK(-1), 
    PURPUR_PILLAR(-1, (Class<?>)Orientable.class), 
    PURPUR_SLAB(-1, (Class<?>)Slab.class), 
    PURPUR_STAIRS(-1, (Class<?>)Stairs.class), 
    QUARTZ_BLOCK(-1), 
    QUARTZ_BRICKS(-1), 
    QUARTZ_PILLAR(-1, (Class<?>)Orientable.class), 
    QUARTZ_SLAB(-1, (Class<?>)Slab.class), 
    QUARTZ_STAIRS(-1, (Class<?>)Stairs.class), 
    RAIL(-1, (Class<?>)Rail.class), 
    RAW_COPPER_BLOCK(-1), 
    RAW_GOLD_BLOCK(-1), 
    RAW_IRON_BLOCK(-1), 
    RED_BANNER(-1, (Class<?>)Rotatable.class), 
    RED_BED(-1, (Class<?>)Bed.class), 
    RED_CANDLE(-1, (Class<?>)Candle.class), 
    RED_CANDLE_CAKE(-1, (Class<?>)Lightable.class), 
    RED_CARPET(-1), 
    RED_CONCRETE(-1), 
    RED_CONCRETE_POWDER(-1), 
    RED_GLAZED_TERRACOTTA(-1, (Class<?>)Directional.class), 
    RED_MUSHROOM(-1), 
    RED_MUSHROOM_BLOCK(-1, (Class<?>)MultipleFacing.class), 
    RED_NETHER_BRICK_SLAB(-1, (Class<?>)Slab.class), 
    RED_NETHER_BRICK_STAIRS(-1, (Class<?>)Stairs.class), 
    RED_NETHER_BRICK_WALL(-1, (Class<?>)Wall.class), 
    RED_NETHER_BRICKS(-1), 
    RED_SAND(-1), 
    RED_SANDSTONE(-1), 
    RED_SANDSTONE_SLAB(-1, (Class<?>)Slab.class), 
    RED_SANDSTONE_STAIRS(-1, (Class<?>)Stairs.class), 
    RED_SANDSTONE_WALL(-1, (Class<?>)Wall.class), 
    RED_SHULKER_BOX(-1, (Class<?>)Directional.class), 
    RED_STAINED_GLASS(-1), 
    RED_STAINED_GLASS_PANE(-1, (Class<?>)GlassPane.class), 
    RED_TERRACOTTA(-1), 
    RED_TULIP(-1), 
    RED_WALL_BANNER(-1, (Class<?>)Directional.class), 
    RED_WOOL(-1), 
    REDSTONE_BLOCK(-1), 
    REDSTONE_LAMP(-1, (Class<?>)Lightable.class), 
    REDSTONE_ORE(-1, (Class<?>)Lightable.class), 
    REDSTONE_TORCH(-1, (Class<?>)Lightable.class), 
    REDSTONE_WALL_TORCH(-1, (Class<?>)RedstoneWallTorch.class), 
    REDSTONE_WIRE(-1, (Class<?>)RedstoneWire.class), 
    REINFORCED_DEEPSLATE(-1), 
    REPEATER(-1, (Class<?>)Repeater.class), 
    REPEATING_COMMAND_BLOCK(-1, (Class<?>)CommandBlock.class), 
    RESIN_BLOCK(-1), 
    RESIN_BRICK_SLAB(-1, (Class<?>)Slab.class), 
    RESIN_BRICK_STAIRS(-1, (Class<?>)Stairs.class), 
    RESIN_BRICK_WALL(-1, (Class<?>)Wall.class), 
    RESIN_BRICKS(-1), 
    RESIN_CLUMP(-1, (Class<?>)ResinClump.class), 
    RESPAWN_ANCHOR(-1, (Class<?>)RespawnAnchor.class), 
    ROOTED_DIRT(-1), 
    ROSE_BUSH(-1, (Class<?>)Bisected.class), 
    SAND(-1), 
    SANDSTONE(-1), 
    SANDSTONE_SLAB(-1, (Class<?>)Slab.class), 
    SANDSTONE_STAIRS(-1, (Class<?>)Stairs.class), 
    SANDSTONE_WALL(-1, (Class<?>)Wall.class), 
    SCAFFOLDING(-1, (Class<?>)Scaffolding.class), 
    SCULK(-1), 
    SCULK_CATALYST(-1, (Class<?>)SculkCatalyst.class), 
    SCULK_SENSOR(-1, (Class<?>)SculkSensor.class), 
    SCULK_SHRIEKER(-1, (Class<?>)SculkShrieker.class), 
    SCULK_VEIN(-1, (Class<?>)SculkVein.class), 
    SEA_LANTERN(-1), 
    SEA_PICKLE(-1, (Class<?>)SeaPickle.class), 
    SEAGRASS(-1), 
    SHORT_DRY_GRASS(-1), 
    SHORT_GRASS(-1), 
    SHROOMLIGHT(-1), 
    SHULKER_BOX(-1, (Class<?>)Directional.class), 
    SKELETON_SKULL(-1, (Class<?>)Skull.class), 
    SKELETON_WALL_SKULL(-1, (Class<?>)WallSkull.class), 
    SLIME_BLOCK(-1), 
    SMALL_AMETHYST_BUD(-1, (Class<?>)AmethystCluster.class), 
    SMALL_DRIPLEAF(-1, (Class<?>)SmallDripleaf.class), 
    SMITHING_TABLE(-1), 
    SMOKER(-1, (Class<?>)Furnace.class), 
    SMOOTH_BASALT(-1), 
    SMOOTH_QUARTZ(-1), 
    SMOOTH_QUARTZ_SLAB(-1, (Class<?>)Slab.class), 
    SMOOTH_QUARTZ_STAIRS(-1, (Class<?>)Stairs.class), 
    SMOOTH_RED_SANDSTONE(-1), 
    SMOOTH_RED_SANDSTONE_SLAB(-1, (Class<?>)Slab.class), 
    SMOOTH_RED_SANDSTONE_STAIRS(-1, (Class<?>)Stairs.class), 
    SMOOTH_SANDSTONE(-1), 
    SMOOTH_SANDSTONE_SLAB(-1, (Class<?>)Slab.class), 
    SMOOTH_SANDSTONE_STAIRS(-1, (Class<?>)Stairs.class), 
    SMOOTH_STONE(-1), 
    SMOOTH_STONE_SLAB(-1, (Class<?>)Slab.class), 
    SNIFFER_EGG(-1, (Class<?>)Hatchable.class), 
    SNOW(-1, (Class<?>)Snow.class), 
    SNOW_BLOCK(-1), 
    SOUL_CAMPFIRE(-1, (Class<?>)Campfire.class), 
    SOUL_FIRE(-1), 
    SOUL_LANTERN(-1, (Class<?>)Lantern.class), 
    SOUL_SAND(-1), 
    SOUL_SOIL(-1), 
    SOUL_TORCH(-1), 
    SOUL_WALL_TORCH(-1, (Class<?>)Directional.class), 
    SPAWNER(-1), 
    SPONGE(-1), 
    SPORE_BLOSSOM(-1), 
    SPRUCE_BUTTON(-1, (Class<?>)Switch.class), 
    SPRUCE_DOOR(-1, (Class<?>)Door.class), 
    SPRUCE_FENCE(-1, (Class<?>)Fence.class), 
    SPRUCE_FENCE_GATE(-1, (Class<?>)Gate.class), 
    SPRUCE_HANGING_SIGN(-1, (Class<?>)HangingSign.class), 
    SPRUCE_LEAVES(-1, (Class<?>)Leaves.class), 
    SPRUCE_LOG(-1, (Class<?>)Orientable.class), 
    SPRUCE_PLANKS(-1), 
    SPRUCE_PRESSURE_PLATE(-1, (Class<?>)Powerable.class), 
    SPRUCE_SAPLING(-1, (Class<?>)Sapling.class), 
    SPRUCE_SHELF(-1, (Class<?>)Shelf.class), 
    SPRUCE_SIGN(-1, (Class<?>)Sign.class), 
    SPRUCE_SLAB(-1, (Class<?>)Slab.class), 
    SPRUCE_STAIRS(-1, (Class<?>)Stairs.class), 
    SPRUCE_TRAPDOOR(-1, (Class<?>)TrapDoor.class), 
    SPRUCE_WALL_HANGING_SIGN(-1, (Class<?>)WallHangingSign.class), 
    SPRUCE_WALL_SIGN(-1, (Class<?>)WallSign.class), 
    SPRUCE_WOOD(-1, (Class<?>)Orientable.class), 
    STICKY_PISTON(-1, (Class<?>)Piston.class), 
    STONE(-1), 
    STONE_BRICK_SLAB(-1, (Class<?>)Slab.class), 
    STONE_BRICK_STAIRS(-1, (Class<?>)Stairs.class), 
    STONE_BRICK_WALL(-1, (Class<?>)Wall.class), 
    STONE_BRICKS(-1), 
    STONE_BUTTON(-1, (Class<?>)Switch.class), 
    STONE_PRESSURE_PLATE(-1, (Class<?>)Powerable.class), 
    STONE_SLAB(-1, (Class<?>)Slab.class), 
    STONE_STAIRS(-1, (Class<?>)Stairs.class), 
    STONECUTTER(-1, (Class<?>)Directional.class), 
    STRIPPED_ACACIA_LOG(-1, (Class<?>)Orientable.class), 
    STRIPPED_ACACIA_WOOD(-1, (Class<?>)Orientable.class), 
    STRIPPED_BAMBOO_BLOCK(-1, (Class<?>)Orientable.class), 
    STRIPPED_BIRCH_LOG(-1, (Class<?>)Orientable.class), 
    STRIPPED_BIRCH_WOOD(-1, (Class<?>)Orientable.class), 
    STRIPPED_CHERRY_LOG(-1, (Class<?>)Orientable.class), 
    STRIPPED_CHERRY_WOOD(-1, (Class<?>)Orientable.class), 
    STRIPPED_CRIMSON_HYPHAE(-1, (Class<?>)Orientable.class), 
    STRIPPED_CRIMSON_STEM(-1, (Class<?>)Orientable.class), 
    STRIPPED_DARK_OAK_LOG(-1, (Class<?>)Orientable.class), 
    STRIPPED_DARK_OAK_WOOD(-1, (Class<?>)Orientable.class), 
    STRIPPED_JUNGLE_LOG(-1, (Class<?>)Orientable.class), 
    STRIPPED_JUNGLE_WOOD(-1, (Class<?>)Orientable.class), 
    STRIPPED_MANGROVE_LOG(-1, (Class<?>)Orientable.class), 
    STRIPPED_MANGROVE_WOOD(-1, (Class<?>)Orientable.class), 
    STRIPPED_OAK_LOG(-1, (Class<?>)Orientable.class), 
    STRIPPED_OAK_WOOD(-1, (Class<?>)Orientable.class), 
    STRIPPED_PALE_OAK_LOG(-1, (Class<?>)Orientable.class), 
    STRIPPED_PALE_OAK_WOOD(-1, (Class<?>)Orientable.class), 
    STRIPPED_SPRUCE_LOG(-1, (Class<?>)Orientable.class), 
    STRIPPED_SPRUCE_WOOD(-1, (Class<?>)Orientable.class), 
    STRIPPED_WARPED_HYPHAE(-1, (Class<?>)Orientable.class), 
    STRIPPED_WARPED_STEM(-1, (Class<?>)Orientable.class), 
    STRUCTURE_BLOCK(-1, (Class<?>)StructureBlock.class), 
    STRUCTURE_VOID(-1), 
    SUGAR_CANE(-1, (Class<?>)Ageable.class), 
    SUNFLOWER(-1, (Class<?>)Bisected.class), 
    SUSPICIOUS_GRAVEL(-1, (Class<?>)Brushable.class), 
    SUSPICIOUS_SAND(-1, (Class<?>)Brushable.class), 
    SWEET_BERRY_BUSH(-1, (Class<?>)Ageable.class), 
    TALL_DRY_GRASS(-1), 
    TALL_GRASS(-1, (Class<?>)Bisected.class), 
    TALL_SEAGRASS(-1, (Class<?>)Bisected.class), 
    TARGET(-1, (Class<?>)AnaloguePowerable.class), 
    TERRACOTTA(-1), 
    TEST_BLOCK(-1, (Class<?>)TestBlock.class), 
    TEST_INSTANCE_BLOCK(-1), 
    TINTED_GLASS(-1), 
    TNT(-1, (Class<?>)TNT.class), 
    TORCH(-1), 
    TORCHFLOWER(-1), 
    TORCHFLOWER_CROP(-1, (Class<?>)Ageable.class), 
    TRAPPED_CHEST(-1, (Class<?>)Chest.class), 
    TRIAL_SPAWNER(-1, (Class<?>)TrialSpawner.class), 
    TRIPWIRE(-1, (Class<?>)Tripwire.class), 
    TRIPWIRE_HOOK(-1, (Class<?>)TripwireHook.class), 
    TUBE_CORAL(-1, (Class<?>)Waterlogged.class), 
    TUBE_CORAL_BLOCK(-1), 
    TUBE_CORAL_FAN(-1, (Class<?>)Waterlogged.class), 
    TUBE_CORAL_WALL_FAN(-1, (Class<?>)CoralWallFan.class), 
    TUFF(-1), 
    TUFF_BRICK_SLAB(-1, (Class<?>)Slab.class), 
    TUFF_BRICK_STAIRS(-1, (Class<?>)Stairs.class), 
    TUFF_BRICK_WALL(-1, (Class<?>)Wall.class), 
    TUFF_BRICKS(-1), 
    TUFF_SLAB(-1, (Class<?>)Slab.class), 
    TUFF_STAIRS(-1, (Class<?>)Stairs.class), 
    TUFF_WALL(-1, (Class<?>)Wall.class), 
    TURTLE_EGG(-1, (Class<?>)TurtleEgg.class), 
    TWISTING_VINES(-1, (Class<?>)Ageable.class), 
    TWISTING_VINES_PLANT(-1), 
    VAULT(-1, (Class<?>)Vault.class), 
    VERDANT_FROGLIGHT(-1, (Class<?>)Orientable.class), 
    VINE(-1, (Class<?>)MultipleFacing.class), 
    VOID_AIR(-1), 
    WALL_TORCH(-1, (Class<?>)Directional.class), 
    WARPED_BUTTON(-1, (Class<?>)Switch.class), 
    WARPED_DOOR(-1, (Class<?>)Door.class), 
    WARPED_FENCE(-1, (Class<?>)Fence.class), 
    WARPED_FENCE_GATE(-1, (Class<?>)Gate.class), 
    WARPED_FUNGUS(-1), 
    WARPED_HANGING_SIGN(-1, (Class<?>)HangingSign.class), 
    WARPED_HYPHAE(-1, (Class<?>)Orientable.class), 
    WARPED_NYLIUM(-1), 
    WARPED_PLANKS(-1), 
    WARPED_PRESSURE_PLATE(-1, (Class<?>)Powerable.class), 
    WARPED_ROOTS(-1), 
    WARPED_SHELF(-1, (Class<?>)Shelf.class), 
    WARPED_SIGN(-1, (Class<?>)Sign.class), 
    WARPED_SLAB(-1, (Class<?>)Slab.class), 
    WARPED_STAIRS(-1, (Class<?>)Stairs.class), 
    WARPED_STEM(-1, (Class<?>)Orientable.class), 
    WARPED_TRAPDOOR(-1, (Class<?>)TrapDoor.class), 
    WARPED_WALL_HANGING_SIGN(-1, (Class<?>)WallHangingSign.class), 
    WARPED_WALL_SIGN(-1, (Class<?>)WallSign.class), 
    WARPED_WART_BLOCK(-1), 
    WATER(-1, (Class<?>)Levelled.class), 
    WATER_CAULDRON(-1, (Class<?>)Levelled.class), 
    WAXED_CHISELED_COPPER(-1), 
    WAXED_COPPER_BARS(-1, (Class<?>)Fence.class), 
    WAXED_COPPER_BLOCK(-1), 
    WAXED_COPPER_BULB(-1, (Class<?>)CopperBulb.class), 
    WAXED_COPPER_CHAIN(-1, (Class<?>)Chain.class), 
    WAXED_COPPER_CHEST(-1, (Class<?>)Chest.class), 
    WAXED_COPPER_DOOR(-1, (Class<?>)Door.class), 
    WAXED_COPPER_GOLEM_STATUE(-1, (Class<?>)CopperGolemStatue.class), 
    WAXED_COPPER_GRATE(-1, (Class<?>)Waterlogged.class), 
    WAXED_COPPER_LANTERN(-1, (Class<?>)Lantern.class), 
    WAXED_COPPER_TRAPDOOR(-1, (Class<?>)TrapDoor.class), 
    WAXED_CUT_COPPER(-1), 
    WAXED_CUT_COPPER_SLAB(-1, (Class<?>)Slab.class), 
    WAXED_CUT_COPPER_STAIRS(-1, (Class<?>)Stairs.class), 
    WAXED_EXPOSED_CHISELED_COPPER(-1), 
    WAXED_EXPOSED_COPPER(-1), 
    WAXED_EXPOSED_COPPER_BARS(-1, (Class<?>)Fence.class), 
    WAXED_EXPOSED_COPPER_BULB(-1, (Class<?>)CopperBulb.class), 
    WAXED_EXPOSED_COPPER_CHAIN(-1, (Class<?>)Chain.class), 
    WAXED_EXPOSED_COPPER_CHEST(-1, (Class<?>)Chest.class), 
    WAXED_EXPOSED_COPPER_DOOR(-1, (Class<?>)Door.class), 
    WAXED_EXPOSED_COPPER_GOLEM_STATUE(-1, (Class<?>)CopperGolemStatue.class), 
    WAXED_EXPOSED_COPPER_GRATE(-1, (Class<?>)Waterlogged.class), 
    WAXED_EXPOSED_COPPER_LANTERN(-1, (Class<?>)Lantern.class), 
    WAXED_EXPOSED_COPPER_TRAPDOOR(-1, (Class<?>)TrapDoor.class), 
    WAXED_EXPOSED_CUT_COPPER(-1), 
    WAXED_EXPOSED_CUT_COPPER_SLAB(-1, (Class<?>)Slab.class), 
    WAXED_EXPOSED_CUT_COPPER_STAIRS(-1, (Class<?>)Stairs.class), 
    WAXED_EXPOSED_LIGHTNING_ROD(-1, (Class<?>)LightningRod.class), 
    WAXED_LIGHTNING_ROD(-1, (Class<?>)LightningRod.class), 
    WAXED_OXIDIZED_CHISELED_COPPER(-1), 
    WAXED_OXIDIZED_COPPER(-1), 
    WAXED_OXIDIZED_COPPER_BARS(-1, (Class<?>)Fence.class), 
    WAXED_OXIDIZED_COPPER_BULB(-1, (Class<?>)CopperBulb.class), 
    WAXED_OXIDIZED_COPPER_CHAIN(-1, (Class<?>)Chain.class), 
    WAXED_OXIDIZED_COPPER_CHEST(-1, (Class<?>)Chest.class), 
    WAXED_OXIDIZED_COPPER_DOOR(-1, (Class<?>)Door.class), 
    WAXED_OXIDIZED_COPPER_GOLEM_STATUE(-1, (Class<?>)CopperGolemStatue.class), 
    WAXED_OXIDIZED_COPPER_GRATE(-1, (Class<?>)Waterlogged.class), 
    WAXED_OXIDIZED_COPPER_LANTERN(-1, (Class<?>)Lantern.class), 
    WAXED_OXIDIZED_COPPER_TRAPDOOR(-1, (Class<?>)TrapDoor.class), 
    WAXED_OXIDIZED_CUT_COPPER(-1), 
    WAXED_OXIDIZED_CUT_COPPER_SLAB(-1, (Class<?>)Slab.class), 
    WAXED_OXIDIZED_CUT_COPPER_STAIRS(-1, (Class<?>)Stairs.class), 
    WAXED_OXIDIZED_LIGHTNING_ROD(-1, (Class<?>)LightningRod.class), 
    WAXED_WEATHERED_CHISELED_COPPER(-1), 
    WAXED_WEATHERED_COPPER(-1), 
    WAXED_WEATHERED_COPPER_BARS(-1, (Class<?>)Fence.class), 
    WAXED_WEATHERED_COPPER_BULB(-1, (Class<?>)CopperBulb.class), 
    WAXED_WEATHERED_COPPER_CHAIN(-1, (Class<?>)Chain.class), 
    WAXED_WEATHERED_COPPER_CHEST(-1, (Class<?>)Chest.class), 
    WAXED_WEATHERED_COPPER_DOOR(-1, (Class<?>)Door.class), 
    WAXED_WEATHERED_COPPER_GOLEM_STATUE(-1, (Class<?>)CopperGolemStatue.class), 
    WAXED_WEATHERED_COPPER_GRATE(-1, (Class<?>)Waterlogged.class), 
    WAXED_WEATHERED_COPPER_LANTERN(-1, (Class<?>)Lantern.class), 
    WAXED_WEATHERED_COPPER_TRAPDOOR(-1, (Class<?>)TrapDoor.class), 
    WAXED_WEATHERED_CUT_COPPER(-1), 
    WAXED_WEATHERED_CUT_COPPER_SLAB(-1, (Class<?>)Slab.class), 
    WAXED_WEATHERED_CUT_COPPER_STAIRS(-1, (Class<?>)Stairs.class), 
    WAXED_WEATHERED_LIGHTNING_ROD(-1, (Class<?>)LightningRod.class), 
    WEATHERED_CHISELED_COPPER(-1), 
    WEATHERED_COPPER(-1), 
    WEATHERED_COPPER_BARS(-1, (Class<?>)Fence.class), 
    WEATHERED_COPPER_BULB(-1, (Class<?>)CopperBulb.class), 
    WEATHERED_COPPER_CHAIN(-1, (Class<?>)Chain.class), 
    WEATHERED_COPPER_CHEST(-1, (Class<?>)Chest.class), 
    WEATHERED_COPPER_DOOR(-1, (Class<?>)Door.class), 
    WEATHERED_COPPER_GOLEM_STATUE(-1, (Class<?>)CopperGolemStatue.class), 
    WEATHERED_COPPER_GRATE(-1, (Class<?>)Waterlogged.class), 
    WEATHERED_COPPER_LANTERN(-1, (Class<?>)Lantern.class), 
    WEATHERED_COPPER_TRAPDOOR(-1, (Class<?>)TrapDoor.class), 
    WEATHERED_CUT_COPPER(-1), 
    WEATHERED_CUT_COPPER_SLAB(-1, (Class<?>)Slab.class), 
    WEATHERED_CUT_COPPER_STAIRS(-1, (Class<?>)Stairs.class), 
    WEATHERED_LIGHTNING_ROD(-1, (Class<?>)LightningRod.class), 
    WEEPING_VINES(-1, (Class<?>)Ageable.class), 
    WEEPING_VINES_PLANT(-1), 
    WET_SPONGE(-1), 
    WHEAT(-1, (Class<?>)Ageable.class), 
    WHITE_BANNER(-1, (Class<?>)Rotatable.class), 
    WHITE_BED(-1, (Class<?>)Bed.class), 
    WHITE_CANDLE(-1, (Class<?>)Candle.class), 
    WHITE_CANDLE_CAKE(-1, (Class<?>)Lightable.class), 
    WHITE_CARPET(-1), 
    WHITE_CONCRETE(-1), 
    WHITE_CONCRETE_POWDER(-1), 
    WHITE_GLAZED_TERRACOTTA(-1, (Class<?>)Directional.class), 
    WHITE_SHULKER_BOX(-1, (Class<?>)Directional.class), 
    WHITE_STAINED_GLASS(-1), 
    WHITE_STAINED_GLASS_PANE(-1, (Class<?>)GlassPane.class), 
    WHITE_TERRACOTTA(-1), 
    WHITE_TULIP(-1), 
    WHITE_WALL_BANNER(-1, (Class<?>)Directional.class), 
    WHITE_WOOL(-1), 
    WILDFLOWERS(-1, (Class<?>)FlowerBed.class), 
    WITHER_ROSE(-1), 
    WITHER_SKELETON_SKULL(-1, (Class<?>)Skull.class), 
    WITHER_SKELETON_WALL_SKULL(-1, (Class<?>)WallSkull.class), 
    YELLOW_BANNER(-1, (Class<?>)Rotatable.class), 
    YELLOW_BED(-1, (Class<?>)Bed.class), 
    YELLOW_CANDLE(-1, (Class<?>)Candle.class), 
    YELLOW_CANDLE_CAKE(-1, (Class<?>)Lightable.class), 
    YELLOW_CARPET(-1), 
    YELLOW_CONCRETE(-1), 
    YELLOW_CONCRETE_POWDER(-1), 
    YELLOW_GLAZED_TERRACOTTA(-1, (Class<?>)Directional.class), 
    YELLOW_SHULKER_BOX(-1, (Class<?>)Directional.class), 
    YELLOW_STAINED_GLASS(-1), 
    YELLOW_STAINED_GLASS_PANE(-1, (Class<?>)GlassPane.class), 
    YELLOW_TERRACOTTA(-1), 
    YELLOW_WALL_BANNER(-1, (Class<?>)Directional.class), 
    YELLOW_WOOL(-1), 
    ZOMBIE_HEAD(-1, (Class<?>)Skull.class), 
    ZOMBIE_WALL_HEAD(-1, (Class<?>)WallSkull.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_AIR(0), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_STONE(1), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_GRASS(2), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_DIRT(3), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_COBBLESTONE(4), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_WOOD(5, (Class<?>)Wood.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_SAPLING(6, (Class<?>)org.bukkit.material.Sapling.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_BEDROCK(7), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_WATER(8, (Class<?>)MaterialData.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_STATIONARY_WATER(9, (Class<?>)MaterialData.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_LAVA(10, (Class<?>)MaterialData.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_STATIONARY_LAVA(11, (Class<?>)MaterialData.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_SAND(12), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_GRAVEL(13), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_GOLD_ORE(14), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_IRON_ORE(15), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_COAL_ORE(16), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_LOG(17, (Class<?>)Tree.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_LEAVES(18, (Class<?>)org.bukkit.material.Leaves.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_SPONGE(19), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_GLASS(20), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_LAPIS_ORE(21), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_LAPIS_BLOCK(22), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_DISPENSER(23, (Class<?>)org.bukkit.material.Dispenser.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_SANDSTONE(24, (Class<?>)Sandstone.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_NOTE_BLOCK(25), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_BED_BLOCK(26, (Class<?>)org.bukkit.material.Bed.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_POWERED_RAIL(27, (Class<?>)PoweredRail.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_DETECTOR_RAIL(28, (Class<?>)DetectorRail.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_PISTON_STICKY_BASE(29, (Class<?>)PistonBaseMaterial.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_WEB(30), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_LONG_GRASS(31, (Class<?>)LongGrass.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_DEAD_BUSH(32), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_PISTON_BASE(33, (Class<?>)PistonBaseMaterial.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_PISTON_EXTENSION(34, (Class<?>)PistonExtensionMaterial.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_WOOL(35, (Class<?>)Wool.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_PISTON_MOVING_PIECE(36), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_YELLOW_FLOWER(37), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_RED_ROSE(38), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_BROWN_MUSHROOM(39), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_RED_MUSHROOM(40), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_GOLD_BLOCK(41), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_IRON_BLOCK(42), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_DOUBLE_STEP(43, (Class<?>)Step.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_STEP(44, (Class<?>)Step.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_BRICK(45), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_TNT(46), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_BOOKSHELF(47), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_MOSSY_COBBLESTONE(48), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_OBSIDIAN(49), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_TORCH(50, (Class<?>)Torch.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_FIRE(51), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_MOB_SPAWNER(52), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_WOOD_STAIRS(53, (Class<?>)org.bukkit.material.Stairs.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_CHEST(54, (Class<?>)org.bukkit.material.Chest.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_REDSTONE_WIRE(55, (Class<?>)org.bukkit.material.RedstoneWire.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_DIAMOND_ORE(56), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_DIAMOND_BLOCK(57), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_WORKBENCH(58), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_CROPS(59, (Class<?>)Crops.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_SOIL(60, (Class<?>)MaterialData.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_FURNACE(61, (Class<?>)org.bukkit.material.Furnace.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_BURNING_FURNACE(62, (Class<?>)org.bukkit.material.Furnace.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_SIGN_POST(63, (Class<?>)org.bukkit.material.Sign.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_WOODEN_DOOR(64, (Class<?>)org.bukkit.material.Door.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_LADDER(65, (Class<?>)org.bukkit.material.Ladder.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_RAILS(66, (Class<?>)Rails.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_COBBLESTONE_STAIRS(67, (Class<?>)org.bukkit.material.Stairs.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_WALL_SIGN(68, (Class<?>)org.bukkit.material.Sign.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_LEVER(69, (Class<?>)Lever.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_STONE_PLATE(70, (Class<?>)PressurePlate.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_IRON_DOOR_BLOCK(71, (Class<?>)org.bukkit.material.Door.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_WOOD_PLATE(72, (Class<?>)PressurePlate.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_REDSTONE_ORE(73), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_GLOWING_REDSTONE_ORE(74), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_REDSTONE_TORCH_OFF(75, (Class<?>)RedstoneTorch.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_REDSTONE_TORCH_ON(76, (Class<?>)RedstoneTorch.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_STONE_BUTTON(77, (Class<?>)Button.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_SNOW(78), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_ICE(79), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_SNOW_BLOCK(80), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_CACTUS(81, (Class<?>)MaterialData.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_CLAY(82), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_SUGAR_CANE_BLOCK(83, (Class<?>)MaterialData.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_JUKEBOX(84), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_FENCE(85), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_PUMPKIN(86, (Class<?>)Pumpkin.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_NETHERRACK(87), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_SOUL_SAND(88), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_GLOWSTONE(89), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_PORTAL(90), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_JACK_O_LANTERN(91, (Class<?>)Pumpkin.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_CAKE_BLOCK(92, (Class<?>)org.bukkit.material.Cake.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_DIODE_BLOCK_OFF(93, (Class<?>)Diode.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_DIODE_BLOCK_ON(94, (Class<?>)Diode.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_STAINED_GLASS(95), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_TRAP_DOOR(96, (Class<?>)org.bukkit.material.TrapDoor.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_MONSTER_EGGS(97, (Class<?>)MonsterEggs.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_SMOOTH_BRICK(98, (Class<?>)SmoothBrick.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_HUGE_MUSHROOM_1(99, (Class<?>)Mushroom.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_HUGE_MUSHROOM_2(100, (Class<?>)Mushroom.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_IRON_FENCE(101), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_THIN_GLASS(102), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_MELON_BLOCK(103), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_PUMPKIN_STEM(104, (Class<?>)MaterialData.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_MELON_STEM(105, (Class<?>)MaterialData.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_VINE(106, (Class<?>)Vine.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_FENCE_GATE(107, (Class<?>)org.bukkit.material.Gate.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_BRICK_STAIRS(108, (Class<?>)org.bukkit.material.Stairs.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_SMOOTH_STAIRS(109, (Class<?>)org.bukkit.material.Stairs.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_MYCEL(110), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_WATER_LILY(111), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_NETHER_BRICK(112), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_NETHER_FENCE(113), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_NETHER_BRICK_STAIRS(114, (Class<?>)org.bukkit.material.Stairs.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_NETHER_WARTS(115, (Class<?>)NetherWarts.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_ENCHANTMENT_TABLE(116), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_BREWING_STAND(117, (Class<?>)MaterialData.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_CAULDRON(118, (Class<?>)Cauldron.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_ENDER_PORTAL(119), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_ENDER_PORTAL_FRAME(120), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_ENDER_STONE(121), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_DRAGON_EGG(122), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_REDSTONE_LAMP_OFF(123), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_REDSTONE_LAMP_ON(124), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_WOOD_DOUBLE_STEP(125, (Class<?>)Wood.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_WOOD_STEP(126, (Class<?>)WoodenStep.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_COCOA(127, (Class<?>)CocoaPlant.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_SANDSTONE_STAIRS(128, (Class<?>)org.bukkit.material.Stairs.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_EMERALD_ORE(129), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_ENDER_CHEST(130, (Class<?>)org.bukkit.material.EnderChest.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_TRIPWIRE_HOOK(131, (Class<?>)org.bukkit.material.TripwireHook.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_TRIPWIRE(132, (Class<?>)org.bukkit.material.Tripwire.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_EMERALD_BLOCK(133), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_SPRUCE_WOOD_STAIRS(134, (Class<?>)org.bukkit.material.Stairs.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_BIRCH_WOOD_STAIRS(135, (Class<?>)org.bukkit.material.Stairs.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_JUNGLE_WOOD_STAIRS(136, (Class<?>)org.bukkit.material.Stairs.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_COMMAND(137, (Class<?>)Command.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_BEACON(138), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_COBBLE_WALL(139), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_FLOWER_POT(140, (Class<?>)FlowerPot.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_CARROT(141, (Class<?>)Crops.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_POTATO(142, (Class<?>)Crops.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_WOOD_BUTTON(143, (Class<?>)Button.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_SKULL(144, (Class<?>)org.bukkit.material.Skull.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_ANVIL(145), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_TRAPPED_CHEST(146, (Class<?>)org.bukkit.material.Chest.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_GOLD_PLATE(147), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_IRON_PLATE(148), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_REDSTONE_COMPARATOR_OFF(149, (Class<?>)org.bukkit.material.Comparator.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_REDSTONE_COMPARATOR_ON(150, (Class<?>)org.bukkit.material.Comparator.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_DAYLIGHT_DETECTOR(151), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_REDSTONE_BLOCK(152), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_QUARTZ_ORE(153), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_HOPPER(154, (Class<?>)org.bukkit.material.Hopper.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_QUARTZ_BLOCK(155), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_QUARTZ_STAIRS(156, (Class<?>)org.bukkit.material.Stairs.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_ACTIVATOR_RAIL(157, (Class<?>)PoweredRail.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_DROPPER(158, (Class<?>)org.bukkit.material.Dispenser.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_STAINED_CLAY(159), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_STAINED_GLASS_PANE(160), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_LEAVES_2(161, (Class<?>)org.bukkit.material.Leaves.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_LOG_2(162, (Class<?>)Tree.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_ACACIA_STAIRS(163, (Class<?>)org.bukkit.material.Stairs.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_DARK_OAK_STAIRS(164, (Class<?>)org.bukkit.material.Stairs.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_SLIME_BLOCK(165), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_BARRIER(166), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_IRON_TRAPDOOR(167, (Class<?>)org.bukkit.material.TrapDoor.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_PRISMARINE(168), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_SEA_LANTERN(169), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_HAY_BLOCK(170), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_CARPET(171), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_HARD_CLAY(172), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_COAL_BLOCK(173), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_PACKED_ICE(174), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_DOUBLE_PLANT(175), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_STANDING_BANNER(176, (Class<?>)Banner.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_WALL_BANNER(177, (Class<?>)Banner.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_DAYLIGHT_DETECTOR_INVERTED(178), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_RED_SANDSTONE(179), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_RED_SANDSTONE_STAIRS(180, (Class<?>)org.bukkit.material.Stairs.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_DOUBLE_STONE_SLAB2(181), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_STONE_SLAB2(182), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_SPRUCE_FENCE_GATE(183, (Class<?>)org.bukkit.material.Gate.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_BIRCH_FENCE_GATE(184, (Class<?>)org.bukkit.material.Gate.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_JUNGLE_FENCE_GATE(185, (Class<?>)org.bukkit.material.Gate.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_DARK_OAK_FENCE_GATE(186, (Class<?>)org.bukkit.material.Gate.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_ACACIA_FENCE_GATE(187, (Class<?>)org.bukkit.material.Gate.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_SPRUCE_FENCE(188), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_BIRCH_FENCE(189), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_JUNGLE_FENCE(190), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_DARK_OAK_FENCE(191), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_ACACIA_FENCE(192), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_SPRUCE_DOOR(193, (Class<?>)org.bukkit.material.Door.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_BIRCH_DOOR(194, (Class<?>)org.bukkit.material.Door.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_JUNGLE_DOOR(195, (Class<?>)org.bukkit.material.Door.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_ACACIA_DOOR(196, (Class<?>)org.bukkit.material.Door.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_DARK_OAK_DOOR(197, (Class<?>)org.bukkit.material.Door.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_END_ROD(198), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_CHORUS_PLANT(199), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_CHORUS_FLOWER(200), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_PURPUR_BLOCK(201), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_PURPUR_PILLAR(202), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_PURPUR_STAIRS(203, (Class<?>)org.bukkit.material.Stairs.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_PURPUR_DOUBLE_SLAB(204), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_PURPUR_SLAB(205), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_END_BRICKS(206), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_BEETROOT_BLOCK(207, (Class<?>)Crops.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_GRASS_PATH(208), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_END_GATEWAY(209), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_COMMAND_REPEATING(210, (Class<?>)Command.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_COMMAND_CHAIN(211, (Class<?>)Command.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_FROSTED_ICE(212), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_MAGMA(213), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_NETHER_WART_BLOCK(214), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_RED_NETHER_BRICK(215), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_BONE_BLOCK(216), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_STRUCTURE_VOID(217), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_OBSERVER(218, (Class<?>)org.bukkit.material.Observer.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_WHITE_SHULKER_BOX(219), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_ORANGE_SHULKER_BOX(220), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_MAGENTA_SHULKER_BOX(221), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_LIGHT_BLUE_SHULKER_BOX(222), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_YELLOW_SHULKER_BOX(223), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_LIME_SHULKER_BOX(224), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_PINK_SHULKER_BOX(225), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_GRAY_SHULKER_BOX(226), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_SILVER_SHULKER_BOX(227), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_CYAN_SHULKER_BOX(228), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_PURPLE_SHULKER_BOX(229), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_BLUE_SHULKER_BOX(230), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_BROWN_SHULKER_BOX(231), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_GREEN_SHULKER_BOX(232), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_RED_SHULKER_BOX(233), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_BLACK_SHULKER_BOX(234), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_WHITE_GLAZED_TERRACOTTA(235), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_ORANGE_GLAZED_TERRACOTTA(236), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_MAGENTA_GLAZED_TERRACOTTA(237), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_LIGHT_BLUE_GLAZED_TERRACOTTA(238), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_YELLOW_GLAZED_TERRACOTTA(239), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_LIME_GLAZED_TERRACOTTA(240), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_PINK_GLAZED_TERRACOTTA(241), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_GRAY_GLAZED_TERRACOTTA(242), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_SILVER_GLAZED_TERRACOTTA(243), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_CYAN_GLAZED_TERRACOTTA(244), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_PURPLE_GLAZED_TERRACOTTA(245), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_BLUE_GLAZED_TERRACOTTA(246), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_BROWN_GLAZED_TERRACOTTA(247), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_GREEN_GLAZED_TERRACOTTA(248), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_RED_GLAZED_TERRACOTTA(249), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_BLACK_GLAZED_TERRACOTTA(250), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_CONCRETE(251), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_CONCRETE_POWDER(252), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_STRUCTURE_BLOCK(255), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_IRON_SPADE(256), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_IRON_PICKAXE(257), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_IRON_AXE(258), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_FLINT_AND_STEEL(259), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_APPLE(260), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_BOW(261), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_ARROW(262), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_COAL(263, (Class<?>)Coal.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_DIAMOND(264), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_IRON_INGOT(265), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_GOLD_INGOT(266), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_IRON_SWORD(267), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_WOOD_SWORD(268), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_WOOD_SPADE(269), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_WOOD_PICKAXE(270), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_WOOD_AXE(271), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_STONE_SWORD(272), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_STONE_SPADE(273), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_STONE_PICKAXE(274), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_STONE_AXE(275), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_DIAMOND_SWORD(276), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_DIAMOND_SPADE(277), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_DIAMOND_PICKAXE(278), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_DIAMOND_AXE(279), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_STICK(280), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_BOWL(281), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_MUSHROOM_SOUP(282), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_GOLD_SWORD(283), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_GOLD_SPADE(284), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_GOLD_PICKAXE(285), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_GOLD_AXE(286), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_STRING(287), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_FEATHER(288), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_SULPHUR(289), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_WOOD_HOE(290), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_STONE_HOE(291), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_IRON_HOE(292), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_DIAMOND_HOE(293), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_GOLD_HOE(294), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_SEEDS(295), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_WHEAT(296), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_BREAD(297), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_LEATHER_HELMET(298), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_LEATHER_CHESTPLATE(299), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_LEATHER_LEGGINGS(300), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_LEATHER_BOOTS(301), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_CHAINMAIL_HELMET(302), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_CHAINMAIL_CHESTPLATE(303), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_CHAINMAIL_LEGGINGS(304), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_CHAINMAIL_BOOTS(305), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_IRON_HELMET(306), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_IRON_CHESTPLATE(307), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_IRON_LEGGINGS(308), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_IRON_BOOTS(309), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_DIAMOND_HELMET(310), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_DIAMOND_CHESTPLATE(311), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_DIAMOND_LEGGINGS(312), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_DIAMOND_BOOTS(313), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_GOLD_HELMET(314), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_GOLD_CHESTPLATE(315), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_GOLD_LEGGINGS(316), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_GOLD_BOOTS(317), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_FLINT(318), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_PORK(319), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_GRILLED_PORK(320), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_PAINTING(321), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_GOLDEN_APPLE(322), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_SIGN(323), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_WOOD_DOOR(324), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_BUCKET(325), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_WATER_BUCKET(326), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_LAVA_BUCKET(327), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_MINECART(328), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_SADDLE(329), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_IRON_DOOR(330), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_REDSTONE(331), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_SNOW_BALL(332), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_BOAT(333), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_LEATHER(334), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_MILK_BUCKET(335), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_CLAY_BRICK(336), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_CLAY_BALL(337), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_SUGAR_CANE(338), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_PAPER(339), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_BOOK(340), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_SLIME_BALL(341), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_STORAGE_MINECART(342), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_POWERED_MINECART(343), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_EGG(344), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_COMPASS(345), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_FISHING_ROD(346), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_WATCH(347), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_GLOWSTONE_DUST(348), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_RAW_FISH(349), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_COOKED_FISH(350), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_INK_SACK(351, (Class<?>)Dye.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_BONE(352), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_SUGAR(353), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_CAKE(354), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_BED(355), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_DIODE(356), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_COOKIE(357), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_MAP(358, (Class<?>)MaterialData.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_SHEARS(359), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_MELON(360), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_PUMPKIN_SEEDS(361), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_MELON_SEEDS(362), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_RAW_BEEF(363), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_COOKED_BEEF(364), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_RAW_CHICKEN(365), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_COOKED_CHICKEN(366), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_ROTTEN_FLESH(367), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_ENDER_PEARL(368), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_BLAZE_ROD(369), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_GHAST_TEAR(370), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_GOLD_NUGGET(371), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_NETHER_STALK(372), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_POTION(373, (Class<?>)MaterialData.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_GLASS_BOTTLE(374), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_SPIDER_EYE(375), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_FERMENTED_SPIDER_EYE(376), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_BLAZE_POWDER(377), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_MAGMA_CREAM(378), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_BREWING_STAND_ITEM(379), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_CAULDRON_ITEM(380), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_EYE_OF_ENDER(381), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_SPECKLED_MELON(382), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_MONSTER_EGG(383, (Class<?>)SpawnEgg.class), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_EXP_BOTTLE(384), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_FIREBALL(385), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_BOOK_AND_QUILL(386), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_WRITTEN_BOOK(387), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_EMERALD(388), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_ITEM_FRAME(389), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_FLOWER_POT_ITEM(390), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_CARROT_ITEM(391), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_POTATO_ITEM(392), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_BAKED_POTATO(393), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_POISONOUS_POTATO(394), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_EMPTY_MAP(395), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_GOLDEN_CARROT(396), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_SKULL_ITEM(397), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_CARROT_STICK(398), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_NETHER_STAR(399), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_PUMPKIN_PIE(400), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_FIREWORK(401), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_FIREWORK_CHARGE(402), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_ENCHANTED_BOOK(403), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_REDSTONE_COMPARATOR(404), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_NETHER_BRICK_ITEM(405), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_QUARTZ(406), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_EXPLOSIVE_MINECART(407), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_HOPPER_MINECART(408), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_PRISMARINE_SHARD(409), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_PRISMARINE_CRYSTALS(410), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_RABBIT(411), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_COOKED_RABBIT(412), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_RABBIT_STEW(413), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_RABBIT_FOOT(414), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_RABBIT_HIDE(415), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_ARMOR_STAND(416), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_IRON_BARDING(417), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_GOLD_BARDING(418), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_DIAMOND_BARDING(419), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_LEASH(420), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_NAME_TAG(421), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_COMMAND_MINECART(422), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_MUTTON(423), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_COOKED_MUTTON(424), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_BANNER(425), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_END_CRYSTAL(426), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_SPRUCE_DOOR_ITEM(427), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_BIRCH_DOOR_ITEM(428), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_JUNGLE_DOOR_ITEM(429), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_ACACIA_DOOR_ITEM(430), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_DARK_OAK_DOOR_ITEM(431), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_CHORUS_FRUIT(432), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_CHORUS_FRUIT_POPPED(433), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_BEETROOT(434), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_BEETROOT_SEEDS(435), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_BEETROOT_SOUP(436), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_DRAGONS_BREATH(437), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_SPLASH_POTION(438), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_SPECTRAL_ARROW(439), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_TIPPED_ARROW(440), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_LINGERING_POTION(441), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_SHIELD(442), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_ELYTRA(443), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_BOAT_SPRUCE(444), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_BOAT_BIRCH(445), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_BOAT_JUNGLE(446), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_BOAT_ACACIA(447), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_BOAT_DARK_OAK(448), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_TOTEM(449), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_SHULKER_SHELL(450), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_IRON_NUGGET(452), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_KNOWLEDGE_BOOK(453), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_GOLD_RECORD(2256), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_GREEN_RECORD(2257), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_RECORD_3(2258), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_RECORD_4(2259), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_RECORD_5(2260), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_RECORD_6(2261), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_RECORD_7(2262), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_RECORD_8(2263), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_RECORD_9(2264), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_RECORD_10(2265), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_RECORD_11(2266), 
    @Deprecated(since = "1.13", forRemoval = true)
    LEGACY_RECORD_12(2267);
    
    @Deprecated(since = "1.13", forRemoval = true)
    public static final String LEGACY_PREFIX = "LEGACY_";
    private final int id;
    private final Constructor<? extends MaterialData> ctor;
    private static final Map<String, Material> BY_NAME;
    public final Class<?> data;
    private final boolean legacy;
    private final NamespacedKey key;
    private final Supplier<ItemType> itemType;
    private final Supplier<BlockType> blockType;
    
    private Material(final int id) {
        this(id, MaterialData.class);
    }
    
    private Material(final int id, final Class<?> data) {
        this.id = id;
        this.data = data;
        this.legacy = this.name().startsWith("LEGACY_");
        this.key = NamespacedKey.minecraft(this.name().toLowerCase(Locale.ROOT));
        try {
            if (MaterialData.class.isAssignableFrom(data)) {
                this.ctor = (Constructor<? extends MaterialData>)data.getConstructor(Material.class, Byte.TYPE);
            }
            else {
                this.ctor = null;
            }
        }
        catch (final NoSuchMethodException ex) {
            throw new AssertionError((Object)ex);
        }
        catch (final SecurityException ex2) {
            throw new AssertionError((Object)ex2);
        }
        this.itemType = Suppliers.memoize(() -> {
            Material material = this;
            if (this.isLegacy()) {
                material = Bukkit.getUnsafe().fromLegacy(new MaterialData(this), true);
            }
            return (ItemType)Registry.ITEM.get(material.key);
        });
        this.blockType = Suppliers.memoize(() -> {
            Material material2 = this;
            if (this.isLegacy()) {
                material2 = Bukkit.getUnsafe().fromLegacy(new MaterialData(this), false);
            }
            return (BlockType)Registry.BLOCK.get(material2.key);
        });
    }
    
    @NotNull
    @Override
    public String translationKey() {
        if (this.isItem()) {
            return Objects.requireNonNull(this.asItemType()).translationKey();
        }
        return Objects.requireNonNull(this.asBlockType()).translationKey();
    }
    
    @Deprecated(forRemoval = true, since = "1.20.5")
    @NotNull
    public ItemRarity getItemRarity() {
        return new ItemStack(this).getRarity();
    }
    
    @Deprecated(forRemoval = true, since = "1.20.5")
    @NotNull
    public Multimap<Attribute, AttributeModifier> getItemAttributes(@NotNull final EquipmentSlot equipmentSlot) {
        return this.getDefaultAttributeModifiers(equipmentSlot);
    }
    
    public boolean isCollidable() {
        if (this.isBlock()) {
            return this.asBlockType().hasCollision();
        }
        throw new IllegalArgumentException(String.valueOf(this) + " isn't a block type");
    }
    
    @ApiStatus.Internal
    public int getId() {
        Preconditions.checkArgument(this.legacy, (Object)"Cannot get ID of Modern Material");
        return this.id;
    }
    
    public boolean isLegacy() {
        return this.legacy;
    }
    
    @NotNull
    @Override
    public NamespacedKey getKey() {
        Preconditions.checkArgument(!this.legacy, (Object)"Cannot get key of Legacy Material");
        return this.key;
    }
    
    public int getMaxStackSize() {
        if (this == Material.LEGACY_AIR) {
            return 0;
        }
        final ItemType type = this.asItemType();
        return (type == null) ? 64 : type.getMaxStackSize();
    }
    
    public short getMaxDurability() {
        final ItemType type = this.asItemType();
        return (short)((type == null) ? 0 : type.getMaxDurability());
    }
    
    @NotNull
    public BlockData createBlockData() {
        return Bukkit.createBlockData(this);
    }
    
    @NotNull
    public BlockData createBlockData(@Nullable final Consumer<? super BlockData> consumer) {
        return Bukkit.createBlockData(this, consumer);
    }
    
    @NotNull
    public BlockData createBlockData(@Nullable final String data) throws IllegalArgumentException {
        return Bukkit.createBlockData(this, data);
    }
    
    @Deprecated
    @NotNull
    public Class<? extends MaterialData> getData() {
        Preconditions.checkArgument(this.legacy, (Object)"Cannot get data class of Modern Material");
        return this.ctor.getDeclaringClass();
    }
    
    @Deprecated(since = "1.6.2")
    @NotNull
    public MaterialData getNewData(final byte raw) {
        Preconditions.checkArgument(this.legacy, (Object)"Cannot get new data of Modern Material");
        try {
            return (MaterialData)this.ctor.newInstance(this, raw);
        }
        catch (final InstantiationException ex) {
            final Throwable t = ex.getCause();
            if (t instanceof final RuntimeException ex2) {
                throw ex2;
            }
            if (t instanceof final Error error) {
                throw error;
            }
            throw new AssertionError((Object)t);
        }
        catch (final Throwable t2) {
            throw new AssertionError((Object)t2);
        }
    }
    
    public boolean isBlock() {
        return this.asBlockType() != null;
    }
    
    public boolean isEdible() {
        final ItemType type = this.asItemType();
        return type != null && type.isEdible();
    }
    
    @Nullable
    public static Material getMaterial(@NotNull final String name) {
        return getMaterial(name, false);
    }
    
    @Nullable
    public static Material getMaterial(@NotNull String name, final boolean legacyName) {
        if (legacyName) {
            if (!name.startsWith("LEGACY_")) {
                name = "LEGACY_" + name;
            }
            final Material match = Material.BY_NAME.get(name);
            return Bukkit.getUnsafe().fromLegacy(match);
        }
        return Material.BY_NAME.get(name);
    }
    
    @Nullable
    public static Material matchMaterial(@NotNull final String name) {
        return matchMaterial(name, false);
    }
    
    @Nullable
    public static Material matchMaterial(@NotNull final String name, final boolean legacyName) {
        Preconditions.checkArgument(name != null, (Object)"Name cannot be null");
        String filtered = name;
        if (filtered.startsWith("minecraft:")) {
            filtered = filtered.substring("minecraft:".length());
        }
        char[] chars = filtered.toCharArray();
        boolean wasChanged = false;
        int newLength;
        final int oldLength = newLength = chars.length;
        for (int i = 0; i < oldLength; ++i) {
            if (!StringUtil.isLetterOrDigit(chars[i])) {
                if (StringUtil.isLowerCase(chars[i])) {
                    chars[i] = StringUtil.toUpperCase(chars[i]);
                    wasChanged = true;
                }
                else if (StringUtil.isWhitespace(chars[i])) {
                    chars[i] = '_';
                    wasChanged = true;
                }
                else {
                    chars[i] = '\0';
                    --newLength;
                    wasChanged = true;
                }
            }
        }
        if (wasChanged) {
            if (newLength != oldLength) {
                final char[] newChars = new char[newLength];
                int index = 0;
                for (int j = 0; j < oldLength; ++j) {
                    if (chars[j] != '\0') {
                        newChars[index] = chars[j];
                        ++index;
                    }
                }
                chars = newChars;
            }
            filtered = new String(chars);
        }
        return getMaterial(filtered, legacyName);
    }
    
    public boolean isRecord() {
        final ItemType type = this.asItemType();
        return type != null && type.isRecord();
    }
    
    public boolean isSolid() {
        final BlockType type = this.asBlockType();
        return type != null && type.isSolid();
    }
    
    public boolean isAir() {
        final BlockType type = this.asBlockType();
        return type != null && type.isAir();
    }
    
    @Deprecated(since = "1.21.5")
    public boolean isEmpty() {
        return this.isAir();
    }
    
    @Deprecated(since = "1.13", forRemoval = true)
    public boolean isTransparent() {
        if (!this.isBlock()) {
            return false;
        }
        switch (this.ordinal()) {
            case 2:
            case 493:
            case 502:
            case 511:
            case 512:
            case 521:
            case 522:
            case 525:
            case 547:
            case 553:
            case 557:
            case 566:
            case 579:
            case 598:
            case 603:
            case 625:
            case 629:
            case 652:
            case 656:
            case 692:
            case 693:
            case 708:
            case 710:
            case 735:
            case 736:
            case 768:
            case 779:
            case 780:
            case 789:
            case 810:
            case 841:
            case 852:
            case 853:
            case 861:
            case 862:
            case 864:
            case 887:
            case 888:
            case 895:
            case 918:
            case 932:
            case 971:
            case 980:
            case 991:
            case 996:
            case 1001:
            case 1007:
            case 1021:
            case 1033:
            case 1035:
            case 1040:
            case 1056:
            case 1088:
            case 1114:
            case 1117:
            case 1122:
            case 1131:
            case 1148:
            case 1156:
            case 1159:
            case 1199:
            case 1207:
            case 1216:
            case 1223:
            case 1224:
            case 1255:
            case 1256:
            case 1257:
            case 1258:
            case 1259:
            case 1260:
            case 1262:
            case 1263:
            case 1264:
            case 1265:
            case 1271:
            case 1272:
            case 1273:
            case 1274:
            case 1275:
            case 1276:
            case 1279:
            case 1281:
            case 1282:
            case 1284:
            case 1285:
            case 1286:
            case 1287:
            case 1288:
            case 1292:
            case 1296:
            case 1305:
            case 1310:
            case 1329:
            case 1337:
            case 1341:
            case 1356:
            case 1362:
            case 1363:
            case 1364:
            case 1366:
            case 1376:
            case 1392:
            case 1395:
            case 1396:
            case 1415:
            case 1427:
            case 1436:
            case 1451:
            case 1480:
            case 1481:
            case 1482:
            case 1487:
            case 1495:
            case 1500:
            case 1501:
            case 1519:
            case 1520:
            case 1521:
            case 1622:
            case 1627:
            case 1635:
            case 1640:
            case 1641:
            case 1646:
            case 1656:
            case 1657:
            case 1658:
            case 1664:
            case 1685:
            case 1686:
            case 1689:
            case 1690:
            case 1695:
            case 1696:
            case 1697:
            case 1698:
            case 1708:
            case 1709:
            case 1713:
            case 1717:
            case 1723:
            case 1724:
            case 1727:
            case 1733:
            case 1734:
            case 1735:
            case 1736:
            case 1741:
            case 1748:
            case 1751:
            case 1752:
            case 1762:
            case 1763:
            case 1764:
            case 1769:
            case 1773:
            case 1777:
            case 1785:
            case 1789:
            case 1790:
            case 1798:
            case 1799:
            case 1800:
            case 1801:
            case 1802:
            case 1807:
            case 1808:
            case 1815:
            case 1824:
            case 1829:
            case 1833:
            case 1856:
            case 1857:
            case 1858:
            case 1865:
            case 1867:
            case 1875: {
                return true;
            }
            default: {
                return false;
            }
        }
    }
    
    public boolean isFlammable() {
        final BlockType type = this.asBlockType();
        return type != null && type.isFlammable();
    }
    
    public boolean isBurnable() {
        final BlockType type = this.asBlockType();
        return type != null && type.isBurnable();
    }
    
    public boolean isFuel() {
        final ItemType type = this.asItemType();
        return type != null && type.isFuel();
    }
    
    public boolean isOccluding() {
        final BlockType type = this.asBlockType();
        return type != null && type.isOccluding();
    }
    
    public boolean hasGravity() {
        final BlockType type = this.asBlockType();
        return type != null && type.hasGravity();
    }
    
    public boolean isItem() {
        return this.asItemType() != null;
    }
    
    @Deprecated
    public boolean isInteractable() {
        final BlockType type = this.asBlockType();
        return type != null && type.isInteractable();
    }
    
    public float getHardness() {
        final BlockType type = this.asBlockType();
        Preconditions.checkArgument(type != null, (Object)"The Material is not a block!");
        return type.getHardness();
    }
    
    public float getBlastResistance() {
        final BlockType type = this.asBlockType();
        Preconditions.checkArgument(type != null, (Object)"The Material is not a block!");
        return type.getBlastResistance();
    }
    
    public float getSlipperiness() {
        final BlockType type = this.asBlockType();
        Preconditions.checkArgument(type != null, (Object)"The Material is not a block!");
        return type.getSlipperiness();
    }
    
    @Nullable
    public Material getCraftingRemainingItem() {
        final ItemType type = this.asItemType();
        Preconditions.checkArgument(type != null, (Object)"The Material is not an item!");
        return (type.getCraftingRemainingItem() == null) ? null : type.getCraftingRemainingItem().asMaterial();
    }
    
    @NotNull
    public EquipmentSlot getEquipmentSlot() {
        final ItemType type = this.asItemType();
        Preconditions.checkArgument(type != null, (Object)"The Material is not an item!");
        final Equippable equippable = type.getDefaultData(DataComponentTypes.EQUIPPABLE);
        return (equippable == null) ? EquipmentSlot.HAND : equippable.slot();
    }
    
    @NotNull
    public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers() {
        final ItemType type = this.asItemType();
        Preconditions.checkArgument(type != null, (Object)"The Material is not an item!");
        return type.getDefaultAttributeModifiers();
    }
    
    @NotNull
    public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(@NotNull final EquipmentSlot slot) {
        final ItemType type = this.asItemType();
        Preconditions.checkArgument(type != null, (Object)"The Material is not an item!");
        return type.getDefaultAttributeModifiers(slot);
    }
    
    @Nullable
    public CreativeCategory getCreativeCategory() {
        final ItemType type = this.asItemType();
        return (type == null) ? null : type.getCreativeCategory();
    }
    
    @Deprecated(forRemoval = true)
    @NotNull
    @Override
    public String getTranslationKey() {
        if (this.isItem()) {
            return this.asItemType().getTranslationKey();
        }
        return this.asBlockType().getTranslationKey();
    }
    
    @Nullable
    public String getBlockTranslationKey() {
        final BlockType type = this.asBlockType();
        return (type == null) ? null : type.getTranslationKey();
    }
    
    @Nullable
    public String getItemTranslationKey() {
        final ItemType type = this.asItemType();
        return (type == null) ? null : type.getTranslationKey();
    }
    
    public boolean isCompostable() {
        return this.isItem() && this.asItemType().isCompostable();
    }
    
    public float getCompostChance() {
        final ItemType type = this.asItemType();
        Preconditions.checkArgument(type != null, (Object)"The Material is not an item!");
        return type.getCompostChance();
    }
    
    @Nullable
    @Contract(pure = true)
    public ItemType asItemType() {
        return this.itemType.get();
    }
    
    @Nullable
    @Contract(pure = true)
    public BlockType asBlockType() {
        return this.blockType.get();
    }
    
    @Nullable
    public <T> T getDefaultData(final DataComponentType.Valued<T> type) {
        Preconditions.checkArgument(this.asItemType() != null);
        return this.asItemType().getDefaultData(type);
    }
    
    public boolean hasDefaultData(final DataComponentType type) {
        Preconditions.checkArgument(this.asItemType() != null);
        return this.asItemType().hasDefaultData(type);
    }
    
    public Set<DataComponentType> getDefaultDataTypes() {
        Preconditions.checkArgument(this.asItemType() != null);
        return this.asItemType().getDefaultDataTypes();
    }
    
    static {
        BY_NAME = Maps.newHashMap();
        for (final Material material : values()) {
            Material.BY_NAME.put(material.name(), material);
        }
    }
}
