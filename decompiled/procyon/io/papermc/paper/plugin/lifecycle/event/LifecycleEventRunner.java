// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.lifecycle.event;

import java.util.ArrayList;
import io.papermc.paper.plugin.lifecycle.event.registrar.ReloadableRegistrarEvent;
import java.util.Objects;
import io.papermc.paper.plugin.lifecycle.event.registrar.RegistrarEventImpl;
import io.papermc.paper.plugin.lifecycle.event.registrar.PaperRegistrar;
import io.papermc.paper.plugin.lifecycle.event.registrar.RegistrarEvent;
import java.util.Iterator;
import org.bukkit.plugin.Plugin;
import io.papermc.paper.plugin.lifecycle.event.types.OwnerAwareLifecycleEvent;
import java.util.function.Predicate;
import io.papermc.paper.plugin.lifecycle.event.types.AbstractLifecycleEventType;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEventType;
import java.util.List;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;

@DefaultQualifier(NonNull.class)
public class LifecycleEventRunner
{
    public static final LifecycleEventRunner INSTANCE;
    private final List<LifecycleEventType<?, ?, ?>> lifecycleEventTypes;
    private boolean blockPluginReloading;
    
    public <O extends LifecycleEventOwner> void checkRegisteredHandler(final O owner, final AbstractLifecycleEventType<O, ?, ?> eventType) {
        if (eventType.blocksReloading(owner)) {
            this.blockPluginReloading = true;
        }
    }
    
    public boolean blocksPluginReloading() {
        return this.blockPluginReloading;
    }
    
    public <O extends LifecycleEventOwner, E extends LifecycleEvent, ET extends LifecycleEventType<O, E, ?>> void addEventType(final ET eventType) {
        this.lifecycleEventTypes.add(eventType);
    }
    
    public <O extends LifecycleEventOwner, E extends PaperLifecycleEvent> void callEvent(final LifecycleEventType<O, ? super E, ?> eventType, final E event) {
        this.callEvent(eventType, event, $ -> true);
    }
    
    public <O extends LifecycleEventOwner, E extends PaperLifecycleEvent> void callEvent(final LifecycleEventType<O, ? super E, ?> eventType, final E event, final Predicate<? super O> ownerPredicate) {
        final AbstractLifecycleEventType<O, ? super E, ?> lifecycleEventType = (AbstractLifecycleEventType)eventType;
        lifecycleEventType.forEachHandler(event, registeredHandler -> {
            try {
                if (event instanceof OwnerAwareLifecycleEvent) {
                    final OwnerAwareLifecycleEvent<?> ownerAwareEvent = (OwnerAwareLifecycleEvent<?>)event;
                    ownerAwareGenericHelper(ownerAwareEvent, registeredHandler.owner());
                }
                registeredHandler.lifecycleEventHandler().run(event);
            }
            catch (final Throwable ex) {
                new RuntimeException("Could not run '%s' lifecycle event handler from %s".formatted(lifecycleEventType.name(), registeredHandler.owner().getPluginMeta().getDisplayName()), ex);
                throw;
            }
            finally {
                if (event instanceof OwnerAwareLifecycleEvent) {
                    final OwnerAwareLifecycleEvent<?> ownerAwareEvent2 = (OwnerAwareLifecycleEvent<?>)event;
                    ownerAwareEvent2.setOwner(null);
                }
            }
            return;
        }, handler -> ownerPredicate.test(handler.owner()));
        event.invalidate();
    }
    
    private static <O extends LifecycleEventOwner> void ownerAwareGenericHelper(final OwnerAwareLifecycleEvent<O> event, final LifecycleEventOwner possibleOwner) {
        final O owner = event.castOwner(possibleOwner);
        if (owner != null) {
            event.setOwner(owner);
            return;
        }
        throw new IllegalStateException("Found invalid owner " + String.valueOf(possibleOwner) + " for event " + String.valueOf(event));
    }
    
    public void unregisterAllEventHandlersFor(final Plugin plugin) {
        for (final LifecycleEventType<?, ?, ?> lifecycleEventType : this.lifecycleEventTypes) {
            this.removeEventHandlersOwnedBy(lifecycleEventType, plugin);
        }
    }
    
    private <O extends LifecycleEventOwner> void removeEventHandlersOwnedBy(final LifecycleEventType<O, ?, ?> eventType, final Plugin possibleOwner) {
        final AbstractLifecycleEventType<O, ?, ?> lifecycleEventType = (AbstractLifecycleEventType)eventType;
        lifecycleEventType.removeMatching(registeredHandler -> registeredHandler.owner().getPluginMeta().getName().equals(possibleOwner.getPluginMeta().getName()));
    }
    
    public <O extends LifecycleEventOwner, R extends PaperRegistrar<? super O>> void callStaticRegistrarEvent(final LifecycleEventType<O, ? extends RegistrarEvent<? super R>, ?> lifecycleEventType, final R registrar, final Class<? extends O> ownerClass) {
        final RegistrarEventImpl event = new RegistrarEventImpl(registrar, ownerClass);
        Objects.requireNonNull(ownerClass);
        this.callEvent((LifecycleEventType<O, ? super RegistrarEventImpl, ?>)lifecycleEventType, event, ownerClass::isInstance);
    }
    
    public <O extends LifecycleEventOwner, R extends PaperRegistrar<? super O>> void callReloadableRegistrarEvent(final LifecycleEventType<O, ? extends ReloadableRegistrarEvent<? super R>, ?> lifecycleEventType, final R registrar, final Class<? extends O> ownerClass, final ReloadableRegistrarEvent.Cause cause) {
        final RegistrarEventImpl.ReloadableImpl event = new RegistrarEventImpl.ReloadableImpl(registrar, ownerClass, cause);
        Objects.requireNonNull(ownerClass);
        this.callEvent((LifecycleEventType<O, ? super RegistrarEventImpl.ReloadableImpl, ?>)lifecycleEventType, event, ownerClass::isInstance);
    }
    
    private LifecycleEventRunner() {
        this.lifecycleEventTypes = new ArrayList<LifecycleEventType<?, ?, ?>>();
        this.blockPluginReloading = false;
    }
    
    static {
        INSTANCE = new LifecycleEventRunner();
    }
}
