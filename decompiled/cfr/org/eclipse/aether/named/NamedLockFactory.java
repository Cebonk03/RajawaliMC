/*
 * Decompiled with CFR 0.152.
 */
package org.eclipse.aether.named;

import org.eclipse.aether.named.NamedLock;

public interface NamedLockFactory {
    public NamedLock getLock(String var1);

    public void shutdown();

    default public <E extends Throwable> E onFailure(E failure) {
        return failure;
    }
}

