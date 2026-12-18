// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network;

import io.netty.handler.codec.EncoderException;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelHandler;
import io.netty.buffer.ByteBuf;
import io.netty.handler.codec.MessageToByteEncoder;

@ChannelHandler.Sharable
public class Varint21LengthFieldPrepender extends MessageToByteEncoder<ByteBuf>
{
    public static final int MAX_VARINT21_BYTES = 3;
    
    @Override
    protected void encode(final ChannelHandlerContext ctx, final ByteBuf encoder, final ByteBuf decoder) {
        final int i = encoder.readableBytes();
        final int byteSize = VarInt.getByteSize(i);
        if (byteSize > 3) {
            throw new EncoderException("Packet too large: size " + i + " is over 8");
        }
        decoder.ensureWritable(byteSize + i);
        VarInt.write(decoder, i);
        decoder.writeBytes(encoder, encoder.readerIndex(), i);
    }
}
