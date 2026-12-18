// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.internal.impl;

import java.util.Objects;
import org.eclipse.aether.spi.connector.checksum.ChecksumPolicy;
import org.eclipse.aether.transfer.TransferResource;
import org.eclipse.aether.repository.RemoteRepository;
import org.eclipse.aether.RepositorySystemSession;
import javax.inject.Named;
import javax.inject.Singleton;
import org.eclipse.aether.spi.connector.checksum.ChecksumPolicyProvider;

@Singleton
@Named
public final class DefaultChecksumPolicyProvider implements ChecksumPolicyProvider
{
    private static final int ORDINAL_IGNORE = 0;
    private static final int ORDINAL_WARN = 1;
    private static final int ORDINAL_FAIL = 2;
    
    @Override
    public ChecksumPolicy newChecksumPolicy(final RepositorySystemSession session, final RemoteRepository repository, final TransferResource resource, final String policy) {
        Objects.requireNonNull(session, "session cannot be null");
        Objects.requireNonNull(repository, "repository cannot be null");
        Objects.requireNonNull(resource, "resource cannot be null");
        validatePolicy("policy", policy);
        switch (policy) {
            case "ignore": {
                return null;
            }
            case "fail": {
                return (ChecksumPolicy)new FailChecksumPolicy(resource);
            }
            case "warn": {
                return (ChecksumPolicy)new WarnChecksumPolicy(resource);
            }
            default: {
                throw new IllegalArgumentException("Unsupported policy: " + policy);
            }
        }
    }
    
    @Override
    public String getEffectiveChecksumPolicy(final RepositorySystemSession session, final String policy1, final String policy2) {
        Objects.requireNonNull(session, "session cannot be null");
        validatePolicy("policy1", policy1);
        validatePolicy("policy2", policy2);
        if (policy1.equals(policy2)) {
            return policy1;
        }
        final int ordinal1 = ordinalOfPolicy(policy1);
        final int ordinal2 = ordinalOfPolicy(policy2);
        if (ordinal2 < ordinal1) {
            return (ordinal2 != 1) ? policy2 : "warn";
        }
        return (ordinal1 != 1) ? policy1 : "warn";
    }
    
    private static int ordinalOfPolicy(final String policy) {
        switch (policy) {
            case "ignore": {
                return 0;
            }
            case "fail": {
                return 2;
            }
            case "warn": {
                return 1;
            }
            default: {
                throw new IllegalArgumentException("Unsupported policy: " + policy);
            }
        }
    }
    
    private static void validatePolicy(final String paramName, final String policy) {
        Objects.requireNonNull(policy, paramName + "cannot be null");
        switch (policy) {
            case "ignore":
            case "fail":
            case "warn": {
                return;
            }
            default: {
                throw new IllegalArgumentException("Unsupported policy: " + policy);
            }
        }
    }
}
