/*
 * Decompiled with CFR 0.152.
 */
package io.netty.channel;

import io.netty.channel.AbstractChannelHandlerContext;

final class AbstractChannelHandlerContext$Tasks$$Lambda
implements Runnable {
    private final AbstractChannelHandlerContext arg$1;
    private static transient /* synthetic */ String yxyPZrGmSR = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private AbstractChannelHandlerContext$Tasks$$Lambda(AbstractChannelHandlerContext abstractChannelHandlerContext) {
        this.arg$1 = abstractChannelHandlerContext;
    }

    @Override
    public void run() {
        AbstractChannelHandlerContext.Tasks.lambda$new$0(this.arg$1);
    }
}

