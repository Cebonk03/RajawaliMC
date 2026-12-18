/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.network;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelOutboundHandlerAdapter;
import io.netty.channel.ChannelPromise;
import net.minecraft.network.HiddenByteBuf;

public class LocalFrameEncoder
extends ChannelOutboundHandlerAdapter {
    private static transient /* synthetic */ String lHYzkqEoJH = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public void write(ChannelHandlerContext context, Object msg, ChannelPromise promise) {
        context.write(HiddenByteBuf.pack(msg), promise);
    }
}

