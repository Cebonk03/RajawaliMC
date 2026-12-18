// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.collect;

import java.util.Objects;
import java.util.function.Function;
import java.util.Spliterators;
import java.util.Collection;
import java.util.Spliterator;
import java.util.LinkedHashMap;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import com.google.common.base.Preconditions;
import java.util.Iterator;
import com.google.common.annotations.J2ktIncompatible;
import com.google.common.annotations.GwtIncompatible;
import com.google.errorprone.annotations.concurrent.LazyInit;
import java.util.Set;
import com.google.common.base.Supplier;
import java.util.Map;
import com.google.common.annotations.GwtCompatible;
import java.io.Serializable;

@GwtCompatible
class StandardTable<R, C, V> extends AbstractTable<R, C, V> implements Serializable
{
    final Map<R, Map<C, V>> backingMap;
    final Supplier<? extends Map<C, V>> factory;
    @LazyInit
    private transient Set<C> columnKeySet;
    @LazyInit
    private transient Map<R, Map<C, V>> rowMap;
    @LazyInit
    private transient StandardTable.ColumnMap columnMap;
    @GwtIncompatible
    @J2ktIncompatible
    private static final long serialVersionUID = 0L;
    
    StandardTable(final Map<R, Map<C, V>> backingMap, final Supplier<? extends Map<C, V>> factory) {
        this.backingMap = backingMap;
        this.factory = factory;
    }
    
    @Override
    public boolean contains(final Object rowKey, final Object columnKey) {
        return rowKey != null && columnKey != null && super.contains(rowKey, columnKey);
    }
    
    @Override
    public boolean containsColumn(final Object columnKey) {
        if (columnKey == null) {
            return false;
        }
        for (final Map<C, V> map : this.backingMap.values()) {
            if (Maps.safeContainsKey(map, columnKey)) {
                return true;
            }
        }
        return false;
    }
    
    @Override
    public boolean containsRow(final Object rowKey) {
        return rowKey != null && Maps.safeContainsKey(this.backingMap, rowKey);
    }
    
    @Override
    public boolean containsValue(final Object value) {
        return value != null && super.containsValue(value);
    }
    
    @Override
    public V get(final Object rowKey, final Object columnKey) {
        return (rowKey == null || columnKey == null) ? null : super.get(rowKey, columnKey);
    }
    
    @Override
    public boolean isEmpty() {
        return this.backingMap.isEmpty();
    }
    
    @Override
    public int size() {
        int size = 0;
        for (final Map<C, V> map : this.backingMap.values()) {
            size += map.size();
        }
        return size;
    }
    
    @Override
    public void clear() {
        this.backingMap.clear();
    }
    
    private Map<C, V> getOrCreate(final R rowKey) {
        Map<C, V> map = this.backingMap.get(rowKey);
        if (map == null) {
            map = (Map)this.factory.get();
            this.backingMap.put(rowKey, map);
        }
        return map;
    }
    
    @CanIgnoreReturnValue
    @Override
    public V put(final R rowKey, final C columnKey, final V value) {
        Preconditions.checkNotNull(rowKey);
        Preconditions.checkNotNull(columnKey);
        Preconditions.checkNotNull(value);
        return this.getOrCreate(rowKey).put(columnKey, value);
    }
    
    @CanIgnoreReturnValue
    @Override
    public V remove(final Object rowKey, final Object columnKey) {
        if (rowKey == null || columnKey == null) {
            return null;
        }
        final Map<C, V> map = Maps.safeGet(this.backingMap, rowKey);
        if (map == null) {
            return null;
        }
        final V value = map.remove(columnKey);
        if (map.isEmpty()) {
            this.backingMap.remove(rowKey);
        }
        return value;
    }
    
    @CanIgnoreReturnValue
    private Map<R, V> removeColumn(final Object column) {
        final Map<R, V> output = new LinkedHashMap<R, V>();
        final Iterator<Map.Entry<R, Map<C, V>>> iterator = this.backingMap.entrySet().iterator();
        while (iterator.hasNext()) {
            final Map.Entry<R, Map<C, V>> entry = iterator.next();
            final V value = (V)entry.getValue().remove(column);
            if (value != null) {
                output.put(entry.getKey(), value);
                if (!entry.getValue().isEmpty()) {
                    continue;
                }
                iterator.remove();
            }
        }
        return output;
    }
    
    private boolean containsMapping(final Object rowKey, final Object columnKey, final Object value) {
        return value != null && value.equals(this.get(rowKey, columnKey));
    }
    
    private boolean removeMapping(final Object rowKey, final Object columnKey, final Object value) {
        if (this.containsMapping(rowKey, columnKey, value)) {
            this.remove(rowKey, columnKey);
            return true;
        }
        return false;
    }
    
    @Override
    public Set<Table.Cell<R, C, V>> cellSet() {
        return super.cellSet();
    }
    
    @Override
    Iterator<Table.Cell<R, C, V>> cellIterator() {
        return (Iterator<Table.Cell<R, C, V>>)new StandardTable.CellIterator(this, (StandardTable.StandardTable$1)null);
    }
    
    @Override
    Spliterator<Table.Cell<R, C, V>> cellSpliterator() {
        return CollectSpliterators.flatMap(this.backingMap.entrySet().spliterator(), rowEntry -> CollectSpliterators.map((Spliterator<Object>)rowEntry.getValue().entrySet().spliterator(), columnEntry -> Tables.immutableCell(rowEntry.getKey(), columnEntry.getKey(), columnEntry.getValue())), 65, this.size());
    }
    
    @Override
    public Map<C, V> row(final R rowKey) {
        return new Row(rowKey);
    }
    
    @Override
    public Map<R, V> column(final C columnKey) {
        return (Map<R, V>)new StandardTable.Column(this, (Object)columnKey);
    }
    
    @Override
    public Set<R> rowKeySet() {
        return this.rowMap().keySet();
    }
    
    @Override
    public Set<C> columnKeySet() {
        final Set<C> result = this.columnKeySet;
        return (result == null) ? (this.columnKeySet = (Set<C>)new StandardTable.ColumnKeySet(this, (StandardTable.StandardTable$1)null)) : result;
    }
    
    Iterator<C> createColumnKeyIterator() {
        return (Iterator<C>)new StandardTable.ColumnKeyIterator(this, (StandardTable.StandardTable$1)null);
    }
    
    @Override
    public Collection<V> values() {
        return super.values();
    }
    
    @Override
    public Map<R, Map<C, V>> rowMap() {
        final Map<R, Map<C, V>> result = this.rowMap;
        return (result == null) ? (this.rowMap = this.createRowMap()) : result;
    }
    
    Map<R, Map<C, V>> createRowMap() {
        return new RowMap();
    }
    
    @Override
    public Map<C, Map<R, V>> columnMap() {
        final StandardTable.ColumnMap result = this.columnMap;
        return (Map<C, Map<R, V>>)((result == null) ? (this.columnMap = new StandardTable.ColumnMap(this, (StandardTable.StandardTable$1)null)) : result);
    }
    
    private abstract class TableSet<T> extends Sets.ImprovedAbstractSet<T>
    {
        @Override
        public boolean isEmpty() {
            return StandardTable.this.backingMap.isEmpty();
        }
        
        @Override
        public void clear() {
            StandardTable.this.backingMap.clear();
        }
    }
    
    class Row extends Maps.IteratorBasedAbstractMap<C, V>
    {
        final R rowKey;
        Map<C, V> backingRowMap;
        
        Row(final R rowKey) {
            this.rowKey = Preconditions.checkNotNull(rowKey);
        }
        
        final void updateBackingRowMapField() {
            if (this.backingRowMap == null || (this.backingRowMap.isEmpty() && StandardTable.this.backingMap.containsKey(this.rowKey))) {
                this.backingRowMap = this.computeBackingRowMap();
            }
        }
        
        Map<C, V> computeBackingRowMap() {
            return StandardTable.this.backingMap.get(this.rowKey);
        }
        
        void maintainEmptyInvariant() {
            this.updateBackingRowMapField();
            if (this.backingRowMap != null && this.backingRowMap.isEmpty()) {
                StandardTable.this.backingMap.remove(this.rowKey);
                this.backingRowMap = null;
            }
        }
        
        @Override
        public boolean containsKey(final Object key) {
            this.updateBackingRowMapField();
            return key != null && this.backingRowMap != null && Maps.safeContainsKey(this.backingRowMap, key);
        }
        
        @Override
        public V get(final Object key) {
            this.updateBackingRowMapField();
            return (key != null && this.backingRowMap != null) ? Maps.safeGet(this.backingRowMap, key) : null;
        }
        
        @Override
        public V put(final C key, final V value) {
            Preconditions.checkNotNull(key);
            Preconditions.checkNotNull(value);
            if (this.backingRowMap != null && !this.backingRowMap.isEmpty()) {
                return this.backingRowMap.put(key, value);
            }
            return StandardTable.this.put(this.rowKey, key, value);
        }
        
        @Override
        public V remove(final Object key) {
            this.updateBackingRowMapField();
            if (this.backingRowMap == null) {
                return null;
            }
            final V result = Maps.safeRemove(this.backingRowMap, key);
            this.maintainEmptyInvariant();
            return result;
        }
        
        @Override
        public void clear() {
            this.updateBackingRowMapField();
            if (this.backingRowMap != null) {
                this.backingRowMap.clear();
            }
            this.maintainEmptyInvariant();
        }
        
        @Override
        public int size() {
            this.updateBackingRowMapField();
            return (this.backingRowMap == null) ? 0 : this.backingRowMap.size();
        }
        
        @Override
        Iterator<Map.Entry<C, V>> entryIterator() {
            this.updateBackingRowMapField();
            if (this.backingRowMap == null) {
                return Iterators.emptyModifiableIterator();
            }
            final Iterator<Map.Entry<C, V>> iterator = this.backingRowMap.entrySet().iterator();
            return new Iterator<Map.Entry<C, V>>() {
                @Override
                public boolean hasNext() {
                    return iterator.hasNext();
                }
                
                @Override
                public Map.Entry<C, V> next() {
                    return Row.this.wrapEntry(iterator.next());
                }
                
                @Override
                public void remove() {
                    iterator.remove();
                    Row.this.maintainEmptyInvariant();
                }
            };
        }
        
        @Override
        Spliterator<Map.Entry<C, V>> entrySpliterator() {
            this.updateBackingRowMapField();
            if (this.backingRowMap == null) {
                return Spliterators.emptySpliterator();
            }
            return CollectSpliterators.map(this.backingRowMap.entrySet().spliterator(), (Function<? super Map.Entry<C, V>, ? extends Map.Entry<C, V>>)this::wrapEntry);
        }
        
        Map.Entry<C, V> wrapEntry(final Map.Entry<C, V> entry) {
            return new ForwardingMapEntry<C, V>() {
                @Override
                protected Map.Entry<C, V> delegate() {
                    return entry;
                }
                
                @Override
                public V setValue(final V value) {
                    return super.setValue(Preconditions.checkNotNull(value));
                }
                
                @Override
                public boolean equals(final Object object) {
                    return this.standardEquals(object);
                }
            };
        }
    }
    
    class RowMap extends Maps.ViewCachingAbstractMap<R, Map<C, V>>
    {
        @Override
        public boolean containsKey(final Object key) {
            return StandardTable.this.containsRow(key);
        }
        
        @Override
        public Map<C, V> get(final Object key) {
            return StandardTable.this.containsRow(key) ? StandardTable.this.row(Objects.requireNonNull(key)) : null;
        }
        
        @Override
        public Map<C, V> remove(final Object key) {
            return (key == null) ? null : StandardTable.this.backingMap.remove(key);
        }
        
        protected Set<Map.Entry<R, Map<C, V>>> createEntrySet() {
            return new EntrySet((StandardTable.StandardTable$1)null);
        }
        
        private final class EntrySet extends TableSet<Map.Entry<R, Map<C, V>>>
        {
            private EntrySet() {
                super((StandardTable.StandardTable$1)null);
            }
            
            @Override
            public Iterator<Map.Entry<R, Map<C, V>>> iterator() {
                final Set<R> keySet = StandardTable.this.backingMap.keySet();
                final StandardTable this$0 = StandardTable.this;
                Objects.requireNonNull(this$0);
                return (Iterator<Map.Entry<R, Map<C, V>>>)Maps.asMapEntryIterator(keySet, this$0::row);
            }
            
            @Override
            public int size() {
                return StandardTable.this.backingMap.size();
            }
            
            @Override
            public boolean contains(final Object obj) {
                if (obj instanceof Map.Entry) {
                    final Map.Entry<?, ?> entry = (Map.Entry<?, ?>)obj;
                    return entry.getKey() != null && entry.getValue() instanceof Map && Collections2.safeContains(StandardTable.this.backingMap.entrySet(), entry);
                }
                return false;
            }
            
            @Override
            public boolean remove(final Object obj) {
                if (obj instanceof Map.Entry) {
                    final Map.Entry<?, ?> entry = (Map.Entry<?, ?>)obj;
                    return entry.getKey() != null && entry.getValue() instanceof Map && StandardTable.this.backingMap.entrySet().remove(entry);
                }
                return false;
            }
        }
    }
}
