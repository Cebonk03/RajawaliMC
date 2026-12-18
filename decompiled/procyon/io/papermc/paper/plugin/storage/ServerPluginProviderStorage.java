// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.storage;

import com.mojang.logging.LogUtils;
import io.papermc.paper.plugin.provider.type.paper.PaperPluginParent;
import java.util.List;
import org.bukkit.plugin.Plugin;
import io.papermc.paper.plugin.entrypoint.dependency.DependencyContextHolder;
import io.papermc.paper.plugin.manager.PaperPluginManagerImpl;
import io.papermc.paper.plugin.provider.entrypoint.DependencyContext;
import io.papermc.paper.plugin.provider.PluginProvider;
import io.papermc.paper.plugin.entrypoint.strategy.ProviderConfiguration;
import org.slf4j.Logger;
import org.bukkit.plugin.java.JavaPlugin;

public class ServerPluginProviderStorage extends ConfiguredProviderStorage<JavaPlugin>
{
    private static final Logger LOGGER;
    
    public ServerPluginProviderStorage() {
        super(new ProviderConfiguration<JavaPlugin>() {
            @Override
            public void applyContext(final PluginProvider<JavaPlugin> provider, final DependencyContext dependencyContext) {
                final Plugin alreadyLoadedPlugin = PaperPluginManagerImpl.getInstance().getPlugin(provider.getMeta().getName());
                if (alreadyLoadedPlugin != null) {
                    throw new IllegalStateException("Provider " + String.valueOf(provider) + " attempted to add duplicate plugin identifier " + String.valueOf(alreadyLoadedPlugin) + " THIS WILL CREATE BUGS!!!");
                }
                if (provider instanceof final DependencyContextHolder contextHolder) {
                    contextHolder.setContext(dependencyContext);
                }
            }
            
            @Override
            public boolean load(final PluginProvider<JavaPlugin> provider, final JavaPlugin provided) {
                PaperPluginManagerImpl.getInstance().loadPlugin(provided);
                return true;
            }
        });
    }
    
    @Override
    protected void filterLoadingProviders(final List<PluginProvider<JavaPlugin>> pluginProviders) {
        pluginProviders.removeIf(provider -> {
            final boolean b;
            if (provider instanceof final PaperPluginParent.PaperServerPluginProvider pluginProvider) {
                if (pluginProvider.shouldSkipCreation()) {
                    return b;
                }
            }
            return b;
        });
    }
    
    @Override
    public void processProvided(final PluginProvider<JavaPlugin> provider, final JavaPlugin provided) {
        try {
            provided.getLogger().info(String.format("Loading server plugin %s", provided.getPluginMeta().getDisplayName()));
            provided.onLoad();
        }
        catch (final Throwable ex) {
            provided.getSLF4JLogger().error("Error initializing plugin '%s' in folder '%s' (Is it up to date?)".formatted(provider.getFileName(), provider.getParentSource()), ex);
        }
    }
    
    @Override
    public String toString() {
        return "PLUGIN:" + super.toString();
    }
    
    static {
        LOGGER = LogUtils.getClassLogger();
    }
}
