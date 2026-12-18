// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network;

import com.mojang.logging.LogUtils;
import io.netty.channel.ChannelFuture;
import net.minecraft.network.protocol.Packet;
import java.util.function.Supplier;
import io.netty.channel.ChannelFutureListener;
import org.slf4j.Logger;

public class PacketSendListener
{
    private static final Logger LOGGER;
    
    public static ChannelFutureListener thenRun(final Runnable action) {
        return channelFuture -> {
            action.run();
            if (!channelFuture.isSuccess()) {
                channelFuture.channel().pipeline().fireExceptionCaught(channelFuture.cause());
            }
        };
    }
    
    public static ChannelFutureListener exceptionallySend(final Supplier<Packet<?>> packetSupplier) {
        return channelFuture -> {
            if (!channelFuture.isSuccess()) {
                final Packet<?> packet = packetSupplier.get();
                if (packet != null) {
                    PacketSendListener.LOGGER.warn("Failed to deliver packet, sending fallback {}", packet.type(), channelFuture.cause());
                    channelFuture.channel().writeAndFlush(packet, channelFuture.channel().voidPromise());
                }
                else {
                    channelFuture.channel().pipeline().fireExceptionCaught(channelFuture.cause());
                }
            }
        };
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
