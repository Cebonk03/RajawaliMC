/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.plugin.provider.entrypoint;

import io.papermc.paper.plugin.configuration.PluginMeta;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Internal
public interface DependencyContext {
    public boolean isTransitiveDependency(PluginMeta var1, PluginMeta var2);

    public boolean hasDependency(String var1);
}

