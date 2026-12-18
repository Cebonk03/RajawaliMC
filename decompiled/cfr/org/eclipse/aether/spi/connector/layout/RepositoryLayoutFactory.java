/*
 * Decompiled with CFR 0.152.
 */
package org.eclipse.aether.spi.connector.layout;

import org.eclipse.aether.RepositorySystemSession;
import org.eclipse.aether.repository.RemoteRepository;
import org.eclipse.aether.spi.connector.layout.RepositoryLayout;
import org.eclipse.aether.transfer.NoRepositoryLayoutException;

public interface RepositoryLayoutFactory {
    public RepositoryLayout newInstance(RepositorySystemSession var1, RemoteRepository var2) throws NoRepositoryLayoutException;

    public float getPriority();
}

