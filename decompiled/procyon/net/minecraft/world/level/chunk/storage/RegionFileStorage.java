// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.chunk.storage;

import it.unimi.dsi.fastutil.objects.ObjectIterator;
import net.minecraft.util.ExceptionCollector;
import net.minecraft.SharedConstants;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.StreamTagVisitor;
import net.minecraft.nbt.IntTag;
import net.minecraft.server.MinecraftServer;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import java.util.Collection;
import org.apache.logging.log4j.LogManager;
import org.jetbrains.annotations.Contract;
import com.mojang.logging.LogUtils;
import java.io.DataInput;
import ca.spottedleaf.moonrise.patches.chunk_system.util.stream.ExternalChunkStreamMarker;
import java.io.DataInputStream;
import java.io.DataOutput;
import net.minecraft.nbt.NbtIo;
import java.io.DataOutputStream;
import ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO;
import net.minecraft.nbt.CompoundTag;
import java.io.IOException;
import net.minecraft.util.FileUtil;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import io.papermc.paper.configuration.GlobalConfiguration;
import net.minecraft.world.level.ChunkPos;
import it.unimi.dsi.fastutil.longs.LongLinkedOpenHashSet;
import java.nio.file.Path;
import it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap;
import org.slf4j.Logger;
import ca.spottedleaf.moonrise.patches.chunk_system.io.ChunkSystemRegionFileStorage;

public class RegionFileStorage implements AutoCloseable, ChunkSystemRegionFileStorage
{
    private static final Logger LOGGER;
    public static final String ANVIL_EXTENSION = ".mca";
    private static final int MAX_CACHE_SIZE = 256;
    public final Long2ObjectLinkedOpenHashMap<RegionFile> regionCache;
    private final RegionStorageInfo info;
    public final Path folder;
    private final boolean sync;
    private final boolean isChunkData;
    private static final int REGION_SHIFT = 5;
    private static final int MAX_NON_EXISTING_CACHE = 4096;
    private final LongLinkedOpenHashSet nonExistingRegionFiles;
    
    public static boolean isChunkDataFolder(final Path path) {
        return path.toFile().getName().equalsIgnoreCase("region");
    }
    
    public static ChunkPos getRegionFileCoordinates(final Path file) {
        final String fileName = file.getFileName().toString();
        if (!fileName.startsWith("r.") || !fileName.endsWith(".mca")) {
            return null;
        }
        final String[] split = fileName.split("\\.");
        if (split.length != 4) {
            return null;
        }
        try {
            final int x = Integer.parseInt(split[1]);
            final int z = Integer.parseInt(split[2]);
            return new ChunkPos(x << 5, z << 5);
        }
        catch (final NumberFormatException ex) {
            return null;
        }
    }
    
    private static String getRegionFileName(final int chunkX, final int chunkZ) {
        return "r." + (chunkX >> 5) + "." + (chunkZ >> 5) + ".mca";
    }
    
    public boolean doesRegionFilePossiblyExist(final long position) {
        synchronized (this.nonExistingRegionFiles) {
            if (this.nonExistingRegionFiles.contains(position)) {
                this.nonExistingRegionFiles.addAndMoveToFirst(position);
                return false;
            }
            return true;
        }
    }
    
    public void createRegionFile(final long position) {
        synchronized (this.nonExistingRegionFiles) {
            this.nonExistingRegionFiles.remove(position);
        }
    }
    
    public void markNonExisting(final long position) {
        synchronized (this.nonExistingRegionFiles) {
            if (this.nonExistingRegionFiles.addAndMoveToFirst(position)) {
                while (this.nonExistingRegionFiles.size() >= 4096) {
                    this.nonExistingRegionFiles.removeLastLong();
                }
            }
        }
    }
    
    @Override
    public final boolean moonrise$doesRegionFileNotExistNoIO(final int chunkX, final int chunkZ) {
        return !this.doesRegionFilePossiblyExist(ChunkPos.asLong(chunkX >> 5, chunkZ >> 5));
    }
    
    @Override
    public final synchronized RegionFile moonrise$getRegionFileIfLoaded(final int chunkX, final int chunkZ) {
        return this.regionCache.getAndMoveToFirst(ChunkPos.asLong(chunkX >> 5, chunkZ >> 5));
    }
    
    @Override
    public final synchronized RegionFile moonrise$getRegionFileIfExists(final int chunkX, final int chunkZ) throws IOException {
        final long key = ChunkPos.asLong(chunkX >> 5, chunkZ >> 5);
        RegionFile ret = this.regionCache.getAndMoveToFirst(key);
        if (ret != null) {
            return ret;
        }
        if (!this.doesRegionFilePossiblyExist(key)) {
            return null;
        }
        if (this.regionCache.size() >= GlobalConfiguration.get().misc.regionFileCacheSize) {
            this.regionCache.removeLast().close();
        }
        final Path regionPath = this.folder.resolve(getRegionFileName(chunkX, chunkZ));
        if (!Files.exists(regionPath, new LinkOption[0])) {
            this.markNonExisting(key);
            return null;
        }
        this.createRegionFile(key);
        FileUtil.createDirectoriesSafe(this.folder);
        ret = new RegionFile(this.info, regionPath, this.folder, this.sync);
        this.regionCache.putAndMoveToFirst(key, ret);
        return ret;
    }
    
    @Override
    public final MoonriseRegionFileIO.RegionDataController.WriteData moonrise$startWrite(final int chunkX, final int chunkZ, final CompoundTag compound) throws IOException {
        if (compound == null) {
            return new MoonriseRegionFileIO.RegionDataController.WriteData(compound, MoonriseRegionFileIO.RegionDataController.WriteData.WriteResult.DELETE, null, null);
        }
        final ChunkPos pos = new ChunkPos(chunkX, chunkZ);
        final RegionFile regionFile = this.getRegionFile(pos);
        final MoonriseRegionFileIO.RegionDataController.WriteData writeData = regionFile.moonrise$startWrite(compound, pos);
        try {
            try {
                NbtIo.write(compound, writeData.output());
            }
            finally {
                writeData.output().close();
            }
        }
        catch (final RegionFileSizeException ex) {
            final int maxSize = 500;
            RegionFileStorage.LOGGER.error("Chunk at (" + chunkX + "," + chunkZ + ") in regionfile '" + regionFile.getPath().toString() + "' exceeds max size of 500MiB, it has been deleted from disk.");
            return new MoonriseRegionFileIO.RegionDataController.WriteData(compound, MoonriseRegionFileIO.RegionDataController.WriteData.WriteResult.DELETE, null, null);
        }
        return writeData;
    }
    
    @Override
    public final void moonrise$finishWrite(final int chunkX, final int chunkZ, final MoonriseRegionFileIO.RegionDataController.WriteData writeData) throws IOException {
        final ChunkPos pos = new ChunkPos(chunkX, chunkZ);
        if (writeData.result() == MoonriseRegionFileIO.RegionDataController.WriteData.WriteResult.DELETE) {
            final RegionFile regionFile = this.moonrise$getRegionFileIfExists(chunkX, chunkZ);
            if (regionFile != null) {
                regionFile.clear(pos);
            }
            return;
        }
        writeData.write().run(this.getRegionFile(pos));
    }
    
    @Override
    public final MoonriseRegionFileIO.RegionDataController.ReadData moonrise$readData(final int chunkX, final int chunkZ) throws IOException {
        final RegionFile regionFile = this.moonrise$getRegionFileIfExists(chunkX, chunkZ);
        final DataInputStream input = (regionFile == null) ? null : regionFile.getChunkDataInputStream(new ChunkPos(chunkX, chunkZ));
        if (input == null) {
            return new MoonriseRegionFileIO.RegionDataController.ReadData(MoonriseRegionFileIO.RegionDataController.ReadData.ReadResult.NO_DATA, null, null, (regionFile == null) ? 0 : regionFile.getRecalculateCount());
        }
        final MoonriseRegionFileIO.RegionDataController.ReadData ret = new MoonriseRegionFileIO.RegionDataController.ReadData(MoonriseRegionFileIO.RegionDataController.ReadData.ReadResult.HAS_DATA, input, null, regionFile.getRecalculateCount());
        if (!(input instanceof ExternalChunkStreamMarker)) {
            return ret;
        }
        final CompoundTag syncRead = this.moonrise$finishRead(chunkX, chunkZ, ret);
        if (syncRead == null) {
            return this.moonrise$readData(chunkX, chunkZ);
        }
        return new MoonriseRegionFileIO.RegionDataController.ReadData(MoonriseRegionFileIO.RegionDataController.ReadData.ReadResult.SYNC_READ, null, syncRead, regionFile.getRecalculateCount());
    }
    
    @Override
    public final CompoundTag moonrise$finishRead(final int chunkX, final int chunkZ, final MoonriseRegionFileIO.RegionDataController.ReadData readData) throws IOException {
        try {
            final CompoundTag ret = NbtIo.read(readData.input());
            if (!this.isChunkData) {
                return ret;
            }
            final ChunkPos pos = new ChunkPos(chunkX, chunkZ);
            final ChunkPos headerChunkPos = SerializableChunkData.getChunkCoordinate(ret);
            final RegionFile regionFile = this.getRegionFile(pos);
            if (regionFile.getRecalculateCount() != readData.recalculateCount()) {
                return null;
            }
            if (headerChunkPos.equals(pos)) {
                return ret;
            }
            RegionFileStorage.LOGGER.error("Attempting to read chunk data at " + String.valueOf(pos) + " but got chunk data for " + String.valueOf(headerChunkPos) + " instead! Attempting regionfile recalculation " + String.valueOf(regionFile.getPath().toAbsolutePath()));
            if (regionFile.recalculateHeader()) {
                return null;
            }
            RegionFileStorage.LOGGER.error(LogUtils.FATAL_MARKER, "Can't recalculate regionfile header?");
            return ret;
        }
        finally {
            readData.input().close();
        }
    }
    
    public RegionFile getRegionFile(final ChunkPos chunkcoordintpair) throws IOException {
        return this.getRegionFile(chunkcoordintpair, false);
    }
    
    protected RegionFileStorage(final RegionStorageInfo info, final Path folder, final boolean sync) {
        this.regionCache = new Long2ObjectLinkedOpenHashMap<RegionFile>();
        this.nonExistingRegionFiles = new LongLinkedOpenHashSet();
        this.folder = folder;
        this.sync = sync;
        this.info = info;
        this.isChunkData = isChunkDataFolder(this.folder);
    }
    
    @Contract("_, false -> !null")
    private RegionFile getRegionFile(final ChunkPos chunkPos, final boolean existingOnly) throws IOException {
        if (existingOnly) {
            return this.moonrise$getRegionFileIfExists(chunkPos.x, chunkPos.z);
        }
        synchronized (this) {
            final long key = ChunkPos.asLong(chunkPos.x >> 5, chunkPos.z >> 5);
            RegionFile ret = this.regionCache.getAndMoveToFirst(key);
            if (ret != null) {
                return ret;
            }
            if (this.regionCache.size() >= GlobalConfiguration.get().misc.regionFileCacheSize) {
                this.regionCache.removeLast().close();
            }
            final Path regionPath = this.folder.resolve(getRegionFileName(chunkPos.x, chunkPos.z));
            this.createRegionFile(key);
            FileUtil.createDirectoriesSafe(this.folder);
            ret = new RegionFile(this.info, regionPath, this.folder, this.sync);
            this.regionCache.putAndMoveToFirst(key, ret);
            return ret;
        }
    }
    
    private static void printOversizedLog(final String msg, final Path file, final int x, final int z) {
        LogManager.getLogger().fatal(msg + " (" + file.toString().replaceAll(".+[\\\\/]", "") + " - " + x + "," + z + ") Go clean it up to remove this message. /minecraft:tp " + (x << 4) + " 128 " + (z << 4) + " - DO NOT REPORT THIS TO PAPER - You may ask for help on Discord, but do not file an issue. These error messages can not be removed.");
    }
    
    private static CompoundTag readOversizedChunk(final RegionFile regionfile, final ChunkPos chunkCoordinate) throws IOException {
        synchronized (regionfile) {
            try (final DataInputStream datainputstream = regionfile.getChunkDataInputStream(chunkCoordinate)) {
                final CompoundTag oversizedData = regionfile.getOversizedData(chunkCoordinate.x, chunkCoordinate.z);
                final CompoundTag chunk = NbtIo.read(datainputstream);
                if (oversizedData == null) {
                    final CompoundTag compoundTag = chunk;
                    if (datainputstream != null) {
                        datainputstream.close();
                    }
                    return compoundTag;
                }
                final CompoundTag oversizedLevel = oversizedData.getCompoundOrEmpty("Level");
                mergeChunkList(chunk.getCompoundOrEmpty("Level"), oversizedLevel, "Entities", "Entities");
                mergeChunkList(chunk.getCompoundOrEmpty("Level"), oversizedLevel, "TileEntities", "TileEntities");
                return chunk;
            }
            catch (final Throwable throwable) {
                throwable.printStackTrace();
                throw throwable;
            }
        }
    }
    
    private static void mergeChunkList(final CompoundTag level, final CompoundTag oversizedLevel, final String key, final String oversizedKey) {
        final ListTag levelList = level.getListOrEmpty(key);
        final ListTag oversizedList = oversizedLevel.getListOrEmpty(oversizedKey);
        if (!oversizedList.isEmpty()) {
            levelList.addAll(oversizedList);
            level.put(key, levelList);
        }
    }
    
    public CompoundTag read(final ChunkPos chunkPos) throws IOException {
        final RegionFile regionFile = this.getRegionFile(chunkPos, true);
        if (regionFile == null) {
            return null;
        }
        if (regionFile.isOversized(chunkPos.x, chunkPos.z)) {
            printOversizedLog("Loading Oversized Chunk!", regionFile.getPath(), chunkPos.x, chunkPos.z);
            return readOversizedChunk(regionFile, chunkPos);
        }
        final DataInputStream chunkDataInputStream = regionFile.getChunkDataInputStream(chunkPos);
        CompoundTag var4;
        try {
            if (chunkDataInputStream == null) {
                final CompoundTag compoundTag = null;
                if (chunkDataInputStream != null) {
                    chunkDataInputStream.close();
                }
                return compoundTag;
            }
            var4 = NbtIo.read(chunkDataInputStream);
            if (this.isChunkData) {
                final ChunkPos headerChunkPos = SerializableChunkData.getChunkCoordinate(var4);
                if (!headerChunkPos.equals(chunkPos)) {
                    if (UniverseConfig.recalculateChunksOutOfBounds) {
                        final ChunkPos ourLowerLeftPosition = getRegionFileCoordinates(regionFile.path);
                        if (ourLowerLeftPosition == null) {
                            MinecraftServer.LOGGER.error("Failed to recalculate chunk positions for " + String.valueOf(regionFile.path.toAbsolutePath()));
                            final CompoundTag compoundTag2 = null;
                            if (chunkDataInputStream != null) {
                                chunkDataInputStream.close();
                            }
                            return compoundTag2;
                        }
                        final int x = ourLowerLeftPosition.x + (chunkPos.x & 0x1F);
                        final int z = ourLowerLeftPosition.z + (chunkPos.z & 0x1F);
                        var4.put("xPos", IntTag.valueOf(x));
                        var4.put("zPos", IntTag.valueOf(z));
                    }
                    else {
                        MinecraftServer.LOGGER.error("Attempting to read chunk data at " + String.valueOf(chunkPos) + " but got chunk data for " + String.valueOf(chunkPos) + " instead! Attempting regionfile recalculation for regionfile " + String.valueOf(regionFile.path.toAbsolutePath()));
                        if (regionFile.recalculateHeader()) {
                            final CompoundTag read = this.read(chunkPos);
                            if (chunkDataInputStream != null) {
                                chunkDataInputStream.close();
                            }
                            return read;
                        }
                        MinecraftServer.LOGGER.error("Can't recalculate regionfile header, regenerating chunk " + String.valueOf(chunkPos) + " for " + String.valueOf(regionFile.path.toAbsolutePath()));
                        final CompoundTag compoundTag3 = null;
                        if (chunkDataInputStream != null) {
                            chunkDataInputStream.close();
                        }
                        return compoundTag3;
                    }
                }
            }
            if (chunkDataInputStream != null) {
                chunkDataInputStream.close();
            }
        }
        catch (final Throwable t) {
            if (chunkDataInputStream != null) {
                try {
                    chunkDataInputStream.close();
                }
                catch (final Throwable exception) {
                    t.addSuppressed(exception);
                }
            }
            throw t;
        }
        return var4;
    }
    
    public void scanChunk(final ChunkPos chunkPos, final StreamTagVisitor visitor) throws IOException {
        final RegionFile regionFile = this.getRegionFile(chunkPos, true);
        if (regionFile == null) {
            return;
        }
        try (final DataInputStream chunkDataInputStream = regionFile.getChunkDataInputStream(chunkPos)) {
            if (chunkDataInputStream != null) {
                NbtIo.parse(chunkDataInputStream, visitor, NbtAccounter.unlimitedHeap());
            }
        }
    }
    
    public void write(final ChunkPos chunkPos, final CompoundTag chunkData) throws IOException {
        if (!SharedConstants.DEBUG_DONT_SAVE_WORLD) {
            final RegionFile regionFile = this.getRegionFile(chunkPos, chunkData == null);
            if (regionFile == null) {
                return;
            }
            if (chunkData == null) {
                regionFile.clear(chunkPos);
            }
            else {
                if (UniverseConfig.disableWorldDataSaving) {
                    return;
                }
                final DataOutputStream chunkDataOutputStream = regionFile.getChunkDataOutputStream(chunkPos);
                try {
                    NbtIo.write(chunkData, chunkDataOutputStream);
                    regionFile.setOversized(chunkPos.x, chunkPos.z, false);
                    chunkDataOutputStream.close();
                }
                catch (final RegionFileSizeException ex) {
                    regionFile.clear(chunkPos);
                    final int maxSize = 500;
                    RegionFileStorage.LOGGER.error("Chunk at (" + chunkPos.x + "," + chunkPos.z + ") in regionfile '" + regionFile.getPath().toString() + "' exceeds max size of 500MiB, it has been deleted from disk.");
                }
            }
        }
    }
    
    @Override
    public void close() throws IOException {
        synchronized (this) {
            final ExceptionCollector<IOException> exceptionCollector = new ExceptionCollector<IOException>();
            for (final RegionFile regionFile : this.regionCache.values()) {
                try {
                    regionFile.close();
                }
                catch (final IOException ex) {
                    exceptionCollector.add(ex);
                }
            }
            exceptionCollector.throwIfPresent();
        }
    }
    
    public void flush() throws IOException {
        synchronized (this) {
            final ExceptionCollector<IOException> exceptionCollector = new ExceptionCollector<IOException>();
            for (final RegionFile regionFile : this.regionCache.values()) {
                try {
                    regionFile.flush();
                }
                catch (final IOException ex) {
                    exceptionCollector.add(ex);
                }
            }
            exceptionCollector.throwIfPresent();
        }
    }
    
    public RegionStorageInfo info() {
        return this.info;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
    
    public static final class RegionFileSizeException extends RuntimeException
    {
        public RegionFileSizeException(final String message) {
            super(message);
        }
    }
}
