// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import net.minecraft.resources.ResourceKey;

public class Noises
{
    public static final ResourceKey<NormalNoise.NoiseParameters> TEMPERATURE;
    public static final ResourceKey<NormalNoise.NoiseParameters> VEGETATION;
    public static final ResourceKey<NormalNoise.NoiseParameters> CONTINENTALNESS;
    public static final ResourceKey<NormalNoise.NoiseParameters> EROSION;
    public static final ResourceKey<NormalNoise.NoiseParameters> TEMPERATURE_LARGE;
    public static final ResourceKey<NormalNoise.NoiseParameters> VEGETATION_LARGE;
    public static final ResourceKey<NormalNoise.NoiseParameters> CONTINENTALNESS_LARGE;
    public static final ResourceKey<NormalNoise.NoiseParameters> EROSION_LARGE;
    public static final ResourceKey<NormalNoise.NoiseParameters> RIDGE;
    public static final ResourceKey<NormalNoise.NoiseParameters> SHIFT;
    public static final ResourceKey<NormalNoise.NoiseParameters> AQUIFER_BARRIER;
    public static final ResourceKey<NormalNoise.NoiseParameters> AQUIFER_FLUID_LEVEL_FLOODEDNESS;
    public static final ResourceKey<NormalNoise.NoiseParameters> AQUIFER_LAVA;
    public static final ResourceKey<NormalNoise.NoiseParameters> AQUIFER_FLUID_LEVEL_SPREAD;
    public static final ResourceKey<NormalNoise.NoiseParameters> PILLAR;
    public static final ResourceKey<NormalNoise.NoiseParameters> PILLAR_RARENESS;
    public static final ResourceKey<NormalNoise.NoiseParameters> PILLAR_THICKNESS;
    public static final ResourceKey<NormalNoise.NoiseParameters> SPAGHETTI_2D;
    public static final ResourceKey<NormalNoise.NoiseParameters> SPAGHETTI_2D_ELEVATION;
    public static final ResourceKey<NormalNoise.NoiseParameters> SPAGHETTI_2D_MODULATOR;
    public static final ResourceKey<NormalNoise.NoiseParameters> SPAGHETTI_2D_THICKNESS;
    public static final ResourceKey<NormalNoise.NoiseParameters> SPAGHETTI_3D_1;
    public static final ResourceKey<NormalNoise.NoiseParameters> SPAGHETTI_3D_2;
    public static final ResourceKey<NormalNoise.NoiseParameters> SPAGHETTI_3D_RARITY;
    public static final ResourceKey<NormalNoise.NoiseParameters> SPAGHETTI_3D_THICKNESS;
    public static final ResourceKey<NormalNoise.NoiseParameters> SPAGHETTI_ROUGHNESS;
    public static final ResourceKey<NormalNoise.NoiseParameters> SPAGHETTI_ROUGHNESS_MODULATOR;
    public static final ResourceKey<NormalNoise.NoiseParameters> CAVE_ENTRANCE;
    public static final ResourceKey<NormalNoise.NoiseParameters> CAVE_LAYER;
    public static final ResourceKey<NormalNoise.NoiseParameters> CAVE_CHEESE;
    public static final ResourceKey<NormalNoise.NoiseParameters> ORE_VEININESS;
    public static final ResourceKey<NormalNoise.NoiseParameters> ORE_VEIN_A;
    public static final ResourceKey<NormalNoise.NoiseParameters> ORE_VEIN_B;
    public static final ResourceKey<NormalNoise.NoiseParameters> ORE_GAP;
    public static final ResourceKey<NormalNoise.NoiseParameters> NOODLE;
    public static final ResourceKey<NormalNoise.NoiseParameters> NOODLE_THICKNESS;
    public static final ResourceKey<NormalNoise.NoiseParameters> NOODLE_RIDGE_A;
    public static final ResourceKey<NormalNoise.NoiseParameters> NOODLE_RIDGE_B;
    public static final ResourceKey<NormalNoise.NoiseParameters> JAGGED;
    public static final ResourceKey<NormalNoise.NoiseParameters> SURFACE;
    public static final ResourceKey<NormalNoise.NoiseParameters> SURFACE_SECONDARY;
    public static final ResourceKey<NormalNoise.NoiseParameters> CLAY_BANDS_OFFSET;
    public static final ResourceKey<NormalNoise.NoiseParameters> BADLANDS_PILLAR;
    public static final ResourceKey<NormalNoise.NoiseParameters> BADLANDS_PILLAR_ROOF;
    public static final ResourceKey<NormalNoise.NoiseParameters> BADLANDS_SURFACE;
    public static final ResourceKey<NormalNoise.NoiseParameters> ICEBERG_PILLAR;
    public static final ResourceKey<NormalNoise.NoiseParameters> ICEBERG_PILLAR_ROOF;
    public static final ResourceKey<NormalNoise.NoiseParameters> ICEBERG_SURFACE;
    public static final ResourceKey<NormalNoise.NoiseParameters> SWAMP;
    public static final ResourceKey<NormalNoise.NoiseParameters> CALCITE;
    public static final ResourceKey<NormalNoise.NoiseParameters> GRAVEL;
    public static final ResourceKey<NormalNoise.NoiseParameters> POWDER_SNOW;
    public static final ResourceKey<NormalNoise.NoiseParameters> PACKED_ICE;
    public static final ResourceKey<NormalNoise.NoiseParameters> ICE;
    public static final ResourceKey<NormalNoise.NoiseParameters> SOUL_SAND_LAYER;
    public static final ResourceKey<NormalNoise.NoiseParameters> GRAVEL_LAYER;
    public static final ResourceKey<NormalNoise.NoiseParameters> PATCH;
    public static final ResourceKey<NormalNoise.NoiseParameters> NETHERRACK;
    public static final ResourceKey<NormalNoise.NoiseParameters> NETHER_WART;
    public static final ResourceKey<NormalNoise.NoiseParameters> NETHER_STATE_SELECTOR;
    
    private static ResourceKey<NormalNoise.NoiseParameters> createKey(final String key) {
        return ResourceKey.create((ResourceKey<? extends Registry<NormalNoise.NoiseParameters>>)Registries.NOISE, Identifier.withDefaultNamespace(key));
    }
    
    public static NormalNoise instantiate(final HolderGetter<NormalNoise.NoiseParameters> noises, final PositionalRandomFactory random, final ResourceKey<NormalNoise.NoiseParameters> resourceKey) {
        final Holder<NormalNoise.NoiseParameters> orThrow = noises.getOrThrow(resourceKey);
        return NormalNoise.create(random.fromHashOf(orThrow.unwrapKey().orElseThrow().identifier()), orThrow.value());
    }
    
    static {
        TEMPERATURE = createKey("temperature");
        VEGETATION = createKey("vegetation");
        CONTINENTALNESS = createKey("continentalness");
        EROSION = createKey("erosion");
        TEMPERATURE_LARGE = createKey("temperature_large");
        VEGETATION_LARGE = createKey("vegetation_large");
        CONTINENTALNESS_LARGE = createKey("continentalness_large");
        EROSION_LARGE = createKey("erosion_large");
        RIDGE = createKey("ridge");
        SHIFT = createKey("offset");
        AQUIFER_BARRIER = createKey("aquifer_barrier");
        AQUIFER_FLUID_LEVEL_FLOODEDNESS = createKey("aquifer_fluid_level_floodedness");
        AQUIFER_LAVA = createKey("aquifer_lava");
        AQUIFER_FLUID_LEVEL_SPREAD = createKey("aquifer_fluid_level_spread");
        PILLAR = createKey("pillar");
        PILLAR_RARENESS = createKey("pillar_rareness");
        PILLAR_THICKNESS = createKey("pillar_thickness");
        SPAGHETTI_2D = createKey("spaghetti_2d");
        SPAGHETTI_2D_ELEVATION = createKey("spaghetti_2d_elevation");
        SPAGHETTI_2D_MODULATOR = createKey("spaghetti_2d_modulator");
        SPAGHETTI_2D_THICKNESS = createKey("spaghetti_2d_thickness");
        SPAGHETTI_3D_1 = createKey("spaghetti_3d_1");
        SPAGHETTI_3D_2 = createKey("spaghetti_3d_2");
        SPAGHETTI_3D_RARITY = createKey("spaghetti_3d_rarity");
        SPAGHETTI_3D_THICKNESS = createKey("spaghetti_3d_thickness");
        SPAGHETTI_ROUGHNESS = createKey("spaghetti_roughness");
        SPAGHETTI_ROUGHNESS_MODULATOR = createKey("spaghetti_roughness_modulator");
        CAVE_ENTRANCE = createKey("cave_entrance");
        CAVE_LAYER = createKey("cave_layer");
        CAVE_CHEESE = createKey("cave_cheese");
        ORE_VEININESS = createKey("ore_veininess");
        ORE_VEIN_A = createKey("ore_vein_a");
        ORE_VEIN_B = createKey("ore_vein_b");
        ORE_GAP = createKey("ore_gap");
        NOODLE = createKey("noodle");
        NOODLE_THICKNESS = createKey("noodle_thickness");
        NOODLE_RIDGE_A = createKey("noodle_ridge_a");
        NOODLE_RIDGE_B = createKey("noodle_ridge_b");
        JAGGED = createKey("jagged");
        SURFACE = createKey("surface");
        SURFACE_SECONDARY = createKey("surface_secondary");
        CLAY_BANDS_OFFSET = createKey("clay_bands_offset");
        BADLANDS_PILLAR = createKey("badlands_pillar");
        BADLANDS_PILLAR_ROOF = createKey("badlands_pillar_roof");
        BADLANDS_SURFACE = createKey("badlands_surface");
        ICEBERG_PILLAR = createKey("iceberg_pillar");
        ICEBERG_PILLAR_ROOF = createKey("iceberg_pillar_roof");
        ICEBERG_SURFACE = createKey("iceberg_surface");
        SWAMP = createKey("surface_swamp");
        CALCITE = createKey("calcite");
        GRAVEL = createKey("gravel");
        POWDER_SNOW = createKey("powder_snow");
        PACKED_ICE = createKey("packed_ice");
        ICE = createKey("ice");
        SOUL_SAND_LAYER = createKey("soul_sand_layer");
        GRAVEL_LAYER = createKey("gravel_layer");
        PATCH = createKey("patch");
        NETHERRACK = createKey("netherrack");
        NETHER_WART = createKey("nether_wart");
        NETHER_STATE_SELECTOR = createKey("nether_state_selector");
    }
}
