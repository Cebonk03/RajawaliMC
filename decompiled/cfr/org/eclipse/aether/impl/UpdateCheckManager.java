/*
 * Decompiled with CFR 0.152.
 */
package org.eclipse.aether.impl;

import org.eclipse.aether.RepositorySystemSession;
import org.eclipse.aether.artifact.Artifact;
import org.eclipse.aether.impl.UpdateCheck;
import org.eclipse.aether.metadata.Metadata;
import org.eclipse.aether.transfer.ArtifactTransferException;
import org.eclipse.aether.transfer.MetadataTransferException;

public interface UpdateCheckManager {
    public void checkArtifact(RepositorySystemSession var1, UpdateCheck<Artifact, ArtifactTransferException> var2);

    public void touchArtifact(RepositorySystemSession var1, UpdateCheck<Artifact, ArtifactTransferException> var2);

    public void checkMetadata(RepositorySystemSession var1, UpdateCheck<Metadata, MetadataTransferException> var2);

    public void touchMetadata(RepositorySystemSession var1, UpdateCheck<Metadata, MetadataTransferException> var2);
}

