package me.lucko.spark.paper.common.tick;

public interface TickHook extends AutoCloseable {
   void start();

   @Override
   void close();

   int getCurrentTick();

   void addCallback(TickHook.Callback var1);

   void removeCallback(TickHook.Callback var1);

   interface Callback {
      void onTick(int var1);
   }
}
