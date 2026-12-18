// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.impl;

import org.eclipse.aether.repository.NoLocalRepositoryManagerException;
import org.eclipse.aether.repository.LocalRepositoryManager;
import org.eclipse.aether.repository.LocalRepository;
import org.eclipse.aether.RepositorySystemSession;

public interface LocalRepositoryProvider
{
    LocalRepositoryManager newLocalRepositoryManager(final RepositorySystemSession p0, final LocalRepository p1) throws NoLocalRepositoryManagerException;
}
