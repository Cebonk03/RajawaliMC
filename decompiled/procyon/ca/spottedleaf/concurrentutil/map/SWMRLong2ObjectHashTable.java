// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.concurrentutil.map;

import ca.spottedleaf.concurrentutil.util.ConcurrentUtil;
import java.util.Arrays;
import java.util.function.LongConsumer;
import java.util.function.Consumer;
import ca.spottedleaf.concurrentutil.function.BiLongObjectConsumer;
import ca.spottedleaf.concurrentutil.util.HashUtil;
import ca.spottedleaf.concurrentutil.util.IntegerUtil;
import java.util.Objects;
import java.lang.invoke.VarHandle;

public class SWMRLong2ObjectHashTable<V>
{
    protected int size;
    protected TableEntry<V>[] table;
    protected final float loadFactor;
    protected static final VarHandle SIZE_HANDLE;
    protected static final VarHandle TABLE_HANDLE;
    protected static final int DEFAULT_CAPACITY = 16;
    protected static final float DEFAULT_LOAD_FACTOR = 0.75f;
    protected static final int MAXIMUM_CAPACITY = 1073741824;
    protected int threshold;
    
    protected final int getSizePlain() {
        return SWMRLong2ObjectHashTable.SIZE_HANDLE.get(this);
    }
    
    protected final int getSizeOpaque() {
        return SWMRLong2ObjectHashTable.SIZE_HANDLE.getOpaque(this);
    }
    
    protected final int getSizeAcquire() {
        return SWMRLong2ObjectHashTable.SIZE_HANDLE.getAcquire(this);
    }
    
    protected final void setSizePlain(final int value) {
        SWMRLong2ObjectHashTable.SIZE_HANDLE.set(this, value);
    }
    
    protected final void setSizeOpaque(final int value) {
        SWMRLong2ObjectHashTable.SIZE_HANDLE.setOpaque(this, value);
    }
    
    protected final void setSizeRelease(final int value) {
        SWMRLong2ObjectHashTable.SIZE_HANDLE.setRelease(this, value);
    }
    
    protected final TableEntry<V>[] getTablePlain() {
        return SWMRLong2ObjectHashTable.TABLE_HANDLE.get(this);
    }
    
    protected final TableEntry<V>[] getTableAcquire() {
        return SWMRLong2ObjectHashTable.TABLE_HANDLE.getAcquire(this);
    }
    
    protected final void setTablePlain(final TableEntry<V>[] table) {
        SWMRLong2ObjectHashTable.TABLE_HANDLE.set(this, (TableEntry[])table);
    }
    
    protected final void setTableRelease(final TableEntry<V>[] table) {
        SWMRLong2ObjectHashTable.TABLE_HANDLE.setRelease(this, (TableEntry[])table);
    }
    
    public SWMRLong2ObjectHashTable() {
        this(16, 0.75f);
    }
    
    public SWMRLong2ObjectHashTable(final int capacity) {
        this(capacity, 0.75f);
    }
    
    public SWMRLong2ObjectHashTable(final int capacity, final float loadFactor) {
        final int tableSize = getCapacityFor(capacity);
        if (loadFactor <= 0.0 || !Float.isFinite(loadFactor)) {
            throw new IllegalArgumentException("Invalid load factor: " + loadFactor);
        }
        final TableEntry<V>[] table = new TableEntry[tableSize];
        this.setTablePlain(table);
        if (tableSize == 1073741824) {
            this.threshold = -1;
        }
        else {
            this.threshold = getTargetCapacity(tableSize, loadFactor);
        }
        this.loadFactor = loadFactor;
    }
    
    public SWMRLong2ObjectHashTable(final SWMRLong2ObjectHashTable<V> other) {
        this(16, 0.75f, other);
    }
    
    public SWMRLong2ObjectHashTable(final int capacity, final SWMRLong2ObjectHashTable<V> other) {
        this(capacity, 0.75f, other);
    }
    
    public SWMRLong2ObjectHashTable(final int capacity, final float loadFactor, final SWMRLong2ObjectHashTable<V> other) {
        this(Math.max(Objects.requireNonNull(other, "Null map").size(), capacity), loadFactor);
        this.putAll((SWMRLong2ObjectHashTable<? extends V>)other);
    }
    
    protected static <V> TableEntry<V> getAtIndexOpaque(final TableEntry<V>[] table, final int index) {
        return TableEntry.TABLE_ENTRY_ARRAY_HANDLE.getOpaque((TableEntry[])table, index);
    }
    
    protected static <V> void setAtIndexRelease(final TableEntry<V>[] table, final int index, final TableEntry<V> value) {
        TableEntry.TABLE_ENTRY_ARRAY_HANDLE.setRelease((TableEntry[])table, index, (TableEntry)value);
    }
    
    public final float getLoadFactor() {
        return this.loadFactor;
    }
    
    protected static int getCapacityFor(final int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Invalid capacity: " + capacity);
        }
        if (capacity >= 1073741824) {
            return 1073741824;
        }
        return IntegerUtil.roundCeilLog2(capacity);
    }
    
    protected final TableEntry<V> getEntryForOpaque(final long key) {
        final int hash = getHash(key);
        final TableEntry<V>[] table = this.getTableAcquire();
        for (TableEntry<V> curr = getAtIndexOpaque(table, hash & table.length - 1); curr != null; curr = curr.getNextOpaque()) {
            if (key == curr.key) {
                return curr;
            }
        }
        return null;
    }
    
    protected final TableEntry<V> getEntryForPlain(final long key) {
        final int hash = getHash(key);
        final TableEntry<V>[] table = this.getTablePlain();
        for (TableEntry<V> curr = table[hash & table.length - 1]; curr != null; curr = curr.getNextPlain()) {
            if (key == curr.key) {
                return curr;
            }
        }
        return null;
    }
    
    protected static int getHash(final long key) {
        return (int)HashUtil.mix(key);
    }
    
    protected static int getTargetCapacity(final int capacity, final float loadFactor) {
        final double ret = capacity * (double)loadFactor;
        if (Double.isInfinite(ret) || ret >= 2.147483647E9) {
            return -1;
        }
        return (int)ret;
    }
    
    @Override
    public boolean equals(final Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof SWMRLong2ObjectHashTable)) {
            return false;
        }
        final SWMRLong2ObjectHashTable<?> other = (SWMRLong2ObjectHashTable<?>)obj;
        if (this.size() != other.size()) {
            return false;
        }
        final TableEntry<V>[] table = this.getTableAcquire();
        for (int i = 0, len = table.length; i < len; ++i) {
            for (TableEntry<V> curr = getAtIndexOpaque(table, i); curr != null; curr = curr.getNextOpaque()) {
                final V value = curr.getValueAcquire();
                final Object otherValue = other.get(curr.key);
                if (otherValue == null || (value != otherValue && value.equals(otherValue))) {
                    return false;
                }
            }
        }
        return true;
    }
    
    @Override
    public int hashCode() {
        int hash = 0;
        final TableEntry<V>[] table = this.getTableAcquire();
        for (int i = 0, len = table.length; i < len; ++i) {
            for (TableEntry<V> curr = getAtIndexOpaque(table, i); curr != null; curr = curr.getNextOpaque()) {
                hash += curr.hashCode();
            }
        }
        return hash;
    }
    
    @Override
    public String toString() {
        final StringBuilder builder = new StringBuilder(64);
        builder.append("SingleWriterMultiReaderHashMap:{");
        this.forEach((BiLongObjectConsumer<? super V>)((key, value) -> builder.append("{key: \"").append(key).append("\", value: \"").append(value).append("\"}")));
        return builder.append('}').toString();
    }
    
    public SWMRLong2ObjectHashTable<V> clone() {
        return new SWMRLong2ObjectHashTable<V>(this.getTableAcquire().length, this.loadFactor, this);
    }
    
    public void forEach(final Consumer<? super TableEntry<V>> action) {
        Objects.requireNonNull(action, "Null action");
        final TableEntry<V>[] table = this.getTableAcquire();
        for (int i = 0, len = table.length; i < len; ++i) {
            for (TableEntry<V> curr = getAtIndexOpaque(table, i); curr != null; curr = curr.getNextOpaque()) {
                action.accept(curr);
            }
        }
    }
    
    public void forEach(final BiLongObjectConsumer<? super V> action) {
        Objects.requireNonNull(action, "Null action");
        final TableEntry<V>[] table = this.getTableAcquire();
        for (int i = 0, len = table.length; i < len; ++i) {
            for (TableEntry<V> curr = getAtIndexOpaque(table, i); curr != null; curr = curr.getNextOpaque()) {
                final V value = curr.getValueAcquire();
                action.accept(curr.key, (Object)value);
            }
        }
    }
    
    public void forEachKey(final LongConsumer action) {
        Objects.requireNonNull(action, "Null action");
        final TableEntry<V>[] table = this.getTableAcquire();
        for (int i = 0, len = table.length; i < len; ++i) {
            for (TableEntry<V> curr = getAtIndexOpaque(table, i); curr != null; curr = curr.getNextOpaque()) {
                action.accept(curr.key);
            }
        }
    }
    
    public void forEachValue(final Consumer<? super V> action) {
        Objects.requireNonNull(action, "Null action");
        final TableEntry<V>[] table = this.getTableAcquire();
        for (int i = 0, len = table.length; i < len; ++i) {
            for (TableEntry<V> curr = getAtIndexOpaque(table, i); curr != null; curr = curr.getNextOpaque()) {
                final V value = curr.getValueAcquire();
                action.accept(value);
            }
        }
    }
    
    public V get(final long key) {
        final TableEntry<V> entry = this.getEntryForOpaque(key);
        return (entry == null) ? null : entry.getValueAcquire();
    }
    
    public boolean containsKey(final long key) {
        return this.get(key) != null;
    }
    
    public V getOrDefault(final long key, final V defaultValue) {
        final TableEntry<V> entry = this.getEntryForOpaque(key);
        return (entry == null) ? defaultValue : entry.getValueAcquire();
    }
    
    public int size() {
        return this.getSizeAcquire();
    }
    
    public boolean isEmpty() {
        return this.getSizeAcquire() == 0;
    }
    
    protected final void checkResize(final int minCapacity) {
        if (minCapacity <= this.threshold || this.threshold < 0) {
            return;
        }
        final TableEntry<V>[] table = this.getTablePlain();
        int newCapacity = (minCapacity >= 1073741824) ? 1073741824 : IntegerUtil.roundCeilLog2(minCapacity);
        if (newCapacity < 0) {
            newCapacity = 1073741824;
        }
        if (newCapacity <= table.length) {
            if (newCapacity == 1073741824) {
                return;
            }
            newCapacity = table.length << 1;
        }
        final TableEntry<V>[] newTable = new TableEntry[newCapacity];
        final int indexMask = newCapacity - 1;
        for (int i = 0, len = table.length; i < len; ++i) {
            for (TableEntry<V> entry = table[i]; entry != null; entry = entry.getNextPlain()) {
                final long key = entry.key;
                final int hash = getHash(key);
                final int index = hash & indexMask;
                final TableEntry<V> insert = new TableEntry<V>(key, entry.getValuePlain());
                final TableEntry<V> prev = newTable[index];
                (newTable[index] = insert).setNextPlain(prev);
            }
        }
        if (newCapacity == 1073741824) {
            this.threshold = -1;
        }
        else {
            this.threshold = getTargetCapacity(newCapacity, this.loadFactor);
        }
        this.setTableRelease(newTable);
    }
    
    protected final int addToSize(final int num) {
        final int newSize = this.getSizePlain() + num;
        this.setSizeOpaque(newSize);
        this.checkResize(newSize);
        return newSize;
    }
    
    protected final int removeFromSize(final int num) {
        final int newSize = this.getSizePlain() - num;
        this.setSizeOpaque(newSize);
        return newSize;
    }
    
    protected final V put(final long key, final V value, final boolean onlyIfAbsent) {
        final TableEntry<V>[] table = this.getTablePlain();
        final int hash = getHash(key);
        final int index = hash & table.length - 1;
        final TableEntry<V> head = table[index];
        if (head == null) {
            final TableEntry<V> insert = new TableEntry<V>(key, value);
            setAtIndexRelease(table, index, insert);
            this.addToSize(1);
            return null;
        }
        TableEntry<V> curr;
        TableEntry<V> next;
        for (curr = head; key != curr.key; curr = next) {
            next = curr.getNextPlain();
            if (next == null) {
                final TableEntry<V> insert2 = new TableEntry<V>(key, value);
                curr.setNextRelease(insert2);
                this.addToSize(1);
                return null;
            }
        }
        if (onlyIfAbsent) {
            return curr.getValuePlain();
        }
        final V currVal = curr.getValuePlain();
        curr.setValueRelease(value);
        return currVal;
    }
    
    public V put(final long key, final V value) {
        Objects.requireNonNull(value, "Null value");
        return this.put(key, value, false);
    }
    
    public V putIfAbsent(final long key, final V value) {
        Objects.requireNonNull(value, "Null value");
        return this.put(key, value, true);
    }
    
    protected final V remove(final long key, final int hash) {
        final TableEntry<V>[] table = this.getTablePlain();
        final int index = table.length - 1 & hash;
        final TableEntry<V> head = table[index];
        if (head == null) {
            return null;
        }
        if (head.key == key) {
            setAtIndexRelease(table, index, head.getNextPlain());
            this.removeFromSize(1);
            return head.getValuePlain();
        }
        TableEntry<V> curr = head.getNextPlain();
        TableEntry<V> prev = head;
        while (curr != null) {
            if (key == curr.key) {
                prev.setNextRelease(curr.getNextPlain());
                this.removeFromSize(1);
                return curr.getValuePlain();
            }
            prev = curr;
            curr = curr.getNextPlain();
        }
        return null;
    }
    
    protected final V remove(final long key, final int hash, final V expect) {
        final TableEntry<V>[] table = this.getTablePlain();
        final int index = table.length - 1 & hash;
        final TableEntry<V> head = table[index];
        if (head == null) {
            return null;
        }
        if (head.key != key) {
            TableEntry<V> curr = head.getNextPlain();
            TableEntry<V> prev = head;
            while (curr != null) {
                if (key == curr.key) {
                    final V val = curr.value;
                    if (val == expect || val.equals(expect)) {
                        prev.setNextRelease(curr.getNextPlain());
                        this.removeFromSize(1);
                        return curr.getValuePlain();
                    }
                    return null;
                }
                else {
                    prev = curr;
                    curr = curr.getNextPlain();
                }
            }
            return null;
        }
        final V val2 = head.value;
        if (val2 == expect || val2.equals(expect)) {
            setAtIndexRelease(table, index, head.getNextPlain());
            this.removeFromSize(1);
            return head.getValuePlain();
        }
        return null;
    }
    
    public V remove(final long key) {
        return this.remove(key, getHash(key));
    }
    
    public boolean remove(final long key, final V expect) {
        return this.remove(key, getHash(key), expect) != null;
    }
    
    public void putAll(final SWMRLong2ObjectHashTable<? extends V> map) {
        Objects.requireNonNull(map, "Null map");
        final int size = map.size();
        this.checkResize(Math.max(this.getSizePlain() + size / 2, size));
        map.forEach((BiLongObjectConsumer<? super V>)this::put);
    }
    
    public void clear() {
        Arrays.fill(this.getTablePlain(), null);
        this.setSizeRelease(0);
    }
    
    static {
        SIZE_HANDLE = ConcurrentUtil.getVarHandle(SWMRLong2ObjectHashTable.class, "size", Integer.TYPE);
        TABLE_HANDLE = ConcurrentUtil.getVarHandle(SWMRLong2ObjectHashTable.class, "table", TableEntry[].class);
    }
    
    public static final class TableEntry<V>
    {
        private static final VarHandle TABLE_ENTRY_ARRAY_HANDLE;
        private final long key;
        private V value;
        private TableEntry<V> next;
        private static final VarHandle VALUE_HANDLE;
        private static final VarHandle NEXT_HANDLE;
        
        private V getValuePlain() {
            return (V)TableEntry.VALUE_HANDLE.get(this);
        }
        
        private V getValueAcquire() {
            return (V)TableEntry.VALUE_HANDLE.getAcquire(this);
        }
        
        private void setValueRelease(final V to) {
            TableEntry.VALUE_HANDLE.setRelease(this, (Object)to);
        }
        
        private TableEntry<V> getNextPlain() {
            return TableEntry.NEXT_HANDLE.get(this);
        }
        
        private TableEntry<V> getNextOpaque() {
            return TableEntry.NEXT_HANDLE.getOpaque(this);
        }
        
        private void setNextPlain(final TableEntry<V> next) {
            TableEntry.NEXT_HANDLE.set(this, (TableEntry)next);
        }
        
        private void setNextRelease(final TableEntry<V> next) {
            TableEntry.NEXT_HANDLE.setRelease(this, (TableEntry)next);
        }
        
        private TableEntry(final long key, final V value) {
            this.key = key;
            this.value = value;
        }
        
        public long getKey() {
            return this.key;
        }
        
        public V getValue() {
            return this.getValueAcquire();
        }
        
        static {
            TABLE_ENTRY_ARRAY_HANDLE = ConcurrentUtil.getArrayHandle(TableEntry[].class);
            VALUE_HANDLE = ConcurrentUtil.getVarHandle(TableEntry.class, "value", Object.class);
            NEXT_HANDLE = ConcurrentUtil.getVarHandle(TableEntry.class, "next", TableEntry.class);
        }
    }
}
