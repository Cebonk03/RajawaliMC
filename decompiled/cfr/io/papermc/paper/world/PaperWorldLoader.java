/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.world;

import com.google.common.io.Files;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Dynamic;
import java.io.File;
import java.io.IOException;
import java.util.Iterator;
import java.util.Locale;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.NbtException;
import net.minecraft.nbt.ReportedNbtException;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.Main;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.dedicated.DedicatedServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.LevelSummary;
import net.minecraft.world.level.storage.PrimaryLevelData;
import net.minecraft.world.level.validation.ContentValidationException;
import org.apache.commons.io.FileUtils;
import org.bukkit.World;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

public record PaperWorldLoader(MinecraftServer server, String levelId) {
    private static final Logger LOGGER = LogUtils.getClassLogger();
    private static transient /* synthetic */ String EGFxFjlMhV = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static PaperWorldLoader create(MinecraftServer server, String levelId) {
        return new PaperWorldLoader(server, levelId);
    }

    private WorldLoadingInfo getWorldInfo(String levelId, LevelStem stem) {
        ResourceKey<LevelStem> stemKey = this.server.registryAccess().lookupOrThrow(Registries.LEVEL_STEM).getResourceKey(stem).orElseThrow();
        int dimension = 0;
        boolean enabled = true;
        if (stemKey == LevelStem.NETHER) {
            dimension = -1;
            enabled = this.server.server.getAllowNether();
        } else if (stemKey == LevelStem.END) {
            dimension = 1;
            enabled = this.server.server.getAllowEnd();
        } else if (stemKey != LevelStem.OVERWORLD) {
            dimension = -999;
        }
        String worldType = dimension == -999 ? stemKey.identifier().getNamespace() + "_" + stemKey.identifier().getPath() : World.Environment.getEnvironment(dimension).toString().toLowerCase(Locale.ROOT);
        String name = stemKey == LevelStem.OVERWORLD ? levelId : levelId + "_" + worldType;
        return new WorldLoadingInfo(dimension, name, worldType, stemKey, enabled);
    }

    private void migrateWorldFolder(WorldLoadingInfo info) {
        if (info.dimension() == 0) {
            return;
        }
        File newWorld = LevelStorageSource.getStorageFolder(new File(info.name()).toPath(), info.stemKey()).toFile();
        File oldWorld = LevelStorageSource.getStorageFolder(new File(this.levelId).toPath(), info.stemKey()).toFile();
        File oldLevelDat = new File(new File(this.levelId), "level.dat");
        if (!newWorld.isDirectory() && oldWorld.isDirectory() && oldLevelDat.isFile()) {
            LOGGER.info("---- Migration of old " + info.worldType() + " folder required ----");
            LOGGER.info("Unfortunately due to the way that Minecraft implemented multiworld support in 1.6, Bukkit requires that you move your " + info.worldType() + " folder to a new location in order to operate correctly.");
            LOGGER.info("We will move this folder for you, but it will mean that you need to move it back should you wish to stop using Bukkit in the future.");
            LOGGER.info("Attempting to move " + String.valueOf(oldWorld) + " to " + String.valueOf(newWorld) + "...");
            if (newWorld.exists()) {
                LOGGER.warn("A file or folder already exists at " + String.valueOf(newWorld) + "!");
                LOGGER.info("---- Migration of old " + info.worldType() + " folder failed ----");
            } else if (newWorld.getParentFile().mkdirs()) {
                if (oldWorld.renameTo(newWorld)) {
                    LOGGER.info("Success! To restore " + info.worldType() + " in the future, simply move " + String.valueOf(newWorld) + " to " + String.valueOf(oldWorld));
                    try {
                        Files.copy(oldLevelDat, new File(new File(info.name()), "level.dat"));
                        FileUtils.copyDirectory(new File(new File(this.levelId), "data"), new File(new File(info.name()), "data"));
                    }
                    catch (IOException exception) {
                        LOGGER.warn("Unable to migrate world data.");
                    }
                    LOGGER.info("---- Migration of old " + info.worldType() + " folder complete ----");
                } else {
                    LOGGER.warn("Could not move folder " + String.valueOf(oldWorld) + " to " + String.valueOf(newWorld) + "!");
                    LOGGER.info("---- Migration of old " + info.worldType() + " folder failed ----");
                }
            } else {
                LOGGER.warn("Could not create path for " + String.valueOf(newWorld) + "!");
                LOGGER.info("---- Migration of old " + info.worldType() + " folder failed ----");
            }
        }
    }

    public void loadInitialWorlds() {
        Iterator<Object> iterator = this.server.registryAccess().lookupOrThrow(Registries.LEVEL_STEM).iterator();
        while (iterator.hasNext()) {
            LevelStem stem = (LevelStem)iterator.next();
            WorldLoadingInfo info = this.getWorldInfo(this.levelId, stem);
            this.migrateWorldFolder(info);
            if (!info.enabled()) continue;
            LevelStorageSource.LevelStorageAccess levelStorageAccess = this.server.storageSource;
            if (info.dimension() != 0) {
                try {
                    levelStorageAccess = LevelStorageSource.createDefault(this.server.server.getWorldContainer().toPath()).validateAndCreateAccess(info.name(), info.stemKey());
                }
                catch (IOException | ContentValidationException ex) {
                    throw new RuntimeException(ex);
                }
            }
            LevelDataResult levelData = PaperWorldLoader.getLevelData(levelStorageAccess);
            if (levelData.fatalError) {
                return;
            }
            PrimaryLevelData primaryLevelData = levelData.dataTag == null ? (PrimaryLevelData)Main.createNewWorldData(((DedicatedServer)this.server).settings, this.server.worldLoaderContext, (Registry<LevelStem>)this.server.worldLoaderContext.datapackDimensions().lookupOrThrow(Registries.LEVEL_STEM), this.server.isDemo(), this.server.options.has("bonusChest")).cookie() : (PrimaryLevelData)LevelStorageSource.getLevelDataAndDimensions(levelData.dataTag, this.server.worldLoaderContext.dataConfiguration(), (Registry<LevelStem>)this.server.worldLoaderContext.datapackDimensions().lookupOrThrow(Registries.LEVEL_STEM), this.server.worldLoaderContext.datapackWorldgen()).worldData();
            primaryLevelData.checkName(info.name());
            primaryLevelData.setModdedInfo(this.server.getServerModName(), this.server.getModdedStatus().shouldReportAsModified());
            if (this.server.options.has("forceUpgrade")) {
                Main.forceUpgrade(levelStorageAccess, primaryLevelData, DataFixers.getDataFixer(), this.server.options.has("eraseCache"), () -> true, this.server.registryAccess(), this.server.options.has("recreateRegionFiles"));
            }
            this.server.createLevel(stem, info, levelStorageAccess, primaryLevelData);
        }
        ((DedicatedServer)this.server).forceDifficulty();
        for (ServerLevel serverLevel : this.server.getAllLevels()) {
            this.server.prepareLevel(serverLevel);
        }
    }

    public static LevelDataResult getLevelData(LevelStorageSource.LevelStorageAccess levelStorageAccess) {
        Dynamic<?> dataTag;
        if (levelStorageAccess.hasWorldData()) {
            LevelSummary summary;
            try {
                dataTag = levelStorageAccess.getDataTag();
                summary = levelStorageAccess.getSummary(dataTag);
            }
            catch (IOException | NbtException | ReportedNbtException var41) {
                LevelStorageSource.LevelDirectory levelDirectory = levelStorageAccess.getLevelDirectory();
                LOGGER.warn("Failed to load world data from {}", (Object)levelDirectory.dataFile(), (Object)var41);
                LOGGER.info("Attempting to use fallback");
                try {
                    dataTag = levelStorageAccess.getDataTagFallback();
                    summary = levelStorageAccess.getSummary(dataTag);
                }
                catch (IOException | NbtException | ReportedNbtException var40) {
                    LOGGER.error("Failed to load world data from {}", (Object)levelDirectory.oldDataFile(), (Object)var40);
                    LOGGER.error("Failed to load world data from {} and {}. World files may be corrupted. Shutting down.", (Object)levelDirectory.dataFile(), (Object)levelDirectory.oldDataFile());
                    return new LevelDataResult(null, true);
                }
                levelStorageAccess.restoreLevelDataFromOld();
            }
            if (summary.requiresManualConversion()) {
                LOGGER.info("This world must be opened in an older version (like 1.6.4) to be safely converted");
                return new LevelDataResult(null, true);
            }
            if (!summary.isCompatible()) {
                LOGGER.info("This world was created by an incompatible version.");
                return new LevelDataResult(null, true);
            }
        } else {
            return new LevelDataResult(null, false);
        }
        return new LevelDataResult(dataTag, false);
    }

    public record WorldLoadingInfo(int dimension, String name, String worldType, ResourceKey<LevelStem> stemKey, boolean enabled) {
        private static transient /* synthetic */ String aWNlfTyehy = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";
    }

    public record LevelDataResult(@Nullable Dynamic<?> dataTag, boolean fatalError) {
        private static transient /* synthetic */ String uxhLkzWahk = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";
    }
}

