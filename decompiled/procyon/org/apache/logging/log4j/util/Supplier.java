// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.util;

@FunctionalInterface
@InternalApi
public interface Supplier<T> extends java.util.function.Supplier<T>
{
    T get();
}
