/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.plugin.storage;

import io.papermc.paper.plugin.entrypoint.strategy.LegacyPluginLoadingStrategy;
import io.papermc.paper.plugin.entrypoint.strategy.ProviderConfiguration;
import io.papermc.paper.plugin.entrypoint.strategy.modern.ModernPluginLoadingStrategy;
import io.papermc.paper.plugin.storage.SimpleProviderStorage;

public abstract class ConfiguredProviderStorage<T>
extends SimpleProviderStorage<T> {
    public static final boolean LEGACY_PLUGIN_LOADING = Boolean.getBoolean("paper.useLegacyPluginLoading");

    protected ConfiguredProviderStorage(ProviderConfiguration<T> onLoad) {
        super(LEGACY_PLUGIN_LOADING ? new LegacyPluginLoadingStrategy<T>(onLoad) : new ModernPluginLoadingStrategy<T>(onLoad));
    }
}

