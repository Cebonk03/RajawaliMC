// 
// Decompiled by Procyon v0.6.0
// 

package com.velocitypowered.natives.encryption;

import io.netty.buffer.ByteBuf;
import com.velocitypowered.natives.Native;
import com.velocitypowered.natives.Disposable;

public interface VelocityCipher extends Disposable, Native
{
    void process(final ByteBuf p0);
}
