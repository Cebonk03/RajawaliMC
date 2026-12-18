// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.named;

public interface NamedLockFactory
{
    NamedLock getLock(final String p0);
    
    void shutdown();
    
    default <E extends Throwable> E onFailure(final E failure) {
        return failure;
    }
}
