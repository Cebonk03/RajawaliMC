// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.deployment;

import org.eclipse.aether.RepositoryException;

public class DeploymentException extends RepositoryException
{
    public DeploymentException(final String message) {
        super(message);
    }
    
    public DeploymentException(final String message, final Throwable cause) {
        super(message, cause);
    }
}
