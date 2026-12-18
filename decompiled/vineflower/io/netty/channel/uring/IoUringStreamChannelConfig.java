package io.netty.channel.uring;

import io.netty.channel.ChannelOption;
import io.netty.channel.RecvByteBufAllocator;
import io.netty.util.internal.ObjectUtil;
import java.util.Map;

abstract class IoUringStreamChannelConfig extends IoUringChannelConfig {
   private volatile short bufferGroupId = -1;

   IoUringStreamChannelConfig(AbstractIoUringChannel channel) {
      super(channel);
   }

   IoUringStreamChannelConfig(AbstractIoUringChannel channel, RecvByteBufAllocator allocator) {
      super(channel, allocator);
   }

   @Override
   public <T> T getOption(ChannelOption<T> option) {
      return (T)(option == IoUringChannelOption.IO_URING_BUFFER_GROUP_ID ? this.getBufferGroupId() : super.getOption(option));
   }

   @Override
   public <T> boolean setOption(ChannelOption<T> option, T value) {
      if (option == IoUringChannelOption.IO_URING_BUFFER_GROUP_ID) {
         this.setBufferGroupId((Short)value);
         return true;
      } else {
         return super.setOption(option, value);
      }
   }

   @Override
   public Map<ChannelOption<?>, Object> getOptions() {
      return this.getOptions(super.getOptions(), IoUringChannelOption.IO_URING_BUFFER_GROUP_ID);
   }

   short getBufferGroupId() {
      return this.bufferGroupId;
   }

   IoUringStreamChannelConfig setBufferGroupId(short bufferGroupId) {
      this.bufferGroupId = (short)ObjectUtil.checkPositiveOrZero(bufferGroupId, "bufferGroupId");
      return this;
   }
}
