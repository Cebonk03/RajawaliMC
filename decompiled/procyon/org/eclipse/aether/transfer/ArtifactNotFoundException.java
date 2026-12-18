// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.transfer;

import org.eclipse.aether.repository.RemoteRepository;
import org.eclipse.aether.artifact.Artifact;

public class ArtifactNotFoundException extends ArtifactTransferException
{
    public ArtifactNotFoundException(final Artifact artifact, final RemoteRepository repository) {
        super(artifact, repository, getMessage(artifact, repository));
    }
    
    private static String getMessage(final Artifact artifact, final RemoteRepository repository) {
        final StringBuilder buffer = new StringBuilder(256);
        buffer.append("Could not find artifact ").append(artifact);
        buffer.append(ArtifactTransferException.getString(" in ", repository));
        if (artifact != null) {
            final String localPath = artifact.getProperty("localPath", null);
            if (localPath != null && repository == null) {
                buffer.append(" at specified path ").append(localPath);
            }
            final String downloadUrl = artifact.getProperty("downloadUrl", null);
            if (downloadUrl != null) {
                buffer.append(", try downloading from ").append(downloadUrl);
            }
        }
        return buffer.toString();
    }
    
    public ArtifactNotFoundException(final Artifact artifact, final RemoteRepository repository, final String message) {
        super(artifact, repository, message);
    }
    
    public ArtifactNotFoundException(final Artifact artifact, final RemoteRepository repository, final String message, final boolean fromCache) {
        super(artifact, repository, message, fromCache);
    }
    
    public ArtifactNotFoundException(final Artifact artifact, final RemoteRepository repository, final String message, final Throwable cause) {
        super(artifact, repository, message, cause);
    }
}
