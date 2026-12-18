// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.collect;

import java.util.Objects;
import com.google.common.annotations.GwtCompatible;
import java.util.Map;

@GwtCompatible
abstract class AbstractMapEntry<K, V> implements Map.Entry<K, V>
{
    @ParametricNullness
    @Override
    public abstract K getKey();
    
    @ParametricNullness
    @Override
    public abstract V getValue();
    
    @ParametricNullness
    @Override
    public V setValue(@ParametricNullness final V value) {
        throw new UnsupportedOperationException();
    }
    
    @Override
    public boolean equals(final Object object) {
        if (object instanceof Map.Entry) {
            final Map.Entry<?, ?> that = (Map.Entry<?, ?>)object;
            return Objects.equals(this.getKey(), that.getKey()) && Objects.equals(this.getValue(), that.getValue());
        }
        return false;
    }
    
    @Override
    public int hashCode() {
        final K k = this.getKey();
        final V v = this.getValue();
        return ((k == null) ? 0 : k.hashCode()) ^ ((v == null) ? 0 : v.hashCode());
    }
    
    @Override
    public String toString() {
        return this.getKey() + "=" + this.getValue();
    }
}
