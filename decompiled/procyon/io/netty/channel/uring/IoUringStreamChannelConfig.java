// 
// Decompiled by Procyon v0.6.0
// 

package io.netty.channel.uring;

import io.netty.util.internal.ObjectUtil;
import java.util.Map;
import io.netty.channel.ChannelOption;
import io.netty.channel.RecvByteBufAllocator;

abstract class IoUringStreamChannelConfig extends IoUringChannelConfig
{
    private volatile short bufferGroupId;
    
    IoUringStreamChannelConfig(final AbstractIoUringChannel channel) {
        super(channel);
        this.bufferGroupId = -1;
    }
    
    IoUringStreamChannelConfig(final AbstractIoUringChannel channel, final RecvByteBufAllocator allocator) {
        super(channel, allocator);
        this.bufferGroupId = -1;
    }
    
    @Override
    public <T> T getOption(final ChannelOption<T> option) {
        if (option == IoUringChannelOption.IO_URING_BUFFER_GROUP_ID) {
            return (T)Short.valueOf(this.getBufferGroupId());
        }
        return super.getOption(option);
    }
    
    @Override
    public <T> boolean setOption(final ChannelOption<T> option, final T value) {
        if (option == IoUringChannelOption.IO_URING_BUFFER_GROUP_ID) {
            this.setBufferGroupId((short)value);
            return true;
        }
        return super.setOption(option, value);
    }
    
    @Override
    public Map<ChannelOption<?>, Object> getOptions() {
        return this.getOptions(super.getOptions(), IoUringChannelOption.IO_URING_BUFFER_GROUP_ID);
    }
    
    short getBufferGroupId() {
        return this.bufferGroupId;
    }
    
    IoUringStreamChannelConfig setBufferGroupId(final short bufferGroupId) {
        this.bufferGroupId = (short)ObjectUtil.checkPositiveOrZero(bufferGroupId, "bufferGroupId");
        return this;
    }
}
