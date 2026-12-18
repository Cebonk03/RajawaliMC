// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit;

import java.util.function.Function;
import java.util.Collection;
import java.util.List;
import com.google.common.base.Preconditions;
import org.intellij.lang.annotations.Subst;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.util.Index;
import org.jetbrains.annotations.ApiStatus;

public interface FeatureFlag extends Keyed
{
    @ApiStatus.Experimental
    public static final FeatureFlag MINECART_IMPROVEMENTS = create("minecart_improvements");
    @ApiStatus.Experimental
    public static final FeatureFlag REDSTONE_EXPERIMENTS = create("redstone_experiments");
    @ApiStatus.Experimental
    public static final FeatureFlag TRADE_REBALANCE = create("trade_rebalance");
    public static final FeatureFlag VANILLA = create("vanilla");
    @Deprecated(since = "1.20")
    public static final FeatureFlag UPDATE_1_20 = deprecated("update_1_20");
    @Deprecated(since = "1.21")
    public static final FeatureFlag UPDATE_121 = deprecated("update_1_21");
    @Deprecated(since = "1.21.2")
    public static final FeatureFlag BUNDLE = deprecated("bundle");
    @Deprecated(since = "1.21.4")
    public static final FeatureFlag WINTER_DROP = deprecated("winter_drop");
    public static final Index<Key, FeatureFlag> ALL_FLAGS = Index.create((Function<? super FeatureFlag, ? extends Key>)Keyed::key, List.copyOf((Collection<? extends FeatureFlag>)FeatureFlagImpl.ALL_FLAGS));
    
    default FeatureFlag create(@Subst("vanilla") final String name) {
        final FeatureFlag flag = new FeatureFlagImpl(NamespacedKey.minecraft(name));
        Preconditions.checkState(FeatureFlagImpl.ALL_FLAGS.add(flag), "Tried to add duplicate feature flag: " + name);
        return flag;
    }
    
    default FeatureFlag deprecated(@Subst("vanilla") final String name) {
        return new FeatureFlagImpl.Deprecated(NamespacedKey.minecraft(name));
    }
}
