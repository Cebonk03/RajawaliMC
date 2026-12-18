/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.plugin.bootstrap;

import io.papermc.paper.plugin.bootstrap.PluginProviderContext;
import io.papermc.paper.plugin.lifecycle.event.LifecycleEventManager;
import io.papermc.paper.plugin.lifecycle.event.LifecycleEventOwner;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface BootstrapContext
extends PluginProviderContext,
LifecycleEventOwner {
    public LifecycleEventManager<BootstrapContext> getLifecycleManager();
}

