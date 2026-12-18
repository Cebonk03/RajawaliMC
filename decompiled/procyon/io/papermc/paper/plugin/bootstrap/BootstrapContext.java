// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.bootstrap;

import io.papermc.paper.plugin.lifecycle.event.LifecycleEventManager;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;
import io.papermc.paper.plugin.lifecycle.event.LifecycleEventOwner;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface BootstrapContext extends PluginProviderContext, LifecycleEventOwner
{
    LifecycleEventManager<BootstrapContext> getLifecycleManager();
}
