/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.network;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import net.minecraft.network.HiddenByteBuf;

public class LocalFrameDecoder
extends ChannelInboundHandlerAdapter {
    private static transient /* synthetic */ String rerpiudSbF = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public void channelRead(ChannelHandlerContext context, Object msg) {
        context.fireChannelRead(HiddenByteBuf.unpack(msg));
    }
}

