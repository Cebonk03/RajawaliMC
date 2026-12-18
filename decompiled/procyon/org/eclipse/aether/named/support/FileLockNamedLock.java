// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.named.support;

import java.nio.channels.OverlappingFileLockException;
import java.util.function.Function;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayDeque;
import java.util.function.Predicate;
import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;
import java.util.HashMap;
import java.util.concurrent.locks.ReentrantLock;
import java.nio.channels.FileLock;
import java.util.concurrent.atomic.AtomicReference;
import java.nio.channels.FileChannel;
import java.util.Deque;
import java.util.Map;

public final class FileLockNamedLock extends NamedLockSupport
{
    private static final long RETRY_SLEEP_MILLIS = 100L;
    private static final long LOCK_POSITION = 0L;
    private static final long LOCK_SIZE = 1L;
    private final Map<Thread, Deque<Boolean>> threadSteps;
    private final FileChannel fileChannel;
    private final AtomicReference<FileLock> fileLockRef;
    private final ReentrantLock criticalRegion;
    
    public FileLockNamedLock(final String name, final FileChannel fileChannel, final NamedLockFactorySupport factory) {
        super(name, factory);
        this.threadSteps = new HashMap<Thread, Deque<Boolean>>();
        this.fileChannel = fileChannel;
        this.fileLockRef = new AtomicReference<FileLock>(null);
        this.criticalRegion = new ReentrantLock();
    }
    
    @Override
    protected boolean doLockShared(final long time, final TimeUnit unit) throws InterruptedException {
        return (boolean)Retry.retry(time, unit, 100L, (Callable)this::doLockShared, (Predicate)null, (Object)false);
    }
    
    @Override
    protected boolean doLockExclusively(final long time, final TimeUnit unit) throws InterruptedException {
        return (boolean)Retry.retry(time, unit, 100L, (Callable)this::doLockExclusively, (Predicate)null, (Object)false);
    }
    
    private Boolean doLockShared() {
        if (this.criticalRegion.tryLock()) {
            try {
                final Deque<Boolean> steps = this.threadSteps.computeIfAbsent(Thread.currentThread(), k -> new ArrayDeque());
                final FileLock obtainedLock = this.fileLockRef.get();
                if (obtainedLock != null) {
                    if (obtainedLock.isShared()) {
                        steps.push(Boolean.TRUE);
                        return true;
                    }
                    final boolean weOwnExclusive = steps.contains(Boolean.FALSE);
                    if (weOwnExclusive) {
                        steps.push(Boolean.TRUE);
                        return true;
                    }
                    return null;
                }
                else {
                    final FileLock fileLock = this.obtainFileLock(true);
                    if (fileLock != null) {
                        this.fileLockRef.set(fileLock);
                        steps.push(Boolean.TRUE);
                        return true;
                    }
                }
            }
            finally {
                this.criticalRegion.unlock();
            }
        }
        return null;
    }
    
    private Boolean doLockExclusively() {
        if (this.criticalRegion.tryLock()) {
            try {
                final Deque<Boolean> steps = this.threadSteps.computeIfAbsent(Thread.currentThread(), k -> new ArrayDeque());
                final FileLock obtainedLock = this.fileLockRef.get();
                if (obtainedLock != null) {
                    if (obtainedLock.isShared()) {
                        final boolean weOwnShared = steps.contains(Boolean.TRUE);
                        if (weOwnShared) {
                            throw new LockUpgradeNotSupportedException((NamedLockSupport)this);
                        }
                        return null;
                    }
                    else {
                        final boolean weOwnExclusive = steps.contains(Boolean.FALSE);
                        if (weOwnExclusive) {
                            steps.push(Boolean.FALSE);
                            return true;
                        }
                        return null;
                    }
                }
                else {
                    final FileLock fileLock = this.obtainFileLock(false);
                    if (fileLock != null) {
                        this.fileLockRef.set(fileLock);
                        steps.push(Boolean.FALSE);
                        return true;
                    }
                }
            }
            finally {
                this.criticalRegion.unlock();
            }
        }
        return null;
    }
    
    @Override
    protected void doUnlock() {
        this.criticalRegion.lock();
        try {
            final Deque<Boolean> steps = this.threadSteps.computeIfAbsent(Thread.currentThread(), k -> new ArrayDeque());
            if (steps.isEmpty()) {
                throw new IllegalStateException("Wrong API usage: unlock without lock");
            }
            steps.pop();
            if (steps.isEmpty() && !this.anyOtherThreadHasSteps()) {
                try {
                    this.fileLockRef.getAndSet(null).release();
                }
                catch (final IOException e) {
                    throw new UncheckedIOException(e);
                }
            }
        }
        finally {
            this.criticalRegion.unlock();
        }
    }
    
    private boolean anyOtherThreadHasSteps() {
        return this.threadSteps.entrySet().stream().filter(e -> !Thread.currentThread().equals(e.getKey())).map((Function<? super Object, ?>)Map.Entry::getValue).anyMatch(d -> !d.isEmpty());
    }
    
    private FileLock obtainFileLock(final boolean shared) {
        FileLock result;
        try {
            result = this.fileChannel.tryLock(0L, 1L, shared);
        }
        catch (final OverlappingFileLockException e) {
            this.logger.trace("File lock overlap on '{}'", this.name(), e);
            return null;
        }
        catch (final IOException e2) {
            this.logger.trace("Failure on acquire of file lock for '{}'", this.name(), e2);
            throw new UncheckedIOException("Failed to acquire lock file channel for '" + this.name() + "'", e2);
        }
        return result;
    }
}
