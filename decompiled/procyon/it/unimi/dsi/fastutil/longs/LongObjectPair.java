// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.longs;

import java.util.Comparator;
import it.unimi.dsi.fastutil.Pair;

public interface LongObjectPair<V> extends Pair<Long, V>
{
    long leftLong();
    
    @Deprecated
    default Long left() {
        return this.leftLong();
    }
    
    default LongObjectPair<V> left(final long l) {
        throw new UnsupportedOperationException();
    }
    
    @Deprecated
    default LongObjectPair<V> left(final Long l) {
        return this.left((long)l);
    }
    
    default long firstLong() {
        return this.leftLong();
    }
    
    @Deprecated
    default Long first() {
        return this.firstLong();
    }
    
    default LongObjectPair<V> first(final long l) {
        return this.left(l);
    }
    
    @Deprecated
    default LongObjectPair<V> first(final Long l) {
        return this.first((long)l);
    }
    
    default long keyLong() {
        return this.firstLong();
    }
    
    @Deprecated
    default Long key() {
        return this.keyLong();
    }
    
    default LongObjectPair<V> key(final long l) {
        return this.left(l);
    }
    
    @Deprecated
    default LongObjectPair<V> key(final Long l) {
        return this.key((long)l);
    }
    
    default <V> LongObjectPair<V> of(final long left, final V right) {
        return (LongObjectPair<V>)new LongObjectImmutablePair(left, (Object)right);
    }
    
    default <V> Comparator<LongObjectPair<V>> lexComparator() {
        return (x, y) -> {
            final int t = Long.compare(x.leftLong(), y.leftLong());
            if (t != 0) {
                return t;
            }
            else {
                return ((Comparable)x.right()).compareTo(y.right());
            }
        };
    }
}
