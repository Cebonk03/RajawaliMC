// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.chars;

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

public interface CharCollection extends Collection<Character>, CharIterable
{
    CharIterator iterator();
    
    default IntIterator intIterator() {
        return super.intIterator();
    }
    
    default CharSpliterator spliterator() {
        return CharSpliterators.asSpliterator(this.iterator(), Size64.sizeOf(this), 320);
    }
    
    default IntSpliterator intSpliterator() {
        return super.intSpliterator();
    }
    
    boolean add(final char p0);
    
    boolean contains(final char p0);
    
    boolean rem(final char p0);
    
    @Deprecated
    default boolean add(final Character key) {
        return this.add((char)key);
    }
    
    @Deprecated
    default boolean contains(final Object key) {
        return key != null && this.contains((char)key);
    }
    
    @Deprecated
    default boolean remove(final Object key) {
        return key != null && this.rem((char)key);
    }
    
    char[] toCharArray();
    
    @Deprecated
    default char[] toCharArray(final char[] a) {
        return this.toArray(a);
    }
    
    char[] toArray(final char[] p0);
    
    boolean addAll(final CharCollection p0);
    
    boolean containsAll(final CharCollection p0);
    
    boolean removeAll(final CharCollection p0);
    
    @Deprecated
    default boolean removeIf(final Predicate<? super Character> filter) {
        return this.removeIf((filter instanceof CharPredicate) ? ((CharPredicate)filter) : (key -> filter.test(SafeMath.safeIntToChar((int)key))));
    }
    
    default boolean removeIf(final CharPredicate filter) {
        Objects.requireNonNull(filter);
        boolean removed = false;
        final CharIterator each = this.iterator();
        while (each.hasNext()) {
            if (filter.test(each.nextChar())) {
                each.remove();
                removed = true;
            }
        }
        return removed;
    }
    
    default boolean removeIf(final IntPredicate filter) {
        CharPredicate filter2;
        if (filter instanceof CharPredicate) {
            filter2 = (CharPredicate)filter;
        }
        else {
            Objects.requireNonNull(filter);
            filter2 = filter::test;
        }
        return this.removeIf(filter2);
    }
    
    boolean retainAll(final CharCollection p0);
    
    @Deprecated
    default Stream<Character> stream() {
        return super.stream();
    }
    
    default IntStream intStream() {
        return StreamSupport.intStream(this.intSpliterator(), false);
    }
    
    @Deprecated
    default Stream<Character> parallelStream() {
        return super.parallelStream();
    }
    
    default IntStream intParallelStream() {
        return StreamSupport.intStream(this.intSpliterator(), true);
    }
}
