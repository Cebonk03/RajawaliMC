// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.context;

import org.jetbrains.annotations.Contract;
import java.util.NoSuchElementException;
import java.util.Iterator;
import java.util.Map;

public class ContextMap
{
    private final Object[] params;
    
    ContextMap(final Object[] params) {
        this.params = params;
    }
    
    ContextMap(final Map<ContextKey<?>, Object> params) {
        this.params = new Object[ContextKey.CONTEXT_KEY_COUNTER];
        for (final Map.Entry<ContextKey<?>, Object> entry : params.entrySet()) {
            this.params[entry.getKey().id] = entry.getValue();
        }
    }
    
    public boolean has(final ContextKey<?> key) {
        return this.params[key.id] != null;
    }
    
    public <T> T getOrThrow(final ContextKey<T> key) {
        final T object = (T)this.params[key.id];
        if (object == null) {
            throw new NoSuchElementException(key.name().toString());
        }
        return object;
    }
    
    public <T> T getOptional(final ContextKey<T> key) {
        return (T)this.params[key.id];
    }
    
    @Contract("_,!null->!null; _,_->_")
    public <T> T getOrDefault(final ContextKey<T> key, final T defaultValue) {
        final T value = (T)this.params[key.id];
        if (value != null) {
            return value;
        }
        return defaultValue;
    }
    
    public static class Builder
    {
        private final Object[] params;
        
        public Builder() {
            this.params = new Object[ContextKey.CONTEXT_KEY_COUNTER];
        }
        
        public <T> Builder withParameter(final ContextKey<T> key, final T value) {
            this.params[key.id] = value;
            return this;
        }
        
        public <T> Builder withOptionalParameter(final ContextKey<T> key, final T value) {
            this.params[key.id] = value;
            return this;
        }
        
        public <T> T getParameter(final ContextKey<T> key) {
            final T object = (T)this.params[key.id];
            if (object == null) {
                throw new NoSuchElementException(key.name().toString());
            }
            return object;
        }
        
        public <T> T getOptionalParameter(final ContextKey<T> key) {
            return (T)this.params[key.id];
        }
        
        public ContextMap create(final ContextKeySet contextKeySet) {
            return new ContextMap(this.params);
        }
    }
}
