// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.collection;

import org.eclipse.aether.RepositoryException;

public class DependencyCollectionException extends RepositoryException
{
    private final transient CollectResult result;
    
    public DependencyCollectionException(final CollectResult result) {
        super("Failed to collect dependencies for " + getSource(result), getCause(result));
        this.result = result;
    }
    
    public DependencyCollectionException(final CollectResult result, final String message) {
        super(message, getCause(result));
        this.result = result;
    }
    
    public DependencyCollectionException(final CollectResult result, final String message, final Throwable cause) {
        super(message, cause);
        this.result = result;
    }
    
    public CollectResult getResult() {
        return this.result;
    }
    
    private static String getSource(final CollectResult result) {
        if (result == null) {
            return "";
        }
        final CollectRequest request = result.getRequest();
        if (request.getRoot() != null) {
            return request.getRoot().toString();
        }
        if (request.getRootArtifact() != null) {
            return request.getRootArtifact().toString();
        }
        return request.getDependencies().toString();
    }
    
    private static Throwable getCause(final CollectResult result) {
        Throwable cause = null;
        if (result != null && !result.getExceptions().isEmpty()) {
            cause = result.getExceptions().get(0);
        }
        return cause;
    }
}
