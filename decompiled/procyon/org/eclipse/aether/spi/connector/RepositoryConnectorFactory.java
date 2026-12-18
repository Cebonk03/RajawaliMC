// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.spi.connector;

import org.eclipse.aether.transfer.NoRepositoryConnectorException;
import org.eclipse.aether.repository.RemoteRepository;
import org.eclipse.aether.RepositorySystemSession;

public interface RepositoryConnectorFactory
{
    RepositoryConnector newInstance(final RepositorySystemSession p0, final RemoteRepository p1) throws NoRepositoryConnectorException;
    
    float getPriority();
}
