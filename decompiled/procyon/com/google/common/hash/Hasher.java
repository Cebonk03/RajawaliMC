// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.hash;

import java.nio.charset.Charset;
import java.nio.ByteBuffer;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import com.google.common.annotations.Beta;

@Beta
public interface Hasher extends PrimitiveSink
{
    @CanIgnoreReturnValue
    Hasher putByte(final byte b);
    
    @CanIgnoreReturnValue
    Hasher putBytes(final byte[] bytes);
    
    @CanIgnoreReturnValue
    Hasher putBytes(final byte[] bytes, final int off, final int len);
    
    @CanIgnoreReturnValue
    Hasher putBytes(final ByteBuffer bytes);
    
    @CanIgnoreReturnValue
    Hasher putShort(final short s);
    
    @CanIgnoreReturnValue
    Hasher putInt(final int i);
    
    @CanIgnoreReturnValue
    Hasher putLong(final long l);
    
    @CanIgnoreReturnValue
    Hasher putFloat(final float f);
    
    @CanIgnoreReturnValue
    Hasher putDouble(final double d);
    
    @CanIgnoreReturnValue
    Hasher putBoolean(final boolean b);
    
    @CanIgnoreReturnValue
    Hasher putChar(final char c);
    
    @CanIgnoreReturnValue
    Hasher putUnencodedChars(final CharSequence charSequence);
    
    @CanIgnoreReturnValue
    Hasher putString(final CharSequence charSequence, final Charset charset);
    
    @CanIgnoreReturnValue
     <T> Hasher putObject(@ParametricNullness final T instance, final Funnel<? super T> funnel);
    
    HashCode hash();
    
    @Deprecated
    int hashCode();
}
