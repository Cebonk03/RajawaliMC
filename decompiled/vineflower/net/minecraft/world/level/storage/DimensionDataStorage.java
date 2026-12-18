package net.minecraft.world.level.storage;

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
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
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
import net.minecraft.util.Util;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

public class DimensionDataStorage implements AutoCloseable {
   private static final Logger LOGGER = LogUtils.getLogger();
   public final Map<SavedDataType<?>, Optional<SavedData>> cache = new ConcurrentHashMap<>();
   private final DataFixer fixerUpper;
   private final HolderLookup.Provider registries;
   private final Path dataFolder;
   private CompletableFuture<?> pendingWriteFuture = CompletableFuture.completedFuture(null);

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
      return (T)(immediate != null ? immediate.orElse(null) : this.cache.computeIfAbsent(type, key -> {
         SavedData onDisk = this.readSavedData((SavedDataType<SavedData>)key);
         if (onRead != null) {
            onRead.accept((T)onDisk);
         }

         return Optional.ofNullable(onDisk);
      }).orElse(null));
   }

   public <T extends SavedData> T computeIfAbsent(SavedDataType<T> type) {
      Optional<SavedData> immediate = this.cache.get(type);
      return (T)(immediate != null && immediate.isPresent() ? immediate.orElse(null) : this.cache.compute(type, (key, valueInMap) -> {
         if (valueInMap != null && valueInMap.isPresent()) {
            return valueInMap;
         }

         if (valueInMap == null) {
            SavedData onDisk = this.readSavedData((SavedDataType<SavedData>)key);
            if (onDisk != null) {
               return Optional.of(onDisk);
            }
         }

         SavedData newData = (SavedData)key.constructor().get();
         newData.setDirty();
         return Optional.of(newData);
      }).orElse(null));
   }

   public <T extends SavedData> @Nullable T get(SavedDataType<T> type) {
      Optional<SavedData> immediate = this.cache.get(type);
      return (T)(immediate != null
         ? immediate.orElse(null)
         : this.cache.computeIfAbsent(type, key -> Optional.ofNullable(this.readSavedData((SavedDataType<SavedData>)key))).orElse(null));
   }

   private <T extends SavedData> @Nullable T readSavedData(SavedDataType<T> type) {
      try {
         Path dataFile = this.getDataFile(type.id());
         if (Files.exists(dataFile)) {
            CompoundTag tagFromDisk = this.readTagFromDisk(type.id(), type.dataFixType(), SharedConstants.getCurrentVersion().dataVersion().version());
            RegistryOps<Tag> registryOps = this.registries.createSerializationContext(NbtOps.INSTANCE);
            return type.codec()
               .parse(registryOps, tagFromDisk.get("data"))
               .resultOrPartial(string -> LOGGER.error("Failed to parse saved data for '{}': {}", type, string))
               .orElse(null);
         }
      } catch (Exception var5) {
         LOGGER.error("Error loading saved data: {}", type, var5);
      }

      return null;
   }

   public <T extends SavedData> void set(SavedDataType<T> type, T value) {
      value.setDirty();
      this.cache.put(type, Optional.of(value));
   }

   public CompoundTag readTagFromDisk(String filename, DataFixTypes dataFixType, int version) throws IOException {
      try (
         InputStream inputStream = Files.newInputStream(this.getDataFile(filename));
         PushbackInputStream pushbackInputStream = new PushbackInputStream(new FastBufferedInputStream(inputStream), 2);
      ) {
         CompoundTag compressed;
         if (this.isGzip(pushbackInputStream)) {
            compressed = NbtIo.readCompressed(pushbackInputStream, NbtAccounter.unlimitedHeap());
         } else {
            try (DataInputStream dataInputStream = new DataInputStream(pushbackInputStream)) {
               compressed = NbtIo.read(dataInputStream);
            }
         }

         int dataVersion = NbtUtils.getDataVersion(compressed, 1343);
         return dataFixType.update(this.fixerUpper, compressed, dataVersion, version);
      }
   }

   private boolean isGzip(PushbackInputStream inputStream) throws IOException {
      byte[] bytes = new byte[2];
      boolean flag = false;
      int i = inputStream.read(bytes, 0, 2);
      if (i == 2) {
         int i1 = (bytes[1] & 255) << 8 | bytes[0] & 255;
         if (i1 == 35615) {
            flag = true;
         }
      }

      if (i != 0) {
         inputStream.unread(bytes, 0, i);
      }

      return flag;
   }

   public CompletableFuture<?> scheduleSave() {
      Map<SavedDataType<?>, CompoundTag> map = UniverseConfig.disableWorldDataSaving ? Map.of() : this.collectDirtyTagsToSave();
      if (map.isEmpty()) {
         return CompletableFuture.completedFuture(null);
      }

      int i = Util.maxAllowedExecutorThreads();
      int size = map.size();
      this.pendingWriteFuture = this.pendingWriteFuture
         .thenCompose(
            object -> CompletableFuture.allOf(
               map.entrySet()
                  .stream()
                  .map(entry -> CompletableFuture.runAsync(() -> this.tryWrite(entry.getKey(), entry.getValue()), Util.DIMENSION_DATA_IO_POOL))
                  .toArray(CompletableFuture[]::new)
            )
         );
      return this.pendingWriteFuture;
   }

   private Map<SavedDataType<?>, CompoundTag> collectDirtyTagsToSave() {
      Map<SavedDataType<?>, CompoundTag> map = new Object2ObjectArrayMap<>();
      RegistryOps<Tag> registryOps = this.registries.createSerializationContext(NbtOps.INSTANCE);
      this.cache.forEach((savedDataType, optional) -> optional.filter(SavedData::isDirty).ifPresent(savedData -> {
         savedData.setDirty(false);
         map.put(savedDataType, this.encodeUnchecked(savedDataType, savedData, registryOps));
      }));
      return map;
   }

   private <T extends SavedData> CompoundTag encodeUnchecked(SavedDataType<T> type, SavedData data, RegistryOps<Tag> ops) {
      Codec<T> codec = type.codec();
      CompoundTag compoundTag = new CompoundTag();
      synchronized (data) {
         compoundTag.put("data", codec.encodeStart(ops, (T)data).getOrThrow());
      }

      NbtUtils.addCurrentDataVersion(compoundTag);
      return compoundTag;
   }

   private void tryWrite(SavedDataType<?> type, CompoundTag tag) {
      Path dataFile = this.getDataFile(type.id());

      try {
         NbtIo.writeCompressed(tag, dataFile);
      } catch (IOException var5) {
         LOGGER.error("Could not save data to {}", dataFile.getFileName(), var5);
      }
   }

   public void saveAndJoin() {
      this.scheduleSave().join();
   }

   @Override
   public void close() {
      this.saveAndJoin();
   }
}
