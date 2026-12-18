// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.impl;

import org.eclipse.aether.transfer.RepositoryOfflineException;
import org.eclipse.aether.repository.RemoteRepository;
import org.eclipse.aether.RepositorySystemSession;

public interface OfflineController
{
    void checkOffline(final RepositorySystemSession p0, final RemoteRepository p1) throws RepositoryOfflineException;
}
