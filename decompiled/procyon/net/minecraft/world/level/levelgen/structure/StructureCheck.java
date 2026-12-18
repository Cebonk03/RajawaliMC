// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure;

import com.mojang.logging.LogUtils;
import java.util.Iterator;
import java.util.Map;
import java.util.Optional;
import net.minecraft.resources.Identifier;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2IntMaps;
import net.minecraft.nbt.Tag;
import ca.spottedleaf.dataconverter.minecraft.MCDataConverter;
import ca.spottedleaf.dataconverter.minecraft.util.Version;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import net.minecraft.world.level.chunk.storage.SimpleRegionStorage;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.StreamTagVisitor;
import net.minecraft.nbt.visitors.CollectFields;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagType;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.visitors.FieldSelector;
import net.minecraft.core.HolderSet;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.core.Holder;
import java.util.function.Predicate;
import java.util.Objects;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.structure.structures.BuriedTreasureStructure;
import net.minecraft.world.level.levelgen.structure.structures.MineshaftStructure;
import net.minecraft.server.level.ServerLevel;
import ca.spottedleaf.moonrise.common.map.SynchronisedLong2BooleanMap;
import java.util.concurrent.ConcurrentHashMap;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import ca.spottedleaf.moonrise.common.map.SynchronisedLong2ObjectMap;
import com.mojang.datafixers.DataFixer;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.level.chunk.storage.ChunkScanAccess;
import org.slf4j.Logger;

public class StructureCheck
{
    private static final Logger LOGGER;
    private static final int NO_STRUCTURE = -1;
    private final ChunkScanAccess storageAccess;
    private final RegistryAccess registryAccess;
    private final StructureTemplateManager structureTemplateManager;
    private final ResourceKey<LevelStem> dimension;
    private final ChunkGenerator chunkGenerator;
    private final RandomState randomState;
    private final LevelHeightAccessor heightAccessor;
    private final BiomeSource biomeSource;
    private final long seed;
    private final DataFixer fixerUpper;
    private static final int CHUNK_TOTAL_LIMIT = 2020050;
    private static final int PER_FEATURE_CHECK_LIMIT = 2020050;
    private final SynchronisedLong2ObjectMap<Object2IntMap<Structure>> loadedChunksSafe;
    private final ConcurrentHashMap<Structure, SynchronisedLong2BooleanMap> featureChecksSafe;
    
    public StructureCheck(final ChunkScanAccess storageAccess, final RegistryAccess registryAccess, final StructureTemplateManager structureTemplateManager, final ResourceKey<LevelStem> dimension, final ChunkGenerator chunkGenerator, final RandomState randomState, final LevelHeightAccessor heightAccessor, final BiomeSource biomeSource, final long seed, final DataFixer fixerUpper) {
        this.loadedChunksSafe = new SynchronisedLong2ObjectMap<Object2IntMap<Structure>>(2020050);
        this.featureChecksSafe = new ConcurrentHashMap<Structure, SynchronisedLong2BooleanMap>();
        this.storageAccess = storageAccess;
        this.registryAccess = registryAccess;
        this.structureTemplateManager = structureTemplateManager;
        this.dimension = dimension;
        this.chunkGenerator = chunkGenerator;
        this.randomState = randomState;
        this.heightAccessor = heightAccessor;
        this.biomeSource = biomeSource;
        this.seed = seed;
        this.fixerUpper = fixerUpper;
    }
    
    private Integer getSaltOverride(final Structure type) {
        final LevelHeightAccessor heightAccessor = this.heightAccessor;
        if (heightAccessor instanceof final ServerLevel serverLevel) {
            if (type instanceof MineshaftStructure) {
                return serverLevel.spigotConfig.mineshaftSeed;
            }
            if (type instanceof BuriedTreasureStructure) {
                return serverLevel.spigotConfig.buriedTreasureSeed;
            }
        }
        return null;
    }
    
    public StructureCheckResult checkStart(final ChunkPos chunkPos, final Structure structure, final StructurePlacement placement, final boolean skipKnownStructures) {
        final long packedChunkPos = chunkPos.toLong();
        final Object2IntMap<Structure> map = this.loadedChunksSafe.get(packedChunkPos);
        if (map != null) {
            return this.checkStructureInfo(map, structure, skipKnownStructures);
        }
        final StructureCheckResult structureCheckResult = this.tryLoadFromStorage(chunkPos, structure, skipKnownStructures, packedChunkPos);
        if (structureCheckResult != null) {
            return structureCheckResult;
        }
        if (!placement.applyAdditionalChunkRestrictions(chunkPos.x, chunkPos.z, this.seed, this.getSaltOverride(structure))) {
            return StructureCheckResult.START_NOT_PRESENT;
        }
        final boolean flag = this.featureChecksSafe.computeIfAbsent(structure, structure1 -> new SynchronisedLong2BooleanMap(2020050)).getOrCompute(packedChunkPos, l -> this.canCreateStructure(chunkPos, structure));
        return flag ? StructureCheckResult.CHUNK_LOAD_NEEDED : StructureCheckResult.START_NOT_PRESENT;
    }
    
    private boolean canCreateStructure(final ChunkPos chunkPos, final Structure structure) {
        final RegistryAccess registryAccess = this.registryAccess;
        final ChunkGenerator chunkGenerator = this.chunkGenerator;
        final BiomeSource biomeSource = this.biomeSource;
        final RandomState randomState = this.randomState;
        final StructureTemplateManager structureTemplateManager = this.structureTemplateManager;
        final long seed = this.seed;
        final LevelHeightAccessor heightAccessor = this.heightAccessor;
        final HolderSet<Biome> biomes = structure.biomes();
        Objects.requireNonNull(biomes);
        return structure.findValidGenerationPoint(new Structure.GenerationContext(registryAccess, chunkGenerator, biomeSource, randomState, structureTemplateManager, seed, chunkPos, heightAccessor, (Predicate<Holder<Biome>>)biomes::contains)).isPresent();
    }
    
    private StructureCheckResult tryLoadFromStorage(final ChunkPos chunkPos, final Structure structure, final boolean skipKnownStructures, final long packedChunkPos) {
        final CollectFields collectFields = new CollectFields(new FieldSelector[] { new FieldSelector(IntTag.TYPE, "DataVersion"), new FieldSelector("Level", "Structures", CompoundTag.TYPE, "Starts"), new FieldSelector("structures", CompoundTag.TYPE, "starts") });
        try {
            this.storageAccess.scanChunk(chunkPos, collectFields).join();
        }
        catch (final Exception var13) {
            StructureCheck.LOGGER.warn("Failed to read chunk {}", chunkPos, var13);
            return StructureCheckResult.CHUNK_LOAD_NEEDED;
        }
        final Tag result = collectFields.getResult();
        if (!(result instanceof CompoundTag)) {
            return null;
        }
        final CompoundTag compoundTag = (CompoundTag)result;
        final int dataVersion = NbtUtils.getDataVersion(compoundTag);
        if (dataVersion <= 1493) {
            return StructureCheckResult.CHUNK_LOAD_NEEDED;
        }
        SimpleRegionStorage.injectDatafixingContext(compoundTag, ChunkMap.getChunkDataFixContextTag(this.dimension, this.chunkGenerator.getTypeNameForDataFixer()));
        CompoundTag compoundTag2;
        try {
            compoundTag2 = MCDataConverter.convertTag(MCTypeRegistry.CHUNK, compoundTag, dataVersion, Version.getCurrentVersion());
        }
        catch (final Exception var14) {
            StructureCheck.LOGGER.warn("Failed to partially datafix chunk {}", chunkPos, var14);
            return StructureCheckResult.CHUNK_LOAD_NEEDED;
        }
        final Object2IntMap<Structure> map = this.loadStructures(compoundTag2);
        if (map == null) {
            return null;
        }
        this.storeFullResults(packedChunkPos, map);
        return this.checkStructureInfo(map, structure, skipKnownStructures);
    }
    
    private Object2IntMap<Structure> loadStructures(final CompoundTag tag) {
        final Optional<CompoundTag> optional = tag.getCompound("structures").flatMap(compoundTag1 -> compoundTag1.getCompound("starts"));
        if (optional.isEmpty()) {
            return null;
        }
        final CompoundTag compoundTag = optional.get();
        if (compoundTag.isEmpty()) {
            return Object2IntMaps.emptyMap();
        }
        final Object2IntMap<Structure> map = new Object2IntOpenHashMap<Structure>();
        final Registry<Structure> registry = this.registryAccess.lookupOrThrow((ResourceKey<? extends Registry<? extends Structure>>)Registries.STRUCTURE);
        compoundTag.forEach((string, tag1) -> {
            final Identifier identifier = Identifier.tryParse(string);
            if (identifier != null) {
                final Structure structure = registry.getValue(identifier);
                if (structure != null) {
                    tag1.asCompound().ifPresent(compoundTag1 -> {
                        final String stringOr = compoundTag1.getStringOr("id", "");
                        if (!"INVALID".equals(stringOr)) {
                            final int intOr = compoundTag1.getIntOr("references", 0);
                            map.put(structure, intOr);
                        }
                    });
                }
            }
            return;
        });
        return map;
    }
    
    private static Object2IntMap<Structure> deduplicateEmptyMap(final Object2IntMap<Structure> map) {
        return map.isEmpty() ? Object2IntMaps.emptyMap() : map;
    }
    
    private StructureCheckResult checkStructureInfo(final Object2IntMap<Structure> structureChunks, final Structure structure, final boolean skipKnownStructures) {
        final int orDefault = structureChunks.getOrDefault(structure, -1);
        return (orDefault == -1 || (skipKnownStructures && orDefault != 0)) ? StructureCheckResult.START_NOT_PRESENT : StructureCheckResult.START_PRESENT;
    }
    
    public void onStructureLoad(final ChunkPos chunkPos, final Map<Structure, StructureStart> chunkStarts) {
        final long packedChunkPos = chunkPos.toLong();
        final Object2IntMap<Structure> map = new Object2IntOpenHashMap<Structure>();
        chunkStarts.forEach((structure, structureStart) -> {
            if (structureStart.isValid()) {
                map.put(structure, structureStart.getReferences());
            }
            return;
        });
        this.storeFullResults(packedChunkPos, map);
    }
    
    private void storeFullResults(final long chunkPos, final Object2IntMap<Structure> structureChunks) {
        this.loadedChunksSafe.put(chunkPos, deduplicateEmptyMap(structureChunks));
        for (final SynchronisedLong2BooleanMap value : this.featureChecksSafe.values()) {
            value.remove(chunkPos);
        }
    }
    
    public void incrementReference(final ChunkPos pos, final Structure structure) {
        this.loadedChunksSafe.compute(pos.toLong(), (_long, map) -> {
            if (map == null) {
                map = new Object2IntOpenHashMap<Structure>();
            }
            else {
                Object2IntOpenHashMap<Structure> clone = null;
                if (map instanceof Object2IntOpenHashMap) {
                    final Object2IntOpenHashMap<Structure> fastClone = map;
                    clone = fastClone.clone();
                }
                else {
                    new(it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap.class)();
                    new Object2IntOpenHashMap(map);
                }
                map = clone;
            }
            map.computeInt(structure, (structure1, integer) -> (integer == null) ? 1 : (integer + 1));
            return map;
        });
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
