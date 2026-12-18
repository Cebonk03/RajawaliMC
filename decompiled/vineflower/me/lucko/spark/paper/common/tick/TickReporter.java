package me.lucko.spark.paper.common.tick;

public interface TickReporter extends AutoCloseable {
   void start();

   @Override
   void close();

   void addCallback(TickReporter.Callback var1);

   void removeCallback(TickReporter.Callback var1);

   interface Callback {
      void onTick(double var1);
   }
}
