// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.world;

import com.mojang.logging.LogUtils;
import net.minecraft.world.level.storage.LevelSummary;
import net.minecraft.nbt.ReportedNbtException;
import net.minecraft.nbt.NbtException;
import com.mojang.serialization.Dynamic;
import java.util.Iterator;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.level.storage.WorldData;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.server.Main;
import net.minecraft.server.dedicated.DedicatedServer;
import net.minecraft.world.level.storage.PrimaryLevelData;
import net.minecraft.world.level.validation.ContentValidationException;
import java.io.IOException;
import org.apache.commons.io.FileUtils;
import com.google.common.io.Files;
import net.minecraft.world.level.storage.LevelStorageSource;
import java.io.File;
import java.util.Locale;
import org.bukkit.World;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.dimension.LevelStem;
import org.slf4j.Logger;
import net.minecraft.server.MinecraftServer;

record PaperWorldLoader(MinecraftServer server, String levelId) {
    private static final Logger LOGGER;
    
    public static PaperWorldLoader create(final MinecraftServer server, final String levelId) {
        return new PaperWorldLoader(server, levelId);
    }
    
    private WorldLoadingInfo getWorldInfo(final String levelId, final LevelStem stem) {
        final ResourceKey<LevelStem> stemKey = this.server.registryAccess().lookupOrThrow((ResourceKey<? extends Registry<? extends LevelStem>>)Registries.LEVEL_STEM).getResourceKey(stem).orElseThrow();
        int dimension = 0;
        boolean enabled = true;
        if (stemKey == LevelStem.NETHER) {
            dimension = -1;
            enabled = this.server.server.getAllowNether();
        }
        else if (stemKey == LevelStem.END) {
            dimension = 1;
            enabled = this.server.server.getAllowEnd();
        }
        else if (stemKey != LevelStem.OVERWORLD) {
            dimension = -999;
        }
        final String worldType = (dimension == -999) ? (stemKey.identifier().getNamespace() + "_" + stemKey.identifier().getPath()) : World.Environment.getEnvironment(dimension).toString().toLowerCase(Locale.ROOT);
        final String name = (stemKey == LevelStem.OVERWORLD) ? levelId : (levelId + "_" + worldType);
        return new WorldLoadingInfo(dimension, name, worldType, stemKey, enabled);
    }
    
    private void migrateWorldFolder(final WorldLoadingInfo info) {
        if (info.dimension() == 0) {
            return;
        }
        final File newWorld = LevelStorageSource.getStorageFolder(new File(info.name()).toPath(), info.stemKey()).toFile();
        final File oldWorld = LevelStorageSource.getStorageFolder(new File(this.levelId).toPath(), info.stemKey()).toFile();
        final File oldLevelDat = new File(new File(this.levelId), "level.dat");
        if (!newWorld.isDirectory() && oldWorld.isDirectory() && oldLevelDat.isFile()) {
            PaperWorldLoader.LOGGER.info("---- Migration of old " + info.worldType() + " folder required ----");
            PaperWorldLoader.LOGGER.info("Unfortunately due to the way that Minecraft implemented multiworld support in 1.6, Bukkit requires that you move your " + info.worldType() + " folder to a new location in order to operate correctly.");
            PaperWorldLoader.LOGGER.info("We will move this folder for you, but it will mean that you need to move it back should you wish to stop using Bukkit in the future.");
            PaperWorldLoader.LOGGER.info("Attempting to move " + String.valueOf(oldWorld) + " to " + String.valueOf(newWorld) + "...");
            if (newWorld.exists()) {
                PaperWorldLoader.LOGGER.warn("A file or folder already exists at " + String.valueOf(newWorld));
                PaperWorldLoader.LOGGER.info("---- Migration of old " + info.worldType() + " folder failed ----");
            }
            else if (newWorld.getParentFile().mkdirs()) {
                if (oldWorld.renameTo(newWorld)) {
                    PaperWorldLoader.LOGGER.info("Success! To restore " + info.worldType() + " in the future, simply move " + String.valueOf(newWorld) + " to " + String.valueOf(oldWorld));
                    try {
                        Files.copy(oldLevelDat, new File(new File(info.name()), "level.dat"));
                        FileUtils.copyDirectory(new File(new File(this.levelId), "data"), new File(new File(info.name()), "data"));
                    }
                    catch (final IOException exception) {
                        PaperWorldLoader.LOGGER.warn("Unable to migrate world data.");
                    }
                    PaperWorldLoader.LOGGER.info("---- Migration of old " + info.worldType() + " folder complete ----");
                }
                else {
                    PaperWorldLoader.LOGGER.warn("Could not move folder " + String.valueOf(oldWorld) + " to " + String.valueOf(newWorld));
                    PaperWorldLoader.LOGGER.info("---- Migration of old " + info.worldType() + " folder failed ----");
                }
            }
            else {
                PaperWorldLoader.LOGGER.warn("Could not create path for " + String.valueOf(newWorld));
                PaperWorldLoader.LOGGER.info("---- Migration of old " + info.worldType() + " folder failed ----");
            }
        }
    }
    
    public void loadInitialWorlds() {
        for (final LevelStem stem : this.server.registryAccess().lookupOrThrow((ResourceKey<? extends Registry<?>>)Registries.LEVEL_STEM)) {
            final WorldLoadingInfo info = this.getWorldInfo(this.levelId, stem);
            this.migrateWorldFolder(info);
            if (!info.enabled()) {
                continue;
            }
            LevelStorageSource.LevelStorageAccess levelStorageAccess = this.server.storageSource;
            if (info.dimension() != 0) {
                try {
                    levelStorageAccess = LevelStorageSource.createDefault(this.server.server.getWorldContainer().toPath()).validateAndCreateAccess(info.name(), info.stemKey());
                }
                catch (final IOException | ContentValidationException ex) {
                    throw new RuntimeException(ex);
                }
            }
            final LevelDataResult levelData = getLevelData(levelStorageAccess);
            if (levelData.fatalError) {
                return;
            }
            PrimaryLevelData primaryLevelData;
            if (levelData.dataTag == null) {
                primaryLevelData = Main.createNewWorldData(((DedicatedServer)this.server).settings, this.server.worldLoaderContext, this.server.worldLoaderContext.datapackDimensions().lookupOrThrow((ResourceKey<? extends Registry<? extends LevelStem>>)Registries.LEVEL_STEM), this.server.isDemo(), this.server.options.has("bonusChest")).cookie();
            }
            else {
                primaryLevelData = (PrimaryLevelData)LevelStorageSource.getLevelDataAndDimensions(levelData.dataTag, this.server.worldLoaderContext.dataConfiguration(), this.server.worldLoaderContext.datapackDimensions().lookupOrThrow((ResourceKey<? extends Registry<? extends LevelStem>>)Registries.LEVEL_STEM), this.server.worldLoaderContext.datapackWorldgen()).worldData();
            }
            primaryLevelData.checkName(info.name());
            primaryLevelData.setModdedInfo(this.server.getServerModName(), this.server.getModdedStatus().shouldReportAsModified());
            if (this.server.options.has("forceUpgrade")) {
                Main.forceUpgrade(levelStorageAccess, primaryLevelData, DataFixers.getDataFixer(), this.server.options.has("eraseCache"), () -> true, this.server.registryAccess(), this.server.options.has("recreateRegionFiles"));
            }
            this.server.createLevel(stem, info, levelStorageAccess, primaryLevelData);
        }
        ((DedicatedServer)this.server).forceDifficulty();
        for (final ServerLevel serverLevel : this.server.getAllLevels()) {
            this.server.prepareLevel(serverLevel);
        }
    }
    
    public static LevelDataResult getLevelData(final LevelStorageSource.LevelStorageAccess levelStorageAccess) {
        if (!levelStorageAccess.hasWorldData()) {
            return new LevelDataResult(null, false);
        }
        Dynamic<?> dataTag;
        LevelSummary summary;
        try {
            dataTag = levelStorageAccess.getDataTag();
            summary = levelStorageAccess.getSummary(dataTag);
        }
        catch (final NbtException | ReportedNbtException | IOException var41) {
            final LevelStorageSource.LevelDirectory levelDirectory = levelStorageAccess.getLevelDirectory();
            PaperWorldLoader.LOGGER.warn("Failed to load world data from {}", levelDirectory.dataFile(), var41);
            PaperWorldLoader.LOGGER.info("Attempting to use fallback");
            try {
                dataTag = levelStorageAccess.getDataTagFallback();
                summary = levelStorageAccess.getSummary(dataTag);
            }
            catch (final NbtException | ReportedNbtException | IOException var42) {
                PaperWorldLoader.LOGGER.error("Failed to load world data from {}", levelDirectory.oldDataFile(), var42);
                PaperWorldLoader.LOGGER.error("Failed to load world data from {} and {}. World files may be corrupted. Shutting down.", levelDirectory.dataFile(), levelDirectory.oldDataFile());
                return new LevelDataResult(null, true);
            }
            levelStorageAccess.restoreLevelDataFromOld();
        }
        if (summary.requiresManualConversion()) {
            PaperWorldLoader.LOGGER.info("This world must be opened in an older version (like 1.6.4) to be safely converted");
            return new LevelDataResult(null, true);
        }
        if (!summary.isCompatible()) {
            PaperWorldLoader.LOGGER.info("This world was created by an incompatible version.");
            return new LevelDataResult(null, true);
        }
        return new LevelDataResult(dataTag, false);
    }
    
    static {
        LOGGER = LogUtils.getClassLogger();
    }
    
    record WorldLoadingInfo(int dimension, String name, String worldType, ResourceKey<LevelStem> stemKey, boolean enabled) {}
    
    record LevelDataResult(Dynamic<?> dataTag, boolean fatalError) {}
}
