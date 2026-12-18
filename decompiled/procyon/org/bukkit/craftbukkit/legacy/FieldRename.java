// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.legacy;

import java.util.Objects;
import org.bukkit.Sound;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.map.MapCursor;
import org.bukkit.attribute.Attribute;
import org.bukkit.loot.LootTables;
import org.bukkit.Particle;
import org.bukkit.potion.PotionType;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.entity.EntityType;
import org.bukkit.block.Biome;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.craftbukkit.legacy.reroute.RerouteStatic;
import org.bukkit.craftbukkit.legacy.reroute.RerouteMethodName;
import org.bukkit.block.banner.PatternType;
import org.bukkit.craftbukkit.legacy.reroute.InjectPluginVersion;
import org.bukkit.craftbukkit.legacy.reroute.DoNotReroute;
import org.bukkit.craftbukkit.legacy.fieldrename.FieldRenameData;
import org.bukkit.craftbukkit.util.ApiVersion;
import org.bukkit.NamespacedKey;
import java.util.function.BiFunction;

public class FieldRename
{
    public static final BiFunction<NamespacedKey, ApiVersion, NamespacedKey> NONE;
    private static final FieldRenameData PATTERN_TYPE_DATA;
    private static final FieldRenameData ENCHANTMENT_DATA;
    public static final BiFunction<NamespacedKey, ApiVersion, NamespacedKey> ENCHANTMENT_RENAME;
    private static final FieldRenameData BIOME_DATA;
    public static final BiFunction<NamespacedKey, ApiVersion, NamespacedKey> BIOME_RENAME;
    private static final FieldRenameData ENTITY_TYPE_DATA;
    public static final BiFunction<NamespacedKey, ApiVersion, NamespacedKey> ENTITY_TYPE_RENAME;
    private static final FieldRenameData POTION_EFFECT_TYPE_DATA;
    private static final FieldRenameData POTION_TYPE_DATA;
    private static final FieldRenameData MUSIC_INSTRUMENT_DATA;
    private static final FieldRenameData PARTICLE_DATA;
    public static final BiFunction<NamespacedKey, ApiVersion, NamespacedKey> PARTICLE_TYPE_RENAME;
    private static final FieldRenameData LOOT_TABLES_DATA;
    private static final FieldRenameData ATTRIBUTE_DATA;
    public static final BiFunction<NamespacedKey, ApiVersion, NamespacedKey> ATTRIBUTE_RENAME;
    private static final FieldRenameData MAP_CURSOR_TYPE_DATA;
    private static final FieldRenameData ITEM_FLAG_DATA;
    private static final FieldRenameData SOUND_DATA;
    private static final FieldRenameData ITEM_TYPE_DATA;
    private static final FieldRenameData BLOCK_TYPE_DATA;
    
    @DoNotReroute
    public static String rename(final ApiVersion apiVersion, final String owner, final String from) {
        if (owner == null) {
            return from;
        }
        return switch (owner) {
            case "org/bukkit/scoreboard/DisplaySlot" -> convertDisplaySlot(from);
            case "org/bukkit/block/banner/PatternType" -> convertPatternTypeName(apiVersion, from);
            case "org/bukkit/enchantments/Enchantment" -> convertEnchantmentName(apiVersion, from);
            case "org/bukkit/block/Biome" -> convertBiomeName(apiVersion, from);
            case "org/bukkit/entity/EntityType" -> convertEntityTypeName(apiVersion, from);
            case "org/bukkit/potion/PotionEffectType" -> convertPotionEffectTypeName(apiVersion, from);
            case "org/bukkit/potion/PotionType" -> convertPotionTypeName(apiVersion, from);
            case "org/bukkit/MusicInstrument" -> convertMusicInstrumentName(apiVersion, from);
            case "org/bukkit/Particle" -> convertParticleName(apiVersion, from);
            case "org/bukkit/loot/LootTables" -> convertLootTablesName(apiVersion, from);
            case "org/bukkit/attribute/Attribute" -> convertAttributeName(apiVersion, from).replace('.', '_');
            case "org/bukkit/map/MapCursor$Type" -> convertMapCursorTypeName(apiVersion, from);
            case "org/bukkit/inventory/ItemFlag" -> convertItemFlagName(apiVersion, from);
            case "org/bukkit/Sound" -> convertSoundName(apiVersion, from);
            case "org/bukkit/inventory/ItemType" -> convertItemTypeName(apiVersion, from);
            case "org/bukkit/block/BlockType" -> convertBlockTypeName(apiVersion, from);
            default -> from;
        };
    }
    
    @DoNotReroute
    public static String convertDisplaySlot(final String from) {
        if (from.startsWith("SIDEBAR_") && !from.startsWith("SIDEBAR_TEAM_")) {
            return from.replace("SIDEBAR_", "SIDEBAR_TEAM_");
        }
        return from;
    }
    
    @DoNotReroute
    public static String convertPatternTypeName(final ApiVersion version, final String from) {
        return FieldRename.PATTERN_TYPE_DATA.getReplacement(version, from);
    }
    
    @RerouteMethodName("valueOf")
    @RerouteStatic("org/bukkit/block/banner/PatternType")
    public static PatternType valueOf_PatternType(final String value, @InjectPluginVersion final ApiVersion version) {
        return PatternType.valueOf(convertPatternTypeName(version, value));
    }
    
    @DoNotReroute
    public static String convertEnchantmentName(final ApiVersion version, final String from) {
        return FieldRename.ENCHANTMENT_DATA.getReplacement(version, from);
    }
    
    @RerouteMethodName("getByName")
    @RerouteStatic("org/bukkit/enchantments/Enchantment")
    public static Enchantment getByName_Enchantment(final String name) {
        return Enchantment.getByName(convertEnchantmentName(ApiVersion.CURRENT, name));
    }
    
    @DoNotReroute
    public static String convertBiomeName(final ApiVersion version, final String from) {
        return FieldRename.BIOME_DATA.getReplacement(version, from);
    }
    
    @RerouteMethodName("valueOf")
    @RerouteStatic("org/bukkit/block/Biome")
    public static Biome valueOf_Biome(final String name) {
        return Biome.valueOf(convertBiomeName(ApiVersion.CURRENT, name));
    }
    
    @DoNotReroute
    public static String convertEntityTypeName(final ApiVersion version, final String from) {
        return FieldRename.ENTITY_TYPE_DATA.getReplacement(version, from);
    }
    
    @RerouteMethodName("valueOf")
    @RerouteStatic("org/bukkit/entity/EntityType")
    public static EntityType valueOf_EntityType(final String name) {
        return EntityType.valueOf(convertEntityTypeName(ApiVersion.CURRENT, name));
    }
    
    @RerouteMethodName("fromName")
    @RerouteStatic("org/bukkit/entity/EntityType")
    public static EntityType fromName_EntityType(final String name) {
        return EntityType.fromName(convertEntityTypeName(ApiVersion.CURRENT, name));
    }
    
    @DoNotReroute
    public static String convertPotionEffectTypeName(final ApiVersion version, final String from) {
        return FieldRename.POTION_EFFECT_TYPE_DATA.getReplacement(version, from);
    }
    
    @RerouteMethodName("getByName")
    @RerouteStatic("org/bukkit/potion/PotionEffectType")
    public static PotionEffectType getByName_PotionEffectType(final String name) {
        return PotionEffectType.getByName(convertPotionEffectTypeName(ApiVersion.CURRENT, name));
    }
    
    @DoNotReroute
    public static String convertPotionTypeName(final ApiVersion version, final String from) {
        return FieldRename.POTION_TYPE_DATA.getReplacement(version, from);
    }
    
    @RerouteMethodName("valueOf")
    @RerouteStatic("org/bukkit/potion/PotionType")
    public static PotionType valueOf_PotionType(final String name) {
        return PotionType.valueOf(convertPotionTypeName(ApiVersion.CURRENT, name));
    }
    
    @DoNotReroute
    public static String convertMusicInstrumentName(final ApiVersion version, final String from) {
        return FieldRename.MUSIC_INSTRUMENT_DATA.getReplacement(version, from);
    }
    
    @DoNotReroute
    public static String convertParticleName(final ApiVersion version, final String from) {
        return FieldRename.PARTICLE_DATA.getReplacement(version, from);
    }
    
    @RerouteMethodName("valueOf")
    @RerouteStatic("org/bukkit/Particle")
    public static Particle valueOf_Particle(final String name) {
        return Particle.valueOf(convertParticleName(ApiVersion.CURRENT, name));
    }
    
    @DoNotReroute
    public static String convertLootTablesName(final ApiVersion version, final String from) {
        return FieldRename.LOOT_TABLES_DATA.getReplacement(version, from);
    }
    
    @RerouteMethodName("valueOf")
    @RerouteStatic("org/bukkit/loot/LootTables")
    public static LootTables valueOf_LootTables(final String name) {
        return LootTables.valueOf(convertLootTablesName(ApiVersion.CURRENT, name));
    }
    
    @DoNotReroute
    public static String convertAttributeName(final ApiVersion version, final String from) {
        return FieldRename.ATTRIBUTE_DATA.getReplacement(version, from);
    }
    
    @RerouteMethodName("valueOf")
    @RerouteStatic("org/bukkit/attribute/Attribute")
    public static Attribute valueOf_Attribute(final String name) {
        return Attribute.valueOf(convertAttributeName(ApiVersion.CURRENT, name).replace('.', '_'));
    }
    
    @DoNotReroute
    public static String convertMapCursorTypeName(final ApiVersion version, final String from) {
        return FieldRename.MAP_CURSOR_TYPE_DATA.getReplacement(version, from);
    }
    
    @RerouteMethodName("valueOf")
    @RerouteStatic("org/bukkit/map/MapCursor$Type")
    public static MapCursor.Type valueOf_MapCursorType(final String name, @InjectPluginVersion final ApiVersion version) {
        return MapCursor.Type.valueOf(convertMapCursorTypeName(version, name));
    }
    
    @DoNotReroute
    public static String convertItemFlagName(final ApiVersion version, final String from) {
        return FieldRename.ITEM_FLAG_DATA.getReplacement(version, from);
    }
    
    @RerouteMethodName("valueOf")
    @RerouteStatic("org/bukkit/inventory/ItemFlag")
    public static ItemFlag valueOf_ItemFlag(final String name) {
        return ItemFlag.valueOf(convertItemFlagName(ApiVersion.CURRENT, name));
    }
    
    @DoNotReroute
    public static String convertSoundName(final ApiVersion version, final String from) {
        return FieldRename.SOUND_DATA.getReplacement(version, from);
    }
    
    @RerouteMethodName("valueOf")
    @RerouteStatic("org/bukkit/Sound")
    public static Sound valueOf_Sound(final String name) {
        return Sound.valueOf(convertSoundName(ApiVersion.CURRENT, name));
    }
    
    @DoNotReroute
    public static String convertItemTypeName(final ApiVersion version, final String from) {
        return FieldRename.ITEM_TYPE_DATA.getReplacement(version, from);
    }
    
    @DoNotReroute
    public static String convertBlockTypeName(final ApiVersion version, final String from) {
        return FieldRename.BLOCK_TYPE_DATA.getReplacement(version, from);
    }
    
    static {
        NONE = ((namespacedKey, apiVersion) -> namespacedKey);
        PATTERN_TYPE_DATA = FieldRenameData.Builder.newBuilder().forVersionsBefore(ApiVersion.FIELD_NAME_PARITY).change("DIAGONAL_RIGHT", "DIAGONAL_UP_RIGHT").forAllVersions().change("STRIPE_SMALL", "SMALL_STRIPES").change("DIAGONAL_LEFT_MIRROR", "DIAGONAL_UP_LEFT").change("DIAGONAL_RIGHT_MIRROR", "DIAGONAL_RIGHT").change("CIRCLE_MIDDLE", "CIRCLE").change("RHOMBUS_MIDDLE", "RHOMBUS").change("HALF_VERTICAL_MIRROR", "HALF_VERTICAL_RIGHT").change("HALF_HORIZONTAL_MIRROR", "HALF_HORIZONTAL_BOTTOM").build();
        ENCHANTMENT_DATA = FieldRenameData.Builder.newBuilder().forAllVersions().change("PROTECTION_ENVIRONMENTAL", "PROTECTION").change("PROTECTION_FIRE", "FIRE_PROTECTION").change("PROTECTION_FALL", "FEATHER_FALLING").change("PROTECTION_EXPLOSIONS", "BLAST_PROTECTION").change("PROTECTION_PROJECTILE", "PROJECTILE_PROTECTION").change("OXYGEN", "RESPIRATION").change("WATER_WORKER", "AQUA_AFFINITY").change("DAMAGE_ALL", "SHARPNESS").change("DAMAGE_UNDEAD", "SMITE").change("DAMAGE_ARTHROPODS", "BANE_OF_ARTHROPODS").change("LOOT_BONUS_MOBS", "LOOTING").change("DIG_SPEED", "EFFICIENCY").change("DURABILITY", "UNBREAKING").change("LOOT_BONUS_BLOCKS", "FORTUNE").change("ARROW_DAMAGE", "POWER").change("ARROW_KNOCKBACK", "PUNCH").change("ARROW_FIRE", "FLAME").change("ARROW_INFINITE", "INFINITY").change("LUCK", "LUCK_OF_THE_SEA").withKeyRename().change("SWEEPING", "SWEEPING_EDGE").build();
        final FieldRenameData enchantment_DATA = FieldRename.ENCHANTMENT_DATA;
        Objects.requireNonNull(enchantment_DATA);
        ENCHANTMENT_RENAME = enchantment_DATA::getReplacement;
        BIOME_DATA = FieldRenameData.Builder.newBuilder().forAllVersions().withKeyRename().change("NETHER", "NETHER_WASTES").change("TALL_BIRCH_FOREST", "OLD_GROWTH_BIRCH_FOREST").change("GIANT_TREE_TAIGA", "OLD_GROWTH_PINE_TAIGA").change("GIANT_SPRUCE_TAIGA", "OLD_GROWTH_SPRUCE_TAIGA").change("SNOWY_TUNDRA", "SNOWY_PLAINS").change("JUNGLE_EDGE", "SPARSE_JUNGLE").change("STONE_SHORE", "STONY_SHORE").change("MOUNTAINS", "WINDSWEPT_HILLS").change("WOODED_MOUNTAINS", "WINDSWEPT_FOREST").change("GRAVELLY_MOUNTAINS", "WINDSWEPT_GRAVELLY_HILLS").change("SHATTERED_SAVANNA", "WINDSWEPT_SAVANNA").change("WOODED_BADLANDS_PLATEAU", "WOODED_BADLANDS").build();
        final FieldRenameData biome_DATA = FieldRename.BIOME_DATA;
        Objects.requireNonNull(biome_DATA);
        BIOME_RENAME = biome_DATA::getReplacement;
        ENTITY_TYPE_DATA = FieldRenameData.Builder.newBuilder().forAllVersions().change("PIG_ZOMBIE", "ZOMBIFIED_PIGLIN").change("DROPPED_ITEM", "ITEM").change("LEASH_HITCH", "LEASH_KNOT").change("ENDER_SIGNAL", "EYE_OF_ENDER").change("POTION", "SPLASH_POTION").change("THROWN_EXP_BOTTLE", "EXPERIENCE_BOTTLE").change("PRIMED_TNT", "TNT").change("FIREWORK", "FIREWORK_ROCKET").change("MINECART_COMMAND", "COMMAND_BLOCK_MINECART").change("MINECART_CHEST", "CHEST_MINECART").change("MINECART_FURNACE", "FURNACE_MINECART").change("MINECART_TNT", "TNT_MINECART").change("MINECART_HOPPER", "HOPPER_MINECART").change("MINECART_MOB_SPAWNER", "SPAWNER_MINECART").change("MUSHROOM_COW", "MOOSHROOM").change("SNOWMAN", "SNOW_GOLEM").change("FISHING_HOOK", "FISHING_BOBBER").change("LIGHTNING", "LIGHTNING_BOLT").withKeyRename().change("XP_ORB", "EXPERIENCE_ORB").change("EYE_OF_ENDER_SIGNAL", "EYE_OF_ENDER").change("XP_BOTTLE", "EXPERIENCE_BOTTLE").change("FIREWORKS_ROCKET", "FIREWORK_ROCKET").change("EVOCATION_FANGS", "EVOKER_FANGS").change("EVOCATION_ILLAGER", "EVOKER").change("VINDICATION_ILLAGER", "VINDICATOR").change("ILLUSION_ILLAGER", "ILLUSIONER").change("COMMANDBLOCK_MINECART", "COMMAND_BLOCK_MINECART").change("SNOWMAN", "SNOW_GOLEM").change("VILLAGER_GOLEM", "IRON_GOLEM").change("ENDER_CRYSTAL", "END_CRYSTAL").change("ZOMBIE_PIGMAN", "ZOMBIFIED_PIGLIN").change("BOAT", "OAK_BOAT").change("CHEST_BOAT", "OAK_CHEST_BOAT").build();
        final FieldRenameData entity_TYPE_DATA = FieldRename.ENTITY_TYPE_DATA;
        Objects.requireNonNull(entity_TYPE_DATA);
        ENTITY_TYPE_RENAME = entity_TYPE_DATA::getReplacement;
        POTION_EFFECT_TYPE_DATA = FieldRenameData.Builder.newBuilder().forAllVersions().change("SLOW", "SLOWNESS").change("FAST_DIGGING", "HASTE").change("SLOW_DIGGING", "MINING_FATIGUE").change("INCREASE_DAMAGE", "STRENGTH").change("HEAL", "INSTANT_HEALTH").change("HARM", "INSTANT_DAMAGE").change("JUMP", "JUMP_BOOST").change("CONFUSION", "NAUSEA").change("DAMAGE_RESISTANCE", "RESISTANCE").build();
        POTION_TYPE_DATA = FieldRenameData.Builder.newBuilder().forAllVersions().change("JUMP", "LEAPING").change("SPEED", "SWIFTNESS").change("INSTANT_HEAL", "HEALING").change("INSTANT_DAMAGE", "HARMING").change("REGEN", "REGENERATION").build();
        MUSIC_INSTRUMENT_DATA = FieldRenameData.Builder.newBuilder().forAllVersions().change("PONDER", "PONDER_GOAT_HORN").change("SING", "SING_GOAT_HORN").change("SEEK", "SEEK_GOAT_HORN").change("FEEL", "FEEL_GOAT_HORN").change("ADMIRE", "ADMIRE_GOAT_HORN").change("CALL", "CALL_GOAT_HORN").change("YEARN", "YEARN_GOAT_HORN").change("DREAM", "DREAM_GOAT_HORN").build();
        PARTICLE_DATA = FieldRenameData.Builder.newBuilder().forAllVersions().change("EXPLOSION_NORMAL", "POOF").change("EXPLOSION_LARGE", "EXPLOSION").change("EXPLOSION_HUGE", "EXPLOSION_EMITTER").change("FIREWORKS_SPARK", "FIREWORK").change("WATER_BUBBLE", "BUBBLE").change("WATER_SPLASH", "SPLASH").change("WATER_WAKE", "FISHING").change("SUSPENDED", "UNDERWATER").change("SUSPENDED_DEPTH", "UNDERWATER").change("CRIT_MAGIC", "ENCHANTED_HIT").change("SMOKE_NORMAL", "SMOKE").change("SMOKE_LARGE", "LARGE_SMOKE").change("SPELL", "EFFECT").change("SPELL_INSTANT", "INSTANT_EFFECT").change("SPELL_MOB", "ENTITY_EFFECT").change("SPELL_WITCH", "WITCH").change("DRIP_WATER", "DRIPPING_WATER").change("DRIP_LAVA", "DRIPPING_LAVA").change("VILLAGER_ANGRY", "ANGRY_VILLAGER").change("VILLAGER_HAPPY", "HAPPY_VILLAGER").change("TOWN_AURA", "MYCELIUM").change("ENCHANTMENT_TABLE", "ENCHANT").change("REDSTONE", "DUST").change("SNOWBALL", "ITEM_SNOWBALL").change("SNOW_SHOVEL", "ITEM_SNOWBALL").change("SLIME", "ITEM_SLIME").change("ITEM_CRACK", "ITEM").change("BLOCK_CRACK", "BLOCK").change("BLOCK_DUST", "BLOCK").change("WATER_DROP", "RAIN").change("MOB_APPEARANCE", "ELDER_GUARDIAN").change("TOTEM", "TOTEM_OF_UNDYING").withKeyRename().change("GUST_EMITTER", "GUST_EMITTER_LARGE").build();
        final FieldRenameData particle_DATA = FieldRename.PARTICLE_DATA;
        Objects.requireNonNull(particle_DATA);
        PARTICLE_TYPE_RENAME = particle_DATA::getReplacement;
        LOOT_TABLES_DATA = FieldRenameData.Builder.newBuilder().forAllVersions().change("ZOMBIE_PIGMAN", "ZOMBIFIED_PIGLIN").build();
        ATTRIBUTE_DATA = FieldRenameData.Builder.newBuilder().forAllVersions().withKeyRename().change("HORSE.JUMP_STRENGTH", "JUMP_STRENGTH").change("GENERIC.MAX_HEALTH", "MAX_HEALTH").change("GENERIC.FOLLOW_RANGE", "FOLLOW_RANGE").change("GENERIC.KNOCKBACK_RESISTANCE", "KNOCKBACK_RESISTANCE").change("GENERIC.MOVEMENT_SPEED", "MOVEMENT_SPEED").change("GENERIC.FLYING_SPEED", "FLYING_SPEED").change("GENERIC.ATTACK_DAMAGE", "ATTACK_DAMAGE").change("GENERIC.ATTACK_KNOCKBACK", "ATTACK_KNOCKBACK").change("GENERIC.ATTACK_SPEED", "ATTACK_SPEED").change("GENERIC.ARMOR", "ARMOR").change("GENERIC.ARMOR_TOUGHNESS", "ARMOR_TOUGHNESS").change("GENERIC.FALL_DAMAGE_MULTIPLIER", "FALL_DAMAGE_MULTIPLIER").change("GENERIC.LUCK", "LUCK").change("GENERIC.MAX_ABSORPTION", "MAX_ABSORPTION").change("GENERIC.SAFE_FALL_DISTANCE", "SAFE_FALL_DISTANCE").change("GENERIC.SCALE", "SCALE").change("GENERIC.STEP_HEIGHT", "STEP_HEIGHT").change("GENERIC.GRAVITY", "GRAVITY").change("GENERIC.JUMP_STRENGTH", "JUMP_STRENGTH").change("GENERIC.BURNING_TIME", "BURNING_TIME").change("GENERIC.EXPLOSION_KNOCKBACK_RESISTANCE", "EXPLOSION_KNOCKBACK_RESISTANCE").change("GENERIC.MOVEMENT_EFFICIENCY", "MOVEMENT_EFFICIENCY").change("GENERIC.OXYGEN_BONUS", "OXYGEN_BONUS").change("GENERIC.WATER_MOVEMENT_EFFICIENCY", "WATER_MOVEMENT_EFFICIENCY").change("GENERIC.TEMPT_RANGE", "TEMPT_RANGE").change("PLAYER.BLOCK_INTERACTION_RANGE", "BLOCK_INTERACTION_RANGE").change("PLAYER.ENTITY_INTERACTION_RANGE", "ENTITY_INTERACTION_RANGE").change("PLAYER.BLOCK_BREAK_SPEED", "BLOCK_BREAK_SPEED").change("PLAYER.MINING_EFFICIENCY", "MINING_EFFICIENCY").change("PLAYER.SNEAKING_SPEED", "SNEAKING_SPEED").change("PLAYER.SUBMERGED_MINING_SPEED", "SUBMERGED_MINING_SPEED").change("PLAYER.SWEEPING_DAMAGE_RATIO", "SWEEPING_DAMAGE_RATIO").change("ZOMBIE.SPAWN_REINFORCEMENTS", "SPAWN_REINFORCEMENTS").build();
        final FieldRenameData attribute_DATA = FieldRename.ATTRIBUTE_DATA;
        Objects.requireNonNull(attribute_DATA);
        ATTRIBUTE_RENAME = attribute_DATA::getReplacement;
        MAP_CURSOR_TYPE_DATA = FieldRenameData.Builder.newBuilder().forVersionsBefore(ApiVersion.FIELD_NAME_PARITY).change("RED_MARKER", "TARGET_POINT").forAllVersions().change("WHITE_POINTER", "PLAYER").change("GREEN_POINTER", "FRAME").change("RED_POINTER", "RED_MARKER").change("BLUE_POINTER", "BLUE_MARKER").change("WHITE_CROSS", "TARGET_X").change("WHITE_CIRCLE", "PLAYER_OFF_MAP").change("SMALL_WHITE_CIRCLE", "PLAYER_OFF_LIMITS").change("TEMPLE", "MONUMENT").change("DESERT_VILLAGE", "VILLAGE_DESERT").change("PLAINS_VILLAGE", "VILLAGE_PLAINS").change("SAVANNA_VILLAGE", "VILLAGE_SAVANNA").change("SNOWY_VILLAGE", "VILLAGE_SNOWY").change("TAIGA_VILLAGE", "VILLAGE_TAIGA").build();
        ITEM_FLAG_DATA = FieldRenameData.Builder.newBuilder().forAllVersions().change("HIDE_POTION_EFFECTS", "HIDE_ADDITIONAL_TOOLTIP").change("HIDE_ITEM_SPECIFICS", "HIDE_ADDITIONAL_TOOLTIP").build();
        SOUND_DATA = FieldRenameData.Builder.newBuilder().forAllVersions().change("ENTITY_LEASH_KNOT_PLACE", "ITEM_LEAD_TIED").change("ENTITY_LEASH_KNOT_BREAK", "ITEM_LEAD_BREAK").build();
        ITEM_TYPE_DATA = FieldRenameData.Builder.newBuilder().forAllVersions().change("CHAIN", "IRON_CHAIN").build();
        BLOCK_TYPE_DATA = FieldRename.ITEM_TYPE_DATA;
    }
}
