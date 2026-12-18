// 
// Decompiled by Procyon v0.6.0
// 

package io.netty.channel;

public final class ServerChannelRecvByteBufAllocator extends DefaultMaxMessagesRecvByteBufAllocator
{
    public ServerChannelRecvByteBufAllocator() {
        super(1, true);
    }
    
    @Override
    public RecvByteBufAllocator.Handle newHandle() {
        return new MaxMessageHandle() {
            @Override
            public int guess() {
                return 128;
            }
        };
    }
}
