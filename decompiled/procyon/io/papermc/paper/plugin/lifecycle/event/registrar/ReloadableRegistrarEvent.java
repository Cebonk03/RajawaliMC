// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.lifecycle.event.registrar;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.NonExtendable
public interface ReloadableRegistrarEvent<R extends Registrar> extends RegistrarEvent<R>
{
    @Contract(pure = true)
    Cause cause();
    
    public enum Cause
    {
        INITIAL, 
        RELOAD;
    }
}
