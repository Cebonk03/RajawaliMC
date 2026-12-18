// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network;

import io.netty.channel.ChannelHandler;
import net.minecraft.network.protocol.Packet;
import io.netty.channel.ChannelHandlerContext;

public interface ProtocolSwapHandler
{
    default void handleInboundTerminalPacket(final ChannelHandlerContext ctx, final Packet<?> packet) {
        if (packet.isTerminal()) {
            ctx.channel().config().setAutoRead(false);
            ctx.pipeline().addBefore(ctx.name(), "inbound_config", new UnconfiguredPipelineHandler.Inbound());
            ctx.pipeline().remove(ctx.name());
        }
    }
    
    default void handleOutboundTerminalPacket(final ChannelHandlerContext ctx, final Packet<?> packet) {
        if (packet.isTerminal()) {
            ctx.pipeline().addAfter(ctx.name(), "outbound_config", new UnconfiguredPipelineHandler.Outbound());
            ctx.pipeline().remove(ctx.name());
        }
    }
}
