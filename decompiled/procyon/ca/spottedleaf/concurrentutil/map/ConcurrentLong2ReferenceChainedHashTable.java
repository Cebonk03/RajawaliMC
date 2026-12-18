// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.concurrentutil.map;

import java.util.function.LongConsumer;
import java.util.function.Consumer;
import java.util.NoSuchElementException;
import ca.spottedleaf.concurrentutil.util.ConcurrentUtil;
import java.util.Set;
import java.util.Collection;
import java.util.PrimitiveIterator;
import java.util.Iterator;
import java.util.function.BiFunction;
import java.util.function.LongFunction;
import ca.spottedleaf.concurrentutil.util.ThrowUtil;
import ca.spottedleaf.concurrentutil.function.BiLong1Function;
import java.util.function.Predicate;
import java.util.Arrays;
import java.util.Objects;
import ca.spottedleaf.concurrentutil.util.HashUtil;
import ca.spottedleaf.concurrentutil.util.IntegerUtil;
import java.lang.invoke.VarHandle;
import java.util.concurrent.atomic.AtomicLong;

public class ConcurrentLong2ReferenceChainedHashTable<V> implements Iterable<TableEntry<V>>
{
    private static final TableEntry<?> RESIZE_NODE;
    protected static final int DEFAULT_CAPACITY = 16;
    protected static final float DEFAULT_LOAD_FACTOR = 0.75f;
    protected static final int MAXIMUM_CAPACITY = 1073741824;
    protected final AtomicLong size;
    protected final float loadFactor;
    protected volatile TableEntry<V>[] table;
    protected volatile TableEntry<V>[] nextTable;
    protected static final int THRESHOLD_NO_RESIZE = -1;
    protected static final int THRESHOLD_RESIZING = -2;
    protected volatile int threshold;
    protected static final VarHandle THRESHOLD_HANDLE;
    protected ConcurrentLong2ReferenceChainedHashTable.Values<V> values;
    protected ConcurrentLong2ReferenceChainedHashTable.EntrySet<V> entrySet;
    
    protected final int getThresholdAcquire() {
        return ConcurrentLong2ReferenceChainedHashTable.THRESHOLD_HANDLE.getAcquire(this);
    }
    
    protected final int getThresholdVolatile() {
        return ConcurrentLong2ReferenceChainedHashTable.THRESHOLD_HANDLE.getVolatile(this);
    }
    
    protected final void setThresholdPlain(final int threshold) {
        ConcurrentLong2ReferenceChainedHashTable.THRESHOLD_HANDLE.set(this, threshold);
    }
    
    protected final void setThresholdRelease(final int threshold) {
        ConcurrentLong2ReferenceChainedHashTable.THRESHOLD_HANDLE.setRelease(this, threshold);
    }
    
    protected final void setThresholdVolatile(final int threshold) {
        ConcurrentLong2ReferenceChainedHashTable.THRESHOLD_HANDLE.setVolatile(this, threshold);
    }
    
    protected final int compareExchangeThresholdVolatile(final int expect, final int update) {
        return ConcurrentLong2ReferenceChainedHashTable.THRESHOLD_HANDLE.compareAndExchange(this, expect, update);
    }
    
    public ConcurrentLong2ReferenceChainedHashTable() {
        this(16, 0.75f);
    }
    
    protected static int getTargetThreshold(final int capacity, final float loadFactor) {
        final double ret = capacity * (double)loadFactor;
        if (Double.isInfinite(ret) || ret >= 2.147483646E9) {
            return -1;
        }
        return (int)Math.ceil(ret);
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
    
    protected ConcurrentLong2ReferenceChainedHashTable(final int capacity, final float loadFactor) {
        this.size = new AtomicLong();
        final int tableSize = getCapacityFor(capacity);
        if (loadFactor <= 0.0 || !Float.isFinite(loadFactor)) {
            throw new IllegalArgumentException("Invalid load factor: " + loadFactor);
        }
        if (tableSize == 1073741824) {
            this.setThresholdPlain(-1);
        }
        else {
            this.setThresholdPlain(getTargetThreshold(tableSize, loadFactor));
        }
        this.loadFactor = loadFactor;
        final TableEntry[] array = new TableEntry[tableSize];
        this.table = array;
        this.nextTable = array;
    }
    
    public static <V> ConcurrentLong2ReferenceChainedHashTable<V> createWithCapacity(final int capacity) {
        return createWithCapacity(capacity, 0.75f);
    }
    
    public static <V> ConcurrentLong2ReferenceChainedHashTable<V> createWithCapacity(final int capacity, final float loadFactor) {
        return new ConcurrentLong2ReferenceChainedHashTable<V>(capacity, loadFactor);
    }
    
    public static <V> ConcurrentLong2ReferenceChainedHashTable<V> createWithExpected(final int expected) {
        return createWithExpected(expected, 0.75f);
    }
    
    public static <V> ConcurrentLong2ReferenceChainedHashTable<V> createWithExpected(final int expected, final float loadFactor) {
        double capacity = Math.ceil(expected / (double)loadFactor);
        if (!Double.isFinite(capacity)) {
            throw new IllegalArgumentException("Invalid load factor");
        }
        if (capacity > 2.147483647E9) {
            capacity = 2.147483647E9;
        }
        return (ConcurrentLong2ReferenceChainedHashTable<V>)createWithCapacity((int)capacity, loadFactor);
    }
    
    protected static int getHash(final long key) {
        return (int)HashUtil.mix(key);
    }
    
    public final float getLoadFactor() {
        return this.loadFactor;
    }
    
    protected static <V> TableEntry<V> getAtIndexAcquire(final TableEntry<V>[] table, final int index) {
        return TableEntry.TABLE_ENTRY_ARRAY_HANDLE.getAcquire((TableEntry[])table, index);
    }
    
    protected static <V> void setAtIndexRelease(final TableEntry<V>[] table, final int index, final TableEntry<V> value) {
        TableEntry.TABLE_ENTRY_ARRAY_HANDLE.setRelease((TableEntry[])table, index, (TableEntry)value);
    }
    
    protected static <V> void setAtIndexVolatile(final TableEntry<V>[] table, final int index, final TableEntry<V> value) {
        TableEntry.TABLE_ENTRY_ARRAY_HANDLE.setVolatile((TableEntry[])table, index, (TableEntry)value);
    }
    
    protected static <V> TableEntry<V> compareAndExchangeAtIndexVolatile(final TableEntry<V>[] table, final int index, final TableEntry<V> expect, final TableEntry<V> update) {
        return TableEntry.TABLE_ENTRY_ARRAY_HANDLE.compareAndExchange((TableEntry[])table, index, (TableEntry)expect, (TableEntry)update);
    }
    
    protected TableEntry<V>[] fetchNewTable(final TableEntry<V>[] expectedCurr) {
        final TableEntry<V>[] candidate = this.nextTable;
        final TableEntry<V>[] current = this.table;
        return (expectedCurr == current) ? candidate : current;
    }
    
    protected final TableEntry<V> getNode(final long key) {
        final int hash = getHash(key);
        TableEntry<V>[] table = this.table;
        TableEntry<V> node;
        while (true) {
            node = getAtIndexAcquire(table, hash & table.length - 1);
            if (node == null) {
                return node;
            }
            if (node != ConcurrentLong2ReferenceChainedHashTable.RESIZE_NODE) {
                break;
            }
            table = this.fetchNewTable(table);
        }
        while (node != null) {
            if (node.key == key) {
                return node;
            }
            node = node.getNextVolatile();
        }
        return node;
    }
    
    public V get(final long key) {
        final TableEntry<V> node = this.getNode(key);
        return (node == null) ? null : node.getValueVolatile();
    }
    
    public V getOrDefault(final long key, final V defaultValue) {
        final TableEntry<V> node = this.getNode(key);
        if (node == null) {
            return defaultValue;
        }
        final V ret = node.getValueVolatile();
        if (ret == null) {
            return defaultValue;
        }
        return ret;
    }
    
    public boolean containsKey(final long key) {
        return this.get(key) != null;
    }
    
    public boolean containsValue(final V value) {
        Objects.requireNonNull(value, "Value cannot be null");
        final NodeIterator<V> iterator = new NodeIterator<V>(this);
        TableEntry<V> node;
        while ((node = iterator.findNext()) != null) {
            if (node.getValueAcquire() == value) {
                return true;
            }
        }
        return false;
    }
    
    public int size() {
        final long ret = this.size.get();
        if (ret < 0L) {
            return 0;
        }
        if (ret > 2147483647L) {
            return Integer.MAX_VALUE;
        }
        return (int)ret;
    }
    
    public boolean isEmpty() {
        return this.size.get() <= 0L;
    }
    
    protected final void addSize(final long count) {
        final long sum = this.size.addAndGet(count);
        final int threshold = this.getThresholdAcquire();
        if (threshold < 0L) {
            return;
        }
        if (sum < threshold) {
            return;
        }
        if (threshold != this.compareExchangeThresholdVolatile(threshold, -2)) {
            return;
        }
        this.resize(sum);
    }
    
    private void resize(final long sum) {
        final double targetD = sum / (double)this.loadFactor + 1.0;
        int capacity;
        if (targetD >= 1.073741824E9) {
            capacity = 1073741824;
        }
        else {
            capacity = (int)Math.ceil(targetD);
            capacity = IntegerUtil.roundCeilLog2(capacity);
            capacity = Math.min(capacity, 1073741824);
        }
        final TableEntry<V>[] newTable = new TableEntry[capacity];
        final TableEntry<V>[] oldTable = this.table;
        this.nextTable = newTable;
        final int capOldShift = IntegerUtil.floorLog2(oldTable.length);
        final int capDiffShift = IntegerUtil.floorLog2(capacity) - capOldShift;
        if (capDiffShift == 0) {
            throw new IllegalStateException("Resizing to same size");
        }
        final TableEntry<V>[] work = new TableEntry[1 << capDiffShift];
        int i = 0;
        final int len = oldTable.length;
    Label_0343_Outer:
        while (i < len) {
            TableEntry<V> binNode = getAtIndexAcquire(oldTable, i);
            while (true) {
                while (binNode != null || null != (binNode = (TableEntry<V>)compareAndExchangeAtIndexVolatile(oldTable, i, null, ConcurrentLong2ReferenceChainedHashTable.RESIZE_NODE))) {
                    synchronized (binNode) {
                        if (binNode != (binNode = getAtIndexAcquire(oldTable, i))) {
                            continue Label_0343_Outer;
                        }
                        final TableEntry<V> next = binNode.getNextPlain();
                        if (next == null) {
                            newTable[getHash(binNode.key) & capacity - 1] = binNode;
                        }
                        else {
                            Arrays.fill(work, null);
                            TableEntry<V> curr = binNode;
                            while (binNode != null) {
                                final int newTableIdx = getHash(binNode.key) & capacity - 1;
                                final int workIdx = newTableIdx >>> capOldShift;
                                final TableEntry<V> replace = new TableEntry<V>(binNode.key, binNode.getValuePlain());
                                final TableEntry<V> workNode = work[workIdx];
                                work[workIdx] = replace;
                                if (workNode == null) {
                                    newTable[newTableIdx] = replace;
                                }
                                else {
                                    workNode.setNextPlain(replace);
                                }
                                curr = binNode.getNextPlain();
                            }
                        }
                        setAtIndexRelease(oldTable, i, ConcurrentLong2ReferenceChainedHashTable.RESIZE_NODE);
                    }
                    ++i;
                    continue Label_0343_Outer;
                }
                continue;
            }
        }
        int newThreshold;
        if (capacity == 1073741824) {
            newThreshold = -1;
        }
        else {
            newThreshold = getTargetThreshold(capacity, this.loadFactor);
        }
        this.table = newTable;
        this.setThresholdVolatile(newThreshold);
    }
    
    protected final void subSize(final long count) {
        this.size.getAndAdd(-count);
    }
    
    public V put(final long key, final V value) {
        Objects.requireNonNull(value, "Value may not be null");
        final int hash = getHash(key);
        TableEntry<V>[] table = this.table;
    Label_0020:
        while (true) {
            final int index = hash & table.length - 1;
            TableEntry<V> node = getAtIndexAcquire(table, index);
            while (node != null || null != (node = compareAndExchangeAtIndexVolatile(table, index, null, new TableEntry<V>(key, value)))) {
                if (node == ConcurrentLong2ReferenceChainedHashTable.RESIZE_NODE) {
                    table = this.fetchNewTable(table);
                    continue Label_0020;
                }
                synchronized (node) {
                    if (node != (node = getAtIndexAcquire(table, index))) {
                        continue;
                    }
                    TableEntry<V> prev = null;
                    while (node != null) {
                        if (node.key == key) {
                            final V ret = node.getValuePlain();
                            node.setValueVolatile(value);
                            return ret;
                        }
                        prev = node;
                        node = node.getNextPlain();
                    }
                    node.setNextRelease(new TableEntry<V>(key, value));
                }
                this.addSize(1L);
                return null;
            }
            this.addSize(1L);
            return null;
        }
    }
    
    public V putIfAbsent(final long key, final V value) {
        Objects.requireNonNull(value, "Value may not be null");
        final int hash = getHash(key);
        TableEntry<V>[] table = this.table;
    Label_0020:
        while (true) {
            final int index = hash & table.length - 1;
            TableEntry<V> node = getAtIndexAcquire(table, index);
            while (node != null || null != (node = compareAndExchangeAtIndexVolatile(table, index, null, new TableEntry<V>(key, value)))) {
                if (node == ConcurrentLong2ReferenceChainedHashTable.RESIZE_NODE) {
                    table = this.fetchNewTable(table);
                    continue Label_0020;
                }
                if (node.key == key) {
                    final V ret = node.getValueVolatile();
                    if (ret != null) {
                        return ret;
                    }
                }
                synchronized (node) {
                    if (node != (node = getAtIndexAcquire(table, index))) {
                        continue;
                    }
                    TableEntry<V> prev = null;
                    while (node != null) {
                        if (node.key == key) {
                            return node.getValuePlain();
                        }
                        prev = node;
                        node = node.getNextPlain();
                    }
                    node.setNextRelease(new TableEntry<V>(key, value));
                }
                this.addSize(1L);
                return null;
            }
            this.addSize(1L);
            return null;
        }
    }
    
    public V replace(final long key, final V value) {
        Objects.requireNonNull(value, "Value may not be null");
        final int hash = getHash(key);
        TableEntry<V>[] table = this.table;
    Label_0020:
        while (true) {
            final int index = hash & table.length - 1;
            TableEntry<V> node = getAtIndexAcquire(table, index);
            while (node != null) {
                if (node == ConcurrentLong2ReferenceChainedHashTable.RESIZE_NODE) {
                    table = this.fetchNewTable(table);
                    continue Label_0020;
                }
                synchronized (node) {
                    if (node != (node = getAtIndexAcquire(table, index))) {
                        continue;
                    }
                    while (node != null) {
                        if (node.key == key) {
                            final V ret = node.getValuePlain();
                            node.setValueVolatile(value);
                            return ret;
                        }
                        node = node.getNextPlain();
                    }
                }
                return null;
            }
            return null;
        }
    }
    
    public V replace(final long key, final V expect, final V update) {
        Objects.requireNonNull(expect, "Expect may not be null");
        Objects.requireNonNull(update, "Update may not be null");
        final int hash = getHash(key);
        TableEntry<V>[] table = this.table;
    Label_0029:
        while (true) {
            final int index = hash & table.length - 1;
            TableEntry<V> node = getAtIndexAcquire(table, index);
            while (node != null) {
                if (node == ConcurrentLong2ReferenceChainedHashTable.RESIZE_NODE) {
                    table = this.fetchNewTable(table);
                    continue Label_0029;
                }
                synchronized (node) {
                    if (node != (node = getAtIndexAcquire(table, index))) {
                        continue;
                    }
                    while (node != null) {
                        if (node.key == key) {
                            final V ret = node.getValuePlain();
                            if (ret != expect) {
                                return ret;
                            }
                            node.setValueVolatile(update);
                            return ret;
                        }
                        else {
                            node = node.getNextPlain();
                        }
                    }
                }
                return null;
            }
            return null;
        }
    }
    
    public V remove(final long key) {
        final int hash = getHash(key);
        TableEntry<V>[] table = this.table;
    Label_0011:
        while (true) {
            final int index = hash & table.length - 1;
            TableEntry<V> node = getAtIndexAcquire(table, index);
            while (node != null) {
                if (node == ConcurrentLong2ReferenceChainedHashTable.RESIZE_NODE) {
                    table = this.fetchNewTable(table);
                    continue Label_0011;
                }
                boolean removed = false;
                V ret = null;
                synchronized (node) {
                    if (node != (node = getAtIndexAcquire(table, index))) {
                        continue;
                    }
                    TableEntry<V> prev = null;
                    while (node != null) {
                        if (node.key == key) {
                            ret = node.getValuePlain();
                            removed = true;
                            if (prev == null) {
                                setAtIndexRelease(table, index, node.getNextPlain());
                                break;
                            }
                            prev.setNextRelease(node.getNextPlain());
                            break;
                        }
                        else {
                            prev = node;
                            node = node.getNextPlain();
                        }
                    }
                }
                if (removed) {
                    this.subSize(1L);
                }
                return ret;
            }
            return null;
        }
    }
    
    public V remove(final long key, final V expect) {
        final int hash = getHash(key);
        TableEntry<V>[] table = this.table;
    Label_0012:
        while (true) {
            final int index = hash & table.length - 1;
            TableEntry<V> node = getAtIndexAcquire(table, index);
            while (node != null) {
                if (node == ConcurrentLong2ReferenceChainedHashTable.RESIZE_NODE) {
                    table = this.fetchNewTable(table);
                    continue Label_0012;
                }
                boolean removed = false;
                V ret = null;
                synchronized (node) {
                    if (node != (node = getAtIndexAcquire(table, index))) {
                        continue;
                    }
                    TableEntry<V> prev = null;
                    while (node != null) {
                        if (node.key == key) {
                            ret = node.getValuePlain();
                            if (ret != expect) {
                                break;
                            }
                            removed = true;
                            if (prev == null) {
                                setAtIndexRelease(table, index, node.getNextPlain());
                                break;
                            }
                            prev.setNextRelease(node.getNextPlain());
                            break;
                        }
                        else {
                            prev = node;
                            node = node.getNextPlain();
                        }
                    }
                }
                if (removed) {
                    this.subSize(1L);
                }
                return ret;
            }
            return null;
        }
    }
    
    public V removeIf(final long key, final Predicate<? super V> predicate) {
        Objects.requireNonNull(predicate, "Predicate may not be null");
        final int hash = getHash(key);
        TableEntry<V>[] table = this.table;
    Label_0020:
        while (true) {
            final int index = hash & table.length - 1;
            TableEntry<V> node = getAtIndexAcquire(table, index);
            while (node != null) {
                if (node == ConcurrentLong2ReferenceChainedHashTable.RESIZE_NODE) {
                    table = this.fetchNewTable(table);
                    continue Label_0020;
                }
                boolean removed = false;
                V ret = null;
                synchronized (node) {
                    if (node != (node = getAtIndexAcquire(table, index))) {
                        continue;
                    }
                    TableEntry<V> prev = null;
                    while (node != null) {
                        if (node.key == key) {
                            ret = node.getValuePlain();
                            if (!predicate.test(ret)) {
                                break;
                            }
                            removed = true;
                            if (prev == null) {
                                setAtIndexRelease(table, index, node.getNextPlain());
                                break;
                            }
                            prev.setNextRelease(node.getNextPlain());
                            break;
                        }
                        else {
                            prev = node;
                            node = node.getNextPlain();
                        }
                    }
                }
                if (removed) {
                    this.subSize(1L);
                }
                return ret;
            }
            return null;
        }
    }
    
    public V compute(final long key, final BiLong1Function<? super V, ? extends V> function) {
        final int hash = getHash(key);
        TableEntry<V>[] table = this.table;
        while (true) {
            final int index = hash & table.length - 1;
            TableEntry<V> node = getAtIndexAcquire(table, index);
            while (true) {
                V ret = null;
                if (node == null) {
                    final TableEntry<V> insert = new TableEntry<V>(key, null);
                    boolean added = false;
                    synchronized (insert) {
                        if (null == (node = compareAndExchangeAtIndexVolatile(table, index, null, insert))) {
                            try {
                                ret = (V)function.apply(key, (Object)null);
                            }
                            catch (final Throwable throwable) {
                                setAtIndexVolatile(table, index, null);
                                ThrowUtil.throwUnchecked(throwable);
                                return null;
                            }
                            if (ret == null) {
                                setAtIndexVolatile(table, index, null);
                                return ret;
                            }
                            insert.setValueRelease(ret);
                            added = true;
                        }
                    }
                    if (added) {
                        this.addSize(1L);
                        return ret;
                    }
                }
                if (node == ConcurrentLong2ReferenceChainedHashTable.RESIZE_NODE) {
                    table = this.fetchNewTable(table);
                    break;
                }
                boolean removed = false;
                boolean added = false;
                synchronized (node) {
                    if (node != (node = getAtIndexAcquire(table, index))) {
                        continue;
                    }
                    TableEntry<V> prev = null;
                    while (node != null) {
                        if (node.key == key) {
                            final V old = node.getValuePlain();
                            final V computed = (V)function.apply(key, (Object)old);
                            if (computed != null) {
                                node.setValueVolatile(computed);
                                return computed;
                            }
                            if (prev == null) {
                                setAtIndexRelease(table, index, node.getNextPlain());
                            }
                            else {
                                prev.setNextRelease(node.getNextPlain());
                            }
                            removed = true;
                            break;
                        }
                        else {
                            prev = node;
                            node = node.getNextPlain();
                        }
                    }
                    if (!removed) {
                        final V computed2 = (V)function.apply(key, (Object)null);
                        if (computed2 != null) {
                            prev.setNextRelease(new TableEntry<V>(key, computed2));
                            ret = computed2;
                            added = true;
                        }
                    }
                }
                if (removed) {
                    this.subSize(1L);
                }
                if (added) {
                    this.addSize(1L);
                }
                return ret;
            }
        }
    }
    
    public V computeIfAbsent(final long key, final LongFunction<? extends V> function) {
        final int hash = getHash(key);
        TableEntry<V>[] table = this.table;
        while (true) {
            final int index = hash & table.length - 1;
            TableEntry<V> node = getAtIndexAcquire(table, index);
            while (true) {
                V ret = null;
                if (node == null) {
                    final TableEntry<V> insert = new TableEntry<V>(key, null);
                    boolean added = false;
                    synchronized (insert) {
                        if (null == (node = compareAndExchangeAtIndexVolatile(table, index, null, insert))) {
                            try {
                                ret = (V)function.apply(key);
                            }
                            catch (final Throwable throwable) {
                                setAtIndexVolatile(table, index, null);
                                ThrowUtil.throwUnchecked(throwable);
                                return null;
                            }
                            if (ret == null) {
                                setAtIndexVolatile(table, index, null);
                                return null;
                            }
                            insert.setValueRelease(ret);
                            added = true;
                        }
                    }
                    if (added) {
                        this.addSize(1L);
                        return ret;
                    }
                }
                if (node == ConcurrentLong2ReferenceChainedHashTable.RESIZE_NODE) {
                    table = this.fetchNewTable(table);
                    break;
                }
                if (node.key == key) {
                    ret = node.getValueVolatile();
                    if (ret != null) {
                        return ret;
                    }
                }
                boolean added2 = false;
                synchronized (node) {
                    if (node != (node = getAtIndexAcquire(table, index))) {
                        continue;
                    }
                    TableEntry<V> prev = null;
                    while (node != null) {
                        if (node.key == key) {
                            ret = node.getValuePlain();
                            return ret;
                        }
                        prev = node;
                        node = node.getNextPlain();
                    }
                    final V computed = (V)function.apply(key);
                    if (computed != null) {
                        prev.setNextRelease(new TableEntry<V>(key, computed));
                        ret = computed;
                        added2 = true;
                    }
                }
                if (added2) {
                    this.addSize(1L);
                }
                return ret;
            }
        }
    }
    
    public V computeIfPresent(final long key, final BiLong1Function<? super V, ? extends V> function) {
        final int hash = getHash(key);
        TableEntry<V>[] table = this.table;
    Label_0012:
        while (true) {
            final int index = hash & table.length - 1;
            TableEntry<V> node = getAtIndexAcquire(table, index);
            while (node != null) {
                if (node == ConcurrentLong2ReferenceChainedHashTable.RESIZE_NODE) {
                    table = this.fetchNewTable(table);
                    continue Label_0012;
                }
                boolean removed = false;
                synchronized (node) {
                    if (node != (node = getAtIndexAcquire(table, index))) {
                        continue;
                    }
                    TableEntry<V> prev = null;
                    while (node != null) {
                        if (node.key == key) {
                            final V old = node.getValuePlain();
                            final V computed = (V)function.apply(key, (Object)old);
                            if (computed != null) {
                                node.setValueVolatile(computed);
                                return computed;
                            }
                            if (prev == null) {
                                setAtIndexRelease(table, index, node.getNextPlain());
                            }
                            else {
                                prev.setNextRelease(node.getNextPlain());
                            }
                            removed = true;
                            break;
                        }
                        else {
                            prev = node;
                            node = node.getNextPlain();
                        }
                    }
                }
                if (removed) {
                    this.subSize(1L);
                }
                return null;
            }
            return null;
        }
    }
    
    public V merge(final long key, final V def, final BiFunction<? super V, ? super V, ? extends V> function) {
        Objects.requireNonNull(def, "Default value may not be null");
        final int hash = getHash(key);
        TableEntry<V>[] table = this.table;
    Label_0020:
        while (true) {
            final int index = hash & table.length - 1;
            TableEntry<V> node = getAtIndexAcquire(table, index);
            while (node != null || null != (node = compareAndExchangeAtIndexVolatile(table, index, null, new TableEntry<V>(key, def)))) {
                if (node == ConcurrentLong2ReferenceChainedHashTable.RESIZE_NODE) {
                    table = this.fetchNewTable(table);
                    continue Label_0020;
                }
                boolean removed = false;
                boolean added = false;
                V ret = null;
                synchronized (node) {
                    if (node != (node = getAtIndexAcquire(table, index))) {
                        continue;
                    }
                    TableEntry<V> prev = null;
                    while (node != null) {
                        if (node.key == key) {
                            final V old = node.getValuePlain();
                            final V computed = (V)function.apply((Object)old, (Object)def);
                            if (computed != null) {
                                node.setValueVolatile(computed);
                                return computed;
                            }
                            if (prev == null) {
                                setAtIndexRelease(table, index, node.getNextPlain());
                            }
                            else {
                                prev.setNextRelease(node.getNextPlain());
                            }
                            removed = true;
                            break;
                        }
                        else {
                            prev = node;
                            node = node.getNextPlain();
                        }
                    }
                    if (!removed) {
                        prev.setNextRelease(new TableEntry<V>(key, def));
                        ret = def;
                        added = true;
                    }
                }
                if (removed) {
                    this.subSize(1L);
                }
                if (added) {
                    this.addSize(1L);
                }
                return ret;
            }
            this.addSize(1L);
            return def;
        }
    }
    
    public void clear() {
        final NodeIterator<V> nodeIterator = new NodeIterator<V>(this);
        TableEntry<V> node;
        while ((node = nodeIterator.findNext()) != null) {
            this.remove(node.key);
        }
    }
    
    public Iterator<TableEntry<V>> entryIterator() {
        return (Iterator<TableEntry<V>>)new EntryIterator((ConcurrentLong2ReferenceChainedHashTable<Object>)this);
    }
    
    @Override
    public final Iterator<TableEntry<V>> iterator() {
        return this.entryIterator();
    }
    
    public PrimitiveIterator.OfLong keyIterator() {
        return new KeyIterator<Object>(this);
    }
    
    public Iterator<V> valueIterator() {
        return (Iterator<V>)new ValueIterator((ConcurrentLong2ReferenceChainedHashTable<Object>)this);
    }
    
    public Collection<V> values() {
        final ConcurrentLong2ReferenceChainedHashTable.Values<V> values = this.values;
        if (values != null) {
            return (Collection<V>)values;
        }
        return (Collection<V>)(this.values = (ConcurrentLong2ReferenceChainedHashTable.Values<V>)new ConcurrentLong2ReferenceChainedHashTable.Values(this));
    }
    
    public Set<TableEntry<V>> entrySet() {
        final ConcurrentLong2ReferenceChainedHashTable.EntrySet<V> entrySet = this.entrySet;
        if (entrySet != null) {
            return (Set<TableEntry<V>>)entrySet;
        }
        return (Set<TableEntry<V>>)(this.entrySet = (ConcurrentLong2ReferenceChainedHashTable.EntrySet<V>)new ConcurrentLong2ReferenceChainedHashTable.EntrySet(this));
    }
    
    static {
        RESIZE_NODE = new TableEntry<Object>(0L, null);
        THRESHOLD_HANDLE = ConcurrentUtil.getVarHandle(ConcurrentLong2ReferenceChainedHashTable.class, "threshold", Integer.TYPE);
    }
    
    protected static final class EntryIterator<V> extends BaseIteratorImpl<V, TableEntry<V>>
    {
        public EntryIterator(final ConcurrentLong2ReferenceChainedHashTable<V> map) {
            super(map);
        }
        
        @Override
        public TableEntry<V> next() throws NoSuchElementException {
            return this.nextNode();
        }
        
        @Override
        public void forEachRemaining(final Consumer<? super TableEntry<V>> action) {
            Objects.requireNonNull(action, "Action may not be null");
            while (this.hasNext()) {
                action.accept(this.next());
            }
        }
    }
    
    protected static final class KeyIterator<V> extends BaseIteratorImpl<V, Long> implements PrimitiveIterator.OfLong
    {
        public KeyIterator(final ConcurrentLong2ReferenceChainedHashTable<V> map) {
            super(map);
        }
        
        @Override
        public Long next() throws NoSuchElementException {
            return this.nextNode().key;
        }
        
        @Override
        public long nextLong() {
            return this.nextNode().key;
        }
        
        @Override
        public void forEachRemaining(final Consumer<? super Long> action) {
            Objects.requireNonNull(action, "Action may not be null");
            if (action instanceof final LongConsumer longConsumer) {
                this.forEachRemaining(longConsumer);
                return;
            }
            while (this.hasNext()) {
                action.accept(this.next());
            }
        }
        
        @Override
        public void forEachRemaining(final LongConsumer action) {
            Objects.requireNonNull(action, "Action may not be null");
            while (this.hasNext()) {
                action.accept(this.nextLong());
            }
        }
    }
    
    protected static final class ValueIterator<V> extends BaseIteratorImpl<V, V>
    {
        public ValueIterator(final ConcurrentLong2ReferenceChainedHashTable<V> map) {
            super(map);
        }
        
        @Override
        public V next() throws NoSuchElementException {
            return this.nextNode().getValueVolatile();
        }
        
        @Override
        public void forEachRemaining(final Consumer<? super V> action) {
            Objects.requireNonNull(action, "Action may not be null");
            while (this.hasNext()) {
                action.accept(this.next());
            }
        }
    }
    
    protected abstract static class BaseIteratorImpl<V, T> extends NodeIterator<V> implements Iterator<T>
    {
        protected final ConcurrentLong2ReferenceChainedHashTable<V> map;
        protected TableEntry<V> lastReturned;
        protected TableEntry<V> nextToReturn;
        
        protected BaseIteratorImpl(final ConcurrentLong2ReferenceChainedHashTable<V> map) {
            super(map);
            this.map = map;
        }
        
        @Override
        public final boolean hasNext() {
            if (this.nextToReturn != null) {
                return true;
            }
            final TableEntry<V> next = this.findNext();
            this.nextToReturn = next;
            return next != null;
        }
        
        protected final TableEntry<V> nextNode() throws NoSuchElementException {
            TableEntry<V> ret = this.nextToReturn;
            if (ret != null) {
                this.lastReturned = ret;
                this.nextToReturn = null;
                return ret;
            }
            ret = this.findNext();
            if (ret != null) {
                return this.lastReturned = ret;
            }
            throw new NoSuchElementException();
        }
        
        @Override
        public final void remove() {
            final TableEntry<V> lastReturned = this.lastReturned;
            if (lastReturned == null) {
                throw new NoSuchElementException();
            }
            this.lastReturned = null;
            this.map.remove(lastReturned.key);
        }
        
        @Override
        public abstract T next() throws NoSuchElementException;
        
        @Override
        public abstract void forEachRemaining(final Consumer<? super T> action);
    }
    
    protected static class NodeIterator<V>
    {
        protected final ConcurrentLong2ReferenceChainedHashTable<V> map;
        protected TableEntry<V>[] currentTable;
        protected NodeIterator.ResizeChain<V> resizeChain;
        protected TableEntry<V> last;
        protected int nextBin;
        protected int increment;
        
        protected NodeIterator(final ConcurrentLong2ReferenceChainedHashTable<V> map) {
            this.map = map;
            this.currentTable = map.table;
            this.increment = 1;
        }
        
        private TableEntry<V>[] pullResizeChain(final int index) {
            final NodeIterator.ResizeChain<V> resizeChain = this.resizeChain;
            if (resizeChain == null) {
                return this.currentTable = null;
            }
            final NodeIterator.ResizeChain<V> prevChain = (NodeIterator.ResizeChain<V>)resizeChain.prev;
            if ((this.resizeChain = prevChain) == null) {
                return this.currentTable = null;
            }
            final TableEntry<V>[] newTable = prevChain.table;
            int newIdx = index & newTable.length - 1;
            final NodeIterator.ResizeChain<V> nextPrevChain = (NodeIterator.ResizeChain<V>)prevChain.prev;
            int increment;
            if (nextPrevChain == null) {
                increment = 1;
            }
            else {
                increment = nextPrevChain.table.length;
            }
            newIdx += increment;
            this.increment = increment;
            this.nextBin = newIdx;
            return this.currentTable = newTable;
        }
        
        private TableEntry<V>[] pushResizeChain(final TableEntry<V>[] table) {
            final NodeIterator.ResizeChain<V> chain = this.resizeChain;
            if (chain == null) {
                final TableEntry<V>[] nextTable = this.map.fetchNewTable(table);
                final NodeIterator.ResizeChain<V> oldChain = (NodeIterator.ResizeChain<V>)new NodeIterator.ResizeChain((TableEntry[])table, (NodeIterator.ResizeChain)null, (NodeIterator.ResizeChain)null);
                final NodeIterator.ResizeChain<V> currChain = (NodeIterator.ResizeChain<V>)new NodeIterator.ResizeChain((TableEntry[])nextTable, (NodeIterator.ResizeChain)oldChain, (NodeIterator.ResizeChain)null);
                oldChain.next = currChain;
                this.increment = table.length;
                this.resizeChain = currChain;
                return this.currentTable = nextTable;
            }
            NodeIterator.ResizeChain<V> currChain2 = (NodeIterator.ResizeChain<V>)chain.next;
            if (currChain2 == null) {
                final TableEntry<V>[] ret = this.map.fetchNewTable(table);
                currChain2 = (NodeIterator.ResizeChain<V>)new NodeIterator.ResizeChain((TableEntry[])ret, (NodeIterator.ResizeChain)chain, (NodeIterator.ResizeChain)null);
                chain.next = currChain2;
                this.increment = table.length;
                this.resizeChain = currChain2;
                return this.currentTable = ret;
            }
            this.increment = table.length;
            this.resizeChain = currChain2;
            return this.currentTable = currChain2.table;
        }
        
        protected final TableEntry<V> findNext() {
            while (true) {
                final TableEntry<V> last = this.last;
                if (last != null) {
                    final TableEntry<V> next = last.getNextVolatile();
                    if (next != null) {
                        this.last = next;
                        if (next.getValuePlain() == null) {
                            continue;
                        }
                        return next;
                    }
                }
                TableEntry<V>[] table = this.currentTable;
                if (table == null) {
                    return null;
                }
                int idx = this.nextBin;
                int increment = this.increment;
                while (true) {
                    if (idx >= table.length) {
                        table = this.pullResizeChain(idx);
                        idx = this.nextBin;
                        increment = this.increment;
                        if (table != null) {
                            continue;
                        }
                        return this.last = null;
                    }
                    else {
                        final TableEntry<V> entry = ConcurrentLong2ReferenceChainedHashTable.getAtIndexAcquire(table, idx);
                        if (entry == null) {
                            idx += increment;
                        }
                        else if (entry == ConcurrentLong2ReferenceChainedHashTable.RESIZE_NODE) {
                            table = this.pushResizeChain(table);
                            increment = this.increment;
                        }
                        else {
                            this.last = entry;
                            this.nextBin = idx + increment;
                            if (entry.getValuePlain() != null) {
                                return entry;
                            }
                            break;
                        }
                    }
                }
            }
        }
    }
    
    public static final class TableEntry<V>
    {
        private static final VarHandle TABLE_ENTRY_ARRAY_HANDLE;
        private final long key;
        private volatile V value;
        private static final VarHandle VALUE_HANDLE;
        private volatile TableEntry<V> next;
        private static final VarHandle NEXT_HANDLE;
        
        private V getValuePlain() {
            return (V)TableEntry.VALUE_HANDLE.get(this);
        }
        
        private V getValueAcquire() {
            return (V)TableEntry.VALUE_HANDLE.getAcquire(this);
        }
        
        private V getValueVolatile() {
            return (V)TableEntry.VALUE_HANDLE.getVolatile(this);
        }
        
        private void setValuePlain(final V value) {
            TableEntry.VALUE_HANDLE.set(this, (Object)value);
        }
        
        private void setValueRelease(final V value) {
            TableEntry.VALUE_HANDLE.setRelease(this, (Object)value);
        }
        
        private void setValueVolatile(final V value) {
            TableEntry.VALUE_HANDLE.setVolatile(this, (Object)value);
        }
        
        private TableEntry<V> getNextPlain() {
            return TableEntry.NEXT_HANDLE.get(this);
        }
        
        private TableEntry<V> getNextVolatile() {
            return TableEntry.NEXT_HANDLE.getVolatile(this);
        }
        
        private void setNextPlain(final TableEntry<V> next) {
            TableEntry.NEXT_HANDLE.set(this, (TableEntry)next);
        }
        
        private void setNextRelease(final TableEntry<V> next) {
            TableEntry.NEXT_HANDLE.setRelease(this, (TableEntry)next);
        }
        
        private void setNextVolatile(final TableEntry<V> next) {
            TableEntry.NEXT_HANDLE.setVolatile(this, (TableEntry)next);
        }
        
        public TableEntry(final long key, final V value) {
            this.key = key;
            this.setValuePlain(value);
        }
        
        public long getKey() {
            return this.key;
        }
        
        public V getValue() {
            return this.getValueVolatile();
        }
        
        static {
            TABLE_ENTRY_ARRAY_HANDLE = ConcurrentUtil.getArrayHandle(TableEntry[].class);
            VALUE_HANDLE = ConcurrentUtil.getVarHandle(TableEntry.class, "value", Object.class);
            NEXT_HANDLE = ConcurrentUtil.getVarHandle(TableEntry.class, "next", TableEntry.class);
        }
    }
}
