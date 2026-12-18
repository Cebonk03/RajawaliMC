// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network;

import io.netty.handler.codec.EncoderException;
import io.netty.channel.ChannelOutboundHandlerAdapter;
import io.netty.channel.ChannelPromise;
import io.netty.handler.codec.DecoderException;
import io.netty.util.ReferenceCountUtil;
import net.minecraft.network.protocol.Packet;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelDuplexHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelOutboundHandler;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelInboundHandler;

public class UnconfiguredPipelineHandler
{
    public static <T extends PacketListener> InboundConfigurationTask setupInboundProtocol(final ProtocolInfo<T> protocolInfo) {
        return setupInboundHandler(new PacketDecoder<Object>(protocolInfo));
    }
    
    private static InboundConfigurationTask setupInboundHandler(final ChannelInboundHandler handler) {
        return ctx -> {
            ctx.pipeline().replace(ctx.name(), "decoder", handler);
            ctx.channel().config().setAutoRead(true);
        };
    }
    
    public static <T extends PacketListener> OutboundConfigurationTask setupOutboundProtocol(final ProtocolInfo<T> protocolInfo) {
        return setupOutboundHandler(new PacketEncoder<Object>(protocolInfo));
    }
    
    private static OutboundConfigurationTask setupOutboundHandler(final ChannelOutboundHandler handler) {
        return ctx -> ctx.pipeline().replace(ctx.name(), "encoder", handler);
    }
    
    public static class Inbound extends ChannelDuplexHandler
    {
        @Override
        public void channelRead(final ChannelHandlerContext ctx, final Object message) {
            if (!(message instanceof ByteBuf) && !(message instanceof Packet)) {
                ctx.fireChannelRead(message);
                return;
            }
            ReferenceCountUtil.release(message);
            throw new DecoderException("Pipeline has no inbound protocol configured, can't process packet " + String.valueOf(message));
        }
        
        @Override
        public void write(final ChannelHandlerContext ctx, final Object message, final ChannelPromise promise) throws Exception {
            if (message instanceof final InboundConfigurationTask inboundConfigurationTask) {
                try {
                    inboundConfigurationTask.run(ctx);
                }
                finally {
                    ReferenceCountUtil.release(message);
                }
                promise.setSuccess();
            }
            else {
                ctx.write(message, promise);
            }
        }
    }
    
    @FunctionalInterface
    public interface InboundConfigurationTask
    {
        void run(final ChannelHandlerContext p0);
        
        default InboundConfigurationTask andThen(final InboundConfigurationTask task) {
            return ctx -> {
                this.run(ctx);
                task.run(ctx);
            };
        }
    }
    
    public static class Outbound extends ChannelOutboundHandlerAdapter
    {
        @Override
        public void write(final ChannelHandlerContext ctx, final Object message, final ChannelPromise promise) throws Exception {
            if (message instanceof Packet) {
                ReferenceCountUtil.release(message);
                throw new EncoderException("Pipeline has no outbound protocol configured, can't process packet " + String.valueOf(message));
            }
            if (message instanceof final OutboundConfigurationTask outboundConfigurationTask) {
                try {
                    outboundConfigurationTask.run(ctx);
                }
                finally {
                    ReferenceCountUtil.release(message);
                }
                promise.setSuccess();
            }
            else {
                ctx.write(message, promise);
            }
        }
    }
    
    @FunctionalInterface
    public interface OutboundConfigurationTask
    {
        void run(final ChannelHandlerContext p0);
        
        default OutboundConfigurationTask andThen(final OutboundConfigurationTask task) {
            return ctx -> {
                this.run(ctx);
                task.run(ctx);
            };
        }
    }
}
