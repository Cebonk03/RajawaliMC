/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.network;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import net.minecraft.network.BandwidthDebugMonitor;
import net.minecraft.network.HiddenByteBuf;

public class MonitoredLocalFrameDecoder
extends ChannelInboundHandlerAdapter {
    private final BandwidthDebugMonitor monitor;
    private static transient /* synthetic */ String ZpKfrclOkk = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public MonitoredLocalFrameDecoder(BandwidthDebugMonitor monitor) {
        this.monitor = monitor;
    }

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) {
        if ((msg = HiddenByteBuf.unpack(msg)) instanceof ByteBuf) {
            ByteBuf byteBuf = (ByteBuf)msg;
            this.monitor.onReceive(byteBuf.readableBytes());
        }
        ctx.fireChannelRead(msg);
    }
}

