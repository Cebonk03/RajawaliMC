// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.resolution;

import org.eclipse.aether.RepositoryException;

public class DependencyResolutionException extends RepositoryException
{
    private final transient DependencyResult result;
    
    public DependencyResolutionException(final DependencyResult result, final Throwable cause) {
        super(getMessage(cause), cause);
        this.result = result;
    }
    
    public DependencyResolutionException(final DependencyResult result, final String message, final Throwable cause) {
        super(message, cause);
        this.result = result;
    }
    
    private static String getMessage(final Throwable cause) {
        String msg = null;
        if (cause != null) {
            msg = cause.getMessage();
        }
        if (msg == null || msg.isEmpty()) {
            msg = "Could not resolve transitive dependencies";
        }
        return msg;
    }
    
    public DependencyResult getResult() {
        return this.result;
    }
}
