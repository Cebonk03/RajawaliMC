// 
// Decompiled by Procyon v0.6.0
// 

package io.netty.channel.epoll;

import io.netty.channel.IoEvent;

public interface EpollIoEvent extends IoEvent
{
    EpollIoOps ops();
}
