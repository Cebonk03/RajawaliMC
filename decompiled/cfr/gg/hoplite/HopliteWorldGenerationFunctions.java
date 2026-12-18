/*
 * Decompiled with CFR 0.152.
 */
package gg.hoplite;

import com.google.common.base.Suppliers;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.Aquifer;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.DensityFunctions;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

public class HopliteWorldGenerationFunctions {
    public static final MapCodec<LerpCircle> LERP_CIRCLE_CODEC = Registry.register(BuiltInRegistries.DENSITY_FUNCTION_TYPE, Identifier.fromNamespaceAndPath("hoplite", "lerp_circle"), LerpCircle.CODEC.codec());
    public static final MapCodec<MaxLerpCircle> MAX_LERP_CIRCLE_CODEC = Registry.register(BuiltInRegistries.DENSITY_FUNCTION_TYPE, Identifier.fromNamespaceAndPath("hoplite", "max_lerp_circle"), MaxLerpCircle.CODEC.codec());
    public static final MapCodec<LerpBox> LERP_BOX_CODEC = Registry.register(BuiltInRegistries.DENSITY_FUNCTION_TYPE, Identifier.fromNamespaceAndPath("hoplite", "lerp_box"), LerpBox.CODEC.codec());
    public static final MapCodec<Segmenting> SEGMENTING_CODEC = Registry.register(BuiltInRegistries.DENSITY_FUNCTION_TYPE, Identifier.fromNamespaceAndPath("hoplite", "segmenting"), Segmenting.CODEC.codec());
    public static final MapCodec<SegmentingValues> SEGMENTING_VALUES_CODEC = Registry.register(BuiltInRegistries.DENSITY_FUNCTION_TYPE, Identifier.fromNamespaceAndPath("hoplite", "segmenting_values"), SegmentingValues.CODEC.codec());
    public static final MapCodec<Stretch> STRETCH_CODEC = Registry.register(BuiltInRegistries.DENSITY_FUNCTION_TYPE, Identifier.fromNamespaceAndPath("hoplite", "stretch"), Stretch.CODEC.codec());
    public static final MapCodec<ClearSpawnChunkGenerator> CLEAR_SPAWN_CHUNK_GENERATOR_CODEC = Registry.register(BuiltInRegistries.CHUNK_GENERATOR, Identifier.fromNamespaceAndPath("hoplite", "clear_spawn"), ClearSpawnChunkGenerator.CODEC);
    private static transient /* synthetic */ String KTtTLxrBrm = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void init() {
    }

    public record LerpCircle(DensityFunction input, DensityFunction inside, int x, int z, int distance, int lerpDistance) implements TransformerWithContext
    {
        public static final KeyDispatchDataCodec<LerpCircle> CODEC = KeyDispatchDataCodec.of(RecordCodecBuilder.mapCodec(instance -> instance.group(((MapCodec)DensityFunction.HOLDER_HELPER_CODEC.fieldOf("outside")).forGetter(LerpCircle::input), ((MapCodec)DensityFunction.HOLDER_HELPER_CODEC.fieldOf("inside")).forGetter(LerpCircle::inside), ((MapCodec)Codec.INT.fieldOf("x")).forGetter(LerpCircle::x), ((MapCodec)Codec.INT.fieldOf("z")).forGetter(LerpCircle::z), ((MapCodec)Codec.INT.fieldOf("distance")).forGetter(LerpCircle::distance), ((MapCodec)Codec.INT.fieldOf("lerp_distance")).forGetter(LerpCircle::lerpDistance)).apply((Applicative<LerpCircle, ?>)instance, LerpCircle::new)));
        private static transient /* synthetic */ String lqHDlNscWK = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        @Override
        public double transform(DensityFunction.FunctionContext context, double value) {
            double dist = Math.sqrt(Math.pow(context.blockX() - this.x, 2.0) + Math.pow(context.blockZ() - this.z, 2.0));
            if (dist <= (double)this.distance) {
                return this.inside.compute(context);
            }
            if (dist >= (double)this.lerpDistance) {
                return value;
            }
            double fac = (dist - (double)this.distance) / (double)(this.lerpDistance - this.distance);
            double smoothFac = 3.0 * fac * fac - 2.0 * fac * fac * fac;
            return Mth.lerp(smoothFac, this.inside.compute(context), value);
        }

        @Override
        public DensityFunction mapAll(DensityFunction.Visitor visitor) {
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
            return CODEC;
        }
    }

    public record MaxLerpCircle(DensityFunction input, DensityFunction inside, int x, int z, int distance, int lerpDistance) implements TransformerWithContext
    {
        public static final KeyDispatchDataCodec<MaxLerpCircle> CODEC = KeyDispatchDataCodec.of(RecordCodecBuilder.mapCodec(instance -> instance.group(((MapCodec)DensityFunction.HOLDER_HELPER_CODEC.fieldOf("outside")).forGetter(MaxLerpCircle::input), ((MapCodec)DensityFunction.HOLDER_HELPER_CODEC.fieldOf("inside")).forGetter(MaxLerpCircle::inside), ((MapCodec)Codec.INT.fieldOf("x")).forGetter(MaxLerpCircle::x), ((MapCodec)Codec.INT.fieldOf("z")).forGetter(MaxLerpCircle::z), ((MapCodec)Codec.INT.fieldOf("distance")).forGetter(MaxLerpCircle::distance), ((MapCodec)Codec.INT.fieldOf("lerp_distance")).forGetter(MaxLerpCircle::lerpDistance)).apply((Applicative<MaxLerpCircle, ?>)instance, MaxLerpCircle::new)));
        private static transient /* synthetic */ String kVVkRgcAwX = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        @Override
        public double transform(DensityFunction.FunctionContext context, double value) {
            double dist = Math.sqrt(Math.pow(context.blockX() - this.x, 2.0) + Math.pow(context.blockZ() - this.z, 2.0));
            if (dist >= (double)this.lerpDistance) {
                return value;
            }
            double insideValue = Math.max(this.inside.compute(context), value);
            if (dist <= (double)this.distance) {
                return insideValue;
            }
            double fac = (dist - (double)this.distance) / (double)(this.lerpDistance - this.distance);
            double smoothFac = 3.0 * fac * fac - 2.0 * fac * fac * fac;
            return Mth.lerp(smoothFac, insideValue, value);
        }

        @Override
        public DensityFunction mapAll(DensityFunction.Visitor visitor) {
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
            return CODEC;
        }
    }

    public record LerpBox(DensityFunction input, DensityFunction inside, int x, int z, int distance, int lerpDistance, int roundedness) implements TransformerWithContext
    {
        public static final KeyDispatchDataCodec<LerpBox> CODEC = KeyDispatchDataCodec.of(RecordCodecBuilder.mapCodec(instance -> instance.group(((MapCodec)DensityFunction.HOLDER_HELPER_CODEC.fieldOf("outside")).forGetter(LerpBox::input), ((MapCodec)DensityFunction.HOLDER_HELPER_CODEC.fieldOf("inside")).forGetter(LerpBox::inside), ((MapCodec)Codec.INT.fieldOf("x")).forGetter(LerpBox::x), ((MapCodec)Codec.INT.fieldOf("z")).forGetter(LerpBox::z), ((MapCodec)Codec.INT.fieldOf("distance")).forGetter(LerpBox::distance), ((MapCodec)Codec.INT.fieldOf("lerp_distance")).forGetter(LerpBox::lerpDistance), Codec.INT.optionalFieldOf("roundedness", 0).forGetter(LerpBox::roundedness)).apply((Applicative<LerpBox, ?>)instance, LerpBox::new)));
        private static transient /* synthetic */ String mAuJPOPrkV = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        @Override
        public double transform(DensityFunction.FunctionContext context, double value) {
            double dist = LerpBox.distFromSquare(context.blockX() - this.x, context.blockZ() - this.z, this.distance, this.roundedness);
            if (dist <= 0.0) {
                return this.inside.compute(context);
            }
            if (dist >= (double)(this.lerpDistance - this.distance)) {
                return value;
            }
            double fac = dist / (double)(this.lerpDistance - this.distance);
            double smoothFac = 3.0 * fac * fac - 2.0 * fac * fac * fac;
            return Mth.lerp(smoothFac, this.inside.compute(context), value);
        }

        @Override
        public DensityFunction mapAll(DensityFunction.Visitor visitor) {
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
            return CODEC;
        }

        private static double distFromSquare(double x, double y, double radius, double roundedness) {
            double dX = Math.abs(x) - radius + roundedness;
            double dY = Math.abs(y) - radius + roundedness;
            return Math.min(Math.max(dX, dY), 0.0) + Math.sqrt((dX > 0.0 ? dX * dX : 0.0) + (dY > 0.0 ? dY * dY : 0.0)) - roundedness;
        }
    }

    public record Segmenting(DensityFunction input, int segmentCount) implements DensityFunction
    {
        public static final KeyDispatchDataCodec<Segmenting> CODEC = KeyDispatchDataCodec.of(RecordCodecBuilder.mapCodec(instance -> instance.group(((MapCodec)DensityFunction.HOLDER_HELPER_CODEC.fieldOf("input")).forGetter(Segmenting::input), ((MapCodec)Codec.INT.fieldOf("segment_count")).forGetter(Segmenting::segmentCount)).apply((Applicative<Segmenting, ?>)instance, Segmenting::new)));
        private static transient /* synthetic */ String eiDWGxkvnG = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        @Override
        public double compute(DensityFunction.FunctionContext context) {
            int segmentIdx = (int)Math.floor((double)this.segmentCount * (Math.atan2(context.blockZ(), context.blockX()) + Math.PI) / (Math.PI * 2));
            if (segmentIdx == this.segmentCount) {
                segmentIdx = 0;
            }
            return this.input.compute(new DensityFunction.SinglePointContext(segmentIdx * 84945, context.blockY(), segmentIdx * -2417));
        }

        @Override
        public void fillArray(double[] array, DensityFunction.ContextProvider contextProvider) {
            contextProvider.fillAllDirectly(array, this);
        }

        @Override
        public DensityFunction mapAll(DensityFunction.Visitor visitor) {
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
            return CODEC;
        }
    }

    public static final class SegmentingValues
    implements DensityFunction {
        public static final KeyDispatchDataCodec<SegmentingValues> CODEC = KeyDispatchDataCodec.of(RecordCodecBuilder.mapCodec(instance -> instance.group(((MapCodec)Codec.INT.fieldOf("segment_count")).forGetter(SegmentingValues::segmentCount), ((MapCodec)Codec.DOUBLE.listOf().listOf().xmap(ll -> (double[][])ll.stream().map(l -> l.stream().mapToDouble($ -> $).toArray()).toArray(x$0 -> new double[x$0][]), aa -> Arrays.stream(aa).map(a -> Arrays.stream(a).boxed().toList()).toList()).fieldOf("possible_values")).forGetter(SegmentingValues::possibleValues), ((MapCodec)Codec.INT.fieldOf("column")).forGetter(SegmentingValues::column)).apply((Applicative<SegmentingValues, ?>)instance, SegmentingValues::new)));
        private final int segmentCount;
        private final double[][] possibleValues;
        private final int column;
        private final long seed;
        private final double minValue;
        private final double maxValue;
        private final double[] precomputedValues;
        private static transient /* synthetic */ String PdoNEWHbbh = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public SegmentingValues(int segmentCount, double[][] possibleValues, int column) {
            this(segmentCount, possibleValues, column, 0L);
        }

        public SegmentingValues(int segmentCount, double[][] possibleValues, int column, long seed) {
            this.segmentCount = segmentCount;
            this.possibleValues = possibleValues;
            this.column = column;
            this.seed = seed;
            double minValue = Double.MAX_VALUE;
            double maxValue = Double.MIN_VALUE;
            double[][] dArray = this.possibleValues;
            int n = dArray.length;
            for (int i = 0; i < n; ++i) {
                double[] possibleValue;
                for (double value : possibleValue = dArray[i]) {
                    if (value < minValue) {
                        minValue = value;
                    }
                    if (!(value > maxValue)) continue;
                    maxValue = value;
                }
            }
            this.minValue = minValue;
            this.maxValue = maxValue;
            RandomSource random = RandomSource.create(seed);
            ArrayList values = Arrays.stream(possibleValues).map(d -> column < ((double[])d).length ? d[column] : 0.0).collect(Collectors.toCollection(ArrayList::new));
            Collections.shuffle(values, random::nextLong);
            this.precomputedValues = values.stream().mapToDouble($ -> $).limit(this.segmentCount).toArray();
        }

        @Override
        public double compute(DensityFunction.FunctionContext context) {
            int segmentIdx = (int)Math.floor((double)this.segmentCount * (Math.atan2(context.blockZ(), context.blockX()) + Math.PI) / (Math.PI * 2));
            if (segmentIdx == this.segmentCount) {
                segmentIdx = 0;
            }
            return this.precomputedValues[segmentIdx];
        }

        @Override
        public void fillArray(double[] array, DensityFunction.ContextProvider contextProvider) {
            contextProvider.fillAllDirectly(array, this);
        }

        @Override
        public DensityFunction mapAll(DensityFunction.Visitor visitor) {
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
            return CODEC;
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

        public boolean equals(Object obj) {
            if (obj == this) {
                return true;
            }
            if (obj == null || obj.getClass() != this.getClass()) {
                return false;
            }
            SegmentingValues that = (SegmentingValues)obj;
            return this.segmentCount == that.segmentCount && Arrays.deepEquals((Object[])this.possibleValues, (Object[])that.possibleValues) && this.column == that.column && this.seed == that.seed;
        }

        public int hashCode() {
            return Objects.hash(this.segmentCount, Arrays.deepHashCode((Object[])this.possibleValues), this.column, this.seed);
        }

        public String toString() {
            return "SegmentingValues[segmentCount=" + this.segmentCount + ", possibleValues=" + Arrays.deepToString((Object[])this.possibleValues) + ", column=" + this.column + ", seed=" + this.seed + "]";
        }

        public DensityFunction withSeed(long seed) {
            return new SegmentingValues(this.segmentCount, this.possibleValues, this.column, seed);
        }
    }

    public record Stretch(DensityFunction input, Optional<Double> min, Optional<Double> max) implements TransformerWithContext
    {
        public static final KeyDispatchDataCodec<Stretch> CODEC = KeyDispatchDataCodec.of(RecordCodecBuilder.mapCodec(instance -> instance.group(((MapCodec)DensityFunction.HOLDER_HELPER_CODEC.fieldOf("input")).forGetter(Stretch::input), Codec.DOUBLE.optionalFieldOf("min").forGetter(Stretch::min), Codec.DOUBLE.optionalFieldOf("max").forGetter(Stretch::max)).apply((Applicative<Stretch, ?>)instance, Stretch::new)));
        private static transient /* synthetic */ String sPNnefmgIm = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        @Override
        public double transform(DensityFunction.FunctionContext context, double value) {
            double x = (value - this.minValue()) / (this.maxValue() - this.minValue());
            double y = x < 0.5 ? 8.0 * x * x * x * x : 1.0 - Math.pow(-2.0 * x + 2.0, 4.0) / 2.0;
            return y * (this.maxValue() - this.minValue()) + this.minValue();
        }

        @Override
        public DensityFunction mapAll(DensityFunction.Visitor visitor) {
            return visitor.apply(new Stretch(this.input.mapAll(visitor), this.min, this.max));
        }

        @Override
        public double minValue() {
            return this.min.orElseGet(this.input::minValue);
        }

        @Override
        public double maxValue() {
            return this.max.orElseGet(this.input::maxValue);
        }

        @Override
        public KeyDispatchDataCodec<? extends DensityFunction> codec() {
            return CODEC;
        }
    }

    public static class ClearSpawnChunkGenerator
    extends NoiseBasedChunkGenerator {
        public static MapCodec<ClearSpawnChunkGenerator> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(((MapCodec)BiomeSource.CODEC.fieldOf("biome_source")).forGetter(c -> c.biomeSource), ((MapCodec)NoiseGeneratorSettings.CODEC.fieldOf("settings")).forGetter(c -> c.generatorSettings()), ((MapCodec)DensityFunction.HOLDER_HELPER_CODEC.fieldOf("feature_density")).forGetter(c -> c.featureDensityFunction), DensityFunction.HOLDER_HELPER_CODEC.optionalFieldOf("structure_density", DensityFunctions.constant(1.0)).forGetter(c -> c.structureDensityFunction), Codec.INT.optionalFieldOf("lava_level", -54).forGetter(c -> c.lavaLevel)).apply((Applicative<ClearSpawnChunkGenerator, ?>)instance, ClearSpawnChunkGenerator::new));
        private final DensityFunction featureDensityFunction;
        private final DensityFunction structureDensityFunction;
        private final int lavaLevel;
        private static transient /* synthetic */ String EHFvQGipHu = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public ClearSpawnChunkGenerator(BiomeSource biomeSource, Holder<NoiseGeneratorSettings> settings, DensityFunction featureDensityFunction, DensityFunction structureDensityFunction, int lavaLevel) {
            super(biomeSource, settings);
            this.featureDensityFunction = featureDensityFunction;
            this.structureDensityFunction = structureDensityFunction;
            this.lavaLevel = lavaLevel;
            this.globalFluidPicker = Suppliers.memoize(() -> this.createFluidPicker((NoiseGeneratorSettings)settings.value()));
        }

        private Aquifer.FluidPicker createFluidPicker(NoiseGeneratorSettings settings) {
            int seaLevel = settings.seaLevel();
            Aquifer.FluidStatus lava = new Aquifer.FluidStatus(this.lavaLevel, Blocks.LAVA.defaultBlockState());
            Aquifer.FluidStatus sea = new Aquifer.FluidStatus(seaLevel, settings.defaultFluid());
            return (x, y, z) -> y < Math.min(this.lavaLevel, seaLevel) ? lava : sea;
        }

        protected MapCodec<ClearSpawnChunkGenerator> codec() {
            return CODEC;
        }

        @Override
        public void applyBiomeDecoration(WorldGenLevel level, ChunkAccess chunk, StructureManager structureManager) {
            DensityFunction.SinglePointContext singlePointContext = new DensityFunction.SinglePointContext(chunk.getPos().getMiddleBlockX(), 0, chunk.getPos().getMiddleBlockZ());
            if (this.featureDensityFunction.compute(singlePointContext) > 0.0) {
                super.applyBiomeDecoration(level, chunk, structureManager);
            }
        }

        @Override
        public void applyCarvers(WorldGenRegion level, long seed, RandomState random, BiomeManager biomeManager, StructureManager structureManager, ChunkAccess chunk) {
            DensityFunction.SinglePointContext singlePointContext = new DensityFunction.SinglePointContext(chunk.getPos().getMiddleBlockX(), 0, chunk.getPos().getMiddleBlockZ());
            if (this.featureDensityFunction.compute(singlePointContext) > 0.0) {
                super.applyCarvers(level, seed, random, biomeManager, structureManager, chunk);
            }
        }

        @Override
        public void createStructures(RegistryAccess registryAccess, ChunkGeneratorStructureState structureState, StructureManager structureManager, ChunkAccess chunk, StructureTemplateManager structureTemplateManager, ResourceKey<Level> level) {
            DensityFunction.SinglePointContext singlePointContext = new DensityFunction.SinglePointContext(chunk.getPos().getMiddleBlockX(), 0, chunk.getPos().getMiddleBlockZ());
            if (this.structureDensityFunction.compute(singlePointContext) > 0.0) {
                super.createStructures(registryAccess, structureState, structureManager, chunk, structureTemplateManager, level);
            }
        }
    }

    public static interface TransformerWithContext
    extends DensityFunction {
        public DensityFunction input();

        @Override
        default public double compute(DensityFunction.FunctionContext context) {
            return this.transform(context, this.input().compute(context));
        }

        @Override
        default public void fillArray(double[] array, DensityFunction.ContextProvider contextProvider) {
            this.input().fillArray(array, contextProvider);
            for (int i = 0; i < array.length; ++i) {
                array[i] = this.transform(contextProvider.forIndex(i), array[i]);
            }
        }

        public double transform(DensityFunction.FunctionContext var1, double var2);
    }
}

