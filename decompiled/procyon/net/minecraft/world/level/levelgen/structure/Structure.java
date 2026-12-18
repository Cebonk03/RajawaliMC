// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure;

import com.mojang.datafixers.util.Function4;
import net.minecraft.util.StringRepresentable;
import net.minecraft.core.RegistryCodecs;
import com.mojang.datafixers.util.Either;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import com.universeprojects.util.secureseed.WorldgenCryptoRandom;
import com.universeprojects.util.secureseed.Globals;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.core.Registry;
import net.minecraft.resources.RegistryFileCodec;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.pieces.PiecesContainer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.core.QuartPos;
import net.minecraft.core.BlockPos;
import java.util.function.Consumer;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.level.Level;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.entity.MobCategory;
import java.util.Map;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.core.HolderSet;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.MapCodec;
import java.util.function.Function;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import com.mojang.serialization.Codec;

public abstract class Structure
{
    public static final Codec<Structure> DIRECT_CODEC;
    public static final Codec<Holder<Structure>> CODEC;
    protected final StructureSettings settings;
    
    public static <S extends Structure> RecordCodecBuilder<S, StructureSettings> settingsCodec(final RecordCodecBuilder.Instance<S> instance) {
        return StructureSettings.CODEC.forGetter(structure -> structure.settings);
    }
    
    public static <S extends Structure> MapCodec<S> simpleCodec(final Function<StructureSettings, S> factory) {
        return RecordCodecBuilder.mapCodec(instance -> instance.group(settingsCodec((RecordCodecBuilder.Instance<Structure>)instance)).apply(instance, factory));
    }
    
    protected Structure(final StructureSettings settings) {
        this.settings = settings;
    }
    
    public HolderSet<Biome> biomes() {
        return this.settings.biomes;
    }
    
    public Map<MobCategory, StructureSpawnOverride> spawnOverrides() {
        return this.settings.spawnOverrides;
    }
    
    public GenerationStep.Decoration step() {
        return this.settings.step;
    }
    
    public TerrainAdjustment terrainAdaptation() {
        return this.settings.terrainAdaptation;
    }
    
    public BoundingBox adjustBoundingBox(final BoundingBox boundingBox) {
        return (this.terrainAdaptation() != TerrainAdjustment.NONE) ? boundingBox.inflatedBy(12) : boundingBox;
    }
    
    public StructureStart generate(final Holder<Structure> structure, final ResourceKey<Level> level, final RegistryAccess registryAccess, final ChunkGenerator chunkGenerator, final BiomeSource biomeSource, final RandomState randomState, final StructureTemplateManager structureTemplateManager, final long seed, final ChunkPos chunkPos, final int references, final LevelHeightAccessor heightAccessor, final Predicate<Holder<Biome>> validBiome) {
        final GenerationContext generationContext = new GenerationContext(registryAccess, chunkGenerator, biomeSource, randomState, structureTemplateManager, seed, chunkPos, heightAccessor, validBiome);
        final Optional<GenerationStub> optional = this.findValidGenerationPoint(generationContext);
        if (optional.isPresent()) {
            final StructurePiecesBuilder piecesBuilder = optional.get().getPiecesBuilder();
            final StructureStart structureStart = new StructureStart(this, chunkPos, references, piecesBuilder.build());
            if (structureStart.isValid()) {
                return structureStart;
            }
        }
        return StructureStart.INVALID_START;
    }
    
    protected static Optional<GenerationStub> onTopOfChunkCenter(final GenerationContext context, final Heightmap.Types heightmapTypes, final Consumer<StructurePiecesBuilder> generator) {
        final ChunkPos chunkPos = context.chunkPos();
        final int middleBlockX = chunkPos.getMiddleBlockX();
        final int middleBlockZ = chunkPos.getMiddleBlockZ();
        final int firstOccupiedHeight = context.chunkGenerator().getFirstOccupiedHeight(middleBlockX, middleBlockZ, heightmapTypes, context.heightAccessor(), context.randomState());
        return Optional.of(new GenerationStub(new BlockPos(middleBlockX, firstOccupiedHeight, middleBlockZ), generator));
    }
    
    private static boolean isValidBiome(final GenerationStub stub, final GenerationContext context) {
        final BlockPos blockPos = stub.position();
        return context.validBiome.test(context.chunkGenerator.getBiomeSource().getNoiseBiome(QuartPos.fromBlock(blockPos.getX()), QuartPos.fromBlock(blockPos.getY()), QuartPos.fromBlock(blockPos.getZ()), context.randomState.sampler()));
    }
    
    public void afterPlace(final WorldGenLevel level, final StructureManager structureManager, final ChunkGenerator chunkGenerator, final RandomSource random, final BoundingBox boundingBox, final ChunkPos chunkPos, final PiecesContainer pieces) {
    }
    
    private static int[] getCornerHeights(final GenerationContext context, final int minX, final int maxX, final int minZ, final int maxZ) {
        final ChunkGenerator chunkGenerator = context.chunkGenerator();
        final LevelHeightAccessor levelHeightAccessor = context.heightAccessor();
        final RandomState randomState = context.randomState();
        return new int[] { chunkGenerator.getFirstOccupiedHeight(minX, minZ, Heightmap.Types.WORLD_SURFACE_WG, levelHeightAccessor, randomState), chunkGenerator.getFirstOccupiedHeight(minX, minZ + maxZ, Heightmap.Types.WORLD_SURFACE_WG, levelHeightAccessor, randomState), chunkGenerator.getFirstOccupiedHeight(minX + maxX, minZ, Heightmap.Types.WORLD_SURFACE_WG, levelHeightAccessor, randomState), chunkGenerator.getFirstOccupiedHeight(minX + maxX, minZ + maxZ, Heightmap.Types.WORLD_SURFACE_WG, levelHeightAccessor, randomState) };
    }
    
    public static int getMeanFirstOccupiedHeight(final GenerationContext context, final int minX, final int maxX, final int minZ, final int maxZ) {
        final int[] cornerHeights = getCornerHeights(context, minX, maxX, minZ, maxZ);
        return (cornerHeights[0] + cornerHeights[1] + cornerHeights[2] + cornerHeights[3]) / 4;
    }
    
    protected static int getLowestY(final GenerationContext context, final int maxX, final int maxZ) {
        final ChunkPos chunkPos = context.chunkPos();
        final int minBlockX = chunkPos.getMinBlockX();
        final int minBlockZ = chunkPos.getMinBlockZ();
        return getLowestY(context, minBlockX, minBlockZ, maxX, maxZ);
    }
    
    protected static int getLowestY(final GenerationContext context, final int minX, final int minZ, final int maxX, final int maxZ) {
        final int[] cornerHeights = getCornerHeights(context, minX, maxX, minZ, maxZ);
        return Math.min(Math.min(cornerHeights[0], cornerHeights[1]), Math.min(cornerHeights[2], cornerHeights[3]));
    }
    
    @Deprecated
    protected BlockPos getLowestYIn5by5BoxOffset7Blocks(final GenerationContext context, final Rotation rotation) {
        int i = 5;
        int i2 = 5;
        if (rotation == Rotation.CLOCKWISE_90) {
            i = -5;
        }
        else if (rotation == Rotation.CLOCKWISE_180) {
            i = -5;
            i2 = -5;
        }
        else if (rotation == Rotation.COUNTERCLOCKWISE_90) {
            i2 = -5;
        }
        final ChunkPos chunkPos = context.chunkPos();
        final int blockX = chunkPos.getBlockX(7);
        final int blockZ = chunkPos.getBlockZ(7);
        return new BlockPos(blockX, getLowestY(context, blockX, blockZ, i, i2), blockZ);
    }
    
    protected abstract Optional<GenerationStub> findGenerationPoint(final GenerationContext p0);
    
    public Optional<GenerationStub> findValidGenerationPoint(final GenerationContext context) {
        return this.findGenerationPoint(context).filter(stub -> isValidBiome(stub, context));
    }
    
    public abstract StructureType<?> type();
    
    static {
        DIRECT_CODEC = BuiltInRegistries.STRUCTURE_TYPE.byNameCodec().dispatch((Function<? super Structure, ? extends StructureType<?>>)Structure::type, (Function<? super StructureType<?>, ? extends MapCodec<? extends Structure>>)StructureType::codec);
        CODEC = RegistryFileCodec.create(Registries.STRUCTURE, Structure.DIRECT_CODEC);
    }
    
    record GenerationContext(RegistryAccess registryAccess, ChunkGenerator chunkGenerator, BiomeSource biomeSource, RandomState randomState, StructureTemplateManager structureTemplateManager, WorldgenRandom random, long seed, ChunkPos chunkPos, LevelHeightAccessor heightAccessor, Predicate<Holder<Biome>> validBiome) {
        public GenerationContext(final RegistryAccess registryAccess, final ChunkGenerator chunkGenerator, final BiomeSource biomeSource, final RandomState randomState, final StructureTemplateManager structureTemplateManager, final long seed, final ChunkPos chunkPos, final LevelHeightAccessor heightAccessor, final Predicate<Holder<Biome>> validBiome) {
            this(registryAccess, chunkGenerator, biomeSource, randomState, structureTemplateManager, makeRandom(seed, chunkPos), seed, chunkPos, heightAccessor, validBiome);
        }
        
        private static WorldgenRandom makeRandom(final long seed, final ChunkPos chunkPos) {
            if (UniverseConfig.useSecureSeedLogic) {
                return new WorldgenCryptoRandom(chunkPos.x, chunkPos.z, Globals.Salt.GENERATE_FEATURE, seed);
            }
            final WorldgenRandom worldgenRandom = new WorldgenRandom(new LegacyRandomSource(0L));
            worldgenRandom.setLargeFeatureSeed(seed, chunkPos.x, chunkPos.z);
            return worldgenRandom;
        }
    }
    
    record GenerationStub(BlockPos position, Either<Consumer<StructurePiecesBuilder>, StructurePiecesBuilder> generator) {
        public GenerationStub(final BlockPos position, final Consumer<StructurePiecesBuilder> generator) {
            this(position, Either.left(generator));
        }
        
        public StructurePiecesBuilder getPiecesBuilder() {
            return this.generator.map(consumer -> {
                final StructurePiecesBuilder structurePiecesBuilder = new StructurePiecesBuilder();
                consumer.accept(structurePiecesBuilder);
                return structurePiecesBuilder;
            }, builder -> builder);
        }
    }
    
    record StructureSettings(HolderSet<Biome> biomes, Map<MobCategory, StructureSpawnOverride> spawnOverrides, GenerationStep.Decoration step, TerrainAdjustment terrainAdaptation) {
        static final StructureSettings DEFAULT;
        public static final MapCodec<StructureSettings> CODEC;
        
        public StructureSettings(final HolderSet<Biome> biomes) {
            this(biomes, StructureSettings.DEFAULT.spawnOverrides, StructureSettings.DEFAULT.step, StructureSettings.DEFAULT.terrainAdaptation);
        }
        
        static {
            DEFAULT = new StructureSettings((HolderSet<Biome>)HolderSet.direct((Holder<Object>[])new Holder[0]), Map.of(), GenerationStep.Decoration.SURFACE_STRUCTURES, TerrainAdjustment.NONE);
            CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(RegistryCodecs.homogeneousList((ResourceKey<? extends Registry<Object>>)Registries.BIOME).fieldOf("biomes").forGetter(StructureSettings::biomes), Codec.simpleMap(MobCategory.CODEC, StructureSpawnOverride.CODEC, StringRepresentable.keys(MobCategory.values())).fieldOf("spawn_overrides").forGetter(StructureSettings::spawnOverrides), GenerationStep.Decoration.CODEC.fieldOf("step").forGetter(StructureSettings::step), TerrainAdjustment.CODEC.optionalFieldOf("terrain_adaptation", StructureSettings.DEFAULT.terrainAdaptation).forGetter(StructureSettings::terrainAdaptation)).apply(instance, StructureSettings::new));
        }
        
        public static class Builder
        {
            private final HolderSet<Biome> biomes;
            private Map<MobCategory, StructureSpawnOverride> spawnOverrides;
            private GenerationStep.Decoration step;
            private TerrainAdjustment terrainAdaption;
            
            public Builder(final HolderSet<Biome> biomes) {
                this.spawnOverrides = StructureSettings.DEFAULT.spawnOverrides;
                this.step = StructureSettings.DEFAULT.step;
                this.terrainAdaption = StructureSettings.DEFAULT.terrainAdaptation;
                this.biomes = biomes;
            }
            
            public Builder spawnOverrides(final Map<MobCategory, StructureSpawnOverride> spawnOverrides) {
                this.spawnOverrides = spawnOverrides;
                return this;
            }
            
            public Builder generationStep(final GenerationStep.Decoration generationStep) {
                this.step = generationStep;
                return this;
            }
            
            public Builder terrainAdapation(final TerrainAdjustment terrainAdaptation) {
                this.terrainAdaption = terrainAdaptation;
                return this;
            }
            
            public StructureSettings build() {
                return new StructureSettings(this.biomes, this.spawnOverrides, this.step, this.terrainAdaption);
            }
        }
    }
}
