/*
 * Decompiled with CFR 0.152.
 */
package io.netty.channel;

import io.netty.channel.DefaultMaxMessagesRecvByteBufAllocator;
import io.netty.channel.RecvByteBufAllocator;

public final class ServerChannelRecvByteBufAllocator
extends DefaultMaxMessagesRecvByteBufAllocator {
    private static transient /* synthetic */ String AwJqjFDrPo = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public ServerChannelRecvByteBufAllocator() {
        super(1, true);
    }

    @Override
    public RecvByteBufAllocator.Handle newHandle() {
        return new DefaultMaxMessagesRecvByteBufAllocator.MaxMessageHandle(){
            private static transient /* synthetic */ String kqcBaoOVyP = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public int guess() {
                return 128;
            }
        };
    }
}

