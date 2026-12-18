// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface RegistryBuilderFactory<T, B extends RegistryBuilder<T>>
{
    @Contract("-> new")
    B empty();
    
    @Contract("_ -> new")
    B copyFrom(final TypedKey<T> p0);
}
