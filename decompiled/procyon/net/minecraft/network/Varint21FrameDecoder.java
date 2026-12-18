// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network;

import java.util.List;
import io.netty.handler.codec.CorruptedFrameException;
import io.netty.channel.ChannelHandlerContext;
import io.netty.buffer.Unpooled;
import io.netty.buffer.ByteBuf;
import io.netty.handler.codec.ByteToMessageDecoder;

public class Varint21FrameDecoder extends ByteToMessageDecoder
{
    private static final int MAX_VARINT21_BYTES = 3;
    private final ByteBuf helperBuf;
    private final BandwidthDebugMonitor monitor;
    
    public Varint21FrameDecoder(final BandwidthDebugMonitor monitor) {
        this.helperBuf = Unpooled.directBuffer(3);
        this.monitor = monitor;
    }
    
    @Override
    protected void handlerRemoved0(final ChannelHandlerContext ctx) {
        this.helperBuf.release();
    }
    
    private static boolean copyVarint(final ByteBuf in, final ByteBuf out) {
        for (int i = 0; i < 3; ++i) {
            if (!in.isReadable()) {
                return false;
            }
            final byte _byte = in.readByte();
            out.writeByte(_byte);
            if (!VarInt.hasContinuationBit(_byte)) {
                return true;
            }
        }
        throw new CorruptedFrameException("length wider than 21-bit");
    }
    
    @Override
    protected void decode(final ChannelHandlerContext ctx, final ByteBuf in, final List<Object> out) {
        if (!ctx.channel().isActive()) {
            in.skipBytes(in.readableBytes());
            return;
        }
        in.markReaderIndex();
        this.helperBuf.clear();
        if (!copyVarint(in, this.helperBuf)) {
            in.resetReaderIndex();
        }
        else {
            final int i = VarInt.read(this.helperBuf);
            if (i == 0) {
                throw new CorruptedFrameException("Frame length cannot be zero");
            }
            if (in.readableBytes() < i) {
                in.resetReaderIndex();
            }
            else {
                if (this.monitor != null) {
                    this.monitor.onReceive(i + VarInt.getByteSize(i));
                }
                out.add(in.readBytes(i));
            }
        }
    }
}
