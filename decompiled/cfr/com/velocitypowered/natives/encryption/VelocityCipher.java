/*
 * Decompiled with CFR 0.152.
 */
package com.velocitypowered.natives.encryption;

import com.velocitypowered.natives.Disposable;
import com.velocitypowered.natives.Native;
import io.netty.buffer.ByteBuf;

public interface VelocityCipher
extends Disposable,
Native {
    public void process(ByteBuf var1);
}

