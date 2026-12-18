// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;

public class LocalFrameDecoder extends ChannelInboundHandlerAdapter
{
    @Override
    public void channelRead(final ChannelHandlerContext context, final Object msg) {
        context.fireChannelRead(HiddenByteBuf.unpack(msg));
    }
}
