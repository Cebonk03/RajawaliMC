// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network;

import net.minecraft.network.codec.IdDispatchCodec;
import io.netty.handler.codec.DecoderException;

public class SkipPacketDecoderException extends DecoderException implements IdDispatchCodec.DontDecorateException, SkipPacketException
{
    public SkipPacketDecoderException(final String message) {
        super(message);
    }
    
    public SkipPacketDecoderException(final Throwable cause) {
        super(cause);
    }
}
