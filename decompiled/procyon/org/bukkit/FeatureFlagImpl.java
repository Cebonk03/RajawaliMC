// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit;

import java.util.HashSet;
import net.kyori.adventure.key.Key;
import java.util.Set;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Internal
record FeatureFlagImpl(NamespacedKey key) implements FeatureFlag {
    static final Set<FeatureFlag> ALL_FLAGS;
    
    @Override
    public NamespacedKey getKey() {
        return this.key;
    }
    
    static {
        ALL_FLAGS = new HashSet<FeatureFlag>();
    }
    
    @ApiStatus.Internal
    record Deprecated(NamespacedKey key) implements FeatureFlag {
        @Override
        public NamespacedKey getKey() {
            return this.key;
        }
    }
}
