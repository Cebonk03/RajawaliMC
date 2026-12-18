// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.transfer;

import org.eclipse.aether.repository.RemoteRepository;
import org.eclipse.aether.artifact.Artifact;

public class ArtifactFilteredOutException extends ArtifactNotFoundException
{
    public ArtifactFilteredOutException(final Artifact artifact, final RemoteRepository repository, final String message) {
        super(artifact, repository, message);
    }
}
