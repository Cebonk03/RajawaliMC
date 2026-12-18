// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.named.support;

import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;
import java.util.ArrayDeque;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.Deque;

public class ReadWriteLockNamedLock extends NamedLockSupport
{
    private final ThreadLocal<Deque<ReadWriteLockNamedLock.Step>> threadSteps;
    private final ReadWriteLock readWriteLock;
    
    public ReadWriteLockNamedLock(final String name, final NamedLockFactorySupport factory, final ReadWriteLock readWriteLock) {
        super(name, factory);
        this.threadSteps = ThreadLocal.withInitial((Supplier<? extends Deque<ReadWriteLockNamedLock.Step>>)ArrayDeque::new);
        this.readWriteLock = readWriteLock;
    }
    
    @Override
    protected boolean doLockShared(final long time, final TimeUnit unit) throws InterruptedException {
        final Deque<ReadWriteLockNamedLock.Step> steps = this.threadSteps.get();
        if (this.readWriteLock.readLock().tryLock(time, unit)) {
            steps.push(ReadWriteLockNamedLock.Step.SHARED);
            return true;
        }
        return false;
    }
    
    @Override
    protected boolean doLockExclusively(final long time, final TimeUnit unit) throws InterruptedException {
        final Deque<ReadWriteLockNamedLock.Step> steps = this.threadSteps.get();
        if (!steps.isEmpty() && !steps.contains(ReadWriteLockNamedLock.Step.EXCLUSIVE)) {
            throw new LockUpgradeNotSupportedException((NamedLockSupport)this);
        }
        if (this.readWriteLock.writeLock().tryLock(time, unit)) {
            steps.push(ReadWriteLockNamedLock.Step.EXCLUSIVE);
            return true;
        }
        return false;
    }
    
    @Override
    protected void doUnlock() {
        final Deque<ReadWriteLockNamedLock.Step> steps = this.threadSteps.get();
        if (steps.isEmpty()) {
            throw new IllegalStateException("Wrong API usage: unlock without lock");
        }
        final ReadWriteLockNamedLock.Step step = steps.pop();
        if (ReadWriteLockNamedLock.Step.SHARED == step) {
            this.readWriteLock.readLock().unlock();
        }
        else if (ReadWriteLockNamedLock.Step.EXCLUSIVE == step) {
            this.readWriteLock.writeLock().unlock();
        }
    }
}
