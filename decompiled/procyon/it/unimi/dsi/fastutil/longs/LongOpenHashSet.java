// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.longs;

import java.util.Spliterator;
import java.io.ObjectInputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.util.function.LongConsumer;
import java.util.Arrays;
import java.util.function.Supplier;
import java.util.stream.LongStream;
import java.util.Iterator;
import java.util.Collection;
import it.unimi.dsi.fastutil.HashCommon;
import it.unimi.dsi.fastutil.Hash;
import java.io.Serializable;

public class LongOpenHashSet extends AbstractLongSet implements Serializable, Cloneable, Hash
{
    private static final long serialVersionUID = 0L;
    private static final boolean ASSERTS = false;
    protected transient long[] key;
    protected transient int mask;
    protected transient boolean containsNull;
    protected transient int n;
    protected transient int maxFill;
    protected final transient int minN;
    protected int size;
    protected final float f;
    
    public LongOpenHashSet(final int expected, final float f) {
        if (f <= 0.0f || f >= 1.0f) {
            throw new IllegalArgumentException("Load factor must be greater than 0 and smaller than 1");
        }
        if (expected < 0) {
            throw new IllegalArgumentException("The expected number of elements must be nonnegative");
        }
        this.f = f;
        final int arraySize = HashCommon.arraySize(expected, f);
        this.n = arraySize;
        this.minN = arraySize;
        this.mask = this.n - 1;
        this.maxFill = HashCommon.maxFill(this.n, f);
        this.key = new long[this.n + 1];
    }
    
    public LongOpenHashSet(final int expected) {
        this(expected, 0.75f);
    }
    
    public LongOpenHashSet() {
        this(16, 0.75f);
    }
    
    public LongOpenHashSet(final Collection<? extends Long> c, final float f) {
        this(c.size(), f);
        this.addAll(c);
    }
    
    public LongOpenHashSet(final Collection<? extends Long> c) {
        this(c, 0.75f);
    }
    
    public LongOpenHashSet(final LongCollection c, final float f) {
        this(c.size(), f);
        this.addAll(c);
    }
    
    public LongOpenHashSet(final LongCollection c) {
        this(c, 0.75f);
    }
    
    public LongOpenHashSet(final LongIterator i, final float f) {
        this(16, f);
        while (i.hasNext()) {
            this.add(i.nextLong());
        }
    }
    
    public LongOpenHashSet(final LongIterator i) {
        this(i, 0.75f);
    }
    
    public LongOpenHashSet(final Iterator<?> i, final float f) {
        this(LongIterators.asLongIterator((Iterator)i), f);
    }
    
    public LongOpenHashSet(final Iterator<?> i) {
        this(LongIterators.asLongIterator((Iterator)i));
    }
    
    public LongOpenHashSet(final long[] a, final int offset, final int length, final float f) {
        this((length < 0) ? 0 : length, f);
        LongArrays.ensureOffsetLength(a, offset, length);
        for (int i = 0; i < length; ++i) {
            this.add(a[offset + i]);
        }
    }
    
    public LongOpenHashSet(final long[] a, final int offset, final int length) {
        this(a, offset, length, 0.75f);
    }
    
    public LongOpenHashSet(final long[] a, final float f) {
        this(a, 0, a.length, f);
    }
    
    public LongOpenHashSet(final long[] a) {
        this(a, 0.75f);
    }
    
    public static LongOpenHashSet of() {
        return new LongOpenHashSet();
    }
    
    public static LongOpenHashSet of(final long e) {
        final LongOpenHashSet result = new LongOpenHashSet(1, 0.75f);
        result.add(e);
        return result;
    }
    
    public static LongOpenHashSet of(final long e0, final long e1) {
        final LongOpenHashSet result = new LongOpenHashSet(2, 0.75f);
        result.add(e0);
        if (!result.add(e1)) {
            throw new IllegalArgumentException("Duplicate element: " + e1);
        }
        return result;
    }
    
    public static LongOpenHashSet of(final long e0, final long e1, final long e2) {
        final LongOpenHashSet result = new LongOpenHashSet(3, 0.75f);
        result.add(e0);
        if (!result.add(e1)) {
            throw new IllegalArgumentException("Duplicate element: " + e1);
        }
        if (!result.add(e2)) {
            throw new IllegalArgumentException("Duplicate element: " + e2);
        }
        return result;
    }
    
    public static LongOpenHashSet of(final long... a) {
        final LongOpenHashSet result = new LongOpenHashSet(a.length, 0.75f);
        for (final long element : a) {
            if (!result.add(element)) {
                throw new IllegalArgumentException("Duplicate element " + element);
            }
        }
        return result;
    }
    
    public static LongOpenHashSet toSet(final LongStream stream) {
        return stream.collect(LongOpenHashSet::new, LongOpenHashSet::add, LongOpenHashSet::addAll);
    }
    
    public static LongOpenHashSet toSetWithExpectedSize(final LongStream stream, final int expectedSize) {
        if (expectedSize <= 16) {
            return toSet(stream);
        }
        return stream.collect((Supplier<LongOpenHashSet>)new LongCollections.SizeDecreasingSupplier(expectedSize, size -> {
            if (size <= 16) {
                new(it.unimi.dsi.fastutil.longs.LongOpenHashSet.class)();
                new LongOpenHashSet();
            }
            else {
                new(it.unimi.dsi.fastutil.longs.LongOpenHashSet.class)();
                new LongOpenHashSet(size);
            }
            return;
        }), LongOpenHashSet::add, LongOpenHashSet::addAll);
    }
    
    private int realSize() {
        return this.containsNull ? (this.size - 1) : this.size;
    }
    
    public void ensureCapacity(final int capacity) {
        final int needed = HashCommon.arraySize(capacity, this.f);
        if (needed > this.n) {
            this.rehash(needed);
        }
    }
    
    private void tryCapacity(final long capacity) {
        final int needed = (int)Math.min(1073741824L, Math.max(2L, HashCommon.nextPowerOfTwo((long)Math.ceil(capacity / this.f))));
        if (needed > this.n) {
            this.rehash(needed);
        }
    }
    
    @Override
    public boolean addAll(final LongCollection c) {
        if (this.f <= 0.5) {
            this.ensureCapacity(c.size());
        }
        else {
            this.tryCapacity(this.size() + c.size());
        }
        return super.addAll(c);
    }
    
    @Override
    public boolean addAll(final Collection<? extends Long> c) {
        if (this.f <= 0.5) {
            this.ensureCapacity(c.size());
        }
        else {
            this.tryCapacity(this.size() + c.size());
        }
        return super.addAll(c);
    }
    
    @Override
    public boolean add(final long k) {
        if (k == 0L) {
            if (this.containsNull) {
                return false;
            }
            this.containsNull = true;
        }
        else {
            final long[] key = this.key;
            int pos;
            long curr;
            if ((curr = key[pos = ((int)HashCommon.mix(k) & this.mask)]) != 0L) {
                if (curr == k) {
                    return false;
                }
                while ((curr = key[pos = (pos + 1 & this.mask)]) != 0L) {
                    if (curr == k) {
                        return false;
                    }
                }
            }
            key[pos] = k;
        }
        if (this.size++ >= this.maxFill) {
            this.rehash(HashCommon.arraySize(this.size + 1, this.f));
        }
        return true;
    }
    
    protected final void shiftKeys(int pos) {
        final long[] key = this.key;
        int last = 0;
    Label_0006:
        while (true) {
            pos = ((last = pos) + 1 & this.mask);
            long curr;
            while ((curr = key[pos]) != 0L) {
                final int slot = (int)HashCommon.mix(curr) & this.mask;
                Label_0090: {
                    if (last <= pos) {
                        if (last >= slot) {
                            break Label_0090;
                        }
                        if (slot > pos) {
                            break Label_0090;
                        }
                    }
                    else if (last >= slot && slot > pos) {
                        break Label_0090;
                    }
                    pos = (pos + 1 & this.mask);
                    continue;
                }
                key[last] = curr;
                continue Label_0006;
            }
            break;
        }
        key[last] = 0L;
    }
    
    private boolean removeEntry(final int pos) {
        --this.size;
        this.shiftKeys(pos);
        if (this.n > this.minN && this.size < this.maxFill / 4 && this.n > 16) {
            this.rehash(this.n / 2);
        }
        return true;
    }
    
    private boolean removeNullEntry() {
        this.containsNull = false;
        this.key[this.n] = 0L;
        --this.size;
        if (this.n > this.minN && this.size < this.maxFill / 4 && this.n > 16) {
            this.rehash(this.n / 2);
        }
        return true;
    }
    
    @Override
    public boolean remove(final long k) {
        if (k == 0L) {
            return this.containsNull && this.removeNullEntry();
        }
        final long[] key = this.key;
        int pos;
        long curr;
        if ((curr = key[pos = ((int)HashCommon.mix(k) & this.mask)]) == 0L) {
            return false;
        }
        if (k == curr) {
            return this.removeEntry(pos);
        }
        while ((curr = key[pos = (pos + 1 & this.mask)]) != 0L) {
            if (k == curr) {
                return this.removeEntry(pos);
            }
        }
        return false;
    }
    
    @Override
    public boolean contains(final long k) {
        if (k == 0L) {
            return this.containsNull;
        }
        final long[] key = this.key;
        int pos;
        long curr;
        if ((curr = key[pos = ((int)HashCommon.mix(k) & this.mask)]) == 0L) {
            return false;
        }
        if (k == curr) {
            return true;
        }
        while ((curr = key[pos = (pos + 1 & this.mask)]) != 0L) {
            if (k == curr) {
                return true;
            }
        }
        return false;
    }
    
    @Override
    public void clear() {
        if (this.size == 0) {
            return;
        }
        this.size = 0;
        this.containsNull = false;
        Arrays.fill(this.key, 0L);
    }
    
    @Override
    public int size() {
        return this.size;
    }
    
    @Override
    public boolean isEmpty() {
        return this.size == 0;
    }
    
    @Override
    public LongIterator iterator() {
        return (LongIterator)new LongOpenHashSet.SetIterator(this, (LongOpenHashSet.LongOpenHashSet$1)null);
    }
    
    @Override
    public LongSpliterator spliterator() {
        return (LongSpliterator)new LongOpenHashSet.SetSpliterator(this);
    }
    
    @Override
    public void forEach(final LongConsumer action) {
        final long[] key = this.key;
        if (this.containsNull) {
            action.accept(key[this.n]);
        }
        int pos = this.n;
        while (pos-- != 0) {
            if (key[pos] != 0L) {
                action.accept(key[pos]);
            }
        }
    }
    
    public boolean trim() {
        return this.trim(this.size);
    }
    
    public boolean trim(final int n) {
        final int l = HashCommon.nextPowerOfTwo((int)Math.ceil(n / this.f));
        if (l >= this.n || this.size > HashCommon.maxFill(l, this.f)) {
            return true;
        }
        try {
            this.rehash(l);
        }
        catch (final OutOfMemoryError cantDoIt) {
            return false;
        }
        return true;
    }
    
    protected void rehash(final int newN) {
        final long[] key = this.key;
        final int mask = newN - 1;
        final long[] newKey = new long[newN + 1];
        int i = this.n;
        int j = this.realSize();
        while (j-- != 0) {
            while (key[--i] == 0L) {}
            int pos;
            if (newKey[pos = ((int)HashCommon.mix(key[i]) & mask)] != 0L) {
                while (newKey[pos = (pos + 1 & mask)] != 0L) {}
            }
            newKey[pos] = key[i];
        }
        this.n = newN;
        this.mask = mask;
        this.maxFill = HashCommon.maxFill(this.n, this.f);
        this.key = newKey;
    }
    
    public LongOpenHashSet clone() {
        LongOpenHashSet c;
        try {
            c = (LongOpenHashSet)super.clone();
        }
        catch (final CloneNotSupportedException cantHappen) {
            throw new InternalError();
        }
        c.key = this.key.clone();
        c.containsNull = this.containsNull;
        return c;
    }
    
    @Override
    public int hashCode() {
        int h = 0;
        final long[] key = this.key;
        int j = this.realSize();
        int i = 0;
        while (j-- != 0) {
            while (key[i] == 0L) {
                ++i;
            }
            h += HashCommon.long2int(key[i]);
            ++i;
        }
        return h;
    }
    
    private void writeObject(final ObjectOutputStream s) throws IOException {
        final LongIterator i = this.iterator();
        s.defaultWriteObject();
        int j = this.size;
        while (j-- != 0) {
            s.writeLong(i.nextLong());
        }
    }
    
    private void readObject(final ObjectInputStream s) throws IOException, ClassNotFoundException {
        s.defaultReadObject();
        this.n = HashCommon.arraySize(this.size, this.f);
        this.maxFill = HashCommon.maxFill(this.n, this.f);
        this.mask = this.n - 1;
        final long[] key2 = new long[this.n + 1];
        this.key = key2;
        final long[] key = key2;
        int i = this.size;
        while (i-- != 0) {
            final long k = s.readLong();
            int pos;
            if (k == 0L) {
                pos = this.n;
                this.containsNull = true;
            }
            else if (key[pos = ((int)HashCommon.mix(k) & this.mask)] != 0L) {
                while (key[pos = (pos + 1 & this.mask)] != 0L) {}
            }
            key[pos] = k;
        }
    }
    
    private void checkTable() {
    }
}
