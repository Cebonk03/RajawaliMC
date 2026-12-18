package me.lucko.spark.paper.proto;

import me.lucko.spark.paper.lib.protobuf.Internal;

public enum SparkSamplerProtos$SamplerMetadata$SamplerMode implements Internal.EnumLite {
   EXECUTION(0),
   ALLOCATION(1),
   UNRECOGNIZED(-1);

   public static final int EXECUTION_VALUE = 0;
   public static final int ALLOCATION_VALUE = 1;
   private static final Internal.EnumLiteMap<SparkSamplerProtos$SamplerMetadata$SamplerMode> internalValueMap = new SparkSamplerProtos$SamplerMetadata$SamplerMode$1();
   private final int value;

   @Override
   public final int getNumber() {
      if (this == UNRECOGNIZED) {
         throw new IllegalArgumentException("Can't get the number of an unknown enum value.");
      } else {
         return this.value;
      }
   }

   @Deprecated
   public static SparkSamplerProtos$SamplerMetadata$SamplerMode valueOf(int value) {
      return forNumber(value);
   }

   public static SparkSamplerProtos$SamplerMetadata$SamplerMode forNumber(int value) {
      switch (value) {
         case 0:
            return EXECUTION;
         case 1:
            return ALLOCATION;
         default:
            return null;
      }
   }

   public static Internal.EnumLiteMap<SparkSamplerProtos$SamplerMetadata$SamplerMode> internalGetValueMap() {
      return internalValueMap;
   }

   public static Internal.EnumVerifier internalGetVerifier() {
      return SparkSamplerProtos$SamplerMetadata$SamplerMode$SamplerModeVerifier.INSTANCE;
   }

   SparkSamplerProtos$SamplerMetadata$SamplerMode(int value) {
      this.value = value;
   }
}
