// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen;

import net.minecraft.util.RandomSource;
import java.util.function.BiFunction;
import com.mojang.datafixers.util.Function4;
import com.google.common.collect.ImmutableList;
import java.util.Iterator;
import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import com.google.common.base.Suppliers;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import com.mojang.serialization.Codec;
import java.util.function.Function;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.Holder;
import java.util.Collection;
import java.util.Set;
import java.util.function.Predicate;
import java.util.Objects;
import net.minecraft.util.KeyDispatchDataCodec;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.world.level.block.state.BlockState;
import java.util.Arrays;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import java.util.List;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.placement.CaveSurface;

public class SurfaceRules
{
    public static final ConditionSource ON_FLOOR;
    public static final ConditionSource UNDER_FLOOR;
    public static final ConditionSource DEEP_UNDER_FLOOR;
    public static final ConditionSource VERY_DEEP_UNDER_FLOOR;
    public static final ConditionSource ON_CEILING;
    public static final ConditionSource UNDER_CEILING;
    
    public static ConditionSource stoneDepthCheck(final int offset, final boolean addSurfaceDepth, final CaveSurface surfaceType) {
        return new StoneDepthCheck(offset, addSurfaceDepth, 0, surfaceType);
    }
    
    public static ConditionSource stoneDepthCheck(final int offset, final boolean addSurfaceDepth, final int secondaryDepthRange, final CaveSurface surfaceType) {
        return new StoneDepthCheck(offset, addSurfaceDepth, secondaryDepthRange, surfaceType);
    }
    
    public static ConditionSource not(final ConditionSource target) {
        return new NotConditionSource(target);
    }
    
    public static ConditionSource yBlockCheck(final VerticalAnchor anchor, final int surfaceDepthMultiplier) {
        return new YConditionSource(anchor, surfaceDepthMultiplier, false);
    }
    
    public static ConditionSource yStartCheck(final VerticalAnchor anchor, final int surfaceDepthMultiplier) {
        return new YConditionSource(anchor, surfaceDepthMultiplier, true);
    }
    
    public static ConditionSource waterBlockCheck(final int offset, final int surfaceDepthMultiplier) {
        return new WaterConditionSource(offset, surfaceDepthMultiplier, false);
    }
    
    public static ConditionSource waterStartCheck(final int offset, final int surfaceDepthMultiplier) {
        return new WaterConditionSource(offset, surfaceDepthMultiplier, true);
    }
    
    @SafeVarargs
    public static ConditionSource isBiome(final ResourceKey<Biome>... biomes) {
        return isBiome(List.of(biomes));
    }
    
    private static BiomeConditionSource isBiome(final List<ResourceKey<Biome>> biomes) {
        return new BiomeConditionSource(biomes);
    }
    
    public static ConditionSource noiseCondition(final ResourceKey<NormalNoise.NoiseParameters> noise, final double minThreshold) {
        return noiseCondition(noise, minThreshold, Double.MAX_VALUE);
    }
    
    public static ConditionSource noiseCondition(final ResourceKey<NormalNoise.NoiseParameters> noise, final double minThreshold, final double maxThreshold) {
        return new NoiseThresholdConditionSource(noise, minThreshold, maxThreshold);
    }
    
    public static ConditionSource verticalGradient(final String randomName, final VerticalAnchor trueAtAndBelow, final VerticalAnchor falseAtAndAbove) {
        return new VerticalGradientConditionSource(Identifier.parse(randomName), trueAtAndBelow, falseAtAndAbove);
    }
    
    public static ConditionSource steep() {
        return Steep.INSTANCE;
    }
    
    public static ConditionSource hole() {
        return Hole.INSTANCE;
    }
    
    public static ConditionSource abovePreliminarySurface() {
        return AbovePreliminarySurface.INSTANCE;
    }
    
    public static ConditionSource temperature() {
        return Temperature.INSTANCE;
    }
    
    public static RuleSource ifTrue(final ConditionSource ifTrue, final RuleSource thenRun) {
        return new TestRuleSource(ifTrue, thenRun);
    }
    
    public static RuleSource sequence(final RuleSource... rules) {
        if (rules.length == 0) {
            throw new IllegalArgumentException("Need at least 1 rule for a sequence");
        }
        return new SequenceRuleSource(Arrays.asList(rules));
    }
    
    public static RuleSource state(final BlockState resultState) {
        return new BlockRuleSource(resultState);
    }
    
    public static RuleSource bandlands() {
        return Bandlands.INSTANCE;
    }
    
    static <A> MapCodec<? extends A> register(final Registry<MapCodec<? extends A>> registry, final String name, final KeyDispatchDataCodec<? extends A> codec) {
        return Registry.register(registry, name, codec.codec());
    }
    
    static {
        ON_FLOOR = stoneDepthCheck(0, false, CaveSurface.FLOOR);
        UNDER_FLOOR = stoneDepthCheck(0, true, CaveSurface.FLOOR);
        DEEP_UNDER_FLOOR = stoneDepthCheck(0, true, 6, CaveSurface.FLOOR);
        VERY_DEEP_UNDER_FLOOR = stoneDepthCheck(0, true, 30, CaveSurface.FLOOR);
        ON_CEILING = stoneDepthCheck(0, false, CaveSurface.CEILING);
        UNDER_CEILING = stoneDepthCheck(0, true, CaveSurface.CEILING);
    }
    
    enum AbovePreliminarySurface implements ConditionSource
    {
        INSTANCE;
        
        static final KeyDispatchDataCodec<AbovePreliminarySurface> CODEC;
        
        @Override
        public KeyDispatchDataCodec<? extends ConditionSource> codec() {
            return AbovePreliminarySurface.CODEC;
        }
        
        @Override
        public Condition apply(final Context context) {
            return context.abovePreliminarySurface;
        }
        
        static {
            CODEC = KeyDispatchDataCodec.of((MapCodec<AbovePreliminarySurface>)MapCodec.unit((A)AbovePreliminarySurface.INSTANCE));
        }
    }
    
    enum Bandlands implements RuleSource
    {
        INSTANCE;
        
        static final KeyDispatchDataCodec<Bandlands> CODEC;
        
        @Override
        public KeyDispatchDataCodec<? extends RuleSource> codec() {
            return Bandlands.CODEC;
        }
        
        @Override
        public SurfaceRule apply(final Context context) {
            final SurfaceSystem system = context.system;
            Objects.requireNonNull(system);
            return system::getBand;
        }
        
        static {
            CODEC = KeyDispatchDataCodec.of((MapCodec<Bandlands>)MapCodec.unit((A)Bandlands.INSTANCE));
        }
    }
    
    static final class BiomeConditionSource implements ConditionSource
    {
        static final KeyDispatchDataCodec<BiomeConditionSource> CODEC;
        private final List<ResourceKey<Biome>> biomes;
        final Predicate<ResourceKey<Biome>> biomeNameTest;
        
        BiomeConditionSource(final List<ResourceKey<Biome>> biomes) {
            this.biomes = biomes;
            final Set<Object> copy = Set.copyOf((Collection<?>)biomes);
            Objects.requireNonNull(copy);
            this.biomeNameTest = (Predicate<ResourceKey<Biome>>)copy::contains;
        }
        
        @Override
        public KeyDispatchDataCodec<? extends ConditionSource> codec() {
            return BiomeConditionSource.CODEC;
        }
        
        @Override
        public Condition apply(final Context context1) {
            class BiomeCondition extends LazyYCondition
            {
                BiomeCondition() {
                    super(context);
                }
                
                @Override
                protected boolean compute() {
                    return ((LazyCondition)this).context.biome.get().is(BiomeConditionSource.this.biomeNameTest);
                }
            }
            return new BiomeCondition();
        }
        
        @Override
        public boolean equals(final Object other) {
            if (this != other) {
                if (other instanceof final BiomeConditionSource biomeConditionSource) {
                    if (this.biomes.equals(biomeConditionSource.biomes)) {
                        return true;
                    }
                }
                return false;
            }
            return true;
        }
        
        @Override
        public int hashCode() {
            return this.biomes.hashCode();
        }
        
        @Override
        public String toString() {
            return "BiomeConditionSource[biomes=" + String.valueOf(this.biomes);
        }
        
        static {
            CODEC = KeyDispatchDataCodec.of(ResourceKey.codec((ResourceKey<? extends Registry<Object>>)Registries.BIOME).listOf().fieldOf("biome_is").xmap((Function<? super List<ResourceKey<Object>>, ? extends BiomeConditionSource>)SurfaceRules::isBiome, biomeConditionSource -> biomeConditionSource.biomes));
        }
    }
    
    record BlockRuleSource(BlockState resultState, StateRule rule) implements RuleSource {
        static final KeyDispatchDataCodec<BlockRuleSource> CODEC;
        
        BlockRuleSource(final BlockState resultState) {
            this(resultState, new StateRule(resultState));
        }
        
        @Override
        public KeyDispatchDataCodec<? extends RuleSource> codec() {
            return BlockRuleSource.CODEC;
        }
        
        @Override
        public SurfaceRule apply(final Context context) {
            return this.rule;
        }
        
        static {
            CODEC = KeyDispatchDataCodec.of((MapCodec<BlockRuleSource>)BlockState.CODEC.xmap((Function<? super BlockState, ? extends A>)BlockRuleSource::new, (Function<? super A, ? extends BlockState>)BlockRuleSource::resultState).fieldOf("result_state"));
        }
    }
    
    public interface ConditionSource extends Function<Context, Condition>
    {
        public static final Codec<ConditionSource> CODEC = BuiltInRegistries.MATERIAL_CONDITION.byNameCodec().dispatch(conditionSource -> conditionSource.codec().codec(), (Function<? super MapCodec<? extends ConditionSource>, ? extends MapCodec<? extends ConditionSource>>)Function.identity());
        
        default MapCodec<? extends ConditionSource> bootstrap(final Registry<MapCodec<? extends ConditionSource>> registry) {
            SurfaceRules.register((Registry<MapCodec<?>>)registry, "biome", (KeyDispatchDataCodec<?>)BiomeConditionSource.CODEC);
            SurfaceRules.register((Registry<MapCodec<?>>)registry, "noise_threshold", (KeyDispatchDataCodec<?>)NoiseThresholdConditionSource.CODEC);
            SurfaceRules.register((Registry<MapCodec<?>>)registry, "vertical_gradient", (KeyDispatchDataCodec<?>)VerticalGradientConditionSource.CODEC);
            SurfaceRules.register((Registry<MapCodec<?>>)registry, "y_above", (KeyDispatchDataCodec<?>)YConditionSource.CODEC);
            SurfaceRules.register((Registry<MapCodec<?>>)registry, "water", (KeyDispatchDataCodec<?>)WaterConditionSource.CODEC);
            SurfaceRules.register((Registry<MapCodec<?>>)registry, "temperature", (KeyDispatchDataCodec<?>)Temperature.CODEC);
            SurfaceRules.register((Registry<MapCodec<?>>)registry, "steep", (KeyDispatchDataCodec<?>)Steep.CODEC);
            SurfaceRules.register((Registry<MapCodec<?>>)registry, "not", (KeyDispatchDataCodec<?>)NotConditionSource.CODEC);
            SurfaceRules.register((Registry<MapCodec<?>>)registry, "hole", (KeyDispatchDataCodec<?>)Hole.CODEC);
            SurfaceRules.register((Registry<MapCodec<?>>)registry, "above_preliminary_surface", (KeyDispatchDataCodec<?>)AbovePreliminarySurface.CODEC);
            return (MapCodec<? extends ConditionSource>)SurfaceRules.register((Registry<MapCodec<?>>)registry, "stone_depth", (KeyDispatchDataCodec<?>)StoneDepthCheck.CODEC);
        }
        
        KeyDispatchDataCodec<? extends ConditionSource> codec();
    }
    
    public static final class Context
    {
        private static final int HOW_FAR_BELOW_PRELIMINARY_SURFACE_LEVEL_TO_BUILD_SURFACE = 8;
        private static final int SURFACE_CELL_BITS = 4;
        private static final int SURFACE_CELL_SIZE = 16;
        private static final int SURFACE_CELL_MASK = 15;
        final SurfaceSystem system;
        final Condition temperature;
        final Condition steep;
        final Condition hole;
        final Condition abovePreliminarySurface;
        public final RandomState randomState;
        final ChunkAccess chunk;
        private final NoiseChunk noiseChunk;
        private final Function<BlockPos, Holder<Biome>> biomeGetter;
        public final WorldGenerationContext context;
        private long lastPreliminarySurfaceCellOrigin;
        private final int[] preliminarySurfaceCache;
        long lastUpdateXZ;
        public int blockX;
        public int blockZ;
        int surfaceDepth;
        private long lastSurfaceDepth2Update;
        private double surfaceSecondary;
        private long lastMinSurfaceLevelUpdate;
        private int minSurfaceLevel;
        long lastUpdateY;
        final BlockPos.MutableBlockPos pos;
        Supplier<Holder<Biome>> biome;
        public int blockY;
        int waterHeight;
        int stoneDepthBelow;
        int stoneDepthAbove;
        
        protected Context(final SurfaceSystem system, final RandomState randomState, final ChunkAccess chunk, final NoiseChunk noiseChunk, final Function<BlockPos, Holder<Biome>> biomeGetter, final Registry<Biome> biomeRegistry, final WorldGenerationContext context) {
            this.temperature = new TemperatureHelperCondition(this);
            this.steep = new SteepMaterialCondition(this);
            this.hole = new HoleCondition(this);
            this.abovePreliminarySurface = new AbovePreliminarySurfaceCondition();
            this.lastPreliminarySurfaceCellOrigin = Long.MAX_VALUE;
            this.preliminarySurfaceCache = new int[4];
            this.lastUpdateXZ = -9223372036854775807L;
            this.lastSurfaceDepth2Update = this.lastUpdateXZ - 1L;
            this.lastMinSurfaceLevelUpdate = this.lastUpdateXZ - 1L;
            this.lastUpdateY = -9223372036854775807L;
            this.pos = new BlockPos.MutableBlockPos();
            this.system = system;
            this.randomState = randomState;
            this.chunk = chunk;
            this.noiseChunk = noiseChunk;
            this.biomeGetter = biomeGetter;
            this.context = context;
        }
        
        protected void updateXZ(final int blockX, final int blockZ) {
            ++this.lastUpdateXZ;
            ++this.lastUpdateY;
            this.blockX = blockX;
            this.blockZ = blockZ;
            this.surfaceDepth = this.system.getSurfaceDepth(blockX, blockZ);
        }
        
        protected void updateY(final int stoneDepthAbove, final int stoneDepthBelow, final int waterHeight, final int blockX, final int blockY, final int blockZ) {
            ++this.lastUpdateY;
            this.biome = Suppliers.memoize(() -> this.biomeGetter.apply(this.pos.set(blockX, blockY, blockZ)));
            this.blockY = blockY;
            this.waterHeight = waterHeight;
            this.stoneDepthBelow = stoneDepthBelow;
            this.stoneDepthAbove = stoneDepthAbove;
        }
        
        protected double getSurfaceSecondary() {
            if (this.lastSurfaceDepth2Update != this.lastUpdateXZ) {
                this.lastSurfaceDepth2Update = this.lastUpdateXZ;
                this.surfaceSecondary = this.system.getSurfaceSecondary(this.blockX, this.blockZ);
            }
            return this.surfaceSecondary;
        }
        
        public int getSeaLevel() {
            return this.system.getSeaLevel();
        }
        
        private static int blockCoordToSurfaceCell(final int blockCoord) {
            return blockCoord >> 4;
        }
        
        private static int surfaceCellToBlockCoord(final int surfaceCell) {
            return surfaceCell << 4;
        }
        
        protected int getMinSurfaceLevel() {
            if (this.lastMinSurfaceLevelUpdate != this.lastUpdateXZ) {
                this.lastMinSurfaceLevelUpdate = this.lastUpdateXZ;
                final int i = blockCoordToSurfaceCell(this.blockX);
                final int i2 = blockCoordToSurfaceCell(this.blockZ);
                final long packedChunkPos = ChunkPos.asLong(i, i2);
                if (this.lastPreliminarySurfaceCellOrigin != packedChunkPos) {
                    this.lastPreliminarySurfaceCellOrigin = packedChunkPos;
                    this.preliminarySurfaceCache[0] = this.noiseChunk.preliminarySurfaceLevel(surfaceCellToBlockCoord(i), surfaceCellToBlockCoord(i2));
                    this.preliminarySurfaceCache[1] = this.noiseChunk.preliminarySurfaceLevel(surfaceCellToBlockCoord(i + 1), surfaceCellToBlockCoord(i2));
                    this.preliminarySurfaceCache[2] = this.noiseChunk.preliminarySurfaceLevel(surfaceCellToBlockCoord(i), surfaceCellToBlockCoord(i2 + 1));
                    this.preliminarySurfaceCache[3] = this.noiseChunk.preliminarySurfaceLevel(surfaceCellToBlockCoord(i + 1), surfaceCellToBlockCoord(i2 + 1));
                }
                final int floor = Mth.floor(Mth.lerp2((this.blockX & 0xF) / 16.0f, (this.blockZ & 0xF) / 16.0f, this.preliminarySurfaceCache[0], this.preliminarySurfaceCache[1], this.preliminarySurfaceCache[2], this.preliminarySurfaceCache[3]));
                this.minSurfaceLevel = floor + this.surfaceDepth - 8;
            }
            return this.minSurfaceLevel;
        }
        
        final class AbovePreliminarySurfaceCondition implements Condition
        {
            @Override
            public boolean test() {
                return Context.this.blockY >= Context.this.getMinSurfaceLevel();
            }
        }
        
        static final class HoleCondition extends LazyXZCondition
        {
            HoleCondition(final Context context) {
                super(context);
            }
            
            @Override
            protected boolean compute() {
                return ((LazyCondition)this).context.surfaceDepth <= 0;
            }
        }
        
        static class SteepMaterialCondition extends LazyXZCondition
        {
            SteepMaterialCondition(final Context context) {
                super(context);
            }
            
            @Override
            protected boolean compute() {
                final int i = ((LazyCondition)this).context.blockX & 0xF;
                final int i2 = ((LazyCondition)this).context.blockZ & 0xF;
                final int max = Math.max(i2 - 1, 0);
                final int min = Math.min(i2 + 1, 15);
                final ChunkAccess chunkAccess = ((LazyCondition)this).context.chunk;
                final int height = chunkAccess.getHeight(Heightmap.Types.WORLD_SURFACE_WG, i, max);
                final int height2 = chunkAccess.getHeight(Heightmap.Types.WORLD_SURFACE_WG, i, min);
                if (height2 >= height + 4) {
                    return true;
                }
                final int max2 = Math.max(i - 1, 0);
                final int min2 = Math.min(i + 1, 15);
                final int height3 = chunkAccess.getHeight(Heightmap.Types.WORLD_SURFACE_WG, max2, i2);
                final int height4 = chunkAccess.getHeight(Heightmap.Types.WORLD_SURFACE_WG, min2, i2);
                return height3 >= height4 + 4;
            }
        }
        
        static class TemperatureHelperCondition extends LazyYCondition
        {
            TemperatureHelperCondition(final Context context) {
                super(context);
            }
            
            @Override
            protected boolean compute() {
                return ((LazyCondition)this).context.biome.get().value().coldEnoughToSnow(((LazyCondition)this).context.pos.set(((LazyCondition)this).context.blockX, ((LazyCondition)this).context.blockY, ((LazyCondition)this).context.blockZ), ((LazyCondition)this).context.getSeaLevel());
            }
        }
    }
    
    enum Hole implements ConditionSource
    {
        INSTANCE;
        
        static final KeyDispatchDataCodec<Hole> CODEC;
        
        @Override
        public KeyDispatchDataCodec<? extends ConditionSource> codec() {
            return Hole.CODEC;
        }
        
        @Override
        public Condition apply(final Context context) {
            return context.hole;
        }
        
        static {
            CODEC = KeyDispatchDataCodec.of((MapCodec<Hole>)MapCodec.unit((A)Hole.INSTANCE));
        }
    }
    
    public abstract static class LazyCondition implements Condition
    {
        protected final Context context;
        private long lastUpdate;
        Boolean result;
        
        protected LazyCondition(final Context context) {
            this.context = context;
            this.lastUpdate = this.getContextLastUpdate() - 1L;
        }
        
        @Override
        public boolean test() {
            final long contextLastUpdate = this.getContextLastUpdate();
            if (contextLastUpdate != this.lastUpdate) {
                this.lastUpdate = contextLastUpdate;
                this.result = this.compute();
                return this.result;
            }
            if (this.result == null) {
                throw new IllegalStateException("Update triggered but the result is null");
            }
            return this.result;
        }
        
        protected abstract long getContextLastUpdate();
        
        protected abstract boolean compute();
    }
    
    abstract static class LazyXZCondition extends LazyCondition
    {
        protected LazyXZCondition(final Context context) {
            super(context);
        }
        
        @Override
        protected long getContextLastUpdate() {
            return super.context.lastUpdateXZ;
        }
    }
    
    public abstract static class LazyYCondition extends LazyCondition
    {
        protected LazyYCondition(final Context context) {
            super(context);
        }
        
        @Override
        protected long getContextLastUpdate() {
            return super.context.lastUpdateY;
        }
    }
    
    record NoiseThresholdConditionSource(ResourceKey<NormalNoise.NoiseParameters> noise, double minThreshold, double maxThreshold) implements ConditionSource {
        static final KeyDispatchDataCodec<NoiseThresholdConditionSource> CODEC;
        
        @Override
        public KeyDispatchDataCodec<? extends ConditionSource> codec() {
            return NoiseThresholdConditionSource.CODEC;
        }
        
        @Override
        public Condition apply(final Context context1) {
            final NormalNoise noise = context1.randomState.getOrCreateNoise(this.noise);
            class NoiseThresholdCondition extends LazyXZCondition
            {
                NoiseThresholdCondition() {
                    super(context);
                }
                
                @Override
                protected boolean compute() {
                    final double value = noise.getValue(((LazyCondition)this).context.blockX, 0.0, ((LazyCondition)this).context.blockZ);
                    return value >= NoiseThresholdConditionSource.this.minThreshold && value <= NoiseThresholdConditionSource.this.maxThreshold;
                }
            }
            return new NoiseThresholdCondition();
        }
        
        static {
            CODEC = KeyDispatchDataCodec.of((MapCodec<NoiseThresholdConditionSource>)RecordCodecBuilder.mapCodec(instance -> instance.group(ResourceKey.codec((ResourceKey<? extends Registry<Object>>)Registries.NOISE).fieldOf("noise").forGetter(NoiseThresholdConditionSource::noise), Codec.DOUBLE.fieldOf("min_threshold").forGetter(NoiseThresholdConditionSource::minThreshold), Codec.DOUBLE.fieldOf("max_threshold").forGetter(NoiseThresholdConditionSource::maxThreshold)).apply(instance, NoiseThresholdConditionSource::new)));
        }
    }
    
    record NotCondition(Condition target) implements Condition {
        @Override
        public boolean test() {
            return !this.target.test();
        }
    }
    
    record NotConditionSource(ConditionSource target) implements ConditionSource {
        static final KeyDispatchDataCodec<NotConditionSource> CODEC;
        
        @Override
        public KeyDispatchDataCodec<? extends ConditionSource> codec() {
            return NotConditionSource.CODEC;
        }
        
        @Override
        public Condition apply(final Context context) {
            return new NotCondition(this.target.apply(context));
        }
        
        static {
            CODEC = KeyDispatchDataCodec.of((MapCodec<NotConditionSource>)ConditionSource.CODEC.xmap((Function<? super ConditionSource, ? extends A>)NotConditionSource::new, (Function<? super A, ? extends ConditionSource>)NotConditionSource::target).fieldOf("invert"));
        }
    }
    
    public interface RuleSource extends Function<Context, SurfaceRule>
    {
        public static final Codec<RuleSource> CODEC = BuiltInRegistries.MATERIAL_RULE.byNameCodec().dispatch(ruleSource -> ruleSource.codec().codec(), (Function<? super MapCodec<? extends RuleSource>, ? extends MapCodec<? extends RuleSource>>)Function.identity());
        
        default MapCodec<? extends RuleSource> bootstrap(final Registry<MapCodec<? extends RuleSource>> registry) {
            SurfaceRules.register((Registry<MapCodec<?>>)registry, "bandlands", (KeyDispatchDataCodec<?>)Bandlands.CODEC);
            SurfaceRules.register((Registry<MapCodec<?>>)registry, "block", (KeyDispatchDataCodec<?>)BlockRuleSource.CODEC);
            SurfaceRules.register((Registry<MapCodec<?>>)registry, "sequence", (KeyDispatchDataCodec<?>)SequenceRuleSource.CODEC);
            return (MapCodec<? extends RuleSource>)SurfaceRules.register((Registry<MapCodec<?>>)registry, "condition", (KeyDispatchDataCodec<?>)TestRuleSource.CODEC);
        }
        
        KeyDispatchDataCodec<? extends RuleSource> codec();
    }
    
    record SequenceRule(List<SurfaceRule> rules) implements SurfaceRule {
        @Override
        public BlockState tryApply(final int x, final int y, final int z) {
            for (final SurfaceRule surfaceRule : this.rules) {
                final BlockState blockState = surfaceRule.tryApply(x, y, z);
                if (blockState != null) {
                    return blockState;
                }
            }
            return null;
        }
    }
    
    record SequenceRuleSource(List<RuleSource> sequence) implements RuleSource {
        static final KeyDispatchDataCodec<SequenceRuleSource> CODEC;
        
        @Override
        public KeyDispatchDataCodec<? extends RuleSource> codec() {
            return SequenceRuleSource.CODEC;
        }
        
        @Override
        public SurfaceRule apply(final Context context) {
            if (this.sequence.size() == 1) {
                return this.sequence.get(0).apply(context);
            }
            final ImmutableList.Builder<SurfaceRule> builder = ImmutableList.builder();
            for (final RuleSource ruleSource : this.sequence) {
                builder.add(ruleSource.apply(context));
            }
            return new SequenceRule(builder.build());
        }
        
        static {
            CODEC = KeyDispatchDataCodec.of((MapCodec<SequenceRuleSource>)RuleSource.CODEC.listOf().xmap((Function<? super List<RuleSource>, ? extends A>)SequenceRuleSource::new, (Function<? super A, ? extends List<RuleSource>>)SequenceRuleSource::sequence).fieldOf("sequence"));
        }
    }
    
    record StateRule(BlockState state) implements SurfaceRule {
        @Override
        public BlockState tryApply(final int x, final int y, final int z) {
            return this.state;
        }
    }
    
    enum Steep implements ConditionSource
    {
        INSTANCE;
        
        static final KeyDispatchDataCodec<Steep> CODEC;
        
        @Override
        public KeyDispatchDataCodec<? extends ConditionSource> codec() {
            return Steep.CODEC;
        }
        
        @Override
        public Condition apply(final Context context) {
            return context.steep;
        }
        
        static {
            CODEC = KeyDispatchDataCodec.of((MapCodec<Steep>)MapCodec.unit((A)Steep.INSTANCE));
        }
    }
    
    record StoneDepthCheck(int offset, boolean addSurfaceDepth, int secondaryDepthRange, CaveSurface surfaceType) implements ConditionSource {
        static final KeyDispatchDataCodec<StoneDepthCheck> CODEC;
        
        @Override
        public KeyDispatchDataCodec<? extends ConditionSource> codec() {
            return StoneDepthCheck.CODEC;
        }
        
        @Override
        public Condition apply(final Context context1) {
            final boolean flag = this.surfaceType == CaveSurface.CEILING;
            class StoneDepthCondition extends LazyYCondition
            {
                StoneDepthCondition() {
                    super(context);
                }
                
                @Override
                protected boolean compute() {
                    final int i = flag ? ((LazyCondition)this).context.stoneDepthBelow : ((LazyCondition)this).context.stoneDepthAbove;
                    final int i2 = StoneDepthCheck.this.addSurfaceDepth ? ((LazyCondition)this).context.surfaceDepth : 0;
                    final int i3 = (StoneDepthCheck.this.secondaryDepthRange == 0) ? 0 : ((int)Mth.map(((LazyCondition)this).context.getSurfaceSecondary(), -1.0, 1.0, 0.0, StoneDepthCheck.this.secondaryDepthRange));
                    return i <= 1 + StoneDepthCheck.this.offset + i2 + i3;
                }
            }
            return new StoneDepthCondition();
        }
        
        static {
            CODEC = KeyDispatchDataCodec.of((MapCodec<StoneDepthCheck>)RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.INT.fieldOf("offset").forGetter(StoneDepthCheck::offset), Codec.BOOL.fieldOf("add_surface_depth").forGetter(StoneDepthCheck::addSurfaceDepth), Codec.INT.fieldOf("secondary_depth_range").forGetter(StoneDepthCheck::secondaryDepthRange), CaveSurface.CODEC.fieldOf("surface_type").forGetter(StoneDepthCheck::surfaceType)).apply(instance, StoneDepthCheck::new)));
        }
    }
    
    enum Temperature implements ConditionSource
    {
        INSTANCE;
        
        static final KeyDispatchDataCodec<Temperature> CODEC;
        
        @Override
        public KeyDispatchDataCodec<? extends ConditionSource> codec() {
            return Temperature.CODEC;
        }
        
        @Override
        public Condition apply(final Context context) {
            return context.temperature;
        }
        
        static {
            CODEC = KeyDispatchDataCodec.of((MapCodec<Temperature>)MapCodec.unit((A)Temperature.INSTANCE));
        }
    }
    
    record TestRule(Condition condition, SurfaceRule followup) implements SurfaceRule {
        @Override
        public BlockState tryApply(final int x, final int y, final int z) {
            return this.condition.test() ? this.followup.tryApply(x, y, z) : null;
        }
    }
    
    record TestRuleSource(ConditionSource ifTrue, RuleSource thenRun) implements RuleSource {
        static final KeyDispatchDataCodec<TestRuleSource> CODEC;
        
        @Override
        public KeyDispatchDataCodec<? extends RuleSource> codec() {
            return TestRuleSource.CODEC;
        }
        
        @Override
        public SurfaceRule apply(final Context context) {
            return new TestRule(this.ifTrue.apply(context), this.thenRun.apply(context));
        }
        
        static {
            CODEC = KeyDispatchDataCodec.of((MapCodec<TestRuleSource>)RecordCodecBuilder.mapCodec(instance -> instance.group(ConditionSource.CODEC.fieldOf("if_true").forGetter(TestRuleSource::ifTrue), RuleSource.CODEC.fieldOf("then_run").forGetter(TestRuleSource::thenRun)).apply(instance, TestRuleSource::new)));
        }
    }
    
    record VerticalGradientConditionSource(Identifier randomName, VerticalAnchor trueAtAndBelow, VerticalAnchor falseAtAndAbove) implements ConditionSource {
        static final KeyDispatchDataCodec<VerticalGradientConditionSource> CODEC;
        
        @Override
        public KeyDispatchDataCodec<? extends ConditionSource> codec() {
            return VerticalGradientConditionSource.CODEC;
        }
        
        @Override
        public Condition apply(final Context context1) {
            final int i = this.trueAtAndBelow().resolveY(context1.context);
            final int i2 = this.falseAtAndAbove().resolveY(context1.context);
            final PositionalRandomFactory randomFactory = context1.randomState.getOrCreateRandomFactory(this.randomName());
            class VerticalGradientCondition extends LazyYCondition
            {
                VerticalGradientCondition(final VerticalGradientConditionSource this$0) {
                    super(context);
                }
                
                @Override
                protected boolean compute() {
                    final int i2 = ((LazyCondition)this).context.blockY;
                    if (i2 <= i) {
                        return true;
                    }
                    if (i2 >= i2) {
                        return false;
                    }
                    final double d = Mth.map(i2, i, i2, 1.0, 0.0);
                    final RandomSource randomSource = randomFactory.at(((LazyCondition)this).context.blockX, i2, ((LazyCondition)this).context.blockZ);
                    return randomSource.nextFloat() < d;
                }
            }
            return new VerticalGradientCondition(this);
        }
        
        static {
            CODEC = KeyDispatchDataCodec.of((MapCodec<VerticalGradientConditionSource>)RecordCodecBuilder.mapCodec(instance -> instance.group(Identifier.CODEC.fieldOf("random_name").forGetter(VerticalGradientConditionSource::randomName), VerticalAnchor.CODEC.fieldOf("true_at_and_below").forGetter(VerticalGradientConditionSource::trueAtAndBelow), VerticalAnchor.CODEC.fieldOf("false_at_and_above").forGetter(VerticalGradientConditionSource::falseAtAndAbove)).apply(instance, VerticalGradientConditionSource::new)));
        }
    }
    
    record WaterConditionSource(int offset, int surfaceDepthMultiplier, boolean addStoneDepth) implements ConditionSource {
        static final KeyDispatchDataCodec<WaterConditionSource> CODEC;
        
        @Override
        public KeyDispatchDataCodec<? extends ConditionSource> codec() {
            return WaterConditionSource.CODEC;
        }
        
        @Override
        public Condition apply(final Context context1) {
            class WaterCondition extends LazyYCondition
            {
                WaterCondition() {
                    super(context);
                }
                
                @Override
                protected boolean compute() {
                    return ((LazyCondition)this).context.waterHeight == Integer.MIN_VALUE || ((LazyCondition)this).context.blockY + (WaterConditionSource.this.addStoneDepth ? ((LazyCondition)this).context.stoneDepthAbove : 0) >= ((LazyCondition)this).context.waterHeight + WaterConditionSource.this.offset + ((LazyCondition)this).context.surfaceDepth * WaterConditionSource.this.surfaceDepthMultiplier;
                }
            }
            return new WaterCondition();
        }
        
        static {
            CODEC = KeyDispatchDataCodec.of((MapCodec<WaterConditionSource>)RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.INT.fieldOf("offset").forGetter(WaterConditionSource::offset), Codec.intRange(-20, 20).fieldOf("surface_depth_multiplier").forGetter(WaterConditionSource::surfaceDepthMultiplier), Codec.BOOL.fieldOf("add_stone_depth").forGetter(WaterConditionSource::addStoneDepth)).apply(instance, WaterConditionSource::new)));
        }
    }
    
    record YConditionSource(VerticalAnchor anchor, int surfaceDepthMultiplier, boolean addStoneDepth) implements ConditionSource {
        static final KeyDispatchDataCodec<YConditionSource> CODEC;
        
        @Override
        public KeyDispatchDataCodec<? extends ConditionSource> codec() {
            return YConditionSource.CODEC;
        }
        
        @Override
        public Condition apply(final Context context1) {
            class YCondition extends LazyYCondition
            {
                YCondition() {
                    super(context);
                }
                
                @Override
                protected boolean compute() {
                    return ((LazyCondition)this).context.blockY + (YConditionSource.this.addStoneDepth ? ((LazyCondition)this).context.stoneDepthAbove : 0) >= YConditionSource.this.anchor.resolveY(((LazyCondition)this).context.context) + ((LazyCondition)this).context.surfaceDepth * YConditionSource.this.surfaceDepthMultiplier;
                }
            }
            return new YCondition();
        }
        
        static {
            CODEC = KeyDispatchDataCodec.of((MapCodec<YConditionSource>)RecordCodecBuilder.mapCodec(instance -> instance.group(VerticalAnchor.CODEC.fieldOf("anchor").forGetter(YConditionSource::anchor), Codec.intRange(-20, 20).fieldOf("surface_depth_multiplier").forGetter(YConditionSource::surfaceDepthMultiplier), Codec.BOOL.fieldOf("add_stone_depth").forGetter(YConditionSource::addStoneDepth)).apply(instance, YConditionSource::new)));
        }
    }
    
    public interface Condition
    {
        boolean test();
    }
    
    public interface SurfaceRule
    {
        BlockState tryApply(final int p0, final int p1, final int p2);
    }
}
