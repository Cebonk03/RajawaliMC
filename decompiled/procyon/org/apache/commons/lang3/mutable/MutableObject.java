// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.commons.lang3.mutable;

import java.util.Objects;
import java.io.Serializable;

public class MutableObject<T> implements Mutable<T>, Serializable
{
    private static final long serialVersionUID = 86241875189L;
    private T value;
    
    public MutableObject() {
    }
    
    public MutableObject(final T value) {
        this.value = value;
    }
    
    @Override
    public boolean equals(final Object obj) {
        if (obj == null) {
            return false;
        }
        if (this == obj) {
            return true;
        }
        if (this.getClass() == obj.getClass()) {
            final MutableObject<?> that = (MutableObject<?>)obj;
            return Objects.equals(this.value, that.value);
        }
        return false;
    }
    
    @Deprecated
    @Override
    public T getValue() {
        return this.value;
    }
    
    @Override
    public int hashCode() {
        return Objects.hashCode(this.value);
    }
    
    @Override
    public void setValue(final T value) {
        this.value = value;
    }
    
    @Override
    public String toString() {
        return Objects.toString(this.value);
    }
}
