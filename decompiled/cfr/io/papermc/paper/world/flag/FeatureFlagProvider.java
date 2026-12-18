/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.world.flag;

import io.papermc.paper.world.flag.FeatureDependant;
import java.util.Optional;
import java.util.ServiceLoader;
import java.util.Set;
import org.bukkit.FeatureFlag;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Internal
interface FeatureFlagProvider {
    public static final Optional<FeatureFlagProvider> PROVIDER = ServiceLoader.load(FeatureFlagProvider.class, FeatureFlagProvider.class.getClassLoader()).findFirst();

    public static FeatureFlagProvider provider() {
        return PROVIDER.orElseThrow();
    }

    public Set<FeatureFlag> requiredFeatures(FeatureDependant var1);
}

