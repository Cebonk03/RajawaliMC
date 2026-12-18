// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.internal.impl;

import org.eclipse.aether.metadata.Metadata;
import org.eclipse.aether.repository.RemoteRepository;
import org.eclipse.aether.artifact.Artifact;

public interface LocalPathPrefixComposer
{
    String getPathPrefixForLocalArtifact(final Artifact p0);
    
    String getPathPrefixForRemoteArtifact(final Artifact p0, final RemoteRepository p1);
    
    String getPathPrefixForLocalMetadata(final Metadata p0);
    
    String getPathPrefixForRemoteMetadata(final Metadata p0, final RemoteRepository p1);
}
