package ca.spottedleaf.concurrentutil.util;

public final class IntegerUtil {
   public static final int HIGH_BIT_U32 = Integer.MIN_VALUE;
   public static final long HIGH_BIT_U64 = Long.MIN_VALUE;

   public static int ceilLog2(final int value) {
      return 32 - Integer.numberOfLeadingZeros(value - 1);
   }

   public static long ceilLog2(final long value) {
      return 64 - Long.numberOfLeadingZeros(value - 1L);
   }

   public static int floorLog2(final int value) {
      return 31 ^ Integer.numberOfLeadingZeros(value);
   }

   public static int floorLog2(final long value) {
      return 63 ^ Long.numberOfLeadingZeros(value);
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
      int ad = branchlessAbs(d);
      if (ad < 2) {
         throw new IllegalArgumentException("|number| must be in [2, 2^31 -1], not: " + d);
      }

      int two31 = Integer.MIN_VALUE;
      long mask = 4294967295L;
      int p = 31;
      int t = Integer.MIN_VALUE + (d >>> 31);
      int anc = t - 1 - (int)((t & 4294967295L) % ad);
      int q1 = (int)(2147483648L / (anc & 4294967295L));
      int r1 = Integer.MIN_VALUE - q1 * anc;
      int q2 = (int)(2147483648L / (ad & 4294967295L));
      int r2 = Integer.MIN_VALUE - q2 * ad;

      int delta;
      do {
         p++;
         q1 = 2 * q1;
         r1 = 2 * r1;
         if ((r1 & 4294967295L) >= (anc & 4294967295L)) {
            q1++;
            r1 -= anc;
         }

         q2 = 2 * q2;
         r2 = 2 * r2;
         if ((r2 & 4294967295L) >= (ad & 4294967295L)) {
            q2++;
            r2 -= ad;
         }

         delta = ad - r2;
      } while ((q1 & 4294967295L) < (delta & 4294967295L) || q1 == delta && r1 == 0);

      int magicNum = q2 + 1;
      if (d < 0) {
         magicNum = -magicNum;
      }

      int shift = p;
      return (long)magicNum << 32 | shift;
   }

   public static int branchlessAbs(final int val) {
      int mask = val >> 31;
      return (mask ^ val) - mask;
   }

   public static long branchlessAbs(final long val) {
      long mask = val >> 63;
      return (mask ^ val) - mask;
   }

   public static long getUnsignedDivisorMagic(final long divisor, final int bits) {
      return ((1L << bits) - 1L) / divisor + 1L;
   }

   private IntegerUtil() {
      throw new RuntimeException();
   }
}
