/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.plugin.loader;

import io.papermc.paper.plugin.bootstrap.PluginProviderContext;
import io.papermc.paper.plugin.loader.library.ClassPathLibrary;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface PluginClasspathBuilder {
    @Contract(value="_ -> this")
    public PluginClasspathBuilder addLibrary(ClassPathLibrary var1);

    public PluginProviderContext getContext();
}

