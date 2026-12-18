/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.util.collection.lists;

import it.unimi.dsi.fastutil.objects.ObjectArrays;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.RandomAccess;
import java.util.Spliterator;
import java.util.function.Consumer;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.NotNull;

public final class SimpleEntityList<E extends Entity>
implements List<E>,
RandomAccess {
    private static final Entity[] EMPTY = new Entity[0];
    private static final int DEFAULT_CAPACITY = 16;
    public E[] storage;
    public int size;
    private static final int SMALL_ARRAY_THRESHOLD = 6;
    private static transient /* synthetic */ String VORwXoXCnk = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public SimpleEntityList() {
        this(0);
    }

    public SimpleEntityList(int cap) {
        this.storage = cap <= 0 ? EMPTY : new Entity[cap];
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
        this.storage = this.storage == EMPTY ? new Entity[16] : (Entity[])Arrays.copyOf(this.storage, this.storage.length * 2);
    }

    private void ensureCapacity(int minCapacity) {
        if (this.storage == EMPTY) {
            this.storage = new Entity[16];
        } else if (minCapacity > this.storage.length) {
            this.storage = (Entity[])Arrays.copyOf(this.storage, Math.max(this.storage.length * 2, minCapacity));
        }
    }

    @Override
    public boolean add(E object) {
        int idx;
        if ((idx = this.size++) >= this.storage.length) {
            this.resize();
        }
        this.storage[idx] = object;
        return true;
    }

    @Override
    public int indexOf(Object object) {
        E[] storage = this.storage;
        int len = Math.min(this.storage.length, this.size);
        for (int i = 0; i < len; ++i) {
            if (storage[i] != object) continue;
            return i;
        }
        return -1;
    }

    @Override
    public boolean remove(Object object) {
        int idx = this.indexOf(object);
        if (idx == -1) {
            return false;
        }
        int size = --this.size;
        E[] storage = this.storage;
        if (idx != size) {
            System.arraycopy(storage, idx + 1, storage, idx, size - idx);
        }
        storage[size] = null;
        return true;
    }

    @Override
    public boolean contains(Object obj) {
        return this.indexOf(obj) != -1;
    }

    @Override
    public int lastIndexOf(Object object) {
        for (int i = this.size - 1; i >= 0; --i) {
            if (this.storage[i] != object) continue;
            return i;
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
    public E get(int index) {
        return this.storage[index];
    }

    @Override
    public E set(int index, E element) {
        E prev = this.storage[index];
        this.storage[index] = element;
        return prev;
    }

    @Override
    public void add(int index, E element) {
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
    public E remove(int index) {
        E removed = this.storage[index];
        int move = this.size - index - 1;
        if (move > 0) {
            System.arraycopy(this.storage, index + 1, this.storage, index, move);
        }
        this.storage[--this.size] = null;
        return removed;
    }

    @Override
    public Object @NotNull [] toArray() {
        return Arrays.copyOf(this.storage, this.size);
    }

    @Override
    public <T> T @NotNull [] toArray(T[] a) {
        if (a.length < this.size) {
            return Arrays.copyOf(this.storage, this.size, a.getClass());
        }
        System.arraycopy(this.storage, 0, a, 0, this.size);
        if (a.length > this.size) {
            a[this.size] = null;
        }
        return a;
    }

    @Override
    public boolean containsAll(Collection<?> collection) {
        for (Object element : collection) {
            if (this.contains(element)) continue;
            return false;
        }
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> collection) {
        for (Entity element : collection) {
            this.add((E)element);
        }
        return !collection.isEmpty();
    }

    @Override
    public boolean addAll(int index, Collection<? extends E> collection) {
        if (collection.isEmpty()) {
            return false;
        }
        this.ensureCapacity(this.size + collection.size());
        System.arraycopy(this.storage, index, this.storage, index + collection.size(), this.size - index);
        int i = index;
        for (Entity element : collection) {
            this.storage[i++] = element;
        }
        this.size += collection.size();
        return true;
    }

    @Override
    public boolean removeAll(Collection<?> collection) {
        boolean changed = false;
        for (Object element : collection) {
            changed |= this.remove(element);
        }
        return changed;
    }

    @Override
    public boolean retainAll(@NotNull Collection<?> collection) {
        boolean changed = false;
        for (int i = this.size - 1; i >= 0; --i) {
            if (collection.contains(this.storage[i])) continue;
            this.remove(i);
            changed = true;
        }
        return changed;
    }

    @Override
    public void sort(Comparator<? super E> comparator) {
        ObjectArrays.quickSort(this.storage, 0, this.size, comparator);
    }

    public long[] sortByDistance(Entity referenceEntity, long[] bitsBuffer) {
        int entitiesLen = this.size;
        if (entitiesLen <= 1) {
            return bitsBuffer;
        }
        if (bitsBuffer.length < entitiesLen) {
            bitsBuffer = new long[entitiesLen];
        }
        E[] storage = this.storage;
        for (int itr = 0; itr < entitiesLen; ++itr) {
            bitsBuffer[itr] = Double.doubleToRawLongBits(referenceEntity.distanceToSqr((Entity)storage[itr]));
        }
        this.sort((Entity[])storage, bitsBuffer, 0, entitiesLen - 1, 62);
        return bitsBuffer;
    }

    private void sort(E[] ents, long[] bits, int low, int high, int bit) {
        if (bit < 0 || low >= high) {
            return;
        }
        if (high - low <= 6) {
            this.insertionSort((Entity[])ents, bits, low, high);
            return;
        }
        int i = low;
        int j = high;
        long mask = 1L << bit;
        while (i <= j) {
            while (i <= j && (bits[i] & mask) == 0L) {
                ++i;
            }
            while (i <= j && (bits[j] & mask) != 0L) {
                --j;
            }
            if (i >= j) continue;
            this.swap((Entity[])ents, bits, i++, j--);
        }
        if (low < j) {
            this.sort((Entity[])ents, bits, low, j, bit - 1);
        }
        if (i < high) {
            this.sort((Entity[])ents, bits, i, high, bit - 1);
        }
    }

    private void insertionSort(E[] ents, long[] bits, int low, int high) {
        for (int i = low + 1; i <= high; ++i) {
            int j;
            E currentEntity = ents[j];
            long currentBits = bits[j];
            for (j = i; j > low && bits[j - 1] > currentBits; --j) {
                ents[j] = ents[j - 1];
                bits[j] = bits[j - 1];
            }
            ents[j] = currentEntity;
            bits[j] = currentBits;
        }
    }

    private void swap(E[] ents, long[] bits, int a, int b) {
        E tempEntity = ents[a];
        ents[a] = ents[b];
        ents[b] = tempEntity;
        long tempBits = bits[a];
        bits[a] = bits[b];
        bits[b] = tempBits;
    }

    @Override
    @NotNull
    public Iterator<E> iterator() {
        return this.listIterator(0);
    }

    @Override
    @NotNull
    public ListIterator<E> listIterator() {
        return this.listIterator(0);
    }

    @Override
    @NotNull
    public ListIterator<E> listIterator(final int index) {
        return new ListIterator<E>(){
            int cursor;
            private static transient /* synthetic */ String nLBOfzhAan = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";
            {
                this.cursor = index;
            }

            @Override
            public boolean hasNext() {
                return this.cursor < SimpleEntityList.this.size;
            }

            @Override
            public E next() {
                return SimpleEntityList.this.storage[this.cursor++];
            }

            @Override
            public boolean hasPrevious() {
                return this.cursor > 0;
            }

            @Override
            public E previous() {
                return SimpleEntityList.this.storage[--this.cursor];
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
                SimpleEntityList.this.remove(--this.cursor);
            }

            @Override
            public void set(E e) {
                SimpleEntityList.this.storage[this.cursor - 1] = e;
            }

            @Override
            public void add(E e) {
                SimpleEntityList.this.add(this.cursor++, e);
            }
        };
    }

    @Override
    public List<E> subList(int fromIndex, int toIndex) {
        SimpleEntityList<E> sub = new SimpleEntityList<E>(toIndex - fromIndex);
        for (int i = fromIndex; i < toIndex; ++i) {
            sub.add(this.storage[i]);
        }
        return sub;
    }

    @Override
    public Spliterator<E> spliterator() {
        return new BasicEntityListSpliterator<E>(this.storage, 0, this.size);
    }

    private static final class BasicEntityListSpliterator<E>
    implements Spliterator<E> {
        private final E[] array;
        private int index;
        private final int fence;
        private static transient /* synthetic */ String yJjqaoSofW = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        BasicEntityListSpliterator(E[] array, int origin, int fence) {
            this.array = array;
            this.index = origin;
            this.fence = fence;
        }

        @Override
        public Spliterator<E> trySplit() {
            int lo = this.index;
            int mid = lo + this.fence >>> 1;
            if (lo >= mid) {
                return null;
            }
            this.index = mid;
            return new BasicEntityListSpliterator<E>(this.array, lo, mid);
        }

        @Override
        public boolean tryAdvance(Consumer<? super E> action) {
            if (this.index < this.fence) {
                action.accept(this.array[this.index++]);
                return true;
            }
            return false;
        }

        @Override
        public void forEachRemaining(Consumer<? super E> action) {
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

