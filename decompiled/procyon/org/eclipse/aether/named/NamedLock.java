// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.named;

import java.util.concurrent.TimeUnit;

public interface NamedLock extends AutoCloseable
{
    String name();
    
    boolean lockShared(final long p0, final TimeUnit p1) throws InterruptedException;
    
    boolean lockExclusively(final long p0, final TimeUnit p1) throws InterruptedException;
    
    void unlock();
    
    void close();
}
