package ca.spottedleaf.dataconverter.converters;

import java.util.Comparator;

public abstract class DataConverter<T, R> {
   public static final Comparator<DataConverter<?, ?>> LOWEST_VERSION_COMPARATOR = (x, y) -> Long.compare(x.getEncodedVersion(), y.getEncodedVersion());
   protected final int toVersion;
   protected final int versionStep;

   public DataConverter(int toVersion) {
      this.toVersion = toVersion;
      this.versionStep = 0;
   }

   public DataConverter(int toVersion, int versionStep) {
      this.toVersion = toVersion;
      this.versionStep = versionStep;
   }

   public final int getToVersion() {
      return this.toVersion;
   }

   public final int getVersionStep() {
      return this.versionStep;
   }

   public final long getEncodedVersion() {
      return encodeVersions(this.toVersion, this.versionStep);
   }

   public abstract R convert(T var1, long var2, long var4);

   public static long encodeVersions(int version, int step) {
      return (long)version << 32 | step & 4294967295L;
   }

   public static int getVersion(long encoded) {
      return (int)(encoded >>> 32);
   }

   public static int getStep(long encoded) {
      return (int)encoded;
   }

   public static String encodedToString(long encoded) {
      return getVersion(encoded) + "." + getStep(encoded);
   }
}
