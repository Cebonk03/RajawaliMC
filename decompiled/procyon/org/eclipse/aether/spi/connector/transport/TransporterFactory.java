// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.spi.connector.transport;

import org.eclipse.aether.transfer.NoTransporterException;
import org.eclipse.aether.repository.RemoteRepository;
import org.eclipse.aether.RepositorySystemSession;

public interface TransporterFactory
{
    Transporter newInstance(final RepositorySystemSession p0, final RemoteRepository p1) throws NoTransporterException;
    
    float getPriority();
}
