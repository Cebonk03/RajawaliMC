/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.plugin.provider.configuration;

import io.papermc.paper.plugin.configuration.PluginMeta;
import java.util.List;
import org.jetbrains.annotations.NotNull;

public interface LoadOrderConfiguration {
    @NotNull
    public List<String> getLoadBefore();

    @NotNull
    public List<String> getLoadAfter();

    @NotNull
    public PluginMeta getMeta();
}

