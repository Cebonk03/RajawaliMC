package ca.spottedleaf.moonrise.common.util;

import java.util.Objects;

public final class FlatBitsetUtil {
   private static final int LOG2_LONG = 6;
   private static final long ALL_SET = -1L;
   private static final int BITS_PER_LONG = 64;

   public static int firstSet(long[] bitset, int from, int to) {
      if ((from | to | to - from) < 0) {
         throw new IndexOutOfBoundsException();
      }

      int bitsetIdx = from >>> 6;
      int bitIdx = from & -64;

      long tmp;
      for (tmp = bitset[bitsetIdx] & -1L << from; tmp == 0L; tmp = bitset[++bitsetIdx]) {
         bitIdx += 64;
         if (bitIdx >= to) {
            return -1;
         }
      }

      int ret = bitIdx | Long.numberOfTrailingZeros(tmp);
      return ret >= to ? -1 : ret;
   }

   public static int firstClear(long[] bitset, int from, int to) {
      if ((from | to | to - from) < 0) {
         throw new IndexOutOfBoundsException();
      }

      int bitsetIdx = from >>> 6;
      int bitIdx = from & -64;

      long tmp;
      for (tmp = ~bitset[bitsetIdx] & -1L << from; tmp == 0L; tmp = ~bitset[++bitsetIdx]) {
         bitIdx += 64;
         if (bitIdx >= to) {
            return -1;
         }
      }

      int ret = bitIdx | Long.numberOfTrailingZeros(tmp);
      return ret >= to ? -1 : ret;
   }

   public static void clearRange(long[] bitset, int from, int to) {
      if ((from | to | to - from) < 0) {
         throw new IndexOutOfBoundsException();
      }

      if (from != to) {
         to--;
         int fromBitsetIdx = from >>> 6;
         int toBitsetIdx = to >>> 6;
         long keepFirst = ~(-1L << from);
         long keepLast = ~(-1L >>> (63 ^ to));
         Objects.checkFromToIndex(fromBitsetIdx, toBitsetIdx, bitset.length);
         if (fromBitsetIdx == toBitsetIdx) {
            bitset[fromBitsetIdx] &= keepFirst | keepLast;
         } else {
            bitset[fromBitsetIdx] &= keepFirst;

            for (int i = fromBitsetIdx + 1; i < toBitsetIdx; i++) {
               bitset[i] = 0L;
            }

            bitset[toBitsetIdx] &= keepLast;
         }
      }
   }

   public static boolean isRangeSet(long[] bitset, int from, int to) {
      return firstClear(bitset, from, to) == -1;
   }

   private FlatBitsetUtil() {
   }
}
