/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit;

import com.google.common.base.Preconditions;
import java.util.List;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.util.Index;
import org.bukkit.FeatureFlagImpl;
import org.bukkit.Keyed;
import org.bukkit.NamespacedKey;
import org.intellij.lang.annotations.Subst;
import org.jetbrains.annotations.ApiStatus;

public interface FeatureFlag
extends Keyed {
    @ApiStatus.Experimental
    public static final FeatureFlag MINECART_IMPROVEMENTS = FeatureFlag.create("minecart_improvements");
    @ApiStatus.Experimental
    public static final FeatureFlag REDSTONE_EXPERIMENTS = FeatureFlag.create("redstone_experiments");
    @ApiStatus.Experimental
    public static final FeatureFlag TRADE_REBALANCE = FeatureFlag.create("trade_rebalance");
    public static final FeatureFlag VANILLA = FeatureFlag.create("vanilla");
    @Deprecated(since="1.20")
    public static final FeatureFlag UPDATE_1_20 = FeatureFlag.deprecated("update_1_20");
    @Deprecated(since="1.21")
    public static final FeatureFlag UPDATE_121 = FeatureFlag.deprecated("update_1_21");
    @Deprecated(since="1.21.2")
    public static final FeatureFlag BUNDLE = FeatureFlag.deprecated("bundle");
    @Deprecated(since="1.21.4")
    public static final FeatureFlag WINTER_DROP = FeatureFlag.deprecated("winter_drop");
    public static final Index<Key, FeatureFlag> ALL_FLAGS = Index.create(Keyed::key, List.copyOf(FeatureFlagImpl.ALL_FLAGS));

    private static FeatureFlag create(@Subst(value="vanilla") String name) {
        FeatureFlagImpl flag = new FeatureFlagImpl(NamespacedKey.minecraft(name));
        Preconditions.checkState(FeatureFlagImpl.ALL_FLAGS.add(flag), "Tried to add duplicate feature flag: " + name);
        return flag;
    }

    private static FeatureFlag deprecated(@Subst(value="vanilla") String name) {
        return new FeatureFlagImpl.Deprecated(NamespacedKey.minecraft(name));
    }
}

