/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.concurrentutil.util;

public final class IntPairUtil {
    private static transient /* synthetic */ String MpTDRguLsB = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static long key(int left, int right) {
        return (long)right << 32 | (long)left & 0xFFFFFFFFL;
    }

    public static int left(long key) {
        return (int)key;
    }

    public static int right(long key) {
        return (int)(key >>> 32);
    }

    public static String toString(long key) {
        return "{left:" + IntPairUtil.left(key) + ", right:" + IntPairUtil.right(key) + "}";
    }

    public static String toString(long[] array, int from, int to) {
        StringBuilder ret = new StringBuilder();
        ret.append("[");
        for (int i = from; i < to; ++i) {
            if (i != from) {
                ret.append(", ");
            }
            ret.append(IntPairUtil.toString(array[i]));
        }
        ret.append("]");
        return ret.toString();
    }

    private IntPairUtil() {
    }
}

