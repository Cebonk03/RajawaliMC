// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.spi.connector.checksum;

import org.eclipse.aether.transfer.TransferResource;
import org.eclipse.aether.repository.RemoteRepository;
import org.eclipse.aether.RepositorySystemSession;

public interface ChecksumPolicyProvider
{
    ChecksumPolicy newChecksumPolicy(final RepositorySystemSession p0, final RemoteRepository p1, final TransferResource p2, final String p3);
    
    String getEffectiveChecksumPolicy(final RepositorySystemSession p0, final String p1, final String p2);
}
