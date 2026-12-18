// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.flag;

import java.util.LinkedHashMap;
import com.mojang.logging.LogUtils;
import java.util.List;
import com.mojang.serialization.DataResult;
import java.util.Objects;
import com.mojang.serialization.Codec;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import com.google.common.collect.Sets;
import java.util.function.Consumer;
import java.util.Collection;
import java.util.Arrays;
import net.minecraft.resources.Identifier;
import java.util.Map;
import org.slf4j.Logger;

public class FeatureFlagRegistry
{
    private static final Logger LOGGER;
    private final FeatureFlagUniverse universe;
    public final Map<Identifier, FeatureFlag> names;
    private final FeatureFlagSet allFlags;
    
    FeatureFlagRegistry(final FeatureFlagUniverse universe, final FeatureFlagSet allFlags, final Map<Identifier, FeatureFlag> names) {
        this.universe = universe;
        this.names = names;
        this.allFlags = allFlags;
    }
    
    public boolean isSubset(final FeatureFlagSet set) {
        return set.isSubsetOf(this.allFlags);
    }
    
    public FeatureFlagSet allFlags() {
        return this.allFlags;
    }
    
    public FeatureFlagSet fromNames(final Iterable<Identifier> names) {
        return this.fromNames(names, errorName -> FeatureFlagRegistry.LOGGER.warn("Unknown feature flag: {}", errorName));
    }
    
    public FeatureFlagSet subset(final FeatureFlag... flags) {
        return FeatureFlagSet.create(this.universe, Arrays.asList(flags));
    }
    
    public FeatureFlagSet fromNames(final Iterable<Identifier> names, final Consumer<Identifier> onError) {
        final Set<FeatureFlag> set = Sets.newIdentityHashSet();
        for (final Identifier identifier : names) {
            final FeatureFlag featureFlag = this.names.get(identifier);
            if (featureFlag == null) {
                onError.accept(identifier);
            }
            else {
                set.add(featureFlag);
            }
        }
        return FeatureFlagSet.create(this.universe, set);
    }
    
    public Set<Identifier> toNames(final FeatureFlagSet set) {
        final Set<Identifier> set2 = new HashSet<Identifier>();
        this.names.forEach((name, flag) -> {
            if (set.contains(flag)) {
                set1.add(name);
            }
            return;
        });
        return set2;
    }
    
    public Codec<FeatureFlagSet> codec() {
        return Identifier.CODEC.listOf().comapFlatMap(list -> {
            final HashSet obj;
            final HashSet set = obj = new HashSet();
            Objects.requireNonNull(obj);
            final FeatureFlagSet featureFlagSet = this.fromNames(list, (Consumer<Identifier>)obj::add);
            return set.isEmpty() ? DataResult.success(featureFlagSet) : DataResult.error(() -> "Unknown feature ids: " + String.valueOf(set), featureFlagSet);
        }, featureFlagSet -> List.copyOf((Collection<?>)this.toNames(featureFlagSet)));
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
    
    public static class Builder
    {
        private final FeatureFlagUniverse universe;
        private int id;
        private final Map<Identifier, FeatureFlag> flags;
        
        public Builder(final String id) {
            this.flags = new LinkedHashMap<Identifier, FeatureFlag>();
            this.universe = new FeatureFlagUniverse(id);
        }
        
        public FeatureFlag createVanilla(final String id) {
            return this.create(Identifier.withDefaultNamespace(id));
        }
        
        public FeatureFlag create(final Identifier location) {
            if (this.id >= 64) {
                throw new IllegalStateException("Too many feature flags");
            }
            final FeatureFlag featureFlag = new FeatureFlag(this.universe, this.id++);
            final FeatureFlag featureFlag2 = this.flags.put(location, featureFlag);
            if (featureFlag2 != null) {
                throw new IllegalStateException("Duplicate feature flag " + String.valueOf(location));
            }
            return featureFlag;
        }
        
        public FeatureFlagRegistry build() {
            final FeatureFlagSet featureFlagSet = FeatureFlagSet.create(this.universe, this.flags.values());
            return new FeatureFlagRegistry(this.universe, featureFlagSet, Map.copyOf((Map<? extends Identifier, ? extends FeatureFlag>)this.flags));
        }
    }
}
