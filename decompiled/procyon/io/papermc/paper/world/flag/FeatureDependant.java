// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.world.flag;

import org.bukkit.FeatureFlag;
import java.util.Set;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.NonExtendable
public interface FeatureDependant
{
    default Set<FeatureFlag> requiredFeatures() {
        return FeatureFlagProvider.provider().requiredFeatures(this);
    }
}
