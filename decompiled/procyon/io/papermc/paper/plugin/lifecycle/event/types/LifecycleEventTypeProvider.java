// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.lifecycle.event.types;

import java.util.ServiceLoader;
import io.papermc.paper.plugin.lifecycle.event.LifecycleEvent;
import io.papermc.paper.plugin.lifecycle.event.LifecycleEventOwner;
import java.util.Optional;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
interface LifecycleEventTypeProvider
{
    public static final Optional<LifecycleEventTypeProvider> INSTANCE = ServiceLoader.load(LifecycleEventTypeProvider.class, LifecycleEventTypeProvider.class.getClassLoader()).findFirst();
    
    default LifecycleEventTypeProvider provider() {
        return LifecycleEventTypeProvider.INSTANCE.orElseThrow();
    }
    
     <O extends LifecycleEventOwner, E extends LifecycleEvent> LifecycleEventType.Monitorable<O, E> monitor(final String p0, final Class<? extends O> p1);
    
     <O extends LifecycleEventOwner, E extends LifecycleEvent> LifecycleEventType.Prioritizable<O, E> prioritized(final String p0, final Class<? extends O> p1);
    
    TagEventTypeProvider tagProvider();
}
