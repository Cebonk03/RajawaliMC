// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper;

import io.papermc.paper.tag.BaseTag;
import java.util.Objects;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.NamespacedKey;

public class MaterialTags
{
    @Deprecated(since = "1.21.8")
    public static final MaterialSetTag ARROWS;
    @Deprecated(since = "1.21.8")
    public static final MaterialSetTag BEDS;
    public static final MaterialSetTag BUCKETS;
    @Deprecated(since = "1.21.8")
    public static final MaterialSetTag COALS;
    public static final MaterialSetTag COBBLESTONE_WALLS;
    public static final MaterialSetTag COBBLESTONES;
    public static final MaterialSetTag CONCRETES;
    @Deprecated(since = "1.21.8")
    public static final MaterialSetTag CONCRETE_POWDER;
    public static final MaterialSetTag COOKED_FISH;
    @Deprecated(since = "1.21.8")
    public static final MaterialSetTag DOORS;
    public static final MaterialSetTag DYES;
    @Deprecated(since = "1.21.8")
    public static final MaterialSetTag FENCE_GATES;
    @Deprecated(since = "1.21.8")
    public static final MaterialSetTag FENCES;
    public static final MaterialSetTag FISH_BUCKETS;
    public static final MaterialSetTag GLASS;
    public static final MaterialSetTag GLASS_PANES;
    public static final MaterialSetTag GLAZED_TERRACOTTA;
    public static final MaterialSetTag STAINED_TERRACOTTA;
    public static final MaterialSetTag TERRACOTTA;
    public static final MaterialSetTag GOLDEN_APPLES;
    public static final MaterialSetTag HORSE_ARMORS;
    public static final MaterialSetTag INFESTED_BLOCKS;
    public static final MaterialSetTag MUSHROOM_BLOCKS;
    public static final MaterialSetTag MUSHROOMS;
    public static final MaterialSetTag MUSIC_DISCS;
    public static final MaterialSetTag ORES;
    public static final MaterialSetTag PISTONS;
    public static final MaterialSetTag POTATOES;
    @Deprecated(since = "1.21.8")
    public static final MaterialSetTag PRESSURE_PLATES;
    public static final MaterialSetTag PRISMARINE;
    public static final MaterialSetTag PRISMARINE_SLABS;
    public static final MaterialSetTag PRISMARINE_STAIRS;
    public static final MaterialSetTag PUMPKINS;
    public static final MaterialSetTag QUARTZ_BLOCKS;
    public static final MaterialSetTag RAW_FISH;
    public static final MaterialSetTag RED_SANDSTONES;
    public static final MaterialSetTag SANDSTONES;
    public static final MaterialSetTag SPONGES;
    @Deprecated(since = "1.21.8")
    public static final MaterialSetTag SHULKER_BOXES;
    public static final MaterialSetTag SKULLS;
    public static final MaterialSetTag SPAWN_EGGS;
    public static final MaterialSetTag STAINED_GLASS;
    public static final MaterialSetTag STAINED_GLASS_PANES;
    @Deprecated(since = "1.21.8")
    public static final MaterialSetTag TRAPDOORS;
    @Deprecated(since = "1.21.8")
    public static final MaterialSetTag WOODEN_DOORS;
    @Deprecated(since = "1.21.8")
    public static final MaterialSetTag WOODEN_FENCES;
    @Deprecated(since = "1.21.8")
    public static final MaterialSetTag WOODEN_TRAPDOORS;
    @Deprecated(since = "1.21.8")
    public static final MaterialSetTag WOODEN_GATES;
    public static final MaterialSetTag PURPUR;
    @Deprecated(since = "1.21.8")
    public static final MaterialSetTag SIGNS;
    public static final MaterialSetTag TORCH;
    public static final MaterialSetTag REDSTONE_TORCH;
    public static final MaterialSetTag SOUL_TORCH;
    public static final MaterialSetTag COPPER_TORCH;
    public static final MaterialSetTag TORCHES;
    @Deprecated(since = "1.21.9")
    public static final MaterialSetTag LANTERNS;
    @Deprecated(since = "1.21.8")
    public static final MaterialSetTag RAILS;
    @Deprecated(since = "1.21.8")
    public static final MaterialSetTag SWORDS;
    @Deprecated(since = "1.21.8")
    public static final MaterialSetTag SHOVELS;
    @Deprecated(since = "1.21.8")
    public static final MaterialSetTag PICKAXES;
    @Deprecated(since = "1.21.8")
    public static final MaterialSetTag AXES;
    @Deprecated(since = "1.21.8")
    public static final MaterialSetTag HOES;
    @Deprecated(since = "1.21.8")
    public static final MaterialSetTag HELMETS;
    @Deprecated(since = "1.21.8")
    public static final MaterialSetTag HEAD_EQUIPPABLE;
    @Deprecated(since = "1.21.8")
    public static final MaterialSetTag CHESTPLATES;
    @Deprecated(since = "1.21.8")
    public static final MaterialSetTag CHEST_EQUIPPABLE;
    @Deprecated(since = "1.21.8")
    public static final MaterialSetTag LEGGINGS;
    @Deprecated(since = "1.21.8")
    public static final MaterialSetTag BOOTS;
    public static final MaterialSetTag ARMOR;
    public static final MaterialSetTag BOWS;
    public static final MaterialSetTag THROWABLE_PROJECTILES;
    public static final MaterialSetTag COLORABLE;
    public static final MaterialSetTag CORAL;
    public static final MaterialSetTag CORAL_FANS;
    public static final MaterialSetTag CORAL_BLOCKS;
    @Deprecated(since = "1.21.8")
    public static final MaterialSetTag ENCHANTABLE;
    public static final MaterialSetTag RAW_ORES;
    public static final MaterialSetTag COMMAND_BLOCKS;
    public static final MaterialSetTag DEEPSLATE_ORES;
    public static final MaterialSetTag RAW_ORE_BLOCKS;
    public static final MaterialSetTag OXIDIZED_COPPER_BLOCKS;
    public static final MaterialSetTag WEATHERED_COPPER_BLOCKS;
    public static final MaterialSetTag EXPOSED_COPPER_BLOCKS;
    public static final MaterialSetTag UNAFFECTED_COPPER_BLOCKS;
    public static final MaterialSetTag WAXED_COPPER_BLOCKS;
    public static final MaterialSetTag UNWAXED_COPPER_BLOCKS;
    public static final MaterialSetTag COPPER_BLOCKS;
    public static final MaterialSetTag FULL_COPPER_BLOCKS;
    public static final MaterialSetTag CUT_COPPER_BLOCKS;
    public static final MaterialSetTag CUT_COPPER_STAIRS;
    public static final MaterialSetTag CUT_COPPER_SLABS;
    public static final MaterialSetTag WOODEN_TOOLS;
    public static final MaterialSetTag STONE_TOOLS;
    public static final MaterialSetTag COPPER_TOOLS;
    public static final MaterialSetTag IRON_TOOLS;
    public static final MaterialSetTag GOLDEN_TOOLS;
    public static final MaterialSetTag DIAMOND_TOOLS;
    public static final MaterialSetTag NETHERITE_TOOLS;
    
    private static NamespacedKey keyFor(final String key) {
        return new NamespacedKey("paper", key + "_settag");
    }
    
    private static MaterialSetTag replacedBy(final Tag<Material> vanillaTag) {
        return replacedBy(vanillaTag, Objects.requireNonNull(vanillaTag).key().value());
    }
    
    private static MaterialSetTag replacedBy(final Tag<Material> vanillaTag, final String legacyKey) {
        Objects.requireNonNull(vanillaTag);
        return ((BaseTag<T, MaterialSetTag>)new MaterialSetTag(keyFor(legacyKey), new Material[0]).add(vanillaTag)).lock();
    }
    
    static {
        ARROWS = replacedBy(Tag.ITEMS_ARROWS);
        BEDS = replacedBy(Tag.BEDS);
        BUCKETS = ((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)new MaterialSetTag(keyFor("buckets"), new Material[0])).endsWith("BUCKET")).ensureSize("BUCKETS", 11)).lock();
        COALS = replacedBy(Tag.ITEMS_COALS);
        COBBLESTONE_WALLS = ((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)new MaterialSetTag(keyFor("cobblestone_walls"), new Material[0])).endsWith("COBBLESTONE_WALL")).ensureSize("COBBLESTONE_WALLS", 2)).lock();
        COBBLESTONES = ((BaseTag<T, MaterialSetTag>)new MaterialSetTag(keyFor("cobblestones"), new Material[0]).add(Material.COBBLESTONE, Material.MOSSY_COBBLESTONE)).lock();
        CONCRETES = ((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)new MaterialSetTag(keyFor("concretes"), new Material[0])).endsWith("_CONCRETE")).ensureSize("CONCRETES", 16)).lock();
        CONCRETE_POWDER = replacedBy(Tag.CONCRETE_POWDER);
        COOKED_FISH = ((BaseTag<T, MaterialSetTag>)new MaterialSetTag(keyFor("cooked_fish"), new Material[0]).add(Material.COOKED_COD, Material.COOKED_SALMON)).lock();
        DOORS = replacedBy(Tag.DOORS);
        DYES = ((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)new MaterialSetTag(keyFor("dyes"), new Material[0])).endsWith("_DYE")).ensureSize("DYES", 16)).lock();
        FENCE_GATES = replacedBy(Tag.FENCE_GATES);
        FENCES = replacedBy(Tag.FENCES);
        FISH_BUCKETS = ((BaseTag<T, MaterialSetTag>)new MaterialSetTag(keyFor("fish_buckets"), new Material[0]).add(Material.COD_BUCKET, Material.PUFFERFISH_BUCKET, Material.SALMON_BUCKET, Material.TROPICAL_FISH_BUCKET)).lock();
        GLASS = ((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)new MaterialSetTag(keyFor("glass"), new Material[0])).endsWith("_GLASS").add(Material.GLASS)).ensureSize("GLASS", 18)).lock();
        GLASS_PANES = ((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)new MaterialSetTag(keyFor("glass_panes"), new Material[0])).endsWith("GLASS_PANE")).ensureSize("GLASS_PANES", 17)).lock();
        GLAZED_TERRACOTTA = ((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)new MaterialSetTag(keyFor("glazed_terracotta"), new Material[0])).endsWith("GLAZED_TERRACOTTA")).ensureSize("GLAZED_TERRACOTTA", 16)).lock();
        STAINED_TERRACOTTA = ((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)new MaterialSetTag(keyFor("stained_terracotta"), new Material[0])).endsWith("TERRACOTTA").not(Material.TERRACOTTA)).notEndsWith("GLAZED_TERRACOTTA")).ensureSize("STAINED_TERRACOTTA", 16)).lock();
        TERRACOTTA = ((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)new MaterialSetTag(keyFor("terracotta"), new Material[0])).endsWith("TERRACOTTA")).ensureSize("TERRACOTTA", 33)).lock();
        GOLDEN_APPLES = ((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)new MaterialSetTag(keyFor("golden_apples"), new Material[0])).endsWith("GOLDEN_APPLE")).ensureSize("GOLDEN_APPLES", 2)).lock();
        HORSE_ARMORS = ((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)new MaterialSetTag(keyFor("horse_armors"), new Material[0])).endsWith("_HORSE_ARMOR")).ensureSize("HORSE_ARMORS", 6)).lock();
        INFESTED_BLOCKS = ((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)new MaterialSetTag(keyFor("infested_blocks"), new Material[0])).startsWith("INFESTED_")).ensureSize("INFESTED_BLOCKS", 7)).lock();
        MUSHROOM_BLOCKS = ((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)new MaterialSetTag(keyFor("mushroom_blocks"), new Material[0])).endsWith("MUSHROOM_BLOCK").add(Material.MUSHROOM_STEM)).ensureSize("MUSHROOM_BLOCKS", 3)).lock();
        MUSHROOMS = ((BaseTag<T, MaterialSetTag>)new MaterialSetTag(keyFor("mushrooms"), new Material[0]).add(Material.BROWN_MUSHROOM, Material.RED_MUSHROOM)).lock();
        MUSIC_DISCS = ((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)new MaterialSetTag(keyFor("music_discs"), new Material[0])).startsWith("MUSIC_DISC_")).lock();
        ORES = ((BaseTag<T, MaterialSetTag>)new MaterialSetTag(keyFor("ores"), new Material[0]).add(Tag.COAL_ORES, Tag.COPPER_ORES, Tag.IRON_ORES, Tag.GOLD_ORES, Tag.LAPIS_ORES, Tag.REDSTONE_ORES, Tag.DIAMOND_ORES, Tag.EMERALD_ORES).add(Material.ANCIENT_DEBRIS, Material.NETHER_QUARTZ_ORE)).lock();
        PISTONS = ((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)new MaterialSetTag(keyFor("pistons"), new Material[0])).contains("PISTON")).ensureSize("PISTONS", 4)).lock();
        POTATOES = ((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)new MaterialSetTag(keyFor("potatoes"), new Material[0])).endsWith("POTATO")).ensureSize("POTATOES", 3)).lock();
        PRESSURE_PLATES = replacedBy(Tag.PRESSURE_PLATES);
        PRISMARINE = ((BaseTag<T, MaterialSetTag>)new MaterialSetTag(keyFor("prismarine"), new Material[0]).add(Material.PRISMARINE, Material.PRISMARINE_BRICKS, Material.DARK_PRISMARINE)).lock();
        PRISMARINE_SLABS = ((BaseTag<T, MaterialSetTag>)new MaterialSetTag(keyFor("prismarine_slabs"), new Material[0]).add(Material.PRISMARINE_SLAB, Material.PRISMARINE_BRICK_SLAB, Material.DARK_PRISMARINE_SLAB)).lock();
        PRISMARINE_STAIRS = ((BaseTag<T, MaterialSetTag>)new MaterialSetTag(keyFor("prismarine_stairs"), new Material[0]).add(Material.PRISMARINE_STAIRS, Material.PRISMARINE_BRICK_STAIRS, Material.DARK_PRISMARINE_STAIRS)).lock();
        PUMPKINS = ((BaseTag<T, MaterialSetTag>)new MaterialSetTag(keyFor("pumpkins"), new Material[0]).add(Material.CARVED_PUMPKIN, Material.JACK_O_LANTERN, Material.PUMPKIN)).lock();
        QUARTZ_BLOCKS = ((BaseTag<T, MaterialSetTag>)new MaterialSetTag(keyFor("quartz_blocks"), new Material[0]).add(Material.QUARTZ_BLOCK, Material.QUARTZ_PILLAR, Material.CHISELED_QUARTZ_BLOCK, Material.SMOOTH_QUARTZ)).lock();
        RAW_FISH = ((BaseTag<T, MaterialSetTag>)new MaterialSetTag(keyFor("raw_fish"), new Material[0]).add(Material.COD, Material.PUFFERFISH, Material.SALMON, Material.TROPICAL_FISH)).lock();
        RED_SANDSTONES = ((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)new MaterialSetTag(keyFor("red_sandstones"), new Material[0])).endsWith("RED_SANDSTONE")).ensureSize("RED_SANDSTONES", 4)).lock();
        SANDSTONES = ((BaseTag<T, MaterialSetTag>)new MaterialSetTag(keyFor("sandstones"), new Material[0]).add(Material.SANDSTONE, Material.CHISELED_SANDSTONE, Material.CUT_SANDSTONE, Material.SMOOTH_SANDSTONE)).lock();
        SPONGES = ((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)new MaterialSetTag(keyFor("sponges"), new Material[0])).endsWith("SPONGE")).ensureSize("SPONGES", 2)).lock();
        SHULKER_BOXES = replacedBy(Tag.SHULKER_BOXES);
        SKULLS = ((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)new MaterialSetTag(keyFor("skulls"), new Material[0])).endsWith("_HEAD")).endsWith("_SKULL").not(Material.PISTON_HEAD)).ensureSize("SKULLS", 14)).lock();
        SPAWN_EGGS = ((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)new MaterialSetTag(keyFor("spawn_eggs"), new Material[0])).endsWith("_SPAWN_EGG")).ensureSize("SPAWN_EGGS", 87)).lock();
        STAINED_GLASS = ((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)new MaterialSetTag(keyFor("stained_glass"), new Material[0])).endsWith("_STAINED_GLASS")).ensureSize("STAINED_GLASS", 16)).lock();
        STAINED_GLASS_PANES = ((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)new MaterialSetTag(keyFor("stained_glass_panes"), new Material[0])).endsWith("STAINED_GLASS_PANE")).ensureSize("STAINED_GLASS_PANES", 16)).lock();
        TRAPDOORS = replacedBy(Tag.TRAPDOORS);
        WOODEN_DOORS = replacedBy(Tag.WOODEN_DOORS);
        WOODEN_FENCES = replacedBy(Tag.WOODEN_FENCES);
        WOODEN_TRAPDOORS = replacedBy(Tag.WOODEN_TRAPDOORS);
        WOODEN_GATES = replacedBy(Tag.FENCE_GATES, "wooden_gates");
        PURPUR = ((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)new MaterialSetTag(keyFor("purpur"), new Material[0])).startsWith("PURPUR_")).ensureSize("PURPUR", 4)).lock();
        SIGNS = replacedBy(Tag.ALL_SIGNS, "signs");
        TORCH = ((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)new MaterialSetTag(keyFor("torch"), new Material[0]).add(Material.TORCH, Material.WALL_TORCH)).ensureSize("TORCH", 2)).lock();
        REDSTONE_TORCH = ((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)new MaterialSetTag(keyFor("redstone_torch"), new Material[0]).add(Material.REDSTONE_TORCH, Material.REDSTONE_WALL_TORCH)).ensureSize("REDSTONE_TORCH", 2)).lock();
        SOUL_TORCH = ((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)new MaterialSetTag(keyFor("soul_torch"), new Material[0]).add(Material.SOUL_TORCH, Material.SOUL_WALL_TORCH)).ensureSize("SOUL_TORCH", 2)).lock();
        COPPER_TORCH = ((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)new MaterialSetTag(keyFor("copper_torch"), new Material[0]).add(Material.COPPER_TORCH, Material.COPPER_WALL_TORCH)).ensureSize("COPPER_TORCH", 2)).lock();
        TORCHES = ((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)new MaterialSetTag(keyFor("torches"), new Material[0]).add(MaterialTags.TORCH, MaterialTags.REDSTONE_TORCH, MaterialTags.SOUL_TORCH, MaterialTags.COPPER_TORCH)).ensureSize("TORCHES", 8)).lock();
        LANTERNS = replacedBy(Tag.LANTERNS);
        RAILS = replacedBy(Tag.RAILS);
        SWORDS = replacedBy(Tag.ITEMS_SWORDS);
        SHOVELS = replacedBy(Tag.ITEMS_SHOVELS);
        PICKAXES = replacedBy(Tag.ITEMS_PICKAXES);
        AXES = replacedBy(Tag.ITEMS_AXES);
        HOES = replacedBy(Tag.ITEMS_HOES);
        HELMETS = replacedBy(Tag.ITEMS_HEAD_ARMOR, "helmets");
        HEAD_EQUIPPABLE = ((BaseTag<T, MaterialSetTag>)new MaterialSetTag(keyFor("head_equippable"), new Material[0]).add(Tag.ITEMS_HEAD_ARMOR, Tag.ITEMS_SKULLS).add(Material.CARVED_PUMPKIN)).lock();
        CHESTPLATES = replacedBy(Tag.ITEMS_CHEST_ARMOR, "chestplates");
        CHEST_EQUIPPABLE = ((BaseTag<T, MaterialSetTag>)new MaterialSetTag(keyFor("chest_equippable"), new Material[0]).add(Tag.ITEMS_CHEST_ARMOR).add(Material.ELYTRA)).lock();
        LEGGINGS = replacedBy(Tag.ITEMS_LEG_ARMOR, "leggings");
        BOOTS = replacedBy(Tag.ITEMS_FOOT_ARMOR, "boots");
        ARMOR = ((BaseTag<T, MaterialSetTag>)new MaterialSetTag(keyFor("armor"), new Material[0]).add(Tag.ITEMS_HEAD_ARMOR, Tag.ITEMS_CHEST_ARMOR, Tag.ITEMS_LEG_ARMOR, Tag.ITEMS_FOOT_ARMOR)).lock();
        BOWS = ((BaseTag<T, MaterialSetTag>)new MaterialSetTag(keyFor("bows"), new Material[0]).add(Material.BOW).add(Material.CROSSBOW)).lock();
        THROWABLE_PROJECTILES = ((BaseTag<T, MaterialSetTag>)new MaterialSetTag(keyFor("throwable_projectiles"), new Material[0]).add(Tag.ITEMS_EGGS).add(Material.SNOWBALL, Material.SPLASH_POTION, Material.LINGERING_POTION, Material.TRIDENT, Material.ENDER_PEARL, Material.EXPERIENCE_BOTTLE, Material.FIREWORK_ROCKET, Material.WIND_CHARGE)).lock();
        COLORABLE = ((BaseTag<T, MaterialSetTag>)new MaterialSetTag(keyFor("colorable"), new Material[0]).add(Tag.WOOL, Tag.WOOL_CARPETS, Tag.SHULKER_BOXES, Tag.BEDS).add(MaterialTags.STAINED_GLASS, MaterialTags.STAINED_GLASS_PANES, MaterialTags.CONCRETES)).lock();
        CORAL = ((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)new MaterialSetTag(keyFor("coral"), new Material[0])).endsWith("_CORAL")).ensureSize("CORAL", 10)).lock();
        CORAL_FANS = ((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)new MaterialSetTag(keyFor("coral_fans"), new Material[0])).endsWith("_CORAL_FAN")).endsWith("_CORAL_WALL_FAN")).ensureSize("CORAL_FANS", 20)).lock();
        CORAL_BLOCKS = ((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)new MaterialSetTag(keyFor("coral_blocks"), new Material[0])).endsWith("_CORAL_BLOCK")).ensureSize("CORAL_BLOCKS", 10)).lock();
        ENCHANTABLE = replacedBy(Tag.ITEMS_ENCHANTABLE_VANISHING, "enchantable");
        RAW_ORES = ((BaseTag<T, MaterialSetTag>)new MaterialSetTag(keyFor("raw_ores"), new Material[0]).add(Material.RAW_COPPER, Material.RAW_GOLD, Material.RAW_IRON)).lock();
        COMMAND_BLOCKS = ((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)new MaterialSetTag(keyFor("command_blocks"), new Material[0])).endsWith("COMMAND_BLOCK")).ensureSize("COMMAND_BLOCKS", 3)).lock();
        DEEPSLATE_ORES = ((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)new MaterialSetTag(keyFor("deepslate_ores"), new Material[0]).add(material -> material.name().startsWith("DEEPSLATE_") && material.name().endsWith("_ORE"))).ensureSize("DEEPSLATE_ORES", 8)).lock();
        RAW_ORE_BLOCKS = ((BaseTag<T, MaterialSetTag>)new MaterialSetTag(keyFor("raw_ore_blocks"), new Material[0]).add(Material.RAW_COPPER_BLOCK, Material.RAW_GOLD_BLOCK, Material.RAW_IRON_BLOCK)).lock();
        OXIDIZED_COPPER_BLOCKS = ((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)new MaterialSetTag(keyFor("oxidized_copper_blocks"), new Material[0])).startsWith("OXIDIZED_")).startsWith("WAXED_OXIDIZED_")).ensureSize("OXIDIZED_COPPER_BLOCKS", 30)).lock();
        WEATHERED_COPPER_BLOCKS = ((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)new MaterialSetTag(keyFor("weathered_copper_blocks"), new Material[0])).startsWith("WEATHERED_")).startsWith("WAXED_WEATHERED_")).ensureSize("WEATHERED_COPPER_BLOCKS", 30)).lock();
        EXPOSED_COPPER_BLOCKS = ((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)new MaterialSetTag(keyFor("exposed_copper_blocks"), new Material[0])).startsWith("EXPOSED_")).startsWith("WAXED_EXPOSED_")).ensureSize("EXPOSED_COPPER_BLOCKS", 30)).lock();
        UNAFFECTED_COPPER_BLOCKS = ((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)new MaterialSetTag(keyFor("unaffected_copper_blocks"), new Material[0])).startsWith("CUT_COPPER")).startsWith("WAXED_CUT_COPPER")).startsWith("WAXED_COPPER_")).startsWith("COPPER_").add(Material.CHISELED_COPPER, Material.WAXED_CHISELED_COPPER).not(Material.COPPER_INGOT, Material.COPPER_ORE, Material.COPPER_NUGGET).not(Material.COPPER_HORSE_ARMOR, Material.COPPER_GOLEM_SPAWN_EGG).not(Material.COPPER_HELMET, Material.COPPER_CHESTPLATE, Material.COPPER_LEGGINGS, Material.COPPER_BOOTS).not(Material.COPPER_AXE, Material.COPPER_HOE, Material.COPPER_PICKAXE, Material.COPPER_SHOVEL, Material.COPPER_SWORD).not(Material.COPPER_NAUTILUS_ARMOR, Material.COPPER_SPEAR)).ensureSize("UNAFFECTED_COPPER_BLOCKS", 30)).lock();
        WAXED_COPPER_BLOCKS = ((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)new MaterialSetTag(keyFor("waxed_copper_blocks"), new Material[0]).add(m -> m.name().startsWith("WAXED_") && m.name().contains("COPPER"))).ensureSize("WAXED_COPPER_BLOCKS", 56)).lock();
        UNWAXED_COPPER_BLOCKS = ((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)new MaterialSetTag(keyFor("unwaxed_copper_blocks"), new Material[0])).startsWith("EXPOSED_")).startsWith("WEATHERED_")).startsWith("OXIDIZED_")).startsWith("CUT_COPPER").add(Material.COPPER_BLOCK, Material.CHISELED_COPPER, Material.COPPER_DOOR, Material.COPPER_TRAPDOOR, Material.COPPER_GRATE, Material.COPPER_BULB).add(Material.COPPER_BARS, Material.COPPER_TORCH, Material.COPPER_CHEST, Material.COPPER_CHAIN, Material.COPPER_WALL_TORCH, Material.COPPER_LANTERN, Material.COPPER_GOLEM_STATUE)).ensureSize("UNWAXED_COPPER_BLOCKS", 61)).lock();
        COPPER_BLOCKS = ((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)new MaterialSetTag(keyFor("copper_blocks"), new Material[0]).add(MaterialTags.WAXED_COPPER_BLOCKS).add(MaterialTags.UNWAXED_COPPER_BLOCKS)).ensureSize("COPPER_BLOCKS", 117)).lock();
        FULL_COPPER_BLOCKS = ((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)new MaterialSetTag(keyFor("full_copper_blocks"), new Material[0])).endsWith("OXIDIZED_COPPER")).endsWith("WEATHERED_COPPER")).endsWith("EXPOSED_COPPER")).endsWith("COPPER_BLOCK").not(Material.RAW_COPPER_BLOCK)).ensureSize("FULL_COPPER_BLOCKS", 8)).lock();
        CUT_COPPER_BLOCKS = ((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)new MaterialSetTag(keyFor("cut_copper_blocks"), new Material[0])).endsWith("CUT_COPPER")).ensureSize("CUT_COPPER_BLOCKS", 8)).lock();
        CUT_COPPER_STAIRS = ((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)new MaterialSetTag(keyFor("cut_copper_stairs"), new Material[0])).endsWith("CUT_COPPER_STAIRS")).ensureSize("CUT_COPPER_STAIRS", 8)).lock();
        CUT_COPPER_SLABS = ((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)((BaseTag<T, MaterialSetTag>)new MaterialSetTag(keyFor("cut_copper_slabs"), new Material[0])).endsWith("CUT_COPPER_SLAB")).ensureSize("CUT_COPPER_SLABS", 8)).lock();
        WOODEN_TOOLS = ((BaseTag<T, MaterialSetTag>)new MaterialSetTag(keyFor("wooden_tools"), new Material[0]).add(Material.WOODEN_AXE, Material.WOODEN_HOE, Material.WOODEN_PICKAXE, Material.WOODEN_SHOVEL, Material.WOODEN_SWORD, Material.WOODEN_SPEAR)).lock();
        STONE_TOOLS = ((BaseTag<T, MaterialSetTag>)new MaterialSetTag(keyFor("stone_tools"), new Material[0]).add(Material.STONE_AXE, Material.STONE_HOE, Material.STONE_PICKAXE, Material.STONE_SHOVEL, Material.STONE_SWORD, Material.STONE_SPEAR)).lock();
        COPPER_TOOLS = ((BaseTag<T, MaterialSetTag>)new MaterialSetTag(keyFor("copper_tools"), new Material[0]).add(Material.COPPER_AXE, Material.COPPER_HOE, Material.COPPER_PICKAXE, Material.COPPER_SHOVEL, Material.COPPER_SWORD, Material.COPPER_SPEAR)).lock();
        IRON_TOOLS = ((BaseTag<T, MaterialSetTag>)new MaterialSetTag(keyFor("iron_tools"), new Material[0]).add(Material.IRON_AXE, Material.IRON_HOE, Material.IRON_PICKAXE, Material.IRON_SHOVEL, Material.IRON_SWORD, Material.IRON_SPEAR)).lock();
        GOLDEN_TOOLS = ((BaseTag<T, MaterialSetTag>)new MaterialSetTag(keyFor("golden_tools"), new Material[0]).add(Material.GOLDEN_AXE, Material.GOLDEN_HOE, Material.GOLDEN_PICKAXE, Material.GOLDEN_SHOVEL, Material.GOLDEN_SWORD, Material.GOLDEN_SPEAR)).lock();
        DIAMOND_TOOLS = ((BaseTag<T, MaterialSetTag>)new MaterialSetTag(keyFor("diamond_tools"), new Material[0]).add(Material.DIAMOND_AXE, Material.DIAMOND_HOE, Material.DIAMOND_PICKAXE, Material.DIAMOND_SHOVEL, Material.DIAMOND_SWORD, Material.DIAMOND_SPEAR)).lock();
        NETHERITE_TOOLS = ((BaseTag<T, MaterialSetTag>)new MaterialSetTag(keyFor("netherite_tools"), new Material[0]).add(Material.NETHERITE_AXE, Material.NETHERITE_HOE, Material.NETHERITE_PICKAXE, Material.NETHERITE_SHOVEL, Material.NETHERITE_SWORD, Material.NETHERITE_SPEAR)).lock();
    }
}
