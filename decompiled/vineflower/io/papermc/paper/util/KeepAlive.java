package io.papermc.paper.util;

import ca.spottedleaf.concurrentutil.collection.MultiThreadedQueue;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import java.util.concurrent.TimeUnit;

public class KeepAlive {
   public long lastKeepAliveTx = System.nanoTime();
   public final MultiThreadedQueue<KeepAlive.PendingKeepAlive> pendingKeepAlives = new MultiThreadedQueue<>();
   public final KeepAlive.PingCalculator pingCalculator1m = new KeepAlive.PingCalculator(TimeUnit.MINUTES.toNanos(1L));
   public final KeepAlive.PingCalculator pingCalculator5s = new KeepAlive.PingCalculator(TimeUnit.SECONDS.toNanos(5L));

   public record KeepAliveResponse(long txTimeNS, long rxTimeNS) {
      public long latencyNS() {
         return this.rxTimeNS - this.txTimeNS;
      }
   }

   public record PendingKeepAlive(long txTimeNS, long challengeId) {
   }

   public static final class PingCalculator {
      private final long intervalNS;
      private final MultiThreadedQueue<KeepAlive.KeepAliveResponse> responses = new MultiThreadedQueue<>();
      private long timeSumNS;
      private int timeSumCount;
      private volatile long lastAverageNS;

      public PingCalculator(long intervalNS) {
         this.intervalNS = intervalNS;
      }

      public void update(KeepAlive.KeepAliveResponse response) {
         long currTime = response.txTimeNS;
         this.responses.add(response);
         this.timeSumCount++;
         this.timeSumNS = this.timeSumNS + response.latencyNS();

         KeepAlive.KeepAliveResponse removed;
         while ((removed = this.responses.pollIf(ka -> currTime - ka.txTimeNS > this.intervalNS)) != null) {
            this.timeSumCount--;
            this.timeSumNS = this.timeSumNS - removed.latencyNS();
         }

         this.lastAverageNS = this.timeSumNS / this.timeSumCount;
      }

      public int getAvgLatencyMS() {
         return (int)TimeUnit.NANOSECONDS.toMillis(this.getAvgLatencyNS());
      }

      public long getAvgLatencyNS() {
         return this.lastAverageNS;
      }

      public LongArrayList getAllNS() {
         LongArrayList ret = new LongArrayList();

         for (KeepAlive.KeepAliveResponse response : this.responses) {
            ret.add(response.latencyNS());
         }

         return ret;
      }
   }
}
