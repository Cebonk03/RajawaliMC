// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.lifecycle.event.registrar;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.ApiStatus;
import io.papermc.paper.plugin.lifecycle.event.LifecycleEvent;

@ApiStatus.NonExtendable
public interface RegistrarEvent<R extends Registrar> extends LifecycleEvent
{
    @Contract(pure = true)
    R registrar();
}
