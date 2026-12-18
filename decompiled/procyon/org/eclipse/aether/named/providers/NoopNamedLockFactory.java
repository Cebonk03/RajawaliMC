// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.named.providers;

import java.util.concurrent.TimeUnit;
import org.eclipse.aether.named.support.NamedLockSupport;
import javax.inject.Named;
import javax.inject.Singleton;
import org.eclipse.aether.named.support.NamedLockFactorySupport;

@Singleton
@Named("noop")
public class NoopNamedLockFactory extends NamedLockFactorySupport
{
    public static final String NAME = "noop";
    
    @Override
    protected NoopNamedLock createLock(final String name) {
        return new NoopNamedLock(name, this, null);
    }
    
    private static final class NoopNamedLock extends NamedLockSupport
    {
        private NoopNamedLock(final String name, final NamedLockFactorySupport factory) {
            super(name, factory);
        }
        
        @Override
        protected boolean doLockShared(final long time, final TimeUnit unit) {
            return true;
        }
        
        @Override
        protected boolean doLockExclusively(final long time, final TimeUnit unit) {
            return true;
        }
        
        @Override
        protected void doUnlock() {
        }
    }
}
