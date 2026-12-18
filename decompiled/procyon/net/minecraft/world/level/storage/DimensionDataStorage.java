// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage;

import com.mojang.logging.LogUtils;
import java.util.Iterator;
import java.util.List;
import com.google.common.collect.Iterables;
import net.minecraft.util.Mth;
import java.util.ArrayList;
import java.util.concurrent.CompletionStage;
import com.mojang.serialization.Codec;
import java.util.function.Predicate;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import java.util.concurrent.Executor;
import net.minecraft.util.Util;
import com.universeprojects.config.UniverseConfig;
import java.io.IOException;
import net.minecraft.nbt.NbtUtils;
import java.io.DataInput;
import java.io.DataInputStream;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtAccounter;
import java.io.InputStream;
import java.io.PushbackInputStream;
import net.minecraft.util.FastBufferedInputStream;
import java.nio.file.OpenOption;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.resources.RegistryOps;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import com.mojang.serialization.DynamicOps;
import net.minecraft.nbt.NbtOps;
import net.minecraft.SharedConstants;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.util.function.Consumer;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CompletableFuture;
import java.nio.file.Path;
import net.minecraft.core.HolderLookup;
import com.mojang.datafixers.DataFixer;
import net.minecraft.world.level.saveddata.SavedData;
import java.util.Optional;
import net.minecraft.world.level.saveddata.SavedDataType;
import java.util.Map;
import org.slf4j.Logger;

public class DimensionDataStorage implements AutoCloseable
{
    private static final Logger LOGGER;
    public final Map<SavedDataType<?>, Optional<SavedData>> cache;
    private final DataFixer fixerUpper;
    private final HolderLookup.Provider registries;
    private final Path dataFolder;
    private CompletableFuture<?> pendingWriteFuture;
    
    public DimensionDataStorage(final Path dataFolder, final DataFixer fixerUpper, final HolderLookup.Provider registries) {
        this.cache = new ConcurrentHashMap<SavedDataType<?>, Optional<SavedData>>();
        this.pendingWriteFuture = CompletableFuture.completedFuture((Object)null);
        this.fixerUpper = fixerUpper;
        this.dataFolder = dataFolder;
        this.registries = registries;
    }
    
    private Path getDataFile(final String filename) {
        return this.dataFolder.resolve(filename + ".dat");
    }
    
    public <T extends SavedData> T read(final SavedDataType<T> type, final Consumer<T> onRead) {
        final Optional<SavedData> immediate = this.cache.get(type);
        if (immediate != null) {
            return (T)immediate.orElse(null);
        }
        return (T)this.cache.computeIfAbsent(type, key -> {
            final SavedData onDisk = this.readSavedData((SavedDataType<SavedData>)key);
            if (onRead != null) {
                onRead.accept(onDisk);
            }
            return Optional.ofNullable(onDisk);
        }).orElse((Object)null);
    }
    
    public <T extends SavedData> T computeIfAbsent(final SavedDataType<T> type) {
        final Optional<SavedData> immediate = this.cache.get(type);
        if (immediate != null && immediate.isPresent()) {
            return (T)immediate.orElse(null);
        }
        return (T)this.cache.compute(type, (key, valueInMap) -> {
            if (valueInMap != null && valueInMap.isPresent()) {
                return valueInMap;
            }
            else {
                if (valueInMap == null) {
                    final SavedData onDisk = this.readSavedData((SavedDataType<SavedData>)key);
                    if (onDisk != null) {
                        return Optional.of(onDisk);
                    }
                }
                final SavedData newData = key.constructor().get();
                newData.setDirty();
                return Optional.of(newData);
            }
        }).orElse((Object)null);
    }
    
    public <T extends SavedData> T get(final SavedDataType<T> type) {
        final Optional<SavedData> immediate = this.cache.get(type);
        if (immediate != null) {
            return (T)immediate.orElse(null);
        }
        return (T)this.cache.computeIfAbsent((SavedDataType<?>)type, key -> Optional.ofNullable((Object)this.readSavedData((SavedDataType<T>)key))).orElse((Object)null);
    }
    
    private <T extends SavedData> T readSavedData(final SavedDataType<T> type) {
        try {
            final Path dataFile = this.getDataFile(type.id());
            if (Files.exists(dataFile, new LinkOption[0])) {
                final CompoundTag tagFromDisk = this.readTagFromDisk(type.id(), type.dataFixType(), SharedConstants.getCurrentVersion().dataVersion().version());
                final RegistryOps<Tag> registryOps = this.registries.createSerializationContext((DynamicOps<Tag>)NbtOps.INSTANCE);
                return type.codec().parse(registryOps, tagFromDisk.get("data")).resultOrPartial(string -> DimensionDataStorage.LOGGER.error("Failed to parse saved data for '{}': {}", type, string)).orElse(null);
            }
        }
        catch (final Exception var5) {
            DimensionDataStorage.LOGGER.error("Error loading saved data: {}", type, var5);
        }
        return null;
    }
    
    public <T extends SavedData> void set(final SavedDataType<T> type, final T value) {
        value.setDirty();
        this.cache.put(type, (Optional<SavedData>)Optional.of(value));
    }
    
    public CompoundTag readTagFromDisk(final String filename, final DataFixTypes dataFixType, final int version) throws IOException {
        CompoundTag var8;
        try (final InputStream inputStream = Files.newInputStream(this.getDataFile(filename), new OpenOption[0]);
             final PushbackInputStream pushbackInputStream = new PushbackInputStream(new FastBufferedInputStream(inputStream), 2)) {
            CompoundTag compressed;
            if (this.isGzip(pushbackInputStream)) {
                compressed = NbtIo.readCompressed(pushbackInputStream, NbtAccounter.unlimitedHeap());
            }
            else {
                try (final DataInputStream dataInputStream = new DataInputStream(pushbackInputStream)) {
                    compressed = NbtIo.read(dataInputStream);
                }
            }
            final int dataVersion = NbtUtils.getDataVersion(compressed, 1343);
            var8 = dataFixType.update(this.fixerUpper, compressed, dataVersion, version);
        }
        return var8;
    }
    
    private boolean isGzip(final PushbackInputStream inputStream) throws IOException {
        final byte[] bytes = new byte[2];
        boolean flag = false;
        final int i = inputStream.read(bytes, 0, 2);
        if (i == 2) {
            final int i2 = (bytes[1] & 0xFF) << 8 | (bytes[0] & 0xFF);
            if (i2 == 35615) {
                flag = true;
            }
        }
        if (i != 0) {
            inputStream.unread(bytes, 0, i);
        }
        return flag;
    }
    
    public CompletableFuture<?> scheduleSave() {
        final Map<SavedDataType<?>, CompoundTag> map = UniverseConfig.disableWorldDataSaving ? Map.of() : this.collectDirtyTagsToSave();
        if (map.isEmpty()) {
            return CompletableFuture.completedFuture((Object)null);
        }
        final int i = Util.maxAllowedExecutorThreads();
        final int size = map.size();
        return this.pendingWriteFuture = this.pendingWriteFuture.thenCompose(object -> CompletableFuture.allOf((CompletableFuture<?>[])map.entrySet().stream().map(entry -> CompletableFuture.runAsync(() -> this.tryWrite(entry.getKey(), entry.getValue()), Util.DIMENSION_DATA_IO_POOL)).toArray(CompletableFuture[]::new)));
    }
    
    private Map<SavedDataType<?>, CompoundTag> collectDirtyTagsToSave() {
        final Map<SavedDataType<?>, CompoundTag> map = new Object2ObjectArrayMap<SavedDataType<?>, CompoundTag>();
        final RegistryOps<Tag> registryOps = this.registries.createSerializationContext((DynamicOps<Tag>)NbtOps.INSTANCE);
        this.cache.forEach((savedDataType, optional) -> optional.filter(SavedData::isDirty).ifPresent(savedData -> {
            savedData.setDirty(false);
            map.put(savedDataType, this.encodeUnchecked((SavedDataType<SavedData>)savedDataType, savedData, registryOps));
        }));
        return map;
    }
    
    private <T extends SavedData> CompoundTag encodeUnchecked(final SavedDataType<T> type, final SavedData data, final RegistryOps<Tag> ops) {
        final Codec<T> codec = type.codec();
        final CompoundTag compoundTag = new CompoundTag();
        synchronized (data) {
            compoundTag.put("data", codec.encodeStart(ops, data).getOrThrow());
        }
        NbtUtils.addCurrentDataVersion(compoundTag);
        return compoundTag;
    }
    
    private void tryWrite(final SavedDataType<?> type, final CompoundTag tag) {
        final Path dataFile = this.getDataFile(type.id());
        try {
            NbtIo.writeCompressed(tag, dataFile);
        }
        catch (final IOException var5) {
            DimensionDataStorage.LOGGER.error("Could not save data to {}", dataFile.getFileName(), var5);
        }
    }
    
    public void saveAndJoin() {
        this.scheduleSave().join();
    }
    
    @Override
    public void close() {
        this.saveAndJoin();
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
