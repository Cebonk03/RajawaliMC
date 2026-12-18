// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.hash;

import java.nio.charset.Charset;
import java.nio.ByteBuffer;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import com.google.common.annotations.Beta;

@Beta
public interface PrimitiveSink
{
    @CanIgnoreReturnValue
    PrimitiveSink putByte(final byte b);
    
    @CanIgnoreReturnValue
    PrimitiveSink putBytes(final byte[] bytes);
    
    @CanIgnoreReturnValue
    PrimitiveSink putBytes(final byte[] bytes, final int off, final int len);
    
    @CanIgnoreReturnValue
    PrimitiveSink putBytes(final ByteBuffer bytes);
    
    @CanIgnoreReturnValue
    PrimitiveSink putShort(final short s);
    
    @CanIgnoreReturnValue
    PrimitiveSink putInt(final int i);
    
    @CanIgnoreReturnValue
    PrimitiveSink putLong(final long l);
    
    @CanIgnoreReturnValue
    PrimitiveSink putFloat(final float f);
    
    @CanIgnoreReturnValue
    PrimitiveSink putDouble(final double d);
    
    @CanIgnoreReturnValue
    PrimitiveSink putBoolean(final boolean b);
    
    @CanIgnoreReturnValue
    PrimitiveSink putChar(final char c);
    
    @CanIgnoreReturnValue
    PrimitiveSink putUnencodedChars(final CharSequence charSequence);
    
    @CanIgnoreReturnValue
    PrimitiveSink putString(final CharSequence charSequence, final Charset charset);
}
