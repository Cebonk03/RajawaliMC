// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.internal.impl;

import java.util.Objects;
import java.util.Iterator;
import java.util.List;
import org.eclipse.aether.MultiRuntimeException;
import java.util.ArrayList;
import javax.inject.Inject;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.inject.Named;
import javax.inject.Singleton;
import org.eclipse.aether.impl.RepositorySystemLifecycle;

@Singleton
@Named
public class DefaultRepositorySystemLifecycle implements RepositorySystemLifecycle
{
    private final AtomicBoolean shutdown;
    private final CopyOnWriteArrayList<Runnable> onSystemEndedHandlers;
    
    @Inject
    public DefaultRepositorySystemLifecycle() {
        this.shutdown = new AtomicBoolean(false);
        this.onSystemEndedHandlers = new CopyOnWriteArrayList<Runnable>();
    }
    
    @Override
    public void systemEnded() {
        if (this.shutdown.compareAndSet(false, true)) {
            final ArrayList<Exception> exceptions = new ArrayList<Exception>();
            for (final Runnable onCloseHandler : this.onSystemEndedHandlers) {
                try {
                    onCloseHandler.run();
                }
                catch (final Exception e) {
                    exceptions.add(e);
                }
            }
            MultiRuntimeException.mayThrow("system on-close handler failures", (List)exceptions);
        }
    }
    
    @Override
    public void addOnSystemEndedHandler(final Runnable handler) {
        Objects.requireNonNull(handler, "handler cannot be null");
        this.requireNotShutdown();
        this.onSystemEndedHandlers.add(0, handler);
    }
    
    private void requireNotShutdown() {
        if (this.shutdown.get()) {
            throw new IllegalStateException("repository system is already shut down");
        }
    }
}
