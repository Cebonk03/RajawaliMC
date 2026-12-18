// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.named.providers;

import org.eclipse.aether.named.support.NamedLockSupport;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import org.eclipse.aether.named.support.ReadWriteLockNamedLock;
import javax.inject.Named;
import javax.inject.Singleton;
import org.eclipse.aether.named.support.NamedLockFactorySupport;

@Singleton
@Named("rwlock-local")
public class LocalReadWriteLockNamedLockFactory extends NamedLockFactorySupport
{
    public static final String NAME = "rwlock-local";
    
    @Override
    protected ReadWriteLockNamedLock createLock(final String name) {
        return new ReadWriteLockNamedLock(name, this, new ReentrantReadWriteLock());
    }
}
