// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.named.support;

import java.util.Collections;
import java.util.Map;
import java.util.ArrayDeque;
import java.util.concurrent.TimeUnit;
import org.slf4j.LoggerFactory;
import java.util.Deque;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.eclipse.aether.named.NamedLock;

public abstract class NamedLockSupport implements NamedLock
{
    protected final Logger logger;
    private final String name;
    private final NamedLockFactorySupport factory;
    private final ConcurrentHashMap<Thread, Deque<String>> diagnosticState;
    
    public NamedLockSupport(final String name, final NamedLockFactorySupport factory) {
        this.logger = LoggerFactory.getLogger(this.getClass());
        this.name = name;
        this.factory = factory;
        this.diagnosticState = (factory.isDiagnosticEnabled() ? new ConcurrentHashMap<Thread, Deque<String>>() : null);
    }
    
    @Override
    public String name() {
        return this.name;
    }
    
    @Override
    public boolean lockShared(final long time, final TimeUnit unit) throws InterruptedException {
        Deque<String> steps = null;
        if (this.diagnosticState != null) {
            steps = this.diagnosticState.computeIfAbsent(Thread.currentThread(), k -> new ArrayDeque());
        }
        if (steps != null) {
            steps.push("wait-shared");
        }
        final boolean result = this.doLockShared(time, unit);
        if (steps != null) {
            steps.pop();
            if (result) {
                steps.push("shared");
            }
        }
        return result;
    }
    
    protected abstract boolean doLockShared(final long p0, final TimeUnit p1) throws InterruptedException;
    
    @Override
    public boolean lockExclusively(final long time, final TimeUnit unit) throws InterruptedException {
        Deque<String> steps = null;
        if (this.diagnosticState != null) {
            steps = this.diagnosticState.computeIfAbsent(Thread.currentThread(), k -> new ArrayDeque());
        }
        if (steps != null) {
            steps.push("wait-exclusive");
        }
        final boolean result = this.doLockExclusively(time, unit);
        if (steps != null) {
            steps.pop();
            if (result) {
                steps.push("exclusive");
            }
        }
        return result;
    }
    
    protected abstract boolean doLockExclusively(final long p0, final TimeUnit p1) throws InterruptedException;
    
    @Override
    public void unlock() {
        this.doUnlock();
        if (this.diagnosticState != null) {
            this.diagnosticState.computeIfAbsent(Thread.currentThread(), k -> new ArrayDeque()).pop();
        }
    }
    
    protected abstract void doUnlock();
    
    @Override
    public void close() {
        this.doClose();
    }
    
    protected void doClose() {
        this.factory.closeLock(this.name);
    }
    
    public Map<Thread, Deque<String>> diagnosticState() {
        if (this.diagnosticState != null) {
            return this.diagnosticState;
        }
        return Collections.emptyMap();
    }
    
    @Override
    public String toString() {
        return this.getClass().getSimpleName() + "{name='" + this.name + '\'' + '}';
    }
}
