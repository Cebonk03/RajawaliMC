// 
// Decompiled by Procyon v0.6.0
// 

package net.kyori.option;

import java.util.Objects;
import net.kyori.option.value.ValueType;

final class OptionImpl<V> implements Option<V>
{
    private final String id;
    private final ValueType<V> type;
    private final V defaultValue;
    
    OptionImpl(final String id, final ValueType<V> type, final V defaultValue) {
        this.id = id;
        this.type = type;
        this.defaultValue = defaultValue;
    }
    
    @Override
    public String id() {
        return this.id;
    }
    
    @Override
    public ValueType<V> valueType() {
        return this.type;
    }
    
    @Override
    public V defaultValue() {
        return this.defaultValue;
    }
    
    @Override
    public boolean equals(final Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || this.getClass() != other.getClass()) {
            return false;
        }
        final OptionImpl<?> that = (OptionImpl<?>)other;
        return Objects.equals(this.id, that.id) && Objects.equals(this.type, that.type);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(this.id, this.type);
    }
    
    @Override
    public String toString() {
        return this.getClass().getSimpleName() + "{id=" + this.id + ",type=" + this.type + ",defaultValue=" + this.defaultValue + '}';
    }
}
