/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.plugin.provider.type.paper;

import io.papermc.paper.plugin.configuration.PluginMeta;
import io.papermc.paper.plugin.provider.configuration.LoadOrderConfiguration;
import io.papermc.paper.plugin.provider.configuration.PaperPluginMeta;
import java.util.List;
import org.jetbrains.annotations.NotNull;

public class PaperLoadOrderConfiguration
implements LoadOrderConfiguration {
    private final PaperPluginMeta meta;
    private final List<String> loadBefore;
    private final List<String> loadAfter;
    private static transient /* synthetic */ String GFFitDVefm = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public PaperLoadOrderConfiguration(PaperPluginMeta meta) {
        this.meta = meta;
        this.loadBefore = this.meta.getLoadBeforePlugins();
        this.loadAfter = this.meta.getLoadAfterPlugins();
    }

    @Override
    @NotNull
    public List<String> getLoadBefore() {
        return this.loadBefore;
    }

    @Override
    @NotNull
    public List<String> getLoadAfter() {
        return this.loadAfter;
    }

    @Override
    @NotNull
    public PluginMeta getMeta() {
        return this.meta;
    }
}

