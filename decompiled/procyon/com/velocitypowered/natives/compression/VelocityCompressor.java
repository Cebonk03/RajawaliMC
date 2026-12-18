// 
// Decompiled by Procyon v0.6.0
// 

package com.velocitypowered.natives.compression;

import java.util.zip.DataFormatException;
import io.netty.buffer.ByteBuf;
import com.velocitypowered.natives.Native;
import com.velocitypowered.natives.Disposable;

public interface VelocityCompressor extends Disposable, Native
{
    void inflate(final ByteBuf p0, final ByteBuf p1, final int p2) throws DataFormatException;
    
    void deflate(final ByteBuf p0, final ByteBuf p1) throws DataFormatException;
}
