// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.concurrentutil.util;

public final class IntPairUtil
{
    public static long key(final int left, final int right) {
        return (long)right << 32 | ((long)left & 0xFFFFFFFFL);
    }
    
    public static int left(final long key) {
        return (int)key;
    }
    
    public static int right(final long key) {
        return (int)(key >>> 32);
    }
    
    public static String toString(final long key) {
        return "{left:" + left(key) + ", right:" + right(key);
    }
    
    public static String toString(final long[] array, final int from, final int to) {
        final StringBuilder ret = new StringBuilder();
        ret.append("[");
        for (int i = from; i < to; ++i) {
            if (i != from) {
                ret.append(", ");
            }
            ret.append(toString(array[i]));
        }
        ret.append("]");
        return ret.toString();
    }
    
    private IntPairUtil() {
    }
}
