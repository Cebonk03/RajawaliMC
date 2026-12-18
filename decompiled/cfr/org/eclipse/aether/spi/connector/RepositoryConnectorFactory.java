/*
 * Decompiled with CFR 0.152.
 */
package org.eclipse.aether.spi.connector;

import org.eclipse.aether.RepositorySystemSession;
import org.eclipse.aether.repository.RemoteRepository;
import org.eclipse.aether.spi.connector.RepositoryConnector;
import org.eclipse.aether.transfer.NoRepositoryConnectorException;

public interface RepositoryConnectorFactory {
    public RepositoryConnector newInstance(RepositorySystemSession var1, RemoteRepository var2) throws NoRepositoryConnectorException;

    public float getPriority();
}

