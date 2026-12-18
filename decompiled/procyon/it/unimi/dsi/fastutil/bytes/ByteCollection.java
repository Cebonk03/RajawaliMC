// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.bytes;

import it.unimi.dsi.fastutil.SafeMath;
import java.util.Iterator;
import java.util.Spliterator;
import java.util.stream.StreamSupport;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import java.util.function.IntPredicate;
import java.util.Objects;
import java.util.function.Predicate;
import it.unimi.dsi.fastutil.ints.IntSpliterator;
import it.unimi.dsi.fastutil.Size64;
import it.unimi.dsi.fastutil.ints.IntIterator;
import java.util.Collection;

public interface ByteCollection extends Collection<Byte>, ByteIterable
{
    ByteIterator iterator();
    
    default IntIterator intIterator() {
        return super.intIterator();
    }
    
    default ByteSpliterator spliterator() {
        return ByteSpliterators.asSpliterator(this.iterator(), Size64.sizeOf(this), 320);
    }
    
    default IntSpliterator intSpliterator() {
        return super.intSpliterator();
    }
    
    boolean add(final byte p0);
    
    boolean contains(final byte p0);
    
    boolean rem(final byte p0);
    
    @Deprecated
    default boolean add(final Byte key) {
        return this.add((byte)key);
    }
    
    @Deprecated
    default boolean contains(final Object key) {
        return key != null && this.contains((byte)key);
    }
    
    @Deprecated
    default boolean remove(final Object key) {
        return key != null && this.rem((byte)key);
    }
    
    byte[] toByteArray();
    
    @Deprecated
    default byte[] toByteArray(final byte[] a) {
        return this.toArray(a);
    }
    
    byte[] toArray(final byte[] p0);
    
    boolean addAll(final ByteCollection p0);
    
    boolean containsAll(final ByteCollection p0);
    
    boolean removeAll(final ByteCollection p0);
    
    @Deprecated
    default boolean removeIf(final Predicate<? super Byte> filter) {
        return this.removeIf((filter instanceof BytePredicate) ? ((BytePredicate)filter) : (key -> filter.test(SafeMath.safeIntToByte((int)key))));
    }
    
    default boolean removeIf(final BytePredicate filter) {
        Objects.requireNonNull(filter);
        boolean removed = false;
        final ByteIterator each = this.iterator();
        while (each.hasNext()) {
            if (filter.test(each.nextByte())) {
                each.remove();
                removed = true;
            }
        }
        return removed;
    }
    
    default boolean removeIf(final IntPredicate filter) {
        BytePredicate filter2;
        if (filter instanceof BytePredicate) {
            filter2 = (BytePredicate)filter;
        }
        else {
            Objects.requireNonNull(filter);
            filter2 = filter::test;
        }
        return this.removeIf(filter2);
    }
    
    boolean retainAll(final ByteCollection p0);
    
    @Deprecated
    default Stream<Byte> stream() {
        return super.stream();
    }
    
    default IntStream intStream() {
        return StreamSupport.intStream(this.intSpliterator(), false);
    }
    
    @Deprecated
    default Stream<Byte> parallelStream() {
        return super.parallelStream();
    }
    
    default IntStream intParallelStream() {
        return StreamSupport.intStream(this.intSpliterator(), true);
    }
}
