// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.keys;

import io.papermc.paper.registry.RegistryKey;
import net.kyori.adventure.key.Key;
import org.bukkit.block.Biome;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;

@NullMarked
@GeneratedClass
public final class BiomeKeys
{
    public static final TypedKey<Biome> BADLANDS;
    public static final TypedKey<Biome> BAMBOO_JUNGLE;
    public static final TypedKey<Biome> BASALT_DELTAS;
    public static final TypedKey<Biome> BEACH;
    public static final TypedKey<Biome> BIRCH_FOREST;
    public static final TypedKey<Biome> CHERRY_GROVE;
    public static final TypedKey<Biome> COLD_OCEAN;
    public static final TypedKey<Biome> CRIMSON_FOREST;
    public static final TypedKey<Biome> DARK_FOREST;
    public static final TypedKey<Biome> DEEP_COLD_OCEAN;
    public static final TypedKey<Biome> DEEP_DARK;
    public static final TypedKey<Biome> DEEP_FROZEN_OCEAN;
    public static final TypedKey<Biome> DEEP_LUKEWARM_OCEAN;
    public static final TypedKey<Biome> DEEP_OCEAN;
    public static final TypedKey<Biome> DESERT;
    public static final TypedKey<Biome> DRIPSTONE_CAVES;
    public static final TypedKey<Biome> END_BARRENS;
    public static final TypedKey<Biome> END_HIGHLANDS;
    public static final TypedKey<Biome> END_MIDLANDS;
    public static final TypedKey<Biome> ERODED_BADLANDS;
    public static final TypedKey<Biome> FLOWER_FOREST;
    public static final TypedKey<Biome> FOREST;
    public static final TypedKey<Biome> FROZEN_OCEAN;
    public static final TypedKey<Biome> FROZEN_PEAKS;
    public static final TypedKey<Biome> FROZEN_RIVER;
    public static final TypedKey<Biome> GROVE;
    public static final TypedKey<Biome> ICE_SPIKES;
    public static final TypedKey<Biome> JAGGED_PEAKS;
    public static final TypedKey<Biome> JUNGLE;
    public static final TypedKey<Biome> LUKEWARM_OCEAN;
    public static final TypedKey<Biome> LUSH_CAVES;
    public static final TypedKey<Biome> MANGROVE_SWAMP;
    public static final TypedKey<Biome> MEADOW;
    public static final TypedKey<Biome> MUSHROOM_FIELDS;
    public static final TypedKey<Biome> NETHER_WASTES;
    public static final TypedKey<Biome> OCEAN;
    public static final TypedKey<Biome> OLD_GROWTH_BIRCH_FOREST;
    public static final TypedKey<Biome> OLD_GROWTH_PINE_TAIGA;
    public static final TypedKey<Biome> OLD_GROWTH_SPRUCE_TAIGA;
    public static final TypedKey<Biome> PALE_GARDEN;
    public static final TypedKey<Biome> PLAINS;
    public static final TypedKey<Biome> RIVER;
    public static final TypedKey<Biome> SAVANNA;
    public static final TypedKey<Biome> SAVANNA_PLATEAU;
    public static final TypedKey<Biome> SMALL_END_ISLANDS;
    public static final TypedKey<Biome> SNOWY_BEACH;
    public static final TypedKey<Biome> SNOWY_PLAINS;
    public static final TypedKey<Biome> SNOWY_SLOPES;
    public static final TypedKey<Biome> SNOWY_TAIGA;
    public static final TypedKey<Biome> SOUL_SAND_VALLEY;
    public static final TypedKey<Biome> SPARSE_JUNGLE;
    public static final TypedKey<Biome> STONY_PEAKS;
    public static final TypedKey<Biome> STONY_SHORE;
    public static final TypedKey<Biome> SUNFLOWER_PLAINS;
    public static final TypedKey<Biome> SWAMP;
    public static final TypedKey<Biome> TAIGA;
    public static final TypedKey<Biome> THE_END;
    public static final TypedKey<Biome> THE_VOID;
    public static final TypedKey<Biome> WARM_OCEAN;
    public static final TypedKey<Biome> WARPED_FOREST;
    public static final TypedKey<Biome> WINDSWEPT_FOREST;
    public static final TypedKey<Biome> WINDSWEPT_GRAVELLY_HILLS;
    public static final TypedKey<Biome> WINDSWEPT_HILLS;
    public static final TypedKey<Biome> WINDSWEPT_SAVANNA;
    public static final TypedKey<Biome> WOODED_BADLANDS;
    
    private BiomeKeys() {
    }
    
    public static TypedKey<Biome> create(final Key key) {
        return TypedKey.create(RegistryKey.BIOME, key);
    }
    
    static {
        BADLANDS = create(Key.key("badlands"));
        BAMBOO_JUNGLE = create(Key.key("bamboo_jungle"));
        BASALT_DELTAS = create(Key.key("basalt_deltas"));
        BEACH = create(Key.key("beach"));
        BIRCH_FOREST = create(Key.key("birch_forest"));
        CHERRY_GROVE = create(Key.key("cherry_grove"));
        COLD_OCEAN = create(Key.key("cold_ocean"));
        CRIMSON_FOREST = create(Key.key("crimson_forest"));
        DARK_FOREST = create(Key.key("dark_forest"));
        DEEP_COLD_OCEAN = create(Key.key("deep_cold_ocean"));
        DEEP_DARK = create(Key.key("deep_dark"));
        DEEP_FROZEN_OCEAN = create(Key.key("deep_frozen_ocean"));
        DEEP_LUKEWARM_OCEAN = create(Key.key("deep_lukewarm_ocean"));
        DEEP_OCEAN = create(Key.key("deep_ocean"));
        DESERT = create(Key.key("desert"));
        DRIPSTONE_CAVES = create(Key.key("dripstone_caves"));
        END_BARRENS = create(Key.key("end_barrens"));
        END_HIGHLANDS = create(Key.key("end_highlands"));
        END_MIDLANDS = create(Key.key("end_midlands"));
        ERODED_BADLANDS = create(Key.key("eroded_badlands"));
        FLOWER_FOREST = create(Key.key("flower_forest"));
        FOREST = create(Key.key("forest"));
        FROZEN_OCEAN = create(Key.key("frozen_ocean"));
        FROZEN_PEAKS = create(Key.key("frozen_peaks"));
        FROZEN_RIVER = create(Key.key("frozen_river"));
        GROVE = create(Key.key("grove"));
        ICE_SPIKES = create(Key.key("ice_spikes"));
        JAGGED_PEAKS = create(Key.key("jagged_peaks"));
        JUNGLE = create(Key.key("jungle"));
        LUKEWARM_OCEAN = create(Key.key("lukewarm_ocean"));
        LUSH_CAVES = create(Key.key("lush_caves"));
        MANGROVE_SWAMP = create(Key.key("mangrove_swamp"));
        MEADOW = create(Key.key("meadow"));
        MUSHROOM_FIELDS = create(Key.key("mushroom_fields"));
        NETHER_WASTES = create(Key.key("nether_wastes"));
        OCEAN = create(Key.key("ocean"));
        OLD_GROWTH_BIRCH_FOREST = create(Key.key("old_growth_birch_forest"));
        OLD_GROWTH_PINE_TAIGA = create(Key.key("old_growth_pine_taiga"));
        OLD_GROWTH_SPRUCE_TAIGA = create(Key.key("old_growth_spruce_taiga"));
        PALE_GARDEN = create(Key.key("pale_garden"));
        PLAINS = create(Key.key("plains"));
        RIVER = create(Key.key("river"));
        SAVANNA = create(Key.key("savanna"));
        SAVANNA_PLATEAU = create(Key.key("savanna_plateau"));
        SMALL_END_ISLANDS = create(Key.key("small_end_islands"));
        SNOWY_BEACH = create(Key.key("snowy_beach"));
        SNOWY_PLAINS = create(Key.key("snowy_plains"));
        SNOWY_SLOPES = create(Key.key("snowy_slopes"));
        SNOWY_TAIGA = create(Key.key("snowy_taiga"));
        SOUL_SAND_VALLEY = create(Key.key("soul_sand_valley"));
        SPARSE_JUNGLE = create(Key.key("sparse_jungle"));
        STONY_PEAKS = create(Key.key("stony_peaks"));
        STONY_SHORE = create(Key.key("stony_shore"));
        SUNFLOWER_PLAINS = create(Key.key("sunflower_plains"));
        SWAMP = create(Key.key("swamp"));
        TAIGA = create(Key.key("taiga"));
        THE_END = create(Key.key("the_end"));
        THE_VOID = create(Key.key("the_void"));
        WARM_OCEAN = create(Key.key("warm_ocean"));
        WARPED_FOREST = create(Key.key("warped_forest"));
        WINDSWEPT_FOREST = create(Key.key("windswept_forest"));
        WINDSWEPT_GRAVELLY_HILLS = create(Key.key("windswept_gravelly_hills"));
        WINDSWEPT_HILLS = create(Key.key("windswept_hills"));
        WINDSWEPT_SAVANNA = create(Key.key("windswept_savanna"));
        WOODED_BADLANDS = create(Key.key("wooded_badlands"));
    }
}
