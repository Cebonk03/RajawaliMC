// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.configuration.transformation.world;

import com.mojang.logging.LogUtils;
import io.papermc.paper.configuration.Configurations;
import org.spongepowered.configurate.transformation.ConfigurationTransformation;
import org.spongepowered.configurate.ConfigurateException;
import java.util.Random;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import java.util.concurrent.atomic.AtomicInteger;
import java.security.SecureRandom;
import java.util.function.Supplier;
import java.util.Objects;
import it.unimi.dsi.fastutil.objects.Reference2LongOpenHashMap;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.core.Holder;
import io.leangen.geantyref.TypeToken;
import it.unimi.dsi.fastutil.objects.Reference2LongMap;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.NodePath;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.spongepowered.configurate.transformation.TransformAction;

public final class FeatureSeedsGeneration implements TransformAction
{
    public static final String FEATURE_SEEDS_KEY = "feature-seeds";
    public static final String GENERATE_KEY = "generate-random-seeds-for-all";
    public static final String FEATURES_KEY = "features";
    private static final Logger LOGGER;
    private final Identifier worldKey;
    
    private FeatureSeedsGeneration(final Identifier worldKey) {
        this.worldKey = worldKey;
    }
    
    public Object[] visitPath(final NodePath path, final ConfigurationNode value) throws ConfigurateException {
        final ConfigurationNode featureNode = value.node(new Object[] { "feature-seeds", "features" });
        final Reference2LongMap<Holder<ConfiguredFeature<?, ?>>> features = Objects.requireNonNullElseGet(featureNode.get((TypeToken)new TypeToken<Reference2LongMap<Holder<ConfiguredFeature<?, ?>>>>(this) {}), Reference2LongOpenHashMap::new);
        final Random random = new SecureRandom();
        final AtomicInteger counter = new AtomicInteger(0);
        MinecraftServer.getServer().registryAccess().lookupOrThrow((ResourceKey<? extends Registry<?>>)Registries.CONFIGURED_FEATURE).listElements().forEach(holder -> {
            if (features.containsKey(holder)) {
                return;
            }
            else {
                final long seed = random.nextLong();
                features.put(holder, seed);
                counter.incrementAndGet();
                return;
            }
        });
        if (counter.get() > 0) {
            FeatureSeedsGeneration.LOGGER.info("Generated {} random feature seeds for {}", (Object)counter.get(), this.worldKey);
            featureNode.raw((Object)null);
            featureNode.set((TypeToken)new TypeToken<Reference2LongMap<Holder<ConfiguredFeature<?, ?>>>>(this) {}, (Object)features);
        }
        return null;
    }
    
    public static void apply(final ConfigurationTransformation.Builder builder, final Configurations.ContextMap contextMap, final ConfigurationNode defaultsNode) {
        if (defaultsNode.node(new Object[] { "feature-seeds", "generate-random-seeds-for-all" }).getBoolean(false)) {
            builder.addAction(NodePath.path(), (TransformAction)new FeatureSeedsGeneration(contextMap.require(Configurations.WORLD_KEY)));
        }
    }
    
    static {
        LOGGER = LogUtils.getClassLogger();
    }
}
