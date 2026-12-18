// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.transfer;

import org.eclipse.aether.repository.RemoteRepository;
import org.eclipse.aether.RepositoryException;

public class NoRepositoryConnectorException extends RepositoryException
{
    private final transient RemoteRepository repository;
    
    public NoRepositoryConnectorException(final RemoteRepository repository) {
        this(repository, toMessage(repository));
    }
    
    public NoRepositoryConnectorException(final RemoteRepository repository, final String message) {
        super(message);
        this.repository = repository;
    }
    
    public NoRepositoryConnectorException(final RemoteRepository repository, final Throwable cause) {
        this(repository, toMessage(repository), cause);
    }
    
    public NoRepositoryConnectorException(final RemoteRepository repository, final String message, final Throwable cause) {
        super(message, cause);
        this.repository = repository;
    }
    
    private static String toMessage(final RemoteRepository repository) {
        if (repository != null) {
            return "No connector available to access repository " + repository.getId() + " (" + repository.getUrl() + ") of type " + repository.getContentType();
        }
        return "No connector available to access repository";
    }
    
    public RemoteRepository getRepository() {
        return this.repository;
    }
}
