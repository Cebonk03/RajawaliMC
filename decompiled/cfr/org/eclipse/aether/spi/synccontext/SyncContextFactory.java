/*
 * Decompiled with CFR 0.152.
 */
package org.eclipse.aether.spi.synccontext;

import org.eclipse.aether.RepositorySystemSession;
import org.eclipse.aether.SyncContext;

public interface SyncContextFactory {
    public SyncContext newInstance(RepositorySystemSession var1, boolean var2);
}

