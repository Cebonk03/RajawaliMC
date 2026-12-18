package me.lucko.spark.paper.api;

public interface PaperScheduler {
   void executeAsync(Runnable var1);

   void executeSync(Runnable var1);
}
