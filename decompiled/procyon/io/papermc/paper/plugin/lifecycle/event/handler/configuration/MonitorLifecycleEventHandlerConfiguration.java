// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.lifecycle.event.handler.configuration;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.ApiStatus;
import io.papermc.paper.plugin.lifecycle.event.LifecycleEventOwner;

@ApiStatus.NonExtendable
public interface MonitorLifecycleEventHandlerConfiguration<O extends LifecycleEventOwner> extends LifecycleEventHandlerConfiguration<O>
{
    @Contract("-> this")
    MonitorLifecycleEventHandlerConfiguration<O> monitor();
}
