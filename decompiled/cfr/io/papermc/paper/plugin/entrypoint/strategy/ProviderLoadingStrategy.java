/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.plugin.entrypoint.strategy;

import io.papermc.paper.plugin.entrypoint.dependency.MetaDependencyTree;
import io.papermc.paper.plugin.provider.PluginProvider;
import java.util.List;

public interface ProviderLoadingStrategy<P> {
    public List<ProviderPair<P>> loadProviders(List<PluginProvider<P>> var1, MetaDependencyTree var2);

    public record ProviderPair<P>(PluginProvider<P> provider, P provided) {
        private static transient /* synthetic */ String XsoGAFcheM = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";
    }
}

