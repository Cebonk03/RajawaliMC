// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage;

import java.util.zip.ZipEntry;
import java.nio.file.Paths;
import java.util.zip.ZipOutputStream;
import java.io.BufferedOutputStream;
import java.nio.file.OpenOption;
import java.time.temporal.TemporalAccessor;
import java.util.function.Consumer;
import java.nio.file.FileVisitor;
import java.nio.file.FileVisitResult;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.SimpleFileVisitor;
import java.util.Optional;
import org.apache.commons.io.FileUtils;
import com.universeprojects.util.thread.Threads;
import java.io.OutputStream;
import it.unimi.dsi.fastutil.io.FastByteArrayOutputStream;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.level.Level;
import com.universeprojects.config.UniverseConfig;
import com.google.common.collect.Maps;
import java.util.Map;
import java.time.ZonedDateTime;
import net.minecraft.resources.ResourceKey;
import java.nio.file.InvalidPathException;
import java.nio.file.attribute.FileAttribute;
import net.minecraft.nbt.StreamTagVisitor;
import net.minecraft.nbt.visitors.SkipFields;
import net.minecraft.nbt.TagType;
import net.minecraft.nbt.visitors.FieldSelector;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import net.minecraft.resources.Identifier;
import java.util.Set;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.nbt.NbtFormatException;
import java.time.Instant;
import net.minecraft.world.level.validation.ForbiddenSymlinkInfo;
import net.minecraft.world.level.validation.ContentValidationException;
import ca.spottedleaf.dataconverter.minecraft.MCDataConverter;
import ca.spottedleaf.dataconverter.minecraft.util.Version;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import com.mojang.serialization.DynamicOps;
import net.minecraft.nbt.NbtOps;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.CrashReportCategory;
import java.util.Iterator;
import java.util.function.Predicate;
import net.minecraft.util.Util;
import net.minecraft.ReportedException;
import net.minecraft.CrashReport;
import com.mojang.logging.LogUtils;
import net.minecraft.util.MemoryReserve;
import net.minecraft.util.DirectoryLock;
import java.util.ArrayList;
import java.util.concurrent.CompletableFuture;
import java.util.List;
import java.util.stream.Stream;
import java.util.function.Function;
import net.minecraft.network.chat.Component;
import com.mojang.serialization.Lifecycle;
import net.minecraft.world.level.levelgen.WorldDimensions;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.levelgen.WorldGenSettings;
import net.minecraft.resources.RegistryOps;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.core.Registry;
import net.minecraft.server.WorldLoader;
import net.minecraft.server.packs.repository.PackRepository;
import com.mojang.serialization.DataResult;
import java.util.Objects;
import net.minecraft.world.level.WorldDataConfiguration;
import com.mojang.serialization.Dynamic;
import net.minecraft.util.datafix.DataFixers;
import java.io.BufferedReader;
import net.minecraft.world.level.validation.PathAllowList;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.io.IOException;
import java.io.UncheckedIOException;
import net.minecraft.util.FileUtil;
import net.minecraft.world.level.validation.DirectoryValidator;
import com.mojang.datafixers.DataFixer;
import java.nio.file.Path;
import java.nio.file.PathMatcher;
import org.slf4j.Logger;

public class LevelStorageSource
{
    static final Logger LOGGER;
    public static final String TAG_DATA = "Data";
    private static final PathMatcher NO_SYMLINKS_ALLOWED;
    public static final String ALLOWED_SYMLINKS_CONFIG_NAME = "allowed_symlinks.txt";
    private static final int DISK_SPACE_WARNING_THRESHOLD = 67108864;
    public final Path baseDir;
    private final Path backupDir;
    final DataFixer fixerUpper;
    private final DirectoryValidator worldDirValidator;
    
    public LevelStorageSource(final Path baseDir, final Path backupDir, final DirectoryValidator worldDirValidator, final DataFixer fixerUpper) {
        this.fixerUpper = fixerUpper;
        try {
            FileUtil.createDirectoriesSafe(baseDir);
        }
        catch (final IOException var6) {
            throw new UncheckedIOException(var6);
        }
        this.baseDir = baseDir;
        this.backupDir = backupDir;
        this.worldDirValidator = worldDirValidator;
    }
    
    public static DirectoryValidator parseValidator(final Path validator) {
        if (Files.exists(validator, new LinkOption[0])) {
            try {
                DirectoryValidator var2;
                try (final BufferedReader bufferedReader = Files.newBufferedReader(validator)) {
                    var2 = new DirectoryValidator(PathAllowList.readPlain(bufferedReader));
                }
                return var2;
            }
            catch (final Exception var3) {
                LevelStorageSource.LOGGER.error("Failed to parse {}, disallowing all symbolic links", "allowed_symlinks.txt", var3);
            }
        }
        return new DirectoryValidator(LevelStorageSource.NO_SYMLINKS_ALLOWED);
    }
    
    public static LevelStorageSource createDefault(final Path savesDir) {
        final DirectoryValidator directoryValidator = parseValidator(savesDir.resolve("allowed_symlinks.txt"));
        return new LevelStorageSource(savesDir, savesDir.resolve("../backups"), directoryValidator, DataFixers.getDataFixer());
    }
    
    public static WorldDataConfiguration readDataConfig(final Dynamic<?> dynamic) {
        final DataResult<Object> parse = WorldDataConfiguration.CODEC.parse(dynamic);
        final Logger logger = LevelStorageSource.LOGGER;
        Objects.requireNonNull(logger);
        return parse.resultOrPartial(logger::error).orElse(WorldDataConfiguration.DEFAULT);
    }
    
    public static WorldLoader.PackConfig getPackConfig(final Dynamic<?> dynamic, final PackRepository packRepository, final boolean safeMode) {
        return new WorldLoader.PackConfig(packRepository, readDataConfig(dynamic), safeMode, false);
    }
    
    public static LevelDataAndDimensions getLevelDataAndDimensions(final Dynamic<?> levelData, final WorldDataConfiguration dataConfiguration, final Registry<LevelStem> levelStemRegistry, final HolderLookup.Provider registries) {
        final Dynamic<?> dynamic = RegistryOps.injectRegistryContext(levelData, registries);
        final Dynamic<?> dynamic2 = dynamic.get("WorldGenSettings").orElseEmptyMap();
        final WorldGenSettings worldGenSettings = WorldGenSettings.CODEC.parse(dynamic2).getOrThrow();
        final LevelSettings levelSettings = LevelSettings.parse(dynamic, dataConfiguration);
        final WorldDimensions.Complete complete = worldGenSettings.dimensions().bake(levelStemRegistry);
        final Lifecycle lifecycle = complete.lifecycle().add(registries.allRegistriesLifecycle());
        final PrimaryLevelData primaryLevelData = PrimaryLevelData.parse(dynamic, levelSettings, complete.specialWorldProperty(), worldGenSettings.options(), lifecycle);
        primaryLevelData.pdc = dynamic.getElement("BukkitValues", null);
        return new LevelDataAndDimensions(primaryLevelData, complete);
    }
    
    public String getName() {
        return "Anvil";
    }
    
    public LevelCandidates findLevelCandidates() throws LevelStorageException {
        if (!Files.isDirectory(this.baseDir, new LinkOption[0])) {
            throw new LevelStorageException(Component.translatable("selectWorld.load_folder_access"));
        }
        try {
            LevelCandidates var3;
            try (final Stream<Path> stream = Files.list(this.baseDir)) {
                final List<LevelDirectory> list = stream.filter(path -> Files.isDirectory(path, new LinkOption[0])).map((Function<? super Path, ? extends LevelDirectory>)LevelDirectory::new).filter(levelDirectory -> Files.isRegularFile(levelDirectory.dataFile(), new LinkOption[0]) || Files.isRegularFile(levelDirectory.oldDataFile(), new LinkOption[0])).toList();
                var3 = new LevelCandidates(list);
            }
            return var3;
        }
        catch (final IOException var4) {
            throw new LevelStorageException(Component.translatable("selectWorld.load_folder_access"));
        }
    }
    
    public CompletableFuture<List<LevelSummary>> loadLevelSummaries(final LevelCandidates candidates) {
        final List<CompletableFuture<LevelSummary>> list = new ArrayList<CompletableFuture<LevelSummary>>(candidates.levels.size());
        for (LevelDirectory levelDirectory : candidates.levels) {
            list.add(CompletableFuture.supplyAsync(() -> {
                boolean isLocked;
                try {
                    isLocked = DirectoryLock.isLocked(levelDirectory.path());
                }
                catch (final Exception var13) {
                    LevelStorageSource.LOGGER.warn("Failed to read {} lock", levelDirectory.path(), var13);
                    return null;
                }
                try {
                    return this.readLevelSummary(levelDirectory, isLocked);
                }
                catch (final OutOfMemoryError var14) {
                    MemoryReserve.release();
                    final String string = "Ran out of memory trying to read summary of world folder \"" + levelDirectory.directoryName();
                    LevelStorageSource.LOGGER.error(LogUtils.FATAL_MARKER, string);
                    final OutOfMemoryError outOfMemoryError1 = new OutOfMemoryError("Ran out of memory reading level data");
                    outOfMemoryError1.initCause(var14);
                    final CrashReport crashReport = CrashReport.forThrowable(outOfMemoryError1, string);
                    final CrashReportCategory crashReportCategory = crashReport.addCategory("World details");
                    crashReportCategory.setDetail("Folder Name", levelDirectory.directoryName());
                    try {
                        final long size = Files.size(levelDirectory.dataFile());
                        crashReportCategory.setDetail("level.dat size", size);
                    }
                    catch (final IOException var15) {
                        crashReportCategory.setDetailError("level.dat size", var15);
                    }
                    throw new ReportedException(crashReport);
                }
            }, Util.backgroundExecutor().forName("loadLevelSummaries")));
        }
        return Util.sequenceFailFastAndCancel((List<? extends CompletableFuture<?>>)list).thenApply(list1 -> list1.stream().filter(Objects::nonNull).sorted().toList());
    }
    
    private int getStorageVersion() {
        return 19133;
    }
    
    static CompoundTag readLevelDataTagRaw(final Path levelPath) throws IOException {
        return NbtIo.readCompressed(levelPath, NbtAccounter.uncompressedQuota());
    }
    
    static Dynamic<?> readLevelDataTagFixed(final Path levelPath, final DataFixer dataFixer) throws IOException {
        final CompoundTag levelDataTagRaw = readLevelDataTagRaw(levelPath);
        final CompoundTag compoundOrEmpty = levelDataTagRaw.getCompoundOrEmpty("Data");
        final int dataVersion = NbtUtils.getDataVersion(compoundOrEmpty);
        Dynamic<?> dynamic = DataFixTypes.LEVEL.updateToCurrentVersion(dataFixer, (Dynamic<?>)new Dynamic<Object>(NbtOps.INSTANCE, compoundOrEmpty), dataVersion);
        dynamic = dynamic.update("Player", dynamic1 -> new Dynamic(dynamic1.getOps(), MCDataConverter.convertTag(MCTypeRegistry.PLAYER, dynamic1.getValue(), dataVersion, Version.getCurrentVersion())));
        return dynamic.update("WorldGenSettings", dynamic1 -> DataFixTypes.WORLD_GEN_SETTINGS.updateToCurrentVersion(dataFixer, (Dynamic<Object>)dynamic1, dataVersion));
    }
    
    private LevelSummary readLevelSummary(final LevelDirectory levelDirectory, final boolean locked) {
        final Path path = levelDirectory.dataFile();
        if (Files.exists(path, new LinkOption[0])) {
            try {
                if (Files.isSymbolicLink(path)) {
                    final List<ForbiddenSymlinkInfo> list = this.worldDirValidator.validateSymlink(path);
                    if (!list.isEmpty()) {
                        LevelStorageSource.LOGGER.warn("{}", ContentValidationException.getMessage(path, list));
                        return new LevelSummary.SymlinkLevelSummary(levelDirectory.directoryName(), levelDirectory.iconFile());
                    }
                }
                final Tag lightweightData = readLightweightData(path);
                if (lightweightData instanceof final CompoundTag compoundTag) {
                    final CompoundTag compoundOrEmpty = compoundTag.getCompoundOrEmpty("Data");
                    final int dataVersion = NbtUtils.getDataVersion(compoundOrEmpty);
                    final Dynamic<?> dynamic = DataFixTypes.LEVEL_SUMMARY.updateToCurrentVersion(this.fixerUpper, (Dynamic<?>)new Dynamic<Object>(NbtOps.INSTANCE, compoundOrEmpty), dataVersion);
                    return this.makeLevelSummary(dynamic, levelDirectory, locked);
                }
                LevelStorageSource.LOGGER.warn("Invalid root tag in {}", path);
            }
            catch (final Exception var9) {
                LevelStorageSource.LOGGER.error("Exception reading {}", path, var9);
            }
        }
        return new LevelSummary.CorruptedLevelSummary(levelDirectory.directoryName(), levelDirectory.iconFile(), getFileModificationTime(levelDirectory));
    }
    
    private static long getFileModificationTime(final LevelDirectory levelDirectory) {
        Instant fileModificationTime = getFileModificationTime(levelDirectory.dataFile());
        if (fileModificationTime == null) {
            fileModificationTime = getFileModificationTime(levelDirectory.oldDataFile());
        }
        return (fileModificationTime == null) ? -1L : fileModificationTime.toEpochMilli();
    }
    
    static Instant getFileModificationTime(final Path dataFilePath) {
        try {
            return Files.getLastModifiedTime(dataFilePath, new LinkOption[0]).toInstant();
        }
        catch (final IOException var2) {
            return null;
        }
    }
    
    LevelSummary makeLevelSummary(final Dynamic<?> dynamic, final LevelDirectory levelDirectory, final boolean locked) {
        final LevelVersion levelVersion = LevelVersion.parse(dynamic);
        final int levelDataVersion = levelVersion.levelDataVersion();
        if (levelDataVersion != 19132 && levelDataVersion != 19133) {
            throw new NbtFormatException("Unknown data version: " + Integer.toHexString(levelDataVersion));
        }
        final boolean flag = levelDataVersion != this.getStorageVersion();
        final Path path = levelDirectory.iconFile();
        final WorldDataConfiguration dataConfig = readDataConfig(dynamic);
        final LevelSettings levelSettings = LevelSettings.parse(dynamic, dataConfig);
        final FeatureFlagSet featureFlagSet = parseFeatureFlagsFromSummary(dynamic);
        final boolean isExperimental = FeatureFlags.isExperimental(featureFlagSet);
        return new LevelSummary(levelSettings, levelVersion, levelDirectory.directoryName(), flag, locked, isExperimental, path);
    }
    
    private static FeatureFlagSet parseFeatureFlagsFromSummary(final Dynamic<?> dataDynamic) {
        final Set<Identifier> set = dataDynamic.get("enabled_features").asStream().flatMap(dynamic -> dynamic.asString().result().map(Identifier::tryParse).stream()).collect((Collector<? super Object, ?, Set<Identifier>>)Collectors.toSet());
        return FeatureFlags.REGISTRY.fromNames(set, identifier -> {});
    }
    
    private static Tag readLightweightData(final Path file) throws IOException {
        final SkipFields skipFields = new SkipFields(new FieldSelector[] { new FieldSelector("Data", CompoundTag.TYPE, "Player"), new FieldSelector("Data", CompoundTag.TYPE, "WorldGenSettings") });
        NbtIo.parseCompressed(file, skipFields, NbtAccounter.uncompressedQuota());
        return skipFields.getResult();
    }
    
    public boolean isNewLevelIdAcceptable(final String saveName) {
        try {
            final Path levelPath = this.getLevelPath(saveName);
            Files.createDirectory(levelPath, (FileAttribute<?>[])new FileAttribute[0]);
            Files.deleteIfExists(levelPath);
            return true;
        }
        catch (final IOException var3) {
            return false;
        }
    }
    
    public boolean levelExists(final String saveName) {
        try {
            return Files.isDirectory(this.getLevelPath(saveName), new LinkOption[0]);
        }
        catch (final InvalidPathException var3) {
            return false;
        }
    }
    
    public Path getLevelPath(final String saveName) {
        return this.baseDir.resolve(saveName);
    }
    
    public Path getBaseDir() {
        return this.baseDir;
    }
    
    public Path getBackupPath() {
        return this.backupDir;
    }
    
    public LevelStorageAccess validateAndCreateAccess(final String saveName, final ResourceKey<LevelStem> dimensionType) throws IOException, ContentValidationException {
        final Path levelPath = this.getLevelPath(saveName);
        final List<ForbiddenSymlinkInfo> list = Boolean.getBoolean("paper.disableWorldSymlinkValidation") ? List.of() : this.worldDirValidator.validateDirectory(levelPath, true);
        if (!list.isEmpty()) {
            throw new ContentValidationException(levelPath, list);
        }
        return new LevelStorageAccess(saveName, levelPath, dimensionType);
    }
    
    public LevelStorageAccess createAccess(final String saveName, final ResourceKey<LevelStem> dimensionType) throws IOException {
        final Path levelPath = this.getLevelPath(saveName);
        return new LevelStorageAccess(saveName, levelPath, dimensionType);
    }
    
    public DirectoryValidator getWorldDirValidator() {
        return this.worldDirValidator;
    }
    
    public static Path getStorageFolder(final Path path, final ResourceKey<LevelStem> dimensionType) {
        if (dimensionType == LevelStem.OVERWORLD) {
            return path;
        }
        if (dimensionType == LevelStem.NETHER) {
            return path.resolve("DIM-1");
        }
        if (dimensionType == LevelStem.END) {
            return path.resolve("DIM1");
        }
        return path.resolve("dimensions").resolve(dimensionType.identifier().getNamespace()).resolve(dimensionType.identifier().getPath());
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        NO_SYMLINKS_ALLOWED = (path -> false);
    }
    
    record LevelCandidates(List<LevelDirectory> levels) implements Iterable<LevelDirectory> {
        public boolean isEmpty() {
            return this.levels.isEmpty();
        }
        
        @Override
        public Iterator<LevelDirectory> iterator() {
            return this.levels.iterator();
        }
    }
    
    record LevelDirectory(Path path) {
        public String directoryName() {
            return this.path.getFileName().toString();
        }
        
        public Path dataFile() {
            return this.resourcePath(LevelResource.LEVEL_DATA_FILE);
        }
        
        public Path oldDataFile() {
            return this.resourcePath(LevelResource.OLD_LEVEL_DATA_FILE);
        }
        
        public Path corruptedDataFile(final ZonedDateTime dateTime) {
            return this.path.resolve(LevelResource.LEVEL_DATA_FILE.getId() + "_corrupted_" + dateTime.format(FileNameDateFormatter.FORMATTER));
        }
        
        public Path rawDataFile(final ZonedDateTime dateTime) {
            return this.path.resolve(LevelResource.LEVEL_DATA_FILE.getId() + "_raw_" + dateTime.format(FileNameDateFormatter.FORMATTER));
        }
        
        public Path iconFile() {
            return this.resourcePath(LevelResource.ICON_FILE);
        }
        
        public Path lockFile() {
            return this.resourcePath(LevelResource.LOCK_FILE);
        }
        
        public Path resourcePath(final LevelResource resource) {
            return this.path.resolve(resource.getId());
        }
    }
    
    public class LevelStorageAccess implements AutoCloseable
    {
        final DirectoryLock lock;
        public final LevelDirectory levelDirectory;
        private final String levelId;
        private final Map<LevelResource, Path> resources;
        public final ResourceKey<LevelStem> dimensionType;
        
        LevelStorageAccess(final String levelId, final Path levelDir, final ResourceKey<LevelStem> dimensionType) throws IOException {
            this.resources = (Map<LevelResource, Path>)Maps.newHashMap();
            this.dimensionType = dimensionType;
            this.levelId = levelId;
            this.levelDirectory = new LevelDirectory(levelDir);
            this.lock = (UniverseConfig.disableSessionLockFile ? DirectoryLock.DummyDirectoryLock.create(levelDir) : DirectoryLock.create(levelDir));
        }
        
        public long estimateDiskSpace() {
            try {
                return Files.getFileStore(this.levelDirectory.path).getUsableSpace();
            }
            catch (final Exception var2) {
                return Long.MAX_VALUE;
            }
        }
        
        public boolean checkForLowDiskSpace() {
            return this.estimateDiskSpace() < 67108864L;
        }
        
        public void safeClose() {
            try {
                this.close();
            }
            catch (final IOException var2) {
                LevelStorageSource.LOGGER.warn("Failed to unlock access to level {}", this.getLevelId(), var2);
            }
        }
        
        public LevelStorageSource parent() {
            return LevelStorageSource.this;
        }
        
        public LevelDirectory getLevelDirectory() {
            return this.levelDirectory;
        }
        
        public String getLevelId() {
            return this.levelId;
        }
        
        public Path getLevelPath(final LevelResource folderName) {
            final Map<LevelResource, Path> resources = this.resources;
            final LevelDirectory levelDirectory = this.levelDirectory;
            Objects.requireNonNull(levelDirectory);
            return resources.computeIfAbsent(folderName, levelDirectory::resourcePath);
        }
        
        public Path getDimensionPath(final ResourceKey<Level> dimensionPath) {
            return LevelStorageSource.getStorageFolder(this.levelDirectory.path(), this.dimensionType);
        }
        
        private void checkLock() {
            if (!this.lock.isValid()) {
                throw new IllegalStateException("Lock is no longer valid");
            }
        }
        
        public PlayerDataStorage createPlayerStorage() {
            this.checkLock();
            return new PlayerDataStorage(this, LevelStorageSource.this.fixerUpper);
        }
        
        public LevelSummary getSummary(final Dynamic<?> dynamic) {
            this.checkLock();
            return LevelStorageSource.this.makeLevelSummary(dynamic, this.levelDirectory, false);
        }
        
        public Dynamic<?> getDataTag() throws IOException {
            return this.getDataTag(false);
        }
        
        public Dynamic<?> getDataTagFallback() throws IOException {
            return this.getDataTag(true);
        }
        
        private Dynamic<?> getDataTag(final boolean useFallback) throws IOException {
            this.checkLock();
            return LevelStorageSource.readLevelDataTagFixed(useFallback ? this.levelDirectory.oldDataFile() : this.levelDirectory.dataFile(), LevelStorageSource.this.fixerUpper);
        }
        
        public void saveDataTag(final RegistryAccess registries, final WorldData serverConfiguration) {
            this.saveDataTag(registries, serverConfiguration, null);
        }
        
        public void saveDataTag(final RegistryAccess registries, final WorldData serverConfiguration, final CompoundTag singlePlayerTag) {
            if (UniverseConfig.disableWorldDataSaving) {
                return;
            }
            final CompoundTag compoundTag = serverConfiguration.createTag(registries, singlePlayerTag);
            final CompoundTag compoundTag2 = new CompoundTag();
            compoundTag2.put("Data", compoundTag);
            this.saveLevelData(compoundTag2);
        }
        
        private void saveLevelData(final CompoundTag tag) {
            if (UniverseConfig.disableWorldDataSaving) {
                return;
            }
            final Path path = this.levelDirectory.path();
            final FastByteArrayOutputStream nbtBytes = new FastByteArrayOutputStream(65536);
            try {
                NbtIo.writeCompressed(tag, nbtBytes);
            }
            catch (final Exception var6) {
                LevelStorageSource.LOGGER.error("Failed to encode level {}", path, var6);
            }
            Threads.submit(Threads.IO_EXECUTOR, () -> {
                try {
                    final Path path2 = Files.createTempFile(path, "level", ".dat", (FileAttribute<?>[])new FileAttribute[0]);
                    FileUtils.writeByteArrayToFile(path2.toFile(), nbtBytes.array, 0, nbtBytes.length, false);
                    final Path path3 = this.levelDirectory.oldDataFile();
                    final Path path4 = this.levelDirectory.dataFile();
                    Util.safeReplaceFile(path4, path2, path3);
                }
                catch (final Exception var7) {
                    LevelStorageSource.LOGGER.error("Failed to save level {}", path, var7);
                }
            }, UniverseConfig.enableAsynchronousDataSaving);
        }
        
        public Optional<Path> getIconFile() {
            return this.lock.isValid() ? Optional.of(this.levelDirectory.iconFile()) : Optional.empty();
        }
        
        public void deleteLevel() throws IOException {
            this.checkLock();
            final Path path = this.levelDirectory.lockFile();
            LevelStorageSource.LOGGER.info("Deleting level {}", this.levelId);
            int i = 1;
            while (i <= 5) {
                LevelStorageSource.LOGGER.info("Attempt {}...", (Object)i);
                try {
                    Files.walkFileTree(this.levelDirectory.path(), new SimpleFileVisitor<Path>() {
                        @Override
                        public FileVisitResult visitFile(final Path file, final BasicFileAttributes attributes) throws IOException {
                            if (!file.equals(path)) {
                                LevelStorageSource.LOGGER.debug("Deleting {}", file);
                                Files.delete(file);
                            }
                            return FileVisitResult.CONTINUE;
                        }
                        
                        @Override
                        public FileVisitResult postVisitDirectory(final Path dir, final IOException exception) throws IOException {
                            if (exception != null) {
                                throw exception;
                            }
                            if (dir.equals(LevelStorageAccess.this.levelDirectory.path())) {
                                LevelStorageAccess.this.lock.close();
                                Files.deleteIfExists(path);
                            }
                            Files.delete(dir);
                            return FileVisitResult.CONTINUE;
                        }
                    });
                }
                catch (final IOException var6) {
                    if (i >= 5) {
                        throw var6;
                    }
                    LevelStorageSource.LOGGER.warn("Failed to delete {}", this.levelDirectory.path(), var6);
                    try {
                        Thread.sleep(500L);
                    }
                    catch (final InterruptedException ex) {}
                    ++i;
                    continue;
                }
                break;
            }
        }
        
        public void renameLevel(final String saveName) throws IOException {
            this.modifyLevelDataWithoutDatafix(compoundTag -> compoundTag.putString("LevelName", saveName.trim()));
        }
        
        public void renameAndDropPlayer(final String saveName) throws IOException {
            this.modifyLevelDataWithoutDatafix(compoundTag -> {
                compoundTag.putString("LevelName", saveName.trim());
                compoundTag.remove("Player");
            });
        }
        
        private void modifyLevelDataWithoutDatafix(final Consumer<CompoundTag> modifier) throws IOException {
            this.checkLock();
            final CompoundTag levelDataTagRaw = LevelStorageSource.readLevelDataTagRaw(this.levelDirectory.dataFile());
            modifier.accept(levelDataTagRaw.getCompoundOrEmpty("Data"));
            this.saveLevelData(levelDataTagRaw);
        }
        
        public long makeWorldBackup() throws IOException {
            this.checkLock();
            final String string = FileNameDateFormatter.FORMATTER.format(ZonedDateTime.now()) + "_" + this.levelId;
            final Path backupPath = LevelStorageSource.this.getBackupPath();
            try {
                FileUtil.createDirectoriesSafe(backupPath);
            }
            catch (final IOException var9) {
                throw new RuntimeException(var9);
            }
            final Path path = backupPath.resolve(FileUtil.findAvailableName(backupPath, string, ".zip"));
            try (final ZipOutputStream zipOutputStream = new ZipOutputStream(new BufferedOutputStream(Files.newOutputStream(path, new OpenOption[0])))) {
                final Path path2 = Paths.get(this.levelId, new String[0]);
                Files.walkFileTree(this.levelDirectory.path(), new SimpleFileVisitor<Path>() {
                    @Override
                    public FileVisitResult visitFile(final Path file, final BasicFileAttributes attributes) throws IOException {
                        if (file.endsWith("session.lock")) {
                            return FileVisitResult.CONTINUE;
                        }
                        final String string1 = path2.resolve(LevelStorageAccess.this.levelDirectory.path().relativize(file)).toString().replace('\\', '/');
                        final ZipEntry zipEntry = new ZipEntry(string1);
                        zipOutputStream.putNextEntry(zipEntry);
                        com.google.common.io.Files.asByteSource(file.toFile()).copyTo(zipOutputStream);
                        zipOutputStream.closeEntry();
                        return FileVisitResult.CONTINUE;
                    }
                });
            }
            return Files.size(path);
        }
        
        public boolean hasWorldData() {
            return Files.exists(this.levelDirectory.dataFile(), new LinkOption[0]) || Files.exists(this.levelDirectory.oldDataFile(), new LinkOption[0]);
        }
        
        @Override
        public void close() throws IOException {
            this.lock.close();
        }
        
        public boolean restoreLevelDataFromOld() {
            return Util.safeReplaceOrMoveFile(this.levelDirectory.dataFile(), this.levelDirectory.oldDataFile(), this.levelDirectory.corruptedDataFile(ZonedDateTime.now()), true);
        }
        
        public Instant getFileModificationTime(final boolean useFallback) {
            return LevelStorageSource.getFileModificationTime(useFallback ? this.levelDirectory.oldDataFile() : this.levelDirectory.dataFile());
        }
    }
}
