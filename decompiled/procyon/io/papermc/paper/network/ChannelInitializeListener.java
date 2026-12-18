// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.network;

import io.netty.channel.Channel;

@FunctionalInterface
public interface ChannelInitializeListener
{
    void afterInitChannel(final Channel p0);
}
