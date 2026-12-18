// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.world.flag;

import org.bukkit.FeatureFlag;
import java.util.Set;
import java.util.Collection;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.NonExtendable
public interface FeatureFlagSetHolder
{
    default boolean isEnabled(final FeatureDependant featureDependant) {
        return this.getFeatureFlags().containsAll(featureDependant.requiredFeatures());
    }
    
    Set<FeatureFlag> getFeatureFlags();
}
