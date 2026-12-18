// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.biome;

import net.minecraft.util.VisibleForDebug;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.util.CubicSpline;
import net.minecraft.data.worldgen.TerrainProvider;
import net.minecraft.util.BoundedFloatFunction;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.core.Holder;
import net.minecraft.world.level.levelgen.DensityFunctions;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.worldgen.NoiseData;
import net.minecraft.core.Registry;
import net.minecraft.world.level.levelgen.NoiseRouterData;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.SharedConstants;
import com.mojang.datafixers.util.Pair;
import java.util.function.Consumer;
import java.util.List;
import net.minecraft.resources.ResourceKey;

public final class OverworldBiomeBuilder
{
    private static final float VALLEY_SIZE = 0.05f;
    private static final float LOW_START = 0.26666668f;
    public static final float HIGH_START = 0.4f;
    private static final float HIGH_END = 0.93333334f;
    private static final float PEAK_SIZE = 0.1f;
    public static final float PEAK_START = 0.56666666f;
    private static final float PEAK_END = 0.7666667f;
    public static final float NEAR_INLAND_START = -0.11f;
    public static final float MID_INLAND_START = 0.03f;
    public static final float FAR_INLAND_START = 0.3f;
    public static final float EROSION_INDEX_1_START = -0.78f;
    public static final float EROSION_INDEX_2_START = -0.375f;
    private static final float EROSION_DEEP_DARK_DRYNESS_THRESHOLD = -0.225f;
    private static final float DEPTH_DEEP_DARK_DRYNESS_THRESHOLD = 0.9f;
    private final Climate.Parameter FULL_RANGE;
    private final Climate.Parameter[] temperatures;
    private final Climate.Parameter[] humidities;
    private final Climate.Parameter[] erosions;
    private final Climate.Parameter FROZEN_RANGE;
    private final Climate.Parameter UNFROZEN_RANGE;
    private final Climate.Parameter mushroomFieldsContinentalness;
    private final Climate.Parameter deepOceanContinentalness;
    private final Climate.Parameter oceanContinentalness;
    private final Climate.Parameter coastContinentalness;
    private final Climate.Parameter inlandContinentalness;
    private final Climate.Parameter nearInlandContinentalness;
    private final Climate.Parameter midInlandContinentalness;
    private final Climate.Parameter farInlandContinentalness;
    private final ResourceKey<Biome>[][] OCEANS;
    private final ResourceKey<Biome>[][] MIDDLE_BIOMES;
    private final ResourceKey<Biome>[][] MIDDLE_BIOMES_VARIANT;
    private final ResourceKey<Biome>[][] PLATEAU_BIOMES;
    private final ResourceKey<Biome>[][] PLATEAU_BIOMES_VARIANT;
    private final ResourceKey<Biome>[][] SHATTERED_BIOMES;
    
    public OverworldBiomeBuilder() {
        this.FULL_RANGE = Climate.Parameter.span(-1.0f, 1.0f);
        this.temperatures = new Climate.Parameter[] { Climate.Parameter.span(-1.0f, -0.45f), Climate.Parameter.span(-0.45f, -0.15f), Climate.Parameter.span(-0.15f, 0.2f), Climate.Parameter.span(0.2f, 0.55f), Climate.Parameter.span(0.55f, 1.0f) };
        this.humidities = new Climate.Parameter[] { Climate.Parameter.span(-1.0f, -0.35f), Climate.Parameter.span(-0.35f, -0.1f), Climate.Parameter.span(-0.1f, 0.1f), Climate.Parameter.span(0.1f, 0.3f), Climate.Parameter.span(0.3f, 1.0f) };
        this.erosions = new Climate.Parameter[] { Climate.Parameter.span(-1.0f, -0.78f), Climate.Parameter.span(-0.78f, -0.375f), Climate.Parameter.span(-0.375f, -0.2225f), Climate.Parameter.span(-0.2225f, 0.05f), Climate.Parameter.span(0.05f, 0.45f), Climate.Parameter.span(0.45f, 0.55f), Climate.Parameter.span(0.55f, 1.0f) };
        this.FROZEN_RANGE = this.temperatures[0];
        this.UNFROZEN_RANGE = Climate.Parameter.span(this.temperatures[1], this.temperatures[4]);
        this.mushroomFieldsContinentalness = Climate.Parameter.span(-1.2f, -1.05f);
        this.deepOceanContinentalness = Climate.Parameter.span(-1.05f, -0.455f);
        this.oceanContinentalness = Climate.Parameter.span(-0.455f, -0.19f);
        this.coastContinentalness = Climate.Parameter.span(-0.19f, -0.11f);
        this.inlandContinentalness = Climate.Parameter.span(-0.11f, 0.55f);
        this.nearInlandContinentalness = Climate.Parameter.span(-0.11f, 0.03f);
        this.midInlandContinentalness = Climate.Parameter.span(0.03f, 0.3f);
        this.farInlandContinentalness = Climate.Parameter.span(0.3f, 1.0f);
        this.OCEANS = new ResourceKey[][] { { Biomes.DEEP_FROZEN_OCEAN, Biomes.DEEP_COLD_OCEAN, Biomes.DEEP_OCEAN, Biomes.DEEP_LUKEWARM_OCEAN, Biomes.WARM_OCEAN }, { Biomes.FROZEN_OCEAN, Biomes.COLD_OCEAN, Biomes.OCEAN, Biomes.LUKEWARM_OCEAN, Biomes.WARM_OCEAN } };
        this.MIDDLE_BIOMES = new ResourceKey[][] { { Biomes.SNOWY_PLAINS, Biomes.SNOWY_PLAINS, Biomes.SNOWY_PLAINS, Biomes.SNOWY_TAIGA, Biomes.TAIGA }, { Biomes.PLAINS, Biomes.PLAINS, Biomes.FOREST, Biomes.TAIGA, Biomes.OLD_GROWTH_SPRUCE_TAIGA }, { Biomes.FLOWER_FOREST, Biomes.PLAINS, Biomes.FOREST, Biomes.BIRCH_FOREST, Biomes.DARK_FOREST }, { Biomes.SAVANNA, Biomes.SAVANNA, Biomes.FOREST, Biomes.JUNGLE, Biomes.JUNGLE }, { Biomes.DESERT, Biomes.DESERT, Biomes.DESERT, Biomes.DESERT, Biomes.DESERT } };
        this.MIDDLE_BIOMES_VARIANT = new ResourceKey[][] { { Biomes.ICE_SPIKES, null, Biomes.SNOWY_TAIGA, null, null }, { null, null, null, null, Biomes.OLD_GROWTH_PINE_TAIGA }, { Biomes.SUNFLOWER_PLAINS, null, null, Biomes.OLD_GROWTH_BIRCH_FOREST, null }, { null, null, Biomes.PLAINS, Biomes.SPARSE_JUNGLE, Biomes.BAMBOO_JUNGLE }, { null, null, null, null, null } };
        this.PLATEAU_BIOMES = new ResourceKey[][] { { Biomes.SNOWY_PLAINS, Biomes.SNOWY_PLAINS, Biomes.SNOWY_PLAINS, Biomes.SNOWY_TAIGA, Biomes.SNOWY_TAIGA }, { Biomes.MEADOW, Biomes.MEADOW, Biomes.FOREST, Biomes.TAIGA, Biomes.OLD_GROWTH_SPRUCE_TAIGA }, { Biomes.MEADOW, Biomes.MEADOW, Biomes.MEADOW, Biomes.MEADOW, Biomes.PALE_GARDEN }, { Biomes.SAVANNA_PLATEAU, Biomes.SAVANNA_PLATEAU, Biomes.FOREST, Biomes.FOREST, Biomes.JUNGLE }, { Biomes.BADLANDS, Biomes.BADLANDS, Biomes.BADLANDS, Biomes.WOODED_BADLANDS, Biomes.WOODED_BADLANDS } };
        this.PLATEAU_BIOMES_VARIANT = new ResourceKey[][] { { Biomes.ICE_SPIKES, null, null, null, null }, { Biomes.CHERRY_GROVE, null, Biomes.MEADOW, Biomes.MEADOW, Biomes.OLD_GROWTH_PINE_TAIGA }, { Biomes.CHERRY_GROVE, Biomes.CHERRY_GROVE, Biomes.FOREST, Biomes.BIRCH_FOREST, null }, { null, null, null, null, null }, { Biomes.ERODED_BADLANDS, Biomes.ERODED_BADLANDS, null, null, null } };
        this.SHATTERED_BIOMES = new ResourceKey[][] { { Biomes.WINDSWEPT_GRAVELLY_HILLS, Biomes.WINDSWEPT_GRAVELLY_HILLS, Biomes.WINDSWEPT_HILLS, Biomes.WINDSWEPT_FOREST, Biomes.WINDSWEPT_FOREST }, { Biomes.WINDSWEPT_GRAVELLY_HILLS, Biomes.WINDSWEPT_GRAVELLY_HILLS, Biomes.WINDSWEPT_HILLS, Biomes.WINDSWEPT_FOREST, Biomes.WINDSWEPT_FOREST }, { Biomes.WINDSWEPT_HILLS, Biomes.WINDSWEPT_HILLS, Biomes.WINDSWEPT_HILLS, Biomes.WINDSWEPT_FOREST, Biomes.WINDSWEPT_FOREST }, { null, null, null, null, null }, { null, null, null, null, null } };
    }
    
    public List<Climate.ParameterPoint> spawnTarget() {
        final Climate.Parameter parameter = Climate.Parameter.point(0.0f);
        final float f = 0.16f;
        return List.of(new Climate.ParameterPoint(this.FULL_RANGE, this.FULL_RANGE, Climate.Parameter.span(this.inlandContinentalness, this.FULL_RANGE), this.FULL_RANGE, parameter, Climate.Parameter.span(-1.0f, -0.16f), 0L), new Climate.ParameterPoint(this.FULL_RANGE, this.FULL_RANGE, Climate.Parameter.span(this.inlandContinentalness, this.FULL_RANGE), this.FULL_RANGE, parameter, Climate.Parameter.span(0.16f, 1.0f), 0L));
    }
    
    protected void addBiomes(final Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> key) {
        if (SharedConstants.debugGenerateSquareTerrainWithoutNoise) {
            this.addDebugBiomes(key);
        }
        else {
            this.addOffCoastBiomes(key);
            this.addInlandBiomes(key);
            this.addUndergroundBiomes(key);
        }
    }
    
    private void addDebugBiomes(final Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> key) {
        final HolderLookup.Provider provider = new RegistrySetBuilder().add((ResourceKey<? extends Registry<Object>>)Registries.DENSITY_FUNCTION, NoiseRouterData::bootstrap).add((ResourceKey<? extends Registry<Object>>)Registries.NOISE, NoiseData::bootstrap).build(RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY));
        final HolderGetter<DensityFunction> holderGetter = (HolderGetter<DensityFunction>)provider.lookupOrThrow((ResourceKey<? extends Registry<?>>)Registries.DENSITY_FUNCTION);
        final DensityFunctions.Spline.Coordinate coordinate = new DensityFunctions.Spline.Coordinate(holderGetter.getOrThrow(NoiseRouterData.CONTINENTS));
        final DensityFunctions.Spline.Coordinate coordinate2 = new DensityFunctions.Spline.Coordinate(holderGetter.getOrThrow(NoiseRouterData.EROSION));
        final DensityFunctions.Spline.Coordinate coordinate3 = new DensityFunctions.Spline.Coordinate(holderGetter.getOrThrow(NoiseRouterData.RIDGES_FOLDED));
        key.accept(Pair.of(Climate.parameters(this.FULL_RANGE, this.FULL_RANGE, this.FULL_RANGE, this.FULL_RANGE, Climate.Parameter.point(0.0f), this.FULL_RANGE, 0.01f), Biomes.PLAINS));
        final CubicSpline<?, DensityFunctions.Spline.Coordinate> buildErosionOffsetSpline = TerrainProvider.buildErosionOffsetSpline(coordinate2, coordinate3, -0.15f, 0.0f, 0.0f, 0.1f, 0.0f, -0.03f, false, false, BoundedFloatFunction.IDENTITY);
        if (buildErosionOffsetSpline instanceof CubicSpline.Multipoint) {
            final CubicSpline.Multipoint<?, ?> multipoint = (CubicSpline.Multipoint<?, ?>)buildErosionOffsetSpline;
            ResourceKey<Biome> resourceKey = Biomes.DESERT;
            for (final float f : multipoint.locations()) {
                key.accept(Pair.of(Climate.parameters(this.FULL_RANGE, this.FULL_RANGE, this.FULL_RANGE, Climate.Parameter.point(f), Climate.Parameter.point(0.0f), this.FULL_RANGE, 0.0f), resourceKey));
                resourceKey = ((resourceKey == Biomes.DESERT) ? Biomes.BADLANDS : Biomes.DESERT);
            }
        }
        final CubicSpline<?, DensityFunctions.Spline.Coordinate> overworldOffset = TerrainProvider.overworldOffset(coordinate, coordinate2, coordinate3, false);
        if (overworldOffset instanceof CubicSpline.Multipoint) {
            final CubicSpline.Multipoint<?, ?> multipoint2 = (CubicSpline.Multipoint<?, ?>)overworldOffset;
            for (final float f2 : multipoint2.locations()) {
                key.accept(Pair.of(Climate.parameters(this.FULL_RANGE, this.FULL_RANGE, Climate.Parameter.point(f2), this.FULL_RANGE, Climate.Parameter.point(0.0f), this.FULL_RANGE, 0.0f), Biomes.SNOWY_TAIGA));
            }
        }
    }
    
    private void addOffCoastBiomes(final Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> consumer) {
        this.addSurfaceBiome(consumer, this.FULL_RANGE, this.FULL_RANGE, this.mushroomFieldsContinentalness, this.FULL_RANGE, this.FULL_RANGE, 0.0f, Biomes.MUSHROOM_FIELDS);
        for (int i = 0; i < this.temperatures.length; ++i) {
            final Climate.Parameter parameter = this.temperatures[i];
            this.addSurfaceBiome(consumer, parameter, this.FULL_RANGE, this.deepOceanContinentalness, this.FULL_RANGE, this.FULL_RANGE, 0.0f, this.OCEANS[0][i]);
            this.addSurfaceBiome(consumer, parameter, this.FULL_RANGE, this.oceanContinentalness, this.FULL_RANGE, this.FULL_RANGE, 0.0f, this.OCEANS[1][i]);
        }
    }
    
    private void addInlandBiomes(final Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> consumer) {
        this.addMidSlice(consumer, Climate.Parameter.span(-1.0f, -0.93333334f));
        this.addHighSlice(consumer, Climate.Parameter.span(-0.93333334f, -0.7666667f));
        this.addPeaks(consumer, Climate.Parameter.span(-0.7666667f, -0.56666666f));
        this.addHighSlice(consumer, Climate.Parameter.span(-0.56666666f, -0.4f));
        this.addMidSlice(consumer, Climate.Parameter.span(-0.4f, -0.26666668f));
        this.addLowSlice(consumer, Climate.Parameter.span(-0.26666668f, -0.05f));
        this.addValleys(consumer, Climate.Parameter.span(-0.05f, 0.05f));
        this.addLowSlice(consumer, Climate.Parameter.span(0.05f, 0.26666668f));
        this.addMidSlice(consumer, Climate.Parameter.span(0.26666668f, 0.4f));
        this.addHighSlice(consumer, Climate.Parameter.span(0.4f, 0.56666666f));
        this.addPeaks(consumer, Climate.Parameter.span(0.56666666f, 0.7666667f));
        this.addHighSlice(consumer, Climate.Parameter.span(0.7666667f, 0.93333334f));
        this.addMidSlice(consumer, Climate.Parameter.span(0.93333334f, 1.0f));
    }
    
    private void addPeaks(final Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> consumer, final Climate.Parameter param) {
        for (int i = 0; i < this.temperatures.length; ++i) {
            final Climate.Parameter parameter = this.temperatures[i];
            for (int i2 = 0; i2 < this.humidities.length; ++i2) {
                final Climate.Parameter parameter2 = this.humidities[i2];
                final ResourceKey<Biome> resourceKey = this.pickMiddleBiome(i, i2, param);
                final ResourceKey<Biome> resourceKey2 = this.pickMiddleBiomeOrBadlandsIfHot(i, i2, param);
                final ResourceKey<Biome> resourceKey3 = this.pickMiddleBiomeOrBadlandsIfHotOrSlopeIfCold(i, i2, param);
                final ResourceKey<Biome> resourceKey4 = this.pickPlateauBiome(i, i2, param);
                final ResourceKey<Biome> resourceKey5 = this.pickShatteredBiome(i, i2, param);
                final ResourceKey<Biome> resourceKey6 = this.maybePickWindsweptSavannaBiome(i, i2, param, resourceKey5);
                final ResourceKey<Biome> resourceKey7 = this.pickPeakBiome(i, i2, param);
                this.addSurfaceBiome(consumer, parameter, parameter2, Climate.Parameter.span(this.coastContinentalness, this.farInlandContinentalness), this.erosions[0], param, 0.0f, resourceKey7);
                this.addSurfaceBiome(consumer, parameter, parameter2, Climate.Parameter.span(this.coastContinentalness, this.nearInlandContinentalness), this.erosions[1], param, 0.0f, resourceKey3);
                this.addSurfaceBiome(consumer, parameter, parameter2, Climate.Parameter.span(this.midInlandContinentalness, this.farInlandContinentalness), this.erosions[1], param, 0.0f, resourceKey7);
                this.addSurfaceBiome(consumer, parameter, parameter2, Climate.Parameter.span(this.coastContinentalness, this.nearInlandContinentalness), Climate.Parameter.span(this.erosions[2], this.erosions[3]), param, 0.0f, resourceKey);
                this.addSurfaceBiome(consumer, parameter, parameter2, Climate.Parameter.span(this.midInlandContinentalness, this.farInlandContinentalness), this.erosions[2], param, 0.0f, resourceKey4);
                this.addSurfaceBiome(consumer, parameter, parameter2, this.midInlandContinentalness, this.erosions[3], param, 0.0f, resourceKey2);
                this.addSurfaceBiome(consumer, parameter, parameter2, this.farInlandContinentalness, this.erosions[3], param, 0.0f, resourceKey4);
                this.addSurfaceBiome(consumer, parameter, parameter2, Climate.Parameter.span(this.coastContinentalness, this.farInlandContinentalness), this.erosions[4], param, 0.0f, resourceKey);
                this.addSurfaceBiome(consumer, parameter, parameter2, Climate.Parameter.span(this.coastContinentalness, this.nearInlandContinentalness), this.erosions[5], param, 0.0f, resourceKey6);
                this.addSurfaceBiome(consumer, parameter, parameter2, Climate.Parameter.span(this.midInlandContinentalness, this.farInlandContinentalness), this.erosions[5], param, 0.0f, resourceKey5);
                this.addSurfaceBiome(consumer, parameter, parameter2, Climate.Parameter.span(this.coastContinentalness, this.farInlandContinentalness), this.erosions[6], param, 0.0f, resourceKey);
            }
        }
    }
    
    private void addHighSlice(final Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> consumer, final Climate.Parameter param) {
        for (int i = 0; i < this.temperatures.length; ++i) {
            final Climate.Parameter parameter = this.temperatures[i];
            for (int i2 = 0; i2 < this.humidities.length; ++i2) {
                final Climate.Parameter parameter2 = this.humidities[i2];
                final ResourceKey<Biome> resourceKey = this.pickMiddleBiome(i, i2, param);
                final ResourceKey<Biome> resourceKey2 = this.pickMiddleBiomeOrBadlandsIfHot(i, i2, param);
                final ResourceKey<Biome> resourceKey3 = this.pickMiddleBiomeOrBadlandsIfHotOrSlopeIfCold(i, i2, param);
                final ResourceKey<Biome> resourceKey4 = this.pickPlateauBiome(i, i2, param);
                final ResourceKey<Biome> resourceKey5 = this.pickShatteredBiome(i, i2, param);
                final ResourceKey<Biome> resourceKey6 = this.maybePickWindsweptSavannaBiome(i, i2, param, resourceKey);
                final ResourceKey<Biome> resourceKey7 = this.pickSlopeBiome(i, i2, param);
                final ResourceKey<Biome> resourceKey8 = this.pickPeakBiome(i, i2, param);
                this.addSurfaceBiome(consumer, parameter, parameter2, this.coastContinentalness, Climate.Parameter.span(this.erosions[0], this.erosions[1]), param, 0.0f, resourceKey);
                this.addSurfaceBiome(consumer, parameter, parameter2, this.nearInlandContinentalness, this.erosions[0], param, 0.0f, resourceKey7);
                this.addSurfaceBiome(consumer, parameter, parameter2, Climate.Parameter.span(this.midInlandContinentalness, this.farInlandContinentalness), this.erosions[0], param, 0.0f, resourceKey8);
                this.addSurfaceBiome(consumer, parameter, parameter2, this.nearInlandContinentalness, this.erosions[1], param, 0.0f, resourceKey3);
                this.addSurfaceBiome(consumer, parameter, parameter2, Climate.Parameter.span(this.midInlandContinentalness, this.farInlandContinentalness), this.erosions[1], param, 0.0f, resourceKey7);
                this.addSurfaceBiome(consumer, parameter, parameter2, Climate.Parameter.span(this.coastContinentalness, this.nearInlandContinentalness), Climate.Parameter.span(this.erosions[2], this.erosions[3]), param, 0.0f, resourceKey);
                this.addSurfaceBiome(consumer, parameter, parameter2, Climate.Parameter.span(this.midInlandContinentalness, this.farInlandContinentalness), this.erosions[2], param, 0.0f, resourceKey4);
                this.addSurfaceBiome(consumer, parameter, parameter2, this.midInlandContinentalness, this.erosions[3], param, 0.0f, resourceKey2);
                this.addSurfaceBiome(consumer, parameter, parameter2, this.farInlandContinentalness, this.erosions[3], param, 0.0f, resourceKey4);
                this.addSurfaceBiome(consumer, parameter, parameter2, Climate.Parameter.span(this.coastContinentalness, this.farInlandContinentalness), this.erosions[4], param, 0.0f, resourceKey);
                this.addSurfaceBiome(consumer, parameter, parameter2, Climate.Parameter.span(this.coastContinentalness, this.nearInlandContinentalness), this.erosions[5], param, 0.0f, resourceKey6);
                this.addSurfaceBiome(consumer, parameter, parameter2, Climate.Parameter.span(this.midInlandContinentalness, this.farInlandContinentalness), this.erosions[5], param, 0.0f, resourceKey5);
                this.addSurfaceBiome(consumer, parameter, parameter2, Climate.Parameter.span(this.coastContinentalness, this.farInlandContinentalness), this.erosions[6], param, 0.0f, resourceKey);
            }
        }
    }
    
    private void addMidSlice(final Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> consumer, final Climate.Parameter param) {
        this.addSurfaceBiome(consumer, this.FULL_RANGE, this.FULL_RANGE, this.coastContinentalness, Climate.Parameter.span(this.erosions[0], this.erosions[2]), param, 0.0f, Biomes.STONY_SHORE);
        this.addSurfaceBiome(consumer, Climate.Parameter.span(this.temperatures[1], this.temperatures[2]), this.FULL_RANGE, Climate.Parameter.span(this.nearInlandContinentalness, this.farInlandContinentalness), this.erosions[6], param, 0.0f, Biomes.SWAMP);
        this.addSurfaceBiome(consumer, Climate.Parameter.span(this.temperatures[3], this.temperatures[4]), this.FULL_RANGE, Climate.Parameter.span(this.nearInlandContinentalness, this.farInlandContinentalness), this.erosions[6], param, 0.0f, Biomes.MANGROVE_SWAMP);
        for (int i = 0; i < this.temperatures.length; ++i) {
            final Climate.Parameter parameter = this.temperatures[i];
            for (int i2 = 0; i2 < this.humidities.length; ++i2) {
                final Climate.Parameter parameter2 = this.humidities[i2];
                final ResourceKey<Biome> resourceKey = this.pickMiddleBiome(i, i2, param);
                final ResourceKey<Biome> resourceKey2 = this.pickMiddleBiomeOrBadlandsIfHot(i, i2, param);
                final ResourceKey<Biome> resourceKey3 = this.pickMiddleBiomeOrBadlandsIfHotOrSlopeIfCold(i, i2, param);
                final ResourceKey<Biome> resourceKey4 = this.pickShatteredBiome(i, i2, param);
                final ResourceKey<Biome> resourceKey5 = this.pickPlateauBiome(i, i2, param);
                final ResourceKey<Biome> resourceKey6 = this.pickBeachBiome(i, i2);
                final ResourceKey<Biome> resourceKey7 = this.maybePickWindsweptSavannaBiome(i, i2, param, resourceKey);
                final ResourceKey<Biome> resourceKey8 = this.pickShatteredCoastBiome(i, i2, param);
                final ResourceKey<Biome> resourceKey9 = this.pickSlopeBiome(i, i2, param);
                this.addSurfaceBiome(consumer, parameter, parameter2, Climate.Parameter.span(this.nearInlandContinentalness, this.farInlandContinentalness), this.erosions[0], param, 0.0f, resourceKey9);
                this.addSurfaceBiome(consumer, parameter, parameter2, Climate.Parameter.span(this.nearInlandContinentalness, this.midInlandContinentalness), this.erosions[1], param, 0.0f, resourceKey3);
                this.addSurfaceBiome(consumer, parameter, parameter2, this.farInlandContinentalness, this.erosions[1], param, 0.0f, (i == 0) ? resourceKey9 : resourceKey5);
                this.addSurfaceBiome(consumer, parameter, parameter2, this.nearInlandContinentalness, this.erosions[2], param, 0.0f, resourceKey);
                this.addSurfaceBiome(consumer, parameter, parameter2, this.midInlandContinentalness, this.erosions[2], param, 0.0f, resourceKey2);
                this.addSurfaceBiome(consumer, parameter, parameter2, this.farInlandContinentalness, this.erosions[2], param, 0.0f, resourceKey5);
                this.addSurfaceBiome(consumer, parameter, parameter2, Climate.Parameter.span(this.coastContinentalness, this.nearInlandContinentalness), this.erosions[3], param, 0.0f, resourceKey);
                this.addSurfaceBiome(consumer, parameter, parameter2, Climate.Parameter.span(this.midInlandContinentalness, this.farInlandContinentalness), this.erosions[3], param, 0.0f, resourceKey2);
                if (param.max() < 0L) {
                    this.addSurfaceBiome(consumer, parameter, parameter2, this.coastContinentalness, this.erosions[4], param, 0.0f, resourceKey6);
                    this.addSurfaceBiome(consumer, parameter, parameter2, Climate.Parameter.span(this.nearInlandContinentalness, this.farInlandContinentalness), this.erosions[4], param, 0.0f, resourceKey);
                }
                else {
                    this.addSurfaceBiome(consumer, parameter, parameter2, Climate.Parameter.span(this.coastContinentalness, this.farInlandContinentalness), this.erosions[4], param, 0.0f, resourceKey);
                }
                this.addSurfaceBiome(consumer, parameter, parameter2, this.coastContinentalness, this.erosions[5], param, 0.0f, resourceKey8);
                this.addSurfaceBiome(consumer, parameter, parameter2, this.nearInlandContinentalness, this.erosions[5], param, 0.0f, resourceKey7);
                this.addSurfaceBiome(consumer, parameter, parameter2, Climate.Parameter.span(this.midInlandContinentalness, this.farInlandContinentalness), this.erosions[5], param, 0.0f, resourceKey4);
                if (param.max() < 0L) {
                    this.addSurfaceBiome(consumer, parameter, parameter2, this.coastContinentalness, this.erosions[6], param, 0.0f, resourceKey6);
                }
                else {
                    this.addSurfaceBiome(consumer, parameter, parameter2, this.coastContinentalness, this.erosions[6], param, 0.0f, resourceKey);
                }
                if (i == 0) {
                    this.addSurfaceBiome(consumer, parameter, parameter2, Climate.Parameter.span(this.nearInlandContinentalness, this.farInlandContinentalness), this.erosions[6], param, 0.0f, resourceKey);
                }
            }
        }
    }
    
    private void addLowSlice(final Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> consumer, final Climate.Parameter param) {
        this.addSurfaceBiome(consumer, this.FULL_RANGE, this.FULL_RANGE, this.coastContinentalness, Climate.Parameter.span(this.erosions[0], this.erosions[2]), param, 0.0f, Biomes.STONY_SHORE);
        this.addSurfaceBiome(consumer, Climate.Parameter.span(this.temperatures[1], this.temperatures[2]), this.FULL_RANGE, Climate.Parameter.span(this.nearInlandContinentalness, this.farInlandContinentalness), this.erosions[6], param, 0.0f, Biomes.SWAMP);
        this.addSurfaceBiome(consumer, Climate.Parameter.span(this.temperatures[3], this.temperatures[4]), this.FULL_RANGE, Climate.Parameter.span(this.nearInlandContinentalness, this.farInlandContinentalness), this.erosions[6], param, 0.0f, Biomes.MANGROVE_SWAMP);
        for (int i = 0; i < this.temperatures.length; ++i) {
            final Climate.Parameter parameter = this.temperatures[i];
            for (int i2 = 0; i2 < this.humidities.length; ++i2) {
                final Climate.Parameter parameter2 = this.humidities[i2];
                final ResourceKey<Biome> resourceKey = this.pickMiddleBiome(i, i2, param);
                final ResourceKey<Biome> resourceKey2 = this.pickMiddleBiomeOrBadlandsIfHot(i, i2, param);
                final ResourceKey<Biome> resourceKey3 = this.pickMiddleBiomeOrBadlandsIfHotOrSlopeIfCold(i, i2, param);
                final ResourceKey<Biome> resourceKey4 = this.pickBeachBiome(i, i2);
                final ResourceKey<Biome> resourceKey5 = this.maybePickWindsweptSavannaBiome(i, i2, param, resourceKey);
                final ResourceKey<Biome> resourceKey6 = this.pickShatteredCoastBiome(i, i2, param);
                this.addSurfaceBiome(consumer, parameter, parameter2, this.nearInlandContinentalness, Climate.Parameter.span(this.erosions[0], this.erosions[1]), param, 0.0f, resourceKey2);
                this.addSurfaceBiome(consumer, parameter, parameter2, Climate.Parameter.span(this.midInlandContinentalness, this.farInlandContinentalness), Climate.Parameter.span(this.erosions[0], this.erosions[1]), param, 0.0f, resourceKey3);
                this.addSurfaceBiome(consumer, parameter, parameter2, this.nearInlandContinentalness, Climate.Parameter.span(this.erosions[2], this.erosions[3]), param, 0.0f, resourceKey);
                this.addSurfaceBiome(consumer, parameter, parameter2, Climate.Parameter.span(this.midInlandContinentalness, this.farInlandContinentalness), Climate.Parameter.span(this.erosions[2], this.erosions[3]), param, 0.0f, resourceKey2);
                this.addSurfaceBiome(consumer, parameter, parameter2, this.coastContinentalness, Climate.Parameter.span(this.erosions[3], this.erosions[4]), param, 0.0f, resourceKey4);
                this.addSurfaceBiome(consumer, parameter, parameter2, Climate.Parameter.span(this.nearInlandContinentalness, this.farInlandContinentalness), this.erosions[4], param, 0.0f, resourceKey);
                this.addSurfaceBiome(consumer, parameter, parameter2, this.coastContinentalness, this.erosions[5], param, 0.0f, resourceKey6);
                this.addSurfaceBiome(consumer, parameter, parameter2, this.nearInlandContinentalness, this.erosions[5], param, 0.0f, resourceKey5);
                this.addSurfaceBiome(consumer, parameter, parameter2, Climate.Parameter.span(this.midInlandContinentalness, this.farInlandContinentalness), this.erosions[5], param, 0.0f, resourceKey);
                this.addSurfaceBiome(consumer, parameter, parameter2, this.coastContinentalness, this.erosions[6], param, 0.0f, resourceKey4);
                if (i == 0) {
                    this.addSurfaceBiome(consumer, parameter, parameter2, Climate.Parameter.span(this.nearInlandContinentalness, this.farInlandContinentalness), this.erosions[6], param, 0.0f, resourceKey);
                }
            }
        }
    }
    
    private void addValleys(final Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> consumer, final Climate.Parameter param) {
        this.addSurfaceBiome(consumer, this.FROZEN_RANGE, this.FULL_RANGE, this.coastContinentalness, Climate.Parameter.span(this.erosions[0], this.erosions[1]), param, 0.0f, (param.max() < 0L) ? Biomes.STONY_SHORE : Biomes.FROZEN_RIVER);
        this.addSurfaceBiome(consumer, this.UNFROZEN_RANGE, this.FULL_RANGE, this.coastContinentalness, Climate.Parameter.span(this.erosions[0], this.erosions[1]), param, 0.0f, (param.max() < 0L) ? Biomes.STONY_SHORE : Biomes.RIVER);
        this.addSurfaceBiome(consumer, this.FROZEN_RANGE, this.FULL_RANGE, this.nearInlandContinentalness, Climate.Parameter.span(this.erosions[0], this.erosions[1]), param, 0.0f, Biomes.FROZEN_RIVER);
        this.addSurfaceBiome(consumer, this.UNFROZEN_RANGE, this.FULL_RANGE, this.nearInlandContinentalness, Climate.Parameter.span(this.erosions[0], this.erosions[1]), param, 0.0f, Biomes.RIVER);
        this.addSurfaceBiome(consumer, this.FROZEN_RANGE, this.FULL_RANGE, Climate.Parameter.span(this.coastContinentalness, this.farInlandContinentalness), Climate.Parameter.span(this.erosions[2], this.erosions[5]), param, 0.0f, Biomes.FROZEN_RIVER);
        this.addSurfaceBiome(consumer, this.UNFROZEN_RANGE, this.FULL_RANGE, Climate.Parameter.span(this.coastContinentalness, this.farInlandContinentalness), Climate.Parameter.span(this.erosions[2], this.erosions[5]), param, 0.0f, Biomes.RIVER);
        this.addSurfaceBiome(consumer, this.FROZEN_RANGE, this.FULL_RANGE, this.coastContinentalness, this.erosions[6], param, 0.0f, Biomes.FROZEN_RIVER);
        this.addSurfaceBiome(consumer, this.UNFROZEN_RANGE, this.FULL_RANGE, this.coastContinentalness, this.erosions[6], param, 0.0f, Biomes.RIVER);
        this.addSurfaceBiome(consumer, Climate.Parameter.span(this.temperatures[1], this.temperatures[2]), this.FULL_RANGE, Climate.Parameter.span(this.inlandContinentalness, this.farInlandContinentalness), this.erosions[6], param, 0.0f, Biomes.SWAMP);
        this.addSurfaceBiome(consumer, Climate.Parameter.span(this.temperatures[3], this.temperatures[4]), this.FULL_RANGE, Climate.Parameter.span(this.inlandContinentalness, this.farInlandContinentalness), this.erosions[6], param, 0.0f, Biomes.MANGROVE_SWAMP);
        this.addSurfaceBiome(consumer, this.FROZEN_RANGE, this.FULL_RANGE, Climate.Parameter.span(this.inlandContinentalness, this.farInlandContinentalness), this.erosions[6], param, 0.0f, Biomes.FROZEN_RIVER);
        for (int i = 0; i < this.temperatures.length; ++i) {
            final Climate.Parameter parameter = this.temperatures[i];
            for (int i2 = 0; i2 < this.humidities.length; ++i2) {
                final Climate.Parameter parameter2 = this.humidities[i2];
                final ResourceKey<Biome> resourceKey = this.pickMiddleBiomeOrBadlandsIfHot(i, i2, param);
                this.addSurfaceBiome(consumer, parameter, parameter2, Climate.Parameter.span(this.midInlandContinentalness, this.farInlandContinentalness), Climate.Parameter.span(this.erosions[0], this.erosions[1]), param, 0.0f, resourceKey);
            }
        }
    }
    
    private void addUndergroundBiomes(final Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> consume) {
        this.addUndergroundBiome(consume, this.FULL_RANGE, this.FULL_RANGE, Climate.Parameter.span(0.8f, 1.0f), this.FULL_RANGE, this.FULL_RANGE, 0.0f, Biomes.DRIPSTONE_CAVES);
        this.addUndergroundBiome(consume, this.FULL_RANGE, Climate.Parameter.span(0.7f, 1.0f), this.FULL_RANGE, this.FULL_RANGE, this.FULL_RANGE, 0.0f, Biomes.LUSH_CAVES);
        this.addBottomBiome(consume, this.FULL_RANGE, this.FULL_RANGE, this.FULL_RANGE, Climate.Parameter.span(this.erosions[0], this.erosions[1]), this.FULL_RANGE, 0.0f, Biomes.DEEP_DARK);
    }
    
    private ResourceKey<Biome> pickMiddleBiome(final int temperature, final int humidity, final Climate.Parameter param) {
        if (param.max() < 0L) {
            return this.MIDDLE_BIOMES[temperature][humidity];
        }
        final ResourceKey<Biome> resourceKey = this.MIDDLE_BIOMES_VARIANT[temperature][humidity];
        return (resourceKey == null) ? this.MIDDLE_BIOMES[temperature][humidity] : resourceKey;
    }
    
    private ResourceKey<Biome> pickMiddleBiomeOrBadlandsIfHot(final int temperature, final int humidity, final Climate.Parameter param) {
        return (temperature == 4) ? this.pickBadlandsBiome(humidity, param) : this.pickMiddleBiome(temperature, humidity, param);
    }
    
    private ResourceKey<Biome> pickMiddleBiomeOrBadlandsIfHotOrSlopeIfCold(final int temperature, final int humidity, final Climate.Parameter param) {
        return (temperature == 0) ? this.pickSlopeBiome(temperature, humidity, param) : this.pickMiddleBiomeOrBadlandsIfHot(temperature, humidity, param);
    }
    
    private ResourceKey<Biome> maybePickWindsweptSavannaBiome(final int temperature, final int humidity, final Climate.Parameter param, final ResourceKey<Biome> key) {
        return (temperature > 1 && humidity < 4 && param.max() >= 0L) ? Biomes.WINDSWEPT_SAVANNA : key;
    }
    
    private ResourceKey<Biome> pickShatteredCoastBiome(final int temperature, final int humidity, final Climate.Parameter param) {
        final ResourceKey<Biome> resourceKey = (param.max() >= 0L) ? this.pickMiddleBiome(temperature, humidity, param) : this.pickBeachBiome(temperature, humidity);
        return this.maybePickWindsweptSavannaBiome(temperature, humidity, param, resourceKey);
    }
    
    private ResourceKey<Biome> pickBeachBiome(final int temperature, final int humidity) {
        if (temperature == 0) {
            return Biomes.SNOWY_BEACH;
        }
        return (temperature == 4) ? Biomes.DESERT : Biomes.BEACH;
    }
    
    private ResourceKey<Biome> pickBadlandsBiome(final int humidity, final Climate.Parameter param) {
        if (humidity < 2) {
            return (param.max() < 0L) ? Biomes.BADLANDS : Biomes.ERODED_BADLANDS;
        }
        return (humidity < 3) ? Biomes.BADLANDS : Biomes.WOODED_BADLANDS;
    }
    
    private ResourceKey<Biome> pickPlateauBiome(final int temperature, final int humidity, final Climate.Parameter param) {
        if (param.max() >= 0L) {
            final ResourceKey<Biome> resourceKey = this.PLATEAU_BIOMES_VARIANT[temperature][humidity];
            if (resourceKey != null) {
                return resourceKey;
            }
        }
        return this.PLATEAU_BIOMES[temperature][humidity];
    }
    
    private ResourceKey<Biome> pickPeakBiome(final int temperature, final int humidity, final Climate.Parameter param) {
        if (temperature <= 2) {
            return (param.max() < 0L) ? Biomes.JAGGED_PEAKS : Biomes.FROZEN_PEAKS;
        }
        return (temperature == 3) ? Biomes.STONY_PEAKS : this.pickBadlandsBiome(humidity, param);
    }
    
    private ResourceKey<Biome> pickSlopeBiome(final int temperature, final int humidity, final Climate.Parameter param) {
        if (temperature >= 3) {
            return this.pickPlateauBiome(temperature, humidity, param);
        }
        return (humidity <= 1) ? Biomes.SNOWY_SLOPES : Biomes.GROVE;
    }
    
    private ResourceKey<Biome> pickShatteredBiome(final int temperature, final int humidity, final Climate.Parameter param) {
        final ResourceKey<Biome> resourceKey = this.SHATTERED_BIOMES[temperature][humidity];
        return (resourceKey == null) ? this.pickMiddleBiome(temperature, humidity, param) : resourceKey;
    }
    
    private void addSurfaceBiome(final Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> consumer, final Climate.Parameter temperature, final Climate.Parameter humidity, final Climate.Parameter continentalness, final Climate.Parameter erosion, final Climate.Parameter depth, final float weirdness, final ResourceKey<Biome> key) {
        consumer.accept(Pair.of(Climate.parameters(temperature, humidity, continentalness, erosion, Climate.Parameter.point(0.0f), depth, weirdness), key));
        consumer.accept(Pair.of(Climate.parameters(temperature, humidity, continentalness, erosion, Climate.Parameter.point(1.0f), depth, weirdness), key));
    }
    
    private void addUndergroundBiome(final Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> consumer, final Climate.Parameter temperature, final Climate.Parameter humidity, final Climate.Parameter continentalness, final Climate.Parameter erosion, final Climate.Parameter depth, final float weirdness, final ResourceKey<Biome> key) {
        consumer.accept(Pair.of(Climate.parameters(temperature, humidity, continentalness, erosion, Climate.Parameter.span(0.2f, 0.9f), depth, weirdness), key));
    }
    
    private void addBottomBiome(final Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> consumer, final Climate.Parameter temperature, final Climate.Parameter humidity, final Climate.Parameter continentalness, final Climate.Parameter erosion, final Climate.Parameter depth, final float weirdness, final ResourceKey<Biome> key) {
        consumer.accept(Pair.of(Climate.parameters(temperature, humidity, continentalness, erosion, Climate.Parameter.point(1.1f), depth, weirdness), key));
    }
    
    public static boolean isDeepDarkRegion(final DensityFunction erosionFunction, final DensityFunction depthFunction, final DensityFunction.FunctionContext functionContext) {
        return erosionFunction.compute(functionContext) < -0.22499999403953552 && depthFunction.compute(functionContext) > 0.8999999761581421;
    }
    
    public static String getDebugStringForPeaksAndValleys(final double peaksAndValleysData) {
        if (peaksAndValleysData < NoiseRouterData.peaksAndValleys(0.05f)) {
            return "Valley";
        }
        if (peaksAndValleysData < NoiseRouterData.peaksAndValleys(0.26666668f)) {
            return "Low";
        }
        if (peaksAndValleysData < NoiseRouterData.peaksAndValleys(0.4f)) {
            return "Mid";
        }
        return (peaksAndValleysData < NoiseRouterData.peaksAndValleys(0.56666666f)) ? "High" : "Peak";
    }
    
    public String getDebugStringForContinentalness(final double continentalness) {
        final double d = (double)Climate.quantizeCoord((float)continentalness);
        if (d < this.mushroomFieldsContinentalness.max()) {
            return "Mushroom fields";
        }
        if (d < this.deepOceanContinentalness.max()) {
            return "Deep ocean";
        }
        if (d < this.oceanContinentalness.max()) {
            return "Ocean";
        }
        if (d < this.coastContinentalness.max()) {
            return "Coast";
        }
        if (d < this.nearInlandContinentalness.max()) {
            return "Near inland";
        }
        return (d < this.midInlandContinentalness.max()) ? "Mid inland" : "Far inland";
    }
    
    public String getDebugStringForErosion(final double erosion) {
        return getDebugStringForNoiseValue(erosion, this.erosions);
    }
    
    public String getDebugStringForTemperature(final double temperature) {
        return getDebugStringForNoiseValue(temperature, this.temperatures);
    }
    
    public String getDebugStringForHumidity(final double humidity) {
        return getDebugStringForNoiseValue(humidity, this.humidities);
    }
    
    private static String getDebugStringForNoiseValue(final double depth, final Climate.Parameter[] values) {
        final double d = (double)Climate.quantizeCoord((float)depth);
        for (int i = 0; i < values.length; ++i) {
            if (d < values[i].max()) {
                return "" + i;
            }
        }
        return "?";
    }
    
    @VisibleForDebug
    public Climate.Parameter[] getTemperatureThresholds() {
        return this.temperatures;
    }
    
    @VisibleForDebug
    public Climate.Parameter[] getHumidityThresholds() {
        return this.humidities;
    }
    
    @VisibleForDebug
    public Climate.Parameter[] getErosionThresholds() {
        return this.erosions;
    }
    
    @VisibleForDebug
    public Climate.Parameter[] getContinentalnessThresholds() {
        return new Climate.Parameter[] { this.mushroomFieldsContinentalness, this.deepOceanContinentalness, this.oceanContinentalness, this.coastContinentalness, this.nearInlandContinentalness, this.midInlandContinentalness, this.farInlandContinentalness };
    }
    
    @VisibleForDebug
    public Climate.Parameter[] getPeaksAndValleysThresholds() {
        return new Climate.Parameter[] { Climate.Parameter.span(-2.0f, NoiseRouterData.peaksAndValleys(0.05f)), Climate.Parameter.span(NoiseRouterData.peaksAndValleys(0.05f), NoiseRouterData.peaksAndValleys(0.26666668f)), Climate.Parameter.span(NoiseRouterData.peaksAndValleys(0.26666668f), NoiseRouterData.peaksAndValleys(0.4f)), Climate.Parameter.span(NoiseRouterData.peaksAndValleys(0.4f), NoiseRouterData.peaksAndValleys(0.56666666f)), Climate.Parameter.span(NoiseRouterData.peaksAndValleys(0.56666666f), 2.0f) };
    }
    
    @VisibleForDebug
    public Climate.Parameter[] getWeirdnessThresholds() {
        return new Climate.Parameter[] { Climate.Parameter.span(-2.0f, 0.0f), Climate.Parameter.span(0.0f, 2.0f) };
    }
}
