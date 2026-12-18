// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether;

import java.util.function.Supplier;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public final class DefaultSessionData implements SessionData
{
    private final ConcurrentMap<Object, Object> data;
    
    public DefaultSessionData() {
        this.data = new ConcurrentHashMap<Object, Object>();
    }
    
    @Override
    public void set(final Object key, final Object value) {
        Objects.requireNonNull(key, "key cannot be null");
        if (value != null) {
            this.data.put(key, value);
        }
        else {
            this.data.remove(key);
        }
    }
    
    @Override
    public boolean set(final Object key, final Object oldValue, final Object newValue) {
        Objects.requireNonNull(key, "key cannot be null");
        if (newValue != null) {
            if (oldValue == null) {
                return this.data.putIfAbsent(key, newValue) == null;
            }
            return this.data.replace(key, oldValue, newValue);
        }
        else {
            if (oldValue == null) {
                return !this.data.containsKey(key);
            }
            return this.data.remove(key, oldValue);
        }
    }
    
    @Override
    public Object get(final Object key) {
        Objects.requireNonNull(key, "key cannot be null");
        return this.data.get(key);
    }
    
    @Override
    public Object computeIfAbsent(final Object key, final Supplier<Object> supplier) {
        return this.data.computeIfAbsent(key, k -> supplier.get());
    }
}
