// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.longs;

import java.util.Comparator;
import it.unimi.dsi.fastutil.Pair;

public interface LongLongPair extends Pair<Long, Long>
{
    long leftLong();
    
    @Deprecated
    default Long left() {
        return this.leftLong();
    }
    
    default LongLongPair left(final long l) {
        throw new UnsupportedOperationException();
    }
    
    @Deprecated
    default LongLongPair left(final Long l) {
        return this.left((long)l);
    }
    
    default long firstLong() {
        return this.leftLong();
    }
    
    @Deprecated
    default Long first() {
        return this.firstLong();
    }
    
    default LongLongPair first(final long l) {
        return this.left(l);
    }
    
    @Deprecated
    default LongLongPair first(final Long l) {
        return this.first((long)l);
    }
    
    default long keyLong() {
        return this.firstLong();
    }
    
    @Deprecated
    default Long key() {
        return this.keyLong();
    }
    
    default LongLongPair key(final long l) {
        return this.left(l);
    }
    
    @Deprecated
    default LongLongPair key(final Long l) {
        return this.key((long)l);
    }
    
    long rightLong();
    
    @Deprecated
    default Long right() {
        return this.rightLong();
    }
    
    default LongLongPair right(final long r) {
        throw new UnsupportedOperationException();
    }
    
    @Deprecated
    default LongLongPair right(final Long l) {
        return this.right((long)l);
    }
    
    default long secondLong() {
        return this.rightLong();
    }
    
    @Deprecated
    default Long second() {
        return this.secondLong();
    }
    
    default LongLongPair second(final long r) {
        return this.right(r);
    }
    
    @Deprecated
    default LongLongPair second(final Long l) {
        return this.second((long)l);
    }
    
    default long valueLong() {
        return this.rightLong();
    }
    
    @Deprecated
    default Long value() {
        return this.valueLong();
    }
    
    default LongLongPair value(final long r) {
        return this.right(r);
    }
    
    @Deprecated
    default LongLongPair value(final Long l) {
        return this.value((long)l);
    }
    
    default LongLongPair of(final long left, final long right) {
        return (LongLongPair)new LongLongImmutablePair(left, right);
    }
    
    default Comparator<LongLongPair> lexComparator() {
        return (x, y) -> {
            final int t = Long.compare(x.leftLong(), y.leftLong());
            if (t != 0) {
                return t;
            }
            else {
                return Long.compare(x.rightLong(), y.rightLong());
            }
        };
    }
}
