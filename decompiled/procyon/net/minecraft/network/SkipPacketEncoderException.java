// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network;

import net.minecraft.network.codec.IdDispatchCodec;
import io.netty.handler.codec.EncoderException;

public class SkipPacketEncoderException extends EncoderException implements IdDispatchCodec.DontDecorateException, SkipPacketException
{
    public SkipPacketEncoderException(final String message) {
        super(message);
    }
    
    public SkipPacketEncoderException(final Throwable cause) {
        super(cause);
    }
}
