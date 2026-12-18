/*
 * Decompiled with CFR 0.152.
 */
package io.netty.channel.epoll;

import io.netty.channel.ChannelPromise;
import io.netty.channel.epoll.AbstractEpollChannel;
import io.netty.util.concurrent.Future;
import io.netty.util.concurrent.GenericFutureListener;

final class AbstractEpollChannel$$Lambda
implements GenericFutureListener {
    private final AbstractEpollChannel arg$1;
    private final ChannelPromise arg$2;
    private static transient /* synthetic */ String VuYAWlSJwt = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private AbstractEpollChannel$$Lambda(AbstractEpollChannel abstractEpollChannel, ChannelPromise channelPromise) {
        this.arg$1 = abstractEpollChannel;
        this.arg$2 = channelPromise;
    }

    public void operationComplete(Future future) {
        this.arg$1.lambda$doRegister$0(this.arg$2, future);
    }
}

