// 
// Decompiled by Procyon v0.6.0
// 

package gg.hoplite;

import com.mojang.datafixers.util.Function5;
import net.minecraft.world.level.levelgen.DensityFunctions;
import net.minecraft.world.level.Level;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Aquifer;
import com.google.common.base.Suppliers;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import java.util.Optional;
import com.mojang.datafixers.util.Function3;
import java.util.List;
import java.util.Collections;
import java.util.Objects;
import java.util.stream.Collector;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.Arrays;
import java.util.ArrayList;
import net.minecraft.util.RandomSource;
import java.util.function.BiFunction;
import com.mojang.datafixers.util.Function7;
import com.mojang.datafixers.util.Function6;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.Mth;
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.BuiltInRegistries;
import com.mojang.serialization.MapCodec;

public class HopliteWorldGenerationFunctions
{
    public static final MapCodec<LerpCircle> LERP_CIRCLE_CODEC;
    public static final MapCodec<MaxLerpCircle> MAX_LERP_CIRCLE_CODEC;
    public static final MapCodec<LerpBox> LERP_BOX_CODEC;
    public static final MapCodec<Segmenting> SEGMENTING_CODEC;
    public static final MapCodec<SegmentingValues> SEGMENTING_VALUES_CODEC;
    public static final MapCodec<Stretch> STRETCH_CODEC;
    public static final MapCodec<ClearSpawnChunkGenerator> CLEAR_SPAWN_CHUNK_GENERATOR_CODEC;
    
    public static void init() {
    }
    
    static {
        LERP_CIRCLE_CODEC = Registry.register(BuiltInRegistries.DENSITY_FUNCTION_TYPE, Identifier.fromNamespaceAndPath("hoplite", "lerp_circle"), LerpCircle.CODEC.codec());
        MAX_LERP_CIRCLE_CODEC = Registry.register(BuiltInRegistries.DENSITY_FUNCTION_TYPE, Identifier.fromNamespaceAndPath("hoplite", "max_lerp_circle"), MaxLerpCircle.CODEC.codec());
        LERP_BOX_CODEC = Registry.register(BuiltInRegistries.DENSITY_FUNCTION_TYPE, Identifier.fromNamespaceAndPath("hoplite", "lerp_box"), LerpBox.CODEC.codec());
        SEGMENTING_CODEC = Registry.register(BuiltInRegistries.DENSITY_FUNCTION_TYPE, Identifier.fromNamespaceAndPath("hoplite", "segmenting"), Segmenting.CODEC.codec());
        SEGMENTING_VALUES_CODEC = Registry.register(BuiltInRegistries.DENSITY_FUNCTION_TYPE, Identifier.fromNamespaceAndPath("hoplite", "segmenting_values"), SegmentingValues.CODEC.codec());
        STRETCH_CODEC = Registry.register(BuiltInRegistries.DENSITY_FUNCTION_TYPE, Identifier.fromNamespaceAndPath("hoplite", "stretch"), Stretch.CODEC.codec());
        CLEAR_SPAWN_CHUNK_GENERATOR_CODEC = Registry.register(BuiltInRegistries.CHUNK_GENERATOR, Identifier.fromNamespaceAndPath("hoplite", "clear_spawn"), ClearSpawnChunkGenerator.CODEC);
    }
    
    public interface TransformerWithContext extends DensityFunction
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
    
    record MaxLerpCircle(DensityFunction input, DensityFunction inside, int x, int z, int distance, int lerpDistance) implements TransformerWithContext {
        public static final KeyDispatchDataCodec<MaxLerpCircle> CODEC;
        
        @Override
        public double transform(final DensityFunction.FunctionContext context, final double value) {
            final double dist = Math.sqrt(Math.pow(context.blockX() - this.x, 2.0) + Math.pow(context.blockZ() - this.z, 2.0));
            if (dist >= this.lerpDistance) {
                return value;
            }
            final double insideValue = Math.max(this.inside.compute(context), value);
            if (dist <= this.distance) {
                return insideValue;
            }
            final double fac = (dist - this.distance) / (this.lerpDistance - this.distance);
            final double smoothFac = 3.0 * fac * fac - 2.0 * fac * fac * fac;
            return Mth.lerp(smoothFac, insideValue, value);
        }
        
        @Override
        public DensityFunction mapAll(final DensityFunction.Visitor visitor) {
            return visitor.apply(new MaxLerpCircle(this.input.mapAll(visitor), this.inside.mapAll(visitor), this.x, this.z, this.distance, this.lerpDistance));
        }
        
        @Override
        public double minValue() {
            return this.input.minValue();
        }
        
        @Override
        public double maxValue() {
            return Math.max(this.input.maxValue(), this.inside.maxValue());
        }
        
        @Override
        public KeyDispatchDataCodec<? extends DensityFunction> codec() {
            return MaxLerpCircle.CODEC;
        }
        
        static {
            CODEC = KeyDispatchDataCodec.of((MapCodec<MaxLerpCircle>)RecordCodecBuilder.mapCodec(instance -> instance.group(DensityFunction.HOLDER_HELPER_CODEC.fieldOf("outside").forGetter(MaxLerpCircle::input), DensityFunction.HOLDER_HELPER_CODEC.fieldOf("inside").forGetter(MaxLerpCircle::inside), Codec.INT.fieldOf("x").forGetter(MaxLerpCircle::x), Codec.INT.fieldOf("z").forGetter(MaxLerpCircle::z), Codec.INT.fieldOf("distance").forGetter(MaxLerpCircle::distance), Codec.INT.fieldOf("lerp_distance").forGetter(MaxLerpCircle::lerpDistance)).apply(instance, MaxLerpCircle::new)));
        }
    }
    
    record LerpCircle(DensityFunction input, DensityFunction inside, int x, int z, int distance, int lerpDistance) implements TransformerWithContext {
        public static final KeyDispatchDataCodec<LerpCircle> CODEC;
        
        @Override
        public double transform(final DensityFunction.FunctionContext context, final double value) {
            final double dist = Math.sqrt(Math.pow(context.blockX() - this.x, 2.0) + Math.pow(context.blockZ() - this.z, 2.0));
            if (dist <= this.distance) {
                return this.inside.compute(context);
            }
            if (dist >= this.lerpDistance) {
                return value;
            }
            final double fac = (dist - this.distance) / (this.lerpDistance - this.distance);
            final double smoothFac = 3.0 * fac * fac - 2.0 * fac * fac * fac;
            return Mth.lerp(smoothFac, this.inside.compute(context), value);
        }
        
        @Override
        public DensityFunction mapAll(final DensityFunction.Visitor visitor) {
            return visitor.apply(new LerpCircle(this.input.mapAll(visitor), this.inside.mapAll(visitor), this.x, this.z, this.distance, this.lerpDistance));
        }
        
        @Override
        public double minValue() {
            return Math.min(this.input.minValue(), this.inside.minValue());
        }
        
        @Override
        public double maxValue() {
            return Math.max(this.input.maxValue(), this.inside.maxValue());
        }
        
        @Override
        public KeyDispatchDataCodec<? extends DensityFunction> codec() {
            return LerpCircle.CODEC;
        }
        
        static {
            CODEC = KeyDispatchDataCodec.of((MapCodec<LerpCircle>)RecordCodecBuilder.mapCodec(instance -> instance.group(DensityFunction.HOLDER_HELPER_CODEC.fieldOf("outside").forGetter(LerpCircle::input), DensityFunction.HOLDER_HELPER_CODEC.fieldOf("inside").forGetter(LerpCircle::inside), Codec.INT.fieldOf("x").forGetter(LerpCircle::x), Codec.INT.fieldOf("z").forGetter(LerpCircle::z), Codec.INT.fieldOf("distance").forGetter(LerpCircle::distance), Codec.INT.fieldOf("lerp_distance").forGetter(LerpCircle::lerpDistance)).apply(instance, LerpCircle::new)));
        }
    }
    
    record LerpBox(DensityFunction input, DensityFunction inside, int x, int z, int distance, int lerpDistance, int roundedness) implements TransformerWithContext {
        public static final KeyDispatchDataCodec<LerpBox> CODEC;
        
        @Override
        public double transform(final DensityFunction.FunctionContext context, final double value) {
            final double dist = distFromSquare(context.blockX() - this.x, context.blockZ() - this.z, this.distance, this.roundedness);
            if (dist <= 0.0) {
                return this.inside.compute(context);
            }
            if (dist >= this.lerpDistance - this.distance) {
                return value;
            }
            final double fac = dist / (this.lerpDistance - this.distance);
            final double smoothFac = 3.0 * fac * fac - 2.0 * fac * fac * fac;
            return Mth.lerp(smoothFac, this.inside.compute(context), value);
        }
        
        @Override
        public DensityFunction mapAll(final DensityFunction.Visitor visitor) {
            return visitor.apply(new LerpBox(this.input.mapAll(visitor), this.inside.mapAll(visitor), this.x, this.z, this.distance, this.lerpDistance, this.roundedness));
        }
        
        @Override
        public double minValue() {
            return Math.min(this.input.minValue(), this.inside.minValue());
        }
        
        @Override
        public double maxValue() {
            return Math.max(this.input.maxValue(), this.inside.maxValue());
        }
        
        @Override
        public KeyDispatchDataCodec<? extends DensityFunction> codec() {
            return LerpBox.CODEC;
        }
        
        private static double distFromSquare(final double x, final double y, final double radius, final double roundedness) {
            final double dX = Math.abs(x) - radius + roundedness;
            final double dY = Math.abs(y) - radius + roundedness;
            return Math.min(Math.max(dX, dY), 0.0) + Math.sqrt(((dX > 0.0) ? (dX * dX) : 0.0) + ((dY > 0.0) ? (dY * dY) : 0.0)) - roundedness;
        }
        
        static {
            CODEC = KeyDispatchDataCodec.of((MapCodec<LerpBox>)RecordCodecBuilder.mapCodec(instance -> instance.group(DensityFunction.HOLDER_HELPER_CODEC.fieldOf("outside").forGetter(LerpBox::input), DensityFunction.HOLDER_HELPER_CODEC.fieldOf("inside").forGetter(LerpBox::inside), Codec.INT.fieldOf("x").forGetter(LerpBox::x), Codec.INT.fieldOf("z").forGetter(LerpBox::z), Codec.INT.fieldOf("distance").forGetter(LerpBox::distance), Codec.INT.fieldOf("lerp_distance").forGetter(LerpBox::lerpDistance), Codec.INT.optionalFieldOf("roundedness", 0).forGetter(LerpBox::roundedness)).apply(instance, LerpBox::new)));
        }
    }
    
    record Segmenting(DensityFunction input, int segmentCount) implements DensityFunction {
        public static final KeyDispatchDataCodec<Segmenting> CODEC;
        
        @Override
        public double compute(final FunctionContext context) {
            int segmentIdx = (int)Math.floor(this.segmentCount * (Math.atan2(context.blockZ(), context.blockX()) + 3.141592653589793) / 6.283185307179586);
            if (segmentIdx == this.segmentCount) {
                segmentIdx = 0;
            }
            return this.input.compute(new SinglePointContext(segmentIdx * 84945, context.blockY(), segmentIdx * -2417));
        }
        
        @Override
        public void fillArray(final double[] array, final ContextProvider contextProvider) {
            contextProvider.fillAllDirectly(array, this);
        }
        
        @Override
        public DensityFunction mapAll(final Visitor visitor) {
            return visitor.apply(new Segmenting(this.input.mapAll(visitor), this.segmentCount));
        }
        
        @Override
        public double minValue() {
            return this.input.minValue();
        }
        
        @Override
        public double maxValue() {
            return this.input.maxValue();
        }
        
        @Override
        public KeyDispatchDataCodec<? extends DensityFunction> codec() {
            return Segmenting.CODEC;
        }
        
        static {
            CODEC = KeyDispatchDataCodec.of((MapCodec<Segmenting>)RecordCodecBuilder.mapCodec(instance -> instance.group(DensityFunction.HOLDER_HELPER_CODEC.fieldOf("input").forGetter(Segmenting::input), Codec.INT.fieldOf("segment_count").forGetter(Segmenting::segmentCount)).apply(instance, Segmenting::new)));
        }
    }
    
    public static final class SegmentingValues implements DensityFunction
    {
        public static final KeyDispatchDataCodec<SegmentingValues> CODEC;
        private final int segmentCount;
        private final double[][] possibleValues;
        private final int column;
        private final long seed;
        private final double minValue;
        private final double maxValue;
        private final double[] precomputedValues;
        
        public SegmentingValues(final int segmentCount, final double[][] possibleValues, final int column) {
            this(segmentCount, possibleValues, column, 0L);
        }
        
        public SegmentingValues(final int segmentCount, final double[][] possibleValues, final int column, final long seed) {
            this.segmentCount = segmentCount;
            this.possibleValues = possibleValues;
            this.column = column;
            this.seed = seed;
            double minValue = Double.MAX_VALUE;
            double maxValue = Double.MIN_VALUE;
            for (final double[] array : this.possibleValues) {
                final double[] possibleValue = array;
                for (final double value : array) {
                    if (value < minValue) {
                        minValue = value;
                    }
                    if (value > maxValue) {
                        maxValue = value;
                    }
                }
            }
            this.minValue = minValue;
            this.maxValue = maxValue;
            final RandomSource random = RandomSource.create(seed);
            final ArrayList<Double> list;
            final ArrayList<Double> values = list = Arrays.stream(possibleValues).map(d -> (column < d.length) ? d[column] : 0.0).collect((Collector<? super Object, ?, ArrayList<Double>>)Collectors.toCollection((Supplier<R>)ArrayList::new));
            final RandomSource obj = random;
            Objects.requireNonNull(obj);
            Collections.shuffle(list, obj::nextLong);
            this.precomputedValues = values.stream().mapToDouble($ -> $).limit(this.segmentCount).toArray();
        }
        
        @Override
        public double compute(final FunctionContext context) {
            int segmentIdx = (int)Math.floor(this.segmentCount * (Math.atan2(context.blockZ(), context.blockX()) + 3.141592653589793) / 6.283185307179586);
            if (segmentIdx == this.segmentCount) {
                segmentIdx = 0;
            }
            return this.precomputedValues[segmentIdx];
        }
        
        @Override
        public void fillArray(final double[] array, final ContextProvider contextProvider) {
            contextProvider.fillAllDirectly(array, this);
        }
        
        @Override
        public DensityFunction mapAll(final Visitor visitor) {
            return visitor.apply(this);
        }
        
        @Override
        public double minValue() {
            return this.minValue;
        }
        
        @Override
        public double maxValue() {
            return this.maxValue;
        }
        
        @Override
        public KeyDispatchDataCodec<? extends DensityFunction> codec() {
            return SegmentingValues.CODEC;
        }
        
        public int segmentCount() {
            return this.segmentCount;
        }
        
        public double[][] possibleValues() {
            return this.possibleValues;
        }
        
        public int column() {
            return this.column;
        }
        
        @Override
        public boolean equals(final Object obj) {
            if (obj == this) {
                return true;
            }
            if (obj == null || obj.getClass() != this.getClass()) {
                return false;
            }
            final SegmentingValues that = (SegmentingValues)obj;
            return this.segmentCount == that.segmentCount && Arrays.deepEquals(this.possibleValues, that.possibleValues) && this.column == that.column && this.seed == that.seed;
        }
        
        @Override
        public int hashCode() {
            return Objects.hash(this.segmentCount, Arrays.deepHashCode(this.possibleValues), this.column, this.seed);
        }
        
        @Override
        public String toString() {
            return "SegmentingValues[segmentCount=" + this.segmentCount + ", possibleValues=" + Arrays.deepToString(this.possibleValues) + ", column=" + this.column + ", seed=" + this.seed;
        }
        
        public DensityFunction withSeed(final long seed) {
            return new SegmentingValues(this.segmentCount, this.possibleValues, this.column, seed);
        }
        
        static {
            CODEC = KeyDispatchDataCodec.of((MapCodec<SegmentingValues>)RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.INT.fieldOf("segment_count").forGetter(SegmentingValues::segmentCount), Codec.DOUBLE.listOf().listOf().xmap(ll -> ll.stream().map(l -> l.stream().mapToDouble($ -> $).toArray()).toArray(x$0 -> new double[x$0][]), aa -> Arrays.stream(aa).map(a -> Arrays.stream(a).boxed().toList()).toList()).fieldOf("possible_values").forGetter(SegmentingValues::possibleValues), Codec.INT.fieldOf("column").forGetter(SegmentingValues::column)).apply(instance, SegmentingValues::new)));
        }
    }
    
    record Stretch(DensityFunction input, Optional<Double> min, Optional<Double> max) implements TransformerWithContext {
        public static final KeyDispatchDataCodec<Stretch> CODEC;
        
        @Override
        public double transform(final DensityFunction.FunctionContext context, final double value) {
            final double x = (value - this.minValue()) / (this.maxValue() - this.minValue());
            final double y = (x < 0.5) ? (8.0 * x * x * x * x) : (1.0 - Math.pow(-2.0 * x + 2.0, 4.0) / 2.0);
            return y * (this.maxValue() - this.minValue()) + this.minValue();
        }
        
        @Override
        public DensityFunction mapAll(final DensityFunction.Visitor visitor) {
            return visitor.apply(new Stretch(this.input.mapAll(visitor), this.min, this.max));
        }
        
        @Override
        public double minValue() {
            final Optional<Double> min = this.min;
            final DensityFunction input = this.input;
            Objects.requireNonNull(input);
            return min.orElseGet(input::minValue);
        }
        
        @Override
        public double maxValue() {
            final Optional<Double> max = this.max;
            final DensityFunction input = this.input;
            Objects.requireNonNull(input);
            return max.orElseGet(input::maxValue);
        }
        
        @Override
        public KeyDispatchDataCodec<? extends DensityFunction> codec() {
            return Stretch.CODEC;
        }
        
        static {
            CODEC = KeyDispatchDataCodec.of((MapCodec<Stretch>)RecordCodecBuilder.mapCodec(instance -> instance.group(DensityFunction.HOLDER_HELPER_CODEC.fieldOf("input").forGetter(Stretch::input), Codec.DOUBLE.optionalFieldOf("min").forGetter(Stretch::min), Codec.DOUBLE.optionalFieldOf("max").forGetter(Stretch::max)).apply(instance, Stretch::new)));
        }
    }
    
    public static class ClearSpawnChunkGenerator extends NoiseBasedChunkGenerator
    {
        public static MapCodec<ClearSpawnChunkGenerator> CODEC;
        private final DensityFunction featureDensityFunction;
        private final DensityFunction structureDensityFunction;
        private final int lavaLevel;
        
        public ClearSpawnChunkGenerator(final BiomeSource biomeSource, final Holder<NoiseGeneratorSettings> settings, final DensityFunction featureDensityFunction, final DensityFunction structureDensityFunction, final int lavaLevel) {
            super(biomeSource, settings);
            this.featureDensityFunction = featureDensityFunction;
            this.structureDensityFunction = structureDensityFunction;
            this.lavaLevel = lavaLevel;
            this.globalFluidPicker = Suppliers.memoize(() -> this.createFluidPicker(settings.value()));
        }
        
        private Aquifer.FluidPicker createFluidPicker(final NoiseGeneratorSettings settings) {
            final int seaLevel = settings.seaLevel();
            final Aquifer.FluidStatus lava = new Aquifer.FluidStatus(this.lavaLevel, Blocks.LAVA.defaultBlockState());
            final Aquifer.FluidStatus sea = new Aquifer.FluidStatus(seaLevel, settings.defaultFluid());
            return (x, y, z) -> (y < Math.min(this.lavaLevel, seaLevel)) ? lava : sea;
        }
        
        @Override
        protected MapCodec<ClearSpawnChunkGenerator> codec() {
            return ClearSpawnChunkGenerator.CODEC;
        }
        
        @Override
        public void applyBiomeDecoration(final WorldGenLevel level, final ChunkAccess chunk, final StructureManager structureManager) {
            if (this.featureDensityFunction.compute(new DensityFunction.SinglePointContext(chunk.getPos().getMiddleBlockX(), 0, chunk.getPos().getMiddleBlockZ())) > 0.0) {
                super.applyBiomeDecoration(level, chunk, structureManager);
            }
        }
        
        @Override
        public void applyCarvers(final WorldGenRegion level, final long seed, final RandomState random, final BiomeManager biomeManager, final StructureManager structureManager, final ChunkAccess chunk) {
            if (this.featureDensityFunction.compute(new DensityFunction.SinglePointContext(chunk.getPos().getMiddleBlockX(), 0, chunk.getPos().getMiddleBlockZ())) > 0.0) {
                super.applyCarvers(level, seed, random, biomeManager, structureManager, chunk);
            }
        }
        
        @Override
        public void createStructures(final RegistryAccess registryAccess, final ChunkGeneratorStructureState structureState, final StructureManager structureManager, final ChunkAccess chunk, final StructureTemplateManager structureTemplateManager, final ResourceKey<Level> level) {
            if (this.structureDensityFunction.compute(new DensityFunction.SinglePointContext(chunk.getPos().getMiddleBlockX(), 0, chunk.getPos().getMiddleBlockZ())) > 0.0) {
                super.createStructures(registryAccess, structureState, structureManager, chunk, structureTemplateManager, level);
            }
        }
        
        static {
            ClearSpawnChunkGenerator.CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(BiomeSource.CODEC.fieldOf("biome_source").forGetter(c -> c.biomeSource), NoiseGeneratorSettings.CODEC.fieldOf("settings").forGetter(c -> c.generatorSettings()), DensityFunction.HOLDER_HELPER_CODEC.fieldOf("feature_density").forGetter(c -> c.featureDensityFunction), DensityFunction.HOLDER_HELPER_CODEC.optionalFieldOf("structure_density", DensityFunctions.constant(1.0)).forGetter(c -> c.structureDensityFunction), Codec.INT.optionalFieldOf("lava_level", -54).forGetter(c -> c.lavaLevel)).apply(instance, ClearSpawnChunkGenerator::new));
        }
    }
}
