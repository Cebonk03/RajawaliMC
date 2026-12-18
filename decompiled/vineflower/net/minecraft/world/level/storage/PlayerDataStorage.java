package net.minecraft.world.level.storage;

import ca.spottedleaf.dataconverter.minecraft.MCDataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.minecraft.util.Version;
import com.mojang.datafixers.DataFixer;
import com.mojang.logging.LogUtils;
import com.universeprojects.config.UniverseConfig;
import com.universeprojects.util.thread.Threads;
import it.unimi.dsi.fastutil.io.FastByteArrayOutputStream;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.io.File;
import java.lang.management.ManagementFactory;
import java.lang.management.ThreadInfo;
import java.lang.management.ThreadMXBean;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.ZonedDateTime;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.players.NameAndId;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.Util;
import net.minecraft.world.entity.player.Player;
import org.apache.commons.io.FileUtils;
import org.bukkit.Bukkit;
import org.slf4j.Logger;
import org.spigotmc.SpigotConfig;

public class PlayerDataStorage {
   private static final Logger LOGGER = LogUtils.getLogger();
   private final File playerDir;
   protected final DataFixer fixerUpper;
   private final Map<UUID, Future<?>> savingLocks = new Object2ObjectOpenHashMap<>();

   public PlayerDataStorage(LevelStorageSource.LevelStorageAccess levelStorageAccess, DataFixer fixerUpper) {
      this.fixerUpper = fixerUpper;
      this.playerDir = levelStorageAccess.getLevelPath(LevelResource.PLAYER_DATA_DIR).toFile();
      this.playerDir.mkdirs();
   }

   public void save(Player player) {
      if (!SpigotConfig.disablePlayerDataSaving) {
         CompoundTag compoundTag;
         try (ProblemReporter.ScopedCollector scopedCollector = new ProblemReporter.ScopedCollector(player.problemPath(), LOGGER)) {
            TagValueOutput tagValueOutput = TagValueOutput.createWithContext(scopedCollector, player.registryAccess());
            player.saveWithoutId(tagValueOutput);
            compoundTag = tagValueOutput.buildResult();
         } catch (Exception var11) {
            LOGGER.warn("Failed to save player data for {}", player.getPlainTextName(), var11);
            return;
         }

         this.save(player.getPlainTextName(), player.getUUID(), player.getStringUUID(), compoundTag);
      }
   }

   public void save(String playerName, UUID uniqueId, String stringId, CompoundTag compoundTag) {
      FastByteArrayOutputStream nbtBytes = new FastByteArrayOutputStream(65536);

      try {
         NbtIo.writeCompressed(compoundTag, nbtBytes);
      } catch (Exception exception) {
         LOGGER.warn("Failed to encode player data for {}", stringId, exception);
      }

      this.markAsSaving(uniqueId, playerName);
      synchronized (this) {
         Threads.submit(Threads.IO_EXECUTOR, () -> {
            try {
               Path path = this.playerDir.toPath();
               Path path1 = Files.createTempFile(path, stringId + "-", ".dat");
               FileUtils.writeByteArrayToFile(path1.toFile(), nbtBytes.array, 0, nbtBytes.length, false);
               Path path2 = path.resolve(stringId + ".dat");
               Path path3 = path.resolve(stringId + ".dat_old");
               Util.safeReplaceFile(path2, path1, path3);
            } catch (Exception var7) {
               LOGGER.warn("Failed to save player data for {}", playerName, var7);
            } finally {
               synchronized (this) {
                  this.savingLocks.remove(uniqueId);
               }
            }
         }, UniverseConfig.enableAsynchronousDataSaving).ifPresent(future -> this.savingLocks.put(uniqueId, (Future<?>)future));
      }
   }

   private void markAsSaving(UUID uniqueId, String playerName) {
      Future<?> future;
      synchronized (this) {
         future = this.savingLocks.get(uniqueId);
      }

      if (future != null) {
         while (true) {
            try {
               future.get(10000L, TimeUnit.MILLISECONDS);
               break;
            } catch (InterruptedException var16) {
            } catch (ExecutionException | TimeoutException exception) {
               LOGGER.warn("Failed to save player data for {}", playerName, exception);
               ThreadMXBean threadMXBean = ManagementFactory.getThreadMXBean();

               for (ThreadInfo threadInfo : threadMXBean.dumpAllThreads(true, true)) {
                  if (threadInfo.getThreadName().equals("universe-io-thread")) {
                     LOGGER.warn(threadInfo.toString());
                     break;
                  }
               }

               future.cancel(true);
               break;
            } finally {
               this.savingLocks.remove(uniqueId);
            }
         }
      }
   }

   private void backup(NameAndId nameAndId, String suffix) {
      Path path = this.playerDir.toPath();
      String string = nameAndId.id().toString();
      Path path1 = path.resolve(string + suffix);
      Path path2 = path.resolve(string + "_corrupted_" + ZonedDateTime.now().format(FileNameDateFormatter.FORMATTER) + suffix);
      if (Files.isRegularFile(path1)) {
         try {
            Files.copy(path1, path2, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.COPY_ATTRIBUTES);
         } catch (Exception var8) {
            LOGGER.warn("Failed to copy the player.dat file for {}", nameAndId.name(), var8);
         }
      }
   }

   private Optional<CompoundTag> load(NameAndId nameAndId, String suffix) {
      this.markAsSaving(nameAndId.id(), nameAndId.name());
      File file = new File(this.playerDir, nameAndId.id() + suffix);
      boolean usingWrongFile = false;
      if (Bukkit.getOnlineMode() && !file.exists()) {
         file = new File(this.playerDir, UUIDUtil.createOfflinePlayerUUID(nameAndId.name()) + suffix);
         if (file.exists()) {
            usingWrongFile = true;
            LOGGER.warn("Using offline mode UUID file for player {} as it is the only copy we can find.", nameAndId.name());
         }
      }

      if (file.exists() && file.isFile()) {
         try {
            Optional<CompoundTag> optional = Optional.of(NbtIo.readCompressed(file.toPath(), NbtAccounter.unlimitedHeap()));
            if (usingWrongFile) {
               file.renameTo(new File(file.getPath() + ".offline-read"));
            }

            return optional;
         } catch (Exception var5) {
            LOGGER.warn("Failed to load player data for {}", nameAndId.name());
         }
      }

      return Optional.empty();
   }

   public Optional<CompoundTag> load(NameAndId nameAndId) {
      Optional<CompoundTag> optional = this.load(nameAndId, ".dat");
      if (optional.isEmpty()) {
         this.backup(nameAndId, ".dat");
      }

      return optional.or(() -> this.load(nameAndId, ".dat_old")).map(compoundTag -> {
         int dataVersion = NbtUtils.getDataVersion(compoundTag);
         return MCDataConverter.convertTag(MCTypeRegistry.PLAYER, compoundTag, dataVersion, Version.getCurrentVersion());
      });
   }

   public File getPlayerDir() {
      return this.playerDir;
   }
}
