// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.repository;

import org.eclipse.aether.RepositoryException;

public class NoLocalRepositoryManagerException extends RepositoryException
{
    private final transient LocalRepository repository;
    
    public NoLocalRepositoryManagerException(final LocalRepository repository) {
        this(repository, toMessage(repository));
    }
    
    public NoLocalRepositoryManagerException(final LocalRepository repository, final String message) {
        super(message);
        this.repository = repository;
    }
    
    public NoLocalRepositoryManagerException(final LocalRepository repository, final Throwable cause) {
        this(repository, toMessage(repository), cause);
    }
    
    public NoLocalRepositoryManagerException(final LocalRepository repository, final String message, final Throwable cause) {
        super(message, cause);
        this.repository = repository;
    }
    
    private static String toMessage(final LocalRepository repository) {
        if (repository != null) {
            return "No manager available for local repository (" + repository.getBasedir().getAbsolutePath() + ") of type " + repository.getContentType();
        }
        return "No manager available for local repository";
    }
    
    public LocalRepository getRepository() {
        return this.repository;
    }
}
