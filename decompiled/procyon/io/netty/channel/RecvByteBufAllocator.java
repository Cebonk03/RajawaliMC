// 
// Decompiled by Procyon v0.6.0
// 

package io.netty.channel;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufAllocator;
import io.netty.util.UncheckedBooleanSupplier;

public interface RecvByteBufAllocator
{
    Handle newHandle();
    
    public interface ExtendedHandle extends Handle
    {
        boolean continueReading(final UncheckedBooleanSupplier p0);
    }
    
    @Deprecated
    public interface Handle
    {
        ByteBuf allocate(final ByteBufAllocator p0);
        
        int guess();
        
        void reset(final ChannelConfig p0);
        
        void incMessagesRead(final int p0);
        
        void lastBytesRead(final int p0);
        
        int lastBytesRead();
        
        void attemptedBytesRead(final int p0);
        
        int attemptedBytesRead();
        
        boolean continueReading();
        
        void readComplete();
    }
}
