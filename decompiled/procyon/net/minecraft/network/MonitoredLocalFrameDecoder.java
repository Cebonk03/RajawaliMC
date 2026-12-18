// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;

public class MonitoredLocalFrameDecoder extends ChannelInboundHandlerAdapter
{
    private final BandwidthDebugMonitor monitor;
    
    public MonitoredLocalFrameDecoder(final BandwidthDebugMonitor monitor) {
        this.monitor = monitor;
    }
    
    @Override
    public void channelRead(final ChannelHandlerContext ctx, Object msg) {
        msg = HiddenByteBuf.unpack(msg);
        if (msg instanceof final ByteBuf byteBuf) {
            this.monitor.onReceive(byteBuf.readableBytes());
        }
        ctx.fireChannelRead(msg);
    }
}
