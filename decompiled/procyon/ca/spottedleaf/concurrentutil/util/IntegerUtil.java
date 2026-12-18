// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.concurrentutil.util;

public final class IntegerUtil
{
    public static final int HIGH_BIT_U32 = Integer.MIN_VALUE;
    public static final long HIGH_BIT_U64 = Long.MIN_VALUE;
    
    public static int ceilLog2(final int value) {
        return 32 - Integer.numberOfLeadingZeros(value - 1);
    }
    
    public static long ceilLog2(final long value) {
        return 64 - Long.numberOfLeadingZeros(value - 1L);
    }
    
    public static int floorLog2(final int value) {
        return 0x1F ^ Integer.numberOfLeadingZeros(value);
    }
    
    public static int floorLog2(final long value) {
        return 0x3F ^ Long.numberOfLeadingZeros(value);
    }
    
    public static int roundCeilLog2(final int value) {
        return Integer.MIN_VALUE >>> Integer.numberOfLeadingZeros(value - 1) - 1;
    }
    
    public static long roundCeilLog2(final long value) {
        return Long.MIN_VALUE >>> Long.numberOfLeadingZeros(value - 1L) - 1;
    }
    
    public static int roundFloorLog2(final int value) {
        return Integer.MIN_VALUE >>> Integer.numberOfLeadingZeros(value);
    }
    
    public static long roundFloorLog2(final long value) {
        return Long.MIN_VALUE >>> Long.numberOfLeadingZeros(value);
    }
    
    public static boolean isPowerOfTwo(final int n) {
        return getTrailingBit(n) == n;
    }
    
    public static boolean isPowerOfTwo(final long n) {
        return getTrailingBit(n) == n;
    }
    
    public static int getTrailingBit(final int n) {
        return -n & n;
    }
    
    public static long getTrailingBit(final long n) {
        return -n & n;
    }
    
    public static int trailingZeros(final int n) {
        return Integer.numberOfTrailingZeros(n);
    }
    
    public static int trailingZeros(final long n) {
        return Long.numberOfTrailingZeros(n);
    }
    
    public static int getDivisorMultiple(final long numbers) {
        return (int)(numbers >>> 32);
    }
    
    public static int getDivisorShift(final long numbers) {
        return (int)numbers;
    }
    
    public static long getDivisorNumbers(final int d) {
        final int ad = branchlessAbs(d);
        if (ad < 2) {
            throw new IllegalArgumentException("|number| must be in [2, 2^31 -1], not: " + d);
        }
        final int two31 = Integer.MIN_VALUE;
        final long mask = 4294967295L;
        int p = 31;
        final int t = Integer.MIN_VALUE + (d >>> 31);
        final int anc = t - 1 - (int)(((long)t & 0xFFFFFFFFL) % ad);
        int q1 = (int)(2147483648L / ((long)anc & 0xFFFFFFFFL));
        int r1 = Integer.MIN_VALUE - q1 * anc;
        int q2 = (int)(2147483648L / ((long)ad & 0xFFFFFFFFL));
        int r2 = Integer.MIN_VALUE - q2 * ad;
        int delta;
        do {
            ++p;
            q1 *= 2;
            r1 *= 2;
            if (((long)r1 & 0xFFFFFFFFL) >= ((long)anc & 0xFFFFFFFFL)) {
                ++q1;
                r1 -= anc;
            }
            q2 *= 2;
            r2 *= 2;
            if (((long)r2 & 0xFFFFFFFFL) >= ((long)ad & 0xFFFFFFFFL)) {
                ++q2;
                r2 -= ad;
            }
            delta = ad - r2;
        } while (((long)q1 & 0xFFFFFFFFL) < ((long)delta & 0xFFFFFFFFL) || (q1 == delta && r1 == 0));
        int magicNum = q2 + 1;
        if (d < 0) {
            magicNum = -magicNum;
        }
        final int shift = p;
        return (long)magicNum << 32 | (long)shift;
    }
    
    public static int branchlessAbs(final int val) {
        final int mask = val >> 31;
        return (mask ^ val) - mask;
    }
    
    public static long branchlessAbs(final long val) {
        final long mask = val >> 63;
        return (mask ^ val) - mask;
    }
    
    public static long getUnsignedDivisorMagic(final long divisor, final int bits) {
        return ((1L << bits) - 1L) / divisor + 1L;
    }
    
    private IntegerUtil() {
        throw new RuntimeException();
    }
}
