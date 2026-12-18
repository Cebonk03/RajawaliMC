// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.collect;

import java.util.Objects;
import com.google.common.annotations.GwtIncompatible;
import java.io.Serializable;
import com.google.common.annotations.J2ktIncompatible;
import com.google.common.base.Preconditions;
import java.util.Map;
import java.util.function.BinaryOperator;
import java.util.stream.Collector;
import java.util.function.Supplier;
import java.util.function.Function;
import com.google.common.annotations.GwtCompatible;

@GwtCompatible
public final class Tables
{
    private Tables() {
    }
    
    public static <T, R, C, V, I extends Table<R, C, V>> Collector<T, ?, I> toTable(final Function<? super T, ? extends R> rowFunction, final Function<? super T, ? extends C> columnFunction, final Function<? super T, ? extends V> valueFunction, final Supplier<I> tableSupplier) {
        return TableCollectors.toTable((Function)rowFunction, (Function)columnFunction, (Function)valueFunction, (Supplier)tableSupplier);
    }
    
    public static <T, R, C, V, I extends Table<R, C, V>> Collector<T, ?, I> toTable(final Function<? super T, ? extends R> rowFunction, final Function<? super T, ? extends C> columnFunction, final Function<? super T, ? extends V> valueFunction, final BinaryOperator<V> mergeFunction, final Supplier<I> tableSupplier) {
        return TableCollectors.toTable((Function)rowFunction, (Function)columnFunction, (Function)valueFunction, (BinaryOperator)mergeFunction, (Supplier)tableSupplier);
    }
    
    public static <R, C, V> Table.Cell<R, C, V> immutableCell(@ParametricNullness final R rowKey, @ParametricNullness final C columnKey, @ParametricNullness final V value) {
        return new ImmutableCell<R, C, V>(rowKey, columnKey, value);
    }
    
    public static <R, C, V> Table<C, R, V> transpose(final Table<R, C, V> table) {
        return (Table<C, R, V>)((table instanceof Tables.TransposeTable) ? ((Tables.TransposeTable)table).original : new Tables.TransposeTable((Table)table));
    }
    
    private static <R, C, V> Table.Cell<C, R, V> transposeCell(final Table.Cell<R, C, V> cell) {
        return immutableCell(cell.getColumnKey(), cell.getRowKey(), cell.getValue());
    }
    
    public static <R, C, V> Table<R, C, V> newCustomTable(final Map<R, Map<C, V>> backingMap, final com.google.common.base.Supplier<? extends Map<C, V>> factory) {
        Preconditions.checkArgument(backingMap.isEmpty());
        Preconditions.checkNotNull(factory);
        return new StandardTable<R, C, V>(backingMap, factory);
    }
    
    public static <R, C, V1, V2> Table<R, C, V2> transformValues(final Table<R, C, V1> fromTable, final com.google.common.base.Function<? super V1, V2> function) {
        return (Table<R, C, V2>)new Tables.TransformedTable((Table)fromTable, (com.google.common.base.Function)function);
    }
    
    public static <R, C, V> Table<R, C, V> unmodifiableTable(final Table<? extends R, ? extends C, ? extends V> table) {
        return (Table<R, C, V>)new Tables.UnmodifiableTable((Table)table);
    }
    
    public static <R, C, V> RowSortedTable<R, C, V> unmodifiableRowSortedTable(final RowSortedTable<R, ? extends C, ? extends V> table) {
        return (RowSortedTable<R, C, V>)new Tables.UnmodifiableRowSortedMap((RowSortedTable)table);
    }
    
    @J2ktIncompatible
    public static <R, C, V> Table<R, C, V> synchronizedTable(final Table<R, C, V> table) {
        return Synchronized.table((Table)table, (Object)null);
    }
    
    static boolean equalsImpl(final Table<?, ?, ?> table, final Object obj) {
        if (obj == table) {
            return true;
        }
        if (obj instanceof Table) {
            final Table<?, ?, ?> that = (Table<?, ?, ?>)obj;
            return table.cellSet().equals(that.cellSet());
        }
        return false;
    }
    
    static final class ImmutableCell<R, C, V> extends AbstractCell<R, C, V> implements Serializable
    {
        @ParametricNullness
        private final R rowKey;
        @ParametricNullness
        private final C columnKey;
        @ParametricNullness
        private final V value;
        @GwtIncompatible
        @J2ktIncompatible
        private static final long serialVersionUID = 0L;
        
        ImmutableCell(@ParametricNullness final R rowKey, @ParametricNullness final C columnKey, @ParametricNullness final V value) {
            this.rowKey = rowKey;
            this.columnKey = columnKey;
            this.value = value;
        }
        
        @ParametricNullness
        @Override
        public R getRowKey() {
            return this.rowKey;
        }
        
        @ParametricNullness
        @Override
        public C getColumnKey() {
            return this.columnKey;
        }
        
        @ParametricNullness
        @Override
        public V getValue() {
            return this.value;
        }
    }
    
    abstract static class AbstractCell<R, C, V> implements Table.Cell<R, C, V>
    {
        @Override
        public boolean equals(final Object obj) {
            if (obj == this) {
                return true;
            }
            if (obj instanceof Table.Cell) {
                final Table.Cell<?, ?, ?> other = (Table.Cell<?, ?, ?>)obj;
                return Objects.equals(this.getRowKey(), other.getRowKey()) && Objects.equals(this.getColumnKey(), other.getColumnKey()) && Objects.equals(this.getValue(), other.getValue());
            }
            return false;
        }
        
        @Override
        public int hashCode() {
            return Objects.hash(this.getRowKey(), this.getColumnKey(), this.getValue());
        }
        
        @Override
        public String toString() {
            return "(" + this.getRowKey() + "," + this.getColumnKey() + ")=" + this.getValue();
        }
    }
}
