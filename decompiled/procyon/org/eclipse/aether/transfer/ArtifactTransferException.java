// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.transfer;

import org.eclipse.aether.repository.RemoteRepository;
import org.eclipse.aether.artifact.Artifact;
import org.eclipse.aether.RepositoryException;

public class ArtifactTransferException extends RepositoryException
{
    private final transient Artifact artifact;
    private final transient RemoteRepository repository;
    private final boolean fromCache;
    
    static String getString(final String prefix, final RemoteRepository repository) {
        if (repository == null) {
            return "";
        }
        return prefix + repository.getId() + " (" + repository.getUrl() + ")";
    }
    
    public ArtifactTransferException(final Artifact artifact, final RemoteRepository repository, final String message) {
        this(artifact, repository, message, false);
    }
    
    public ArtifactTransferException(final Artifact artifact, final RemoteRepository repository, final String message, final boolean fromCache) {
        super(message);
        this.artifact = artifact;
        this.repository = repository;
        this.fromCache = fromCache;
    }
    
    public ArtifactTransferException(final Artifact artifact, final RemoteRepository repository, final Throwable cause) {
        this(artifact, repository, "Could not transfer artifact " + artifact + getString(" from/to ", repository) + RepositoryException.getMessage(": ", cause), cause);
    }
    
    public ArtifactTransferException(final Artifact artifact, final RemoteRepository repository, final String message, final Throwable cause) {
        super(message, cause);
        this.artifact = artifact;
        this.repository = repository;
        this.fromCache = false;
    }
    
    public Artifact getArtifact() {
        return this.artifact;
    }
    
    public RemoteRepository getRepository() {
        return this.repository;
    }
    
    public boolean isFromCache() {
        return this.fromCache;
    }
}
