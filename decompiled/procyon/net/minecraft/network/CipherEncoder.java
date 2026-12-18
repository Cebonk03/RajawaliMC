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
import io.netty.handler.codec.MessageToMessageEncoder;

public class CipherEncoder extends MessageToMessageEncoder<ByteBuf>
{
    private final VelocityCipher cipher;
    
    public CipherEncoder(final VelocityCipher cipher) {
        this.cipher = cipher;
    }
    
    @Override
    protected void encode(final ChannelHandlerContext ctx, final ByteBuf message, final List<Object> list) throws Exception {
        final ByteBuf compatible = MoreByteBufUtils.ensureCompatible(ctx.alloc(), (Native)this.cipher, message);
        try {
            this.cipher.process(compatible);
            list.add(compatible);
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
