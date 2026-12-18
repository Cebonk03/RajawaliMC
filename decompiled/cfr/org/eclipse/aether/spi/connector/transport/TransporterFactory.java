/*
 * Decompiled with CFR 0.152.
 */
package org.eclipse.aether.spi.connector.transport;

import org.eclipse.aether.RepositorySystemSession;
import org.eclipse.aether.repository.RemoteRepository;
import org.eclipse.aether.spi.connector.transport.Transporter;
import org.eclipse.aether.transfer.NoTransporterException;

public interface TransporterFactory {
    public Transporter newInstance(RepositorySystemSession var1, RemoteRepository var2) throws NoTransporterException;

    public float getPriority();
}

