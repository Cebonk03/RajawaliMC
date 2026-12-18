// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.util;

import java.util.Iterator;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import java.util.concurrent.TimeUnit;
import ca.spottedleaf.concurrentutil.collection.MultiThreadedQueue;

public class KeepAlive
{
    public long lastKeepAliveTx;
    public final MultiThreadedQueue<PendingKeepAlive> pendingKeepAlives;
    public final PingCalculator pingCalculator1m;
    public final PingCalculator pingCalculator5s;
    
    public KeepAlive() {
        this.lastKeepAliveTx = System.nanoTime();
        this.pendingKeepAlives = new MultiThreadedQueue<PendingKeepAlive>();
        this.pingCalculator1m = new PingCalculator(TimeUnit.MINUTES.toNanos(1L));
        this.pingCalculator5s = new PingCalculator(TimeUnit.SECONDS.toNanos(5L));
    }
    
    record KeepAliveResponse(long txTimeNS, long rxTimeNS) {
        public long latencyNS() {
            return this.rxTimeNS - this.txTimeNS;
        }
    }
    
    record PendingKeepAlive(long txTimeNS, long challengeId) {}
    
    public static final class PingCalculator
    {
        private final long intervalNS;
        private final MultiThreadedQueue<KeepAliveResponse> responses;
        private long timeSumNS;
        private int timeSumCount;
        private volatile long lastAverageNS;
        
        public PingCalculator(final long intervalNS) {
            this.responses = new MultiThreadedQueue<KeepAliveResponse>();
            this.intervalNS = intervalNS;
        }
        
        public void update(final KeepAliveResponse response) {
            final long currTime = response.txTimeNS;
            this.responses.add(response);
            ++this.timeSumCount;
            this.timeSumNS += response.latencyNS();
            KeepAliveResponse removed;
            while ((removed = this.responses.pollIf(ka -> currTime - ka.txTimeNS > this.intervalNS)) != null) {
                --this.timeSumCount;
                this.timeSumNS -= removed.latencyNS();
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
            final LongArrayList ret = new LongArrayList();
            for (final KeepAliveResponse response : this.responses) {
                ret.add(response.latencyNS());
            }
            return ret;
        }
    }
}
