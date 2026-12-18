// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.util.repository;

import java.util.Objects;
import org.eclipse.aether.resolution.ArtifactDescriptorPolicyRequest;
import org.eclipse.aether.RepositorySystemSession;
import org.eclipse.aether.resolution.ArtifactDescriptorPolicy;

public final class SimpleArtifactDescriptorPolicy implements ArtifactDescriptorPolicy
{
    private final int policy;
    
    public SimpleArtifactDescriptorPolicy(final boolean ignoreMissing, final boolean ignoreInvalid) {
        this((ignoreMissing ? 1 : 0) | (ignoreInvalid ? 2 : 0));
    }
    
    public SimpleArtifactDescriptorPolicy(final int policy) {
        this.policy = policy;
    }
    
    @Override
    public int getPolicy(final RepositorySystemSession session, final ArtifactDescriptorPolicyRequest request) {
        Objects.requireNonNull(session, "session cannot be null");
        Objects.requireNonNull(request, "request cannot be null");
        return this.policy;
    }
}
