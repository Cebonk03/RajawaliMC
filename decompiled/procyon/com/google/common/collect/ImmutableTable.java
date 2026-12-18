// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.collect;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import com.google.errorprone.annotations.DoNotMock;
import java.util.Set;
import java.util.Collection;
import java.io.InvalidObjectException;
import java.io.ObjectInputStream;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import com.google.errorprone.annotations.DoNotCall;
import java.util.Map;
import com.google.common.base.MoreObjects;
import java.util.Spliterator;
import com.google.common.base.Preconditions;
import java.util.Iterator;
import java.util.function.BinaryOperator;
import java.util.stream.Collector;
import java.util.function.Function;
import com.google.common.annotations.J2ktIncompatible;
import com.google.common.annotations.GwtIncompatible;
import com.google.common.annotations.GwtCompatible;
import java.io.Serializable;

@GwtCompatible
public abstract class ImmutableTable<R, C, V> extends AbstractTable<R, C, V> implements Serializable
{
    @GwtIncompatible
    @J2ktIncompatible
    private static final long serialVersionUID = -889275714L;
    
    public static <T, R, C, V> Collector<T, ?, ImmutableTable<R, C, V>> toImmutableTable(final Function<? super T, ? extends R> rowFunction, final Function<? super T, ? extends C> columnFunction, final Function<? super T, ? extends V> valueFunction) {
        return TableCollectors.toImmutableTable((Function)rowFunction, (Function)columnFunction, (Function)valueFunction);
    }
    
    public static <T, R, C, V> Collector<T, ?, ImmutableTable<R, C, V>> toImmutableTable(final Function<? super T, ? extends R> rowFunction, final Function<? super T, ? extends C> columnFunction, final Function<? super T, ? extends V> valueFunction, final BinaryOperator<V> mergeFunction) {
        return TableCollectors.toImmutableTable((Function)rowFunction, (Function)columnFunction, (Function)valueFunction, (BinaryOperator)mergeFunction);
    }
    
    public static <R, C, V> ImmutableTable<R, C, V> of() {
        return (ImmutableTable<R, C, V>)SparseImmutableTable.EMPTY;
    }
    
    public static <R, C, V> ImmutableTable<R, C, V> of(final R rowKey, final C columnKey, final V value) {
        return new SingletonImmutableTable<R, C, V>(rowKey, columnKey, value);
    }
    
    public static <R, C, V> ImmutableTable<R, C, V> copyOf(final Table<? extends R, ? extends C, ? extends V> table) {
        if (table instanceof ImmutableTable) {
            final ImmutableTable<R, C, V> parameterizedTable = (ImmutableTable)table;
            return parameterizedTable;
        }
        return copyOf((Iterable<? extends Table.Cell<? extends R, ? extends C, ? extends V>>)table.cellSet());
    }
    
    static <R, C, V> ImmutableTable<R, C, V> copyOf(final Iterable<? extends Table.Cell<? extends R, ? extends C, ? extends V>> cells) {
        final Builder<R, C, V> builder = builder();
        for (final Table.Cell<? extends R, ? extends C, ? extends V> cell : cells) {
            builder.put(cell);
        }
        return builder.buildOrThrow();
    }
    
    public static <R, C, V> Builder<R, C, V> builder() {
        return new Builder<R, C, V>();
    }
    
    static <R, C, V> Table.Cell<R, C, V> cellOf(final R rowKey, final C columnKey, final V value) {
        return Tables.immutableCell((R)Preconditions.checkNotNull((R)rowKey, (Object)"rowKey"), (C)Preconditions.checkNotNull((C)columnKey, (Object)"columnKey"), (V)Preconditions.checkNotNull((V)value, (Object)"value"));
    }
    
    ImmutableTable() {
    }
    
    @Override
    public ImmutableSet<Table.Cell<R, C, V>> cellSet() {
        return (ImmutableSet)super.cellSet();
    }
    
    @Override
    abstract ImmutableSet<Table.Cell<R, C, V>> createCellSet();
    
    @Override
    final UnmodifiableIterator<Table.Cell<R, C, V>> cellIterator() {
        throw new AssertionError((Object)"should never be called");
    }
    
    @Override
    final Spliterator<Table.Cell<R, C, V>> cellSpliterator() {
        throw new AssertionError((Object)"should never be called");
    }
    
    @Override
    public ImmutableCollection<V> values() {
        return (ImmutableCollection)super.values();
    }
    
    @Override
    abstract ImmutableCollection<V> createValues();
    
    @Override
    final Iterator<V> valuesIterator() {
        throw new AssertionError((Object)"should never be called");
    }
    
    @Override
    public ImmutableMap<R, V> column(final C columnKey) {
        Preconditions.checkNotNull(columnKey, (Object)"columnKey");
        return MoreObjects.firstNonNull(this.columnMap().get(columnKey), ImmutableMap.of());
    }
    
    @Override
    public ImmutableSet<C> columnKeySet() {
        return this.columnMap().keySet();
    }
    
    @Override
    public abstract ImmutableMap<C, Map<R, V>> columnMap();
    
    @Override
    public ImmutableMap<C, V> row(final R rowKey) {
        Preconditions.checkNotNull(rowKey, (Object)"rowKey");
        return MoreObjects.firstNonNull(this.rowMap().get(rowKey), ImmutableMap.of());
    }
    
    @Override
    public ImmutableSet<R> rowKeySet() {
        return this.rowMap().keySet();
    }
    
    @Override
    public abstract ImmutableMap<R, Map<C, V>> rowMap();
    
    @Override
    public boolean contains(final Object rowKey, final Object columnKey) {
        return this.get() != null;
    }
    
    @Override
    public boolean containsValue(final Object value) {
        return this.values().contains(value);
    }
    
    @Deprecated
    @DoNotCall("Always throws UnsupportedOperationException")
    @Override
    public final void clear() {
        throw new UnsupportedOperationException();
    }
    
    @Deprecated
    @CanIgnoreReturnValue
    @DoNotCall("Always throws UnsupportedOperationException")
    @Override
    public final V put(final R rowKey, final C columnKey, final V value) {
        throw new UnsupportedOperationException();
    }
    
    @Deprecated
    @DoNotCall("Always throws UnsupportedOperationException")
    @Override
    public final void putAll(final Table<? extends R, ? extends C, ? extends V> table) {
        throw new UnsupportedOperationException();
    }
    
    @Deprecated
    @CanIgnoreReturnValue
    @DoNotCall("Always throws UnsupportedOperationException")
    @Override
    public final V remove(final Object rowKey, final Object columnKey) {
        throw new UnsupportedOperationException();
    }
    
    @J2ktIncompatible
    @GwtIncompatible
    abstract Object writeReplace();
    
    @GwtIncompatible
    @J2ktIncompatible
    private void readObject(final ObjectInputStream stream) throws InvalidObjectException {
        throw new InvalidObjectException("Use SerializedForm");
    }
    
    @DoNotMock
    public static final class Builder<R, C, V>
    {
        private final List<Table.Cell<R, C, V>> cells;
        private Comparator<? super R> rowComparator;
        private Comparator<? super C> columnComparator;
        
        public Builder() {
            this.cells = new ArrayList<Table.Cell<R, C, V>>();
        }
        
        @CanIgnoreReturnValue
        public Builder<R, C, V> orderRowsBy(final Comparator<? super R> rowComparator) {
            this.rowComparator = Preconditions.checkNotNull(rowComparator, (Object)"rowComparator");
            return this;
        }
        
        @CanIgnoreReturnValue
        public Builder<R, C, V> orderColumnsBy(final Comparator<? super C> columnComparator) {
            this.columnComparator = Preconditions.checkNotNull(columnComparator, (Object)"columnComparator");
            return this;
        }
        
        @CanIgnoreReturnValue
        public Builder<R, C, V> put(final R rowKey, final C columnKey, final V value) {
            this.cells.add(ImmutableTable.cellOf(rowKey, columnKey, value));
            return this;
        }
        
        @CanIgnoreReturnValue
        public Builder<R, C, V> put(final Table.Cell<? extends R, ? extends C, ? extends V> cell) {
            if (cell instanceof Tables.ImmutableCell) {
                Preconditions.checkNotNull(cell.getRowKey(), (Object)"row");
                Preconditions.checkNotNull(cell.getColumnKey(), (Object)"column");
                Preconditions.checkNotNull(cell.getValue(), (Object)"value");
                final Table.Cell<R, C, V> immutableCell = (Table.Cell<R, C, V>)cell;
                this.cells.add(immutableCell);
            }
            else {
                this.put(cell.getRowKey(), cell.getColumnKey(), cell.getValue());
            }
            return this;
        }
        
        @CanIgnoreReturnValue
        public Builder<R, C, V> putAll(final Table<? extends R, ? extends C, ? extends V> table) {
            for (final Table.Cell<? extends R, ? extends C, ? extends V> cell : table.cellSet()) {
                this.put(cell);
            }
            return this;
        }
        
        @CanIgnoreReturnValue
        Builder<R, C, V> combine(final Builder<R, C, V> other) {
            this.cells.addAll(other.cells);
            return this;
        }
        
        public ImmutableTable<R, C, V> build() {
            return this.buildOrThrow();
        }
        
        public ImmutableTable<R, C, V> buildOrThrow() {
            final int size = this.cells.size();
            switch (size) {
                case 0: {
                    return ImmutableTable.of();
                }
                case 1: {
                    return new SingletonImmutableTable<R, C, V>(Iterables.getOnlyElement(this.cells));
                }
                default: {
                    return RegularImmutableTable.forCells(this.cells, this.rowComparator, this.columnComparator);
                }
            }
        }
    }
}
