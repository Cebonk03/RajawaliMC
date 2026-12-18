// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.io;

import com.google.common.annotations.GwtIncompatible;
import com.google.common.annotations.J2ktIncompatible;
import java.io.DataOutput;

@J2ktIncompatible
@GwtIncompatible
public interface ByteArrayDataOutput extends DataOutput
{
    void write(final int b);
    
    void write(final byte[] b);
    
    void write(final byte[] b, final int off, final int len);
    
    void writeBoolean(final boolean v);
    
    void writeByte(final int v);
    
    void writeShort(final int v);
    
    void writeChar(final int v);
    
    void writeInt(final int v);
    
    void writeLong(final long v);
    
    void writeFloat(final float v);
    
    void writeDouble(final double v);
    
    void writeChars(final String s);
    
    void writeUTF(final String s);
    
    @Deprecated
    void writeBytes(final String s);
    
    byte[] toByteArray();
}
