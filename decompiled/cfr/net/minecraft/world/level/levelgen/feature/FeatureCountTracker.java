/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.feature;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntMaps;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import org.apache.commons.lang3.mutable.MutableInt;
import org.slf4j.Logger;

public class FeatureCountTracker {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final LoadingCache<ServerLevel, LevelData> data = CacheBuilder.newBuilder().weakKeys().expireAfterAccess(5L, TimeUnit.MINUTES).build(new CacheLoader<ServerLevel, LevelData>(){
        private static transient /* synthetic */ String SFbgSoQZHG = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        @Override
        public LevelData load(ServerLevel level) {
            return new LevelData(Object2IntMaps.synchronize(new Object2IntOpenHashMap()), new MutableInt(0));
        }
    });
    private static transient /* synthetic */ String JfhqKQrToB = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void chunkDecorated(ServerLevel level) {
        try {
            data.get(level).chunksWithFeatures().increment();
        }
        catch (Exception var2) {
            LOGGER.error("Failed to increment chunk count", var2);
        }
    }

    public static void featurePlaced(ServerLevel level, ConfiguredFeature<?, ?> feature, Optional<PlacedFeature> topFeature) {
        try {
            data.get(level).featureData().computeInt(new FeatureData(feature, topFeature), (featureData, integer) -> integer == null ? 1 : integer + 1);
        }
        catch (Exception var4) {
            LOGGER.error("Failed to increment feature count", var4);
        }
    }

    public static void clearCounts() {
        data.invalidateAll();
        LOGGER.debug("Cleared feature counts");
    }

    public static void logCounts() {
        LOGGER.debug("Logging feature counts:");
        data.asMap().forEach((serverLevel, levelData) -> {
            String string = serverLevel.dimension().identifier().toString();
            boolean isRunning = serverLevel.getServer().isRunning();
            HolderLookup.RegistryLookup registry = serverLevel.registryAccess().lookupOrThrow(Registries.PLACED_FEATURE);
            String string1 = (isRunning ? "running" : "dead") + " " + string;
            int i = levelData.chunksWithFeatures().intValue();
            LOGGER.debug("{} total_chunks: {}", (Object)string1, (Object)i);
            levelData.featureData().forEach((arg_0, arg_1) -> FeatureCountTracker.lambda$logCounts$1(string1, i, (Registry)registry, arg_0, arg_1));
        });
    }

    private static /* synthetic */ void lambda$logCounts$1(String string1, int i, Registry registry, FeatureData featureData, int i1) {
        Object[] objectArray = new Object[6];
        objectArray[0] = string1;
        objectArray[1] = String.format(Locale.ROOT, "%10d", i1);
        objectArray[2] = String.format(Locale.ROOT, "%10f", (double)i1 / (double)i);
        objectArray[3] = featureData.topFeature().flatMap(registry::getResourceKey).map(ResourceKey::identifier);
        objectArray[4] = featureData.feature().feature();
        objectArray[5] = featureData.feature();
        LOGGER.debug("{} {} {} {} {} {}", objectArray);
    }

    record LevelData(Object2IntMap<FeatureData> featureData, MutableInt chunksWithFeatures) {
        private static transient /* synthetic */ String abjcBsZkYz = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";
    }

    record FeatureData(ConfiguredFeature<?, ?> feature, Optional<PlacedFeature> topFeature) {
        private static transient /* synthetic */ String tmHoegcQNz = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";
    }
}

