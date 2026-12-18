// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.util.collection.lists;

import java.util.function.Consumer;
import java.util.Spliterator;
import java.util.ListIterator;
import net.minecraft.world.entity.Entity;
import it.unimi.dsi.fastutil.objects.ObjectArrays;
import java.util.Comparator;
import org.jetbrains.annotations.NotNull;
import java.util.Iterator;
import java.util.Collection;
import java.util.Arrays;
import java.util.RandomAccess;
import net.minecraft.world.entity.item.ItemEntity;
import java.util.List;

public final class SimpleItemEntityList implements List<ItemEntity>, RandomAccess
{
    private static final ItemEntity[] EMPTY;
    private static final int DEFAULT_CAPACITY = 16;
    public ItemEntity[] storage;
    public int size;
    private static final int SMALL_ARRAY_THRESHOLD = 6;
    
    public SimpleItemEntityList() {
        this(0);
    }
    
    public SimpleItemEntityList(final int cap) {
        this.storage = ((cap <= 0) ? SimpleItemEntityList.EMPTY : new ItemEntity[cap]);
    }
    
    @Override
    public boolean isEmpty() {
        return this.size == 0;
    }
    
    @Override
    public int size() {
        return this.size;
    }
    
    private void resize() {
        if (this.storage == SimpleItemEntityList.EMPTY) {
            this.storage = new ItemEntity[16];
        }
        else {
            this.storage = Arrays.copyOf(this.storage, this.storage.length * 2);
        }
    }
    
    private void ensureCapacity(final int minCapacity) {
        if (this.storage == SimpleItemEntityList.EMPTY) {
            this.storage = new ItemEntity[16];
        }
        else if (minCapacity > this.storage.length) {
            this.storage = Arrays.copyOf(this.storage, Math.max(this.storage.length * 2, minCapacity));
        }
    }
    
    @Override
    public boolean add(final ItemEntity object) {
        final int idx = this.size++;
        if (idx >= this.storage.length) {
            this.resize();
        }
        this.storage[idx] = object;
        return true;
    }
    
    @Override
    public int indexOf(final Object object) {
        final Object[] storage = this.storage;
        for (int i = 0, len = Math.min(this.storage.length, this.size); i < len; ++i) {
            if (storage[i] == object) {
                return i;
            }
        }
        return -1;
    }
    
    @Override
    public boolean remove(final Object object) {
        final int idx = this.indexOf(object);
        if (idx == -1) {
            return false;
        }
        final int size2 = this.size - 1;
        this.size = size2;
        final int size = size2;
        final Object[] storage = this.storage;
        if (idx != size) {
            System.arraycopy(storage, idx + 1, storage, idx, size - idx);
        }
        storage[size] = null;
        return true;
    }
    
    @Override
    public boolean contains(final Object obj) {
        return this.indexOf(obj) != -1;
    }
    
    @Override
    public int lastIndexOf(final Object object) {
        for (int i = this.size - 1; i >= 0; --i) {
            if (this.storage[i] == object) {
                return i;
            }
        }
        return -1;
    }
    
    @Override
    public void clear() {
        for (int itr = 0; itr < this.size; ++itr) {
            this.storage[itr] = null;
        }
        this.size = 0;
    }
    
    @Override
    public ItemEntity get(final int index) {
        return this.storage[index];
    }
    
    @Override
    public ItemEntity set(final int index, final ItemEntity element) {
        final ItemEntity prev = this.storage[index];
        this.storage[index] = element;
        return prev;
    }
    
    @Override
    public void add(final int index, final ItemEntity element) {
        if (this.size >= this.storage.length) {
            this.resize();
        }
        if (index < this.size) {
            System.arraycopy(this.storage, index, this.storage, index + 1, this.size - index);
        }
        this.storage[index] = element;
        ++this.size;
    }
    
    @Override
    public ItemEntity remove(final int index) {
        final ItemEntity removed = this.storage[index];
        final int move = this.size - index - 1;
        if (move > 0) {
            System.arraycopy(this.storage, index + 1, this.storage, index, move);
        }
        this.storage[--this.size] = null;
        return removed;
    }
    
    @Override
    public Object[] toArray() {
        return Arrays.copyOf(this.storage, this.size);
    }
    
    @Override
    public <T> T[] toArray(final T[] a) {
        if (a.length < this.size) {
            return Arrays.copyOf(this.storage, this.size, (Class<? extends T[]>)a.getClass());
        }
        System.arraycopy(this.storage, 0, a, 0, this.size);
        if (a.length > this.size) {
            a[this.size] = null;
        }
        return a;
    }
    
    @Override
    public boolean containsAll(final Collection<?> collection) {
        for (final Object element : collection) {
            if (!this.contains(element)) {
                return false;
            }
        }
        return true;
    }
    
    @Override
    public boolean addAll(final Collection<? extends ItemEntity> collection) {
        for (final ItemEntity element : collection) {
            this.add(element);
        }
        return !collection.isEmpty();
    }
    
    @Override
    public boolean addAll(final int index, final Collection<? extends ItemEntity> collection) {
        if (collection.isEmpty()) {
            return false;
        }
        this.ensureCapacity(this.size + collection.size());
        System.arraycopy(this.storage, index, this.storage, index + collection.size(), this.size - index);
        int i = index;
        for (final ItemEntity element : collection) {
            this.storage[i++] = element;
        }
        this.size += collection.size();
        return true;
    }
    
    @Override
    public boolean removeAll(final Collection<?> collection) {
        boolean changed = false;
        for (final Object element : collection) {
            changed |= this.remove(element);
        }
        return changed;
    }
    
    @Override
    public boolean retainAll(@NotNull final Collection<?> collection) {
        boolean changed = false;
        for (int i = this.size - 1; i >= 0; --i) {
            if (!collection.contains(this.storage[i])) {
                this.remove(i);
                changed = true;
            }
        }
        return changed;
    }
    
    @Override
    public void sort(final Comparator<? super ItemEntity> comparator) {
        ObjectArrays.quickSort(this.storage, 0, this.size, (Comparator<ItemEntity>)comparator);
    }
    
    public long[] sortByDistance(final Entity referenceEntity, long[] bitsBuffer) {
        final int entitiesLen = this.size;
        if (entitiesLen <= 1) {
            return bitsBuffer;
        }
        if (bitsBuffer.length < entitiesLen) {
            bitsBuffer = new long[entitiesLen];
        }
        final ItemEntity[] storage = this.storage;
        for (int itr = 0; itr < entitiesLen; ++itr) {
            bitsBuffer[itr] = Double.doubleToRawLongBits(referenceEntity.distanceToSqr(storage[itr]));
        }
        this.sort(storage, bitsBuffer, 0, entitiesLen - 1, 62);
        return bitsBuffer;
    }
    
    private void sort(final ItemEntity[] ents, final long[] bits, final int low, final int high, final int bit) {
        if (bit < 0 || low >= high) {
            return;
        }
        if (high - low <= 6) {
            this.insertionSort(ents, bits, low, high);
            return;
        }
        int i = low;
        int j = high;
        final long mask = 1L << bit;
        while (i <= j) {
            while (i <= j && (bits[i] & mask) == 0x0L) {
                ++i;
            }
            while (i <= j && (bits[j] & mask) != 0x0L) {
                --j;
            }
            if (i < j) {
                this.swap(ents, bits, i++, j--);
            }
        }
        if (low < j) {
            this.sort(ents, bits, low, j, bit - 1);
        }
        if (i < high) {
            this.sort(ents, bits, i, high, bit - 1);
        }
    }
    
    private void insertionSort(final ItemEntity[] ents, final long[] bits, final int low, final int high) {
        for (int i = low + 1; i <= high; ++i) {
            int j = i;
            final ItemEntity currentEntity = ents[j];
            long currentBits;
            for (currentBits = bits[j]; j > low && bits[j - 1] > currentBits; --j) {
                ents[j] = ents[j - 1];
                bits[j] = bits[j - 1];
            }
            ents[j] = currentEntity;
            bits[j] = currentBits;
        }
    }
    
    private void swap(final ItemEntity[] ents, final long[] bits, final int a, final int b) {
        final ItemEntity tempEntity = ents[a];
        ents[a] = ents[b];
        ents[b] = tempEntity;
        final long tempBits = bits[a];
        bits[a] = bits[b];
        bits[b] = tempBits;
    }
    
    @NotNull
    @Override
    public Iterator<ItemEntity> iterator() {
        return this.listIterator(0);
    }
    
    @NotNull
    @Override
    public ListIterator<ItemEntity> listIterator() {
        return this.listIterator(0);
    }
    
    @NotNull
    @Override
    public ListIterator<ItemEntity> listIterator(final int index) {
        return new ListIterator<ItemEntity>() {
            int cursor = index;
            
            @Override
            public boolean hasNext() {
                return this.cursor < SimpleItemEntityList.this.size;
            }
            
            @Override
            public ItemEntity next() {
                return SimpleItemEntityList.this.storage[this.cursor++];
            }
            
            @Override
            public boolean hasPrevious() {
                return this.cursor > 0;
            }
            
            @Override
            public ItemEntity previous() {
                final ItemEntity[] storage = SimpleItemEntityList.this.storage;
                final int cursor = this.cursor - 1;
                this.cursor = cursor;
                return storage[cursor];
            }
            
            @Override
            public int nextIndex() {
                return this.cursor;
            }
            
            @Override
            public int previousIndex() {
                return this.cursor - 1;
            }
            
            @Override
            public void remove() {
                SimpleItemEntityList.this.remove(--this.cursor);
            }
            
            @Override
            public void set(final ItemEntity e) {
                SimpleItemEntityList.this.storage[this.cursor - 1] = e;
            }
            
            @Override
            public void add(final ItemEntity e) {
                SimpleItemEntityList.this.add(this.cursor++, e);
            }
        };
    }
    
    @Override
    public List<ItemEntity> subList(final int fromIndex, final int toIndex) {
        final SimpleItemEntityList sub = new SimpleItemEntityList(toIndex - fromIndex);
        for (int i = fromIndex; i < toIndex; ++i) {
            sub.add(this.storage[i]);
        }
        return sub;
    }
    
    @Override
    public Spliterator<ItemEntity> spliterator() {
        return new BasicEntityListSpliterator(this.storage, 0, this.size);
    }
    
    static {
        EMPTY = new ItemEntity[0];
    }
    
    private static final class BasicEntityListSpliterator implements Spliterator<ItemEntity>
    {
        private final ItemEntity[] array;
        private int index;
        private final int fence;
        
        BasicEntityListSpliterator(final ItemEntity[] array, final int origin, final int fence) {
            this.array = array;
            this.index = origin;
            this.fence = fence;
        }
        
        @Override
        public Spliterator<ItemEntity> trySplit() {
            final int lo = this.index;
            final int mid = lo + this.fence >>> 1;
            if (lo >= mid) {
                return null;
            }
            this.index = mid;
            return new BasicEntityListSpliterator(this.array, lo, mid);
        }
        
        @Override
        public boolean tryAdvance(final Consumer<? super ItemEntity> action) {
            if (this.index < this.fence) {
                action.accept(this.array[this.index++]);
                return true;
            }
            return false;
        }
        
        @Override
        public void forEachRemaining(final Consumer<? super ItemEntity> action) {
            while (this.index < this.fence) {
                action.accept(this.array[this.index]);
                ++this.index;
            }
        }
        
        @Override
        public long estimateSize() {
            return this.fence - this.index;
        }
        
        @Override
        public int characteristics() {
            return 16720;
        }
    }
}
