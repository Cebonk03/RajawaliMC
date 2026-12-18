// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.biome;

import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;

public abstract class Biomes
{
    public static final ResourceKey<Biome> THE_VOID;
    public static final ResourceKey<Biome> PLAINS;
    public static final ResourceKey<Biome> SUNFLOWER_PLAINS;
    public static final ResourceKey<Biome> SNOWY_PLAINS;
    public static final ResourceKey<Biome> ICE_SPIKES;
    public static final ResourceKey<Biome> DESERT;
    public static final ResourceKey<Biome> SWAMP;
    public static final ResourceKey<Biome> MANGROVE_SWAMP;
    public static final ResourceKey<Biome> FOREST;
    public static final ResourceKey<Biome> FLOWER_FOREST;
    public static final ResourceKey<Biome> BIRCH_FOREST;
    public static final ResourceKey<Biome> DARK_FOREST;
    public static final ResourceKey<Biome> PALE_GARDEN;
    public static final ResourceKey<Biome> OLD_GROWTH_BIRCH_FOREST;
    public static final ResourceKey<Biome> OLD_GROWTH_PINE_TAIGA;
    public static final ResourceKey<Biome> OLD_GROWTH_SPRUCE_TAIGA;
    public static final ResourceKey<Biome> TAIGA;
    public static final ResourceKey<Biome> SNOWY_TAIGA;
    public static final ResourceKey<Biome> SAVANNA;
    public static final ResourceKey<Biome> SAVANNA_PLATEAU;
    public static final ResourceKey<Biome> WINDSWEPT_HILLS;
    public static final ResourceKey<Biome> WINDSWEPT_GRAVELLY_HILLS;
    public static final ResourceKey<Biome> WINDSWEPT_FOREST;
    public static final ResourceKey<Biome> WINDSWEPT_SAVANNA;
    public static final ResourceKey<Biome> JUNGLE;
    public static final ResourceKey<Biome> SPARSE_JUNGLE;
    public static final ResourceKey<Biome> BAMBOO_JUNGLE;
    public static final ResourceKey<Biome> BADLANDS;
    public static final ResourceKey<Biome> ERODED_BADLANDS;
    public static final ResourceKey<Biome> WOODED_BADLANDS;
    public static final ResourceKey<Biome> MEADOW;
    public static final ResourceKey<Biome> CHERRY_GROVE;
    public static final ResourceKey<Biome> GROVE;
    public static final ResourceKey<Biome> SNOWY_SLOPES;
    public static final ResourceKey<Biome> FROZEN_PEAKS;
    public static final ResourceKey<Biome> JAGGED_PEAKS;
    public static final ResourceKey<Biome> STONY_PEAKS;
    public static final ResourceKey<Biome> RIVER;
    public static final ResourceKey<Biome> FROZEN_RIVER;
    public static final ResourceKey<Biome> BEACH;
    public static final ResourceKey<Biome> SNOWY_BEACH;
    public static final ResourceKey<Biome> STONY_SHORE;
    public static final ResourceKey<Biome> WARM_OCEAN;
    public static final ResourceKey<Biome> LUKEWARM_OCEAN;
    public static final ResourceKey<Biome> DEEP_LUKEWARM_OCEAN;
    public static final ResourceKey<Biome> OCEAN;
    public static final ResourceKey<Biome> DEEP_OCEAN;
    public static final ResourceKey<Biome> COLD_OCEAN;
    public static final ResourceKey<Biome> DEEP_COLD_OCEAN;
    public static final ResourceKey<Biome> FROZEN_OCEAN;
    public static final ResourceKey<Biome> DEEP_FROZEN_OCEAN;
    public static final ResourceKey<Biome> MUSHROOM_FIELDS;
    public static final ResourceKey<Biome> DRIPSTONE_CAVES;
    public static final ResourceKey<Biome> LUSH_CAVES;
    public static final ResourceKey<Biome> DEEP_DARK;
    public static final ResourceKey<Biome> NETHER_WASTES;
    public static final ResourceKey<Biome> WARPED_FOREST;
    public static final ResourceKey<Biome> CRIMSON_FOREST;
    public static final ResourceKey<Biome> SOUL_SAND_VALLEY;
    public static final ResourceKey<Biome> BASALT_DELTAS;
    public static final ResourceKey<Biome> THE_END;
    public static final ResourceKey<Biome> END_HIGHLANDS;
    public static final ResourceKey<Biome> END_MIDLANDS;
    public static final ResourceKey<Biome> SMALL_END_ISLANDS;
    public static final ResourceKey<Biome> END_BARRENS;
    
    private static ResourceKey<Biome> register(final String key) {
        return ResourceKey.create((ResourceKey<? extends Registry<Biome>>)Registries.BIOME, Identifier.withDefaultNamespace(key));
    }
    
    static {
        THE_VOID = register("the_void");
        PLAINS = register("plains");
        SUNFLOWER_PLAINS = register("sunflower_plains");
        SNOWY_PLAINS = register("snowy_plains");
        ICE_SPIKES = register("ice_spikes");
        DESERT = register("desert");
        SWAMP = register("swamp");
        MANGROVE_SWAMP = register("mangrove_swamp");
        FOREST = register("forest");
        FLOWER_FOREST = register("flower_forest");
        BIRCH_FOREST = register("birch_forest");
        DARK_FOREST = register("dark_forest");
        PALE_GARDEN = register("pale_garden");
        OLD_GROWTH_BIRCH_FOREST = register("old_growth_birch_forest");
        OLD_GROWTH_PINE_TAIGA = register("old_growth_pine_taiga");
        OLD_GROWTH_SPRUCE_TAIGA = register("old_growth_spruce_taiga");
        TAIGA = register("taiga");
        SNOWY_TAIGA = register("snowy_taiga");
        SAVANNA = register("savanna");
        SAVANNA_PLATEAU = register("savanna_plateau");
        WINDSWEPT_HILLS = register("windswept_hills");
        WINDSWEPT_GRAVELLY_HILLS = register("windswept_gravelly_hills");
        WINDSWEPT_FOREST = register("windswept_forest");
        WINDSWEPT_SAVANNA = register("windswept_savanna");
        JUNGLE = register("jungle");
        SPARSE_JUNGLE = register("sparse_jungle");
        BAMBOO_JUNGLE = register("bamboo_jungle");
        BADLANDS = register("badlands");
        ERODED_BADLANDS = register("eroded_badlands");
        WOODED_BADLANDS = register("wooded_badlands");
        MEADOW = register("meadow");
        CHERRY_GROVE = register("cherry_grove");
        GROVE = register("grove");
        SNOWY_SLOPES = register("snowy_slopes");
        FROZEN_PEAKS = register("frozen_peaks");
        JAGGED_PEAKS = register("jagged_peaks");
        STONY_PEAKS = register("stony_peaks");
        RIVER = register("river");
        FROZEN_RIVER = register("frozen_river");
        BEACH = register("beach");
        SNOWY_BEACH = register("snowy_beach");
        STONY_SHORE = register("stony_shore");
        WARM_OCEAN = register("warm_ocean");
        LUKEWARM_OCEAN = register("lukewarm_ocean");
        DEEP_LUKEWARM_OCEAN = register("deep_lukewarm_ocean");
        OCEAN = register("ocean");
        DEEP_OCEAN = register("deep_ocean");
        COLD_OCEAN = register("cold_ocean");
        DEEP_COLD_OCEAN = register("deep_cold_ocean");
        FROZEN_OCEAN = register("frozen_ocean");
        DEEP_FROZEN_OCEAN = register("deep_frozen_ocean");
        MUSHROOM_FIELDS = register("mushroom_fields");
        DRIPSTONE_CAVES = register("dripstone_caves");
        LUSH_CAVES = register("lush_caves");
        DEEP_DARK = register("deep_dark");
        NETHER_WASTES = register("nether_wastes");
        WARPED_FOREST = register("warped_forest");
        CRIMSON_FOREST = register("crimson_forest");
        SOUL_SAND_VALLEY = register("soul_sand_valley");
        BASALT_DELTAS = register("basalt_deltas");
        THE_END = register("the_end");
        END_HIGHLANDS = register("end_highlands");
        END_MIDLANDS = register("end_midlands");
        SMALL_END_ISLANDS = register("small_end_islands");
        END_BARRENS = register("end_barrens");
    }
}
