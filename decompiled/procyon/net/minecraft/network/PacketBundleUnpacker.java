// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network;

import java.util.Objects;
import java.util.List;
import io.netty.channel.ChannelHandlerContext;
import net.minecraft.network.protocol.BundlerInfo;
import net.minecraft.network.protocol.Packet;
import io.netty.handler.codec.MessageToMessageEncoder;

public class PacketBundleUnpacker extends MessageToMessageEncoder<Packet<?>>
{
    private final BundlerInfo bundlerInfo;
    
    public PacketBundleUnpacker(final BundlerInfo bundlerInfo) {
        this.bundlerInfo = bundlerInfo;
    }
    
    @Override
    protected void encode(final ChannelHandlerContext ctx, final Packet<?> packet, final List<Object> list) throws Exception {
        final BundlerInfo bundlerInfo = this.bundlerInfo;
        Objects.requireNonNull(list);
        bundlerInfo.unbundlePacket(packet, list::add);
        if (packet.isTerminal()) {
            ctx.pipeline().remove(ctx.name());
        }
    }
}
