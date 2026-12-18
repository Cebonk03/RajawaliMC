// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network;

import com.velocitypowered.natives.Native;
import com.velocitypowered.natives.util.MoreByteBufUtils;
import java.util.List;
import io.netty.channel.ChannelHandlerContext;
import com.velocitypowered.natives.encryption.VelocityCipher;
import io.netty.buffer.ByteBuf;
import io.netty.handler.codec.MessageToMessageDecoder;

public class CipherDecoder extends MessageToMessageDecoder<ByteBuf>
{
    private final VelocityCipher cipher;
    
    public CipherDecoder(final VelocityCipher cipher) {
        this.cipher = cipher;
    }
    
    @Override
    protected void decode(final ChannelHandlerContext ctx, final ByteBuf in, final List<Object> out) throws Exception {
        final ByteBuf compatible = MoreByteBufUtils.ensureCompatible(ctx.alloc(), (Native)this.cipher, in);
        try {
            this.cipher.process(compatible);
            out.add(compatible);
        }
        catch (final Exception e) {
            compatible.release();
            throw e;
        }
    }
    
    @Override
    public void handlerRemoved(final ChannelHandlerContext ctx) {
        this.cipher.close();
    }
}
