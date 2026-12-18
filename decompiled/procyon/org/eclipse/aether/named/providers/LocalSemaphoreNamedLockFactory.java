// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.named.providers;

import org.eclipse.aether.named.support.NamedLockSupport;
import java.util.concurrent.Semaphore;
import org.eclipse.aether.named.support.AdaptedSemaphoreNamedLock;
import javax.inject.Named;
import javax.inject.Singleton;
import org.eclipse.aether.named.support.NamedLockFactorySupport;

@Singleton
@Named("semaphore-local")
public class LocalSemaphoreNamedLockFactory extends NamedLockFactorySupport
{
    public static final String NAME = "semaphore-local";
    
    @Override
    protected AdaptedSemaphoreNamedLock createLock(final String name) {
        final Semaphore semaphore = new Semaphore(Integer.MAX_VALUE);
        return new AdaptedSemaphoreNamedLock(name, this, (AdaptedSemaphoreNamedLock.AdaptedSemaphore)new LocalSemaphoreNamedLockFactory.JVMSemaphore(semaphore, (LocalSemaphoreNamedLockFactory.LocalSemaphoreNamedLockFactory$1)null));
    }
}
