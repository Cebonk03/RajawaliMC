// 
// Decompiled by Procyon v0.6.0
// 

package io.netty.util.concurrent;

import java.util.concurrent.TimeUnit;

public interface MockTicker extends Ticker
{
    default long initialNanoTime() {
        return 0L;
    }
    
    void advance(final long p0, final TimeUnit p1);
    
    default void advanceMillis(final long amountMillis) {
        this.advance(amountMillis, TimeUnit.MILLISECONDS);
    }
}
