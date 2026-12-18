// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network;

import io.netty.handler.codec.EncoderException;
import java.nio.charset.StandardCharsets;
import io.netty.handler.codec.DecoderException;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.ByteBuf;

public class Utf8String
{
    public static String read(final ByteBuf buffer, final int maxLength) {
        final int i = ByteBufUtil.utf8MaxBytes(maxLength);
        final int i2 = VarInt.read(buffer);
        if (i2 > i) {
            throw new DecoderException("The received encoded string buffer length is longer than maximum allowed (" + i2 + " > " + i);
        }
        if (i2 < 0) {
            throw new DecoderException("The received encoded string buffer length is less than zero! Weird string!");
        }
        final int i3 = buffer.readableBytes();
        if (i2 > i3) {
            throw new DecoderException("Not enough bytes in buffer, expected " + i2 + ", but got " + i3);
        }
        final String string = buffer.toString(buffer.readerIndex(), i2, StandardCharsets.UTF_8);
        buffer.readerIndex(buffer.readerIndex() + i2);
        if (string.length() > maxLength) {
            throw new DecoderException("The received string length is longer than maximum allowed (" + string.length() + " > " + maxLength);
        }
        return string;
    }
    
    public static void write(final ByteBuf buffer, final CharSequence string, final int maxLength) {
        if (string.length() > maxLength) {
            throw new EncoderException("String too big (was " + string.length() + " characters, max " + maxLength);
        }
        final int i = ByteBufUtil.utf8MaxBytes(string);
        final ByteBuf byteBuf = buffer.alloc().buffer(i);
        try {
            final int i2 = ByteBufUtil.writeUtf8(byteBuf, string);
            final int i3 = ByteBufUtil.utf8MaxBytes(maxLength);
            if (i2 > i3) {
                throw new EncoderException("String too big (was " + i2 + " bytes encoded, max " + i3);
            }
            VarInt.write(buffer, i2);
            buffer.writeBytes(byteBuf);
        }
        finally {
            byteBuf.release();
        }
    }
}
