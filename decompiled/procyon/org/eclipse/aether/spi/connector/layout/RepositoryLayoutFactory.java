// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.spi.connector.layout;

import org.eclipse.aether.transfer.NoRepositoryLayoutException;
import org.eclipse.aether.repository.RemoteRepository;
import org.eclipse.aether.RepositorySystemSession;

public interface RepositoryLayoutFactory
{
    RepositoryLayout newInstance(final RepositorySystemSession p0, final RemoteRepository p1) throws NoRepositoryLayoutException;
    
    float getPriority();
}
