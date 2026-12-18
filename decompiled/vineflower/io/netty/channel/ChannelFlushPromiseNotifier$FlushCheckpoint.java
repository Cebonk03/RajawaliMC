package io.netty.channel;

interface ChannelFlushPromiseNotifier$FlushCheckpoint {
   long flushCheckpoint();

   void flushCheckpoint(long var1);

   ChannelPromise promise();
}
