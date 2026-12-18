// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network;

import javax.crypto.ShortBufferException;
import io.netty.channel.ChannelHandlerContext;
import io.netty.buffer.ByteBuf;
import javax.crypto.Cipher;

public class CipherBase
{
    private final Cipher cipher;
    private byte[] heapIn;
    private byte[] heapOut;
    
    protected CipherBase(final Cipher cipher) {
        this.heapIn = new byte[0];
        this.heapOut = new byte[0];
        this.cipher = cipher;
    }
    
    private byte[] bufToByte(final ByteBuf buffer) {
        final int i = buffer.readableBytes();
        if (this.heapIn.length < i) {
            this.heapIn = new byte[i];
        }
        buffer.readBytes(this.heapIn, 0, i);
        return this.heapIn;
    }
    
    protected ByteBuf decipher(final ChannelHandlerContext ctx, final ByteBuf buffer) throws ShortBufferException {
        final int i = buffer.readableBytes();
        final byte[] bytes = this.bufToByte(buffer);
        final ByteBuf byteBuf = ctx.alloc().heapBuffer(this.cipher.getOutputSize(i));
        byteBuf.writerIndex(this.cipher.update(bytes, 0, i, byteBuf.array(), byteBuf.arrayOffset()));
        return byteBuf;
    }
    
    protected void encipher(final ByteBuf input, final ByteBuf out) throws ShortBufferException {
        final int i = input.readableBytes();
        final byte[] bytes = this.bufToByte(input);
        final int outputSize = this.cipher.getOutputSize(i);
        if (this.heapOut.length < outputSize) {
            this.heapOut = new byte[outputSize];
        }
        out.writeBytes(this.heapOut, 0, this.cipher.update(bytes, 0, i, this.heapOut));
    }
}
