// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.world.flag;

import java.util.ServiceLoader;
import org.bukkit.FeatureFlag;
import java.util.Set;
import java.util.Optional;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Internal
interface FeatureFlagProvider
{
    public static final Optional<FeatureFlagProvider> PROVIDER = ServiceLoader.load(FeatureFlagProvider.class, FeatureFlagProvider.class.getClassLoader()).findFirst();
    
    default FeatureFlagProvider provider() {
        return FeatureFlagProvider.PROVIDER.orElseThrow();
    }
    
    Set<FeatureFlag> requiredFeatures(final FeatureDependant p0);
}
