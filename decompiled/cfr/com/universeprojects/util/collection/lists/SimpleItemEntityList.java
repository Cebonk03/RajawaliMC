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
import net.minecraft.world.entity.item.ItemEntity;
import org.jetbrains.annotations.NotNull;

public final class SimpleItemEntityList
implements List<ItemEntity>,
RandomAccess {
    private static final ItemEntity[] EMPTY = new ItemEntity[0];
    private static final int DEFAULT_CAPACITY = 16;
    public ItemEntity[] storage;
    public int size;
    private static final int SMALL_ARRAY_THRESHOLD = 6;
    private static transient /* synthetic */ String AWVCDlSUny = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public SimpleItemEntityList() {
        this(0);
    }

    public SimpleItemEntityList(int cap) {
        this.storage = cap <= 0 ? EMPTY : new ItemEntity[cap];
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
        this.storage = this.storage == EMPTY ? new ItemEntity[16] : Arrays.copyOf(this.storage, this.storage.length * 2);
    }

    private void ensureCapacity(int minCapacity) {
        if (this.storage == EMPTY) {
            this.storage = new ItemEntity[16];
        } else if (minCapacity > this.storage.length) {
            this.storage = Arrays.copyOf(this.storage, Math.max(this.storage.length * 2, minCapacity));
        }
    }

    @Override
    public boolean add(ItemEntity object) {
        int idx;
        if ((idx = this.size++) >= this.storage.length) {
            this.resize();
        }
        this.storage[idx] = object;
        return true;
    }

    @Override
    public int indexOf(Object object) {
        ItemEntity[] storage = this.storage;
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
        ItemEntity[] storage = this.storage;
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
    public ItemEntity get(int index) {
        return this.storage[index];
    }

    @Override
    public ItemEntity set(int index, ItemEntity element) {
        ItemEntity prev = this.storage[index];
        this.storage[index] = element;
        return prev;
    }

    @Override
    public void add(int index, ItemEntity element) {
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
    public ItemEntity remove(int index) {
        ItemEntity removed = this.storage[index];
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
    public boolean addAll(Collection<? extends ItemEntity> collection) {
        for (ItemEntity itemEntity : collection) {
            this.add(itemEntity);
        }
        return !collection.isEmpty();
    }

    @Override
    public boolean addAll(int index, Collection<? extends ItemEntity> collection) {
        if (collection.isEmpty()) {
            return false;
        }
        this.ensureCapacity(this.size + collection.size());
        System.arraycopy(this.storage, index, this.storage, index + collection.size(), this.size - index);
        int i = index;
        for (ItemEntity itemEntity : collection) {
            this.storage[i++] = itemEntity;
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
    public void sort(Comparator<? super ItemEntity> comparator) {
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
        ItemEntity[] storage = this.storage;
        for (int itr = 0; itr < entitiesLen; ++itr) {
            bitsBuffer[itr] = Double.doubleToRawLongBits(referenceEntity.distanceToSqr(storage[itr]));
        }
        this.sort(storage, bitsBuffer, 0, entitiesLen - 1, 62);
        return bitsBuffer;
    }

    private void sort(ItemEntity[] ents, long[] bits, int low, int high, int bit) {
        if (bit < 0 || low >= high) {
            return;
        }
        if (high - low <= 6) {
            this.insertionSort(ents, bits, low, high);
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
            this.swap(ents, bits, i++, j--);
        }
        if (low < j) {
            this.sort(ents, bits, low, j, bit - 1);
        }
        if (i < high) {
            this.sort(ents, bits, i, high, bit - 1);
        }
    }

    private void insertionSort(ItemEntity[] ents, long[] bits, int low, int high) {
        for (int i = low + 1; i <= high; ++i) {
            int j;
            ItemEntity currentEntity = ents[j];
            long currentBits = bits[j];
            for (j = i; j > low && bits[j - 1] > currentBits; --j) {
                ents[j] = ents[j - 1];
                bits[j] = bits[j - 1];
            }
            ents[j] = currentEntity;
            bits[j] = currentBits;
        }
    }

    private void swap(ItemEntity[] ents, long[] bits, int a, int b) {
        ItemEntity tempEntity = ents[a];
        ents[a] = ents[b];
        ents[b] = tempEntity;
        long tempBits = bits[a];
        bits[a] = bits[b];
        bits[b] = tempBits;
    }

    @Override
    @NotNull
    public Iterator<ItemEntity> iterator() {
        return this.listIterator(0);
    }

    @Override
    @NotNull
    public ListIterator<ItemEntity> listIterator() {
        return this.listIterator(0);
    }

    @Override
    @NotNull
    public ListIterator<ItemEntity> listIterator(final int index) {
        return new ListIterator<ItemEntity>(){
            int cursor;
            private static transient /* synthetic */ String WTKsQiQAdw = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";
            {
                this.cursor = index;
            }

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
                return SimpleItemEntityList.this.storage[--this.cursor];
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
            public void set(ItemEntity e) {
                SimpleItemEntityList.this.storage[this.cursor - 1] = e;
            }

            @Override
            public void add(ItemEntity e) {
                SimpleItemEntityList.this.add(this.cursor++, e);
            }
        };
    }

    @Override
    public List<ItemEntity> subList(int fromIndex, int toIndex) {
        SimpleItemEntityList sub = new SimpleItemEntityList(toIndex - fromIndex);
        for (int i = fromIndex; i < toIndex; ++i) {
            sub.add(this.storage[i]);
        }
        return sub;
    }

    @Override
    public Spliterator<ItemEntity> spliterator() {
        return new BasicEntityListSpliterator(this.storage, 0, this.size);
    }

    private static final class BasicEntityListSpliterator
    implements Spliterator<ItemEntity> {
        private final ItemEntity[] array;
        private int index;
        private final int fence;
        private static transient /* synthetic */ String UuBRGLSMgm = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        BasicEntityListSpliterator(ItemEntity[] array, int origin, int fence) {
            this.array = array;
            this.index = origin;
            this.fence = fence;
        }

        @Override
        public Spliterator<ItemEntity> trySplit() {
            int lo = this.index;
            int mid = lo + this.fence >>> 1;
            if (lo >= mid) {
                return null;
            }
            this.index = mid;
            return new BasicEntityListSpliterator(this.array, lo, mid);
        }

        @Override
        public boolean tryAdvance(Consumer<? super ItemEntity> action) {
            if (this.index < this.fence) {
                action.accept(this.array[this.index++]);
                return true;
            }
            return false;
        }

        @Override
        public void forEachRemaining(Consumer<? super ItemEntity> action) {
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

