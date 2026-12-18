// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.manager;

import com.mojang.logging.LogUtils;
import io.papermc.paper.plugin.entrypoint.Entrypoint;
import io.papermc.paper.plugin.entrypoint.LaunchEntryPointHandler;
import io.papermc.paper.plugin.provider.type.paper.PaperPluginParent;
import io.papermc.paper.plugin.provider.PluginProvider;
import java.util.ArrayList;
import io.papermc.paper.plugin.entrypoint.dependency.MetaDependencyTree;
import org.bukkit.plugin.java.JavaPlugin;
import java.util.List;
import org.slf4j.Logger;
import io.papermc.paper.plugin.storage.ServerPluginProviderStorage;

public class MultiRuntimePluginProviderStorage extends ServerPluginProviderStorage
{
    private static final Logger LOGGER;
    private final List<JavaPlugin> provided;
    private final MetaDependencyTree dependencyTree;
    
    MultiRuntimePluginProviderStorage(final MetaDependencyTree dependencyTree) {
        this.provided = new ArrayList<JavaPlugin>();
        this.dependencyTree = dependencyTree;
    }
    
    @Override
    public void register(final PluginProvider<JavaPlugin> provider) {
        if (provider instanceof PaperPluginParent.PaperServerPluginProvider) {
            MultiRuntimePluginProviderStorage.LOGGER.warn("Skipping loading of paper plugin requested from SimplePluginManager.");
            return;
        }
        super.register(provider);
        LaunchEntryPointHandler.INSTANCE.register(Entrypoint.PLUGIN, provider);
    }
    
    @Override
    public void processProvided(final PluginProvider<JavaPlugin> provider, final JavaPlugin provided) {
        super.processProvided(provider, provided);
        this.provided.add(provided);
    }
    
    @Override
    public boolean throwOnCycle() {
        return false;
    }
    
    public List<JavaPlugin> getLoaded() {
        return this.provided;
    }
    
    @Override
    public MetaDependencyTree createDependencyTree() {
        return this.dependencyTree;
    }
    
    static {
        LOGGER = LogUtils.getClassLogger();
    }
}
