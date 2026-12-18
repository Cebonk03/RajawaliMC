/*
 * Decompiled with CFR 0.152.
 */
package com.velocitypowered.natives;

import java.io.Closeable;

public interface Disposable
extends Closeable {
    @Override
    public void close();
}

