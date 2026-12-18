// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.set;

import java.util.Iterator;
import java.util.Collection;

public sealed interface RegistryValueSet<T> extends Iterable<T>, RegistrySet<T> permits RegistryValueSetImpl
{
    default int size() {
        return this.values().size();
    }
    
    Collection<T> values();
    
    default Iterator<T> iterator() {
        return this.values().iterator();
    }
}
