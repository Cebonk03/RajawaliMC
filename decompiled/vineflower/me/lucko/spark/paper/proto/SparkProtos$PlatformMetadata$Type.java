package me.lucko.spark.paper.proto;

import me.lucko.spark.paper.lib.protobuf.Internal;

public enum SparkProtos$PlatformMetadata$Type implements Internal.EnumLite {
   SERVER(0),
   CLIENT(1),
   PROXY(2),
   APPLICATION(3),
   UNRECOGNIZED(-1);

   public static final int SERVER_VALUE = 0;
   public static final int CLIENT_VALUE = 1;
   public static final int PROXY_VALUE = 2;
   public static final int APPLICATION_VALUE = 3;
   private static final Internal.EnumLiteMap<SparkProtos$PlatformMetadata$Type> internalValueMap = new SparkProtos$PlatformMetadata$Type$1();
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
   public static SparkProtos$PlatformMetadata$Type valueOf(int value) {
      return forNumber(value);
   }

   public static SparkProtos$PlatformMetadata$Type forNumber(int value) {
      switch (value) {
         case 0:
            return SERVER;
         case 1:
            return CLIENT;
         case 2:
            return PROXY;
         case 3:
            return APPLICATION;
         default:
            return null;
      }
   }

   public static Internal.EnumLiteMap<SparkProtos$PlatformMetadata$Type> internalGetValueMap() {
      return internalValueMap;
   }

   public static Internal.EnumVerifier internalGetVerifier() {
      return SparkProtos$PlatformMetadata$Type$TypeVerifier.INSTANCE;
   }

   SparkProtos$PlatformMetadata$Type(int value) {
      this.value = value;
   }
}
