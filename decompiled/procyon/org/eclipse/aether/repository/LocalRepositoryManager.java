// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.repository;

import org.eclipse.aether.RepositorySystemSession;
import org.eclipse.aether.metadata.Metadata;
import org.eclipse.aether.artifact.Artifact;

public interface LocalRepositoryManager
{
    LocalRepository getRepository();
    
    String getPathForLocalArtifact(final Artifact p0);
    
    String getPathForRemoteArtifact(final Artifact p0, final RemoteRepository p1, final String p2);
    
    String getPathForLocalMetadata(final Metadata p0);
    
    String getPathForRemoteMetadata(final Metadata p0, final RemoteRepository p1, final String p2);
    
    LocalArtifactResult find(final RepositorySystemSession p0, final LocalArtifactRequest p1);
    
    void add(final RepositorySystemSession p0, final LocalArtifactRegistration p1);
    
    LocalMetadataResult find(final RepositorySystemSession p0, final LocalMetadataRequest p1);
    
    void add(final RepositorySystemSession p0, final LocalMetadataRegistration p1);
}
