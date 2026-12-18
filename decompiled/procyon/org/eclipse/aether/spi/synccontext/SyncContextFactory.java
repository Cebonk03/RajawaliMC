// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.spi.synccontext;

import org.eclipse.aether.SyncContext;
import org.eclipse.aether.RepositorySystemSession;

public interface SyncContextFactory
{
    SyncContext newInstance(final RepositorySystemSession p0, final boolean p1);
}
