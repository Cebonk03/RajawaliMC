// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.chunk;

import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.levelgen.Heightmap;
import java.util.function.Predicate;
import org.bukkit.event.Event;
import org.bukkit.Bukkit;
import org.bukkit.event.world.AsyncStructureSpawnEvent;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.core.RegistryAccess;
import it.unimi.dsi.fastutil.longs.LongIterator;
import net.minecraft.world.level.levelgen.structure.StructureSpawnOverride;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import org.bukkit.generator.LimitedRegion;
import java.util.Random;
import org.bukkit.generator.WorldInfo;
import org.bukkit.craftbukkit.util.RandomSourceWrapper;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import org.bukkit.generator.BlockPopulator;
import org.bukkit.craftbukkit.generator.CraftLimitedRegion;
import it.unimi.dsi.fastutil.ints.IntSet;
import net.minecraft.CrashReportCategory;
import net.minecraft.world.level.levelgen.feature.FeatureCountTracker;
import java.util.Arrays;
import it.unimi.dsi.fastutil.ints.IntArraySet;
import net.minecraft.ReportedException;
import net.minecraft.CrashReportDetail;
import net.minecraft.CrashReport;
import java.util.Collections;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import java.util.Objects;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.XoroshiroRandomSource;
import net.minecraft.world.level.levelgen.RandomSupport;
import com.universeprojects.util.secureseed.WorldgenCryptoRandom;
import com.universeprojects.util.secureseed.Globals;
import com.universeprojects.config.UniverseConfig;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.structure.StructureCheckResult;
import net.minecraft.world.level.ChunkPos;
import java.util.Iterator;
import org.bukkit.Location;
import org.bukkit.World;
import net.minecraft.world.level.LevelReader;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.ConcentricRingsStructurePlacement;
import java.util.Map;
import java.util.ArrayList;
import it.unimi.dsi.fastutil.objects.ObjectArraySet;
import java.util.Set;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import io.papermc.paper.util.MCUtil;
import io.papermc.paper.event.world.StructuresLocateEvent;
import org.bukkit.craftbukkit.generator.structure.CraftStructure;
import net.minecraft.world.level.Level;
import net.minecraft.core.Vec3i;
import org.bukkit.craftbukkit.util.CraftLocation;
import net.minecraft.SharedConstants;
import com.mojang.datafixers.util.Pair;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.core.HolderSet;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.biome.BiomeResolver;
import java.util.concurrent.CompletableFuture;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import java.util.Optional;
import org.spigotmc.SpigotWorldConfig;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.core.HolderLookup;
import com.mojang.serialization.MapCodec;
import com.google.common.base.Suppliers;
import java.util.Collection;
import net.minecraft.world.level.biome.BiomeGenerationSettings;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.core.Holder;
import java.util.function.Function;
import net.minecraft.world.level.biome.FeatureSorter;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.world.level.biome.BiomeSource;
import com.mojang.serialization.Codec;

public abstract class ChunkGenerator
{
    public static final Codec<ChunkGenerator> CODEC;
    protected final BiomeSource biomeSource;
    private final Supplier<List<FeatureSorter.StepFeatureData>> featuresPerStep;
    public final Function<Holder<Biome>, BiomeGenerationSettings> generationSettingsGetter;
    
    public ChunkGenerator(final BiomeSource biomeSource) {
        this(biomeSource, biome -> biome.value().getGenerationSettings());
    }
    
    public ChunkGenerator(final BiomeSource biomeSource, final Function<Holder<Biome>, BiomeGenerationSettings> generationSettingsGetter) {
        this.biomeSource = biomeSource;
        this.generationSettingsGetter = generationSettingsGetter;
        this.featuresPerStep = Suppliers.memoize(() -> FeatureSorter.buildFeaturesPerStep(List.copyOf((Collection<?>)biomeSource.possibleBiomes()), biome -> generationSettingsGetter.apply(biome).features(), true));
    }
    
    public void validate() {
        this.featuresPerStep.get();
    }
    
    protected abstract MapCodec<? extends ChunkGenerator> codec();
    
    public ChunkGeneratorStructureState createState(final HolderLookup<StructureSet> structureSetLookup, final RandomState randomState, final long seed, final SpigotWorldConfig conf) {
        return ChunkGeneratorStructureState.createForNormal(randomState, seed, this.biomeSource, structureSetLookup, conf);
    }
    
    public Optional<ResourceKey<MapCodec<? extends ChunkGenerator>>> getTypeNameForDataFixer() {
        return BuiltInRegistries.CHUNK_GENERATOR.getResourceKey(this.codec());
    }
    
    public CompletableFuture<ChunkAccess> createBiomes(final RandomState randomState, final Blender blender, final StructureManager structureManager, final ChunkAccess chunk) {
        return CompletableFuture.supplyAsync(() -> {
            chunk.fillBiomesFromNoise(this.biomeSource, randomState.sampler());
            return chunk;
        }, Runnable::run);
    }
    
    public abstract void applyCarvers(final WorldGenRegion p0, final long p1, final RandomState p2, final BiomeManager p3, final StructureManager p4, final ChunkAccess p5);
    
    public Pair<BlockPos, Holder<Structure>> findNearestMapStructure(final ServerLevel level, HolderSet<Structure> structure, BlockPos pos, int radius, boolean skipKnownStructures) {
        if (SharedConstants.DEBUG_DISABLE_FEATURES) {
            return null;
        }
        final World bukkitWorld = level.getWorld();
        final Location origin = CraftLocation.toBukkit(pos, level);
        final List<org.bukkit.generator.structure.Structure> apiStructures = structure.stream().map((Function<? super Holder<Structure>, ? extends org.bukkit.generator.structure.Structure>)CraftStructure::minecraftHolderToBukkit).toList();
        if (!apiStructures.isEmpty()) {
            final StructuresLocateEvent event = new StructuresLocateEvent(bukkitWorld, origin, apiStructures, radius, skipKnownStructures);
            if (!event.callEvent()) {
                return null;
            }
            if (event.getResult() != null) {
                return Pair.of(MCUtil.toBlockPos(event.getResult().pos()), CraftStructure.bukkitToMinecraftHolder(event.getResult().structure()));
            }
            pos = CraftLocation.toBlockPosition(event.getOrigin());
            radius = event.getRadius();
            skipKnownStructures = event.shouldFindUnexplored();
            structure = (HolderSet<Structure>)HolderSet.direct(CraftStructure::bukkitToMinecraftHolder, event.getStructures());
        }
        final ChunkGeneratorStructureState generatorState = level.getChunkSource().getGeneratorState();
        final Map<StructurePlacement, Set<Holder<Structure>>> map = new Object2ObjectArrayMap<StructurePlacement, Set<Holder<Structure>>>();
        for (final Holder<Structure> holder : structure) {
            for (final StructurePlacement structurePlacement : generatorState.getPlacementsForStructure(holder)) {
                map.computeIfAbsent(structurePlacement, key -> new ObjectArraySet()).add(holder);
            }
        }
        if (map.isEmpty()) {
            return null;
        }
        Pair<BlockPos, Holder<Structure>> pair = null;
        double d = Double.MAX_VALUE;
        final StructureManager structureManager = level.structureManager();
        final List<Map.Entry<StructurePlacement, Set<Holder<Structure>>>> list = new ArrayList<Map.Entry<StructurePlacement, Set<Holder<Structure>>>>(map.size());
        for (final Map.Entry<StructurePlacement, Set<Holder<Structure>>> entry : map.entrySet()) {
            final StructurePlacement structurePlacement2 = entry.getKey();
            if (structurePlacement2 instanceof final ConcentricRingsStructurePlacement concentricRingsStructurePlacement) {
                final Pair<BlockPos, Holder<Structure>> nearestGeneratedStructure = this.getNearestGeneratedStructure(entry.getValue(), level, structureManager, pos, skipKnownStructures, concentricRingsStructurePlacement);
                if (nearestGeneratedStructure == null) {
                    continue;
                }
                final BlockPos blockPos = nearestGeneratedStructure.getFirst();
                final double d2 = pos.distSqr(blockPos);
                if (d2 >= d) {
                    continue;
                }
                d = d2;
                pair = nearestGeneratedStructure;
            }
            else {
                if (!(structurePlacement2 instanceof RandomSpreadStructurePlacement)) {
                    continue;
                }
                list.add(entry);
            }
        }
        if (!list.isEmpty()) {
            final int sectionPosX = SectionPos.blockToSectionCoord(pos.getX());
            final int sectionPosZ = SectionPos.blockToSectionCoord(pos.getZ());
            for (int i = 0; i <= radius; ++i) {
                boolean flag = false;
                for (final Map.Entry<StructurePlacement, Set<Holder<Structure>>> entry2 : list) {
                    final RandomSpreadStructurePlacement randomSpreadStructurePlacement = entry2.getKey();
                    final Pair<BlockPos, Holder<Structure>> nearestGeneratedStructure2 = getNearestGeneratedStructure(entry2.getValue(), level, structureManager, sectionPosX, sectionPosZ, i, skipKnownStructures, generatorState.getLevelSeed(), randomSpreadStructurePlacement);
                    if (nearestGeneratedStructure2 != null) {
                        flag = true;
                        final double d3 = pos.distSqr(nearestGeneratedStructure2.getFirst());
                        if (d3 >= d) {
                            continue;
                        }
                        d = d3;
                        pair = nearestGeneratedStructure2;
                    }
                }
                if (flag) {
                    return pair;
                }
            }
        }
        return pair;
    }
    
    private Pair<BlockPos, Holder<Structure>> getNearestGeneratedStructure(final Set<Holder<Structure>> structureHoldersSet, final ServerLevel level, final StructureManager structureManager, final BlockPos pos, final boolean skipKnownStructures, final ConcentricRingsStructurePlacement placement) {
        final List<ChunkPos> ringPositionsFor = level.getChunkSource().getGeneratorState().getRingPositionsFor(placement);
        if (ringPositionsFor == null) {
            throw new IllegalStateException("Somehow tried to find structures for a placement that doesn't exist");
        }
        Pair<BlockPos, Holder<Structure>> pair = null;
        double d = Double.MAX_VALUE;
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        for (final ChunkPos chunkPos : ringPositionsFor) {
            if (!level.paperConfig().environment.locateStructuresOutsideWorldBorder && !level.getWorldBorder().isChunkInBounds(chunkPos.x, chunkPos.z)) {
                continue;
            }
            mutableBlockPos.set(SectionPos.sectionToBlockCoord(chunkPos.x, 8), 32, SectionPos.sectionToBlockCoord(chunkPos.z, 8));
            final double d2 = mutableBlockPos.distSqr(pos);
            final boolean flag = pair == null || d2 < d;
            if (!flag) {
                continue;
            }
            final Pair<BlockPos, Holder<Structure>> structureGeneratingAt = getStructureGeneratingAt(structureHoldersSet, level, structureManager, skipKnownStructures, placement, chunkPos);
            if (structureGeneratingAt == null) {
                continue;
            }
            pair = structureGeneratingAt;
            d = d2;
        }
        return pair;
    }
    
    private static Pair<BlockPos, Holder<Structure>> getNearestGeneratedStructure(final Set<Holder<Structure>> structureHoldersSet, final LevelReader level, final StructureManager structureManager, final int x, final int y, final int z, final boolean skipKnownStructures, final long seed, final RandomSpreadStructurePlacement spreadPlacement) {
        final int spacing = spreadPlacement.spacing();
        for (int i = -z; i <= z; ++i) {
            final int radius = z;
            final boolean onBorderAlongZAxis;
            final boolean flag = onBorderAlongZAxis = (i == -z || i == z);
            for (int i2 = -radius; i2 <= radius; i2 += (onBorderAlongZAxis ? 1 : (radius * 2))) {
                final int i3 = x + spacing * i;
                final int i4 = y + spacing * i2;
                final ChunkPos potentialStructureChunk = spreadPlacement.getPotentialStructureChunk(seed, i3, i4);
                final Pair<BlockPos, Holder<Structure>> structureGeneratingAt = getStructureGeneratingAt(structureHoldersSet, level, structureManager, skipKnownStructures, spreadPlacement, potentialStructureChunk);
                if (structureGeneratingAt != null) {
                    return structureGeneratingAt;
                }
            }
        }
        return null;
    }
    
    private static Pair<BlockPos, Holder<Structure>> getStructureGeneratingAt(final Set<Holder<Structure>> structureHoldersSet, final LevelReader level, final StructureManager structureManager, final boolean skipKnownStructures, final StructurePlacement placement, final ChunkPos chunkPos) {
        for (final Holder<Structure> holder : structureHoldersSet) {
            final StructureCheckResult structureCheckResult = structureManager.checkStructurePresence(chunkPos, holder.value(), placement, skipKnownStructures);
            if (structureCheckResult != StructureCheckResult.START_NOT_PRESENT) {
                if (!skipKnownStructures && structureCheckResult == StructureCheckResult.START_PRESENT) {
                    return Pair.of(placement.getLocatePos(chunkPos), holder);
                }
                final ChunkAccess chunk = level.moonrise$syncLoadNonFull(chunkPos.x, chunkPos.z, ChunkStatus.STRUCTURE_STARTS);
                final StructureStart startForStructure = structureManager.getStartForStructure(SectionPos.bottomOf(chunk), holder.value(), chunk);
                if (startForStructure != null && startForStructure.isValid() && (!skipKnownStructures || tryAddReference(structureManager, startForStructure))) {
                    return Pair.of(placement.getLocatePos(startForStructure.getChunkPos()), holder);
                }
                continue;
            }
        }
        return null;
    }
    
    private static boolean tryAddReference(final StructureManager structureManager, final StructureStart structureStart) {
        if (structureStart.canBeReferenced()) {
            structureManager.addReference(structureStart);
            return true;
        }
        return false;
    }
    
    public void addVanillaDecorations(final WorldGenLevel level, final ChunkAccess chunk, final StructureManager structureManager) {
        final ChunkPos pos = chunk.getPos();
        if (!SharedConstants.debugVoidTerrain(pos)) {
            final SectionPos sectionPos = SectionPos.of(pos, level.getMinSectionY());
            final BlockPos blockPos = sectionPos.origin();
            final Registry<Structure> registry = level.registryAccess().lookupOrThrow((ResourceKey<? extends Registry<? extends Structure>>)Registries.STRUCTURE);
            final Map<Integer, List<Structure>> map = registry.stream().collect((Collector<? super Structure, ?, Map<Integer, List<Structure>>>)Collectors.groupingBy(structure1 -> structure1.step().ordinal()));
            final List<FeatureSorter.StepFeatureData> list = this.featuresPerStep.get();
            final WorldgenRandom worldgenRandom = UniverseConfig.useSecureSeedLogic ? new WorldgenCryptoRandom(blockPos.getX(), blockPos.getZ(), Globals.Salt.UNDEFINED, 0L) : new WorldgenRandom(new XoroshiroRandomSource(RandomSupport.generateUniqueSeed()));
            final long l = worldgenRandom.setDecorationSeed(level.getSeed(), blockPos.getX(), blockPos.getZ());
            final Set<Holder<Biome>> set = new ObjectArraySet<Holder<Biome>>();
            ChunkPos.rangeClosed(sectionPos.chunk(), 1).forEach(chunkPos -> {
                final ChunkAccess chunk2 = level.getChunk(chunkPos.x, chunkPos.z);
                chunk2.getSections();
                final LevelChunkSection[] array;
                int j = 0;
                for (int length = array.length; j < length; ++j) {
                    final LevelChunkSection levelChunkSection = array[j];
                    levelChunkSection.getBiomes();
                    Objects.requireNonNull(set);
                    final PalettedContainerRO<Holder<Biome>> palettedContainerRO;
                    palettedContainerRO.getAll(set::add);
                }
                return;
            });
            set.retainAll(this.biomeSource.possibleBiomes());
            final int size = list.size();
            try {
                final Registry<PlacedFeature> registry2 = level.registryAccess().lookupOrThrow((ResourceKey<? extends Registry<? extends PlacedFeature>>)Registries.PLACED_FEATURE);
                for (int max = Math.max(GenerationStep.Decoration.values().length, size), i = 0; i < max; ++i) {
                    int i2 = 0;
                    if (structureManager.shouldGenerateStructures()) {
                        for (final Structure structure : map.getOrDefault(i, Collections.emptyList())) {
                            worldgenRandom.setFeatureSeed(l, i2, i);
                            final Supplier<String> supplier = () -> {
                                registry.getResourceKey(structure).map((Function<? super ResourceKey<Structure>, ?>)Object::toString);
                                Objects.requireNonNull(structure);
                                final Optional<String> optional;
                                return (String)optional.orElseGet(structure::toString);
                            };
                            try {
                                level.setCurrentlyGenerating(supplier);
                                structureManager.startsForStructure(sectionPos, structure).forEach(structureStart -> structureStart.placeInChunk(level, structureManager, this, worldgenRandom, getWritableArea(chunk), pos));
                            }
                            catch (final Exception var29) {
                                final CrashReport crashReport = CrashReport.forThrowable(var29, "Feature placement");
                                final CrashReportCategory addCategory = crashReport.addCategory("Feature");
                                final String name = "Description";
                                final Supplier<String> obj = supplier;
                                Objects.requireNonNull(obj);
                                addCategory.setDetail(name, (CrashReportDetail<String>)obj::get);
                                throw new ReportedException(crashReport);
                            }
                            ++i2;
                        }
                    }
                    if (i < size) {
                        final IntSet set2 = (IntSet)new IntArraySet();
                        for (final Holder<Biome> holder : set) {
                            final List<HolderSet<PlacedFeature>> list2 = this.generationSettingsGetter.apply(holder).features();
                            if (i < list2.size()) {
                                final HolderSet<PlacedFeature> holderSet = list2.get(i);
                                final FeatureSorter.StepFeatureData stepFeatureData = list.get(i);
                                holderSet.stream().map((Function<? super Holder<PlacedFeature>, ?>)Holder::value).forEach(feature -> set1.add(stepFeatureData.indexMapping().applyAsInt(feature)));
                            }
                        }
                        final int size2 = set2.size();
                        final int[] ints = set2.toIntArray();
                        Arrays.sort(ints);
                        final FeatureSorter.StepFeatureData stepFeatureData2 = list.get(i);
                        for (final int i4 : ints) {
                            final PlacedFeature placedFeature = stepFeatureData2.features().get(i4);
                            final Supplier<String> supplier2 = () -> {
                                registry1.getResourceKey(placedFeature).map((Function<? super ResourceKey<PlacedFeature>, ?>)Object::toString);
                                Objects.requireNonNull(placedFeature);
                                final Optional<String> optional2;
                                return (String)optional2.orElseGet(placedFeature::toString);
                            };
                            long featurePopulationSeed = l;
                            final long configFeatureSeed = level.getMinecraftWorld().paperConfig().featureSeeds.features.getLong(placedFeature.feature());
                            if (configFeatureSeed != -1L) {
                                featurePopulationSeed = worldgenRandom.setDecorationSeed(configFeatureSeed, blockPos.getX(), blockPos.getZ());
                            }
                            worldgenRandom.setFeatureSeed(featurePopulationSeed, i4, i);
                            try {
                                level.setCurrentlyGenerating(supplier2);
                                placedFeature.placeWithBiomeCheck(level, this, worldgenRandom, blockPos);
                            }
                            catch (final Exception var30) {
                                final CrashReport crashReport2 = CrashReport.forThrowable(var30, "Feature placement");
                                final CrashReportCategory addCategory2 = crashReport2.addCategory("Feature");
                                final String name2 = "Description";
                                final Supplier<String> obj2 = supplier2;
                                Objects.requireNonNull(obj2);
                                addCategory2.setDetail(name2, (CrashReportDetail<String>)obj2::get);
                                throw new ReportedException(crashReport2);
                            }
                        }
                    }
                }
                level.setCurrentlyGenerating(null);
                if (SharedConstants.DEBUG_FEATURE_COUNT) {
                    FeatureCountTracker.chunkDecorated(level.getLevel());
                }
            }
            catch (final Exception var31) {
                final CrashReport crashReport3 = CrashReport.forThrowable(var31, "Biome decoration");
                crashReport3.addCategory("Generation").setDetail("CenterX", pos.x).setDetail("CenterZ", pos.z).setDetail("Decoration Seed", l);
                throw new ReportedException(crashReport3);
            }
        }
    }
    
    public void applyBiomeDecoration(final WorldGenLevel level, final ChunkAccess chunk, final StructureManager structureManager) {
        this.applyBiomeDecoration(level, chunk, structureManager, true);
    }
    
    public void applyBiomeDecoration(final WorldGenLevel level, final ChunkAccess chunk, final StructureManager structureManager, final boolean addVanillaDecorations) {
        if (addVanillaDecorations) {
            this.addVanillaDecorations(level, chunk, structureManager);
        }
        final World world = level.getMinecraftWorld().getWorld();
        if (!world.getPopulators().isEmpty()) {
            final CraftLimitedRegion limitedRegion = new CraftLimitedRegion(level, chunk.getPos());
            final int x = chunk.getPos().x;
            final int z = chunk.getPos().z;
            for (final BlockPopulator populator : world.getPopulators()) {
                final WorldgenRandom seededrandom = new WorldgenRandom(new LegacyRandomSource(level.getSeed()));
                seededrandom.setDecorationSeed(level.getSeed(), x, z);
                populator.populate(world, new RandomSourceWrapper.RandomWrapper(seededrandom), x, z, limitedRegion);
            }
            limitedRegion.saveEntities();
            limitedRegion.breakLink();
        }
    }
    
    private static BoundingBox getWritableArea(final ChunkAccess chunk) {
        final ChunkPos pos = chunk.getPos();
        final int minBlockX = pos.getMinBlockX();
        final int minBlockZ = pos.getMinBlockZ();
        final LevelHeightAccessor heightAccessorForGeneration = chunk.getHeightAccessorForGeneration();
        final int i = heightAccessorForGeneration.getMinY() + 1;
        final int maxY = heightAccessorForGeneration.getMaxY();
        return new BoundingBox(minBlockX, i, minBlockZ, minBlockX + 15, maxY, minBlockZ + 15);
    }
    
    public abstract void buildSurface(final WorldGenRegion p0, final StructureManager p1, final RandomState p2, final ChunkAccess p3);
    
    public abstract void spawnOriginalMobs(final WorldGenRegion p0);
    
    public int getSpawnHeight(final LevelHeightAccessor level) {
        return 64;
    }
    
    public BiomeSource getBiomeSource() {
        return this.biomeSource;
    }
    
    public abstract int getGenDepth();
    
    public WeightedList<MobSpawnSettings.SpawnerData> getMobsAt(final Holder<Biome> biome, final StructureManager structureManager, final MobCategory category, final BlockPos pos) {
        final Map<Structure, LongSet> allStructuresAt = structureManager.getAllStructuresAt(pos);
        for (final Map.Entry<Structure, LongSet> entry : allStructuresAt.entrySet()) {
            final Structure structure = entry.getKey();
            final StructureSpawnOverride structureSpawnOverride = structure.spawnOverrides().get(category);
            if (structureSpawnOverride != null) {
                for (final long l : entry.getValue()) {
                    final StructureStart startForStructure = structureManager.getStartForStructure(null, structure, structureManager.level.getChunk(ChunkPos.getX(l), ChunkPos.getZ(l), ChunkStatus.STRUCTURE_STARTS));
                    if (startForStructure != null && startForStructure.isValid()) {
                        if (structureSpawnOverride.boundingBox() == StructureSpawnOverride.BoundingBoxType.PIECE) {
                            if (!structureManager.structureHasPieceAt(pos, startForStructure)) {
                                continue;
                            }
                        }
                        else if (!startForStructure.getBoundingBox().isInside(pos)) {
                            continue;
                        }
                        return structureSpawnOverride.spawns();
                    }
                }
            }
        }
        return biome.value().getMobSettings().getMobs(category);
    }
    
    public void createStructures(final RegistryAccess registryAccess, final ChunkGeneratorStructureState structureState, final StructureManager structureManager, final ChunkAccess chunk, final StructureTemplateManager structureTemplateManager, final ResourceKey<Level> level) {
        if (!SharedConstants.DEBUG_DISABLE_STRUCTURES) {
            final ChunkPos pos = chunk.getPos();
            final SectionPos sectionPos = SectionPos.bottomOf(chunk);
            final RandomState randomState = structureState.randomState();
            structureState.possibleStructureSets().forEach(structures -> {
                final StructurePlacement structurePlacement = structures.value().placement();
                final List<StructureSet.StructureSelectionEntry> list = structures.value().structures();
                list.iterator();
                final Iterator iterator;
                while (iterator.hasNext()) {
                    final StructureSet.StructureSelectionEntry structureSelectionEntry = iterator.next();
                    final StructureStart startForStructure = structureManager.getStartForStructure(sectionPos, structureSelectionEntry.structure().value(), chunk);
                    if (startForStructure != null && startForStructure.isValid()) {
                        return;
                    }
                }
                final int x = pos.x;
                final int z = pos.z;
                ResourceKey<StructureSet> key;
                if (structurePlacement instanceof final ChunkGeneratorStructureState.KeyedRandomSpreadStructurePlacement keyed) {
                    key = keyed.key;
                }
                else {
                    key = null;
                }
                final StructurePlacement structurePlacement2;
                if (structurePlacement2.isStructureChunk(structureState, x, z, key)) {
                    if (list.size() == 1) {
                        this.tryGenerateStructure(list.get(0), structureManager, registryAccess, randomState, structureTemplateManager, structureState.getLevelSeed(), chunk, pos, sectionPos, level);
                    }
                    else {
                        final ArrayList<StructureSet.StructureSelectionEntry> list2 = new ArrayList<StructureSet.StructureSelectionEntry>(list.size());
                        list2.addAll(list);
                        WorldgenRandom worldgenRandom;
                        if (UniverseConfig.useSecureSeedLogic) {
                            worldgenRandom = new WorldgenCryptoRandom(pos.x, pos.z, Globals.Salt.GENERATE_FEATURE, 0L);
                        }
                        else {
                            new WorldgenRandom(new LegacyRandomSource(0L));
                            final WorldgenRandom worldgenRandom2;
                            worldgenRandom = worldgenRandom2;
                            worldgenRandom.setLargeFeatureSeed(structureState.getLevelSeed(), pos.x, pos.z);
                        }
                        int i = 0;
                        list2.iterator();
                        final Iterator iterator2;
                        while (iterator2.hasNext()) {
                            final StructureSet.StructureSelectionEntry structureSelectionEntry2 = iterator2.next();
                            i += structureSelectionEntry2.weight();
                        }
                        while (!list2.isEmpty()) {
                            int randomInt = worldgenRandom.nextInt(i);
                            int i2 = 0;
                            list2.iterator();
                            final Iterator iterator3;
                            while (iterator3.hasNext()) {
                                final StructureSet.StructureSelectionEntry structureSelectionEntry3 = iterator3.next();
                                randomInt -= structureSelectionEntry3.weight();
                                if (randomInt < 0) {
                                    break;
                                }
                                else {
                                    ++i2;
                                }
                            }
                            final StructureSet.StructureSelectionEntry structureSelectionEntry4 = list2.get(i2);
                            if (!this.tryGenerateStructure(structureSelectionEntry4, structureManager, registryAccess, randomState, structureTemplateManager, structureState.getLevelSeed(), chunk, pos, sectionPos, level)) {
                                list2.remove(i2);
                                i -= structureSelectionEntry4.weight();
                            }
                        }
                    }
                }
            });
        }
    }
    
    private boolean tryGenerateStructure(final StructureSet.StructureSelectionEntry structureSelectionEntry, final StructureManager structureManager, final RegistryAccess registryAccess, final RandomState random, final StructureTemplateManager structureTemplateManager, final long seed, final ChunkAccess chunk, final ChunkPos chunkPos, final SectionPos sectionPos, final ResourceKey<Level> level) {
        final Structure structure = structureSelectionEntry.structure().value();
        final int i = fetchReferences(structureManager, chunk, sectionPos, structure);
        final HolderSet<Biome> biomes;
        final HolderSet<Biome> holderSet = biomes = structure.biomes();
        Objects.requireNonNull(biomes);
        final Predicate<Holder<Biome>> predicate = (Predicate<Holder<Biome>>)biomes::contains;
        final StructureStart structureStart = structure.generate(structureSelectionEntry.structure(), level, registryAccess, this, this.biomeSource, random, structureTemplateManager, seed, chunkPos, i, chunk, predicate);
        if (!structureStart.isValid()) {
            return false;
        }
        final BoundingBox box = structureStart.getBoundingBox();
        final AsyncStructureSpawnEvent event = new AsyncStructureSpawnEvent(structureManager.level.getMinecraftWorld().getWorld(), CraftStructure.minecraftToBukkit(structure), new org.bukkit.util.BoundingBox(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ()), chunkPos.x, chunkPos.z);
        Bukkit.getPluginManager().callEvent(event);
        if (event.isCancelled()) {
            return true;
        }
        structureManager.setStartForStructure(sectionPos, structure, structureStart, chunk);
        return true;
    }
    
    private static int fetchReferences(final StructureManager structureManager, final ChunkAccess chunk, final SectionPos sectionPos, final Structure structure) {
        final StructureStart startForStructure = structureManager.getStartForStructure(sectionPos, structure, chunk);
        return (startForStructure != null) ? startForStructure.getReferences() : 0;
    }
    
    public void createReferences(final WorldGenLevel level, final StructureManager structureManager, final ChunkAccess chunk) {
        final int i = 8;
        final ChunkPos pos = chunk.getPos();
        final int i2 = pos.x;
        final int i3 = pos.z;
        final int minBlockX = pos.getMinBlockX();
        final int minBlockZ = pos.getMinBlockZ();
        final SectionPos sectionPos = SectionPos.bottomOf(chunk);
        for (int i4 = i2 - 8; i4 <= i2 + 8; ++i4) {
            for (int i5 = i3 - 8; i5 <= i3 + 8; ++i5) {
                final long packedChunkPos = ChunkPos.asLong(i4, i5);
                for (final StructureStart structureStart : level.getChunk(i4, i5).getAllStarts().values()) {
                    try {
                        if (!structureStart.isValid() || !structureStart.getBoundingBox().intersects(minBlockX, minBlockZ, minBlockX + 15, minBlockZ + 15)) {
                            continue;
                        }
                        structureManager.addReferenceForStructure(sectionPos, structureStart.getStructure(), packedChunkPos, chunk);
                    }
                    catch (final Exception var21) {
                        final CrashReport crashReport = CrashReport.forThrowable(var21, "Generating structure reference");
                        final CrashReportCategory crashReportCategory = crashReport.addCategory("Structure");
                        final Optional<? extends Registry<Structure>> optional = (Optional<? extends Registry<Structure>>)level.registryAccess().lookup((ResourceKey<? extends Registry<?>>)Registries.STRUCTURE);
                        crashReportCategory.setDetail("Id", () -> optional.map(registry -> registry.getKey(structureStart.getStructure()).toString()).orElse("UNKNOWN"));
                        crashReportCategory.setDetail("Name", () -> BuiltInRegistries.STRUCTURE_TYPE.getKey(structureStart.getStructure().type()).toString());
                        crashReportCategory.setDetail("Class", () -> structureStart.getStructure().getClass().getCanonicalName());
                        throw new ReportedException(crashReport);
                    }
                }
            }
        }
    }
    
    public abstract CompletableFuture<ChunkAccess> fillFromNoise(final Blender p0, final RandomState p1, final StructureManager p2, final ChunkAccess p3);
    
    public abstract int getSeaLevel();
    
    public abstract int getMinY();
    
    public abstract int getBaseHeight(final int p0, final int p1, final Heightmap.Types p2, final LevelHeightAccessor p3, final RandomState p4);
    
    public abstract NoiseColumn getBaseColumn(final int p0, final int p1, final LevelHeightAccessor p2, final RandomState p3);
    
    public int getFirstFreeHeight(final int x, final int z, final Heightmap.Types type, final LevelHeightAccessor level, final RandomState random) {
        return this.getBaseHeight(x, z, type, level, random);
    }
    
    public int getFirstOccupiedHeight(final int x, final int z, final Heightmap.Types types, final LevelHeightAccessor level, final RandomState random) {
        return this.getBaseHeight(x, z, types, level, random) - 1;
    }
    
    public abstract void addDebugScreenInfo(final List<String> p0, final RandomState p1, final BlockPos p2);
    
    @Deprecated
    public BiomeGenerationSettings getBiomeGenerationSettings(final Holder<Biome> biome) {
        return this.generationSettingsGetter.apply(biome);
    }
    
    static {
        CODEC = BuiltInRegistries.CHUNK_GENERATOR.byNameCodec().dispatchStable((Function<? super ChunkGenerator, ? extends MapCodec<? extends ChunkGenerator>>)ChunkGenerator::codec, (Function<? super MapCodec<? extends ChunkGenerator>, ? extends MapCodec<? extends ChunkGenerator>>)Function.identity());
    }
}
