package gg.hoplite;

import com.google.common.base.Suppliers;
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
   public static final MapCodec<HopliteWorldGenerationFunctions.LerpCircle> LERP_CIRCLE_CODEC = Registry.register(
      BuiltInRegistries.DENSITY_FUNCTION_TYPE,
      Identifier.fromNamespaceAndPath("hoplite", "lerp_circle"),
      HopliteWorldGenerationFunctions.LerpCircle.CODEC.codec()
   );
   public static final MapCodec<HopliteWorldGenerationFunctions.MaxLerpCircle> MAX_LERP_CIRCLE_CODEC = Registry.register(
      BuiltInRegistries.DENSITY_FUNCTION_TYPE,
      Identifier.fromNamespaceAndPath("hoplite", "max_lerp_circle"),
      HopliteWorldGenerationFunctions.MaxLerpCircle.CODEC.codec()
   );
   public static final MapCodec<HopliteWorldGenerationFunctions.LerpBox> LERP_BOX_CODEC = Registry.register(
      BuiltInRegistries.DENSITY_FUNCTION_TYPE, Identifier.fromNamespaceAndPath("hoplite", "lerp_box"), HopliteWorldGenerationFunctions.LerpBox.CODEC.codec()
   );
   public static final MapCodec<HopliteWorldGenerationFunctions.Segmenting> SEGMENTING_CODEC = Registry.register(
      BuiltInRegistries.DENSITY_FUNCTION_TYPE,
      Identifier.fromNamespaceAndPath("hoplite", "segmenting"),
      HopliteWorldGenerationFunctions.Segmenting.CODEC.codec()
   );
   public static final MapCodec<HopliteWorldGenerationFunctions.SegmentingValues> SEGMENTING_VALUES_CODEC = Registry.register(
      BuiltInRegistries.DENSITY_FUNCTION_TYPE,
      Identifier.fromNamespaceAndPath("hoplite", "segmenting_values"),
      HopliteWorldGenerationFunctions.SegmentingValues.CODEC.codec()
   );
   public static final MapCodec<HopliteWorldGenerationFunctions.Stretch> STRETCH_CODEC = Registry.register(
      BuiltInRegistries.DENSITY_FUNCTION_TYPE, Identifier.fromNamespaceAndPath("hoplite", "stretch"), HopliteWorldGenerationFunctions.Stretch.CODEC.codec()
   );
   public static final MapCodec<HopliteWorldGenerationFunctions.ClearSpawnChunkGenerator> CLEAR_SPAWN_CHUNK_GENERATOR_CODEC = Registry.register(
      BuiltInRegistries.CHUNK_GENERATOR,
      Identifier.fromNamespaceAndPath("hoplite", "clear_spawn"),
      HopliteWorldGenerationFunctions.ClearSpawnChunkGenerator.CODEC
   );

   public static void init() {
   }

   public static class ClearSpawnChunkGenerator extends NoiseBasedChunkGenerator {
      public static MapCodec<HopliteWorldGenerationFunctions.ClearSpawnChunkGenerator> CODEC = RecordCodecBuilder.mapCodec(
         instance -> instance.group(
               BiomeSource.CODEC.fieldOf("biome_source").forGetter(c -> c.biomeSource),
               NoiseGeneratorSettings.CODEC.fieldOf("settings").forGetter(c -> c.generatorSettings()),
               DensityFunction.HOLDER_HELPER_CODEC.fieldOf("feature_density").forGetter(c -> c.featureDensityFunction),
               DensityFunction.HOLDER_HELPER_CODEC
                  .optionalFieldOf("structure_density", DensityFunctions.constant(1.0))
                  .forGetter(c -> c.structureDensityFunction),
               Codec.INT.optionalFieldOf("lava_level", -54).forGetter(c -> c.lavaLevel)
            )
            .apply(instance, HopliteWorldGenerationFunctions.ClearSpawnChunkGenerator::new)
      );
      private final DensityFunction featureDensityFunction;
      private final DensityFunction structureDensityFunction;
      private final int lavaLevel;

      public ClearSpawnChunkGenerator(
         BiomeSource biomeSource,
         Holder<NoiseGeneratorSettings> settings,
         DensityFunction featureDensityFunction,
         DensityFunction structureDensityFunction,
         int lavaLevel
      ) {
         super(biomeSource, settings);
         this.featureDensityFunction = featureDensityFunction;
         this.structureDensityFunction = structureDensityFunction;
         this.lavaLevel = lavaLevel;
         this.globalFluidPicker = Suppliers.memoize(() -> this.createFluidPicker(settings.value()));
      }

      private Aquifer.FluidPicker createFluidPicker(NoiseGeneratorSettings settings) {
         int seaLevel = settings.seaLevel();
         Aquifer.FluidStatus lava = new Aquifer.FluidStatus(this.lavaLevel, Blocks.LAVA.defaultBlockState());
         Aquifer.FluidStatus sea = new Aquifer.FluidStatus(seaLevel, settings.defaultFluid());
         return (x, y, z) -> y < Math.min(this.lavaLevel, seaLevel) ? lava : sea;
      }

      @Override
      protected MapCodec<HopliteWorldGenerationFunctions.ClearSpawnChunkGenerator> codec() {
         return CODEC;
      }

      @Override
      public void applyBiomeDecoration(WorldGenLevel level, ChunkAccess chunk, StructureManager structureManager) {
         if (this.featureDensityFunction.compute(new DensityFunction.SinglePointContext(chunk.getPos().getMiddleBlockX(), 0, chunk.getPos().getMiddleBlockZ()))
            > 0.0) {
            super.applyBiomeDecoration(level, chunk, structureManager);
         }
      }

      @Override
      public void applyCarvers(
         WorldGenRegion level, long seed, RandomState random, BiomeManager biomeManager, StructureManager structureManager, ChunkAccess chunk
      ) {
         if (this.featureDensityFunction.compute(new DensityFunction.SinglePointContext(chunk.getPos().getMiddleBlockX(), 0, chunk.getPos().getMiddleBlockZ()))
            > 0.0) {
            super.applyCarvers(level, seed, random, biomeManager, structureManager, chunk);
         }
      }

      @Override
      public void createStructures(
         RegistryAccess registryAccess,
         ChunkGeneratorStructureState structureState,
         StructureManager structureManager,
         ChunkAccess chunk,
         StructureTemplateManager structureTemplateManager,
         ResourceKey<Level> level
      ) {
         if (this.structureDensityFunction
               .compute(new DensityFunction.SinglePointContext(chunk.getPos().getMiddleBlockX(), 0, chunk.getPos().getMiddleBlockZ()))
            > 0.0) {
            super.createStructures(registryAccess, structureState, structureManager, chunk, structureTemplateManager, level);
         }
      }
   }

   public record LerpBox(DensityFunction input, DensityFunction inside, int x, int z, int distance, int lerpDistance, int roundedness)
      implements HopliteWorldGenerationFunctions.TransformerWithContext {
      public static final KeyDispatchDataCodec<HopliteWorldGenerationFunctions.LerpBox> CODEC = KeyDispatchDataCodec.of(
         RecordCodecBuilder.mapCodec(
            instance -> instance.group(
                  DensityFunction.HOLDER_HELPER_CODEC.fieldOf("outside").forGetter(HopliteWorldGenerationFunctions.LerpBox::input),
                  DensityFunction.HOLDER_HELPER_CODEC.fieldOf("inside").forGetter(HopliteWorldGenerationFunctions.LerpBox::inside),
                  Codec.INT.fieldOf("x").forGetter(HopliteWorldGenerationFunctions.LerpBox::x),
                  Codec.INT.fieldOf("z").forGetter(HopliteWorldGenerationFunctions.LerpBox::z),
                  Codec.INT.fieldOf("distance").forGetter(HopliteWorldGenerationFunctions.LerpBox::distance),
                  Codec.INT.fieldOf("lerp_distance").forGetter(HopliteWorldGenerationFunctions.LerpBox::lerpDistance),
                  Codec.INT.optionalFieldOf("roundedness", 0).forGetter(HopliteWorldGenerationFunctions.LerpBox::roundedness)
               )
               .apply(instance, HopliteWorldGenerationFunctions.LerpBox::new)
         )
      );

      @Override
      public double transform(DensityFunction.FunctionContext context, double value) {
         double dist = distFromSquare(context.blockX() - this.x, context.blockZ() - this.z, this.distance, this.roundedness);
         if (dist <= 0.0) {
            return this.inside.compute(context);
         }

         if (dist >= this.lerpDistance - this.distance) {
            return value;
         }

         double fac = dist / (this.lerpDistance - this.distance);
         double smoothFac = 3.0 * fac * fac - 2.0 * fac * fac * fac;
         return Mth.lerp(smoothFac, this.inside.compute(context), value);
      }

      @Override
      public DensityFunction mapAll(DensityFunction.Visitor visitor) {
         return visitor.apply(
            new HopliteWorldGenerationFunctions.LerpBox(
               this.input.mapAll(visitor), this.inside.mapAll(visitor), this.x, this.z, this.distance, this.lerpDistance, this.roundedness
            )
         );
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

   public record LerpCircle(DensityFunction input, DensityFunction inside, int x, int z, int distance, int lerpDistance)
      implements HopliteWorldGenerationFunctions.TransformerWithContext {
      public static final KeyDispatchDataCodec<HopliteWorldGenerationFunctions.LerpCircle> CODEC = KeyDispatchDataCodec.of(
         RecordCodecBuilder.mapCodec(
            instance -> instance.group(
                  DensityFunction.HOLDER_HELPER_CODEC.fieldOf("outside").forGetter(HopliteWorldGenerationFunctions.LerpCircle::input),
                  DensityFunction.HOLDER_HELPER_CODEC.fieldOf("inside").forGetter(HopliteWorldGenerationFunctions.LerpCircle::inside),
                  Codec.INT.fieldOf("x").forGetter(HopliteWorldGenerationFunctions.LerpCircle::x),
                  Codec.INT.fieldOf("z").forGetter(HopliteWorldGenerationFunctions.LerpCircle::z),
                  Codec.INT.fieldOf("distance").forGetter(HopliteWorldGenerationFunctions.LerpCircle::distance),
                  Codec.INT.fieldOf("lerp_distance").forGetter(HopliteWorldGenerationFunctions.LerpCircle::lerpDistance)
               )
               .apply(instance, HopliteWorldGenerationFunctions.LerpCircle::new)
         )
      );

      @Override
      public double transform(DensityFunction.FunctionContext context, double value) {
         double dist = Math.sqrt(Math.pow(context.blockX() - this.x, 2.0) + Math.pow(context.blockZ() - this.z, 2.0));
         if (dist <= this.distance) {
            return this.inside.compute(context);
         }

         if (dist >= this.lerpDistance) {
            return value;
         }

         double fac = (dist - this.distance) / (this.lerpDistance - this.distance);
         double smoothFac = 3.0 * fac * fac - 2.0 * fac * fac * fac;
         return Mth.lerp(smoothFac, this.inside.compute(context), value);
      }

      @Override
      public DensityFunction mapAll(DensityFunction.Visitor visitor) {
         return visitor.apply(
            new HopliteWorldGenerationFunctions.LerpCircle(
               this.input.mapAll(visitor), this.inside.mapAll(visitor), this.x, this.z, this.distance, this.lerpDistance
            )
         );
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

   public record MaxLerpCircle(DensityFunction input, DensityFunction inside, int x, int z, int distance, int lerpDistance)
      implements HopliteWorldGenerationFunctions.TransformerWithContext {
      public static final KeyDispatchDataCodec<HopliteWorldGenerationFunctions.MaxLerpCircle> CODEC = KeyDispatchDataCodec.of(
         RecordCodecBuilder.mapCodec(
            instance -> instance.group(
                  DensityFunction.HOLDER_HELPER_CODEC.fieldOf("outside").forGetter(HopliteWorldGenerationFunctions.MaxLerpCircle::input),
                  DensityFunction.HOLDER_HELPER_CODEC.fieldOf("inside").forGetter(HopliteWorldGenerationFunctions.MaxLerpCircle::inside),
                  Codec.INT.fieldOf("x").forGetter(HopliteWorldGenerationFunctions.MaxLerpCircle::x),
                  Codec.INT.fieldOf("z").forGetter(HopliteWorldGenerationFunctions.MaxLerpCircle::z),
                  Codec.INT.fieldOf("distance").forGetter(HopliteWorldGenerationFunctions.MaxLerpCircle::distance),
                  Codec.INT.fieldOf("lerp_distance").forGetter(HopliteWorldGenerationFunctions.MaxLerpCircle::lerpDistance)
               )
               .apply(instance, HopliteWorldGenerationFunctions.MaxLerpCircle::new)
         )
      );

      @Override
      public double transform(DensityFunction.FunctionContext context, double value) {
         double dist = Math.sqrt(Math.pow(context.blockX() - this.x, 2.0) + Math.pow(context.blockZ() - this.z, 2.0));
         if (dist >= this.lerpDistance) {
            return value;
         }

         double insideValue = Math.max(this.inside.compute(context), value);
         if (dist <= this.distance) {
            return insideValue;
         }

         double fac = (dist - this.distance) / (this.lerpDistance - this.distance);
         double smoothFac = 3.0 * fac * fac - 2.0 * fac * fac * fac;
         return Mth.lerp(smoothFac, insideValue, value);
      }

      @Override
      public DensityFunction mapAll(DensityFunction.Visitor visitor) {
         return visitor.apply(
            new HopliteWorldGenerationFunctions.MaxLerpCircle(
               this.input.mapAll(visitor), this.inside.mapAll(visitor), this.x, this.z, this.distance, this.lerpDistance
            )
         );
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

   public record Segmenting(DensityFunction input, int segmentCount) implements DensityFunction {
      public static final KeyDispatchDataCodec<HopliteWorldGenerationFunctions.Segmenting> CODEC = KeyDispatchDataCodec.of(
         RecordCodecBuilder.mapCodec(
            instance -> instance.group(
                  DensityFunction.HOLDER_HELPER_CODEC.fieldOf("input").forGetter(HopliteWorldGenerationFunctions.Segmenting::input),
                  Codec.INT.fieldOf("segment_count").forGetter(HopliteWorldGenerationFunctions.Segmenting::segmentCount)
               )
               .apply(instance, HopliteWorldGenerationFunctions.Segmenting::new)
         )
      );

      @Override
      public double compute(DensityFunction.FunctionContext context) {
         int segmentIdx = (int)Math.floor(this.segmentCount * (Math.atan2(context.blockZ(), context.blockX()) + Math.PI) / (Math.PI * 2));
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
         return visitor.apply(new HopliteWorldGenerationFunctions.Segmenting(this.input.mapAll(visitor), this.segmentCount));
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

   public static final class SegmentingValues implements DensityFunction {
      public static final KeyDispatchDataCodec<HopliteWorldGenerationFunctions.SegmentingValues> CODEC = KeyDispatchDataCodec.of(
         RecordCodecBuilder.mapCodec(
            instance -> instance.group(
                  Codec.INT.fieldOf("segment_count").forGetter(HopliteWorldGenerationFunctions.SegmentingValues::segmentCount),
                  Codec.DOUBLE
                     .listOf()
                     .listOf()
                     .xmap(
                        ll -> ll.stream().map(l -> l.stream().mapToDouble($ -> $).toArray()).toArray(double[][]::new),
                        aa -> Arrays.stream(aa).map(a -> Arrays.stream(a).boxed().toList()).toList()
                     )
                     .fieldOf("possible_values")
                     .forGetter(HopliteWorldGenerationFunctions.SegmentingValues::possibleValues),
                  Codec.INT.fieldOf("column").forGetter(HopliteWorldGenerationFunctions.SegmentingValues::column)
               )
               .apply(instance, HopliteWorldGenerationFunctions.SegmentingValues::new)
         )
      );
      private final int segmentCount;
      private final double[][] possibleValues;
      private final int column;
      private final long seed;
      private final double minValue;
      private final double maxValue;
      private final double[] precomputedValues;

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

         for (double[] possibleValue : this.possibleValues) {
            for (double value : possibleValue) {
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
         RandomSource random = RandomSource.create(seed);
         ArrayList<Double> values = Arrays.stream(possibleValues)
            .map(d -> column < d.length ? d[column] : 0.0)
            .collect(Collectors.toCollection(ArrayList::new));
         Collections.shuffle(values, random::nextLong);
         this.precomputedValues = values.stream().mapToDouble($ -> $).limit(this.segmentCount).toArray();
      }

      @Override
      public double compute(DensityFunction.FunctionContext context) {
         int segmentIdx = (int)Math.floor(this.segmentCount * (Math.atan2(context.blockZ(), context.blockX()) + Math.PI) / (Math.PI * 2));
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

      @Override
      public boolean equals(Object obj) {
         if (obj == this) {
            return true;
         } else if (obj != null && obj.getClass() == this.getClass()) {
            HopliteWorldGenerationFunctions.SegmentingValues that = (HopliteWorldGenerationFunctions.SegmentingValues)obj;
            return this.segmentCount == that.segmentCount
               && Arrays.deepEquals(this.possibleValues, that.possibleValues)
               && this.column == that.column
               && this.seed == that.seed;
         } else {
            return false;
         }
      }

      @Override
      public int hashCode() {
         return Objects.hash(this.segmentCount, Arrays.deepHashCode(this.possibleValues), this.column, this.seed);
      }

      @Override
      public String toString() {
         return "SegmentingValues[segmentCount="
            + this.segmentCount
            + ", possibleValues="
            + Arrays.deepToString(this.possibleValues)
            + ", column="
            + this.column
            + ", seed="
            + this.seed
            + "]";
      }

      public DensityFunction withSeed(long seed) {
         return new HopliteWorldGenerationFunctions.SegmentingValues(this.segmentCount, this.possibleValues, this.column, seed);
      }
   }

   public record Stretch(DensityFunction input, Optional<Double> min, Optional<Double> max) implements HopliteWorldGenerationFunctions.TransformerWithContext {
      public static final KeyDispatchDataCodec<HopliteWorldGenerationFunctions.Stretch> CODEC = KeyDispatchDataCodec.of(
         RecordCodecBuilder.mapCodec(
            instance -> instance.group(
                  DensityFunction.HOLDER_HELPER_CODEC.fieldOf("input").forGetter(HopliteWorldGenerationFunctions.Stretch::input),
                  Codec.DOUBLE.optionalFieldOf("min").forGetter(HopliteWorldGenerationFunctions.Stretch::min),
                  Codec.DOUBLE.optionalFieldOf("max").forGetter(HopliteWorldGenerationFunctions.Stretch::max)
               )
               .apply(instance, HopliteWorldGenerationFunctions.Stretch::new)
         )
      );

      @Override
      public double transform(DensityFunction.FunctionContext context, double value) {
         double x = (value - this.minValue()) / (this.maxValue() - this.minValue());
         double y = x < 0.5 ? 8.0 * x * x * x * x : 1.0 - Math.pow(-2.0 * x + 2.0, 4.0) / 2.0;
         return y * (this.maxValue() - this.minValue()) + this.minValue();
      }

      @Override
      public DensityFunction mapAll(DensityFunction.Visitor visitor) {
         return visitor.apply(new HopliteWorldGenerationFunctions.Stretch(this.input.mapAll(visitor), this.min, this.max));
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

   public interface TransformerWithContext extends DensityFunction {
      DensityFunction input();

      @Override
      default double compute(DensityFunction.FunctionContext context) {
         return this.transform(context, this.input().compute(context));
      }

      @Override
      default void fillArray(double[] array, DensityFunction.ContextProvider contextProvider) {
         this.input().fillArray(array, contextProvider);

         for (int i = 0; i < array.length; i++) {
            array[i] = this.transform(contextProvider.forIndex(i), array[i]);
         }
      }

      double transform(DensityFunction.FunctionContext var1, double var2);
   }
}
