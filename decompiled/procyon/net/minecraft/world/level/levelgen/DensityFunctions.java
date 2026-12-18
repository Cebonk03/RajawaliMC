// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen;

import it.unimi.dsi.fastutil.doubles.Double2DoubleFunction;
import com.mojang.logging.LogUtils;
import org.slf4j.Logger;
import java.util.Optional;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.BoundedFloatFunction;
import com.mojang.datafixers.util.Function6;
import com.mojang.datafixers.util.Function5;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.VisibleForDebug;
import com.mojang.datafixers.util.Function4;
import net.minecraft.util.ExtraCodecs;
import java.util.function.Supplier;
import java.util.WeakHashMap;
import it.unimi.dsi.fastutil.HashCommon;
import net.minecraft.world.level.ChunkPos;
import io.papermc.paper.configuration.GlobalConfiguration;
import net.minecraft.util.RandomSource;
import java.util.Map;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;
import com.mojang.datafixers.util.Function3;
import net.minecraft.util.Mth;
import java.util.Arrays;
import net.minecraft.core.registries.BuiltInRegistries;
import com.mojang.datafixers.util.Either;
import net.minecraft.util.CubicSpline;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import net.minecraft.core.Holder;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import java.util.function.BiFunction;
import java.util.function.Function;
import net.minecraft.world.level.levelgen.synth.BlendedNoise;
import net.minecraft.util.KeyDispatchDataCodec;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import com.mojang.serialization.Codec;

public final class DensityFunctions
{
    private static final Codec<DensityFunction> CODEC;
    protected static final double MAX_REASONABLE_NOISE_VALUE = 1000000.0;
    static final Codec<Double> NOISE_VALUE_CODEC;
    public static final Codec<DensityFunction> DIRECT_CODEC;
    
    public static MapCodec<? extends DensityFunction> bootstrap(final Registry<MapCodec<? extends DensityFunction>> registry) {
        register(registry, "blend_alpha", BlendAlpha.CODEC);
        register(registry, "blend_offset", BlendOffset.CODEC);
        register(registry, "beardifier", BeardifierMarker.CODEC);
        register(registry, "old_blended_noise", BlendedNoise.CODEC);
        for (final Marker.Type type : Marker.Type.values()) {
            register(registry, type.getSerializedName(), type.codec);
        }
        register(registry, "noise", Noise.CODEC);
        register(registry, "end_islands", EndIslandDensityFunction.CODEC);
        register(registry, "weird_scaled_sampler", WeirdScaledSampler.CODEC);
        register(registry, "shifted_noise", ShiftedNoise.CODEC);
        register(registry, "range_choice", RangeChoice.CODEC);
        register(registry, "shift_a", ShiftA.CODEC);
        register(registry, "shift_b", ShiftB.CODEC);
        register(registry, "shift", Shift.CODEC);
        register(registry, "blend_density", BlendDensity.CODEC);
        register(registry, "clamp", Clamp.CODEC);
        for (final Mapped.Type type2 : Mapped.Type.values()) {
            register(registry, type2.getSerializedName(), type2.codec);
        }
        for (final TwoArgumentSimpleFunction.Type type3 : TwoArgumentSimpleFunction.Type.values()) {
            register(registry, type3.getSerializedName(), type3.codec);
        }
        register(registry, "spline", Spline.CODEC);
        register(registry, "constant", Constant.CODEC);
        register(registry, "y_clamped_gradient", YClampedGradient.CODEC);
        return register(registry, "find_top_surface", FindTopSurface.CODEC);
    }
    
    private static MapCodec<? extends DensityFunction> register(final Registry<MapCodec<? extends DensityFunction>> registry, final String name, final KeyDispatchDataCodec<? extends DensityFunction> codec) {
        return Registry.register(registry, name, codec.codec());
    }
    
    static <A, O> KeyDispatchDataCodec<O> singleArgumentCodec(final Codec<A> codec, final Function<A, O> fromFunction, final Function<O, A> toFunction) {
        return KeyDispatchDataCodec.of(codec.fieldOf("argument").xmap((Function<? super A, ? extends O>)fromFunction, (Function<? super O, ? extends A>)toFunction));
    }
    
    static <O> KeyDispatchDataCodec<O> singleFunctionArgumentCodec(final Function<DensityFunction, O> fromFunction, final Function<O, DensityFunction> toFunction) {
        return singleArgumentCodec(DensityFunction.HOLDER_HELPER_CODEC, fromFunction, toFunction);
    }
    
    static <O> KeyDispatchDataCodec<O> doubleFunctionArgumentCodec(final BiFunction<DensityFunction, DensityFunction, O> fromFunction, final Function<O, DensityFunction> primary, final Function<O, DensityFunction> secondary) {
        return KeyDispatchDataCodec.of((MapCodec<O>)RecordCodecBuilder.mapCodec(instance -> instance.group(DensityFunction.HOLDER_HELPER_CODEC.fieldOf("argument1").forGetter((Function<Object, DensityFunction>)primary), DensityFunction.HOLDER_HELPER_CODEC.fieldOf("argument2").forGetter((Function<Object, DensityFunction>)secondary)).apply(instance, fromFunction)));
    }
    
    static <O> KeyDispatchDataCodec<O> makeCodec(final MapCodec<O> mapCodec) {
        return KeyDispatchDataCodec.of(mapCodec);
    }
    
    private DensityFunctions() {
    }
    
    public static DensityFunction interpolated(final DensityFunction wrapped) {
        return new Marker(Marker.Type.Interpolated, wrapped);
    }
    
    public static DensityFunction flatCache(final DensityFunction wrapped) {
        return new Marker(Marker.Type.FlatCache, wrapped);
    }
    
    public static DensityFunction cache2d(final DensityFunction wrapped) {
        return new Marker(Marker.Type.Cache2D, wrapped);
    }
    
    public static DensityFunction cacheOnce(final DensityFunction wrapped) {
        return new Marker(Marker.Type.CacheOnce, wrapped);
    }
    
    public static DensityFunction cacheAllInCell(final DensityFunction wrapped) {
        return new Marker(Marker.Type.CacheAllInCell, wrapped);
    }
    
    public static DensityFunction mappedNoise(final Holder<NormalNoise.NoiseParameters> noiseData, @Deprecated final double xzScale, final double yScale, final double fromY, final double toY) {
        return mapFromUnitTo(new Noise(new DensityFunction.NoiseHolder(noiseData), xzScale, yScale), fromY, toY);
    }
    
    public static DensityFunction mappedNoise(final Holder<NormalNoise.NoiseParameters> noiseData, final double yScale, final double fromY, final double toY) {
        return mappedNoise(noiseData, 1.0, yScale, fromY, toY);
    }
    
    public static DensityFunction mappedNoise(final Holder<NormalNoise.NoiseParameters> noiseData, final double fromY, final double toY) {
        return mappedNoise(noiseData, 1.0, 1.0, fromY, toY);
    }
    
    public static DensityFunction shiftedNoise2d(final DensityFunction shiftX, final DensityFunction shiftZ, final double xzScale, final Holder<NormalNoise.NoiseParameters> noiseData) {
        return new ShiftedNoise(shiftX, zero(), shiftZ, xzScale, 0.0, new DensityFunction.NoiseHolder(noiseData));
    }
    
    public static DensityFunction noise(final Holder<NormalNoise.NoiseParameters> noiseData) {
        return noise(noiseData, 1.0, 1.0);
    }
    
    public static DensityFunction noise(final Holder<NormalNoise.NoiseParameters> noiseData, final double xzScale, final double yScale) {
        return new Noise(new DensityFunction.NoiseHolder(noiseData), xzScale, yScale);
    }
    
    public static DensityFunction noise(final Holder<NormalNoise.NoiseParameters> noiseData, final double yScale) {
        return noise(noiseData, 1.0, yScale);
    }
    
    public static DensityFunction rangeChoice(final DensityFunction input, final double minInclusive, final double maxExclusive, final DensityFunction whenInRange, final DensityFunction whenOutOfRange) {
        return new RangeChoice(input, minInclusive, maxExclusive, whenInRange, whenOutOfRange);
    }
    
    public static DensityFunction shiftA(final Holder<NormalNoise.NoiseParameters> noiseData) {
        return new ShiftA(new DensityFunction.NoiseHolder(noiseData));
    }
    
    public static DensityFunction shiftB(final Holder<NormalNoise.NoiseParameters> noiseData) {
        return new ShiftB(new DensityFunction.NoiseHolder(noiseData));
    }
    
    public static DensityFunction shift(final Holder<NormalNoise.NoiseParameters> noiseData) {
        return new Shift(new DensityFunction.NoiseHolder(noiseData));
    }
    
    public static DensityFunction blendDensity(final DensityFunction input) {
        return new BlendDensity(input);
    }
    
    public static DensityFunction endIslands(final long seed) {
        return new EndIslandDensityFunction(seed);
    }
    
    public static DensityFunction weirdScaledSampler(final DensityFunction input, final Holder<NormalNoise.NoiseParameters> noiseData, final WeirdScaledSampler.RarityValueMapper rarityValueMapper) {
        return new WeirdScaledSampler(input, new DensityFunction.NoiseHolder(noiseData), rarityValueMapper);
    }
    
    public static DensityFunction add(final DensityFunction argument1, final DensityFunction argument2) {
        return TwoArgumentSimpleFunction.create(TwoArgumentSimpleFunction.Type.ADD, argument1, argument2);
    }
    
    public static DensityFunction mul(final DensityFunction argument1, final DensityFunction argument2) {
        return TwoArgumentSimpleFunction.create(TwoArgumentSimpleFunction.Type.MUL, argument1, argument2);
    }
    
    public static DensityFunction min(final DensityFunction argument1, final DensityFunction argument2) {
        return TwoArgumentSimpleFunction.create(TwoArgumentSimpleFunction.Type.MIN, argument1, argument2);
    }
    
    public static DensityFunction max(final DensityFunction argument1, final DensityFunction argument2) {
        return TwoArgumentSimpleFunction.create(TwoArgumentSimpleFunction.Type.MAX, argument1, argument2);
    }
    
    public static DensityFunction spline(final CubicSpline<Spline.Point, Spline.Coordinate> spline) {
        return new Spline(spline);
    }
    
    public static DensityFunction zero() {
        return Constant.ZERO;
    }
    
    public static DensityFunction constant(final double value) {
        return new Constant(value);
    }
    
    public static DensityFunction yClampedGradient(final int fromY, final int toY, final double fromValue, final double toValue) {
        return new YClampedGradient(fromY, toY, fromValue, toValue);
    }
    
    public static DensityFunction map(final DensityFunction input, final Mapped.Type type) {
        return Mapped.create(type, input);
    }
    
    private static DensityFunction mapFromUnitTo(final DensityFunction densityFunction, final double fromY, final double toY) {
        final double d = (fromY + toY) * 0.5;
        final double d2 = (toY - fromY) * 0.5;
        return add(constant(d), mul(constant(d2), densityFunction));
    }
    
    public static DensityFunction blendAlpha() {
        return BlendAlpha.INSTANCE;
    }
    
    public static DensityFunction blendOffset() {
        return BlendOffset.INSTANCE;
    }
    
    public static DensityFunction lerp(final DensityFunction deltaFunction, final DensityFunction minFunction, final DensityFunction maxFunction) {
        if (minFunction instanceof final Constant constant) {
            return lerp(deltaFunction, constant.value, maxFunction);
        }
        final DensityFunction densityFunction = cacheOnce(deltaFunction);
        final DensityFunction densityFunction2 = add(mul(densityFunction, constant(-1.0)), constant(1.0));
        return add(mul(minFunction, densityFunction2), mul(maxFunction, densityFunction));
    }
    
    public static DensityFunction lerp(final DensityFunction deltaFunction, final double min, final DensityFunction maxFunction) {
        return add(mul(deltaFunction, add(maxFunction, constant(-min))), constant(min));
    }
    
    public static DensityFunction findTopSurface(final DensityFunction density, final DensityFunction upperBound, final int lowerBound, final int cellHeight) {
        return new FindTopSurface(density, upperBound, lowerBound, cellHeight);
    }
    
    static {
        CODEC = BuiltInRegistries.DENSITY_FUNCTION_TYPE.byNameCodec().dispatch(densityFunction -> densityFunction.codec().codec(), (Function<? super MapCodec<? extends DensityFunction>, ? extends MapCodec<? extends DensityFunction>>)Function.identity());
        NOISE_VALUE_CODEC = Codec.doubleRange(-1000000.0, 1000000.0);
        DIRECT_CODEC = Codec.either(DensityFunctions.NOISE_VALUE_CODEC, DensityFunctions.CODEC).xmap(either -> either.map(DensityFunctions::constant, Function.identity()), densityFunction -> {
            App<Either.Mu<R>, L> app;
            if (densityFunction instanceof final Constant constant) {
                app = (App<Either.Mu<R>, L>)Either.left(constant.value());
            }
            else {
                app = (App<Either.Mu<R>, L>)Either.right(densityFunction);
            }
            return app;
        });
    }
    
    record Ap2(Type type, DensityFunction argument1, DensityFunction argument2, double minValue, double maxValue) implements TwoArgumentSimpleFunction {
        @Override
        public double compute(final DensityFunction.FunctionContext context) {
            final double d = this.argument1.compute(context);
            return switch (this.type.ordinal()) {
                default -> throw new MatchException(null, null);
                case 0 -> d + this.argument2.compute(context);
                case 1 -> (d == 0.0) ? 0.0 : (d * this.argument2.compute(context));
                case 2 -> (d < this.argument2.minValue()) ? d : Math.min(d, this.argument2.compute(context));
                case 3 -> (d > this.argument2.maxValue()) ? d : Math.max(d, this.argument2.compute(context));
            };
        }
        
        @Override
        public void fillArray(final double[] array, final DensityFunction.ContextProvider contextProvider) {
            this.argument1.fillArray(array, contextProvider);
            switch (this.type.ordinal()) {
                case 0: {
                    final double[] doubles = new double[array.length];
                    this.argument2.fillArray(doubles, contextProvider);
                    for (int i = 0; i < array.length; ++i) {
                        final int n = i;
                        array[n] += doubles[i];
                    }
                    break;
                }
                case 1: {
                    for (int i2 = 0; i2 < array.length; ++i2) {
                        final double d = array[i2];
                        array[i2] = ((d == 0.0) ? 0.0 : (d * this.argument2.compute(contextProvider.forIndex(i2))));
                    }
                    break;
                }
                case 2: {
                    final double d2 = this.argument2.minValue();
                    for (int i3 = 0; i3 < array.length; ++i3) {
                        final double d3 = array[i3];
                        array[i3] = ((d3 < d2) ? d3 : Math.min(d3, this.argument2.compute(contextProvider.forIndex(i3))));
                    }
                    break;
                }
                case 3: {
                    final double d2 = this.argument2.maxValue();
                    for (int i3 = 0; i3 < array.length; ++i3) {
                        final double d3 = array[i3];
                        array[i3] = ((d3 > d2) ? d3 : Math.max(d3, this.argument2.compute(contextProvider.forIndex(i3))));
                    }
                    break;
                }
            }
        }
        
        @Override
        public DensityFunction mapAll(final DensityFunction.Visitor visitor) {
            return visitor.apply(TwoArgumentSimpleFunction.create(this.type, this.argument1.mapAll(visitor), this.argument2.mapAll(visitor)));
        }
    }
    
    protected enum BeardifierMarker implements BeardifierOrMarker
    {
        INSTANCE;
        
        @Override
        public double compute(final DensityFunction.FunctionContext context) {
            return 0.0;
        }
        
        @Override
        public void fillArray(final double[] array, final DensityFunction.ContextProvider contextProvider) {
            Arrays.fill(array, 0.0);
        }
        
        @Override
        public double minValue() {
            return 0.0;
        }
        
        @Override
        public double maxValue() {
            return 0.0;
        }
    }
    
    public interface BeardifierOrMarker extends DensityFunction.SimpleFunction
    {
        public static final KeyDispatchDataCodec<DensityFunction> CODEC = KeyDispatchDataCodec.of((MapCodec<DensityFunction>)MapCodec.unit((A)BeardifierMarker.INSTANCE));
        
        default KeyDispatchDataCodec<? extends DensityFunction> codec() {
            return BeardifierOrMarker.CODEC;
        }
    }
    
    protected enum BlendAlpha implements DensityFunction.SimpleFunction
    {
        INSTANCE;
        
        public static final KeyDispatchDataCodec<DensityFunction> CODEC;
        
        @Override
        public double compute(final DensityFunction.FunctionContext context) {
            return 1.0;
        }
        
        @Override
        public void fillArray(final double[] array, final DensityFunction.ContextProvider contextProvider) {
            Arrays.fill(array, 1.0);
        }
        
        @Override
        public double minValue() {
            return 1.0;
        }
        
        @Override
        public double maxValue() {
            return 1.0;
        }
        
        @Override
        public KeyDispatchDataCodec<? extends DensityFunction> codec() {
            return BlendAlpha.CODEC;
        }
        
        static {
            CODEC = KeyDispatchDataCodec.of((MapCodec<DensityFunction>)MapCodec.unit((A)BlendAlpha.INSTANCE));
        }
    }
    
    record BlendDensity(DensityFunction input) implements TransformerWithContext {
        static final KeyDispatchDataCodec<BlendDensity> CODEC;
        
        @Override
        public double transform(final DensityFunction.FunctionContext context, final double value) {
            return context.getBlender().blendDensity(context, value);
        }
        
        @Override
        public DensityFunction mapAll(final DensityFunction.Visitor visitor) {
            return visitor.apply(new BlendDensity(this.input.mapAll(visitor)));
        }
        
        @Override
        public double minValue() {
            return Double.NEGATIVE_INFINITY;
        }
        
        @Override
        public double maxValue() {
            return Double.POSITIVE_INFINITY;
        }
        
        @Override
        public KeyDispatchDataCodec<? extends DensityFunction> codec() {
            return BlendDensity.CODEC;
        }
        
        static {
            CODEC = DensityFunctions.singleFunctionArgumentCodec(BlendDensity::new, BlendDensity::input);
        }
    }
    
    protected enum BlendOffset implements DensityFunction.SimpleFunction
    {
        INSTANCE;
        
        public static final KeyDispatchDataCodec<DensityFunction> CODEC;
        
        @Override
        public double compute(final DensityFunction.FunctionContext context) {
            return 0.0;
        }
        
        @Override
        public void fillArray(final double[] array, final DensityFunction.ContextProvider contextProvider) {
            Arrays.fill(array, 0.0);
        }
        
        @Override
        public double minValue() {
            return 0.0;
        }
        
        @Override
        public double maxValue() {
            return 0.0;
        }
        
        @Override
        public KeyDispatchDataCodec<? extends DensityFunction> codec() {
            return BlendOffset.CODEC;
        }
        
        static {
            CODEC = KeyDispatchDataCodec.of((MapCodec<DensityFunction>)MapCodec.unit((A)BlendOffset.INSTANCE));
        }
    }
    
    record Clamp(DensityFunction input, double minValue, double maxValue) implements PureTransformer {
        private static final MapCodec<Clamp> DATA_CODEC;
        public static final KeyDispatchDataCodec<Clamp> CODEC;
        
        @Override
        public double transform(final double value) {
            return Mth.clamp(value, this.minValue, this.maxValue);
        }
        
        @Override
        public DensityFunction mapAll(final DensityFunction.Visitor visitor) {
            return new Clamp(this.input.mapAll(visitor), this.minValue, this.maxValue);
        }
        
        @Override
        public KeyDispatchDataCodec<? extends DensityFunction> codec() {
            return Clamp.CODEC;
        }
        
        static {
            DATA_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(DensityFunction.DIRECT_CODEC.fieldOf("input").forGetter(Clamp::input), DensityFunctions.NOISE_VALUE_CODEC.fieldOf("min").forGetter(Clamp::minValue), DensityFunctions.NOISE_VALUE_CODEC.fieldOf("max").forGetter(Clamp::maxValue)).apply(instance, Clamp::new));
            CODEC = KeyDispatchDataCodec.of(Clamp.DATA_CODEC);
        }
    }
    
    record Constant(double value) implements DensityFunction.SimpleFunction {
        static final KeyDispatchDataCodec<Constant> CODEC;
        static final Constant ZERO;
        
        @Override
        public double compute(final DensityFunction.FunctionContext context) {
            return this.value;
        }
        
        @Override
        public void fillArray(final double[] array, final DensityFunction.ContextProvider contextProvider) {
            Arrays.fill(array, this.value);
        }
        
        @Override
        public double minValue() {
            return this.value;
        }
        
        @Override
        public double maxValue() {
            return this.value;
        }
        
        @Override
        public KeyDispatchDataCodec<? extends DensityFunction> codec() {
            return Constant.CODEC;
        }
        
        static {
            CODEC = DensityFunctions.singleArgumentCodec(DensityFunctions.NOISE_VALUE_CODEC, Constant::new, Constant::value);
            ZERO = new Constant(0.0);
        }
    }
    
    protected static final class EndIslandDensityFunction implements DensityFunction.SimpleFunction
    {
        public static final KeyDispatchDataCodec<EndIslandDensityFunction> CODEC;
        private static final float ISLAND_THRESHOLD = -0.9f;
        private final SimplexNoise islandNoise;
        private static final ThreadLocal<Map<SimplexNoise, NoiseCache>> noiseCache;
        
        public EndIslandDensityFunction(final long seed) {
            final RandomSource randomSource = new LegacyRandomSource(seed);
            randomSource.consumeCount(17292);
            this.islandNoise = new SimplexNoise(randomSource);
        }
        
        private static float getHeightValue(final SimplexNoise noise, final int x, final int z) {
            final int i = x / 2;
            final int i2 = z / 2;
            final int i3 = x % 2;
            final int i4 = z % 2;
            float f = 100.0f - (GlobalConfiguration.get().misc.fixFarEndTerrainGeneration ? Mth.sqrt((float)(x * (long)x + z * (long)z)) : Mth.sqrt((float)(x * x + z * z))) * 8.0f;
            f = Mth.clamp(f, -100.0f, 80.0f);
            final NoiseCache cache = EndIslandDensityFunction.noiseCache.get().computeIfAbsent(noise, noiseKey -> new NoiseCache());
            for (int i5 = -12; i5 <= 12; ++i5) {
                for (int i6 = -12; i6 <= 12; ++i6) {
                    final long l = i + i5;
                    final int chunkX = (int)l;
                    final long l2 = i2 + i6;
                    final int chunkZ = (int)l2;
                    final long chunkKey = ChunkPos.asLong(chunkX, chunkZ);
                    final int cacheIndex = (int)HashCommon.mix(chunkKey) & 0x1FFF;
                    float f2 = Float.MIN_VALUE;
                    if (cache.keys[cacheIndex] == chunkKey) {
                        f2 = cache.values[cacheIndex];
                    }
                    else {
                        if (l * l + l2 * l2 > 4096L && noise.getValue((double)l, (double)l2) < -0.8999999761581421) {
                            f2 = (Mth.abs((float)l) * 3439.0f + Mth.abs((float)l2) * 147.0f) % 13.0f + 9.0f;
                        }
                        cache.keys[cacheIndex] = chunkKey;
                        cache.values[cacheIndex] = f2;
                    }
                    if (f2 != Float.MIN_VALUE) {
                        final float f3 = (float)(i3 - i5 * 2);
                        final float f4 = (float)(i4 - i6 * 2);
                        float f5 = 100.0f - Mth.sqrt(f3 * f3 + f4 * f4) * f2;
                        f5 = Mth.clamp(f5, -100.0f, 80.0f);
                        f = Math.max(f, f5);
                    }
                }
            }
            return f;
        }
        
        @Override
        public double compute(final DensityFunction.FunctionContext context) {
            return (getHeightValue(this.islandNoise, context.blockX() / 8, context.blockZ() / 8) - 8.0) / 128.0;
        }
        
        @Override
        public double minValue() {
            return -0.84375;
        }
        
        @Override
        public double maxValue() {
            return 0.5625;
        }
        
        @Override
        public KeyDispatchDataCodec<? extends DensityFunction> codec() {
            return EndIslandDensityFunction.CODEC;
        }
        
        static {
            CODEC = KeyDispatchDataCodec.of((MapCodec<EndIslandDensityFunction>)MapCodec.unit((A)new EndIslandDensityFunction(0L)));
            noiseCache = ThreadLocal.withInitial((Supplier<? extends Map<SimplexNoise, NoiseCache>>)WeakHashMap::new);
        }
        
        private static final class NoiseCache
        {
            public long[] keys;
            public float[] values;
            
            public NoiseCache() {
                this.keys = new long[8192];
                this.values = new float[8192];
                Arrays.fill(this.keys, Long.MIN_VALUE);
            }
        }
    }
    
    record FindTopSurface(DensityFunction density, DensityFunction upperBound, int lowerBound, int cellHeight) implements DensityFunction {
        private static final MapCodec<FindTopSurface> DATA_CODEC;
        public static final KeyDispatchDataCodec<FindTopSurface> CODEC;
        
        @Override
        public double compute(final FunctionContext context) {
            final int i = Mth.floor(this.upperBound.compute(context) / this.cellHeight) * this.cellHeight;
            if (i <= this.lowerBound) {
                return this.lowerBound;
            }
            for (int i2 = i; i2 >= this.lowerBound; i2 -= this.cellHeight) {
                if (this.density.compute(new SinglePointContext(context.blockX(), i2, context.blockZ())) > 0.0) {
                    return i2;
                }
            }
            return this.lowerBound;
        }
        
        @Override
        public void fillArray(final double[] array, final ContextProvider contextProvider) {
            contextProvider.fillAllDirectly(array, this);
        }
        
        @Override
        public DensityFunction mapAll(final Visitor visitor) {
            return visitor.apply(new FindTopSurface(this.density.mapAll(visitor), this.upperBound.mapAll(visitor), this.lowerBound, this.cellHeight));
        }
        
        @Override
        public double minValue() {
            return this.lowerBound;
        }
        
        @Override
        public double maxValue() {
            return Math.max(this.lowerBound, this.upperBound.maxValue());
        }
        
        @Override
        public KeyDispatchDataCodec<? extends DensityFunction> codec() {
            return FindTopSurface.CODEC;
        }
        
        static {
            DATA_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(DensityFunction.HOLDER_HELPER_CODEC.fieldOf("density").forGetter(FindTopSurface::density), DensityFunction.HOLDER_HELPER_CODEC.fieldOf("upper_bound").forGetter(FindTopSurface::upperBound), Codec.intRange(-4064, 4062).fieldOf("lower_bound").forGetter(FindTopSurface::lowerBound), ExtraCodecs.POSITIVE_INT.fieldOf("cell_height").forGetter(FindTopSurface::cellHeight)).apply(instance, FindTopSurface::new));
            CODEC = KeyDispatchDataCodec.of(FindTopSurface.DATA_CODEC);
        }
    }
    
    @VisibleForDebug
    record HolderHolder(Holder<DensityFunction> function) implements DensityFunction {
        @Override
        public double compute(final FunctionContext context) {
            return this.function.value().compute(context);
        }
        
        @Override
        public void fillArray(final double[] array, final ContextProvider contextProvider) {
            this.function.value().fillArray(array, contextProvider);
        }
        
        @Override
        public DensityFunction mapAll(final Visitor visitor) {
            return visitor.apply(new HolderHolder(new Holder.Direct<DensityFunction>(this.function.value().mapAll(visitor))));
        }
        
        @Override
        public double minValue() {
            return this.function.isBound() ? this.function.value().minValue() : Double.NEGATIVE_INFINITY;
        }
        
        @Override
        public double maxValue() {
            return this.function.isBound() ? this.function.value().maxValue() : Double.POSITIVE_INFINITY;
        }
        
        @Override
        public KeyDispatchDataCodec<? extends DensityFunction> codec() {
            throw new UnsupportedOperationException("Calling .codec() on HolderHolder");
        }
    }
    
    record Mapped(Type type, DensityFunction input, double minValue, double maxValue) implements PureTransformer {
        public static Mapped create(final Type type, final DensityFunction input) {
            final double d = input.minValue();
            final double d2 = input.maxValue();
            final double d3 = transform(type, d);
            final double d4 = transform(type, d2);
            if (type == Type.INVERT) {
                return (d < 0.0 && d2 > 0.0) ? new Mapped(type, input, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY) : new Mapped(type, input, d4, d3);
            }
            return (type != Type.ABS && type != Type.SQUARE) ? new Mapped(type, input, d3, d4) : new Mapped(type, input, Math.max(0.0, d), Math.max(d3, d4));
        }
        
        private static double transform(final Type type, final double value) {
            return switch (type.ordinal()) {
                default -> throw new MatchException(null, null);
                case 0 -> Math.abs(value);
                case 1 -> value * value;
                case 2 -> value * value * value;
                case 3 -> (value > 0.0) ? value : (value * 0.5);
                case 4 -> (value > 0.0) ? value : (value * 0.25);
                case 5 -> 1.0 / value;
                case 6 -> {
                    final double d = Mth.clamp(value, -1.0, 1.0);
                    yield d / 2.0 - d * d * d / 24.0;
                }
            };
        }
        
        @Override
        public double transform(final double value) {
            return transform(this.type, value);
        }
        
        @Override
        public Mapped mapAll(final DensityFunction.Visitor visitor) {
            return create(this.type, this.input.mapAll(visitor));
        }
        
        @Override
        public KeyDispatchDataCodec<? extends DensityFunction> codec() {
            return this.type.codec;
        }
        
        enum Type implements StringRepresentable
        {
            ABS("abs"), 
            SQUARE("square"), 
            CUBE("cube"), 
            HALF_NEGATIVE("half_negative"), 
            QUARTER_NEGATIVE("quarter_negative"), 
            INVERT("invert"), 
            SQUEEZE("squeeze");
            
            private final String name;
            final KeyDispatchDataCodec<Mapped> codec;
            
            private Type(final String name) {
                this.codec = DensityFunctions.singleFunctionArgumentCodec(input -> Mapped.create(this, input), Mapped::input);
                this.name = name;
            }
            
            @Override
            public String getSerializedName() {
                return this.name;
            }
        }
    }
    
    record Marker(Type type, DensityFunction wrapped) implements MarkerOrMarked {
        @Override
        public double compute(final DensityFunction.FunctionContext context) {
            return this.wrapped.compute(context);
        }
        
        @Override
        public void fillArray(final double[] array, final DensityFunction.ContextProvider contextProvider) {
            this.wrapped.fillArray(array, contextProvider);
        }
        
        @Override
        public double minValue() {
            return this.wrapped.minValue();
        }
        
        @Override
        public double maxValue() {
            return this.wrapped.maxValue();
        }
        
        enum Type implements StringRepresentable
        {
            Interpolated("interpolated"), 
            FlatCache("flat_cache"), 
            Cache2D("cache_2d"), 
            CacheOnce("cache_once"), 
            CacheAllInCell("cache_all_in_cell");
            
            private final String name;
            final KeyDispatchDataCodec<MarkerOrMarked> codec;
            
            private Type(final String name) {
                this.codec = (KeyDispatchDataCodec<MarkerOrMarked>)DensityFunctions.singleFunctionArgumentCodec(function -> new Marker(this, function), MarkerOrMarked::wrapped);
                this.name = name;
            }
            
            @Override
            public String getSerializedName() {
                return this.name;
            }
        }
    }
    
    public interface MarkerOrMarked extends DensityFunction
    {
        Marker.Type type();
        
        DensityFunction wrapped();
        
        default KeyDispatchDataCodec<? extends DensityFunction> codec() {
            return this.type().codec;
        }
        
        default DensityFunction mapAll(final Visitor visitor) {
            return visitor.apply(new Marker(this.type(), this.wrapped().mapAll(visitor)));
        }
    }
    
    record MulOrAdd(Type specificType, DensityFunction input, double minValue, double maxValue, double argument) implements PureTransformer, TwoArgumentSimpleFunction {
        @Override
        public TwoArgumentSimpleFunction.Type type() {
            return (this.specificType == Type.MUL) ? TwoArgumentSimpleFunction.Type.MUL : TwoArgumentSimpleFunction.Type.ADD;
        }
        
        @Override
        public DensityFunction argument1() {
            return DensityFunctions.constant(this.argument);
        }
        
        @Override
        public DensityFunction argument2() {
            return this.input;
        }
        
        @Override
        public double transform(final double value) {
            return switch (this.specificType.ordinal()) {
                default -> throw new MatchException(null, null);
                case 0 -> value * this.argument;
                case 1 -> value + this.argument;
            };
        }
        
        @Override
        public DensityFunction mapAll(final DensityFunction.Visitor visitor) {
            final DensityFunction densityFunction = this.input.mapAll(visitor);
            final double d = densityFunction.minValue();
            final double d2 = densityFunction.maxValue();
            double d3;
            double d4;
            if (this.specificType == Type.ADD) {
                d3 = d + this.argument;
                d4 = d2 + this.argument;
            }
            else if (this.argument >= 0.0) {
                d3 = d * this.argument;
                d4 = d2 * this.argument;
            }
            else {
                d3 = d2 * this.argument;
                d4 = d * this.argument;
            }
            return new MulOrAdd(this.specificType, densityFunction, d3, d4, this.argument);
        }
        
        enum Type
        {
            MUL, 
            ADD;
        }
    }
    
    record Noise(NoiseHolder noise, @Deprecated double xzScale, double yScale) implements DensityFunction {
        public static final MapCodec<Noise> DATA_CODEC;
        public static final KeyDispatchDataCodec<Noise> CODEC;
        
        @Override
        public double compute(final FunctionContext context) {
            return this.noise.getValue(context.blockX() * this.xzScale, context.blockY() * this.yScale, context.blockZ() * this.xzScale);
        }
        
        @Override
        public void fillArray(final double[] array, final ContextProvider contextProvider) {
            contextProvider.fillAllDirectly(array, this);
        }
        
        @Override
        public DensityFunction mapAll(final Visitor visitor) {
            return visitor.apply(new Noise(visitor.visitNoise(this.noise), this.xzScale, this.yScale));
        }
        
        @Override
        public double minValue() {
            return -this.maxValue();
        }
        
        @Override
        public double maxValue() {
            return this.noise.maxValue();
        }
        
        @Override
        public KeyDispatchDataCodec<? extends DensityFunction> codec() {
            return Noise.CODEC;
        }
        
        @Deprecated
        public double xzScale() {
            return this.xzScale;
        }
        
        static {
            DATA_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(NoiseHolder.CODEC.fieldOf("noise").forGetter(Noise::noise), Codec.DOUBLE.fieldOf("xz_scale").forGetter(Noise::xzScale), Codec.DOUBLE.fieldOf("y_scale").forGetter(Noise::yScale)).apply(instance, Noise::new));
            CODEC = KeyDispatchDataCodec.of(Noise.DATA_CODEC);
        }
    }
    
    interface PureTransformer extends DensityFunction
    {
        DensityFunction input();
        
        default double compute(final FunctionContext context) {
            return this.transform(this.input().compute(context));
        }
        
        default void fillArray(final double[] array, final ContextProvider contextProvider) {
            this.input().fillArray(array, contextProvider);
            for (int i = 0; i < array.length; ++i) {
                array[i] = this.transform(array[i]);
            }
        }
        
        double transform(final double p0);
    }
    
    record RangeChoice(DensityFunction input, double minInclusive, double maxExclusive, DensityFunction whenInRange, DensityFunction whenOutOfRange) implements DensityFunction {
        public static final MapCodec<RangeChoice> DATA_CODEC;
        public static final KeyDispatchDataCodec<RangeChoice> CODEC;
        
        @Override
        public double compute(final FunctionContext context) {
            final double d = this.input.compute(context);
            return (d >= this.minInclusive && d < this.maxExclusive) ? this.whenInRange.compute(context) : this.whenOutOfRange.compute(context);
        }
        
        @Override
        public void fillArray(final double[] array, final ContextProvider contextProvider) {
            this.input.fillArray(array, contextProvider);
            for (int i = 0; i < array.length; ++i) {
                final double d = array[i];
                if (d >= this.minInclusive && d < this.maxExclusive) {
                    array[i] = this.whenInRange.compute(contextProvider.forIndex(i));
                }
                else {
                    array[i] = this.whenOutOfRange.compute(contextProvider.forIndex(i));
                }
            }
        }
        
        @Override
        public DensityFunction mapAll(final Visitor visitor) {
            return visitor.apply(new RangeChoice(this.input.mapAll(visitor), this.minInclusive, this.maxExclusive, this.whenInRange.mapAll(visitor), this.whenOutOfRange.mapAll(visitor)));
        }
        
        @Override
        public double minValue() {
            return Math.min(this.whenInRange.minValue(), this.whenOutOfRange.minValue());
        }
        
        @Override
        public double maxValue() {
            return Math.max(this.whenInRange.maxValue(), this.whenOutOfRange.maxValue());
        }
        
        @Override
        public KeyDispatchDataCodec<? extends DensityFunction> codec() {
            return RangeChoice.CODEC;
        }
        
        static {
            DATA_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(DensityFunction.HOLDER_HELPER_CODEC.fieldOf("input").forGetter(RangeChoice::input), DensityFunctions.NOISE_VALUE_CODEC.fieldOf("min_inclusive").forGetter(RangeChoice::minInclusive), DensityFunctions.NOISE_VALUE_CODEC.fieldOf("max_exclusive").forGetter(RangeChoice::maxExclusive), DensityFunction.HOLDER_HELPER_CODEC.fieldOf("when_in_range").forGetter(RangeChoice::whenInRange), DensityFunction.HOLDER_HELPER_CODEC.fieldOf("when_out_of_range").forGetter(RangeChoice::whenOutOfRange)).apply(instance, RangeChoice::new));
            CODEC = KeyDispatchDataCodec.of(RangeChoice.DATA_CODEC);
        }
    }
    
    record Shift(DensityFunction.NoiseHolder offsetNoise) implements ShiftNoise {
        static final KeyDispatchDataCodec<Shift> CODEC;
        
        @Override
        public double compute(final DensityFunction.FunctionContext context) {
            return this.compute(context.blockX(), context.blockY(), context.blockZ());
        }
        
        @Override
        public DensityFunction mapAll(final DensityFunction.Visitor visitor) {
            return visitor.apply(new Shift(visitor.visitNoise(this.offsetNoise)));
        }
        
        @Override
        public KeyDispatchDataCodec<? extends DensityFunction> codec() {
            return Shift.CODEC;
        }
        
        static {
            CODEC = DensityFunctions.singleArgumentCodec(DensityFunction.NoiseHolder.CODEC, Shift::new, Shift::offsetNoise);
        }
    }
    
    record ShiftA(DensityFunction.NoiseHolder offsetNoise) implements ShiftNoise {
        static final KeyDispatchDataCodec<ShiftA> CODEC;
        
        @Override
        public double compute(final DensityFunction.FunctionContext context) {
            return this.compute(context.blockX(), 0.0, context.blockZ());
        }
        
        @Override
        public DensityFunction mapAll(final DensityFunction.Visitor visitor) {
            return visitor.apply(new ShiftA(visitor.visitNoise(this.offsetNoise)));
        }
        
        @Override
        public KeyDispatchDataCodec<? extends DensityFunction> codec() {
            return ShiftA.CODEC;
        }
        
        static {
            CODEC = DensityFunctions.singleArgumentCodec(DensityFunction.NoiseHolder.CODEC, ShiftA::new, ShiftA::offsetNoise);
        }
    }
    
    record ShiftB(DensityFunction.NoiseHolder offsetNoise) implements ShiftNoise {
        static final KeyDispatchDataCodec<ShiftB> CODEC;
        
        @Override
        public double compute(final DensityFunction.FunctionContext context) {
            return this.compute(context.blockZ(), context.blockX(), 0.0);
        }
        
        @Override
        public DensityFunction mapAll(final DensityFunction.Visitor visitor) {
            return visitor.apply(new ShiftB(visitor.visitNoise(this.offsetNoise)));
        }
        
        @Override
        public KeyDispatchDataCodec<? extends DensityFunction> codec() {
            return ShiftB.CODEC;
        }
        
        static {
            CODEC = DensityFunctions.singleArgumentCodec(DensityFunction.NoiseHolder.CODEC, ShiftB::new, ShiftB::offsetNoise);
        }
    }
    
    interface ShiftNoise extends DensityFunction
    {
        NoiseHolder offsetNoise();
        
        default double minValue() {
            return -this.maxValue();
        }
        
        default double maxValue() {
            return this.offsetNoise().maxValue() * 4.0;
        }
        
        default double compute(final double x, final double y, final double z) {
            return this.offsetNoise().getValue(x * 0.25, y * 0.25, z * 0.25) * 4.0;
        }
        
        default void fillArray(final double[] array, final ContextProvider contextProvider) {
            contextProvider.fillAllDirectly(array, this);
        }
    }
    
    record ShiftedNoise(DensityFunction shiftX, DensityFunction shiftY, DensityFunction shiftZ, double xzScale, double yScale, NoiseHolder noise) implements DensityFunction {
        private static final MapCodec<ShiftedNoise> DATA_CODEC;
        public static final KeyDispatchDataCodec<ShiftedNoise> CODEC;
        
        @Override
        public double compute(final FunctionContext context) {
            final double d = context.blockX() * this.xzScale + this.shiftX.compute(context);
            final double d2 = context.blockY() * this.yScale + this.shiftY.compute(context);
            final double d3 = context.blockZ() * this.xzScale + this.shiftZ.compute(context);
            return this.noise.getValue(d, d2, d3);
        }
        
        @Override
        public void fillArray(final double[] array, final ContextProvider contextProvider) {
            contextProvider.fillAllDirectly(array, this);
        }
        
        @Override
        public DensityFunction mapAll(final Visitor visitor) {
            return visitor.apply(new ShiftedNoise(this.shiftX.mapAll(visitor), this.shiftY.mapAll(visitor), this.shiftZ.mapAll(visitor), this.xzScale, this.yScale, visitor.visitNoise(this.noise)));
        }
        
        @Override
        public double minValue() {
            return -this.maxValue();
        }
        
        @Override
        public double maxValue() {
            return this.noise.maxValue();
        }
        
        @Override
        public KeyDispatchDataCodec<? extends DensityFunction> codec() {
            return ShiftedNoise.CODEC;
        }
        
        static {
            DATA_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(DensityFunction.HOLDER_HELPER_CODEC.fieldOf("shift_x").forGetter(ShiftedNoise::shiftX), DensityFunction.HOLDER_HELPER_CODEC.fieldOf("shift_y").forGetter(ShiftedNoise::shiftY), DensityFunction.HOLDER_HELPER_CODEC.fieldOf("shift_z").forGetter(ShiftedNoise::shiftZ), Codec.DOUBLE.fieldOf("xz_scale").forGetter(ShiftedNoise::xzScale), Codec.DOUBLE.fieldOf("y_scale").forGetter(ShiftedNoise::yScale), NoiseHolder.CODEC.fieldOf("noise").forGetter(ShiftedNoise::noise)).apply(instance, ShiftedNoise::new));
            CODEC = KeyDispatchDataCodec.of(ShiftedNoise.DATA_CODEC);
        }
    }
    
    record Spline(CubicSpline<Point, Coordinate> spline) implements DensityFunction {
        private static final Codec<CubicSpline<Point, Coordinate>> SPLINE_CODEC;
        private static final MapCodec<Spline> DATA_CODEC;
        public static final KeyDispatchDataCodec<Spline> CODEC;
        
        @Override
        public double compute(final FunctionContext context) {
            return this.spline.apply(new Point(context));
        }
        
        @Override
        public double minValue() {
            return this.spline.minValue();
        }
        
        @Override
        public double maxValue() {
            return this.spline.maxValue();
        }
        
        @Override
        public void fillArray(final double[] array, final ContextProvider contextProvider) {
            contextProvider.fillAllDirectly(array, this);
        }
        
        @Override
        public DensityFunction mapAll(final Visitor visitor) {
            return visitor.apply(new Spline(this.spline.mapAll(coordinate -> coordinate.mapAll(visitor))));
        }
        
        @Override
        public KeyDispatchDataCodec<? extends DensityFunction> codec() {
            return Spline.CODEC;
        }
        
        static {
            SPLINE_CODEC = CubicSpline.codec(Coordinate.CODEC);
            DATA_CODEC = Spline.SPLINE_CODEC.fieldOf("spline").xmap((Function<? super CubicSpline<Point, Coordinate>, ? extends Spline>)Spline::new, (Function<? super Spline, ? extends CubicSpline<Point, Coordinate>>)Spline::spline);
            CODEC = KeyDispatchDataCodec.of(Spline.DATA_CODEC);
        }
        
        record Coordinate(Holder<DensityFunction> function) implements BoundedFloatFunction<Point> {
            public static final Codec<Coordinate> CODEC;
            
            @Override
            public String toString() {
                final Optional<ResourceKey<DensityFunction>> optional = this.function.unwrapKey();
                if (optional.isPresent()) {
                    final ResourceKey<DensityFunction> resourceKey = optional.get();
                    if (resourceKey == NoiseRouterData.CONTINENTS) {
                        return "continents";
                    }
                    if (resourceKey == NoiseRouterData.EROSION) {
                        return "erosion";
                    }
                    if (resourceKey == NoiseRouterData.RIDGES) {
                        return "weirdness";
                    }
                    if (resourceKey == NoiseRouterData.RIDGES_FOLDED) {
                        return "ridges";
                    }
                }
                return "Coordinate[" + String.valueOf(this.function);
            }
            
            @Override
            public float apply(final Point value) {
                return (float)this.function.value().compute(value.context());
            }
            
            @Override
            public float minValue() {
                return this.function.isBound() ? ((float)this.function.value().minValue()) : Float.NEGATIVE_INFINITY;
            }
            
            @Override
            public float maxValue() {
                return this.function.isBound() ? ((float)this.function.value().maxValue()) : Float.POSITIVE_INFINITY;
            }
            
            public Coordinate mapAll(final Visitor visitor) {
                return new Coordinate(new Holder.Direct<DensityFunction>(this.function.value().mapAll(visitor)));
            }
            
            static {
                CODEC = DensityFunction.CODEC.xmap((Function<? super Holder<DensityFunction>, ? extends Coordinate>)Coordinate::new, (Function<? super Coordinate, ? extends Holder<DensityFunction>>)Coordinate::function);
            }
        }
        
        record Point(FunctionContext context) {}
    }
    
    interface TransformerWithContext extends DensityFunction
    {
        DensityFunction input();
        
        default double compute(final FunctionContext context) {
            return this.transform(context, this.input().compute(context));
        }
        
        default void fillArray(final double[] array, final ContextProvider contextProvider) {
            this.input().fillArray(array, contextProvider);
            for (int i = 0; i < array.length; ++i) {
                array[i] = this.transform(contextProvider.forIndex(i), array[i]);
            }
        }
        
        double transform(final FunctionContext p0, final double p1);
    }
    
    interface TwoArgumentSimpleFunction extends DensityFunction
    {
        public static final Logger LOGGER = LogUtils.getLogger();
        
        default TwoArgumentSimpleFunction create(final Type type, final DensityFunction argument1, final DensityFunction argument2) {
            final double d = argument1.minValue();
            final double d2 = argument2.minValue();
            final double d3 = argument1.maxValue();
            final double d4 = argument2.maxValue();
            if (type == Type.MIN || type == Type.MAX) {
                final boolean flag = d >= d4;
                final boolean flag2 = d2 >= d3;
                if (flag || flag2) {
                    TwoArgumentSimpleFunction.LOGGER.warn("Creating a {} function between two non-overlapping inputs: {} and {}", type, argument1, argument2);
                }
            }
            final double d5 = switch (type.ordinal()) {
                default -> throw new MatchException(null, null);
                case 0 -> d + d2;
                case 1 -> (d > 0.0 && d2 > 0.0) ? (d * d2) : ((d3 < 0.0 && d4 < 0.0) ? (d3 * d4) : Math.min(d * d4, d3 * d2));
                case 2 -> Math.min(d, d2);
                case 3 -> Math.max(d, d2);
            };
            final double d6 = switch (type.ordinal()) {
                default -> throw new MatchException(null, null);
                case 0 -> d3 + d4;
                case 1 -> (d > 0.0 && d2 > 0.0) ? (d3 * d4) : ((d3 < 0.0 && d4 < 0.0) ? (d * d2) : Math.max(d * d2, d3 * d4));
                case 2 -> Math.min(d3, d4);
                case 3 -> Math.max(d3, d4);
            };
            if (type == Type.MUL || type == Type.ADD) {
                if (argument1 instanceof final Constant constant) {
                    return new MulOrAdd((type == Type.ADD) ? MulOrAdd.Type.ADD : MulOrAdd.Type.MUL, argument2, d5, d6, constant.value);
                }
                if (argument2 instanceof final Constant constant) {
                    return new MulOrAdd((type == Type.ADD) ? MulOrAdd.Type.ADD : MulOrAdd.Type.MUL, argument1, d5, d6, constant.value);
                }
            }
            return new Ap2(type, argument1, argument2, d5, d6);
        }
        
        Type type();
        
        DensityFunction argument1();
        
        DensityFunction argument2();
        
        default KeyDispatchDataCodec<? extends DensityFunction> codec() {
            return this.type().codec;
        }
        
        public enum Type implements StringRepresentable
        {
            ADD("add"), 
            MUL("mul"), 
            MIN("min"), 
            MAX("max");
            
            final KeyDispatchDataCodec<TwoArgumentSimpleFunction> codec;
            private final String name;
            
            private Type(final String name) {
                this.codec = DensityFunctions.doubleFunctionArgumentCodec((from, to) -> TwoArgumentSimpleFunction.create(this, from, to), TwoArgumentSimpleFunction::argument1, TwoArgumentSimpleFunction::argument2);
                this.name = name;
            }
            
            @Override
            public String getSerializedName() {
                return this.name;
            }
        }
    }
    
    record WeirdScaledSampler(DensityFunction input, DensityFunction.NoiseHolder noise, RarityValueMapper rarityValueMapper) implements TransformerWithContext {
        private static final MapCodec<WeirdScaledSampler> DATA_CODEC;
        public static final KeyDispatchDataCodec<WeirdScaledSampler> CODEC;
        
        @Override
        public double transform(final DensityFunction.FunctionContext context, final double value) {
            final double d = this.rarityValueMapper.mapper.get(value);
            return d * Math.abs(this.noise.getValue(context.blockX() / d, context.blockY() / d, context.blockZ() / d));
        }
        
        @Override
        public DensityFunction mapAll(final DensityFunction.Visitor visitor) {
            return visitor.apply(new WeirdScaledSampler(this.input.mapAll(visitor), visitor.visitNoise(this.noise), this.rarityValueMapper));
        }
        
        @Override
        public double minValue() {
            return 0.0;
        }
        
        @Override
        public double maxValue() {
            return this.rarityValueMapper.maxRarity * this.noise.maxValue();
        }
        
        @Override
        public KeyDispatchDataCodec<? extends DensityFunction> codec() {
            return WeirdScaledSampler.CODEC;
        }
        
        static {
            DATA_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(DensityFunction.HOLDER_HELPER_CODEC.fieldOf("input").forGetter(WeirdScaledSampler::input), DensityFunction.NoiseHolder.CODEC.fieldOf("noise").forGetter(WeirdScaledSampler::noise), RarityValueMapper.CODEC.fieldOf("rarity_value_mapper").forGetter(WeirdScaledSampler::rarityValueMapper)).apply(instance, WeirdScaledSampler::new));
            CODEC = KeyDispatchDataCodec.of(WeirdScaledSampler.DATA_CODEC);
        }
        
        public enum RarityValueMapper implements StringRepresentable
        {
            TYPE1("type_1", NoiseRouterData.QuantizedSpaghettiRarity::getSpaghettiRarity3D, 2.0), 
            TYPE2("type_2", NoiseRouterData.QuantizedSpaghettiRarity::getSphaghettiRarity2D, 3.0);
            
            public static final Codec<RarityValueMapper> CODEC;
            private final String name;
            final Double2DoubleFunction mapper;
            final double maxRarity;
            
            private RarityValueMapper(final String name, final Double2DoubleFunction mapper, final double maxRarity) {
                this.name = name;
                this.mapper = mapper;
                this.maxRarity = maxRarity;
            }
            
            @Override
            public String getSerializedName() {
                return this.name;
            }
            
            static {
                CODEC = StringRepresentable.fromEnum(RarityValueMapper::values);
            }
        }
    }
    
    record YClampedGradient(int fromY, int toY, double fromValue, double toValue) implements DensityFunction.SimpleFunction {
        private static final MapCodec<YClampedGradient> DATA_CODEC;
        public static final KeyDispatchDataCodec<YClampedGradient> CODEC;
        
        @Override
        public double compute(final DensityFunction.FunctionContext context) {
            return Mth.clampedMap(context.blockY(), this.fromY, this.toY, this.fromValue, this.toValue);
        }
        
        @Override
        public double minValue() {
            return Math.min(this.fromValue, this.toValue);
        }
        
        @Override
        public double maxValue() {
            return Math.max(this.fromValue, this.toValue);
        }
        
        @Override
        public KeyDispatchDataCodec<? extends DensityFunction> codec() {
            return YClampedGradient.CODEC;
        }
        
        static {
            DATA_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.intRange(-4064, 4062).fieldOf("from_y").forGetter(YClampedGradient::fromY), Codec.intRange(-4064, 4062).fieldOf("to_y").forGetter(YClampedGradient::toY), DensityFunctions.NOISE_VALUE_CODEC.fieldOf("from_value").forGetter(YClampedGradient::fromValue), DensityFunctions.NOISE_VALUE_CODEC.fieldOf("to_value").forGetter(YClampedGradient::toValue)).apply(instance, YClampedGradient::new));
            CODEC = KeyDispatchDataCodec.of(YClampedGradient.DATA_CODEC);
        }
    }
}
