// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.named.support;

import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;
import java.util.ArrayDeque;
import java.util.Deque;

public class AdaptedSemaphoreNamedLock extends NamedLockSupport
{
    private static final int NONE = 0;
    private static final int SHARED = 1;
    private static final int EXCLUSIVE = Integer.MAX_VALUE;
    private final ThreadLocal<Deque<Integer>> threadPerms;
    private final AdaptedSemaphore semaphore;
    
    public AdaptedSemaphoreNamedLock(final String name, final NamedLockFactorySupport factory, final AdaptedSemaphore semaphore) {
        super(name, factory);
        this.threadPerms = ThreadLocal.withInitial((Supplier<? extends Deque<Integer>>)ArrayDeque::new);
        this.semaphore = semaphore;
    }
    
    @Override
    protected boolean doLockShared(final long time, final TimeUnit unit) throws InterruptedException {
        final Deque<Integer> perms = this.threadPerms.get();
        if (!perms.isEmpty()) {
            perms.push(0);
            return true;
        }
        if (this.semaphore.tryAcquire(1, time, unit)) {
            perms.push(1);
            return true;
        }
        return false;
    }
    
    @Override
    protected boolean doLockExclusively(final long time, final TimeUnit unit) throws InterruptedException {
        final Deque<Integer> perms = this.threadPerms.get();
        if (!perms.isEmpty()) {
            if (perms.contains(Integer.MAX_VALUE)) {
                perms.push(0);
                return true;
            }
            throw new LockUpgradeNotSupportedException((NamedLockSupport)this);
        }
        else {
            if (this.semaphore.tryAcquire(Integer.MAX_VALUE, time, unit)) {
                perms.push(Integer.MAX_VALUE);
                return true;
            }
            return false;
        }
    }
    
    @Override
    protected void doUnlock() {
        final Deque<Integer> steps = this.threadPerms.get();
        if (steps.isEmpty()) {
            throw new IllegalStateException("Wrong API usage: unlock without lock");
        }
        final int step = steps.pop();
        if (step > 0) {
            this.semaphore.release(step);
        }
    }
    
    public interface AdaptedSemaphore
    {
        boolean tryAcquire(final int p0, final long p1, final TimeUnit p2) throws InterruptedException;
        
        void release(final int p0);
    }
}
