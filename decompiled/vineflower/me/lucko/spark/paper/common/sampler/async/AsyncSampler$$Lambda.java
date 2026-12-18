package me.lucko.spark.paper.common.sampler.async;

// $VF: synthetic class
final class AsyncSampler$$Lambda implements Runnable {
   private final AsyncSampler arg$1;

   private AsyncSampler$$Lambda(AsyncSampler var1) {
      this.arg$1 = var1;
   }

   @Override
   public void run() {
      AsyncSampler.lambda$rotateProfilerJob$0(this.arg$1);
   }
}
