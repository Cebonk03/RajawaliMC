// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.named.support;

import org.eclipse.aether.named.NamedLock;
import java.util.Deque;
import java.util.Iterator;
import java.util.Map;
import java.util.HashMap;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.LoggerFactory;
import java.util.concurrent.ConcurrentMap;
import org.slf4j.Logger;
import org.eclipse.aether.named.NamedLockFactory;

public abstract class NamedLockFactorySupport implements NamedLockFactory
{
    private static final boolean DIAGNOSTIC_ENABLED;
    protected final Logger logger;
    private final ConcurrentMap<String, NamedLockFactorySupport.NamedLockHolder> locks;
    private final boolean diagnosticEnabled;
    
    public NamedLockFactorySupport() {
        this(NamedLockFactorySupport.DIAGNOSTIC_ENABLED);
    }
    
    public NamedLockFactorySupport(final boolean diagnosticEnabled) {
        this.logger = LoggerFactory.getLogger(this.getClass());
        this.locks = new ConcurrentHashMap<String, NamedLockFactorySupport.NamedLockHolder>();
        this.diagnosticEnabled = diagnosticEnabled;
    }
    
    public boolean isDiagnosticEnabled() {
        return this.diagnosticEnabled;
    }
    
    @Override
    public NamedLockSupport getLock(final String name) {
        return NamedLockFactorySupport.NamedLockHolder.access$000((NamedLockFactorySupport.NamedLockHolder)this.locks.compute(name, (k, v) -> {
            if (v == null) {
                v = new NamedLockFactorySupport.NamedLockHolder(this.createLock(k), (NamedLockFactorySupport.NamedLockFactorySupport$1)null);
            }
            NamedLockFactorySupport.NamedLockHolder.access$400(v);
            return v;
        }));
    }
    
    @Override
    public void shutdown() {
    }
    
    @Override
    public <E extends Throwable> E onFailure(final E failure) {
        if (this.isDiagnosticEnabled()) {
            final Map<String, NamedLockFactorySupport.NamedLockHolder> locks = new HashMap<String, NamedLockFactorySupport.NamedLockHolder>(this.locks);
            final int activeLocks = locks.size();
            this.logger.info("Diagnostic dump of lock factory");
            this.logger.info("===============================");
            this.logger.info("Implementation: {}", this.getClass().getName());
            this.logger.info("Active locks: {}", (Object)activeLocks);
            this.logger.info("");
            if (activeLocks > 0) {
                for (final Map.Entry<String, NamedLockFactorySupport.NamedLockHolder> entry : locks.entrySet()) {
                    final String name = entry.getKey();
                    final int refCount = NamedLockFactorySupport.NamedLockHolder.access$100((NamedLockFactorySupport.NamedLockHolder)entry.getValue()).get();
                    final NamedLockSupport lock = NamedLockFactorySupport.NamedLockHolder.access$000((NamedLockFactorySupport.NamedLockHolder)entry.getValue());
                    this.logger.info("Name: {}", name);
                    this.logger.info("RefCount: {}", (Object)refCount);
                    final Map<Thread, Deque<String>> diag = lock.diagnosticState();
                    diag.forEach((key, value) -> this.logger.info("  {} -> {}", key, value));
                }
                this.logger.info("");
            }
        }
        return failure;
    }
    
    public void closeLock(final String name) {
        this.locks.compute(name, (k, v) -> {
            if (v != null && NamedLockFactorySupport.NamedLockHolder.access$200(v) == 0) {
                this.destroyLock(NamedLockFactorySupport.NamedLockHolder.access$000(v).name());
                return null;
            }
            else {
                return (NamedLockFactorySupport.NamedLockHolder)(NamedLockFactorySupport.NamedLockHolder)v;
            }
        });
    }
    
    protected abstract NamedLockSupport createLock(final String p0);
    
    protected void destroyLock(final String name) {
    }
    
    static {
        DIAGNOSTIC_ENABLED = Boolean.getBoolean("aether.named.diagnostic.enabled");
    }
}
