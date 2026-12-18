// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.impl;

public interface RepositorySystemLifecycle
{
    void systemEnded();
    
    void addOnSystemEndedHandler(final Runnable p0);
}
