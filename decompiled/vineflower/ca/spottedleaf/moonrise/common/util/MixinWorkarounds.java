package ca.spottedleaf.moonrise.common.util;

public final class MixinWorkarounds {
   public static long[] clone(long[] values) {
      return (long[])values.clone();
   }

   public static byte[] clone(byte[] values) {
      return (byte[])values.clone();
   }
}
