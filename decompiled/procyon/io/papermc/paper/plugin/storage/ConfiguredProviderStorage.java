// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.storage;

import io.papermc.paper.plugin.entrypoint.strategy.ProviderLoadingStrategy;
import io.papermc.paper.plugin.entrypoint.strategy.modern.ModernPluginLoadingStrategy;
import io.papermc.paper.plugin.entrypoint.strategy.LegacyPluginLoadingStrategy;
import io.papermc.paper.plugin.entrypoint.strategy.ProviderConfiguration;

public abstract class ConfiguredProviderStorage<T> extends SimpleProviderStorage<T>
{
    public static final boolean LEGACY_PLUGIN_LOADING;
    
    protected ConfiguredProviderStorage(final ProviderConfiguration<T> onLoad) {
        super((ProviderLoadingStrategy)(ConfiguredProviderStorage.LEGACY_PLUGIN_LOADING ? new LegacyPluginLoadingStrategy((ProviderConfiguration<Object>)onLoad) : new ModernPluginLoadingStrategy((ProviderConfiguration<Object>)onLoad)));
    }
    
    static {
        LEGACY_PLUGIN_LOADING = Boolean.getBoolean("paper.useLegacyPluginLoading");
    }
}
