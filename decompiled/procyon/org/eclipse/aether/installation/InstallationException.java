// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.installation;

import org.eclipse.aether.RepositoryException;

public class InstallationException extends RepositoryException
{
    public InstallationException(final String message) {
        super(message);
    }
    
    public InstallationException(final String message, final Throwable cause) {
        super(message, cause);
    }
}
