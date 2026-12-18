/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.plugin.entrypoint;

import io.papermc.paper.plugin.entrypoint.Entrypoint;
import io.papermc.paper.plugin.provider.PluginProvider;

public interface EntrypointHandler {
    public <T> void register(Entrypoint<T> var1, PluginProvider<T> var2);

    public void enter(Entrypoint<?> var1);
}

