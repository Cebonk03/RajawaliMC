// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.resolution;

import org.eclipse.aether.RepositoryException;

public class ArtifactDescriptorException extends RepositoryException
{
    private final transient ArtifactDescriptorResult result;
    
    public ArtifactDescriptorException(final ArtifactDescriptorResult result) {
        super("Failed to read artifact descriptor" + ((result != null) ? (" for " + result.getRequest().getArtifact()) : ""), getCause(result));
        this.result = result;
    }
    
    public ArtifactDescriptorException(final ArtifactDescriptorResult result, final String message) {
        super(message, getCause(result));
        this.result = result;
    }
    
    public ArtifactDescriptorException(final ArtifactDescriptorResult result, final String message, final Throwable cause) {
        super(message, cause);
        this.result = result;
    }
    
    public ArtifactDescriptorResult getResult() {
        return this.result;
    }
    
    private static Throwable getCause(final ArtifactDescriptorResult result) {
        Throwable cause = null;
        if (result != null && !result.getExceptions().isEmpty()) {
            cause = result.getExceptions().get(0);
        }
        return cause;
    }
}
