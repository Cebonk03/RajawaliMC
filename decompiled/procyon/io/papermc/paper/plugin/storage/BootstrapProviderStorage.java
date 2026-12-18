// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.storage;

import com.mojang.logging.LogUtils;
import io.papermc.paper.plugin.entrypoint.dependency.BootstrapMetaDependencyTree;
import io.papermc.paper.plugin.entrypoint.dependency.MetaDependencyTree;
import io.papermc.paper.plugin.entrypoint.strategy.ProviderLoadingStrategy;
import io.papermc.paper.plugin.entrypoint.strategy.modern.ModernPluginLoadingStrategy;
import io.papermc.paper.plugin.provider.ProviderStatus;
import io.papermc.paper.plugin.provider.ProviderStatusHolder;
import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import io.papermc.paper.plugin.bootstrap.PluginBootstrapContextImpl;
import io.papermc.paper.plugin.PluginInitializerManager;
import io.papermc.paper.plugin.entrypoint.dependency.DependencyContextHolder;
import io.papermc.paper.plugin.provider.entrypoint.DependencyContext;
import io.papermc.paper.plugin.provider.PluginProvider;
import io.papermc.paper.plugin.entrypoint.strategy.ProviderConfiguration;
import org.slf4j.Logger;
import io.papermc.paper.plugin.bootstrap.PluginBootstrap;

public class BootstrapProviderStorage extends SimpleProviderStorage<PluginBootstrap>
{
    private static final Logger LOGGER;
    
    public BootstrapProviderStorage() {
        super(new ModernPluginLoadingStrategy(new ProviderConfiguration<PluginBootstrap>() {
            @Override
            public void applyContext(final PluginProvider<PluginBootstrap> provider, final DependencyContext dependencyContext) {
                if (provider instanceof final DependencyContextHolder contextHolder) {
                    contextHolder.setContext(dependencyContext);
                }
            }
            
            @Override
            public boolean load(final PluginProvider<PluginBootstrap> provider, final PluginBootstrap provided) {
                try {
                    final PluginBootstrapContextImpl context = PluginBootstrapContextImpl.create(provider, PluginInitializerManager.instance().pluginDirectoryPath());
                    provided.bootstrap(context);
                    context.lockLifecycleEventRegistration();
                    return true;
                }
                catch (final Throwable e) {
                    BootstrapProviderStorage.LOGGER.error("Failed to run bootstrapper for %s. This plugin will not be loaded.".formatted(provider.getSource()), e);
                    if (provider instanceof final ProviderStatusHolder statusHolder) {
                        statusHolder.setStatus(ProviderStatus.ERRORED);
                    }
                    return false;
                }
            }
            
            @Override
            public void onGenericError(final PluginProvider<PluginBootstrap> provider) {
                if (provider instanceof final ProviderStatusHolder statusHolder) {
                    statusHolder.setStatus(ProviderStatus.ERRORED);
                }
            }
        }));
    }
    
    @Override
    public MetaDependencyTree createDependencyTree() {
        return new BootstrapMetaDependencyTree();
    }
    
    @Override
    public String toString() {
        return "BOOTSTRAP:" + super.toString();
    }
    
    static {
        LOGGER = LogUtils.getClassLogger();
    }
}
