// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.chunk.storage;

import java.lang.invoke.CallSite;
import java.lang.reflect.UndeclaredThrowableException;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.StringConcatFactory;
import java.lang.invoke.MethodType;
import java.lang.invoke.MethodHandles;
import com.mojang.logging.LogUtils;
import net.minecraft.nbt.StreamTagVisitor;
import java.io.IOException;
import net.minecraft.nbt.Tag;
import com.mojang.serialization.Dynamic;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCDataType;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.CrashReport;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.core.registries.BuiltInRegistries;
import ca.spottedleaf.dataconverter.minecraft.MCDataConverter;
import ca.spottedleaf.dataconverter.minecraft.util.Version;
import org.spigotmc.SpigotConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.SharedConstants;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.nbt.CompoundTag;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import net.minecraft.world.level.ChunkPos;
import com.google.common.base.Suppliers;
import java.util.Objects;
import java.nio.file.Path;
import java.util.function.Supplier;
import net.minecraft.util.datafix.DataFixTypes;
import com.mojang.datafixers.DataFixer;
import org.slf4j.Logger;
import ca.spottedleaf.moonrise.patches.chunk_system.storage.ChunkSystemSimpleRegionStorage;

public class SimpleRegionStorage implements ChunkSystemSimpleRegionStorage, AutoCloseable
{
    private static final Logger LOGGER;
    private final RegionFileStorage storage;
    private final DataFixer fixerUpper;
    private final DataFixTypes dataFixType;
    private final Supplier<LegacyTagFixer> legacyFixer;
    
    public SimpleRegionStorage(final RegionStorageInfo info, final Path folder, final DataFixer fixerUpper, final boolean sync, final DataFixTypes dataFixType) {
        this(info, folder, fixerUpper, sync, dataFixType, LegacyTagFixer.EMPTY);
    }
    
    public SimpleRegionStorage(final RegionStorageInfo info, final Path folder, final DataFixer fixerUpper, final boolean sync, final DataFixTypes dataFixType, final Supplier<LegacyTagFixer> legacyFixer) {
        this.fixerUpper = fixerUpper;
        this.dataFixType = dataFixType;
        this.storage = new IOWorker(info, folder, sync).storage;
        Objects.requireNonNull(legacyFixer);
        this.legacyFixer = (Supplier<LegacyTagFixer>)Suppliers.memoize(legacyFixer::get);
    }
    
    @Override
    public final RegionFileStorage moonrise$getRegionStorage() {
        return this.storage;
    }
    
    public boolean isOldChunkAround(final ChunkPos chunkPos, final int radius) {
        return true;
    }
    
    public CompletableFuture<Optional<CompoundTag>> read(final ChunkPos chunkPos) {
        try {
            return CompletableFuture.completedFuture(Optional.ofNullable(this.storage.read(chunkPos)));
        }
        catch (final Throwable throwable) {
            return CompletableFuture.failedFuture(throwable);
        }
    }
    
    public CompletableFuture<Void> write(final ChunkPos chunkPos, final CompoundTag data) {
        return this.write(chunkPos, () -> data);
    }
    
    public CompletableFuture<Void> write(final ChunkPos chunkPos, final Supplier<CompoundTag> data) {
        final Supplier<CompoundTag> guardedPosCheck = () -> {
            final CompoundTag nbt = data.get();
            final boolean chunkStorage = this.dataFixType == DataFixTypes.CHUNK;
            if (chunkStorage && nbt != null && !chunkPos.equals(SerializableChunkData.getChunkCoordinate(nbt))) {
                final String world = (this instanceof ChunkMap) ? ((ChunkMap)this).level.getWorld().getName() : null;
                new IllegalArgumentException("Chunk coordinate and serialized data do not have matching coordinates, trying to serialize coordinate " + String.valueOf(chunkPos) + " but compound says coordinate is " + String.valueOf(SerializableChunkData.getChunkCoordinate(nbt)) + ((world == null) ? " for an unknown world" : /* invokedynamic(!) */ProcyonInvokeDynamicHelper_7.invoke(world)));
                throw;
            }
            else {
                return nbt;
            }
        };
        this.markChunkDone(chunkPos);
        try {
            this.storage.write(chunkPos, guardedPosCheck.get());
            return CompletableFuture.completedFuture((Void)null);
        }
        catch (final Throwable throwable) {
            return CompletableFuture.failedFuture(throwable);
        }
    }
    
    public CompoundTag upgradeChunkTag(CompoundTag tag, final int fallbackVersion, final CompoundTag contextTag, final LevelAccessor levelAccessor) {
        final int dataVersion = NbtUtils.getDataVersion(tag, fallbackVersion);
        if (dataVersion == SharedConstants.getCurrentVersion().dataVersion().version()) {
            return tag;
        }
        try {
            final LegacyTagFixer legacyFixer = this.legacyFixer.get();
            synchronized (legacyFixer) {
                tag = legacyFixer.applyFix(tag);
            }
            boolean stopBelowZero = false;
            final boolean chunkStorage = this.dataFixType == DataFixTypes.CHUNK;
            if (chunkStorage) {
                final boolean belowZeroGenerationInExistingChunks = (levelAccessor != null) ? ((ServerLevel)levelAccessor).spigotConfig.belowZeroGenerationInExistingChunks : SpigotConfig.belowZeroGenerationInExistingChunks;
                if (dataVersion <= 2730 && !belowZeroGenerationInExistingChunks) {
                    stopBelowZero = "full".equals(tag.getCompound("Level").flatMap(l -> l.getString("Status")).orElse(null));
                }
            }
            injectDatafixingContext(tag, contextTag);
            tag = MCDataConverter.convertTag(this.getDataConverterType(), tag, Math.max(this.legacyFixer.get().targetDataVersion(), dataVersion), Version.getCurrentVersion());
            if (stopBelowZero) {
                tag.putString("Status", BuiltInRegistries.CHUNK_STATUS.getKey(ChunkStatus.SPAWN).toString());
            }
            removeDatafixingContext(tag);
            NbtUtils.addCurrentDataVersion(tag);
            return tag;
        }
        catch (final Exception var8) {
            final CrashReport crashReport = CrashReport.forThrowable(var8, "Updated chunk");
            final CrashReportCategory crashReportCategory = crashReport.addCategory("Updated chunk details");
            crashReportCategory.setDetail("Data version", dataVersion);
            throw new ReportedException(crashReport);
        }
    }
    
    private MCDataType getDataConverterType() {
        if (this.dataFixType == DataFixTypes.CHUNK) {
            return MCTypeRegistry.CHUNK;
        }
        if (this.dataFixType == DataFixTypes.ENTITY_CHUNK) {
            return MCTypeRegistry.ENTITY_CHUNK;
        }
        if (this.dataFixType == DataFixTypes.POI_CHUNK) {
            return MCTypeRegistry.POI_CHUNK;
        }
        throw new UnsupportedOperationException("For " + this.dataFixType.name());
    }
    
    public CompoundTag upgradeChunkTag(final CompoundTag tag, final int version) {
        return this.upgradeChunkTag(tag, version, null, null);
    }
    
    public Dynamic<Tag> upgradeChunkTag(final Dynamic<Tag> tag, final int version) {
        return new Dynamic<Tag>(tag.getOps(), this.upgradeChunkTag(tag.getValue(), version, null, null));
    }
    
    public static void injectDatafixingContext(final CompoundTag tag, final CompoundTag contextTag) {
        if (contextTag != null) {
            tag.put("__context", contextTag);
        }
    }
    
    private static void removeDatafixingContext(final CompoundTag tag) {
        tag.remove("__context");
    }
    
    protected void markChunkDone(final ChunkPos chunkPos) {
        final LegacyTagFixer legacyFixer = this.legacyFixer.get();
        synchronized (legacyFixer) {
            legacyFixer.markChunkDone(chunkPos);
        }
    }
    
    public CompletableFuture<Void> synchronize(final boolean flushStorage) {
        try {
            this.storage.flush();
            return CompletableFuture.completedFuture((Void)null);
        }
        catch (final IOException ex) {
            SimpleRegionStorage.LOGGER.error("Failed to flush chunk storage", ex);
            return CompletableFuture.failedFuture(ex);
        }
    }
    
    @Override
    public void close() throws IOException {
        this.storage.close();
    }
    
    public ChunkScanAccess chunkScanner() {
        return (chunkPos, streamTagVisitor) -> {
            try {
                this.storage.scanChunk(chunkPos, streamTagVisitor);
                return CompletableFuture.completedFuture((Void)null);
            }
            catch (final IOException e) {
                throw new RuntimeException(e);
            }
        };
    }
    
    public RegionStorageInfo storageInfo() {
        return this.storage.info();
    }
    
    static {
        LOGGER = LogUtils.getClassLogger();
    }
    
    // This helper class was generated by Procyon to approximate the behavior of an
    // 'invokedynamic' instruction that it doesn't know how to interpret.
    private static final class ProcyonInvokeDynamicHelper_7
    {
        private static final MethodHandles.Lookup LOOKUP = MethodHandles.lookup();
        private static MethodHandle handle;
        private static volatile int fence;
        
        private static MethodHandle handle() {
            final MethodHandle handle = ProcyonInvokeDynamicHelper_7.handle;
            if (handle != null)
                return handle;
            return ProcyonInvokeDynamicHelper_7.ensureHandle();
        }
        
        private static MethodHandle ensureHandle() {
            ProcyonInvokeDynamicHelper_7.fence = 0;
            MethodHandle handle = ProcyonInvokeDynamicHelper_7.handle;
            if (handle == null) {
                MethodHandles.Lookup lookup = ProcyonInvokeDynamicHelper_7.LOOKUP;
                try {
                    handle = ((CallSite)StringConcatFactory.makeConcatWithConstants(lookup, "makeConcatWithConstants", MethodType.methodType(String.class, String.class), " for world: \u0001")).dynamicInvoker();
                }
                catch (Throwable t) {
                    throw new UndeclaredThrowableException(t);
                }
                ProcyonInvokeDynamicHelper_7.fence = 1;
                ProcyonInvokeDynamicHelper_7.handle = handle;
                ProcyonInvokeDynamicHelper_7.fence = 0;
            }
            return handle;
        }
        
        private static String invoke(String p0) {
            try {
                return ProcyonInvokeDynamicHelper_7.handle().invokeExact(p0);
            }
            catch (Throwable t) {
                throw new UndeclaredThrowableException(t);
            }
        }
    }
    
    // This helper class was generated by Procyon to approximate the behavior of an
    // 'invokedynamic' instruction that it doesn't know how to interpret.
    private static final class ProcyonInvokeDynamicHelper_8
    {
        private static final MethodHandles.Lookup LOOKUP = MethodHandles.lookup();
        private static MethodHandle handle;
        private static volatile int fence;
        
        private static MethodHandle handle() {
            final MethodHandle handle = ProcyonInvokeDynamicHelper_8.handle;
            if (handle != null)
                return handle;
            return ProcyonInvokeDynamicHelper_8.ensureHandle();
        }
        
        private static MethodHandle ensureHandle() {
            ProcyonInvokeDynamicHelper_8.fence = 0;
            MethodHandle handle = ProcyonInvokeDynamicHelper_8.handle;
            if (handle == null) {
                MethodHandles.Lookup lookup = ProcyonInvokeDynamicHelper_8.LOOKUP;
                try {
                    handle = ((CallSite)StringConcatFactory.makeConcatWithConstants(lookup, "makeConcatWithConstants", MethodType.methodType(String.class, String.class), " for world: \u0001")).dynamicInvoker();
                }
                catch (Throwable t) {
                    throw new UndeclaredThrowableException(t);
                }
                ProcyonInvokeDynamicHelper_8.fence = 1;
                ProcyonInvokeDynamicHelper_8.handle = handle;
                ProcyonInvokeDynamicHelper_8.fence = 0;
            }
            return handle;
        }
        
        private static String invoke(String p0) {
            try {
                return ProcyonInvokeDynamicHelper_8.handle().invokeExact(p0);
            }
            catch (Throwable t) {
                throw new UndeclaredThrowableException(t);
            }
        }
    }
}
