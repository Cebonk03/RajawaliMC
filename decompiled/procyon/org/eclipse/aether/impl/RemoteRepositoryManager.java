// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.impl;

import org.eclipse.aether.repository.RepositoryPolicy;
import org.eclipse.aether.repository.RemoteRepository;
import java.util.List;
import org.eclipse.aether.RepositorySystemSession;

public interface RemoteRepositoryManager
{
    List<RemoteRepository> aggregateRepositories(final RepositorySystemSession p0, final List<RemoteRepository> p1, final List<RemoteRepository> p2, final boolean p3);
    
    RepositoryPolicy getPolicy(final RepositorySystemSession p0, final RemoteRepository p1, final boolean p2, final boolean p3);
}
