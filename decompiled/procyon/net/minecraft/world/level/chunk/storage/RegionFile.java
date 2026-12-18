// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.chunk.storage;

import ca.spottedleaf.moonrise.patches.chunk_system.storage.ChunkSystemChunkBuffer;
import java.io.ByteArrayOutputStream;
import com.mojang.logging.LogUtils;
import java.io.BufferedInputStream;
import java.util.zip.InflaterInputStream;
import java.nio.file.attribute.FileAttribute;
import com.destroystokyo.paper.exception.ServerInternalException;
import ca.spottedleaf.moonrise.patches.chunk_system.util.stream.ExternalChunkStreamMarker;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import java.nio.file.StandardOpenOption;
import java.nio.file.OpenOption;
import java.util.Objects;
import java.io.DataOutputStream;
import java.io.OutputStream;
import ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.nio.file.LinkOption;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.IntTag;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.world.level.ChunkPos;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.nio.file.CopyOption;
import java.util.Random;
import java.io.IOException;
import java.io.DataInput;
import net.minecraft.nbt.NbtIo;
import java.io.DataInputStream;
import java.io.InputStream;
import java.io.ByteArrayInputStream;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.nbt.CompoundTag;
import java.nio.IntBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.Path;
import java.nio.ByteBuffer;
import com.google.common.annotations.VisibleForTesting;
import org.slf4j.Logger;
import ca.spottedleaf.moonrise.patches.chunk_system.storage.ChunkSystemRegionFile;

public class RegionFile implements AutoCloseable, ChunkSystemRegionFile
{
    private static final Logger LOGGER;
    public static final int MAX_CHUNK_SIZE = 524288000;
    private static final int SECTOR_BYTES = 4096;
    @VisibleForTesting
    protected static final int SECTOR_INTS = 1024;
    private static final int CHUNK_HEADER_SIZE = 5;
    private static final int HEADER_OFFSET = 0;
    private static final ByteBuffer PADDING_BUFFER;
    private static final String EXTERNAL_FILE_EXTENSION = ".mcc";
    private static final int EXTERNAL_STREAM_FLAG = 128;
    private static final int EXTERNAL_CHUNK_THRESHOLD = 256;
    private static final int CHUNK_NOT_PRESENT = 0;
    final RegionStorageInfo info;
    public final Path path;
    private final FileChannel file;
    private final Path externalFileDir;
    final RegionFileVersion version;
    private final ByteBuffer header;
    private final IntBuffer offsets;
    private final IntBuffer timestamps;
    @VisibleForTesting
    protected final RegionBitmap usedSectors;
    private static final CompoundTag OVERSIZED_COMPOUND;
    private final AtomicInteger recalculateCount;
    final boolean canRecalcHeader;
    private final byte[] oversized;
    private int oversizedCount;
    
    private static long roundToSectors(final long bytes) {
        final long sectors = bytes >>> 12;
        final long remainingBytes = bytes & 0xFFFL;
        final long sign = -remainingBytes;
        return sectors + (sign >>> 63);
    }
    
    private CompoundTag attemptRead(final long sector, final int chunkDataLength, final long fileLength) throws IOException {
        try {
            if (chunkDataLength < 0) {
                return null;
            }
            final long offset = sector * 4096L + 4L;
            if (offset + chunkDataLength > fileLength) {
                return null;
            }
            final ByteBuffer chunkData = ByteBuffer.allocate(chunkDataLength);
            if (chunkDataLength != this.file.read(chunkData, offset)) {
                return null;
            }
            chunkData.flip();
            final byte compressionType = chunkData.get();
            if (compressionType < 0) {
                return RegionFile.OVERSIZED_COMPOUND;
            }
            final RegionFileVersion compression = RegionFileVersion.fromId(compressionType);
            if (compression == null) {
                return null;
            }
            final InputStream input = compression.wrap(new ByteArrayInputStream(chunkData.array(), chunkData.position(), chunkDataLength - chunkData.position()));
            return NbtIo.read(new DataInputStream(input));
        }
        catch (final Exception ex) {
            return null;
        }
    }
    
    private int getLength(final long sector) throws IOException {
        final ByteBuffer length = ByteBuffer.allocate(4);
        if (4 != this.file.read(length, sector * 4096L)) {
            return -1;
        }
        return length.getInt(0);
    }
    
    private void backupRegionFile() {
        final Path backup = this.path.getParent().resolve(String.valueOf(this.path.getFileName()) + "." + new Random().nextLong() + ".backup");
        this.backupRegionFile(backup);
    }
    
    private void backupRegionFile(final Path to) {
        try {
            this.file.force(true);
            RegionFile.LOGGER.warn("Backing up regionfile \"" + String.valueOf(this.path.toAbsolutePath()) + "\" to " + String.valueOf(to.toAbsolutePath()));
            Files.copy(this.path, to, StandardCopyOption.COPY_ATTRIBUTES);
            RegionFile.LOGGER.warn("Backed up the regionfile to " + String.valueOf(to.toAbsolutePath()));
        }
        catch (final IOException ex) {
            RegionFile.LOGGER.error("Failed to backup to " + String.valueOf(to.toAbsolutePath()), (Throwable)ex);
        }
    }
    
    private static boolean inSameRegionfile(final ChunkPos first, final ChunkPos second) {
        return (first.x & 0xFFFFFFE0) == (second.x & 0xFFFFFFE0) && (first.z & 0xFFFFFFE0) == (second.z & 0xFFFFFFE0);
    }
    
    public int getRecalculateCount() {
        return this.recalculateCount.get();
    }
    
    boolean recalculateHeader() throws IOException {
        if (!this.canRecalcHeader) {
            return false;
        }
        final ChunkPos ourLowerLeftPosition = RegionFileStorage.getRegionFileCoordinates(this.path);
        if (ourLowerLeftPosition == null) {
            RegionFile.LOGGER.error("Unable to get chunk location of regionfile " + String.valueOf(this.path.toAbsolutePath()) + ", cannot recover header");
            return false;
        }
        synchronized (this) {
            this.recalculateCount.getAndIncrement();
            RegionFile.LOGGER.warn("Corrupt regionfile header detected! Attempting to re-calculate header offsets for regionfile " + String.valueOf(this.path.toAbsolutePath()), new Throwable());
            this.backupRegionFile();
            final CompoundTag[] compounds = new CompoundTag[1024];
            final int[] rawLengths = new int[1024];
            final int[] sectorOffsets = new int[1024];
            final boolean[] hasAikarOversized = new boolean[1024];
            final long fileLength = this.file.size();
            final long totalSectors = roundToSectors(fileLength);
            for (long i = 2L, maxSector = Math.min(8388607L, totalSectors); i < maxSector; ++i) {
                final int chunkDataLength = this.getLength(i);
                final CompoundTag compound = this.attemptRead(i, chunkDataLength, fileLength);
                if (compound != null) {
                    if (compound != RegionFile.OVERSIZED_COMPOUND) {
                        ChunkPos chunkPos = SerializableChunkData.getChunkCoordinate(compound);
                        if (!inSameRegionfile(ourLowerLeftPosition, chunkPos)) {
                            if (!UniverseConfig.recalculateChunksOutOfBounds) {
                                RegionFile.LOGGER.error("Ignoring absolute chunk " + String.valueOf(chunkPos) + " in regionfile as it is not contained in the bounds of the regionfile '" + String.valueOf(this.path.toAbsolutePath()) + "'. It should be in regionfile (" + (chunkPos.x >> 5) + "," + (chunkPos.z >> 5));
                                continue;
                            }
                            chunkPos = new ChunkPos(ourLowerLeftPosition.x + (chunkPos.x & 0x1F), ourLowerLeftPosition.z + (chunkPos.z & 0x1F));
                            compound.put("xPos", IntTag.valueOf(chunkPos.x));
                            compound.put("zPos", IntTag.valueOf(chunkPos.z));
                        }
                        final int location = (chunkPos.x & 0x1F) | (chunkPos.z & 0x1F) << 5;
                        final CompoundTag otherCompound = compounds[location];
                        if (otherCompound == null || SerializableChunkData.getLastWorldSaveTime(otherCompound) <= SerializableChunkData.getLastWorldSaveTime(compound)) {
                            final Path aikarOversizedFile = this.getOversizedFile(chunkPos.x, chunkPos.z);
                            boolean isAikarOversized = false;
                            if (Files.exists(aikarOversizedFile, new LinkOption[0])) {
                                try {
                                    final CompoundTag aikarOversizedCompound = this.getOversizedData(chunkPos.x, chunkPos.z);
                                    if (SerializableChunkData.getLastWorldSaveTime(compound) == SerializableChunkData.getLastWorldSaveTime(aikarOversizedCompound)) {
                                        isAikarOversized = true;
                                    }
                                }
                                catch (final Exception ex) {
                                    RegionFile.LOGGER.error("Failed to read aikar oversized data for absolute chunk (" + chunkPos.x + "," + chunkPos.z + ") in regionfile " + String.valueOf(this.path.toAbsolutePath()) + ", oversized data for this chunk will be lost", (Throwable)ex);
                                }
                            }
                            hasAikarOversized[location] = isAikarOversized;
                            compounds[location] = compound;
                            rawLengths[location] = chunkDataLength + 4;
                            sectorOffsets[location] = (int)i;
                            final int chunkSectorLength = (int)roundToSectors(rawLengths[location]);
                            i += chunkSectorLength;
                            --i;
                        }
                    }
                }
            }
            final Path containingFolder = this.externalFileDir;
            final Path[] regionFiles = Files.list(containingFolder).toArray(Path[]::new);
            final boolean[] oversized = new boolean[1024];
            final RegionFileVersion[] oversizedCompressionTypes = new RegionFileVersion[1024];
            if (regionFiles != null) {
                final int lowerXBound = ourLowerLeftPosition.x;
                final int lowerZBound = ourLowerLeftPosition.z;
                final int upperXBound = lowerXBound + 32 - 1;
                final int upperZBound = lowerZBound + 32 - 1;
                final Path[] array = regionFiles;
                for (int length = array.length, k = 0; k < length; ++k) {
                    final Path regionFile = array[k];
                    final ChunkPos oversizedCoords = getOversizedChunkPair(regionFile);
                    if (oversizedCoords != null) {
                        if (oversizedCoords.x >= lowerXBound && oversizedCoords.x <= upperXBound && oversizedCoords.z >= lowerZBound) {
                            if (oversizedCoords.z <= upperZBound) {
                                final int location2 = (oversizedCoords.x & 0x1F) | (oversizedCoords.z & 0x1F) << 5;
                                byte[] chunkData;
                                try {
                                    chunkData = Files.readAllBytes(regionFile);
                                }
                                catch (final Exception ex2) {
                                    RegionFile.LOGGER.error("Failed to read oversized chunk data in file " + String.valueOf(regionFile.toAbsolutePath()) + ", data will be lost", (Throwable)ex2);
                                    continue;
                                }
                                CompoundTag compound2 = null;
                                RegionFileVersion compression = null;
                                for (final RegionFileVersion compressionType : RegionFileVersion.VERSIONS.values()) {
                                    try {
                                        final DataInputStream in = new DataInputStream(compressionType.wrap(new ByteArrayInputStream(chunkData)));
                                        compound2 = NbtIo.read(in);
                                        compression = compressionType;
                                    }
                                    catch (final Exception ex3) {
                                        continue;
                                    }
                                    break;
                                }
                                if (compound2 == null) {
                                    RegionFile.LOGGER.error("Failed to read oversized chunk data in file " + String.valueOf(regionFile.toAbsolutePath()) + ", it's corrupt. Its data will be lost");
                                }
                                else if (!SerializableChunkData.getChunkCoordinate(compound2).equals(oversizedCoords)) {
                                    RegionFile.LOGGER.error("Can't use oversized chunk stored in " + String.valueOf(regionFile.toAbsolutePath()) + ", got absolute chunkpos: " + String.valueOf(SerializableChunkData.getChunkCoordinate(compound2)) + ", expected " + String.valueOf(oversizedCoords));
                                }
                                else if (compounds[location2] == null || SerializableChunkData.getLastWorldSaveTime(compound2) > SerializableChunkData.getLastWorldSaveTime(compounds[location2])) {
                                    oversized[location2] = true;
                                    oversizedCompressionTypes[location2] = compression;
                                }
                            }
                        }
                    }
                }
            }
            final int[] calculatedOffsets = new int[1024];
            final RegionBitmap newSectorAllocations = new RegionBitmap();
            newSectorAllocations.force(0, 2);
            for (int chunkX = 0; chunkX < 32; ++chunkX) {
                for (int chunkZ = 0; chunkZ < 32; ++chunkZ) {
                    final int location3 = chunkX | chunkZ << 5;
                    if (!oversized[location3]) {
                        final int rawLength = rawLengths[location3];
                        final int sectorOffset = sectorOffsets[location3];
                        final int sectorLength = (int)roundToSectors(rawLength);
                        if (newSectorAllocations.tryAllocate(sectorOffset, sectorLength)) {
                            calculatedOffsets[location3] = (sectorOffset << 8 | ((sectorLength > 255) ? 255 : sectorLength));
                        }
                        else {
                            RegionFile.LOGGER.error("Failed to allocate space for local chunk (overlapping data??) at (" + chunkX + "," + chunkZ + ") in regionfile " + String.valueOf(this.path.toAbsolutePath()) + ", chunk will be regenerated");
                        }
                    }
                }
            }
            for (int chunkX = 0; chunkX < 32; ++chunkX) {
                for (int chunkZ = 0; chunkZ < 32; ++chunkZ) {
                    final int location3 = chunkX | chunkZ << 5;
                    if (oversized[location3]) {
                        final int sectorOffset2 = newSectorAllocations.allocate(1);
                        final int sectorLength2 = 1;
                        try {
                            this.file.write(this.createExternalStub(oversizedCompressionTypes[location3]), sectorOffset2 * 4096);
                            calculatedOffsets[location3] = (sectorOffset2 << 8 | ((sectorLength2 > 255) ? 255 : sectorLength2));
                        }
                        catch (final IOException ex4) {
                            newSectorAllocations.free(sectorOffset2, sectorLength2);
                            RegionFile.LOGGER.error("Failed to write new oversized chunk data holder, local chunk at (" + chunkX + "," + chunkZ + ") in regionfile " + String.valueOf(this.path.toAbsolutePath()) + " will be regenerated");
                        }
                    }
                }
            }
            this.oversizedCount = 0;
            for (int chunkX = 0; chunkX < 32; ++chunkX) {
                for (int chunkZ = 0; chunkZ < 32; ++chunkZ) {
                    final int location3 = chunkX | chunkZ << 5;
                    final int isAikarOversized2 = hasAikarOversized[location3] ? 1 : 0;
                    this.oversizedCount += isAikarOversized2;
                    this.oversized[location3] = (byte)isAikarOversized2;
                }
            }
            if (this.oversizedCount > 0) {
                try {
                    this.writeOversizedMeta();
                }
                catch (final Exception ex5) {
                    RegionFile.LOGGER.error("Failed to write aikar oversized chunk meta, all aikar style oversized chunk data will be lost for regionfile " + String.valueOf(this.path.toAbsolutePath()), (Throwable)ex5);
                    Files.deleteIfExists(this.getOversizedMetaFile());
                }
            }
            else {
                Files.deleteIfExists(this.getOversizedMetaFile());
            }
            this.usedSectors.copyFrom(newSectorAllocations);
            RegionFile.LOGGER.info("Starting summary of changes for regionfile " + String.valueOf(this.path.toAbsolutePath()));
            for (int chunkX = 0; chunkX < 32; ++chunkX) {
                for (int chunkZ = 0; chunkZ < 32; ++chunkZ) {
                    final int location3 = chunkX | chunkZ << 5;
                    final int oldOffset = this.offsets.get(location3);
                    final int newOffset = calculatedOffsets[location3];
                    if (oldOffset != newOffset) {
                        this.offsets.put(location3, newOffset);
                        if (oldOffset == 0) {
                            RegionFile.LOGGER.info("Found missing data for local chunk (" + chunkX + "," + chunkZ + ") in regionfile " + String.valueOf(this.path.toAbsolutePath()));
                        }
                        else if (newOffset == 0) {
                            RegionFile.LOGGER.warn("Data for local chunk (" + chunkX + "," + chunkZ + ") could not be recovered in regionfile " + String.valueOf(this.path.toAbsolutePath()) + ", it will be regenerated");
                        }
                        else {
                            RegionFile.LOGGER.info("Local chunk (" + chunkX + "," + chunkZ + ") changed to point to newer data or correct chunk in regionfile " + String.valueOf(this.path.toAbsolutePath()));
                        }
                    }
                }
            }
            RegionFile.LOGGER.info("End of change summary for regionfile " + String.valueOf(this.path.toAbsolutePath()));
            for (int j = 0; j < 1024; ++j) {
                this.timestamps.put(j, (calculatedOffsets[j] != 0) ? getTimestamp() : 0);
            }
            try {
                this.flush();
                this.file.force(true);
                RegionFile.LOGGER.info("Successfully wrote new header to disk for regionfile " + String.valueOf(this.path.toAbsolutePath()));
            }
            catch (final IOException ex6) {
                RegionFile.LOGGER.error("Failed to write new header to disk for regionfile " + String.valueOf(this.path.toAbsolutePath()), (Throwable)ex6);
            }
        }
        return true;
    }
    
    @Override
    public final MoonriseRegionFileIO.RegionDataController.WriteData moonrise$startWrite(final CompoundTag data, final ChunkPos pos) throws IOException {
        final ChunkBuffer buffer = new ChunkBuffer(pos);
        buffer.moonrise$setWriteOnClose(false);
        final DataOutputStream out = new DataOutputStream(this.version.wrap(buffer));
        final MoonriseRegionFileIO.RegionDataController.WriteData.WriteResult write = MoonriseRegionFileIO.RegionDataController.WriteData.WriteResult.WRITE;
        final DataOutputStream output = out;
        final ChunkBuffer obj = buffer;
        Objects.requireNonNull(obj);
        return new MoonriseRegionFileIO.RegionDataController.WriteData(data, write, output, obj::moonrise$write);
    }
    
    public RegionFile(final RegionStorageInfo info, final Path path, final Path externalFileDir, final boolean sync) throws IOException {
        this(info, path, externalFileDir, RegionFileVersion.getCompressionFormat(), sync);
    }
    
    public RegionFile(final RegionStorageInfo info, final Path path, final Path externalFileDir, final RegionFileVersion version, final boolean sync) throws IOException {
        this.header = ByteBuffer.allocateDirect(8192);
        this.usedSectors = new RegionBitmap();
        this.recalculateCount = new AtomicInteger();
        this.oversized = new byte[1024];
        this.info = info;
        this.path = path;
        this.version = version;
        this.initOversizedState();
        if (!Files.isDirectory(externalFileDir, new LinkOption[0])) {
            throw new IllegalArgumentException("Expected directory, got " + String.valueOf(externalFileDir.toAbsolutePath()));
        }
        this.externalFileDir = externalFileDir;
        this.canRecalcHeader = RegionFileStorage.isChunkDataFolder(this.externalFileDir);
        (this.offsets = this.header.asIntBuffer()).limit(1024);
        this.header.position(4096);
        this.timestamps = this.header.asIntBuffer();
        if (sync) {
            this.file = FileChannel.open(path, StandardOpenOption.CREATE, StandardOpenOption.READ, StandardOpenOption.WRITE, StandardOpenOption.DSYNC);
        }
        else {
            this.file = FileChannel.open(path, StandardOpenOption.CREATE, StandardOpenOption.READ, StandardOpenOption.WRITE);
        }
        this.usedSectors.force(0, 2);
        this.header.position(0);
        final int i = this.file.read(this.header, 0L);
        if (i != -1) {
            if (i != 8192) {
                RegionFile.LOGGER.warn("Region file {} has truncated header: {}", path, i);
            }
            final long size = Files.size(path);
            boolean needsHeaderRecalc = false;
            boolean hasBackedUp = false;
            for (int i2 = 0; i2 < 1024; ++i2) {
                final int headerLocation = i2;
                final int i3 = this.offsets.get(i2);
                if (i3 != 0) {
                    final int sectorNumber = getSectorNumber(i3);
                    int numSectors = getNumSectors(i3);
                    if (numSectors == 255) {
                        final ByteBuffer realLen = ByteBuffer.allocate(4);
                        this.file.read(realLen, sectorNumber * 4096);
                        numSectors = (realLen.getInt(0) + 4) / 4096 + 1;
                    }
                    if (sectorNumber < 2) {
                        RegionFile.LOGGER.warn("Region file {} has invalid sector at index: {}; sector {} overlaps with header", path, i2, sectorNumber);
                    }
                    else if (numSectors == 0) {
                        RegionFile.LOGGER.warn("Region file {} has an invalid sector at index: {}; size has to be > 0", path, i2);
                    }
                    else if (sectorNumber * 4096L > size) {
                        RegionFile.LOGGER.warn("Region file {} has an invalid sector at index: {}; sector {} is out of bounds", path, i2, sectorNumber);
                    }
                    if (sectorNumber < 2 || numSectors <= 0 || sectorNumber * 4096L > size) {
                        if (this.canRecalcHeader) {
                            RegionFile.LOGGER.error("Detected invalid header for regionfile " + String.valueOf(this.path.toAbsolutePath()) + "! Recalculating header...");
                            needsHeaderRecalc = true;
                            break;
                        }
                        RegionFile.LOGGER.error("Detected invalid header for regionfile " + String.valueOf(this.path.toAbsolutePath()) + "! Cannot recalculate, removing local chunk (" + (headerLocation & 0x1F) + "," + (headerLocation >>> 5) + ") from header");
                        if (!hasBackedUp) {
                            hasBackedUp = true;
                            this.backupRegionFile();
                        }
                        this.timestamps.put(headerLocation, 0);
                        this.offsets.put(headerLocation, 0);
                    }
                    else {
                        final boolean failedToAllocate = !this.usedSectors.tryAllocate(sectorNumber, numSectors);
                        if (failedToAllocate) {
                            RegionFile.LOGGER.error("Overlapping allocation by local chunk (" + (headerLocation & 0x1F) + "," + (headerLocation >>> 5) + ") in regionfile " + String.valueOf(this.path.toAbsolutePath()));
                        }
                        if (failedToAllocate & !this.canRecalcHeader) {
                            RegionFile.LOGGER.error("Detected invalid header for regionfile " + String.valueOf(this.path.toAbsolutePath()) + "! Cannot recalculate, removing local chunk (" + (headerLocation & 0x1F) + "," + (headerLocation >>> 5) + ") from header");
                            if (!hasBackedUp) {
                                hasBackedUp = true;
                                this.backupRegionFile();
                            }
                            this.timestamps.put(headerLocation, 0);
                            this.offsets.put(headerLocation, 0);
                        }
                        else {
                            needsHeaderRecalc |= failedToAllocate;
                        }
                    }
                }
            }
            if (needsHeaderRecalc) {
                RegionFile.LOGGER.error("Recalculating regionfile " + String.valueOf(this.path.toAbsolutePath()) + ", header gave erroneous offsets & locations");
                this.recalculateHeader();
            }
        }
    }
    
    public Path getPath() {
        return this.path;
    }
    
    private Path getExternalChunkPath(final ChunkPos chunkPos) {
        final String string = "c." + chunkPos.x + "." + chunkPos.z + ".mcc";
        return this.externalFileDir.resolve(string);
    }
    
    private static ChunkPos getOversizedChunkPair(final Path file) {
        final String fileName = file.getFileName().toString();
        if (!fileName.startsWith("c.") || !fileName.endsWith(".mcc")) {
            return null;
        }
        final String[] split = fileName.split("\\.");
        if (split.length != 4) {
            return null;
        }
        try {
            final int x = Integer.parseInt(split[1]);
            final int z = Integer.parseInt(split[2]);
            return new ChunkPos(x, z);
        }
        catch (final NumberFormatException ex) {
            return null;
        }
    }
    
    public synchronized DataInputStream getChunkDataInputStream(final ChunkPos chunkPos) throws IOException {
        final int offset = this.getOffset(chunkPos);
        if (offset == 0) {
            return null;
        }
        final int sectorNumber = getSectorNumber(offset);
        int numSectors = getNumSectors(offset);
        if (numSectors == 255) {
            final ByteBuffer realLen = ByteBuffer.allocate(4);
            this.file.read(realLen, sectorNumber * 4096);
            numSectors = (realLen.getInt(0) + 4) / 4096 + 1;
        }
        final int i = numSectors * 4096;
        final ByteBuffer byteBuffer = ByteBuffer.allocate(i);
        this.file.read(byteBuffer, sectorNumber * 4096);
        byteBuffer.flip();
        if (byteBuffer.remaining() < 5) {
            RegionFile.LOGGER.error("Chunk {} header is truncated: expected {} but read {}", chunkPos, i, byteBuffer.remaining());
            if (this.canRecalcHeader && this.recalculateHeader()) {
                return this.getChunkDataInputStream(chunkPos);
            }
            return null;
        }
        else {
            final int _int = byteBuffer.getInt();
            final byte b = byteBuffer.get();
            if (_int == 0) {
                RegionFile.LOGGER.warn("Chunk {} is allocated, but stream is missing", chunkPos);
                if (this.canRecalcHeader && this.recalculateHeader()) {
                    return this.getChunkDataInputStream(chunkPos);
                }
                return null;
            }
            else {
                final int i2 = _int - 1;
                if (isExternalStreamChunk(b)) {
                    if (i2 != 0) {
                        RegionFile.LOGGER.warn("Chunk has both internal and external streams");
                        if (this.canRecalcHeader && this.recalculateHeader()) {
                            return this.getChunkDataInputStream(chunkPos);
                        }
                    }
                    final DataInputStream ret = this.createExternalChunkInputStream(chunkPos, getExternalChunkVersion(b));
                    if (ret == null && this.canRecalcHeader && this.recalculateHeader()) {
                        return this.getChunkDataInputStream(chunkPos);
                    }
                    return ret;
                }
                else if (i2 > byteBuffer.remaining()) {
                    RegionFile.LOGGER.error("Chunk {} stream is truncated: expected {} but read {}", chunkPos, i2, byteBuffer.remaining());
                    if (this.canRecalcHeader && this.recalculateHeader()) {
                        return this.getChunkDataInputStream(chunkPos);
                    }
                    return null;
                }
                else if (i2 < 0) {
                    RegionFile.LOGGER.error("Declared size {} of chunk {} is negative", (Object)_int, chunkPos);
                    if (this.canRecalcHeader && this.recalculateHeader()) {
                        return this.getChunkDataInputStream(chunkPos);
                    }
                    return null;
                }
                else {
                    final DataInputStream ret = this.createChunkInputStream(chunkPos, b, createStream(byteBuffer, i2));
                    if (ret == null && this.canRecalcHeader && this.recalculateHeader()) {
                        return this.getChunkDataInputStream(chunkPos);
                    }
                    return ret;
                }
            }
        }
    }
    
    private static int getTimestamp() {
        return (int)(Util.getEpochMillis() / 1000L);
    }
    
    private static boolean isExternalStreamChunk(final byte versionByte) {
        return (versionByte & 0x80) != 0x0;
    }
    
    private static byte getExternalChunkVersion(final byte versionByte) {
        return (byte)(versionByte & 0xFFFFFF7F);
    }
    
    private DataInputStream createChunkInputStream(final ChunkPos chunkPos, final byte versionByte, final InputStream inputStream) throws IOException {
        final RegionFileVersion regionFileVersion = RegionFileVersion.fromId(versionByte);
        if (regionFileVersion == RegionFileVersion.VERSION_CUSTOM) {
            final String utf = new DataInputStream(inputStream).readUTF();
            final Identifier identifier = Identifier.tryParse(utf);
            if (identifier != null) {
                RegionFile.LOGGER.error("Unrecognized custom compression {}", identifier);
                return null;
            }
            RegionFile.LOGGER.error("Invalid custom compression id {}", utf);
            return null;
        }
        else {
            if (regionFileVersion == null) {
                RegionFile.LOGGER.error("Chunk {} has invalid chunk stream version {}", chunkPos, versionByte);
                return null;
            }
            return new DataInputStream(regionFileVersion.wrap(inputStream));
        }
    }
    
    private DataInputStream createExternalChunkInputStream(final ChunkPos chunkPos, final byte versionByte) throws IOException {
        final DataInputStream is = this.createExternalChunkInputStream0(chunkPos, versionByte);
        if (is == null) {
            return is;
        }
        return new ExternalChunkStreamMarker(is);
    }
    
    private DataInputStream createExternalChunkInputStream0(final ChunkPos chunkPos, final byte versionByte) throws IOException {
        final Path externalChunkPath = this.getExternalChunkPath(chunkPos);
        if (!Files.isRegularFile(externalChunkPath, new LinkOption[0])) {
            RegionFile.LOGGER.error("External chunk path {} is not file", externalChunkPath);
            return null;
        }
        return this.createChunkInputStream(chunkPos, versionByte, Files.newInputStream(externalChunkPath, new OpenOption[0]));
    }
    
    private static ByteArrayInputStream createStream(final ByteBuffer sourceBuffer, final int length) {
        return new ByteArrayInputStream(sourceBuffer.array(), sourceBuffer.position(), length);
    }
    
    private int packSectorOffset(final int sectorOffset, final int sectorCount) {
        return sectorOffset << 8 | sectorCount;
    }
    
    private static int getNumSectors(final int packedSectorOffset) {
        return packedSectorOffset & 0xFF;
    }
    
    private static int getSectorNumber(final int packedSectorOffset) {
        return packedSectorOffset >> 8 & 0xFFFFFF;
    }
    
    private static int sizeToSectors(final int size) {
        return (size + 4096 - 1) / 4096;
    }
    
    public boolean doesChunkExist(final ChunkPos chunkPos) {
        final int offset = this.getOffset(chunkPos);
        if (offset == 0) {
            return false;
        }
        final int sectorNumber = getSectorNumber(offset);
        final int numSectors = getNumSectors(offset);
        final ByteBuffer byteBuffer = ByteBuffer.allocate(5);
        try {
            this.file.read(byteBuffer, sectorNumber * 4096);
            byteBuffer.flip();
            if (byteBuffer.remaining() != 5) {
                return false;
            }
            final int _int = byteBuffer.getInt();
            final byte b = byteBuffer.get();
            if (isExternalStreamChunk(b)) {
                if (!RegionFileVersion.isValidVersion(getExternalChunkVersion(b))) {
                    return false;
                }
                if (!Files.isRegularFile(this.getExternalChunkPath(chunkPos), new LinkOption[0])) {
                    return false;
                }
            }
            else {
                if (!RegionFileVersion.isValidVersion(b)) {
                    return false;
                }
                if (_int == 0) {
                    return false;
                }
                final int i = _int - 1;
                if (i < 0 || i > 4096 * numSectors) {
                    return false;
                }
            }
            return true;
        }
        catch (final IOException var9) {
            ServerInternalException.reportInternalException(var9);
            return false;
        }
    }
    
    public DataOutputStream getChunkDataOutputStream(final ChunkPos chunkPos) throws IOException {
        return new DataOutputStream(this.version.wrap(new ChunkBuffer(chunkPos)));
    }
    
    public void flush() throws IOException {
        this.file.force(true);
    }
    
    public void clear(final ChunkPos chunkPos) throws IOException {
        final int offsetIndex = getOffsetIndex(chunkPos);
        final int i = this.offsets.get(offsetIndex);
        if (i != 0) {
            this.offsets.put(offsetIndex, 0);
            this.timestamps.put(offsetIndex, getTimestamp());
            this.writeHeader();
            Files.deleteIfExists(this.getExternalChunkPath(chunkPos));
            this.usedSectors.free(getSectorNumber(i), getNumSectors(i));
        }
    }
    
    protected synchronized void write(final ChunkPos chunkPos, final ByteBuffer chunkData) throws IOException {
        final int offsetIndex = getOffsetIndex(chunkPos);
        final int i = this.offsets.get(offsetIndex);
        final int sectorNumber = getSectorNumber(i);
        final int numSectors = getNumSectors(i);
        final int i2 = chunkData.remaining();
        int i3 = sizeToSectors(i2);
        int i4;
        CommitOp commitOp;
        if (i3 >= 256) {
            final Path externalChunkPath = this.getExternalChunkPath(chunkPos);
            RegionFile.LOGGER.warn("Saving oversized chunk {} ({} bytes} to external file {}", chunkPos, i2, externalChunkPath);
            i3 = 1;
            i4 = this.usedSectors.allocate(i3);
            commitOp = this.writeToExternalFile(externalChunkPath, chunkData);
            final ByteBuffer byteBuffer = this.createExternalStub();
            this.file.write(byteBuffer, i4 * 4096);
        }
        else {
            i4 = this.usedSectors.allocate(i3);
            commitOp = (() -> Files.deleteIfExists(this.getExternalChunkPath(chunkPos)));
            this.file.write(chunkData, i4 * 4096);
        }
        this.offsets.put(offsetIndex, this.packSectorOffset(i4, i3));
        this.timestamps.put(offsetIndex, getTimestamp());
        this.writeHeader();
        commitOp.run();
        if (sectorNumber != 0) {
            this.usedSectors.free(sectorNumber, numSectors);
        }
    }
    
    private ByteBuffer createExternalStub() {
        return this.createExternalStub(this.version);
    }
    
    private ByteBuffer createExternalStub(final RegionFileVersion version) {
        final ByteBuffer byteBuffer = ByteBuffer.allocate(5);
        byteBuffer.putInt(1);
        byteBuffer.put((byte)(version.getId() | 0x80));
        byteBuffer.flip();
        return byteBuffer;
    }
    
    private CommitOp writeToExternalFile(final Path externalChunkFile, final ByteBuffer chunkData) throws IOException {
        final Path path = Files.createTempFile(this.externalFileDir, "tmp", null, (FileAttribute<?>[])new FileAttribute[0]);
        try (final FileChannel fileChannel = FileChannel.open(path, StandardOpenOption.CREATE, StandardOpenOption.WRITE)) {
            chunkData.position(5);
            fileChannel.write(chunkData);
        }
        catch (final Throwable throwable) {
            ServerInternalException.reportInternalException(throwable);
            throw throwable;
        }
        return () -> Files.move(path, externalChunkFile, StandardCopyOption.REPLACE_EXISTING);
    }
    
    private void writeHeader() throws IOException {
        this.header.position(0);
        this.file.write(this.header, 0L);
    }
    
    private int getOffset(final ChunkPos chunkPos) {
        return this.offsets.get(getOffsetIndex(chunkPos));
    }
    
    public boolean hasChunk(final ChunkPos chunkPos) {
        return this.getOffset(chunkPos) != 0;
    }
    
    private static int getOffsetIndex(final ChunkPos chunkPos) {
        return chunkPos.getRegionLocalX() + chunkPos.getRegionLocalZ() * 32;
    }
    
    @Override
    public void close() throws IOException {
        try {
            this.padToFullSector();
        }
        finally {
            try {
                this.file.force(true);
            }
            finally {
                this.file.close();
            }
        }
    }
    
    private void padToFullSector() throws IOException {
        if (UniverseConfig.disableWorldDataSaving) {
            return;
        }
        final int i = (int)this.file.size();
        final int i2 = sizeToSectors(i) * 4096;
        if (i != i2) {
            final ByteBuffer byteBuffer = RegionFile.PADDING_BUFFER.duplicate();
            byteBuffer.position(0);
            this.file.write(byteBuffer, i2 - 1);
        }
    }
    
    private synchronized void initOversizedState() throws IOException {
        final Path metaFile = this.getOversizedMetaFile();
        if (Files.exists(metaFile, new LinkOption[0])) {
            final byte[] read = Files.readAllBytes(metaFile);
            System.arraycopy(read, 0, this.oversized, 0, this.oversized.length);
            for (final byte temp : this.oversized) {
                this.oversizedCount += temp;
            }
        }
    }
    
    private static int getChunkIndex(final int x, final int z) {
        return (x & 0x1F) + (z & 0x1F) * 32;
    }
    
    synchronized boolean isOversized(final int x, final int z) {
        return this.oversized[getChunkIndex(x, z)] == 1;
    }
    
    synchronized void setOversized(final int x, final int z, final boolean oversized) throws IOException {
        final int offset = getChunkIndex(x, z);
        final boolean previous = this.oversized[offset] == 1;
        this.oversized[offset] = (byte)(oversized ? 1 : 0);
        if (!previous && oversized) {
            ++this.oversizedCount;
        }
        else if (!oversized && previous) {
            --this.oversizedCount;
        }
        if (previous && !oversized) {
            final Path oversizedFile = this.getOversizedFile(x, z);
            if (Files.exists(oversizedFile, new LinkOption[0])) {
                Files.delete(oversizedFile);
            }
        }
        if (this.oversizedCount > 0) {
            if (previous != oversized) {
                this.writeOversizedMeta();
            }
        }
        else if (previous) {
            final Path oversizedMetaFile = this.getOversizedMetaFile();
            if (Files.exists(oversizedMetaFile, new LinkOption[0])) {
                Files.delete(oversizedMetaFile);
            }
        }
    }
    
    private void writeOversizedMeta() throws IOException {
        Files.write(this.getOversizedMetaFile(), this.oversized, new OpenOption[0]);
    }
    
    private Path getOversizedMetaFile() {
        return this.path.getParent().resolve(this.path.getFileName().toString().replaceAll("\\.mca$", "") + ".oversized.nbt");
    }
    
    private Path getOversizedFile(final int x, final int z) {
        return this.path.getParent().resolve(this.path.getFileName().toString().replaceAll("\\.mca$", "") + "_oversized_" + x + "_" + z + ".nbt");
    }
    
    synchronized CompoundTag getOversizedData(final int x, final int z) throws IOException {
        final Path file = this.getOversizedFile(x, z);
        try (final DataInputStream out = new DataInputStream(new BufferedInputStream(new InflaterInputStream(Files.newInputStream(file, new OpenOption[0]))))) {
            return NbtIo.read(out);
        }
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        PADDING_BUFFER = ByteBuffer.allocateDirect(1);
        OVERSIZED_COMPOUND = new CompoundTag();
    }
    
    class ChunkBuffer extends ByteArrayOutputStream implements ChunkSystemChunkBuffer
    {
        private final ChunkPos pos;
        private boolean writeOnClose;
        
        @Override
        public final boolean moonrise$getWriteOnClose() {
            return this.writeOnClose;
        }
        
        @Override
        public final void moonrise$setWriteOnClose(final boolean value) {
            this.writeOnClose = value;
        }
        
        @Override
        public final void moonrise$write(final RegionFile regionFile) throws IOException {
            regionFile.write(this.pos, ByteBuffer.wrap(super.buf, 0, super.count));
        }
        
        public ChunkBuffer(final ChunkPos pos) {
            super(8096);
            this.writeOnClose = true;
            super.write(0);
            super.write(0);
            super.write(0);
            super.write(0);
            super.write(RegionFile.this.version.getId());
            this.pos = pos;
        }
        
        @Override
        public void write(final int b) {
            if (super.count > 524288000) {
                throw new RegionFileStorage.RegionFileSizeException("Region file too large: " + super.count);
            }
            super.write(b);
        }
        
        @Override
        public void write(final byte[] b, final int off, final int len) {
            if (super.count + len > 524288000) {
                throw new RegionFileStorage.RegionFileSizeException("Region file too large: " + (super.count + len));
            }
            super.write(b, off, len);
        }
        
        @Override
        public void close() throws IOException {
            final ByteBuffer byteBuffer = ByteBuffer.wrap(super.buf, 0, super.count);
            final int i = super.count - 5 + 1;
            byteBuffer.putInt(0, i);
            if (this.writeOnClose) {
                RegionFile.this.write(this.pos, byteBuffer);
            }
        }
    }
    
    interface CommitOp
    {
        void run() throws IOException;
    }
}
