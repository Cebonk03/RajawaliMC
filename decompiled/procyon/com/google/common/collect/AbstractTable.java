// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.collect;

import java.util.function.Function;
import java.util.Spliterator;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import java.util.Iterator;
import java.util.Map;
import java.util.Collection;
import com.google.errorprone.annotations.concurrent.LazyInit;
import java.util.Set;
import com.google.common.annotations.GwtCompatible;

@GwtCompatible
abstract class AbstractTable<R, C, V> implements Table<R, C, V>
{
    @LazyInit
    private transient Set<Cell<R, C, V>> cellSet;
    @LazyInit
    private transient Collection<V> values;
    
    @Override
    public boolean containsRow(final Object rowKey) {
        return Maps.safeContainsKey(this.rowMap(), rowKey);
    }
    
    @Override
    public boolean containsColumn(final Object columnKey) {
        return Maps.safeContainsKey(this.columnMap(), columnKey);
    }
    
    @Override
    public Set<R> rowKeySet() {
        return this.rowMap().keySet();
    }
    
    @Override
    public Set<C> columnKeySet() {
        return this.columnMap().keySet();
    }
    
    @Override
    public boolean containsValue(final Object value) {
        for (final Map<C, V> row : this.rowMap().values()) {
            if (row.containsValue(value)) {
                return true;
            }
        }
        return false;
    }
    
    @Override
    public boolean contains(final Object rowKey, final Object columnKey) {
        final Map<C, V> row = Maps.safeGet(this.rowMap(), rowKey);
        return row != null && Maps.safeContainsKey(row, columnKey);
    }
    
    @Override
    public V get(final Object rowKey, final Object columnKey) {
        final Map<C, V> row = Maps.safeGet(this.rowMap(), rowKey);
        return (row == null) ? null : Maps.safeGet(row, columnKey);
    }
    
    @Override
    public boolean isEmpty() {
        return this.size() == 0;
    }
    
    @Override
    public void clear() {
        Iterators.clear(this.cellSet().iterator());
    }
    
    @CanIgnoreReturnValue
    @Override
    public V remove(final Object rowKey, final Object columnKey) {
        final Map<C, V> row = Maps.safeGet(this.rowMap(), rowKey);
        return (row == null) ? null : Maps.safeRemove(row, columnKey);
    }
    
    @CanIgnoreReturnValue
    @Override
    public V put(@ParametricNullness final R rowKey, @ParametricNullness final C columnKey, @ParametricNullness final V value) {
        return this.row(rowKey).put(columnKey, value);
    }
    
    @Override
    public void putAll(final Table<? extends R, ? extends C, ? extends V> table) {
        for (final Cell<? extends R, ? extends C, ? extends V> cell : table.cellSet()) {
            this.put(cell.getRowKey(), cell.getColumnKey(), cell.getValue());
        }
    }
    
    @Override
    public Set<Cell<R, C, V>> cellSet() {
        final Set<Cell<R, C, V>> result = this.cellSet;
        return (result == null) ? (this.cellSet = this.createCellSet()) : result;
    }
    
    Set<Cell<R, C, V>> createCellSet() {
        return (Set<Cell<R, C, V>>)new AbstractTable.CellSet(this, (AbstractTable.AbstractTable$1)null);
    }
    
    abstract Iterator<Cell<R, C, V>> cellIterator();
    
    abstract Spliterator<Cell<R, C, V>> cellSpliterator();
    
    @Override
    public Collection<V> values() {
        final Collection<V> result = this.values;
        return (result == null) ? (this.values = this.createValues()) : result;
    }
    
    Collection<V> createValues() {
        return (Collection<V>)new AbstractTable.Values(this, (AbstractTable.AbstractTable$1)null);
    }
    
    Iterator<V> valuesIterator() {
        return (Iterator<V>)new AbstractTable.AbstractTable$1(this, (Iterator)this.cellSet().iterator());
    }
    
    Spliterator<V> valuesSpliterator() {
        return CollectSpliterators.map(this.cellSpliterator(), (Function<? super Cell<R, C, V>, ? extends V>)Cell::getValue);
    }
    
    @Override
    public boolean equals(final Object obj) {
        return Tables.equalsImpl(this, obj);
    }
    
    @Override
    public int hashCode() {
        return this.cellSet().hashCode();
    }
    
    @Override
    public String toString() {
        return this.rowMap().toString();
    }
}
