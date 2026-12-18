// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network;

import io.netty.channel.ChannelPromise;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelOutboundHandlerAdapter;

public class LocalFrameEncoder extends ChannelOutboundHandlerAdapter
{
    @Override
    public void write(final ChannelHandlerContext context, final Object msg, final ChannelPromise promise) {
        context.write(HiddenByteBuf.pack(msg), promise);
    }
}
