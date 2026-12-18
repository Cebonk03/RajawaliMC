// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.lifecycle.event.handler.configuration;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.ApiStatus;
import io.papermc.paper.plugin.lifecycle.event.LifecycleEventOwner;

@ApiStatus.NonExtendable
public interface PrioritizedLifecycleEventHandlerConfiguration<O extends LifecycleEventOwner> extends LifecycleEventHandlerConfiguration<O>
{
    @Contract("_ -> this")
    PrioritizedLifecycleEventHandlerConfiguration<O> priority(final int p0);
    
    @Contract("-> this")
    PrioritizedLifecycleEventHandlerConfiguration<O> monitor();
}
