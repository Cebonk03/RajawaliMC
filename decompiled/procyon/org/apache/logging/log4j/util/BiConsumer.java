// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.util;

@FunctionalInterface
public interface BiConsumer<K, V> extends java.util.function.BiConsumer<K, V>
{
    void accept(final K k, final V v);
}
