/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.world.flag;

import io.papermc.paper.world.flag.FeatureDependant;
import java.util.Set;
import org.bukkit.FeatureFlag;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Unmodifiable;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.NonExtendable
public interface FeatureFlagSetHolder {
    default public boolean isEnabled(FeatureDependant featureDependant) {
        return this.getFeatureFlags().containsAll(featureDependant.requiredFeatures());
    }

    public @Unmodifiable Set<FeatureFlag> getFeatureFlags();
}

