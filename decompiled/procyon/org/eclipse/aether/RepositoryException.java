// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether;

public class RepositoryException extends Exception
{
    public RepositoryException(final String message) {
        super(message);
    }
    
    public RepositoryException(final String message, final Throwable cause) {
        super(message, cause);
    }
    
    protected static String getMessage(final String prefix, final Throwable cause) {
        String msg = "";
        if (cause != null) {
            msg = cause.getMessage();
            if (msg == null || msg.isEmpty()) {
                msg = cause.getClass().getSimpleName();
            }
            msg = prefix + msg;
        }
        return msg;
    }
}
