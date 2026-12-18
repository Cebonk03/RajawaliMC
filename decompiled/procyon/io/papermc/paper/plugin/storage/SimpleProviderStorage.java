// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.storage;

import com.mojang.logging.LogUtils;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import io.papermc.paper.plugin.entrypoint.dependency.SimpleMetaDependencyTree;
import com.google.common.graph.GraphBuilder;
import io.papermc.paper.plugin.entrypoint.dependency.MetaDependencyTree;
import java.util.Iterator;
import io.papermc.paper.plugin.entrypoint.strategy.PluginGraphCycleException;
import java.util.Collection;
import java.util.ArrayList;
import io.papermc.paper.plugin.entrypoint.strategy.ProviderLoadingStrategy;
import io.papermc.paper.plugin.provider.PluginProvider;
import java.util.List;
import org.slf4j.Logger;

public abstract class SimpleProviderStorage<T> implements ProviderStorage<T>
{
    private static final Logger LOGGER;
    protected final List<PluginProvider<T>> providers;
    protected ProviderLoadingStrategy<T> strategy;
    
    protected SimpleProviderStorage(final ProviderLoadingStrategy<T> strategy) {
        this.providers = new ArrayList<PluginProvider<T>>();
        this.strategy = strategy;
    }
    
    @Override
    public void register(final PluginProvider<T> provider) {
        this.providers.add(provider);
    }
    
    @Override
    public void enter() {
        final List<PluginProvider<T>> providerList = new ArrayList<PluginProvider<T>>(this.providers);
        this.filterLoadingProviders(providerList);
        try {
            for (final ProviderLoadingStrategy.ProviderPair<T> providerPair : this.strategy.loadProviders(providerList, this.createDependencyTree())) {
                this.processProvided(providerPair.provider(), providerPair.provided());
            }
        }
        catch (final PluginGraphCycleException exception) {
            this.handleCycle(exception);
        }
    }
    
    @Override
    public MetaDependencyTree createDependencyTree() {
        return new SimpleMetaDependencyTree(GraphBuilder.directed().build());
    }
    
    @Override
    public Iterable<PluginProvider<T>> getRegisteredProviders() {
        return this.providers;
    }
    
    public void processProvided(final PluginProvider<T> provider, final T provided) {
    }
    
    protected void filterLoadingProviders(final List<PluginProvider<T>> providers) {
    }
    
    protected void handleCycle(final PluginGraphCycleException exception) {
        final List<String> logMessages = new ArrayList<String>();
        for (List<String> list : exception.getCycles()) {
            logMessages.add(String.join(" -> ", list) + " -> " + (String)list.get(0));
        }
        SimpleProviderStorage.LOGGER.error("Circular plugin loading detected!");
        SimpleProviderStorage.LOGGER.error("Circular load order:");
        for (final String logMessage : logMessages) {
            SimpleProviderStorage.LOGGER.error("  {}", logMessage);
        }
        SimpleProviderStorage.LOGGER.error("Please report this to the plugin authors of the first plugin of each loop or join the PaperMC Discord server for further help.");
        SimpleProviderStorage.LOGGER.error("If you would like to still load these plugins, acknowledging that there may be unexpected plugin loading issues, run the server with -Dpaper.useLegacyPluginLoading=true");
        if (this.throwOnCycle()) {
            throw new IllegalStateException("Circular plugin loading from plugins " + (String)exception.getCycles().stream().map(cycle -> cycle.get(0)).collect((Collector<? super Object, ?, String>)Collectors.joining(", ")));
        }
    }
    
    public boolean throwOnCycle() {
        return true;
    }
    
    @Override
    public String toString() {
        return "SimpleProviderStorage{providers=" + String.valueOf(this.providers) + ", strategy=" + String.valueOf(this.strategy);
    }
    
    static {
        LOGGER = LogUtils.getClassLogger();
    }
}
