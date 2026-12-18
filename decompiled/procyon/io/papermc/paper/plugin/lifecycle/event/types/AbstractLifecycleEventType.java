// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.lifecycle.event.types;

import io.papermc.paper.plugin.lifecycle.event.handler.LifecycleEventHandler;
import io.papermc.paper.plugin.lifecycle.event.handler.configuration.AbstractLifecycleEventHandlerConfiguration;
import java.util.function.Predicate;
import java.util.function.Consumer;
import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import io.papermc.paper.plugin.lifecycle.event.LifecycleEventRunner;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;
import io.papermc.paper.plugin.lifecycle.event.handler.configuration.LifecycleEventHandlerConfiguration;
import io.papermc.paper.plugin.lifecycle.event.LifecycleEvent;
import io.papermc.paper.plugin.lifecycle.event.LifecycleEventOwner;

@DefaultQualifier(NonNull.class)
public abstract class AbstractLifecycleEventType<O extends LifecycleEventOwner, E extends LifecycleEvent, C extends LifecycleEventHandlerConfiguration<O>> implements LifecycleEventType<O, E, C>
{
    private final String name;
    private final Class<? extends O> ownerType;
    
    protected AbstractLifecycleEventType(final String name, final Class<? extends O> ownerType) {
        this.name = name;
        this.ownerType = ownerType;
        LifecycleEventRunner.INSTANCE.addEventType(this);
    }
    
    @Override
    public String name() {
        return this.name;
    }
    
    private void verifyOwner(final O owner) {
        if (!this.ownerType.isInstance(owner)) {
            throw new IllegalArgumentException("You cannot register the lifecycle event '" + this.name + "' on " + String.valueOf(owner));
        }
    }
    
    public boolean blocksReloading(final O eventOwner) {
        return eventOwner instanceof BootstrapContext;
    }
    
    public abstract boolean hasHandlers();
    
    public abstract void forEachHandler(final E p0, final Consumer<RegisteredHandler<O, E>> p1, final Predicate<RegisteredHandler<O, E>> p2);
    
    public abstract void removeMatching(final Predicate<RegisteredHandler<O, E>> p0);
    
    protected abstract void register(final O p0, final AbstractLifecycleEventHandlerConfiguration<O, E> p1);
    
    public final void tryRegister(final O owner, final AbstractLifecycleEventHandlerConfiguration<O, E> config) {
        this.verifyOwner(owner);
        LifecycleEventRunner.INSTANCE.checkRegisteredHandler(owner, this);
        this.register(owner, config);
    }
    
    record RegisteredHandler<O extends LifecycleEventOwner, E extends LifecycleEvent>(O owner, AbstractLifecycleEventHandlerConfiguration<O, E> config) {
        public LifecycleEventHandler<? super E> lifecycleEventHandler() {
            return this.config().handler();
        }
    }
}
