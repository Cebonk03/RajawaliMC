// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.keys.tags;

import io.papermc.paper.registry.RegistryKey;
import net.kyori.adventure.key.Key;
import org.bukkit.block.Biome;
import io.papermc.paper.registry.tag.TagKey;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;

@NullMarked
@GeneratedClass
public final class BiomeTagKeys
{
    public static final TagKey<Biome> ALLOWS_SURFACE_SLIME_SPAWNS;
    public static final TagKey<Biome> ALLOWS_TROPICAL_FISH_SPAWNS_AT_ANY_HEIGHT;
    public static final TagKey<Biome> HAS_STRUCTURE_ANCIENT_CITY;
    public static final TagKey<Biome> HAS_STRUCTURE_BASTION_REMNANT;
    public static final TagKey<Biome> HAS_STRUCTURE_BURIED_TREASURE;
    public static final TagKey<Biome> HAS_STRUCTURE_DESERT_PYRAMID;
    public static final TagKey<Biome> HAS_STRUCTURE_END_CITY;
    public static final TagKey<Biome> HAS_STRUCTURE_IGLOO;
    public static final TagKey<Biome> HAS_STRUCTURE_JUNGLE_TEMPLE;
    public static final TagKey<Biome> HAS_STRUCTURE_MINESHAFT;
    public static final TagKey<Biome> HAS_STRUCTURE_MINESHAFT_MESA;
    public static final TagKey<Biome> HAS_STRUCTURE_NETHER_FORTRESS;
    public static final TagKey<Biome> HAS_STRUCTURE_NETHER_FOSSIL;
    public static final TagKey<Biome> HAS_STRUCTURE_OCEAN_MONUMENT;
    public static final TagKey<Biome> HAS_STRUCTURE_OCEAN_RUIN_COLD;
    public static final TagKey<Biome> HAS_STRUCTURE_OCEAN_RUIN_WARM;
    public static final TagKey<Biome> HAS_STRUCTURE_PILLAGER_OUTPOST;
    public static final TagKey<Biome> HAS_STRUCTURE_RUINED_PORTAL_DESERT;
    public static final TagKey<Biome> HAS_STRUCTURE_RUINED_PORTAL_JUNGLE;
    public static final TagKey<Biome> HAS_STRUCTURE_RUINED_PORTAL_MOUNTAIN;
    public static final TagKey<Biome> HAS_STRUCTURE_RUINED_PORTAL_NETHER;
    public static final TagKey<Biome> HAS_STRUCTURE_RUINED_PORTAL_OCEAN;
    public static final TagKey<Biome> HAS_STRUCTURE_RUINED_PORTAL_STANDARD;
    public static final TagKey<Biome> HAS_STRUCTURE_RUINED_PORTAL_SWAMP;
    public static final TagKey<Biome> HAS_STRUCTURE_SHIPWRECK;
    public static final TagKey<Biome> HAS_STRUCTURE_SHIPWRECK_BEACHED;
    public static final TagKey<Biome> HAS_STRUCTURE_STRONGHOLD;
    public static final TagKey<Biome> HAS_STRUCTURE_SWAMP_HUT;
    public static final TagKey<Biome> HAS_STRUCTURE_TRAIL_RUINS;
    public static final TagKey<Biome> HAS_STRUCTURE_TRIAL_CHAMBERS;
    public static final TagKey<Biome> HAS_STRUCTURE_VILLAGE_DESERT;
    public static final TagKey<Biome> HAS_STRUCTURE_VILLAGE_PLAINS;
    public static final TagKey<Biome> HAS_STRUCTURE_VILLAGE_SAVANNA;
    public static final TagKey<Biome> HAS_STRUCTURE_VILLAGE_SNOWY;
    public static final TagKey<Biome> HAS_STRUCTURE_VILLAGE_TAIGA;
    public static final TagKey<Biome> HAS_STRUCTURE_WOODLAND_MANSION;
    public static final TagKey<Biome> IS_BADLANDS;
    public static final TagKey<Biome> IS_BEACH;
    public static final TagKey<Biome> IS_DEEP_OCEAN;
    public static final TagKey<Biome> IS_END;
    public static final TagKey<Biome> IS_FOREST;
    public static final TagKey<Biome> IS_HILL;
    public static final TagKey<Biome> IS_JUNGLE;
    public static final TagKey<Biome> IS_MOUNTAIN;
    public static final TagKey<Biome> IS_NETHER;
    public static final TagKey<Biome> IS_OCEAN;
    public static final TagKey<Biome> IS_OVERWORLD;
    public static final TagKey<Biome> IS_RIVER;
    public static final TagKey<Biome> IS_SAVANNA;
    public static final TagKey<Biome> IS_TAIGA;
    public static final TagKey<Biome> MINESHAFT_BLOCKING;
    public static final TagKey<Biome> MORE_FREQUENT_DROWNED_SPAWNS;
    public static final TagKey<Biome> POLAR_BEARS_SPAWN_ON_ALTERNATE_BLOCKS;
    public static final TagKey<Biome> PRODUCES_CORALS_FROM_BONEMEAL;
    public static final TagKey<Biome> REDUCE_WATER_AMBIENT_SPAWNS;
    public static final TagKey<Biome> REQUIRED_OCEAN_MONUMENT_SURROUNDING;
    public static final TagKey<Biome> SPAWNS_COLD_VARIANT_FARM_ANIMALS;
    public static final TagKey<Biome> SPAWNS_COLD_VARIANT_FROGS;
    public static final TagKey<Biome> SPAWNS_CORAL_VARIANT_ZOMBIE_NAUTILUS;
    public static final TagKey<Biome> SPAWNS_GOLD_RABBITS;
    public static final TagKey<Biome> SPAWNS_SNOW_FOXES;
    public static final TagKey<Biome> SPAWNS_WARM_VARIANT_FARM_ANIMALS;
    public static final TagKey<Biome> SPAWNS_WARM_VARIANT_FROGS;
    public static final TagKey<Biome> SPAWNS_WHITE_RABBITS;
    public static final TagKey<Biome> STRONGHOLD_BIASED_TO;
    public static final TagKey<Biome> WATER_ON_MAP_OUTLINES;
    public static final TagKey<Biome> WITHOUT_WANDERING_TRADER_SPAWNS;
    public static final TagKey<Biome> WITHOUT_ZOMBIE_SIEGES;
    
    private BiomeTagKeys() {
    }
    
    public static TagKey<Biome> create(final Key key) {
        return TagKey.create(RegistryKey.BIOME, key);
    }
    
    static {
        ALLOWS_SURFACE_SLIME_SPAWNS = create(Key.key("allows_surface_slime_spawns"));
        ALLOWS_TROPICAL_FISH_SPAWNS_AT_ANY_HEIGHT = create(Key.key("allows_tropical_fish_spawns_at_any_height"));
        HAS_STRUCTURE_ANCIENT_CITY = create(Key.key("has_structure/ancient_city"));
        HAS_STRUCTURE_BASTION_REMNANT = create(Key.key("has_structure/bastion_remnant"));
        HAS_STRUCTURE_BURIED_TREASURE = create(Key.key("has_structure/buried_treasure"));
        HAS_STRUCTURE_DESERT_PYRAMID = create(Key.key("has_structure/desert_pyramid"));
        HAS_STRUCTURE_END_CITY = create(Key.key("has_structure/end_city"));
        HAS_STRUCTURE_IGLOO = create(Key.key("has_structure/igloo"));
        HAS_STRUCTURE_JUNGLE_TEMPLE = create(Key.key("has_structure/jungle_temple"));
        HAS_STRUCTURE_MINESHAFT = create(Key.key("has_structure/mineshaft"));
        HAS_STRUCTURE_MINESHAFT_MESA = create(Key.key("has_structure/mineshaft_mesa"));
        HAS_STRUCTURE_NETHER_FORTRESS = create(Key.key("has_structure/nether_fortress"));
        HAS_STRUCTURE_NETHER_FOSSIL = create(Key.key("has_structure/nether_fossil"));
        HAS_STRUCTURE_OCEAN_MONUMENT = create(Key.key("has_structure/ocean_monument"));
        HAS_STRUCTURE_OCEAN_RUIN_COLD = create(Key.key("has_structure/ocean_ruin_cold"));
        HAS_STRUCTURE_OCEAN_RUIN_WARM = create(Key.key("has_structure/ocean_ruin_warm"));
        HAS_STRUCTURE_PILLAGER_OUTPOST = create(Key.key("has_structure/pillager_outpost"));
        HAS_STRUCTURE_RUINED_PORTAL_DESERT = create(Key.key("has_structure/ruined_portal_desert"));
        HAS_STRUCTURE_RUINED_PORTAL_JUNGLE = create(Key.key("has_structure/ruined_portal_jungle"));
        HAS_STRUCTURE_RUINED_PORTAL_MOUNTAIN = create(Key.key("has_structure/ruined_portal_mountain"));
        HAS_STRUCTURE_RUINED_PORTAL_NETHER = create(Key.key("has_structure/ruined_portal_nether"));
        HAS_STRUCTURE_RUINED_PORTAL_OCEAN = create(Key.key("has_structure/ruined_portal_ocean"));
        HAS_STRUCTURE_RUINED_PORTAL_STANDARD = create(Key.key("has_structure/ruined_portal_standard"));
        HAS_STRUCTURE_RUINED_PORTAL_SWAMP = create(Key.key("has_structure/ruined_portal_swamp"));
        HAS_STRUCTURE_SHIPWRECK = create(Key.key("has_structure/shipwreck"));
        HAS_STRUCTURE_SHIPWRECK_BEACHED = create(Key.key("has_structure/shipwreck_beached"));
        HAS_STRUCTURE_STRONGHOLD = create(Key.key("has_structure/stronghold"));
        HAS_STRUCTURE_SWAMP_HUT = create(Key.key("has_structure/swamp_hut"));
        HAS_STRUCTURE_TRAIL_RUINS = create(Key.key("has_structure/trail_ruins"));
        HAS_STRUCTURE_TRIAL_CHAMBERS = create(Key.key("has_structure/trial_chambers"));
        HAS_STRUCTURE_VILLAGE_DESERT = create(Key.key("has_structure/village_desert"));
        HAS_STRUCTURE_VILLAGE_PLAINS = create(Key.key("has_structure/village_plains"));
        HAS_STRUCTURE_VILLAGE_SAVANNA = create(Key.key("has_structure/village_savanna"));
        HAS_STRUCTURE_VILLAGE_SNOWY = create(Key.key("has_structure/village_snowy"));
        HAS_STRUCTURE_VILLAGE_TAIGA = create(Key.key("has_structure/village_taiga"));
        HAS_STRUCTURE_WOODLAND_MANSION = create(Key.key("has_structure/woodland_mansion"));
        IS_BADLANDS = create(Key.key("is_badlands"));
        IS_BEACH = create(Key.key("is_beach"));
        IS_DEEP_OCEAN = create(Key.key("is_deep_ocean"));
        IS_END = create(Key.key("is_end"));
        IS_FOREST = create(Key.key("is_forest"));
        IS_HILL = create(Key.key("is_hill"));
        IS_JUNGLE = create(Key.key("is_jungle"));
        IS_MOUNTAIN = create(Key.key("is_mountain"));
        IS_NETHER = create(Key.key("is_nether"));
        IS_OCEAN = create(Key.key("is_ocean"));
        IS_OVERWORLD = create(Key.key("is_overworld"));
        IS_RIVER = create(Key.key("is_river"));
        IS_SAVANNA = create(Key.key("is_savanna"));
        IS_TAIGA = create(Key.key("is_taiga"));
        MINESHAFT_BLOCKING = create(Key.key("mineshaft_blocking"));
        MORE_FREQUENT_DROWNED_SPAWNS = create(Key.key("more_frequent_drowned_spawns"));
        POLAR_BEARS_SPAWN_ON_ALTERNATE_BLOCKS = create(Key.key("polar_bears_spawn_on_alternate_blocks"));
        PRODUCES_CORALS_FROM_BONEMEAL = create(Key.key("produces_corals_from_bonemeal"));
        REDUCE_WATER_AMBIENT_SPAWNS = create(Key.key("reduce_water_ambient_spawns"));
        REQUIRED_OCEAN_MONUMENT_SURROUNDING = create(Key.key("required_ocean_monument_surrounding"));
        SPAWNS_COLD_VARIANT_FARM_ANIMALS = create(Key.key("spawns_cold_variant_farm_animals"));
        SPAWNS_COLD_VARIANT_FROGS = create(Key.key("spawns_cold_variant_frogs"));
        SPAWNS_CORAL_VARIANT_ZOMBIE_NAUTILUS = create(Key.key("spawns_coral_variant_zombie_nautilus"));
        SPAWNS_GOLD_RABBITS = create(Key.key("spawns_gold_rabbits"));
        SPAWNS_SNOW_FOXES = create(Key.key("spawns_snow_foxes"));
        SPAWNS_WARM_VARIANT_FARM_ANIMALS = create(Key.key("spawns_warm_variant_farm_animals"));
        SPAWNS_WARM_VARIANT_FROGS = create(Key.key("spawns_warm_variant_frogs"));
        SPAWNS_WHITE_RABBITS = create(Key.key("spawns_white_rabbits"));
        STRONGHOLD_BIASED_TO = create(Key.key("stronghold_biased_to"));
        WATER_ON_MAP_OUTLINES = create(Key.key("water_on_map_outlines"));
        WITHOUT_WANDERING_TRADER_SPAWNS = create(Key.key("without_wandering_trader_spawns"));
        WITHOUT_ZOMBIE_SIEGES = create(Key.key("without_zombie_sieges"));
    }
}
