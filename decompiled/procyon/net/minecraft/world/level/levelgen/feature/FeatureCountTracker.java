// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature;

import org.apache.commons.lang3.mutable.MutableInt;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntMaps;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import com.google.common.cache.CacheLoader;
import java.util.concurrent.TimeUnit;
import com.google.common.cache.CacheBuilder;
import com.mojang.logging.LogUtils;
import java.util.function.Function;
import java.util.Objects;
import java.util.Locale;
import it.unimi.dsi.fastutil.objects.ObjectIntBiConsumer;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import com.google.common.cache.LoadingCache;
import org.slf4j.Logger;

public class FeatureCountTracker
{
    private static final Logger LOGGER;
    private static final LoadingCache<ServerLevel, LevelData> data;
    
    public static void chunkDecorated(final ServerLevel level) {
        try {
            FeatureCountTracker.data.get(level).chunksWithFeatures().increment();
        }
        catch (final Exception var2) {
            FeatureCountTracker.LOGGER.error("Failed to increment chunk count", var2);
        }
    }
    
    public static void featurePlaced(final ServerLevel level, final ConfiguredFeature<?, ?> feature, final Optional<PlacedFeature> topFeature) {
        try {
            FeatureCountTracker.data.get(level).featureData().computeInt(new FeatureData(feature, topFeature), (featureData, integer) -> (integer == null) ? 1 : (integer + 1));
        }
        catch (final Exception var4) {
            FeatureCountTracker.LOGGER.error("Failed to increment feature count", var4);
        }
    }
    
    public static void clearCounts() {
        FeatureCountTracker.data.invalidateAll();
        FeatureCountTracker.LOGGER.debug("Cleared feature counts");
    }
    
    public static void logCounts() {
        FeatureCountTracker.LOGGER.debug("Logging feature counts:");
        FeatureCountTracker.data.asMap().forEach((serverLevel, levelData) -> {
            final String string = serverLevel.dimension().identifier().toString();
            final boolean isRunning = serverLevel.getServer().isRunning();
            final Registry<PlacedFeature> registry = serverLevel.registryAccess().lookupOrThrow((ResourceKey<? extends Registry<? extends PlacedFeature>>)Registries.PLACED_FEATURE);
            final String string2 = (isRunning ? "running" : "dead") + " " + string;
            final int i = levelData.chunksWithFeatures().intValue();
            FeatureCountTracker.LOGGER.debug("{} total_chunks: {}", string2, i);
            levelData.featureData().forEach((it.unimi.dsi.fastutil.objects.ObjectIntBiConsumer<? super FeatureData>)((featureData, i1) -> {
                final Logger logger = FeatureCountTracker.LOGGER;
                final String s = "{} {} {} {} {} {}";
                final Object[] array = { string2, String.format(Locale.ROOT, "%10d", i1), String.format(Locale.ROOT, "%10f", i1 / (double)i), null, null, null };
                final int n = 3;
                final Optional<PlacedFeature> topFeature = featureData.topFeature();
                Objects.requireNonNull(registry);
                array[n] = topFeature.flatMap((Function<? super PlacedFeature, ? extends Optional<?>>)registry::getResourceKey).map((Function<? super Object, ?>)ResourceKey::identifier);
                array[4] = featureData.feature().feature();
                array[5] = featureData.feature();
                logger.debug(s, array);
            }));
        });
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        data = CacheBuilder.newBuilder().weakKeys().expireAfterAccess(5L, TimeUnit.MINUTES).build((CacheLoader<? super ServerLevel, LevelData>)new CacheLoader<ServerLevel, LevelData>() {
            @Override
            public LevelData load(final ServerLevel level) {
                return new LevelData(Object2IntMaps.synchronize(new Object2IntOpenHashMap<FeatureData>()), new MutableInt(0));
            }
        });
    }
    
    record FeatureData(ConfiguredFeature<?, ?> feature, Optional<PlacedFeature> topFeature) {}
    
    record LevelData(Object2IntMap<FeatureData> featureData, MutableInt chunksWithFeatures) {}
}
