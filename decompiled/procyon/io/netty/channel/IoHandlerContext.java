// 
// Decompiled by Procyon v0.6.0
// 

package io.netty.channel;

public interface IoHandlerContext
{
    boolean canBlock();
    
    long delayNanos(final long p0);
    
    long deadlineNanos();
    
    default void reportActiveIoTime(final long activeNanos) {
    }
    
    default boolean shouldReportActiveIoTime() {
        return false;
    }
}
