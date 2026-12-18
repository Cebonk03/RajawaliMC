/*
 * Decompiled with CFR 0.152.
 */
package com.velocitypowered.natives.compression;

import com.velocitypowered.natives.Disposable;
import com.velocitypowered.natives.Native;
import io.netty.buffer.ByteBuf;
import java.util.zip.DataFormatException;

public interface VelocityCompressor
extends Disposable,
Native {
    public void inflate(ByteBuf var1, ByteBuf var2, int var3) throws DataFormatException;

    public void deflate(ByteBuf var1, ByteBuf var2) throws DataFormatException;
}

