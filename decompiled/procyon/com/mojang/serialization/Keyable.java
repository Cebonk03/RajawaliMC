// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.serialization;

import java.util.function.Supplier;
import java.util.stream.Stream;

public interface Keyable
{
     <T> Stream<T> keys(final DynamicOps<T> p0);
    
    default Keyable forStrings(final Supplier<Stream<String>> keys) {
        return (Keyable)new Keyable.Keyable$1((Supplier)keys);
    }
}
