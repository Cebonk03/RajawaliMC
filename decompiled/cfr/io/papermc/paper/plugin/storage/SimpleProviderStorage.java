/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.plugin.storage;

import com.google.common.graph.GraphBuilder;
import com.mojang.logging.LogUtils;
import io.papermc.paper.plugin.entrypoint.dependency.MetaDependencyTree;
import io.papermc.paper.plugin.entrypoint.dependency.SimpleMetaDependencyTree;
import io.papermc.paper.plugin.entrypoint.strategy.PluginGraphCycleException;
import io.papermc.paper.plugin.entrypoint.strategy.ProviderLoadingStrategy;
import io.papermc.paper.plugin.provider.PluginProvider;
import io.papermc.paper.plugin.storage.ProviderStorage;
import java.lang.invoke.CallSite;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import org.slf4j.Logger;

public abstract class SimpleProviderStorage<T>
implements ProviderStorage<T> {
    private static final Logger LOGGER = LogUtils.getClassLogger();
    protected final List<PluginProvider<T>> providers = new ArrayList<PluginProvider<T>>();
    protected ProviderLoadingStrategy<T> strategy;

    protected SimpleProviderStorage(ProviderLoadingStrategy<T> strategy) {
        this.strategy = strategy;
    }

    @Override
    public void register(PluginProvider<T> provider) {
        this.providers.add(provider);
    }

    @Override
    public void enter() {
        ArrayList providerList = new ArrayList(this.providers);
        this.filterLoadingProviders(providerList);
        try {
            for (ProviderLoadingStrategy.ProviderPair<T> providerPair : this.strategy.loadProviders(providerList, this.createDependencyTree())) {
                this.processProvided(providerPair.provider(), providerPair.provided());
            }
        }
        catch (PluginGraphCycleException exception) {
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

    public void processProvided(PluginProvider<T> provider, T provided) {
    }

    protected void filterLoadingProviders(List<PluginProvider<T>> providers) {
    }

    protected void handleCycle(PluginGraphCycleException exception) {
        ArrayList<CallSite> logMessages = new ArrayList<CallSite>();
        for (List<String> list : exception.getCycles()) {
            logMessages.add((CallSite)((Object)(String.join((CharSequence)" -> ", list) + " -> " + list.get(0))));
        }
        LOGGER.error("Circular plugin loading detected!");
        LOGGER.error("Circular load order:");
        for (String string : logMessages) {
            LOGGER.error("  {}", (Object)string);
        }
        LOGGER.error("Please report this to the plugin authors of the first plugin of each loop or join the PaperMC Discord server for further help.");
        LOGGER.error("If you would like to still load these plugins, acknowledging that there may be unexpected plugin loading issues, run the server with -Dpaper.useLegacyPluginLoading=true");
        if (this.throwOnCycle()) {
            throw new IllegalStateException("Circular plugin loading from plugins " + exception.getCycles().stream().map(cycle -> (String)cycle.get(0)).collect(Collectors.joining(", ")));
        }
    }

    public boolean throwOnCycle() {
        return true;
    }

    public String toString() {
        return "SimpleProviderStorage{providers=" + String.valueOf(this.providers) + ", strategy=" + String.valueOf(this.strategy) + "}";
    }
}

