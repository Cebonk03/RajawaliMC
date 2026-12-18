// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.objects;

import java.util.Arrays;
import it.unimi.dsi.fastutil.SafeMath;
import java.io.Serializable;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.Spliterator;
import java.util.Comparator;

public final class ObjectSpliterators
{
    static final int BASE_SPLITERATOR_CHARACTERISTICS = 0;
    public static final int COLLECTION_SPLITERATOR_CHARACTERISTICS = 64;
    public static final int LIST_SPLITERATOR_CHARACTERISTICS = 16464;
    public static final int SET_SPLITERATOR_CHARACTERISTICS = 65;
    private static final int SORTED_CHARACTERISTICS = 20;
    public static final int SORTED_SET_SPLITERATOR_CHARACTERISTICS = 85;
    public static final EmptySpliterator EMPTY_SPLITERATOR;
    
    private ObjectSpliterators() {
    }
    
    public static <K> ObjectSpliterator<K> emptySpliterator() {
        return ObjectSpliterators.EMPTY_SPLITERATOR;
    }
    
    public static <K> ObjectSpliterator<K> singleton(final K element) {
        return (ObjectSpliterator<K>)new ObjectSpliterators.SingletonSpliterator((Object)element);
    }
    
    public static <K> ObjectSpliterator<K> singleton(final K element, final Comparator<? super K> comparator) {
        return (ObjectSpliterator<K>)new ObjectSpliterators.SingletonSpliterator((Object)element, (Comparator)comparator);
    }
    
    public static <K> ObjectSpliterator<K> wrap(final K[] array, final int offset, final int length) {
        ObjectArrays.ensureOffsetLength(array, offset, length);
        return (ObjectSpliterator<K>)new ObjectSpliterators.ArraySpliterator((Object[])array, offset, length, 0);
    }
    
    public static <K> ObjectSpliterator<K> wrap(final K[] array) {
        return (ObjectSpliterator<K>)new ObjectSpliterators.ArraySpliterator((Object[])array, 0, array.length, 0);
    }
    
    public static <K> ObjectSpliterator<K> wrap(final K[] array, final int offset, final int length, final int additionalCharacteristics) {
        ObjectArrays.ensureOffsetLength(array, offset, length);
        return (ObjectSpliterator<K>)new ObjectSpliterators.ArraySpliterator((Object[])array, offset, length, additionalCharacteristics);
    }
    
    public static <K> ObjectSpliterator<K> wrapPreSorted(final K[] array, final int offset, final int length, final int additionalCharacteristics, final Comparator<? super K> comparator) {
        ObjectArrays.ensureOffsetLength(array, offset, length);
        return (ObjectSpliterator<K>)new ObjectSpliterators.ArraySpliteratorWithComparator((Object[])array, offset, length, additionalCharacteristics, (Comparator)comparator);
    }
    
    public static <K> ObjectSpliterator<K> wrapPreSorted(final K[] array, final int offset, final int length, final Comparator<? super K> comparator) {
        return wrapPreSorted(array, offset, length, 0, comparator);
    }
    
    public static <K> ObjectSpliterator<K> wrapPreSorted(final K[] array, final Comparator<? super K> comparator) {
        return wrapPreSorted(array, 0, array.length, comparator);
    }
    
    public static <K> ObjectSpliterator<K> asObjectSpliterator(final Spliterator<K> i) {
        if (i instanceof ObjectSpliterator) {
            return (ObjectSpliterator)i;
        }
        return (ObjectSpliterator<K>)new ObjectSpliterators.SpliteratorWrapper((Spliterator)i);
    }
    
    public static <K> ObjectSpliterator<K> asObjectSpliterator(final Spliterator<K> i, final Comparator<? super K> comparatorOverride) {
        if (i instanceof ObjectSpliterator) {
            throw new IllegalArgumentException("Cannot override comparator on instance that is already a " + ObjectSpliterator.class.getSimpleName());
        }
        return (ObjectSpliterator<K>)new ObjectSpliterators.SpliteratorWrapperWithComparator((Spliterator)i, (Comparator)comparatorOverride);
    }
    
    public static <K> void onEachMatching(final Spliterator<K> spliterator, final Predicate<? super K> predicate, final Consumer<? super K> action) {
        Objects.requireNonNull(predicate);
        Objects.requireNonNull(action);
        spliterator.forEachRemaining(value -> {
            if (predicate.test(value)) {
                action.accept(value);
            }
        });
    }
    
    @SafeVarargs
    public static <K> ObjectSpliterator<K> concat(final ObjectSpliterator<? extends K>... a) {
        return concat(a, 0, a.length);
    }
    
    public static <K> ObjectSpliterator<K> concat(final ObjectSpliterator<? extends K>[] a, final int offset, final int length) {
        return (ObjectSpliterator<K>)new ObjectSpliterators.SpliteratorConcatenator((ObjectSpliterator[])a, offset, length);
    }
    
    public static <K> ObjectSpliterator<K> asSpliterator(final ObjectIterator<? extends K> iter, final long size, final int additionalCharacterisitcs) {
        return new SpliteratorFromIterator<K>(iter, size, additionalCharacterisitcs);
    }
    
    public static <K> ObjectSpliterator<K> asSpliteratorFromSorted(final ObjectIterator<? extends K> iter, final long size, final int additionalCharacterisitcs, final Comparator<? super K> comparator) {
        return (ObjectSpliterator<K>)new ObjectSpliterators.SpliteratorFromIteratorWithComparator((ObjectIterator)iter, size, additionalCharacterisitcs, (Comparator)comparator);
    }
    
    public static <K> ObjectSpliterator<K> asSpliteratorUnknownSize(final ObjectIterator<? extends K> iter, final int characterisitcs) {
        return new SpliteratorFromIterator<K>(iter, characterisitcs);
    }
    
    public static <K> ObjectSpliterator<K> asSpliteratorFromSortedUnknownSize(final ObjectIterator<? extends K> iter, final int additionalCharacterisitcs, final Comparator<? super K> comparator) {
        return (ObjectSpliterator<K>)new ObjectSpliterators.SpliteratorFromIteratorWithComparator((ObjectIterator)iter, additionalCharacterisitcs, (Comparator)comparator);
    }
    
    public static <K> ObjectIterator<K> asIterator(final ObjectSpliterator<? extends K> spliterator) {
        return (ObjectIterator<K>)new ObjectSpliterators.IteratorFromSpliterator((ObjectSpliterator)spliterator);
    }
    
    static {
        EMPTY_SPLITERATOR = new EmptySpliterator();
    }
    
    public static class EmptySpliterator<K> implements ObjectSpliterator<K>, Serializable, Cloneable
    {
        private static final long serialVersionUID = 8379247926738230492L;
        private static final int CHARACTERISTICS = 16448;
        
        protected EmptySpliterator() {
        }
        
        @Override
        public boolean tryAdvance(final Consumer<? super K> action) {
            return false;
        }
        
        @Override
        public ObjectSpliterator<K> trySplit() {
            return null;
        }
        
        @Override
        public long estimateSize() {
            return 0L;
        }
        
        @Override
        public int characteristics() {
            return 16448;
        }
        
        @Override
        public void forEachRemaining(final Consumer<? super K> action) {
        }
        
        public Object clone() {
            return ObjectSpliterators.EMPTY_SPLITERATOR;
        }
        
        private Object readResolve() {
            return ObjectSpliterators.EMPTY_SPLITERATOR;
        }
    }
    
    public abstract static class AbstractIndexBasedSpliterator<K> extends AbstractObjectSpliterator<K>
    {
        protected int pos;
        
        protected AbstractIndexBasedSpliterator(final int initialPos) {
            this.pos = initialPos;
        }
        
        protected abstract K get(final int p0);
        
        protected abstract int getMaxPos();
        
        protected abstract ObjectSpliterator<K> makeForSplit(final int p0, final int p1);
        
        protected int computeSplitPoint() {
            return this.pos + (this.getMaxPos() - this.pos) / 2;
        }
        
        private void splitPointCheck(final int splitPoint, final int observedMax) {
            if (splitPoint < this.pos || splitPoint > observedMax) {
                throw new IndexOutOfBoundsException("splitPoint " + splitPoint + " outside of range of current position " + this.pos + " and range end " + observedMax);
            }
        }
        
        @Override
        public int characteristics() {
            return 16464;
        }
        
        @Override
        public long estimateSize() {
            return this.getMaxPos() - (long)this.pos;
        }
        
        @Override
        public boolean tryAdvance(final Consumer<? super K> action) {
            if (this.pos >= this.getMaxPos()) {
                return false;
            }
            action.accept(this.get(this.pos++));
            return true;
        }
        
        @Override
        public void forEachRemaining(final Consumer<? super K> action) {
            final int max = this.getMaxPos();
            while (this.pos < max) {
                action.accept(this.get(this.pos));
                ++this.pos;
            }
        }
        
        @Override
        public long skip(long n) {
            if (n < 0L) {
                throw new IllegalArgumentException("Argument must be nonnegative: " + n);
            }
            final int max = this.getMaxPos();
            if (this.pos >= max) {
                return 0L;
            }
            final int remaining = max - this.pos;
            if (n < remaining) {
                this.pos = SafeMath.safeLongToInt(this.pos + n);
                return n;
            }
            n = remaining;
            this.pos = max;
            return n;
        }
        
        @Override
        public ObjectSpliterator<K> trySplit() {
            final int max = this.getMaxPos();
            final int splitPoint = this.computeSplitPoint();
            if (splitPoint == this.pos || splitPoint == max) {
                return null;
            }
            this.splitPointCheck(splitPoint, max);
            final int oldPos = this.pos;
            final ObjectSpliterator<K> maybeSplit = this.makeForSplit(oldPos, splitPoint);
            if (maybeSplit != null) {
                this.pos = splitPoint;
            }
            return maybeSplit;
        }
    }
    
    public abstract static class EarlyBindingSizeIndexBasedSpliterator<K> extends AbstractIndexBasedSpliterator<K>
    {
        protected final int maxPos;
        
        protected EarlyBindingSizeIndexBasedSpliterator(final int initialPos, final int maxPos) {
            super(initialPos);
            this.maxPos = maxPos;
        }
        
        @Override
        protected final int getMaxPos() {
            return this.maxPos;
        }
    }
    
    private static class SpliteratorFromIterator<K> implements ObjectSpliterator<K>
    {
        private static final int BATCH_INCREMENT_SIZE = 1024;
        private static final int BATCH_MAX_SIZE = 33554432;
        private final ObjectIterator<? extends K> iter;
        final int characteristics;
        private final boolean knownSize;
        private long size;
        private int nextBatchSize;
        private ObjectSpliterator<K> delegate;
        
        SpliteratorFromIterator(final ObjectIterator<? extends K> iter, final int characteristics) {
            this.size = Long.MAX_VALUE;
            this.nextBatchSize = 1024;
            this.delegate = null;
            this.iter = iter;
            this.characteristics = (0x0 | characteristics);
            this.knownSize = false;
        }
        
        SpliteratorFromIterator(final ObjectIterator<? extends K> iter, final long size, final int additionalCharacteristics) {
            this.size = Long.MAX_VALUE;
            this.nextBatchSize = 1024;
            this.delegate = null;
            this.iter = iter;
            this.knownSize = true;
            this.size = size;
            if ((additionalCharacteristics & 0x1000) != 0x0) {
                this.characteristics = (0x0 | additionalCharacteristics);
            }
            else {
                this.characteristics = (0x4040 | additionalCharacteristics);
            }
        }
        
        @Override
        public boolean tryAdvance(final Consumer<? super K> action) {
            if (this.delegate != null) {
                final boolean hadRemaining = this.delegate.tryAdvance(action);
                if (!hadRemaining) {
                    this.delegate = null;
                }
                return hadRemaining;
            }
            if (!this.iter.hasNext()) {
                return false;
            }
            --this.size;
            action.accept((Object)this.iter.next());
            return true;
        }
        
        @Override
        public void forEachRemaining(final Consumer<? super K> action) {
            if (this.delegate != null) {
                this.delegate.forEachRemaining(action);
                this.delegate = null;
            }
            this.iter.forEachRemaining(action);
            this.size = 0L;
        }
        
        @Override
        public long estimateSize() {
            if (this.delegate != null) {
                return this.delegate.estimateSize();
            }
            if (!this.iter.hasNext()) {
                return 0L;
            }
            return (this.knownSize && this.size >= 0L) ? this.size : Long.MAX_VALUE;
        }
        
        @Override
        public int characteristics() {
            return this.characteristics;
        }
        
        protected ObjectSpliterator<K> makeForSplit(final K[] batch, final int len) {
            return ObjectSpliterators.wrap(batch, 0, len, this.characteristics);
        }
        
        @Override
        public ObjectSpliterator<K> trySplit() {
            if (!this.iter.hasNext()) {
                return null;
            }
            int batchSizeEst;
            K[] batch;
            int actualSeen;
            for (batchSizeEst = ((this.knownSize && this.size > 0L) ? ((int)Math.min(this.nextBatchSize, this.size)) : this.nextBatchSize), batch = (K[])new Object[batchSizeEst], actualSeen = 0; actualSeen < batchSizeEst && this.iter.hasNext(); batch[actualSeen++] = (K)this.iter.next(), --this.size) {}
            if (batchSizeEst < this.nextBatchSize && this.iter.hasNext()) {
                for (batch = Arrays.copyOf(batch, this.nextBatchSize); this.iter.hasNext() && actualSeen < this.nextBatchSize; batch[actualSeen++] = (K)this.iter.next(), --this.size) {}
            }
            this.nextBatchSize = Math.min(33554432, this.nextBatchSize + 1024);
            final ObjectSpliterator<K> split = this.makeForSplit(batch, actualSeen);
            if (!this.iter.hasNext()) {
                this.delegate = split;
                return split.trySplit();
            }
            return split;
        }
        
        @Override
        public long skip(final long n) {
            if (n < 0L) {
                throw new IllegalArgumentException("Argument must be nonnegative: " + n);
            }
            if (this.iter instanceof ObjectBigListIterator) {
                final long skipped = ((ObjectBigListIterator)this.iter).skip(n);
                this.size -= skipped;
                return skipped;
            }
            long skippedSoFar;
            int skipped2;
            for (skippedSoFar = 0L; skippedSoFar < n && this.iter.hasNext(); skippedSoFar += skipped2) {
                skipped2 = this.iter.skip(SafeMath.safeLongToInt(Math.min(n, 2147483647L)));
                this.size -= skipped2;
            }
            return skippedSoFar;
        }
    }
}
