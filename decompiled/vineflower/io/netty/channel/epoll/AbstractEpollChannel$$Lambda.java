package io.netty.channel.epoll;

import io.netty.channel.ChannelPromise;
import io.netty.util.concurrent.Future;
import io.netty.util.concurrent.GenericFutureListener;

// $VF: synthetic class
final class AbstractEpollChannel$$Lambda implements GenericFutureListener {
   private final AbstractEpollChannel arg$1;
   private final ChannelPromise arg$2;

   private AbstractEpollChannel$$Lambda(AbstractEpollChannel var1, ChannelPromise var2) {
      this.arg$1 = var1;
      this.arg$2 = var2;
   }

   @Override
   public void operationComplete(Future var1) {
      this.arg$1.lambda$doRegister$0(this.arg$2, var1);
   }
}
