/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.world.flag;

import io.papermc.paper.world.flag.FeatureFlagProvider;
import java.util.Set;
import org.bukkit.FeatureFlag;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Unmodifiable;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.NonExtendable
public interface FeatureDependant {
    default public @Unmodifiable Set<FeatureFlag> requiredFeatures() {
        return FeatureFlagProvider.provider().requiredFeatures(this);
    }
}

