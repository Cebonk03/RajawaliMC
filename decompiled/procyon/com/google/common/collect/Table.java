// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.collect;

import java.util.Collection;
import java.util.Set;
import java.util.Map;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import com.google.errorprone.annotations.CompatibleWith;
import com.google.common.annotations.GwtCompatible;
import com.google.errorprone.annotations.DoNotMock;

@DoNotMock("Use ImmutableTable, HashBasedTable, or another implementation")
@GwtCompatible
public interface Table<R, C, V>
{
    boolean contains(@CompatibleWith("R") final Object rowKey, @CompatibleWith("C") final Object columnKey);
    
    boolean containsRow(@CompatibleWith("R") final Object rowKey);
    
    boolean containsColumn(@CompatibleWith("C") final Object columnKey);
    
    boolean containsValue(@CompatibleWith("V") final Object value);
    
    V get(@CompatibleWith("R") final Object rowKey, @CompatibleWith("C") final Object columnKey);
    
    boolean isEmpty();
    
    int size();
    
    boolean equals(final Object obj);
    
    int hashCode();
    
    void clear();
    
    @CanIgnoreReturnValue
    V put(@ParametricNullness final R rowKey, @ParametricNullness final C columnKey, @ParametricNullness final V value);
    
    void putAll(final Table<? extends R, ? extends C, ? extends V> table);
    
    @CanIgnoreReturnValue
    V remove(@CompatibleWith("R") final Object rowKey, @CompatibleWith("C") final Object columnKey);
    
    Map<C, V> row(@ParametricNullness final R rowKey);
    
    Map<R, V> column(@ParametricNullness final C columnKey);
    
    Set<Cell<R, C, V>> cellSet();
    
    Set<R> rowKeySet();
    
    Set<C> columnKeySet();
    
    Collection<V> values();
    
    Map<R, Map<C, V>> rowMap();
    
    Map<C, Map<R, V>> columnMap();
    
    public interface Cell<R, C, V>
    {
        @ParametricNullness
        R getRowKey();
        
        @ParametricNullness
        C getColumnKey();
        
        @ParametricNullness
        V getValue();
        
        boolean equals(final Object obj);
        
        int hashCode();
    }
}
