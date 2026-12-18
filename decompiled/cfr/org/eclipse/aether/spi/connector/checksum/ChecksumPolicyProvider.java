/*
 * Decompiled with CFR 0.152.
 */
package org.eclipse.aether.spi.connector.checksum;

import org.eclipse.aether.RepositorySystemSession;
import org.eclipse.aether.repository.RemoteRepository;
import org.eclipse.aether.spi.connector.checksum.ChecksumPolicy;
import org.eclipse.aether.transfer.TransferResource;

public interface ChecksumPolicyProvider {
    public ChecksumPolicy newChecksumPolicy(RepositorySystemSession var1, RemoteRepository var2, TransferResource var3, String var4);

    public String getEffectiveChecksumPolicy(RepositorySystemSession var1, String var2, String var3);
}

