/*
 * Decompiled with CFR 0.152.
 */
package com.destroystokyo.paper;

import com.destroystokyo.paper.MaterialSetTag;
import java.util.Objects;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Tag;

public class MaterialTags {
    @Deprecated(since="1.21.8")
    public static final MaterialSetTag ARROWS = MaterialTags.replacedBy(Tag.ITEMS_ARROWS);
    @Deprecated(since="1.21.8")
    public static final MaterialSetTag BEDS = MaterialTags.replacedBy(Tag.BEDS);
    public static final MaterialSetTag BUCKETS = (MaterialSetTag)((MaterialSetTag)((MaterialSetTag)new MaterialSetTag(MaterialTags.keyFor("buckets"), new Material[0]).endsWith("BUCKET")).ensureSize("BUCKETS", 11)).lock();
    @Deprecated(since="1.21.8")
    public static final MaterialSetTag COALS = MaterialTags.replacedBy(Tag.ITEMS_COALS);
    public static final MaterialSetTag COBBLESTONE_WALLS = (MaterialSetTag)((MaterialSetTag)((MaterialSetTag)new MaterialSetTag(MaterialTags.keyFor("cobblestone_walls"), new Material[0]).endsWith("COBBLESTONE_WALL")).ensureSize("COBBLESTONE_WALLS", 2)).lock();
    public static final MaterialSetTag COBBLESTONES = (MaterialSetTag)((MaterialSetTag)new MaterialSetTag(MaterialTags.keyFor("cobblestones"), new Material[0]).add(new Material[]{Material.COBBLESTONE, Material.MOSSY_COBBLESTONE})).lock();
    public static final MaterialSetTag CONCRETES = (MaterialSetTag)((MaterialSetTag)((MaterialSetTag)new MaterialSetTag(MaterialTags.keyFor("concretes"), new Material[0]).endsWith("_CONCRETE")).ensureSize("CONCRETES", 16)).lock();
    @Deprecated(since="1.21.8")
    public static final MaterialSetTag CONCRETE_POWDER = MaterialTags.replacedBy(Tag.CONCRETE_POWDER);
    public static final MaterialSetTag COOKED_FISH = (MaterialSetTag)((MaterialSetTag)new MaterialSetTag(MaterialTags.keyFor("cooked_fish"), new Material[0]).add(new Material[]{Material.COOKED_COD, Material.COOKED_SALMON})).lock();
    @Deprecated(since="1.21.8")
    public static final MaterialSetTag DOORS = MaterialTags.replacedBy(Tag.DOORS);
    public static final MaterialSetTag DYES = (MaterialSetTag)((MaterialSetTag)((MaterialSetTag)new MaterialSetTag(MaterialTags.keyFor("dyes"), new Material[0]).endsWith("_DYE")).ensureSize("DYES", 16)).lock();
    @Deprecated(since="1.21.8")
    public static final MaterialSetTag FENCE_GATES = MaterialTags.replacedBy(Tag.FENCE_GATES);
    @Deprecated(since="1.21.8")
    public static final MaterialSetTag FENCES = MaterialTags.replacedBy(Tag.FENCES);
    public static final MaterialSetTag FISH_BUCKETS = (MaterialSetTag)((MaterialSetTag)new MaterialSetTag(MaterialTags.keyFor("fish_buckets"), new Material[0]).add(new Material[]{Material.COD_BUCKET, Material.PUFFERFISH_BUCKET, Material.SALMON_BUCKET, Material.TROPICAL_FISH_BUCKET})).lock();
    public static final MaterialSetTag GLASS = (MaterialSetTag)((MaterialSetTag)((MaterialSetTag)((MaterialSetTag)new MaterialSetTag(MaterialTags.keyFor("glass"), new Material[0]).endsWith("_GLASS")).add(new Material[]{Material.GLASS})).ensureSize("GLASS", 18)).lock();
    public static final MaterialSetTag GLASS_PANES = (MaterialSetTag)((MaterialSetTag)((MaterialSetTag)new MaterialSetTag(MaterialTags.keyFor("glass_panes"), new Material[0]).endsWith("GLASS_PANE")).ensureSize("GLASS_PANES", 17)).lock();
    public static final MaterialSetTag GLAZED_TERRACOTTA = (MaterialSetTag)((MaterialSetTag)((MaterialSetTag)new MaterialSetTag(MaterialTags.keyFor("glazed_terracotta"), new Material[0]).endsWith("GLAZED_TERRACOTTA")).ensureSize("GLAZED_TERRACOTTA", 16)).lock();
    public static final MaterialSetTag STAINED_TERRACOTTA = (MaterialSetTag)((MaterialSetTag)((MaterialSetTag)((MaterialSetTag)((MaterialSetTag)new MaterialSetTag(MaterialTags.keyFor("stained_terracotta"), new Material[0]).endsWith("TERRACOTTA")).not(new Material[]{Material.TERRACOTTA})).notEndsWith("GLAZED_TERRACOTTA")).ensureSize("STAINED_TERRACOTTA", 16)).lock();
    public static final MaterialSetTag TERRACOTTA = (MaterialSetTag)((MaterialSetTag)((MaterialSetTag)new MaterialSetTag(MaterialTags.keyFor("terracotta"), new Material[0]).endsWith("TERRACOTTA")).ensureSize("TERRACOTTA", 33)).lock();
    public static final MaterialSetTag GOLDEN_APPLES = (MaterialSetTag)((MaterialSetTag)((MaterialSetTag)new MaterialSetTag(MaterialTags.keyFor("golden_apples"), new Material[0]).endsWith("GOLDEN_APPLE")).ensureSize("GOLDEN_APPLES", 2)).lock();
    public static final MaterialSetTag HORSE_ARMORS = (MaterialSetTag)((MaterialSetTag)((MaterialSetTag)new MaterialSetTag(MaterialTags.keyFor("horse_armors"), new Material[0]).endsWith("_HORSE_ARMOR")).ensureSize("HORSE_ARMORS", 6)).lock();
    public static final MaterialSetTag INFESTED_BLOCKS = (MaterialSetTag)((MaterialSetTag)((MaterialSetTag)new MaterialSetTag(MaterialTags.keyFor("infested_blocks"), new Material[0]).startsWith("INFESTED_")).ensureSize("INFESTED_BLOCKS", 7)).lock();
    public static final MaterialSetTag MUSHROOM_BLOCKS = (MaterialSetTag)((MaterialSetTag)((MaterialSetTag)((MaterialSetTag)new MaterialSetTag(MaterialTags.keyFor("mushroom_blocks"), new Material[0]).endsWith("MUSHROOM_BLOCK")).add(new Material[]{Material.MUSHROOM_STEM})).ensureSize("MUSHROOM_BLOCKS", 3)).lock();
    public static final MaterialSetTag MUSHROOMS = (MaterialSetTag)((MaterialSetTag)new MaterialSetTag(MaterialTags.keyFor("mushrooms"), new Material[0]).add(new Material[]{Material.BROWN_MUSHROOM, Material.RED_MUSHROOM})).lock();
    public static final MaterialSetTag MUSIC_DISCS = (MaterialSetTag)((MaterialSetTag)new MaterialSetTag(MaterialTags.keyFor("music_discs"), new Material[0]).startsWith("MUSIC_DISC_")).lock();
    public static final MaterialSetTag ORES = (MaterialSetTag)((MaterialSetTag)((MaterialSetTag)new MaterialSetTag(MaterialTags.keyFor("ores"), new Material[0]).add(Tag.COAL_ORES, Tag.COPPER_ORES, Tag.IRON_ORES, Tag.GOLD_ORES, Tag.LAPIS_ORES, Tag.REDSTONE_ORES, Tag.DIAMOND_ORES, Tag.EMERALD_ORES)).add(new Material[]{Material.ANCIENT_DEBRIS, Material.NETHER_QUARTZ_ORE})).lock();
    public static final MaterialSetTag PISTONS = (MaterialSetTag)((MaterialSetTag)((MaterialSetTag)new MaterialSetTag(MaterialTags.keyFor("pistons"), new Material[0]).contains("PISTON")).ensureSize("PISTONS", 4)).lock();
    public static final MaterialSetTag POTATOES = (MaterialSetTag)((MaterialSetTag)((MaterialSetTag)new MaterialSetTag(MaterialTags.keyFor("potatoes"), new Material[0]).endsWith("POTATO")).ensureSize("POTATOES", 3)).lock();
    @Deprecated(since="1.21.8")
    public static final MaterialSetTag PRESSURE_PLATES = MaterialTags.replacedBy(Tag.PRESSURE_PLATES);
    public static final MaterialSetTag PRISMARINE = (MaterialSetTag)((MaterialSetTag)new MaterialSetTag(MaterialTags.keyFor("prismarine"), new Material[0]).add(new Material[]{Material.PRISMARINE, Material.PRISMARINE_BRICKS, Material.DARK_PRISMARINE})).lock();
    public static final MaterialSetTag PRISMARINE_SLABS = (MaterialSetTag)((MaterialSetTag)new MaterialSetTag(MaterialTags.keyFor("prismarine_slabs"), new Material[0]).add(new Material[]{Material.PRISMARINE_SLAB, Material.PRISMARINE_BRICK_SLAB, Material.DARK_PRISMARINE_SLAB})).lock();
    public static final MaterialSetTag PRISMARINE_STAIRS = (MaterialSetTag)((MaterialSetTag)new MaterialSetTag(MaterialTags.keyFor("prismarine_stairs"), new Material[0]).add(new Material[]{Material.PRISMARINE_STAIRS, Material.PRISMARINE_BRICK_STAIRS, Material.DARK_PRISMARINE_STAIRS})).lock();
    public static final MaterialSetTag PUMPKINS = (MaterialSetTag)((MaterialSetTag)new MaterialSetTag(MaterialTags.keyFor("pumpkins"), new Material[0]).add(new Material[]{Material.CARVED_PUMPKIN, Material.JACK_O_LANTERN, Material.PUMPKIN})).lock();
    public static final MaterialSetTag QUARTZ_BLOCKS = (MaterialSetTag)((MaterialSetTag)new MaterialSetTag(MaterialTags.keyFor("quartz_blocks"), new Material[0]).add(new Material[]{Material.QUARTZ_BLOCK, Material.QUARTZ_PILLAR, Material.CHISELED_QUARTZ_BLOCK, Material.SMOOTH_QUARTZ})).lock();
    public static final MaterialSetTag RAW_FISH = (MaterialSetTag)((MaterialSetTag)new MaterialSetTag(MaterialTags.keyFor("raw_fish"), new Material[0]).add(new Material[]{Material.COD, Material.PUFFERFISH, Material.SALMON, Material.TROPICAL_FISH})).lock();
    public static final MaterialSetTag RED_SANDSTONES = (MaterialSetTag)((MaterialSetTag)((MaterialSetTag)new MaterialSetTag(MaterialTags.keyFor("red_sandstones"), new Material[0]).endsWith("RED_SANDSTONE")).ensureSize("RED_SANDSTONES", 4)).lock();
    public static final MaterialSetTag SANDSTONES = (MaterialSetTag)((MaterialSetTag)new MaterialSetTag(MaterialTags.keyFor("sandstones"), new Material[0]).add(new Material[]{Material.SANDSTONE, Material.CHISELED_SANDSTONE, Material.CUT_SANDSTONE, Material.SMOOTH_SANDSTONE})).lock();
    public static final MaterialSetTag SPONGES = (MaterialSetTag)((MaterialSetTag)((MaterialSetTag)new MaterialSetTag(MaterialTags.keyFor("sponges"), new Material[0]).endsWith("SPONGE")).ensureSize("SPONGES", 2)).lock();
    @Deprecated(since="1.21.8")
    public static final MaterialSetTag SHULKER_BOXES = MaterialTags.replacedBy(Tag.SHULKER_BOXES);
    public static final MaterialSetTag SKULLS = (MaterialSetTag)((MaterialSetTag)((MaterialSetTag)((MaterialSetTag)((MaterialSetTag)new MaterialSetTag(MaterialTags.keyFor("skulls"), new Material[0]).endsWith("_HEAD")).endsWith("_SKULL")).not(new Material[]{Material.PISTON_HEAD})).ensureSize("SKULLS", 14)).lock();
    public static final MaterialSetTag SPAWN_EGGS = (MaterialSetTag)((MaterialSetTag)((MaterialSetTag)new MaterialSetTag(MaterialTags.keyFor("spawn_eggs"), new Material[0]).endsWith("_SPAWN_EGG")).ensureSize("SPAWN_EGGS", 87)).lock();
    public static final MaterialSetTag STAINED_GLASS = (MaterialSetTag)((MaterialSetTag)((MaterialSetTag)new MaterialSetTag(MaterialTags.keyFor("stained_glass"), new Material[0]).endsWith("_STAINED_GLASS")).ensureSize("STAINED_GLASS", 16)).lock();
    public static final MaterialSetTag STAINED_GLASS_PANES = (MaterialSetTag)((MaterialSetTag)((MaterialSetTag)new MaterialSetTag(MaterialTags.keyFor("stained_glass_panes"), new Material[0]).endsWith("STAINED_GLASS_PANE")).ensureSize("STAINED_GLASS_PANES", 16)).lock();
    @Deprecated(since="1.21.8")
    public static final MaterialSetTag TRAPDOORS = MaterialTags.replacedBy(Tag.TRAPDOORS);
    @Deprecated(since="1.21.8")
    public static final MaterialSetTag WOODEN_DOORS = MaterialTags.replacedBy(Tag.WOODEN_DOORS);
    @Deprecated(since="1.21.8")
    public static final MaterialSetTag WOODEN_FENCES = MaterialTags.replacedBy(Tag.WOODEN_FENCES);
    @Deprecated(since="1.21.8")
    public static final MaterialSetTag WOODEN_TRAPDOORS = MaterialTags.replacedBy(Tag.WOODEN_TRAPDOORS);
    @Deprecated(since="1.21.8")
    public static final MaterialSetTag WOODEN_GATES = MaterialTags.replacedBy(Tag.FENCE_GATES, "wooden_gates");
    public static final MaterialSetTag PURPUR = (MaterialSetTag)((MaterialSetTag)((MaterialSetTag)new MaterialSetTag(MaterialTags.keyFor("purpur"), new Material[0]).startsWith("PURPUR_")).ensureSize("PURPUR", 4)).lock();
    @Deprecated(since="1.21.8")
    public static final MaterialSetTag SIGNS = MaterialTags.replacedBy(Tag.ALL_SIGNS, "signs");
    public static final MaterialSetTag TORCH = (MaterialSetTag)((MaterialSetTag)((MaterialSetTag)new MaterialSetTag(MaterialTags.keyFor("torch"), new Material[0]).add(new Material[]{Material.TORCH, Material.WALL_TORCH})).ensureSize("TORCH", 2)).lock();
    public static final MaterialSetTag REDSTONE_TORCH = (MaterialSetTag)((MaterialSetTag)((MaterialSetTag)new MaterialSetTag(MaterialTags.keyFor("redstone_torch"), new Material[0]).add(new Material[]{Material.REDSTONE_TORCH, Material.REDSTONE_WALL_TORCH})).ensureSize("REDSTONE_TORCH", 2)).lock();
    public static final MaterialSetTag SOUL_TORCH = (MaterialSetTag)((MaterialSetTag)((MaterialSetTag)new MaterialSetTag(MaterialTags.keyFor("soul_torch"), new Material[0]).add(new Material[]{Material.SOUL_TORCH, Material.SOUL_WALL_TORCH})).ensureSize("SOUL_TORCH", 2)).lock();
    public static final MaterialSetTag COPPER_TORCH = (MaterialSetTag)((MaterialSetTag)((MaterialSetTag)new MaterialSetTag(MaterialTags.keyFor("copper_torch"), new Material[0]).add(new Material[]{Material.COPPER_TORCH, Material.COPPER_WALL_TORCH})).ensureSize("COPPER_TORCH", 2)).lock();
    public static final MaterialSetTag TORCHES = (MaterialSetTag)((MaterialSetTag)((MaterialSetTag)new MaterialSetTag(MaterialTags.keyFor("torches"), new Material[0]).add(new Tag[]{TORCH, REDSTONE_TORCH, SOUL_TORCH, COPPER_TORCH})).ensureSize("TORCHES", 8)).lock();
    @Deprecated(since="1.21.9")
    public static final MaterialSetTag LANTERNS = MaterialTags.replacedBy(Tag.LANTERNS);
    @Deprecated(since="1.21.8")
    public static final MaterialSetTag RAILS = MaterialTags.replacedBy(Tag.RAILS);
    @Deprecated(since="1.21.8")
    public static final MaterialSetTag SWORDS = MaterialTags.replacedBy(Tag.ITEMS_SWORDS);
    @Deprecated(since="1.21.8")
    public static final MaterialSetTag SHOVELS = MaterialTags.replacedBy(Tag.ITEMS_SHOVELS);
    @Deprecated(since="1.21.8")
    public static final MaterialSetTag PICKAXES = MaterialTags.replacedBy(Tag.ITEMS_PICKAXES);
    @Deprecated(since="1.21.8")
    public static final MaterialSetTag AXES = MaterialTags.replacedBy(Tag.ITEMS_AXES);
    @Deprecated(since="1.21.8")
    public static final MaterialSetTag HOES = MaterialTags.replacedBy(Tag.ITEMS_HOES);
    @Deprecated(since="1.21.8")
    public static final MaterialSetTag HELMETS = MaterialTags.replacedBy(Tag.ITEMS_HEAD_ARMOR, "helmets");
    @Deprecated(since="1.21.8")
    public static final MaterialSetTag HEAD_EQUIPPABLE = (MaterialSetTag)((MaterialSetTag)((MaterialSetTag)new MaterialSetTag(MaterialTags.keyFor("head_equippable"), new Material[0]).add(Tag.ITEMS_HEAD_ARMOR, Tag.ITEMS_SKULLS)).add(new Material[]{Material.CARVED_PUMPKIN})).lock();
    @Deprecated(since="1.21.8")
    public static final MaterialSetTag CHESTPLATES = MaterialTags.replacedBy(Tag.ITEMS_CHEST_ARMOR, "chestplates");
    @Deprecated(since="1.21.8")
    public static final MaterialSetTag CHEST_EQUIPPABLE = (MaterialSetTag)((MaterialSetTag)((MaterialSetTag)new MaterialSetTag(MaterialTags.keyFor("chest_equippable"), new Material[0]).add(Tag.ITEMS_CHEST_ARMOR)).add(new Material[]{Material.ELYTRA})).lock();
    @Deprecated(since="1.21.8")
    public static final MaterialSetTag LEGGINGS = MaterialTags.replacedBy(Tag.ITEMS_LEG_ARMOR, "leggings");
    @Deprecated(since="1.21.8")
    public static final MaterialSetTag BOOTS = MaterialTags.replacedBy(Tag.ITEMS_FOOT_ARMOR, "boots");
    public static final MaterialSetTag ARMOR = (MaterialSetTag)((MaterialSetTag)new MaterialSetTag(MaterialTags.keyFor("armor"), new Material[0]).add(Tag.ITEMS_HEAD_ARMOR, Tag.ITEMS_CHEST_ARMOR, Tag.ITEMS_LEG_ARMOR, Tag.ITEMS_FOOT_ARMOR)).lock();
    public static final MaterialSetTag BOWS = (MaterialSetTag)((MaterialSetTag)((MaterialSetTag)new MaterialSetTag(MaterialTags.keyFor("bows"), new Material[0]).add(new Material[]{Material.BOW})).add(new Material[]{Material.CROSSBOW})).lock();
    public static final MaterialSetTag THROWABLE_PROJECTILES = (MaterialSetTag)((MaterialSetTag)((MaterialSetTag)new MaterialSetTag(MaterialTags.keyFor("throwable_projectiles"), new Material[0]).add(Tag.ITEMS_EGGS)).add(new Material[]{Material.SNOWBALL, Material.SPLASH_POTION, Material.LINGERING_POTION, Material.TRIDENT, Material.ENDER_PEARL, Material.EXPERIENCE_BOTTLE, Material.FIREWORK_ROCKET, Material.WIND_CHARGE})).lock();
    public static final MaterialSetTag COLORABLE = (MaterialSetTag)((MaterialSetTag)((MaterialSetTag)new MaterialSetTag(MaterialTags.keyFor("colorable"), new Material[0]).add(Tag.WOOL, Tag.WOOL_CARPETS, Tag.SHULKER_BOXES, Tag.BEDS)).add(new Tag[]{STAINED_GLASS, STAINED_GLASS_PANES, CONCRETES})).lock();
    public static final MaterialSetTag CORAL = (MaterialSetTag)((MaterialSetTag)((MaterialSetTag)new MaterialSetTag(MaterialTags.keyFor("coral"), new Material[0]).endsWith("_CORAL")).ensureSize("CORAL", 10)).lock();
    public static final MaterialSetTag CORAL_FANS = (MaterialSetTag)((MaterialSetTag)((MaterialSetTag)((MaterialSetTag)new MaterialSetTag(MaterialTags.keyFor("coral_fans"), new Material[0]).endsWith("_CORAL_FAN")).endsWith("_CORAL_WALL_FAN")).ensureSize("CORAL_FANS", 20)).lock();
    public static final MaterialSetTag CORAL_BLOCKS = (MaterialSetTag)((MaterialSetTag)((MaterialSetTag)new MaterialSetTag(MaterialTags.keyFor("coral_blocks"), new Material[0]).endsWith("_CORAL_BLOCK")).ensureSize("CORAL_BLOCKS", 10)).lock();
    @Deprecated(since="1.21.8")
    public static final MaterialSetTag ENCHANTABLE = MaterialTags.replacedBy(Tag.ITEMS_ENCHANTABLE_VANISHING, "enchantable");
    public static final MaterialSetTag RAW_ORES = (MaterialSetTag)((MaterialSetTag)new MaterialSetTag(MaterialTags.keyFor("raw_ores"), new Material[0]).add(new Material[]{Material.RAW_COPPER, Material.RAW_GOLD, Material.RAW_IRON})).lock();
    public static final MaterialSetTag COMMAND_BLOCKS = (MaterialSetTag)((MaterialSetTag)((MaterialSetTag)new MaterialSetTag(MaterialTags.keyFor("command_blocks"), new Material[0]).endsWith("COMMAND_BLOCK")).ensureSize("COMMAND_BLOCKS", 3)).lock();
    public static final MaterialSetTag DEEPSLATE_ORES = (MaterialSetTag)((MaterialSetTag)((MaterialSetTag)new MaterialSetTag(MaterialTags.keyFor("deepslate_ores"), new Material[0]).add(material -> material.name().startsWith("DEEPSLATE_") && material.name().endsWith("_ORE"))).ensureSize("DEEPSLATE_ORES", 8)).lock();
    public static final MaterialSetTag RAW_ORE_BLOCKS = (MaterialSetTag)((MaterialSetTag)new MaterialSetTag(MaterialTags.keyFor("raw_ore_blocks"), new Material[0]).add(new Material[]{Material.RAW_COPPER_BLOCK, Material.RAW_GOLD_BLOCK, Material.RAW_IRON_BLOCK})).lock();
    public static final MaterialSetTag OXIDIZED_COPPER_BLOCKS = (MaterialSetTag)((MaterialSetTag)((MaterialSetTag)((MaterialSetTag)new MaterialSetTag(MaterialTags.keyFor("oxidized_copper_blocks"), new Material[0]).startsWith("OXIDIZED_")).startsWith("WAXED_OXIDIZED_")).ensureSize("OXIDIZED_COPPER_BLOCKS", 30)).lock();
    public static final MaterialSetTag WEATHERED_COPPER_BLOCKS = (MaterialSetTag)((MaterialSetTag)((MaterialSetTag)((MaterialSetTag)new MaterialSetTag(MaterialTags.keyFor("weathered_copper_blocks"), new Material[0]).startsWith("WEATHERED_")).startsWith("WAXED_WEATHERED_")).ensureSize("WEATHERED_COPPER_BLOCKS", 30)).lock();
    public static final MaterialSetTag EXPOSED_COPPER_BLOCKS = (MaterialSetTag)((MaterialSetTag)((MaterialSetTag)((MaterialSetTag)new MaterialSetTag(MaterialTags.keyFor("exposed_copper_blocks"), new Material[0]).startsWith("EXPOSED_")).startsWith("WAXED_EXPOSED_")).ensureSize("EXPOSED_COPPER_BLOCKS", 30)).lock();
    public static final MaterialSetTag UNAFFECTED_COPPER_BLOCKS = (MaterialSetTag)((MaterialSetTag)((MaterialSetTag)((MaterialSetTag)((MaterialSetTag)((MaterialSetTag)((MaterialSetTag)((MaterialSetTag)((MaterialSetTag)((MaterialSetTag)((MaterialSetTag)((MaterialSetTag)new MaterialSetTag(MaterialTags.keyFor("unaffected_copper_blocks"), new Material[0]).startsWith("CUT_COPPER")).startsWith("WAXED_CUT_COPPER")).startsWith("WAXED_COPPER_")).startsWith("COPPER_")).add(new Material[]{Material.CHISELED_COPPER, Material.WAXED_CHISELED_COPPER})).not(new Material[]{Material.COPPER_INGOT, Material.COPPER_ORE, Material.COPPER_NUGGET})).not(new Material[]{Material.COPPER_HORSE_ARMOR, Material.COPPER_GOLEM_SPAWN_EGG})).not(new Material[]{Material.COPPER_HELMET, Material.COPPER_CHESTPLATE, Material.COPPER_LEGGINGS, Material.COPPER_BOOTS})).not(new Material[]{Material.COPPER_AXE, Material.COPPER_HOE, Material.COPPER_PICKAXE, Material.COPPER_SHOVEL, Material.COPPER_SWORD})).not(new Material[]{Material.COPPER_NAUTILUS_ARMOR, Material.COPPER_SPEAR})).ensureSize("UNAFFECTED_COPPER_BLOCKS", 30)).lock();
    public static final MaterialSetTag WAXED_COPPER_BLOCKS = (MaterialSetTag)((MaterialSetTag)((MaterialSetTag)new MaterialSetTag(MaterialTags.keyFor("waxed_copper_blocks"), new Material[0]).add(m -> m.name().startsWith("WAXED_") && m.name().contains("COPPER"))).ensureSize("WAXED_COPPER_BLOCKS", 56)).lock();
    public static final MaterialSetTag UNWAXED_COPPER_BLOCKS = (MaterialSetTag)((MaterialSetTag)((MaterialSetTag)((MaterialSetTag)((MaterialSetTag)((MaterialSetTag)((MaterialSetTag)((MaterialSetTag)new MaterialSetTag(MaterialTags.keyFor("unwaxed_copper_blocks"), new Material[0]).startsWith("EXPOSED_")).startsWith("WEATHERED_")).startsWith("OXIDIZED_")).startsWith("CUT_COPPER")).add(new Material[]{Material.COPPER_BLOCK, Material.CHISELED_COPPER, Material.COPPER_DOOR, Material.COPPER_TRAPDOOR, Material.COPPER_GRATE, Material.COPPER_BULB})).add(new Material[]{Material.COPPER_BARS, Material.COPPER_TORCH, Material.COPPER_CHEST, Material.COPPER_CHAIN, Material.COPPER_WALL_TORCH, Material.COPPER_LANTERN, Material.COPPER_GOLEM_STATUE})).ensureSize("UNWAXED_COPPER_BLOCKS", 61)).lock();
    public static final MaterialSetTag COPPER_BLOCKS = (MaterialSetTag)((MaterialSetTag)((MaterialSetTag)((MaterialSetTag)new MaterialSetTag(MaterialTags.keyFor("copper_blocks"), new Material[0]).add(new Tag[]{WAXED_COPPER_BLOCKS})).add(new Tag[]{UNWAXED_COPPER_BLOCKS})).ensureSize("COPPER_BLOCKS", 117)).lock();
    public static final MaterialSetTag FULL_COPPER_BLOCKS = (MaterialSetTag)((MaterialSetTag)((MaterialSetTag)((MaterialSetTag)((MaterialSetTag)((MaterialSetTag)((MaterialSetTag)new MaterialSetTag(MaterialTags.keyFor("full_copper_blocks"), new Material[0]).endsWith("OXIDIZED_COPPER")).endsWith("WEATHERED_COPPER")).endsWith("EXPOSED_COPPER")).endsWith("COPPER_BLOCK")).not(new Material[]{Material.RAW_COPPER_BLOCK})).ensureSize("FULL_COPPER_BLOCKS", 8)).lock();
    public static final MaterialSetTag CUT_COPPER_BLOCKS = (MaterialSetTag)((MaterialSetTag)((MaterialSetTag)new MaterialSetTag(MaterialTags.keyFor("cut_copper_blocks"), new Material[0]).endsWith("CUT_COPPER")).ensureSize("CUT_COPPER_BLOCKS", 8)).lock();
    public static final MaterialSetTag CUT_COPPER_STAIRS = (MaterialSetTag)((MaterialSetTag)((MaterialSetTag)new MaterialSetTag(MaterialTags.keyFor("cut_copper_stairs"), new Material[0]).endsWith("CUT_COPPER_STAIRS")).ensureSize("CUT_COPPER_STAIRS", 8)).lock();
    public static final MaterialSetTag CUT_COPPER_SLABS = (MaterialSetTag)((MaterialSetTag)((MaterialSetTag)new MaterialSetTag(MaterialTags.keyFor("cut_copper_slabs"), new Material[0]).endsWith("CUT_COPPER_SLAB")).ensureSize("CUT_COPPER_SLABS", 8)).lock();
    public static final MaterialSetTag WOODEN_TOOLS = (MaterialSetTag)((MaterialSetTag)new MaterialSetTag(MaterialTags.keyFor("wooden_tools"), new Material[0]).add(new Material[]{Material.WOODEN_AXE, Material.WOODEN_HOE, Material.WOODEN_PICKAXE, Material.WOODEN_SHOVEL, Material.WOODEN_SWORD, Material.WOODEN_SPEAR})).lock();
    public static final MaterialSetTag STONE_TOOLS = (MaterialSetTag)((MaterialSetTag)new MaterialSetTag(MaterialTags.keyFor("stone_tools"), new Material[0]).add(new Material[]{Material.STONE_AXE, Material.STONE_HOE, Material.STONE_PICKAXE, Material.STONE_SHOVEL, Material.STONE_SWORD, Material.STONE_SPEAR})).lock();
    public static final MaterialSetTag COPPER_TOOLS = (MaterialSetTag)((MaterialSetTag)new MaterialSetTag(MaterialTags.keyFor("copper_tools"), new Material[0]).add(new Material[]{Material.COPPER_AXE, Material.COPPER_HOE, Material.COPPER_PICKAXE, Material.COPPER_SHOVEL, Material.COPPER_SWORD, Material.COPPER_SPEAR})).lock();
    public static final MaterialSetTag IRON_TOOLS = (MaterialSetTag)((MaterialSetTag)new MaterialSetTag(MaterialTags.keyFor("iron_tools"), new Material[0]).add(new Material[]{Material.IRON_AXE, Material.IRON_HOE, Material.IRON_PICKAXE, Material.IRON_SHOVEL, Material.IRON_SWORD, Material.IRON_SPEAR})).lock();
    public static final MaterialSetTag GOLDEN_TOOLS = (MaterialSetTag)((MaterialSetTag)new MaterialSetTag(MaterialTags.keyFor("golden_tools"), new Material[0]).add(new Material[]{Material.GOLDEN_AXE, Material.GOLDEN_HOE, Material.GOLDEN_PICKAXE, Material.GOLDEN_SHOVEL, Material.GOLDEN_SWORD, Material.GOLDEN_SPEAR})).lock();
    public static final MaterialSetTag DIAMOND_TOOLS = (MaterialSetTag)((MaterialSetTag)new MaterialSetTag(MaterialTags.keyFor("diamond_tools"), new Material[0]).add(new Material[]{Material.DIAMOND_AXE, Material.DIAMOND_HOE, Material.DIAMOND_PICKAXE, Material.DIAMOND_SHOVEL, Material.DIAMOND_SWORD, Material.DIAMOND_SPEAR})).lock();
    public static final MaterialSetTag NETHERITE_TOOLS = (MaterialSetTag)((MaterialSetTag)new MaterialSetTag(MaterialTags.keyFor("netherite_tools"), new Material[0]).add(new Material[]{Material.NETHERITE_AXE, Material.NETHERITE_HOE, Material.NETHERITE_PICKAXE, Material.NETHERITE_SHOVEL, Material.NETHERITE_SWORD, Material.NETHERITE_SPEAR})).lock();
    private static transient /* synthetic */ String ayESTQNtTu = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private static NamespacedKey keyFor(String key) {
        return new NamespacedKey("paper", key + "_settag");
    }

    private static MaterialSetTag replacedBy(Tag<Material> vanillaTag) {
        return MaterialTags.replacedBy(vanillaTag, Objects.requireNonNull(vanillaTag).key().value());
    }

    private static MaterialSetTag replacedBy(Tag<Material> vanillaTag, String legacyKey) {
        Objects.requireNonNull(vanillaTag);
        return (MaterialSetTag)((MaterialSetTag)new MaterialSetTag(MaterialTags.keyFor(legacyKey), new Material[0]).add(vanillaTag)).lock();
    }
}

