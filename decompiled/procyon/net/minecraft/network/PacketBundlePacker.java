// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network;

import io.netty.handler.codec.DecoderException;
import java.util.List;
import io.netty.channel.ChannelHandlerContext;
import net.minecraft.network.protocol.BundlerInfo;
import net.minecraft.network.protocol.Packet;
import io.netty.handler.codec.MessageToMessageDecoder;

public class PacketBundlePacker extends MessageToMessageDecoder<Packet<?>>
{
    private final BundlerInfo bundlerInfo;
    private BundlerInfo.Bundler currentBundler;
    
    public PacketBundlePacker(final BundlerInfo bundlerInfo) {
        this.bundlerInfo = bundlerInfo;
    }
    
    @Override
    protected void decode(final ChannelHandlerContext ctx, final Packet<?> packet, final List<Object> list) throws Exception {
        if (this.currentBundler != null) {
            verifyNonTerminalPacket(packet);
            final Packet<?> packet2 = this.currentBundler.addPacket(packet);
            if (packet2 != null) {
                this.currentBundler = null;
                list.add(packet2);
            }
        }
        else {
            final BundlerInfo.Bundler bundler = this.bundlerInfo.startPacketBundling(packet);
            if (bundler != null) {
                verifyNonTerminalPacket(packet);
                this.currentBundler = bundler;
            }
            else {
                list.add(packet);
                if (packet.isTerminal()) {
                    ctx.pipeline().remove(ctx.name());
                }
            }
        }
    }
    
    private static void verifyNonTerminalPacket(final Packet<?> packet) {
        if (packet.isTerminal()) {
            throw new DecoderException("Terminal message received in bundle");
        }
    }
}
