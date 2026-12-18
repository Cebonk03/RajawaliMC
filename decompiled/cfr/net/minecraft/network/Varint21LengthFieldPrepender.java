/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.network;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.EncoderException;
import io.netty.handler.codec.MessageToByteEncoder;
import net.minecraft.network.VarInt;

@ChannelHandler.Sharable
public class Varint21LengthFieldPrepender
extends MessageToByteEncoder<ByteBuf> {
    public static final int MAX_VARINT21_BYTES = 3;
    private static transient /* synthetic */ String pJdKRSofRe = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    protected void encode(ChannelHandlerContext ctx, ByteBuf encoder, ByteBuf decoder) {
        int i = encoder.readableBytes();
        int byteSize = VarInt.getByteSize(i);
        if (byteSize > 3) {
            throw new EncoderException("Packet too large: size " + i + " is over 8");
        }
        decoder.ensureWritable(byteSize + i);
        VarInt.write(decoder, i);
        decoder.writeBytes(encoder, encoder.readerIndex(), i);
    }
}

