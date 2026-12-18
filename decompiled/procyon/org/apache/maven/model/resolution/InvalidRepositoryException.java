// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.model.resolution;

import org.apache.maven.model.Repository;

public class InvalidRepositoryException extends Exception
{
    private Repository repository;
    
    public InvalidRepositoryException(final String message, final Repository repository, final Throwable cause) {
        super(message, cause);
        this.repository = repository;
    }
    
    public InvalidRepositoryException(final String message, final Repository repository) {
        super(message);
        this.repository = repository;
    }
    
    public Repository getRepository() {
        return this.repository;
    }
}
