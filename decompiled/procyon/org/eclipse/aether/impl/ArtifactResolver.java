// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.impl;

import java.util.List;
import java.util.Collection;
import org.eclipse.aether.resolution.ArtifactResolutionException;
import org.eclipse.aether.resolution.ArtifactResult;
import org.eclipse.aether.resolution.ArtifactRequest;
import org.eclipse.aether.RepositorySystemSession;

public interface ArtifactResolver
{
    ArtifactResult resolveArtifact(final RepositorySystemSession p0, final ArtifactRequest p1) throws ArtifactResolutionException;
    
    List<ArtifactResult> resolveArtifacts(final RepositorySystemSession p0, final Collection<? extends ArtifactRequest> p1) throws ArtifactResolutionException;
}
