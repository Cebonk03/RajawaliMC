package me.lucko.spark.paper.lib.protobuf;

@CheckReturnValue
final class NewInstanceSchemas {
   private static final NewInstanceSchema FULL_SCHEMA = loadSchemaForFullRuntime();
   private static final NewInstanceSchema LITE_SCHEMA = new NewInstanceSchemaLite();

   static NewInstanceSchema full() {
      return FULL_SCHEMA;
   }

   static NewInstanceSchema lite() {
      return LITE_SCHEMA;
   }

   private static NewInstanceSchema loadSchemaForFullRuntime() {
      if (Protobuf.assumeLiteRuntime) {
         return null;
      }

      try {
         Class<?> clazz = Class.forName("me.lucko.spark.paper.lib.protobuf.NewInstanceSchemaFull");
         return (NewInstanceSchema)clazz.getDeclaredConstructor().newInstance();
      } catch (Exception e) {
         return null;
      }
   }

   private NewInstanceSchemas() {
   }
}
