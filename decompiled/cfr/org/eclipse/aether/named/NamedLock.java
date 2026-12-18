/*
 * Decompiled with CFR 0.152.
 */
package org.eclipse.aether.named;

import java.util.concurrent.TimeUnit;

public interface NamedLock
extends AutoCloseable {
    public String name();

    public boolean lockShared(long var1, TimeUnit var3) throws InterruptedException;

    public boolean lockExclusively(long var1, TimeUnit var3) throws InterruptedException;

    public void unlock();

    @Override
    public void close();
}

