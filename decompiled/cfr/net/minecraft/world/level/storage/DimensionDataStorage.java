/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage;

import com.google.common.collect.Iterables;
import com.mojang.datafixers.DataFixer;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.universeprojects.config.UniverseConfig;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PushbackInputStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import net.minecraft.SharedConstants;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryOps;
import net.minecraft.util.FastBufferedInputStream;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

public class DimensionDataStorage
implements AutoCloseable {
    private static final Logger LOGGER = LogUtils.getLogger();
    public final Map<SavedDataType<?>, Optional<SavedData>> cache = new ConcurrentHashMap();
    private final DataFixer fixerUpper;
    private final HolderLookup.Provider registries;
    private final Path dataFolder;
    private CompletableFuture<?> pendingWriteFuture = CompletableFuture.completedFuture(null);
    private static transient /* synthetic */ String ObzmEVctkc = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public DimensionDataStorage(Path dataFolder, DataFixer fixerUpper, HolderLookup.Provider registries) {
        this.fixerUpper = fixerUpper;
        this.dataFolder = dataFolder;
        this.registries = registries;
    }

    private Path getDataFile(String filename) {
        return this.dataFolder.resolve(filename + ".dat");
    }

    public <T extends SavedData> @Nullable T read(SavedDataType<T> type, @Nullable Consumer<@Nullable T> onRead) {
        Optional<SavedData> immediate = this.cache.get(type);
        if (immediate != null) {
            return (T)((SavedData)immediate.orElse(null));
        }
        return (T)((SavedData)this.cache.computeIfAbsent(type, key -> {
            Object onDisk = this.readSavedData((SavedDataType)key);
            if (onRead != null) {
                onRead.accept(onDisk);
            }
            return Optional.ofNullable(onDisk);
        }).orElse(null));
    }

    public <T extends SavedData> T computeIfAbsent(SavedDataType<T> type) {
        Optional<SavedData> immediate = this.cache.get(type);
        if (immediate != null && immediate.isPresent()) {
            return (T)((SavedData)immediate.orElse(null));
        }
        return (T)((SavedData)this.cache.compute(type, (key, valueInMap) -> {
            Object onDisk;
            if (valueInMap != null && valueInMap.isPresent()) {
                return valueInMap;
            }
            if (valueInMap == null && (onDisk = this.readSavedData((SavedDataType)key)) != null) {
                return Optional.of(onDisk);
            }
            SavedData newData = (SavedData)key.constructor().get();
            newData.setDirty();
            return Optional.of(newData);
        }).orElse(null));
    }

    public <T extends SavedData> @Nullable T get(SavedDataType<T> type) {
        Optional<SavedData> immediate = this.cache.get(type);
        if (immediate != null) {
            return (T)((SavedData)immediate.orElse(null));
        }
        return (T)((SavedData)this.cache.computeIfAbsent(type, key -> Optional.ofNullable(this.readSavedData((SavedDataType)key))).orElse(null));
    }

    private <T extends SavedData> @Nullable T readSavedData(SavedDataType<T> type) {
        try {
            Path dataFile = this.getDataFile(type.id());
            if (Files.exists(dataFile, new LinkOption[0])) {
                CompoundTag tagFromDisk = this.readTagFromDisk(type.id(), type.dataFixType(), SharedConstants.getCurrentVersion().dataVersion().version());
                RegistryOps<Tag> registryOps = this.registries.createSerializationContext(NbtOps.INSTANCE);
                return (T)((SavedData)type.codec().parse(registryOps, tagFromDisk.get("data")).resultOrPartial(string -> LOGGER.error("Failed to parse saved data for '{}': {}", (Object)type, string)).orElse(null));
            }
        }
        catch (Exception var5) {
            LOGGER.error("Error loading saved data: {}", (Object)type, (Object)var5);
        }
        return null;
    }

    public <T extends SavedData> void set(SavedDataType<T> type, T value) {
        value.setDirty();
        this.cache.put(type, Optional.of(value));
    }

    public CompoundTag readTagFromDisk(String filename, DataFixTypes dataFixType, int version) throws IOException {
        CompoundTag var8;
        try (InputStream inputStream = Files.newInputStream(this.getDataFile(filename), new OpenOption[0]);
             PushbackInputStream pushbackInputStream = new PushbackInputStream(new FastBufferedInputStream(inputStream), 2);){
            CompoundTag compressed;
            if (this.isGzip(pushbackInputStream)) {
                compressed = NbtIo.readCompressed(pushbackInputStream, NbtAccounter.unlimitedHeap());
            } else {
                try (DataInputStream dataInputStream = new DataInputStream(pushbackInputStream);){
                    compressed = NbtIo.read(dataInputStream);
                }
            }
            int dataVersion = NbtUtils.getDataVersion(compressed, 1343);
            var8 = dataFixType.update(this.fixerUpper, compressed, dataVersion, version);
        }
        return var8;
    }

    private boolean isGzip(PushbackInputStream inputStream) throws IOException {
        int i1;
        byte[] bytes = new byte[2];
        boolean flag = false;
        int i = inputStream.read(bytes, 0, 2);
        if (i == 2 && (i1 = (bytes[1] & 0xFF) << 8 | bytes[0] & 0xFF) == 35615) {
            flag = true;
        }
        if (i != 0) {
            inputStream.unread(bytes, 0, i);
        }
        return flag;
    }

    public CompletableFuture<?> scheduleSave() {
        Map<Object, Object> map;
        Map<Object, Object> map2 = map = UniverseConfig.disableWorldDataSaving ? Map.of() : this.collectDirtyTagsToSave();
        if (map.isEmpty()) {
            return CompletableFuture.completedFuture(null);
        }
        int i = Util.maxAllowedExecutorThreads();
        int size = map.size();
        this.pendingWriteFuture = this.pendingWriteFuture.thenCompose(object -> CompletableFuture.allOf((CompletableFuture[])map.entrySet().stream().map(entry -> CompletableFuture.runAsync(() -> this.tryWrite((SavedDataType)entry.getKey(), (CompoundTag)entry.getValue()), Util.DIMENSION_DATA_IO_POOL)).toArray(CompletableFuture[]::new)));
        return this.pendingWriteFuture;
    }

    private Map<SavedDataType<?>, CompoundTag> collectDirtyTagsToSave() {
        Object2ObjectArrayMap map = new Object2ObjectArrayMap();
        RegistryOps<Tag> registryOps = this.registries.createSerializationContext(NbtOps.INSTANCE);
        this.cache.forEach((savedDataType, optional) -> optional.filter(SavedData::isDirty).ifPresent(savedData -> {
            savedData.setDirty(false);
            map.put((SavedDataType<?>)savedDataType, this.encodeUnchecked((SavedDataType)savedDataType, (SavedData)savedData, registryOps));
        }));
        return map;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private <T extends SavedData> CompoundTag encodeUnchecked(SavedDataType<T> type, SavedData data, RegistryOps<Tag> ops) {
        Codec<Tag> codec = type.codec();
        CompoundTag compoundTag = new CompoundTag();
        SavedData savedData = data;
        synchronized (savedData) {
            compoundTag.put("data", codec.encodeStart(ops, (Tag)((Object)data)).getOrThrow());
        }
        NbtUtils.addCurrentDataVersion(compoundTag);
        return compoundTag;
    }

    private void tryWrite(SavedDataType<?> type, CompoundTag tag) {
        Path dataFile = this.getDataFile(type.id());
        try {
            NbtIo.writeCompressed(tag, dataFile);
        }
        catch (IOException var5) {
            LOGGER.error("Could not save data to {}", (Object)dataFile.getFileName(), (Object)var5);
        }
    }

    public void saveAndJoin() {
        this.scheduleSave().join();
    }

    @Override
    public void close() {
        this.saveAndJoin();
    }

    private /* synthetic */ CompletionStage lambda$scheduleSave$6(int i, int size, Map map, Object object) {
        ArrayList<CompletableFuture<Void>> list = new ArrayList<CompletableFuture<Void>>(i);
        int i1 = Mth.positiveCeilDiv(size, i);
        for (List list1 : Iterables.partition(map.entrySet(), i1)) {
            list.add(CompletableFuture.runAsync(() -> {
                for (Map.Entry entry : list1) {
                    this.tryWrite((SavedDataType)entry.getKey(), (CompoundTag)entry.getValue());
                }
            }, Util.ioPool()));
        }
        return CompletableFuture.allOf((CompletableFuture[])list.toArray(CompletableFuture[]::new));
    }
}

