// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.transfer;

import org.eclipse.aether.repository.RemoteRepository;
import org.eclipse.aether.RepositoryException;

public class RepositoryOfflineException extends RepositoryException
{
    private final transient RemoteRepository repository;
    
    private static String getMessage(final RemoteRepository repository) {
        if (repository == null) {
            return "Cannot access remote repositories in offline mode";
        }
        return "Cannot access " + repository.getId() + " (" + repository.getUrl() + ") in offline mode";
    }
    
    public RepositoryOfflineException(final RemoteRepository repository) {
        super(getMessage(repository));
        this.repository = repository;
    }
    
    public RepositoryOfflineException(final RemoteRepository repository, final String message) {
        super(message);
        this.repository = repository;
    }
    
    public RemoteRepository getRepository() {
        return this.repository;
    }
}
