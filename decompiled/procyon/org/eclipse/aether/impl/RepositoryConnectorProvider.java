// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.impl;

import org.eclipse.aether.transfer.NoRepositoryConnectorException;
import org.eclipse.aether.spi.connector.RepositoryConnector;
import org.eclipse.aether.repository.RemoteRepository;
import org.eclipse.aether.RepositorySystemSession;

public interface RepositoryConnectorProvider
{
    RepositoryConnector newRepositoryConnector(final RepositorySystemSession p0, final RemoteRepository p1) throws NoRepositoryConnectorException;
}
