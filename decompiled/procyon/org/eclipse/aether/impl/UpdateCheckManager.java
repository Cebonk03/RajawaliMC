// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.impl;

import org.eclipse.aether.transfer.MetadataTransferException;
import org.eclipse.aether.metadata.Metadata;
import org.eclipse.aether.transfer.ArtifactTransferException;
import org.eclipse.aether.artifact.Artifact;
import org.eclipse.aether.RepositorySystemSession;

public interface UpdateCheckManager
{
    void checkArtifact(final RepositorySystemSession p0, final UpdateCheck<Artifact, ArtifactTransferException> p1);
    
    void touchArtifact(final RepositorySystemSession p0, final UpdateCheck<Artifact, ArtifactTransferException> p1);
    
    void checkMetadata(final RepositorySystemSession p0, final UpdateCheck<Metadata, MetadataTransferException> p1);
    
    void touchMetadata(final RepositorySystemSession p0, final UpdateCheck<Metadata, MetadataTransferException> p1);
}
