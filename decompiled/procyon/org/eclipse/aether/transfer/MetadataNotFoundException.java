// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.transfer;

import org.eclipse.aether.repository.RemoteRepository;
import org.eclipse.aether.repository.LocalRepository;
import org.eclipse.aether.metadata.Metadata;

public class MetadataNotFoundException extends MetadataTransferException
{
    public MetadataNotFoundException(final Metadata metadata, final LocalRepository repository) {
        super(metadata, null, "Could not find metadata " + metadata + getString(" in ", repository));
    }
    
    private static String getString(final String prefix, final LocalRepository repository) {
        if (repository == null) {
            return "";
        }
        return prefix + repository.getId() + " (" + repository.getBasedir() + ")";
    }
    
    public MetadataNotFoundException(final Metadata metadata, final RemoteRepository repository) {
        super(metadata, repository, "Could not find metadata " + metadata + MetadataTransferException.getString(" in ", repository));
    }
    
    public MetadataNotFoundException(final Metadata metadata, final RemoteRepository repository, final String message) {
        super(metadata, repository, message);
    }
    
    public MetadataNotFoundException(final Metadata metadata, final RemoteRepository repository, final String message, final boolean fromCache) {
        super(metadata, repository, message, fromCache);
    }
    
    public MetadataNotFoundException(final Metadata metadata, final RemoteRepository repository, final String message, final Throwable cause) {
        super(metadata, repository, message, cause);
    }
}
