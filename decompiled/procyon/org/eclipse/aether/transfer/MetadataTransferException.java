// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.transfer;

import org.eclipse.aether.repository.RemoteRepository;
import org.eclipse.aether.metadata.Metadata;
import org.eclipse.aether.RepositoryException;

public class MetadataTransferException extends RepositoryException
{
    private final transient Metadata metadata;
    private final transient RemoteRepository repository;
    private final boolean fromCache;
    
    static String getString(final String prefix, final RemoteRepository repository) {
        if (repository == null) {
            return "";
        }
        return prefix + repository.getId() + " (" + repository.getUrl() + ")";
    }
    
    public MetadataTransferException(final Metadata metadata, final RemoteRepository repository, final String message) {
        this(metadata, repository, message, false);
    }
    
    public MetadataTransferException(final Metadata metadata, final RemoteRepository repository, final String message, final boolean fromCache) {
        super(message);
        this.metadata = metadata;
        this.repository = repository;
        this.fromCache = fromCache;
    }
    
    public MetadataTransferException(final Metadata metadata, final RemoteRepository repository, final Throwable cause) {
        this(metadata, repository, "Could not transfer metadata " + metadata + getString(" from/to ", repository) + RepositoryException.getMessage(": ", cause), cause);
    }
    
    public MetadataTransferException(final Metadata metadata, final RemoteRepository repository, final String message, final Throwable cause) {
        super(message, cause);
        this.metadata = metadata;
        this.repository = repository;
        this.fromCache = false;
    }
    
    public Metadata getMetadata() {
        return this.metadata;
    }
    
    public RemoteRepository getRepository() {
        return this.repository;
    }
    
    public boolean isFromCache() {
        return this.fromCache;
    }
}
