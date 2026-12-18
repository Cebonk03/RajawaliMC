// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage;

import com.mojang.logging.LogUtils;
import ca.spottedleaf.dataconverter.minecraft.MCDataConverter;
import ca.spottedleaf.dataconverter.minecraft.util.Version;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.core.UUIDUtil;
import org.bukkit.Bukkit;
import java.util.Optional;
import java.nio.file.StandardCopyOption;
import java.nio.file.CopyOption;
import java.nio.file.LinkOption;
import java.time.ZonedDateTime;
import net.minecraft.server.players.NameAndId;
import java.lang.management.ThreadInfo;
import java.lang.management.ThreadMXBean;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.ExecutionException;
import java.lang.management.ManagementFactory;
import java.util.concurrent.TimeUnit;
import java.nio.file.Path;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.util.Util;
import org.apache.commons.io.FileUtils;
import java.nio.file.Files;
import java.nio.file.attribute.FileAttribute;
import com.universeprojects.util.thread.Threads;
import java.io.OutputStream;
import net.minecraft.nbt.NbtIo;
import it.unimi.dsi.fastutil.io.FastByteArrayOutputStream;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.HolderLookup;
import net.minecraft.util.ProblemReporter;
import org.spigotmc.SpigotConfig;
import net.minecraft.world.entity.player.Player;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.concurrent.Future;
import java.util.UUID;
import java.util.Map;
import com.mojang.datafixers.DataFixer;
import java.io.File;
import org.slf4j.Logger;

public class PlayerDataStorage
{
    private static final Logger LOGGER;
    private final File playerDir;
    protected final DataFixer fixerUpper;
    private final Map<UUID, Future<?>> savingLocks;
    
    public PlayerDataStorage(final LevelStorageSource.LevelStorageAccess levelStorageAccess, final DataFixer fixerUpper) {
        this.savingLocks = new Object2ObjectOpenHashMap<UUID, Future<?>>();
        this.fixerUpper = fixerUpper;
        (this.playerDir = levelStorageAccess.getLevelPath(LevelResource.PLAYER_DATA_DIR).toFile()).mkdirs();
    }
    
    public void save(final Player player) {
        if (SpigotConfig.disablePlayerDataSaving) {
            return;
        }
        CompoundTag compoundTag;
        try (final ProblemReporter.ScopedCollector scopedCollector = new ProblemReporter.ScopedCollector(player.problemPath(), PlayerDataStorage.LOGGER)) {
            final TagValueOutput tagValueOutput = TagValueOutput.createWithContext(scopedCollector, player.registryAccess());
            player.saveWithoutId(tagValueOutput);
            compoundTag = tagValueOutput.buildResult();
        }
        catch (final Exception var11) {
            PlayerDataStorage.LOGGER.warn("Failed to save player data for {}", player.getPlainTextName(), var11);
            return;
        }
        this.save(player.getPlainTextName(), player.getUUID(), player.getStringUUID(), compoundTag);
    }
    
    public void save(final String playerName, final UUID uniqueId, final String stringId, final CompoundTag compoundTag) {
        final FastByteArrayOutputStream nbtBytes = new FastByteArrayOutputStream(65536);
        try {
            NbtIo.writeCompressed(compoundTag, nbtBytes);
        }
        catch (final Exception exception) {
            PlayerDataStorage.LOGGER.warn("Failed to encode player data for {}", stringId, exception);
        }
        this.markAsSaving(uniqueId, playerName);
        synchronized (this) {
            Threads.submit(Threads.IO_EXECUTOR, () -> {
                try {
                    final Path path = this.playerDir.toPath();
                    final Path path2 = Files.createTempFile(path, stringId, ".dat", (FileAttribute<?>[])new FileAttribute[0]);
                    FileUtils.writeByteArrayToFile(path2.toFile(), nbtBytes.array, 0, nbtBytes.length, false);
                    final Path path3 = path.resolve(stringId + ".dat");
                    final Path path4 = path.resolve(stringId + ".dat_old");
                    Util.safeReplaceFile(path3, path2, path4);
                }
                catch (final Exception var7) {
                    PlayerDataStorage.LOGGER.warn("Failed to save player data for {}", playerName, var7);
                    synchronized (this) {
                        this.savingLocks.remove(uniqueId);
                    }
                }
                finally {
                    synchronized (this) {
                        this.savingLocks.remove(uniqueId);
                    }
                }
            }, UniverseConfig.enableAsynchronousDataSaving).ifPresent(future -> this.savingLocks.put(uniqueId, future));
        }
    }
    
    private void markAsSaving(final UUID uniqueId, final String playerName) {
        final Future<?> future;
        synchronized (this) {
            future = this.savingLocks.get(uniqueId);
        }
        if (future == null) {
            return;
        }
        while (true) {
            try {
                future.get(10000L, TimeUnit.MILLISECONDS);
            }
            catch (final InterruptedException ex) {}
            catch (final ExecutionException | TimeoutException exception) {
                PlayerDataStorage.LOGGER.warn("Failed to save player data for {}", playerName, exception);
                final ThreadMXBean threadMXBean = ManagementFactory.getThreadMXBean();
                for (final ThreadInfo threadInfo : threadMXBean.dumpAllThreads(true, true)) {
                    if (threadInfo.getThreadName().equals("universe-io-thread")) {
                        PlayerDataStorage.LOGGER.warn(threadInfo.toString());
                        break;
                    }
                }
                future.cancel(true);
            }
            finally {
                this.savingLocks.remove(uniqueId);
            }
        }
    }
    
    private void backup(final NameAndId nameAndId, final String suffix) {
        final Path path = this.playerDir.toPath();
        final String string = nameAndId.id().toString();
        final Path path2 = path.resolve(string + suffix);
        final Path path3 = path.resolve(string + "_corrupted_" + ZonedDateTime.now().format(FileNameDateFormatter.FORMATTER) + suffix);
        if (Files.isRegularFile(path2, new LinkOption[0])) {
            try {
                Files.copy(path2, path3, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.COPY_ATTRIBUTES);
            }
            catch (final Exception var8) {
                PlayerDataStorage.LOGGER.warn("Failed to copy the player.dat file for {}", nameAndId.name(), var8);
            }
        }
    }
    
    private Optional<CompoundTag> load(final NameAndId nameAndId, final String suffix) {
        this.markAsSaving(nameAndId.id(), nameAndId.name());
        File file = new File(this.playerDir, String.valueOf(nameAndId.id()) + suffix);
        boolean usingWrongFile = false;
        if (Bukkit.getOnlineMode() && !file.exists()) {
            file = new File(this.playerDir, String.valueOf(UUIDUtil.createOfflinePlayerUUID(nameAndId.name())) + suffix);
            if (file.exists()) {
                usingWrongFile = true;
                PlayerDataStorage.LOGGER.warn("Using offline mode UUID file for player {} as it is the only copy we can find.", nameAndId.name());
            }
        }
        if (file.exists() && file.isFile()) {
            try {
                final Optional<CompoundTag> optional = Optional.of(NbtIo.readCompressed(file.toPath(), NbtAccounter.unlimitedHeap()));
                if (usingWrongFile) {
                    file.renameTo(new File(file.getPath() + ".offline-read"));
                }
                return optional;
            }
            catch (final Exception var5) {
                PlayerDataStorage.LOGGER.warn("Failed to load player data for {}", nameAndId.name());
            }
        }
        return Optional.empty();
    }
    
    public Optional<CompoundTag> load(final NameAndId nameAndId) {
        final Optional<CompoundTag> optional = this.load(nameAndId, ".dat");
        if (optional.isEmpty()) {
            this.backup(nameAndId, ".dat");
        }
        return optional.or(() -> this.load(nameAndId, ".dat_old")).map(compoundTag -> {
            final int dataVersion = NbtUtils.getDataVersion(compoundTag);
            return MCDataConverter.convertTag(MCTypeRegistry.PLAYER, compoundTag, dataVersion, Version.getCurrentVersion());
        });
    }
    
    public File getPlayerDir() {
        return this.playerDir;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
