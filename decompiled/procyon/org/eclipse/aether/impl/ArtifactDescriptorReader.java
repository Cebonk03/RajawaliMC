// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.impl;

import org.eclipse.aether.resolution.ArtifactDescriptorException;
import org.eclipse.aether.resolution.ArtifactDescriptorResult;
import org.eclipse.aether.resolution.ArtifactDescriptorRequest;
import org.eclipse.aether.RepositorySystemSession;

public interface ArtifactDescriptorReader
{
    ArtifactDescriptorResult readArtifactDescriptor(final RepositorySystemSession p0, final ArtifactDescriptorRequest p1) throws ArtifactDescriptorException;
}
