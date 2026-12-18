/*
 * Decompiled with CFR 0.152.
 */
package org.eclipse.aether.internal.impl.synccontext.named;

import org.eclipse.aether.RepositorySystemSession;
import org.eclipse.aether.internal.impl.synccontext.named.NamedLockFactoryAdapter;

public interface NamedLockFactoryAdapterFactory {
    public NamedLockFactoryAdapter getAdapter(RepositorySystemSession var1);
}

