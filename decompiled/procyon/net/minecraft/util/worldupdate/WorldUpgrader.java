// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.worldupdate;

import net.minecraft.world.level.chunk.storage.LegacyTagFixer;
import java.util.function.Supplier;
import net.minecraft.world.level.chunk.storage.RecreatingSimpleRegionStorage;
import net.minecraft.world.level.levelgen.structure.LegacyStructureDataHandler;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.SharedConstants;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.nbt.NbtUtils;
import java.util.Optional;
import net.minecraft.nbt.CompoundTag;
import java.nio.file.CopyOption;
import java.nio.file.Files;
import net.minecraft.ReportedException;
import java.util.concurrent.CompletionException;
import java.io.IOException;
import java.util.regex.Matcher;
import java.io.File;
import net.minecraft.world.level.chunk.storage.RegionFile;
import net.minecraft.world.level.chunk.storage.RegionStorageInfo;
import com.google.common.collect.Lists;
import net.minecraft.world.level.chunk.storage.SimpleRegionStorage;
import java.util.ListIterator;
import java.util.Iterator;
import java.util.List;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.util.datafix.DataFixTypes;
import java.util.concurrent.CompletableFuture;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import com.mojang.logging.LogUtils;
import java.nio.file.Path;
import net.minecraft.util.Util;
import net.minecraft.core.HolderLookup;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.core.registries.Registries;
import it.unimi.dsi.fastutil.objects.Reference2FloatMaps;
import it.unimi.dsi.fastutil.objects.Reference2FloatOpenHashMap;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.level.storage.WorldData;
import net.minecraft.world.level.storage.DimensionDataStorage;
import java.util.regex.Pattern;
import it.unimi.dsi.fastutil.objects.Reference2FloatMap;
import com.mojang.datafixers.DataFixer;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.Level;
import net.minecraft.resources.ResourceKey;
import java.util.Set;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import java.util.concurrent.ThreadFactory;
import org.slf4j.Logger;

public class WorldUpgrader implements AutoCloseable
{
    static final Logger LOGGER;
    private static final ThreadFactory THREAD_FACTORY;
    private static final String NEW_DIRECTORY_PREFIX = "new_";
    static final Component STATUS_UPGRADING_POI;
    static final Component STATUS_FINISHED_POI;
    static final Component STATUS_UPGRADING_ENTITIES;
    static final Component STATUS_FINISHED_ENTITIES;
    static final Component STATUS_UPGRADING_CHUNKS;
    static final Component STATUS_FINISHED_CHUNKS;
    final Registry<LevelStem> dimensions;
    final Set<ResourceKey<Level>> levels;
    final boolean eraseCache;
    final boolean recreateRegionFiles;
    final LevelStorageSource.LevelStorageAccess levelStorage;
    private final Thread thread;
    final DataFixer dataFixer;
    volatile boolean running;
    private volatile boolean finished;
    volatile float progress;
    volatile int totalChunks;
    volatile int totalFiles;
    volatile int converted;
    volatile int skipped;
    final Reference2FloatMap<ResourceKey<Level>> progressMap;
    volatile Component status;
    static final Pattern REGEX;
    final DimensionDataStorage overworldDataStorage;
    
    public WorldUpgrader(final LevelStorageSource.LevelStorageAccess levelStorage, final DataFixer dataFixer, final WorldData worldData, final RegistryAccess registryAccess, final boolean eraseCache, final boolean recreateRegionFiles) {
        this.running = true;
        this.progressMap = (Reference2FloatMap<ResourceKey<Level>>)Reference2FloatMaps.synchronize((Reference2FloatMap)new Reference2FloatOpenHashMap());
        this.status = Component.translatable("optimizeWorld.stage.counting");
        this.dimensions = registryAccess.lookupOrThrow((ResourceKey<? extends Registry<? extends LevelStem>>)Registries.LEVEL_STEM);
        this.levels = Stream.of(levelStorage.dimensionType).map((Function<? super ResourceKey<LevelStem>, ?>)Registries::levelStemToLevel).collect((Collector<? super Object, ?, Set<ResourceKey<Level>>>)Collectors.toUnmodifiableSet());
        this.eraseCache = eraseCache;
        this.dataFixer = dataFixer;
        this.levelStorage = levelStorage;
        this.overworldDataStorage = new DimensionDataStorage(this.levelStorage.getDimensionPath(Level.OVERWORLD).resolve("data"), dataFixer, registryAccess);
        this.recreateRegionFiles = recreateRegionFiles;
        (this.thread = WorldUpgrader.THREAD_FACTORY.newThread(this::work)).setUncaughtExceptionHandler((thread, throwable) -> {
            WorldUpgrader.LOGGER.error("Error upgrading world", throwable);
            this.status = Component.translatable("optimizeWorld.stage.failed");
            this.finished = true;
            return;
        });
        this.thread.start();
    }
    
    public void cancel() {
        this.running = false;
        try {
            this.thread.join();
        }
        catch (final InterruptedException ex) {}
    }
    
    private void work() {
        long millis = Util.getMillis();
        WorldUpgrader.LOGGER.info("Upgrading entities");
        new EntityUpgrader().upgrade();
        WorldUpgrader.LOGGER.info("Upgrading POIs");
        new PoiUpgrader().upgrade();
        WorldUpgrader.LOGGER.info("Upgrading blocks");
        new ChunkUpgrader().upgrade();
        this.overworldDataStorage.saveAndJoin();
        millis = Util.getMillis() - millis;
        WorldUpgrader.LOGGER.info("World optimizaton finished after {} seconds", (Object)(millis / 1000L));
        this.finished = true;
    }
    
    public boolean isFinished() {
        return this.finished;
    }
    
    public Set<ResourceKey<Level>> levels() {
        return this.levels;
    }
    
    public float dimensionProgress(final ResourceKey<Level> level) {
        return this.progressMap.getFloat((Object)level);
    }
    
    public float getProgress() {
        return this.progress;
    }
    
    public int getTotalChunks() {
        return this.totalChunks;
    }
    
    public int getConverted() {
        return this.converted;
    }
    
    public int getSkipped() {
        return this.skipped;
    }
    
    public Component getStatus() {
        return this.status;
    }
    
    @Override
    public void close() {
        this.overworldDataStorage.close();
    }
    
    static Path resolveRecreateDirectory(final Path path) {
        return path.resolveSibling("new_" + path.getFileName().toString());
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        THREAD_FACTORY = new ThreadFactoryBuilder().setDaemon(true).build();
        STATUS_UPGRADING_POI = Component.translatable("optimizeWorld.stage.upgrading.poi");
        STATUS_FINISHED_POI = Component.translatable("optimizeWorld.stage.finished.poi");
        STATUS_UPGRADING_ENTITIES = Component.translatable("optimizeWorld.stage.upgrading.entities");
        STATUS_FINISHED_ENTITIES = Component.translatable("optimizeWorld.stage.finished.entities");
        STATUS_UPGRADING_CHUNKS = Component.translatable("optimizeWorld.stage.upgrading.chunks");
        STATUS_FINISHED_CHUNKS = Component.translatable("optimizeWorld.stage.finished.chunks");
        REGEX = Pattern.compile("^r\\.(-?[0-9]+)\\.(-?[0-9]+)\\.mca$");
    }
    
    abstract class AbstractUpgrader
    {
        private final Component upgradingStatus;
        private final Component finishedStatus;
        private final String type;
        private final String folderName;
        protected CompletableFuture<Void> previousWriteFuture;
        protected final DataFixTypes dataFixType;
        
        AbstractUpgrader(final DataFixTypes dataFixType, final String type, final String folderName, final Component upgradingStatus, final Component finishedStatus) {
            this.dataFixType = dataFixType;
            this.type = type;
            this.folderName = folderName;
            this.upgradingStatus = upgradingStatus;
            this.finishedStatus = finishedStatus;
        }
        
        public void upgrade() {
            WorldUpgrader.this.totalFiles = 0;
            WorldUpgrader.this.totalChunks = 0;
            WorldUpgrader.this.converted = 0;
            WorldUpgrader.this.skipped = 0;
            final List<DimensionToUpgrade> dimensionsToUpgrade = this.getDimensionsToUpgrade();
            if (WorldUpgrader.this.totalChunks != 0) {
                final float f = (float)WorldUpgrader.this.totalFiles;
                WorldUpgrader.this.status = this.upgradingStatus;
                while (WorldUpgrader.this.running) {
                    boolean flag = false;
                    float f2 = 0.0f;
                    for (final DimensionToUpgrade dimensionToUpgrade : dimensionsToUpgrade) {
                        final ResourceKey<Level> resourceKey = dimensionToUpgrade.dimensionKey;
                        final ListIterator<FileToUpgrade> listIterator = dimensionToUpgrade.files;
                        final SimpleRegionStorage simpleRegionStorage = dimensionToUpgrade.storage;
                        if (listIterator.hasNext()) {
                            final FileToUpgrade fileToUpgrade = listIterator.next();
                            boolean flag2 = true;
                            for (final ChunkPos chunkPos : fileToUpgrade.chunksToUpgrade) {
                                flag2 = (flag2 && this.processOnePosition(resourceKey, simpleRegionStorage, chunkPos));
                                flag = true;
                            }
                            if (WorldUpgrader.this.recreateRegionFiles) {
                                if (flag2) {
                                    this.onFileFinished(fileToUpgrade.file);
                                }
                                else {
                                    WorldUpgrader.LOGGER.error("Failed to convert region file {}", fileToUpgrade.file.getPath());
                                }
                            }
                        }
                        final float f3 = listIterator.nextIndex() / f;
                        WorldUpgrader.this.progressMap.put((Object)resourceKey, f3);
                        f2 += f3;
                    }
                    WorldUpgrader.this.progress = f2;
                    if (!flag) {
                        break;
                    }
                }
                WorldUpgrader.this.status = this.finishedStatus;
                for (final DimensionToUpgrade dimensionToUpgrade2 : dimensionsToUpgrade) {
                    try {
                        dimensionToUpgrade2.storage.close();
                    }
                    catch (final Exception var14) {
                        WorldUpgrader.LOGGER.error("Error upgrading chunk", var14);
                    }
                }
            }
        }
        
        private List<DimensionToUpgrade> getDimensionsToUpgrade() {
            final List<DimensionToUpgrade> list = (List<DimensionToUpgrade>)Lists.newArrayList();
            for (final ResourceKey<Level> resourceKey : WorldUpgrader.this.levels) {
                final RegionStorageInfo regionStorageInfo = new RegionStorageInfo(WorldUpgrader.this.levelStorage.getLevelId(), resourceKey, this.type);
                final Path path = WorldUpgrader.this.levelStorage.getDimensionPath(resourceKey).resolve(this.folderName);
                final SimpleRegionStorage simpleRegionStorage = this.createStorage(regionStorageInfo, path);
                final ListIterator<FileToUpgrade> filesToProcess = this.getFilesToProcess(regionStorageInfo, path);
                list.add(new DimensionToUpgrade(resourceKey, simpleRegionStorage, filesToProcess));
            }
            return list;
        }
        
        protected abstract SimpleRegionStorage createStorage(final RegionStorageInfo p0, final Path p1);
        
        private ListIterator<FileToUpgrade> getFilesToProcess(final RegionStorageInfo regionStorageInfo, final Path path) {
            final List<FileToUpgrade> allChunkPositions = getAllChunkPositions(regionStorageInfo, path);
            WorldUpgrader.this.totalFiles += allChunkPositions.size();
            WorldUpgrader.this.totalChunks += allChunkPositions.stream().mapToInt(fileToUpgrade -> fileToUpgrade.chunksToUpgrade.size()).sum();
            return allChunkPositions.listIterator();
        }
        
        private static List<FileToUpgrade> getAllChunkPositions(final RegionStorageInfo regionStorageInfo, final Path path) {
            final File[] files = path.toFile().listFiles((directory, filename) -> filename.endsWith(".mca"));
            if (files == null) {
                return List.of();
            }
            final List<FileToUpgrade> list = (List<FileToUpgrade>)Lists.newArrayList();
            for (final File file : files) {
                final Matcher matcher = WorldUpgrader.REGEX.matcher(file.getName());
                if (matcher.matches()) {
                    final int i = Integer.parseInt(matcher.group(1)) << 5;
                    final int i2 = Integer.parseInt(matcher.group(2)) << 5;
                    final List<ChunkPos> list2 = (List<ChunkPos>)Lists.newArrayList();
                    try (final RegionFile regionFile = new RegionFile(regionStorageInfo, file.toPath(), path, true)) {
                        for (int i3 = 0; i3 < 32; ++i3) {
                            for (int i4 = 0; i4 < 32; ++i4) {
                                final ChunkPos chunkPos = new ChunkPos(i3 + i, i4 + i2);
                                if (regionFile.doesChunkExist(chunkPos)) {
                                    list2.add(chunkPos);
                                }
                            }
                        }
                        if (!list2.isEmpty()) {
                            list.add(new FileToUpgrade(regionFile, list2));
                        }
                    }
                    catch (final Throwable var18) {
                        WorldUpgrader.LOGGER.error("Failed to read chunks from region file {}", file.toPath(), var18);
                    }
                }
            }
            return list;
        }
        
        private boolean processOnePosition(final ResourceKey<Level> dimension, final SimpleRegionStorage regionStorage, final ChunkPos chunkPos) {
            boolean flag = false;
            try {
                flag = this.tryProcessOnePosition(regionStorage, chunkPos, dimension);
            }
            catch (final CompletionException | ReportedException var7) {
                final Throwable cause = var7.getCause();
                if (!(cause instanceof IOException)) {
                    throw var7;
                }
                WorldUpgrader.LOGGER.error("Error upgrading chunk {}", chunkPos, cause);
            }
            if (flag) {
                final WorldUpgrader this$0 = WorldUpgrader.this;
                ++this$0.converted;
            }
            else {
                final WorldUpgrader this$2 = WorldUpgrader.this;
                ++this$2.skipped;
            }
            return flag;
        }
        
        protected abstract boolean tryProcessOnePosition(final SimpleRegionStorage p0, final ChunkPos p1, final ResourceKey<Level> p2);
        
        private void onFileFinished(final RegionFile regionFile) {
            if (WorldUpgrader.this.recreateRegionFiles) {
                if (this.previousWriteFuture != null) {
                    this.previousWriteFuture.join();
                }
                final Path path = regionFile.getPath();
                final Path parent = path.getParent();
                final Path path2 = WorldUpgrader.resolveRecreateDirectory(parent).resolve(path.getFileName().toString());
                try {
                    if (path2.toFile().exists()) {
                        Files.delete(path);
                        Files.move(path2, path, new CopyOption[0]);
                    }
                    else {
                        WorldUpgrader.LOGGER.error("Failed to replace an old region file. New file {} does not exist.", path2);
                    }
                }
                catch (final IOException var6) {
                    WorldUpgrader.LOGGER.error("Failed to replace an old region file", var6);
                }
            }
        }
    }
    
    class ChunkUpgrader extends AbstractUpgrader
    {
        ChunkUpgrader() {
            super(DataFixTypes.CHUNK, "chunk", "region", WorldUpgrader.STATUS_UPGRADING_CHUNKS, WorldUpgrader.STATUS_FINISHED_CHUNKS);
        }
        
        @Override
        protected boolean tryProcessOnePosition(final SimpleRegionStorage regionStorage, final ChunkPos chunkPos, final ResourceKey<Level> dimension) {
            final CompoundTag compoundTag = regionStorage.read(chunkPos).join().orElse(null);
            if (compoundTag != null) {
                final int dataVersion = NbtUtils.getDataVersion(compoundTag);
                final ChunkGenerator chunkGenerator = WorldUpgrader.this.dimensions.getValueOrThrow(Registries.levelToLevelStem(dimension)).generator();
                final CompoundTag compoundTag2 = regionStorage.upgradeChunkTag(compoundTag, -1, ChunkMap.getChunkDataFixContextTag(Registries.levelToLevelStem(dimension), chunkGenerator.getTypeNameForDataFixer()), null);
                final ChunkPos chunkPos2 = new ChunkPos(compoundTag2.getIntOr("xPos", 0), compoundTag2.getIntOr("zPos", 0));
                if (!chunkPos2.equals(chunkPos)) {
                    WorldUpgrader.LOGGER.warn("Chunk {} has invalid position {}", chunkPos, chunkPos2);
                }
                boolean flag = dataVersion < SharedConstants.getCurrentVersion().dataVersion().version();
                if (WorldUpgrader.this.eraseCache) {
                    flag = (flag || compoundTag2.contains("Heightmaps"));
                    compoundTag2.remove("Heightmaps");
                    flag = (flag || compoundTag2.contains("isLightOn"));
                    compoundTag2.remove("isLightOn");
                    final ListTag listOrEmpty = compoundTag2.getListOrEmpty("sections");
                    for (int i = 0; i < listOrEmpty.size(); ++i) {
                        final Optional<CompoundTag> compound = listOrEmpty.getCompound(i);
                        if (!compound.isEmpty()) {
                            final CompoundTag compoundTag3 = compound.get();
                            flag = (flag || compoundTag3.contains("BlockLight"));
                            compoundTag3.remove("BlockLight");
                            flag = (flag || compoundTag3.contains("SkyLight"));
                            compoundTag3.remove("SkyLight");
                        }
                    }
                }
                if (flag || WorldUpgrader.this.recreateRegionFiles) {
                    if (super.previousWriteFuture != null) {
                        super.previousWriteFuture.join();
                    }
                    super.previousWriteFuture = regionStorage.write(chunkPos, compoundTag2);
                    return true;
                }
            }
            return false;
        }
        
        @Override
        protected SimpleRegionStorage createStorage(final RegionStorageInfo regionStorageInfo, final Path path) {
            final Supplier<LegacyTagFixer> legacyTagFixer = LegacyStructureDataHandler.getLegacyTagFixer(regionStorageInfo.dimension(), () -> WorldUpgrader.this.overworldDataStorage, WorldUpgrader.this.dataFixer);
            return WorldUpgrader.this.recreateRegionFiles ? new RecreatingSimpleRegionStorage(regionStorageInfo.withTypeSuffix("source"), path, regionStorageInfo.withTypeSuffix("target"), WorldUpgrader.resolveRecreateDirectory(path), WorldUpgrader.this.dataFixer, true, DataFixTypes.CHUNK, legacyTagFixer) : new SimpleRegionStorage(regionStorageInfo, path, WorldUpgrader.this.dataFixer, true, DataFixTypes.CHUNK, legacyTagFixer);
        }
    }
    
    record DimensionToUpgrade(ResourceKey<Level> dimensionKey, SimpleRegionStorage storage, ListIterator<FileToUpgrade> files) {}
    
    class EntityUpgrader extends SimpleRegionStorageUpgrader
    {
        EntityUpgrader(final WorldUpgrader this$0) {
            this$0.super(DataFixTypes.ENTITY_CHUNK, "entities", WorldUpgrader.STATUS_UPGRADING_ENTITIES, WorldUpgrader.STATUS_FINISHED_ENTITIES);
        }
        
        @Override
        protected CompoundTag upgradeTag(final SimpleRegionStorage regionStorage, final CompoundTag chunkTag) {
            return regionStorage.upgradeChunkTag(chunkTag, -1);
        }
    }
    
    record FileToUpgrade(RegionFile file, List<ChunkPos> chunksToUpgrade) {}
    
    class PoiUpgrader extends SimpleRegionStorageUpgrader
    {
        PoiUpgrader(final WorldUpgrader this$0) {
            this$0.super(DataFixTypes.POI_CHUNK, "poi", WorldUpgrader.STATUS_UPGRADING_POI, WorldUpgrader.STATUS_FINISHED_POI);
        }
        
        @Override
        protected CompoundTag upgradeTag(final SimpleRegionStorage regionStorage, final CompoundTag chunkTag) {
            return regionStorage.upgradeChunkTag(chunkTag, 1945);
        }
    }
    
    abstract class SimpleRegionStorageUpgrader extends AbstractUpgrader
    {
        SimpleRegionStorageUpgrader(final DataFixTypes dataFixType, final String type, final Component upgradingStatus, final Component finishedStatus) {
            super(dataFixType, type, type, upgradingStatus, finishedStatus);
        }
        
        @Override
        protected SimpleRegionStorage createStorage(final RegionStorageInfo regionStorageInfo, final Path path) {
            return WorldUpgrader.this.recreateRegionFiles ? new RecreatingSimpleRegionStorage(regionStorageInfo.withTypeSuffix("source"), path, regionStorageInfo.withTypeSuffix("target"), WorldUpgrader.resolveRecreateDirectory(path), WorldUpgrader.this.dataFixer, true, super.dataFixType, LegacyTagFixer.EMPTY) : new SimpleRegionStorage(regionStorageInfo, path, WorldUpgrader.this.dataFixer, true, super.dataFixType);
        }
        
        @Override
        protected boolean tryProcessOnePosition(final SimpleRegionStorage regionStorage, final ChunkPos chunkPos, final ResourceKey<Level> dimension) {
            final CompoundTag compoundTag = regionStorage.read(chunkPos).join().orElse(null);
            if (compoundTag != null) {
                final int dataVersion = NbtUtils.getDataVersion(compoundTag);
                final CompoundTag compoundTag2 = this.upgradeTag(regionStorage, compoundTag);
                final boolean flag = dataVersion < SharedConstants.getCurrentVersion().dataVersion().version();
                if (flag || WorldUpgrader.this.recreateRegionFiles) {
                    if (super.previousWriteFuture != null) {
                        super.previousWriteFuture.join();
                    }
                    super.previousWriteFuture = regionStorage.write(chunkPos, compoundTag2);
                    return true;
                }
            }
            return false;
        }
        
        protected abstract CompoundTag upgradeTag(final SimpleRegionStorage p0, final CompoundTag p1);
    }
}
