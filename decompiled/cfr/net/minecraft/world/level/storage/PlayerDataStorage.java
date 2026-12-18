/*
 * Decompiled with CFR 0.152.
 */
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
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileAttribute;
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
import net.minecraft.world.level.storage.FileNameDateFormatter;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.TagValueOutput;
import org.apache.commons.io.FileUtils;
import org.bukkit.Bukkit;
import org.slf4j.Logger;
import org.spigotmc.SpigotConfig;

public class PlayerDataStorage {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final File playerDir;
    protected final DataFixer fixerUpper;
    private final Map<UUID, Future<?>> savingLocks = new Object2ObjectOpenHashMap();
    private static transient /* synthetic */ String YsENjXEDDI = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public PlayerDataStorage(LevelStorageSource.LevelStorageAccess levelStorageAccess, DataFixer fixerUpper) {
        this.fixerUpper = fixerUpper;
        this.playerDir = levelStorageAccess.getLevelPath(LevelResource.PLAYER_DATA_DIR).toFile();
        this.playerDir.mkdirs();
    }

    public void save(Player player) {
        CompoundTag compoundTag;
        if (SpigotConfig.disablePlayerDataSaving) {
            return;
        }
        try (ProblemReporter.ScopedCollector scopedCollector = new ProblemReporter.ScopedCollector(player.problemPath(), LOGGER);){
            TagValueOutput tagValueOutput = TagValueOutput.createWithContext(scopedCollector, player.registryAccess());
            player.saveWithoutId(tagValueOutput);
            compoundTag = tagValueOutput.buildResult();
        }
        catch (Exception var11) {
            LOGGER.warn("Failed to save player data for {}", (Object)player.getPlainTextName(), (Object)var11);
            return;
        }
        this.save(player.getPlainTextName(), player.getUUID(), player.getStringUUID(), compoundTag);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void save(String playerName, UUID uniqueId, String stringId, CompoundTag compoundTag) {
        FastByteArrayOutputStream nbtBytes = new FastByteArrayOutputStream(65536);
        try {
            NbtIo.writeCompressed(compoundTag, nbtBytes);
        }
        catch (Exception exception) {
            LOGGER.warn("Failed to encode player data for {}", (Object)stringId, (Object)exception);
        }
        this.markAsSaving(uniqueId, playerName);
        PlayerDataStorage playerDataStorage = this;
        synchronized (playerDataStorage) {
            Threads.submit(Threads.IO_EXECUTOR, () -> {
                try {
                    Path path = this.playerDir.toPath();
                    Path path1 = Files.createTempFile(path, stringId + "-", ".dat", new FileAttribute[0]);
                    FileUtils.writeByteArrayToFile(path1.toFile(), nbtBytes.array, 0, nbtBytes.length, false);
                    Path path2 = path.resolve(stringId + ".dat");
                    Path path3 = path.resolve(stringId + ".dat_old");
                    Util.safeReplaceFile(path2, path1, path3);
                }
                catch (Exception var7) {
                    LOGGER.warn("Failed to save player data for {}", (Object)playerName, (Object)var7);
                }
                finally {
                    PlayerDataStorage playerDataStorage = this;
                    synchronized (playerDataStorage) {
                        this.savingLocks.remove(uniqueId);
                    }
                }
            }, UniverseConfig.enableAsynchronousDataSaving).ifPresent(future -> this.savingLocks.put(uniqueId, (Future<?>)future));
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Loose catch block
     */
    private void markAsSaving(UUID uniqueId, String playerName) {
        Future<?> future;
        PlayerDataStorage playerDataStorage = this;
        synchronized (playerDataStorage) {
            future = this.savingLocks.get(uniqueId);
        }
        if (future == null) {
            return;
        }
        while (true) {
            try {
                future.get(10000L, TimeUnit.MILLISECONDS);
                break;
            }
            catch (InterruptedException interruptedException) {}
            continue;
            catch (ExecutionException | TimeoutException exception) {
                LOGGER.warn("Failed to save player data for {}", (Object)playerName, (Object)exception);
                ThreadMXBean threadMXBean = ManagementFactory.getThreadMXBean();
                for (ThreadInfo threadInfo : threadMXBean.dumpAllThreads(true, true)) {
                    if (!threadInfo.getThreadName().equals("universe-io-thread")) continue;
                    LOGGER.warn(threadInfo.toString());
                    break;
                }
                future.cancel(true);
                break;
            }
            finally {
                this.savingLocks.remove(uniqueId);
                continue;
            }
            break;
        }
    }

    private void backup(NameAndId nameAndId, String suffix) {
        Path path = this.playerDir.toPath();
        String string = nameAndId.id().toString();
        Path path1 = path.resolve(string + suffix);
        Path path2 = path.resolve(string + "_corrupted_" + ZonedDateTime.now().format(FileNameDateFormatter.FORMATTER) + suffix);
        if (Files.isRegularFile(path1, new LinkOption[0])) {
            try {
                Files.copy(path1, path2, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.COPY_ATTRIBUTES);
            }
            catch (Exception var8) {
                LOGGER.warn("Failed to copy the player.dat file for {}", (Object)nameAndId.name(), (Object)var8);
            }
        }
    }

    private Optional<CompoundTag> load(NameAndId nameAndId, String suffix) {
        this.markAsSaving(nameAndId.id(), nameAndId.name());
        File file = new File(this.playerDir, String.valueOf(nameAndId.id()) + suffix);
        boolean usingWrongFile = false;
        if (Bukkit.getOnlineMode() && !file.exists() && (file = new File(this.playerDir, String.valueOf(UUIDUtil.createOfflinePlayerUUID(nameAndId.name())) + suffix)).exists()) {
            usingWrongFile = true;
            LOGGER.warn("Using offline mode UUID file for player {} as it is the only copy we can find.", (Object)nameAndId.name());
        }
        if (file.exists() && file.isFile()) {
            try {
                Optional<CompoundTag> optional = Optional.of(NbtIo.readCompressed(file.toPath(), NbtAccounter.unlimitedHeap()));
                if (usingWrongFile) {
                    file.renameTo(new File(file.getPath() + ".offline-read"));
                }
                return optional;
            }
            catch (Exception var5) {
                LOGGER.warn("Failed to load player data for {}", (Object)nameAndId.name());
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

