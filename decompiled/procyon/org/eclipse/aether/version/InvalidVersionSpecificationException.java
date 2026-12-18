// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.version;

import org.eclipse.aether.RepositoryException;

public class InvalidVersionSpecificationException extends RepositoryException
{
    private final String version;
    
    public InvalidVersionSpecificationException(final String version, final String message) {
        super(message);
        this.version = version;
    }
    
    public InvalidVersionSpecificationException(final String version, final Throwable cause) {
        super("Could not parse version specification " + version + RepositoryException.getMessage(": ", cause), cause);
        this.version = version;
    }
    
    public InvalidVersionSpecificationException(final String version, final String message, final Throwable cause) {
        super(message, cause);
        this.version = version;
    }
    
    public String getVersion() {
        return this.version;
    }
}
