// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen;

import java.util.stream.Stream;
import net.minecraft.data.worldgen.TerrainProvider;
import net.minecraft.core.HolderGetter;
import net.minecraft.world.level.levelgen.synth.BlendedNoise;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import net.minecraft.core.Holder;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;

public class NoiseRouterData
{
    public static final float GLOBAL_OFFSET = -0.50375f;
    private static final float ORE_THICKNESS = 0.08f;
    private static final double VEININESS_FREQUENCY = 1.5;
    private static final double NOODLE_SPACING_AND_STRAIGHTNESS = 1.5;
    private static final double SURFACE_DENSITY_THRESHOLD = 1.5625;
    private static final double CHEESE_NOISE_TARGET = -0.703125;
    public static final double NOISE_ZERO = 0.390625;
    public static final int ISLAND_CHUNK_DISTANCE = 64;
    public static final long ISLAND_CHUNK_DISTANCE_SQR = 4096L;
    private static final int DENSITY_Y_ANCHOR_BOTTOM = -64;
    private static final int DENSITY_Y_ANCHOR_TOP = 320;
    private static final double DENSITY_Y_BOTTOM = 1.5;
    private static final double DENSITY_Y_TOP = -1.5;
    private static final int OVERWORLD_BOTTOM_SLIDE_HEIGHT = 24;
    private static final double BASE_DENSITY_MULTIPLIER = 4.0;
    private static final DensityFunction BLENDING_FACTOR;
    private static final DensityFunction BLENDING_JAGGEDNESS;
    private static final ResourceKey<DensityFunction> ZERO;
    private static final ResourceKey<DensityFunction> Y;
    private static final ResourceKey<DensityFunction> SHIFT_X;
    private static final ResourceKey<DensityFunction> SHIFT_Z;
    private static final ResourceKey<DensityFunction> BASE_3D_NOISE_OVERWORLD;
    private static final ResourceKey<DensityFunction> BASE_3D_NOISE_NETHER;
    private static final ResourceKey<DensityFunction> BASE_3D_NOISE_END;
    public static final ResourceKey<DensityFunction> CONTINENTS;
    public static final ResourceKey<DensityFunction> EROSION;
    public static final ResourceKey<DensityFunction> RIDGES;
    public static final ResourceKey<DensityFunction> RIDGES_FOLDED;
    public static final ResourceKey<DensityFunction> OFFSET;
    public static final ResourceKey<DensityFunction> FACTOR;
    public static final ResourceKey<DensityFunction> JAGGEDNESS;
    public static final ResourceKey<DensityFunction> DEPTH;
    private static final ResourceKey<DensityFunction> SLOPED_CHEESE;
    public static final ResourceKey<DensityFunction> CONTINENTS_LARGE;
    public static final ResourceKey<DensityFunction> EROSION_LARGE;
    private static final ResourceKey<DensityFunction> OFFSET_LARGE;
    private static final ResourceKey<DensityFunction> FACTOR_LARGE;
    private static final ResourceKey<DensityFunction> JAGGEDNESS_LARGE;
    private static final ResourceKey<DensityFunction> DEPTH_LARGE;
    private static final ResourceKey<DensityFunction> SLOPED_CHEESE_LARGE;
    private static final ResourceKey<DensityFunction> OFFSET_AMPLIFIED;
    private static final ResourceKey<DensityFunction> FACTOR_AMPLIFIED;
    private static final ResourceKey<DensityFunction> JAGGEDNESS_AMPLIFIED;
    private static final ResourceKey<DensityFunction> DEPTH_AMPLIFIED;
    private static final ResourceKey<DensityFunction> SLOPED_CHEESE_AMPLIFIED;
    private static final ResourceKey<DensityFunction> SLOPED_CHEESE_END;
    private static final ResourceKey<DensityFunction> SPAGHETTI_ROUGHNESS_FUNCTION;
    private static final ResourceKey<DensityFunction> ENTRANCES;
    private static final ResourceKey<DensityFunction> NOODLE;
    private static final ResourceKey<DensityFunction> PILLARS;
    private static final ResourceKey<DensityFunction> SPAGHETTI_2D_THICKNESS_MODULATOR;
    private static final ResourceKey<DensityFunction> SPAGHETTI_2D;
    
    private static ResourceKey<DensityFunction> createKey(final String location) {
        return ResourceKey.create((ResourceKey<? extends Registry<DensityFunction>>)Registries.DENSITY_FUNCTION, Identifier.withDefaultNamespace(location));
    }
    
    public static Holder<? extends DensityFunction> bootstrap(final BootstrapContext<DensityFunction> context) {
        final HolderGetter<NormalNoise.NoiseParameters> holderGetter = context.lookup((ResourceKey<? extends Registry<? extends NormalNoise.NoiseParameters>>)Registries.NOISE);
        final HolderGetter<DensityFunction> holderGetter2 = context.lookup((ResourceKey<? extends Registry<? extends DensityFunction>>)Registries.DENSITY_FUNCTION);
        context.register(NoiseRouterData.ZERO, DensityFunctions.zero());
        final int i = -4064;
        final int i2 = 4062;
        context.register(NoiseRouterData.Y, DensityFunctions.yClampedGradient(i, i2, i, i2));
        final DensityFunction densityFunction = registerAndWrap(context, NoiseRouterData.SHIFT_X, DensityFunctions.flatCache(DensityFunctions.cache2d(DensityFunctions.shiftA(holderGetter.getOrThrow(Noises.SHIFT)))));
        final DensityFunction densityFunction2 = registerAndWrap(context, NoiseRouterData.SHIFT_Z, DensityFunctions.flatCache(DensityFunctions.cache2d(DensityFunctions.shiftB(holderGetter.getOrThrow(Noises.SHIFT)))));
        context.register(NoiseRouterData.BASE_3D_NOISE_OVERWORLD, BlendedNoise.createUnseeded(0.25, 0.125, 80.0, 160.0, 8.0));
        context.register(NoiseRouterData.BASE_3D_NOISE_NETHER, BlendedNoise.createUnseeded(0.25, 0.375, 80.0, 60.0, 8.0));
        context.register(NoiseRouterData.BASE_3D_NOISE_END, BlendedNoise.createUnseeded(0.25, 0.25, 80.0, 160.0, 4.0));
        final Holder<DensityFunction> holder = context.register(NoiseRouterData.CONTINENTS, DensityFunctions.flatCache(DensityFunctions.shiftedNoise2d(densityFunction, densityFunction2, 0.25, holderGetter.getOrThrow(Noises.CONTINENTALNESS))));
        final Holder<DensityFunction> holder2 = context.register(NoiseRouterData.EROSION, DensityFunctions.flatCache(DensityFunctions.shiftedNoise2d(densityFunction, densityFunction2, 0.25, holderGetter.getOrThrow(Noises.EROSION))));
        final DensityFunction densityFunction3 = registerAndWrap(context, NoiseRouterData.RIDGES, DensityFunctions.flatCache(DensityFunctions.shiftedNoise2d(densityFunction, densityFunction2, 0.25, holderGetter.getOrThrow(Noises.RIDGE))));
        context.register(NoiseRouterData.RIDGES_FOLDED, peaksAndValleys(densityFunction3));
        final DensityFunction densityFunction4 = DensityFunctions.noise(holderGetter.getOrThrow(Noises.JAGGED), 1500.0, 0.0);
        registerTerrainNoises(context, holderGetter2, densityFunction4, holder, holder2, NoiseRouterData.OFFSET, NoiseRouterData.FACTOR, NoiseRouterData.JAGGEDNESS, NoiseRouterData.DEPTH, NoiseRouterData.SLOPED_CHEESE, false);
        final Holder<DensityFunction> holder3 = context.register(NoiseRouterData.CONTINENTS_LARGE, DensityFunctions.flatCache(DensityFunctions.shiftedNoise2d(densityFunction, densityFunction2, 0.25, holderGetter.getOrThrow(Noises.CONTINENTALNESS_LARGE))));
        final Holder<DensityFunction> holder4 = context.register(NoiseRouterData.EROSION_LARGE, DensityFunctions.flatCache(DensityFunctions.shiftedNoise2d(densityFunction, densityFunction2, 0.25, holderGetter.getOrThrow(Noises.EROSION_LARGE))));
        registerTerrainNoises(context, holderGetter2, densityFunction4, holder3, holder4, NoiseRouterData.OFFSET_LARGE, NoiseRouterData.FACTOR_LARGE, NoiseRouterData.JAGGEDNESS_LARGE, NoiseRouterData.DEPTH_LARGE, NoiseRouterData.SLOPED_CHEESE_LARGE, false);
        registerTerrainNoises(context, holderGetter2, densityFunction4, holder, holder2, NoiseRouterData.OFFSET_AMPLIFIED, NoiseRouterData.FACTOR_AMPLIFIED, NoiseRouterData.JAGGEDNESS_AMPLIFIED, NoiseRouterData.DEPTH_AMPLIFIED, NoiseRouterData.SLOPED_CHEESE_AMPLIFIED, true);
        context.register(NoiseRouterData.SLOPED_CHEESE_END, DensityFunctions.add(DensityFunctions.endIslands(0L), getFunction(holderGetter2, NoiseRouterData.BASE_3D_NOISE_END)));
        context.register(NoiseRouterData.SPAGHETTI_ROUGHNESS_FUNCTION, spaghettiRoughnessFunction(holderGetter));
        context.register(NoiseRouterData.SPAGHETTI_2D_THICKNESS_MODULATOR, DensityFunctions.cacheOnce(DensityFunctions.mappedNoise(holderGetter.getOrThrow(Noises.SPAGHETTI_2D_THICKNESS), 2.0, 1.0, -0.6, -1.3)));
        context.register(NoiseRouterData.SPAGHETTI_2D, spaghetti2D(holderGetter2, holderGetter));
        context.register(NoiseRouterData.ENTRANCES, entrances(holderGetter2, holderGetter));
        context.register(NoiseRouterData.NOODLE, noodle(holderGetter2, holderGetter));
        return context.register(NoiseRouterData.PILLARS, pillars(holderGetter));
    }
    
    private static void registerTerrainNoises(final BootstrapContext<DensityFunction> context, final HolderGetter<DensityFunction> densityFunctionRegistry, final DensityFunction jaggedNoise, final Holder<DensityFunction> continentalness, final Holder<DensityFunction> erosion, final ResourceKey<DensityFunction> offsetKey, final ResourceKey<DensityFunction> factorKey, final ResourceKey<DensityFunction> jaggednessKey, final ResourceKey<DensityFunction> depthKey, final ResourceKey<DensityFunction> slopedCheeseKey, final boolean amplified) {
        final DensityFunctions.Spline.Coordinate coordinate = new DensityFunctions.Spline.Coordinate(continentalness);
        final DensityFunctions.Spline.Coordinate coordinate2 = new DensityFunctions.Spline.Coordinate(erosion);
        final DensityFunctions.Spline.Coordinate coordinate3 = new DensityFunctions.Spline.Coordinate(densityFunctionRegistry.getOrThrow(NoiseRouterData.RIDGES));
        final DensityFunctions.Spline.Coordinate coordinate4 = new DensityFunctions.Spline.Coordinate(densityFunctionRegistry.getOrThrow(NoiseRouterData.RIDGES_FOLDED));
        final DensityFunction densityFunction = registerAndWrap(context, offsetKey, splineWithBlending(DensityFunctions.add(DensityFunctions.constant(-0.5037500262260437), DensityFunctions.spline(TerrainProvider.overworldOffset(coordinate, coordinate2, coordinate4, amplified))), DensityFunctions.blendOffset()));
        final DensityFunction densityFunction2 = registerAndWrap(context, factorKey, splineWithBlending(DensityFunctions.spline(TerrainProvider.overworldFactor(coordinate, coordinate2, coordinate3, coordinate4, amplified)), NoiseRouterData.BLENDING_FACTOR));
        final DensityFunction densityFunction3 = registerAndWrap(context, depthKey, offsetToDepth(densityFunction));
        final DensityFunction densityFunction4 = registerAndWrap(context, jaggednessKey, splineWithBlending(DensityFunctions.spline(TerrainProvider.overworldJaggedness(coordinate, coordinate2, coordinate3, coordinate4, amplified)), NoiseRouterData.BLENDING_JAGGEDNESS));
        final DensityFunction densityFunction5 = DensityFunctions.mul(densityFunction4, jaggedNoise.halfNegative());
        final DensityFunction densityFunction6 = noiseGradientDensity(densityFunction2, DensityFunctions.add(densityFunction3, densityFunction5));
        context.register(slopedCheeseKey, DensityFunctions.add(densityFunction6, getFunction(densityFunctionRegistry, NoiseRouterData.BASE_3D_NOISE_OVERWORLD)));
    }
    
    private static DensityFunction offsetToDepth(final DensityFunction depth) {
        return DensityFunctions.add(DensityFunctions.yClampedGradient(-64, 320, 1.5, -1.5), depth);
    }
    
    private static DensityFunction registerAndWrap(final BootstrapContext<DensityFunction> context, final ResourceKey<DensityFunction> key, final DensityFunction value) {
        return new DensityFunctions.HolderHolder(context.register(key, value));
    }
    
    private static DensityFunction getFunction(final HolderGetter<DensityFunction> densityFunctionRegistry, final ResourceKey<DensityFunction> key) {
        return new DensityFunctions.HolderHolder(densityFunctionRegistry.getOrThrow(key));
    }
    
    private static DensityFunction peaksAndValleys(final DensityFunction densityFunction) {
        return DensityFunctions.mul(DensityFunctions.add(DensityFunctions.add(densityFunction.abs(), DensityFunctions.constant(-0.6666666666666666)).abs(), DensityFunctions.constant(-0.3333333333333333)), DensityFunctions.constant(-3.0));
    }
    
    public static float peaksAndValleys(final float weirdness) {
        return -(Math.abs(Math.abs(weirdness) - 0.6666667f) - 0.33333334f) * 3.0f;
    }
    
    private static DensityFunction spaghettiRoughnessFunction(final HolderGetter<NormalNoise.NoiseParameters> noiseParameters) {
        final DensityFunction densityFunction = DensityFunctions.noise(noiseParameters.getOrThrow(Noises.SPAGHETTI_ROUGHNESS));
        final DensityFunction densityFunction2 = DensityFunctions.mappedNoise(noiseParameters.getOrThrow(Noises.SPAGHETTI_ROUGHNESS_MODULATOR), 0.0, -0.1);
        return DensityFunctions.cacheOnce(DensityFunctions.mul(densityFunction2, DensityFunctions.add(densityFunction.abs(), DensityFunctions.constant(-0.4))));
    }
    
    private static DensityFunction entrances(final HolderGetter<DensityFunction> densityFunctionRegistry, final HolderGetter<NormalNoise.NoiseParameters> noiseParameters) {
        final DensityFunction densityFunction = DensityFunctions.cacheOnce(DensityFunctions.noise(noiseParameters.getOrThrow(Noises.SPAGHETTI_3D_RARITY), 2.0, 1.0));
        final DensityFunction densityFunction2 = DensityFunctions.mappedNoise(noiseParameters.getOrThrow(Noises.SPAGHETTI_3D_THICKNESS), -0.065, -0.088);
        final DensityFunction densityFunction3 = DensityFunctions.weirdScaledSampler(densityFunction, noiseParameters.getOrThrow(Noises.SPAGHETTI_3D_1), DensityFunctions.WeirdScaledSampler.RarityValueMapper.TYPE1);
        final DensityFunction densityFunction4 = DensityFunctions.weirdScaledSampler(densityFunction, noiseParameters.getOrThrow(Noises.SPAGHETTI_3D_2), DensityFunctions.WeirdScaledSampler.RarityValueMapper.TYPE1);
        final DensityFunction densityFunction5 = DensityFunctions.add(DensityFunctions.max(densityFunction3, densityFunction4), densityFunction2).clamp(-1.0, 1.0);
        final DensityFunction function = getFunction(densityFunctionRegistry, NoiseRouterData.SPAGHETTI_ROUGHNESS_FUNCTION);
        final DensityFunction densityFunction6 = DensityFunctions.noise(noiseParameters.getOrThrow(Noises.CAVE_ENTRANCE), 0.75, 0.5);
        final DensityFunction densityFunction7 = DensityFunctions.add(DensityFunctions.add(densityFunction6, DensityFunctions.constant(0.37)), DensityFunctions.yClampedGradient(-10, 30, 0.3, 0.0));
        return DensityFunctions.cacheOnce(DensityFunctions.min(densityFunction7, DensityFunctions.add(function, densityFunction5)));
    }
    
    private static DensityFunction noodle(final HolderGetter<DensityFunction> densityFunctions, final HolderGetter<NormalNoise.NoiseParameters> noiseParameters) {
        final DensityFunction function = getFunction(densityFunctions, NoiseRouterData.Y);
        final int i = -64;
        final int i2 = -60;
        final int i3 = 320;
        final DensityFunction densityFunction = yLimitedInterpolatable(function, DensityFunctions.noise(noiseParameters.getOrThrow(Noises.NOODLE), 1.0, 1.0), -60, 320, -1);
        final DensityFunction densityFunction2 = yLimitedInterpolatable(function, DensityFunctions.mappedNoise(noiseParameters.getOrThrow(Noises.NOODLE_THICKNESS), 1.0, 1.0, -0.05, -0.1), -60, 320, 0);
        final double d = 2.6666666666666665;
        final DensityFunction densityFunction3 = yLimitedInterpolatable(function, DensityFunctions.noise(noiseParameters.getOrThrow(Noises.NOODLE_RIDGE_A), 2.6666666666666665, 2.6666666666666665), -60, 320, 0);
        final DensityFunction densityFunction4 = yLimitedInterpolatable(function, DensityFunctions.noise(noiseParameters.getOrThrow(Noises.NOODLE_RIDGE_B), 2.6666666666666665, 2.6666666666666665), -60, 320, 0);
        final DensityFunction densityFunction5 = DensityFunctions.mul(DensityFunctions.constant(1.5), DensityFunctions.max(densityFunction3.abs(), densityFunction4.abs()));
        return DensityFunctions.rangeChoice(densityFunction, -1000000.0, 0.0, DensityFunctions.constant(64.0), DensityFunctions.add(densityFunction2, densityFunction5));
    }
    
    private static DensityFunction pillars(final HolderGetter<NormalNoise.NoiseParameters> noiseParameters) {
        final double d = 25.0;
        final double d2 = 0.3;
        final DensityFunction densityFunction = DensityFunctions.noise(noiseParameters.getOrThrow(Noises.PILLAR), 25.0, 0.3);
        final DensityFunction densityFunction2 = DensityFunctions.mappedNoise(noiseParameters.getOrThrow(Noises.PILLAR_RARENESS), 0.0, -2.0);
        final DensityFunction densityFunction3 = DensityFunctions.mappedNoise(noiseParameters.getOrThrow(Noises.PILLAR_THICKNESS), 0.0, 1.1);
        final DensityFunction densityFunction4 = DensityFunctions.add(DensityFunctions.mul(densityFunction, DensityFunctions.constant(2.0)), densityFunction2);
        return DensityFunctions.cacheOnce(DensityFunctions.mul(densityFunction4, densityFunction3.cube()));
    }
    
    private static DensityFunction spaghetti2D(final HolderGetter<DensityFunction> densityFunctionRegistry, final HolderGetter<NormalNoise.NoiseParameters> noiseParameters) {
        final DensityFunction densityFunction = DensityFunctions.noise(noiseParameters.getOrThrow(Noises.SPAGHETTI_2D_MODULATOR), 2.0, 1.0);
        final DensityFunction densityFunction2 = DensityFunctions.weirdScaledSampler(densityFunction, noiseParameters.getOrThrow(Noises.SPAGHETTI_2D), DensityFunctions.WeirdScaledSampler.RarityValueMapper.TYPE2);
        final DensityFunction densityFunction3 = DensityFunctions.mappedNoise(noiseParameters.getOrThrow(Noises.SPAGHETTI_2D_ELEVATION), 0.0, Math.floorDiv(-64, 8), 8.0);
        final DensityFunction function = getFunction(densityFunctionRegistry, NoiseRouterData.SPAGHETTI_2D_THICKNESS_MODULATOR);
        final DensityFunction densityFunction4 = DensityFunctions.add(densityFunction3, DensityFunctions.yClampedGradient(-64, 320, 8.0, -40.0)).abs();
        final DensityFunction densityFunction5 = DensityFunctions.add(densityFunction4, function).cube();
        final double d = 0.083;
        final DensityFunction densityFunction6 = DensityFunctions.add(densityFunction2, DensityFunctions.mul(DensityFunctions.constant(0.083), function));
        return DensityFunctions.max(densityFunction6, densityFunction5).clamp(-1.0, 1.0);
    }
    
    private static DensityFunction underground(final HolderGetter<DensityFunction> densityFunctionRegistry, final HolderGetter<NormalNoise.NoiseParameters> noiseParameters, final DensityFunction slopedCheese) {
        final DensityFunction function = getFunction(densityFunctionRegistry, NoiseRouterData.SPAGHETTI_2D);
        final DensityFunction function2 = getFunction(densityFunctionRegistry, NoiseRouterData.SPAGHETTI_ROUGHNESS_FUNCTION);
        final DensityFunction densityFunction = DensityFunctions.noise(noiseParameters.getOrThrow(Noises.CAVE_LAYER), 8.0);
        final DensityFunction densityFunction2 = DensityFunctions.mul(DensityFunctions.constant(4.0), densityFunction.square());
        final DensityFunction densityFunction3 = DensityFunctions.noise(noiseParameters.getOrThrow(Noises.CAVE_CHEESE), 0.6666666666666666);
        final DensityFunction densityFunction4 = DensityFunctions.add(DensityFunctions.add(DensityFunctions.constant(0.27), densityFunction3).clamp(-1.0, 1.0), DensityFunctions.add(DensityFunctions.constant(1.5), DensityFunctions.mul(DensityFunctions.constant(-0.64), slopedCheese)).clamp(0.0, 0.5));
        final DensityFunction densityFunction5 = DensityFunctions.add(densityFunction2, densityFunction4);
        final DensityFunction densityFunction6 = DensityFunctions.min(DensityFunctions.min(densityFunction5, getFunction(densityFunctionRegistry, NoiseRouterData.ENTRANCES)), DensityFunctions.add(function, function2));
        final DensityFunction function3 = getFunction(densityFunctionRegistry, NoiseRouterData.PILLARS);
        final DensityFunction densityFunction7 = DensityFunctions.rangeChoice(function3, -1000000.0, 0.03, DensityFunctions.constant(-1000000.0), function3);
        return DensityFunctions.max(densityFunction6, densityFunction7);
    }
    
    private static DensityFunction postProcess(final DensityFunction densityFunction) {
        final DensityFunction densityFunction2 = DensityFunctions.blendDensity(densityFunction);
        return DensityFunctions.mul(DensityFunctions.interpolated(densityFunction2), DensityFunctions.constant(0.64)).squeeze();
    }
    
    private static DensityFunction remap(final DensityFunction function, final double inMin, final double inMax, final double outMin, final double outMax) {
        final double d = (outMax - outMin) / (inMax - inMin);
        final double d2 = outMin - inMin * d;
        return DensityFunctions.add(DensityFunctions.mul(function, DensityFunctions.constant(d)), DensityFunctions.constant(d2));
    }
    
    protected static NoiseRouter overworld(final HolderGetter<DensityFunction> densityFunctionRegistry, final HolderGetter<NormalNoise.NoiseParameters> noiseParameters, final boolean large, final boolean amplified) {
        final DensityFunction densityFunction = DensityFunctions.noise(noiseParameters.getOrThrow(Noises.AQUIFER_BARRIER), 0.5);
        final DensityFunction densityFunction2 = DensityFunctions.noise(noiseParameters.getOrThrow(Noises.AQUIFER_FLUID_LEVEL_FLOODEDNESS), 0.67);
        final DensityFunction densityFunction3 = DensityFunctions.noise(noiseParameters.getOrThrow(Noises.AQUIFER_FLUID_LEVEL_SPREAD), 0.7142857142857143);
        final DensityFunction densityFunction4 = DensityFunctions.noise(noiseParameters.getOrThrow(Noises.AQUIFER_LAVA));
        final DensityFunction function = getFunction(densityFunctionRegistry, NoiseRouterData.SHIFT_X);
        final DensityFunction function2 = getFunction(densityFunctionRegistry, NoiseRouterData.SHIFT_Z);
        final DensityFunction densityFunction5 = DensityFunctions.shiftedNoise2d(function, function2, 0.25, noiseParameters.getOrThrow(large ? Noises.TEMPERATURE_LARGE : Noises.TEMPERATURE));
        final DensityFunction densityFunction6 = DensityFunctions.shiftedNoise2d(function, function2, 0.25, noiseParameters.getOrThrow(large ? Noises.VEGETATION_LARGE : Noises.VEGETATION));
        final DensityFunction function3 = getFunction(densityFunctionRegistry, large ? NoiseRouterData.OFFSET_LARGE : (amplified ? NoiseRouterData.OFFSET_AMPLIFIED : NoiseRouterData.OFFSET));
        final DensityFunction function4 = getFunction(densityFunctionRegistry, large ? NoiseRouterData.FACTOR_LARGE : (amplified ? NoiseRouterData.FACTOR_AMPLIFIED : NoiseRouterData.FACTOR));
        final DensityFunction function5 = getFunction(densityFunctionRegistry, large ? NoiseRouterData.DEPTH_LARGE : (amplified ? NoiseRouterData.DEPTH_AMPLIFIED : NoiseRouterData.DEPTH));
        final DensityFunction densityFunction7 = preliminarySurfaceLevel(function3, function4, amplified);
        final DensityFunction function6 = getFunction(densityFunctionRegistry, large ? NoiseRouterData.SLOPED_CHEESE_LARGE : (amplified ? NoiseRouterData.SLOPED_CHEESE_AMPLIFIED : NoiseRouterData.SLOPED_CHEESE));
        final DensityFunction densityFunction8 = DensityFunctions.min(function6, DensityFunctions.mul(DensityFunctions.constant(5.0), getFunction(densityFunctionRegistry, NoiseRouterData.ENTRANCES)));
        final DensityFunction densityFunction9 = DensityFunctions.rangeChoice(function6, -1000000.0, 1.5625, densityFunction8, underground(densityFunctionRegistry, noiseParameters, function6));
        final DensityFunction densityFunction10 = DensityFunctions.min(postProcess(slideOverworld(amplified, densityFunction9)), getFunction(densityFunctionRegistry, NoiseRouterData.NOODLE));
        final DensityFunction function7 = getFunction(densityFunctionRegistry, NoiseRouterData.Y);
        final int i = Stream.of(OreVeinifier.VeinType.values()).mapToInt(veinType -> veinType.minY).min().orElse(4064);
        final int i2 = Stream.of(OreVeinifier.VeinType.values()).mapToInt(veinType -> veinType.maxY).max().orElse(4064);
        final DensityFunction densityFunction11 = yLimitedInterpolatable(function7, DensityFunctions.noise(noiseParameters.getOrThrow(Noises.ORE_VEININESS), 1.5, 1.5), i, i2, 0);
        final float f = 4.0f;
        final DensityFunction densityFunction12 = yLimitedInterpolatable(function7, DensityFunctions.noise(noiseParameters.getOrThrow(Noises.ORE_VEIN_A), 4.0, 4.0), i, i2, 0).abs();
        final DensityFunction densityFunction13 = yLimitedInterpolatable(function7, DensityFunctions.noise(noiseParameters.getOrThrow(Noises.ORE_VEIN_B), 4.0, 4.0), i, i2, 0).abs();
        final DensityFunction densityFunction14 = DensityFunctions.add(DensityFunctions.constant(-0.07999999821186066), DensityFunctions.max(densityFunction12, densityFunction13));
        final DensityFunction densityFunction15 = DensityFunctions.noise(noiseParameters.getOrThrow(Noises.ORE_GAP));
        return new NoiseRouter(densityFunction, densityFunction2, densityFunction3, densityFunction4, densityFunction5, densityFunction6, getFunction(densityFunctionRegistry, large ? NoiseRouterData.CONTINENTS_LARGE : NoiseRouterData.CONTINENTS), getFunction(densityFunctionRegistry, large ? NoiseRouterData.EROSION_LARGE : NoiseRouterData.EROSION), function5, getFunction(densityFunctionRegistry, NoiseRouterData.RIDGES), densityFunction7, densityFunction10, densityFunction11, densityFunction14, densityFunction15);
    }
    
    private static NoiseRouter noNewCaves(final HolderGetter<DensityFunction> densityFunctions, final HolderGetter<NormalNoise.NoiseParameters> noiseParameters, final DensityFunction postProcessor) {
        final DensityFunction function = getFunction(densityFunctions, NoiseRouterData.SHIFT_X);
        final DensityFunction function2 = getFunction(densityFunctions, NoiseRouterData.SHIFT_Z);
        final DensityFunction densityFunction = DensityFunctions.shiftedNoise2d(function, function2, 0.25, noiseParameters.getOrThrow(Noises.TEMPERATURE));
        final DensityFunction densityFunction2 = DensityFunctions.shiftedNoise2d(function, function2, 0.25, noiseParameters.getOrThrow(Noises.VEGETATION));
        final DensityFunction densityFunction3 = postProcess(postProcessor);
        return new NoiseRouter(DensityFunctions.zero(), DensityFunctions.zero(), DensityFunctions.zero(), DensityFunctions.zero(), densityFunction, densityFunction2, DensityFunctions.zero(), DensityFunctions.zero(), DensityFunctions.zero(), DensityFunctions.zero(), DensityFunctions.zero(), densityFunction3, DensityFunctions.zero(), DensityFunctions.zero(), DensityFunctions.zero());
    }
    
    private static DensityFunction slideOverworld(final boolean amplified, final DensityFunction densityFunction) {
        return slide(densityFunction, -64, 384, amplified ? 16 : 80, amplified ? 0 : 64, -0.078125, 0, 24, amplified ? 0.4 : 0.1171875);
    }
    
    private static DensityFunction slideNetherLike(final HolderGetter<DensityFunction> densityFunctions, final int minY, final int height) {
        return slide(getFunction(densityFunctions, NoiseRouterData.BASE_3D_NOISE_NETHER), minY, height, 24, 0, 0.9375, -8, 24, 2.5);
    }
    
    private static DensityFunction slideEndLike(final DensityFunction densityFunction, final int minY, final int height) {
        return slide(densityFunction, minY, height, 72, -184, -23.4375, 4, 32, -0.234375);
    }
    
    protected static NoiseRouter nether(final HolderGetter<DensityFunction> densityFunctions, final HolderGetter<NormalNoise.NoiseParameters> noiseParameters) {
        return noNewCaves(densityFunctions, noiseParameters, slideNetherLike(densityFunctions, 0, 128));
    }
    
    protected static NoiseRouter caves(final HolderGetter<DensityFunction> densityFunctions, final HolderGetter<NormalNoise.NoiseParameters> noiseParameters) {
        return noNewCaves(densityFunctions, noiseParameters, slideNetherLike(densityFunctions, -64, 192));
    }
    
    protected static NoiseRouter floatingIslands(final HolderGetter<DensityFunction> densityFunction, final HolderGetter<NormalNoise.NoiseParameters> noiseParameters) {
        return noNewCaves(densityFunction, noiseParameters, slideEndLike(getFunction(densityFunction, NoiseRouterData.BASE_3D_NOISE_END), 0, 256));
    }
    
    private static DensityFunction slideEnd(final DensityFunction densityFunction) {
        return slideEndLike(densityFunction, 0, 128);
    }
    
    protected static NoiseRouter end(final HolderGetter<DensityFunction> densityFunctions) {
        final DensityFunction densityFunction = DensityFunctions.cache2d(DensityFunctions.endIslands(0L));
        final DensityFunction densityFunction2 = postProcess(slideEnd(getFunction(densityFunctions, NoiseRouterData.SLOPED_CHEESE_END)));
        return new NoiseRouter(DensityFunctions.zero(), DensityFunctions.zero(), DensityFunctions.zero(), DensityFunctions.zero(), DensityFunctions.zero(), DensityFunctions.zero(), DensityFunctions.zero(), densityFunction, DensityFunctions.zero(), DensityFunctions.zero(), DensityFunctions.zero(), densityFunction2, DensityFunctions.zero(), DensityFunctions.zero(), DensityFunctions.zero());
    }
    
    protected static NoiseRouter none() {
        return new NoiseRouter(DensityFunctions.zero(), DensityFunctions.zero(), DensityFunctions.zero(), DensityFunctions.zero(), DensityFunctions.zero(), DensityFunctions.zero(), DensityFunctions.zero(), DensityFunctions.zero(), DensityFunctions.zero(), DensityFunctions.zero(), DensityFunctions.zero(), DensityFunctions.zero(), DensityFunctions.zero(), DensityFunctions.zero(), DensityFunctions.zero());
    }
    
    private static DensityFunction splineWithBlending(final DensityFunction minFunction, final DensityFunction maxFunction) {
        final DensityFunction densityFunction = DensityFunctions.lerp(DensityFunctions.blendAlpha(), maxFunction, minFunction);
        return DensityFunctions.flatCache(DensityFunctions.cache2d(densityFunction));
    }
    
    private static DensityFunction noiseGradientDensity(final DensityFunction minFunction, final DensityFunction maxFunction) {
        final DensityFunction densityFunction = DensityFunctions.mul(maxFunction, minFunction);
        return DensityFunctions.mul(DensityFunctions.constant(4.0), densityFunction.quarterNegative());
    }
    
    private static DensityFunction preliminarySurfaceLevel(final DensityFunction offset, final DensityFunction factor, final boolean amplified) {
        final DensityFunction densityFunction = DensityFunctions.cache2d(factor);
        final DensityFunction densityFunction2 = DensityFunctions.cache2d(offset);
        DensityFunction densityFunction3 = remap(DensityFunctions.add(DensityFunctions.mul(DensityFunctions.constant(0.2734375), densityFunction.invert()), DensityFunctions.mul(DensityFunctions.constant(-1.0), densityFunction2)), 1.5, -1.5, -64.0, 320.0);
        densityFunction3 = densityFunction3.clamp(-40.0, 320.0);
        final DensityFunction densityFunction4 = DensityFunctions.add(slideOverworld(amplified, DensityFunctions.add(noiseGradientDensity(densityFunction, offsetToDepth(densityFunction2)), DensityFunctions.constant(-0.703125)).clamp(-64.0, 64.0)), DensityFunctions.constant(-0.390625));
        return DensityFunctions.findTopSurface(densityFunction4, densityFunction3, -64, NoiseSettings.OVERWORLD_NOISE_SETTINGS.getCellHeight());
    }
    
    private static DensityFunction yLimitedInterpolatable(final DensityFunction input, final DensityFunction whenInRange, final int minY, final int maxY, final int whenOutOfRange) {
        return DensityFunctions.interpolated(DensityFunctions.rangeChoice(input, minY, maxY + 1, whenInRange, DensityFunctions.constant(whenOutOfRange)));
    }
    
    private static DensityFunction slide(final DensityFunction input, final int minY, final int height, final int topStartOffset, final int topEndOffset, final double topDelta, final int bottomStartOffset, final int bottomEndOffset, final double bottomDelta) {
        final DensityFunction densityFunction1 = DensityFunctions.yClampedGradient(minY + height - topStartOffset, minY + height - topEndOffset, 1.0, 0.0);
        final DensityFunction densityFunction2 = DensityFunctions.lerp(densityFunction1, topDelta, input);
        final DensityFunction densityFunction3 = DensityFunctions.yClampedGradient(minY + bottomStartOffset, minY + bottomEndOffset, 0.0, 1.0);
        return DensityFunctions.lerp(densityFunction3, bottomDelta, densityFunction2);
    }
    
    static {
        BLENDING_FACTOR = DensityFunctions.constant(10.0);
        BLENDING_JAGGEDNESS = DensityFunctions.zero();
        ZERO = createKey("zero");
        Y = createKey("y");
        SHIFT_X = createKey("shift_x");
        SHIFT_Z = createKey("shift_z");
        BASE_3D_NOISE_OVERWORLD = createKey("overworld/base_3d_noise");
        BASE_3D_NOISE_NETHER = createKey("nether/base_3d_noise");
        BASE_3D_NOISE_END = createKey("end/base_3d_noise");
        CONTINENTS = createKey("overworld/continents");
        EROSION = createKey("overworld/erosion");
        RIDGES = createKey("overworld/ridges");
        RIDGES_FOLDED = createKey("overworld/ridges_folded");
        OFFSET = createKey("overworld/offset");
        FACTOR = createKey("overworld/factor");
        JAGGEDNESS = createKey("overworld/jaggedness");
        DEPTH = createKey("overworld/depth");
        SLOPED_CHEESE = createKey("overworld/sloped_cheese");
        CONTINENTS_LARGE = createKey("overworld_large_biomes/continents");
        EROSION_LARGE = createKey("overworld_large_biomes/erosion");
        OFFSET_LARGE = createKey("overworld_large_biomes/offset");
        FACTOR_LARGE = createKey("overworld_large_biomes/factor");
        JAGGEDNESS_LARGE = createKey("overworld_large_biomes/jaggedness");
        DEPTH_LARGE = createKey("overworld_large_biomes/depth");
        SLOPED_CHEESE_LARGE = createKey("overworld_large_biomes/sloped_cheese");
        OFFSET_AMPLIFIED = createKey("overworld_amplified/offset");
        FACTOR_AMPLIFIED = createKey("overworld_amplified/factor");
        JAGGEDNESS_AMPLIFIED = createKey("overworld_amplified/jaggedness");
        DEPTH_AMPLIFIED = createKey("overworld_amplified/depth");
        SLOPED_CHEESE_AMPLIFIED = createKey("overworld_amplified/sloped_cheese");
        SLOPED_CHEESE_END = createKey("end/sloped_cheese");
        SPAGHETTI_ROUGHNESS_FUNCTION = createKey("overworld/caves/spaghetti_roughness_function");
        ENTRANCES = createKey("overworld/caves/entrances");
        NOODLE = createKey("overworld/caves/noodle");
        PILLARS = createKey("overworld/caves/pillars");
        SPAGHETTI_2D_THICKNESS_MODULATOR = createKey("overworld/caves/spaghetti_2d_thickness_modulator");
        SPAGHETTI_2D = createKey("overworld/caves/spaghetti_2d");
    }
    
    protected static final class QuantizedSpaghettiRarity
    {
        protected static double getSphaghettiRarity2D(final double value) {
            if (value < -0.75) {
                return 0.5;
            }
            if (value < -0.5) {
                return 0.75;
            }
            if (value < 0.5) {
                return 1.0;
            }
            return (value < 0.75) ? 2.0 : 3.0;
        }
        
        protected static double getSpaghettiRarity3D(final double value) {
            if (value < -0.5) {
                return 0.75;
            }
            if (value < 0.0) {
                return 1.0;
            }
            return (value < 0.5) ? 1.5 : 2.0;
        }
    }
}
