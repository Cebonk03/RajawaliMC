// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.tags;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.biome.Biome;

public class BiomeTags
{
    public static final TagKey<Biome> IS_DEEP_OCEAN;
    public static final TagKey<Biome> IS_OCEAN;
    public static final TagKey<Biome> IS_BEACH;
    public static final TagKey<Biome> IS_RIVER;
    public static final TagKey<Biome> IS_MOUNTAIN;
    public static final TagKey<Biome> IS_BADLANDS;
    public static final TagKey<Biome> IS_HILL;
    public static final TagKey<Biome> IS_TAIGA;
    public static final TagKey<Biome> IS_JUNGLE;
    public static final TagKey<Biome> IS_FOREST;
    public static final TagKey<Biome> IS_SAVANNA;
    public static final TagKey<Biome> IS_OVERWORLD;
    public static final TagKey<Biome> IS_NETHER;
    public static final TagKey<Biome> IS_END;
    public static final TagKey<Biome> STRONGHOLD_BIASED_TO;
    public static final TagKey<Biome> HAS_BURIED_TREASURE;
    public static final TagKey<Biome> HAS_DESERT_PYRAMID;
    public static final TagKey<Biome> HAS_IGLOO;
    public static final TagKey<Biome> HAS_JUNGLE_TEMPLE;
    public static final TagKey<Biome> HAS_MINESHAFT;
    public static final TagKey<Biome> HAS_MINESHAFT_MESA;
    public static final TagKey<Biome> HAS_OCEAN_MONUMENT;
    public static final TagKey<Biome> HAS_OCEAN_RUIN_COLD;
    public static final TagKey<Biome> HAS_OCEAN_RUIN_WARM;
    public static final TagKey<Biome> HAS_PILLAGER_OUTPOST;
    public static final TagKey<Biome> HAS_RUINED_PORTAL_DESERT;
    public static final TagKey<Biome> HAS_RUINED_PORTAL_JUNGLE;
    public static final TagKey<Biome> HAS_RUINED_PORTAL_OCEAN;
    public static final TagKey<Biome> HAS_RUINED_PORTAL_SWAMP;
    public static final TagKey<Biome> HAS_RUINED_PORTAL_MOUNTAIN;
    public static final TagKey<Biome> HAS_RUINED_PORTAL_STANDARD;
    public static final TagKey<Biome> HAS_SHIPWRECK_BEACHED;
    public static final TagKey<Biome> HAS_SHIPWRECK;
    public static final TagKey<Biome> HAS_STRONGHOLD;
    public static final TagKey<Biome> HAS_TRIAL_CHAMBERS;
    public static final TagKey<Biome> HAS_SWAMP_HUT;
    public static final TagKey<Biome> HAS_VILLAGE_DESERT;
    public static final TagKey<Biome> HAS_VILLAGE_PLAINS;
    public static final TagKey<Biome> HAS_VILLAGE_SAVANNA;
    public static final TagKey<Biome> HAS_VILLAGE_SNOWY;
    public static final TagKey<Biome> HAS_VILLAGE_TAIGA;
    public static final TagKey<Biome> HAS_TRAIL_RUINS;
    public static final TagKey<Biome> HAS_WOODLAND_MANSION;
    public static final TagKey<Biome> HAS_NETHER_FORTRESS;
    public static final TagKey<Biome> HAS_NETHER_FOSSIL;
    public static final TagKey<Biome> HAS_BASTION_REMNANT;
    public static final TagKey<Biome> HAS_ANCIENT_CITY;
    public static final TagKey<Biome> HAS_RUINED_PORTAL_NETHER;
    public static final TagKey<Biome> HAS_END_CITY;
    public static final TagKey<Biome> REQUIRED_OCEAN_MONUMENT_SURROUNDING;
    public static final TagKey<Biome> MINESHAFT_BLOCKING;
    public static final TagKey<Biome> WATER_ON_MAP_OUTLINES;
    public static final TagKey<Biome> PRODUCES_CORALS_FROM_BONEMEAL;
    public static final TagKey<Biome> WITHOUT_ZOMBIE_SIEGES;
    public static final TagKey<Biome> WITHOUT_WANDERING_TRADER_SPAWNS;
    public static final TagKey<Biome> SPAWNS_COLD_VARIANT_FROGS;
    public static final TagKey<Biome> SPAWNS_WARM_VARIANT_FROGS;
    public static final TagKey<Biome> SPAWNS_COLD_VARIANT_FARM_ANIMALS;
    public static final TagKey<Biome> SPAWNS_WARM_VARIANT_FARM_ANIMALS;
    public static final TagKey<Biome> SPAWNS_GOLD_RABBITS;
    public static final TagKey<Biome> SPAWNS_WHITE_RABBITS;
    public static final TagKey<Biome> REDUCED_WATER_AMBIENT_SPAWNS;
    public static final TagKey<Biome> ALLOWS_TROPICAL_FISH_SPAWNS_AT_ANY_HEIGHT;
    public static final TagKey<Biome> POLAR_BEARS_SPAWN_ON_ALTERNATE_BLOCKS;
    public static final TagKey<Biome> MORE_FREQUENT_DROWNED_SPAWNS;
    public static final TagKey<Biome> ALLOWS_SURFACE_SLIME_SPAWNS;
    public static final TagKey<Biome> SPAWNS_SNOW_FOXES;
    public static final TagKey<Biome> SPAWNS_CORAL_VARIANT_ZOMBIE_NAUTILUS;
    
    private BiomeTags() {
    }
    
    private static TagKey<Biome> create(final String name) {
        return TagKey.create((ResourceKey<? extends Registry<Biome>>)Registries.BIOME, Identifier.withDefaultNamespace(name));
    }
    
    static {
        IS_DEEP_OCEAN = create("is_deep_ocean");
        IS_OCEAN = create("is_ocean");
        IS_BEACH = create("is_beach");
        IS_RIVER = create("is_river");
        IS_MOUNTAIN = create("is_mountain");
        IS_BADLANDS = create("is_badlands");
        IS_HILL = create("is_hill");
        IS_TAIGA = create("is_taiga");
        IS_JUNGLE = create("is_jungle");
        IS_FOREST = create("is_forest");
        IS_SAVANNA = create("is_savanna");
        IS_OVERWORLD = create("is_overworld");
        IS_NETHER = create("is_nether");
        IS_END = create("is_end");
        STRONGHOLD_BIASED_TO = create("stronghold_biased_to");
        HAS_BURIED_TREASURE = create("has_structure/buried_treasure");
        HAS_DESERT_PYRAMID = create("has_structure/desert_pyramid");
        HAS_IGLOO = create("has_structure/igloo");
        HAS_JUNGLE_TEMPLE = create("has_structure/jungle_temple");
        HAS_MINESHAFT = create("has_structure/mineshaft");
        HAS_MINESHAFT_MESA = create("has_structure/mineshaft_mesa");
        HAS_OCEAN_MONUMENT = create("has_structure/ocean_monument");
        HAS_OCEAN_RUIN_COLD = create("has_structure/ocean_ruin_cold");
        HAS_OCEAN_RUIN_WARM = create("has_structure/ocean_ruin_warm");
        HAS_PILLAGER_OUTPOST = create("has_structure/pillager_outpost");
        HAS_RUINED_PORTAL_DESERT = create("has_structure/ruined_portal_desert");
        HAS_RUINED_PORTAL_JUNGLE = create("has_structure/ruined_portal_jungle");
        HAS_RUINED_PORTAL_OCEAN = create("has_structure/ruined_portal_ocean");
        HAS_RUINED_PORTAL_SWAMP = create("has_structure/ruined_portal_swamp");
        HAS_RUINED_PORTAL_MOUNTAIN = create("has_structure/ruined_portal_mountain");
        HAS_RUINED_PORTAL_STANDARD = create("has_structure/ruined_portal_standard");
        HAS_SHIPWRECK_BEACHED = create("has_structure/shipwreck_beached");
        HAS_SHIPWRECK = create("has_structure/shipwreck");
        HAS_STRONGHOLD = create("has_structure/stronghold");
        HAS_TRIAL_CHAMBERS = create("has_structure/trial_chambers");
        HAS_SWAMP_HUT = create("has_structure/swamp_hut");
        HAS_VILLAGE_DESERT = create("has_structure/village_desert");
        HAS_VILLAGE_PLAINS = create("has_structure/village_plains");
        HAS_VILLAGE_SAVANNA = create("has_structure/village_savanna");
        HAS_VILLAGE_SNOWY = create("has_structure/village_snowy");
        HAS_VILLAGE_TAIGA = create("has_structure/village_taiga");
        HAS_TRAIL_RUINS = create("has_structure/trail_ruins");
        HAS_WOODLAND_MANSION = create("has_structure/woodland_mansion");
        HAS_NETHER_FORTRESS = create("has_structure/nether_fortress");
        HAS_NETHER_FOSSIL = create("has_structure/nether_fossil");
        HAS_BASTION_REMNANT = create("has_structure/bastion_remnant");
        HAS_ANCIENT_CITY = create("has_structure/ancient_city");
        HAS_RUINED_PORTAL_NETHER = create("has_structure/ruined_portal_nether");
        HAS_END_CITY = create("has_structure/end_city");
        REQUIRED_OCEAN_MONUMENT_SURROUNDING = create("required_ocean_monument_surrounding");
        MINESHAFT_BLOCKING = create("mineshaft_blocking");
        WATER_ON_MAP_OUTLINES = create("water_on_map_outlines");
        PRODUCES_CORALS_FROM_BONEMEAL = create("produces_corals_from_bonemeal");
        WITHOUT_ZOMBIE_SIEGES = create("without_zombie_sieges");
        WITHOUT_WANDERING_TRADER_SPAWNS = create("without_wandering_trader_spawns");
        SPAWNS_COLD_VARIANT_FROGS = create("spawns_cold_variant_frogs");
        SPAWNS_WARM_VARIANT_FROGS = create("spawns_warm_variant_frogs");
        SPAWNS_COLD_VARIANT_FARM_ANIMALS = create("spawns_cold_variant_farm_animals");
        SPAWNS_WARM_VARIANT_FARM_ANIMALS = create("spawns_warm_variant_farm_animals");
        SPAWNS_GOLD_RABBITS = create("spawns_gold_rabbits");
        SPAWNS_WHITE_RABBITS = create("spawns_white_rabbits");
        REDUCED_WATER_AMBIENT_SPAWNS = create("reduce_water_ambient_spawns");
        ALLOWS_TROPICAL_FISH_SPAWNS_AT_ANY_HEIGHT = create("allows_tropical_fish_spawns_at_any_height");
        POLAR_BEARS_SPAWN_ON_ALTERNATE_BLOCKS = create("polar_bears_spawn_on_alternate_blocks");
        MORE_FREQUENT_DROWNED_SPAWNS = create("more_frequent_drowned_spawns");
        ALLOWS_SURFACE_SLIME_SPAWNS = create("allows_surface_slime_spawns");
        SPAWNS_SNOW_FOXES = create("spawns_snow_foxes");
        SPAWNS_CORAL_VARIANT_ZOMBIE_NAUTILUS = create("spawns_coral_variant_zombie_nautilus");
    }
}
