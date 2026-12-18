// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.common.util;

import java.util.Objects;

public final class FlatBitsetUtil
{
    private static final int LOG2_LONG = 6;
    private static final long ALL_SET = -1L;
    private static final int BITS_PER_LONG = 64;
    
    public static int firstSet(final long[] bitset, final int from, final int to) {
        if ((from | to | to - from) < 0) {
            throw new IndexOutOfBoundsException();
        }
        int bitsetIdx = from >>> 6;
        int bitIdx = from & 0xFFFFFFC0;
        long tmp;
        for (tmp = (bitset[bitsetIdx] & -1L << from); tmp == 0L; tmp = bitset[++bitsetIdx]) {
            bitIdx += 64;
            if (bitIdx >= to) {
                return -1;
            }
        }
        final int ret = bitIdx | Long.numberOfTrailingZeros(tmp);
        return (ret >= to) ? -1 : ret;
    }
    
    public static int firstClear(final long[] bitset, final int from, final int to) {
        if ((from | to | to - from) < 0) {
            throw new IndexOutOfBoundsException();
        }
        int bitsetIdx = from >>> 6;
        int bitIdx = from & 0xFFFFFFC0;
        long tmp;
        for (tmp = (~bitset[bitsetIdx] & -1L << from); tmp == 0L; tmp = ~bitset[++bitsetIdx]) {
            bitIdx += 64;
            if (bitIdx >= to) {
                return -1;
            }
        }
        final int ret = bitIdx | Long.numberOfTrailingZeros(tmp);
        return (ret >= to) ? -1 : ret;
    }
    
    public static void clearRange(final long[] bitset, final int from, int to) {
        if ((from | to | to - from) < 0) {
            throw new IndexOutOfBoundsException();
        }
        if (from == to) {
            return;
        }
        --to;
        final int fromBitsetIdx = from >>> 6;
        final int toBitsetIdx = to >>> 6;
        final long keepFirst = ~(-1L << from);
        final long keepLast = ~(-1L >>> (0x3F ^ to));
        Objects.checkFromToIndex(fromBitsetIdx, toBitsetIdx, bitset.length);
        if (fromBitsetIdx == toBitsetIdx) {
            final int n = fromBitsetIdx;
            bitset[n] &= (keepFirst | keepLast);
        }
        else {
            final int n2 = fromBitsetIdx;
            bitset[n2] &= keepFirst;
            for (int i = fromBitsetIdx + 1; i < toBitsetIdx; ++i) {
                bitset[i] = 0L;
            }
            final int n3 = toBitsetIdx;
            bitset[n3] &= keepLast;
        }
    }
    
    public static boolean isRangeSet(final long[] bitset, final int from, final int to) {
        return firstClear(bitset, from, to) == -1;
    }
    
    private FlatBitsetUtil() {
    }
}
