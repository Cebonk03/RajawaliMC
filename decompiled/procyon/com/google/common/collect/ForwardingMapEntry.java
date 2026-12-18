// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.collect;

import java.util.Objects;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import com.google.common.annotations.GwtCompatible;
import java.util.Map;

@GwtCompatible
public abstract class ForwardingMapEntry<K, V> extends ForwardingObject implements Map.Entry<K, V>
{
    protected ForwardingMapEntry() {
    }
    
    @Override
    protected abstract Map.Entry<K, V> delegate();
    
    @ParametricNullness
    @Override
    public K getKey() {
        return this.delegate().getKey();
    }
    
    @ParametricNullness
    @Override
    public V getValue() {
        return this.delegate().getValue();
    }
    
    @ParametricNullness
    @CanIgnoreReturnValue
    @Override
    public V setValue(@ParametricNullness final V value) {
        return this.delegate().setValue(value);
    }
    
    @Override
    public boolean equals(final Object object) {
        return this.delegate().equals(object);
    }
    
    @Override
    public int hashCode() {
        return this.delegate().hashCode();
    }
    
    protected boolean standardEquals(final Object object) {
        if (object instanceof Map.Entry) {
            final Map.Entry<?, ?> that = (Map.Entry<?, ?>)object;
            return Objects.equals(this.getKey(), that.getKey()) && Objects.equals(this.getValue(), that.getValue());
        }
        return false;
    }
    
    protected int standardHashCode() {
        final K k = this.getKey();
        final V v = this.getValue();
        return ((k == null) ? 0 : k.hashCode()) ^ ((v == null) ? 0 : v.hashCode());
    }
    
    protected String standardToString() {
        return this.getKey() + "=" + this.getValue();
    }
}
