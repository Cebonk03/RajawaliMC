// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.collect;

import java.util.Iterator;
import com.google.common.annotations.GwtIncompatible;
import com.google.common.annotations.J2ktIncompatible;
import com.google.common.base.Preconditions;
import java.util.function.Consumer;
import java.util.Map;
import java.util.Spliterator;
import com.google.common.annotations.GwtCompatible;

@GwtCompatible
final class ImmutableMapKeySet<K, V> extends IndexedImmutableSet<K>
{
    private final ImmutableMap<K, V> map;
    
    ImmutableMapKeySet(final ImmutableMap<K, V> map) {
        this.map = map;
    }
    
    @Override
    public int size() {
        return this.map.size();
    }
    
    @Override
    public UnmodifiableIterator<K> iterator() {
        return this.map.keyIterator();
    }
    
    @Override
    public Spliterator<K> spliterator() {
        return this.map.keySpliterator();
    }
    
    @Override
    public boolean contains(final Object object) {
        return this.map.containsKey(object);
    }
    
    @Override
    K get(final int index) {
        return this.map.entrySet().asList().get(index).getKey();
    }
    
    @Override
    public void forEach(final Consumer<? super K> action) {
        Preconditions.checkNotNull(action);
        this.map.forEach((k, v) -> action.accept(k));
    }
    
    @Override
    boolean isPartialView() {
        return true;
    }
    
    @J2ktIncompatible
    @GwtIncompatible
    @Override
    Object writeReplace() {
        return super.writeReplace();
    }
}
