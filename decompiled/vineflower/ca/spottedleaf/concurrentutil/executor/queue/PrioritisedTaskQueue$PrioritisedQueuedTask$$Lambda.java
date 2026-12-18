package ca.spottedleaf.concurrentutil.executor.queue;

import java.util.Comparator;

// $VF: synthetic class
final class PrioritisedTaskQueue$PrioritisedQueuedTask$$Lambda implements Comparator {
   private PrioritisedTaskQueue$PrioritisedQueuedTask$$Lambda() {
   }

   @Override
   public int compare(Object var1, Object var2) {
      return PrioritisedTaskQueue.PrioritisedQueuedTask.lambda$static$1(
         (PrioritisedTaskQueue.PrioritisedQueuedTask.Holder)var1, (PrioritisedTaskQueue.PrioritisedQueuedTask.Holder)var2
      );
   }
}
