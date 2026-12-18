// 
// Decompiled by Procyon v0.6.0
// 

package joptsimple;

public interface ValueConverter<V>
{
    V convert(final String p0);
    
    default String revert(final Object value) {
        return String.valueOf(value);
    }
    
    Class<? extends V> valueType();
    
    String valuePattern();
}
