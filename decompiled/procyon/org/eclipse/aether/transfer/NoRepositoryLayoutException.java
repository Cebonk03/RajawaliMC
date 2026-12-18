// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.transfer;

import org.eclipse.aether.repository.RemoteRepository;
import org.eclipse.aether.RepositoryException;

public class NoRepositoryLayoutException extends RepositoryException
{
    private final transient RemoteRepository repository;
    
    public NoRepositoryLayoutException(final RemoteRepository repository) {
        this(repository, toMessage(repository));
    }
    
    public NoRepositoryLayoutException(final RemoteRepository repository, final String message) {
        super(message);
        this.repository = repository;
    }
    
    public NoRepositoryLayoutException(final RemoteRepository repository, final Throwable cause) {
        this(repository, toMessage(repository), cause);
    }
    
    public NoRepositoryLayoutException(final RemoteRepository repository, final String message, final Throwable cause) {
        super(message, cause);
        this.repository = repository;
    }
    
    private static String toMessage(final RemoteRepository repository) {
        if (repository != null) {
            return "Unsupported repository layout " + repository.getContentType();
        }
        return "Unsupported repository layout";
    }
    
    public RemoteRepository getRepository() {
        return this.repository;
    }
}
