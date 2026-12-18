// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event;

import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;
import java.util.Map;
import java.util.ListIterator;
import java.util.Collection;
import java.util.function.Consumer;
import java.util.Objects;
import java.util.EnumSet;
import java.util.Optional;
import org.jetbrains.annotations.NotNull;
import org.bukkit.plugin.Plugin;
import java.util.List;
import java.util.Iterator;
import java.util.Set;
import java.util.ArrayList;
import java.util.EnumMap;
import org.bukkit.plugin.RegisteredListener;

public class HandlerList
{
    private volatile RegisteredListener[] handlers;
    private final EnumMap<EventPriority, ArrayList<RegisteredListener>> handlerslots;
    private static final ArrayList<HandlerList> allLists;
    private static final Set<String> EVENT_TYPES;
    
    public static void bakeAll() {
        synchronized (HandlerList.allLists) {
            for (final HandlerList h : HandlerList.allLists) {
                h.bake();
            }
        }
    }
    
    public static void unregisterAll() {
        synchronized (HandlerList.allLists) {
            for (final HandlerList h : HandlerList.allLists) {
                synchronized (h) {
                    for (final List<RegisteredListener> list : h.handlerslots.values()) {
                        list.clear();
                    }
                    h.handlers = null;
                }
            }
        }
    }
    
    public static void unregisterAll(@NotNull final Plugin plugin) {
        synchronized (HandlerList.allLists) {
            for (final HandlerList h : HandlerList.allLists) {
                h.unregister(plugin);
            }
        }
    }
    
    public static void unregisterAll(@NotNull final Listener listener) {
        synchronized (HandlerList.allLists) {
            for (final HandlerList h : HandlerList.allLists) {
                h.unregister(listener);
            }
        }
    }
    
    public HandlerList() {
        this.handlers = null;
        final Optional map = StackWalker.getInstance(EnumSet.of(StackWalker.Option.RETAIN_CLASS_REFERENCE), 4).walk(s -> s.filter(f -> Event.class.isAssignableFrom(f.getDeclaringClass())).findFirst()).map(f -> f.getDeclaringClass().getName());
        final Set<String> event_TYPES = HandlerList.EVENT_TYPES;
        Objects.requireNonNull(event_TYPES);
        map.ifPresent(event_TYPES::add);
        this.handlerslots = new EnumMap<EventPriority, ArrayList<RegisteredListener>>(EventPriority.class);
        for (final EventPriority o : EventPriority.values()) {
            this.handlerslots.put(o, new ArrayList<RegisteredListener>());
        }
        synchronized (HandlerList.allLists) {
            HandlerList.allLists.add(this);
        }
    }
    
    public synchronized void register(@NotNull final RegisteredListener listener) {
        if (this.handlerslots.get(listener.getPriority()).contains(listener)) {
            throw new IllegalStateException("This listener is already registered to priority " + listener.getPriority().toString());
        }
        this.handlers = null;
        this.handlerslots.get(listener.getPriority()).add(listener);
    }
    
    public void registerAll(@NotNull final Collection<RegisteredListener> listeners) {
        for (final RegisteredListener listener : listeners) {
            this.register(listener);
        }
    }
    
    public synchronized void unregister(@NotNull final RegisteredListener listener) {
        if (this.handlerslots.get(listener.getPriority()).remove(listener)) {
            this.handlers = null;
        }
    }
    
    public synchronized void unregister(@NotNull final Plugin plugin) {
        boolean changed = false;
        for (final List<RegisteredListener> list : this.handlerslots.values()) {
            final ListIterator<RegisteredListener> i = list.listIterator();
            while (i.hasNext()) {
                if (i.next().getPlugin().equals(plugin)) {
                    i.remove();
                    changed = true;
                }
            }
        }
        if (changed) {
            this.handlers = null;
        }
    }
    
    public synchronized void unregister(@NotNull final Listener listener) {
        boolean changed = false;
        for (final List<RegisteredListener> list : this.handlerslots.values()) {
            final ListIterator<RegisteredListener> i = list.listIterator();
            while (i.hasNext()) {
                if (i.next().getListener().equals(listener)) {
                    i.remove();
                    changed = true;
                }
            }
        }
        if (changed) {
            this.handlers = null;
        }
    }
    
    public synchronized void bake() {
        if (this.handlers != null) {
            return;
        }
        final List<RegisteredListener> entries = new ArrayList<RegisteredListener>();
        for (final Map.Entry<EventPriority, ArrayList<RegisteredListener>> entry : this.handlerslots.entrySet()) {
            entries.addAll(entry.getValue());
        }
        this.handlers = entries.toArray(new RegisteredListener[entries.size()]);
    }
    
    @NotNull
    public RegisteredListener[] getRegisteredListeners() {
        RegisteredListener[] handlers;
        while ((handlers = this.handlers) == null) {
            this.bake();
        }
        return handlers;
    }
    
    @NotNull
    public static ArrayList<RegisteredListener> getRegisteredListeners(@NotNull final Plugin plugin) {
        final ArrayList<RegisteredListener> listeners = new ArrayList<RegisteredListener>();
        synchronized (HandlerList.allLists) {
            for (final HandlerList h : HandlerList.allLists) {
                synchronized (h) {
                    for (final List<RegisteredListener> list : h.handlerslots.values()) {
                        for (final RegisteredListener listener : list) {
                            if (listener.getPlugin().equals(plugin)) {
                                listeners.add(listener);
                            }
                        }
                    }
                }
            }
        }
        return listeners;
    }
    
    @NotNull
    public static ArrayList<HandlerList> getHandlerLists() {
        synchronized (HandlerList.allLists) {
            return (ArrayList)HandlerList.allLists.clone();
        }
    }
    
    static {
        allLists = new ArrayList<HandlerList>();
        EVENT_TYPES = ConcurrentHashMap.newKeySet();
    }
}
