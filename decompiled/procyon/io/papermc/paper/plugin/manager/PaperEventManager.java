// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.manager;

import java.util.Arrays;
import org.bukkit.Warning;
import java.util.HashSet;
import org.bukkit.event.EventHandler;
import com.google.common.collect.Sets;
import java.util.HashMap;
import java.lang.reflect.Method;
import co.aikar.timings.TimedEventExecutor;
import org.bukkit.plugin.EventExecutor;
import org.bukkit.event.EventPriority;
import java.util.Iterator;
import java.util.Collection;
import java.util.Set;
import java.util.Map;
import org.bukkit.plugin.IllegalPluginAccessException;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.RegisteredListener;
import org.bukkit.event.HandlerList;
import com.destroystokyo.paper.exception.ServerException;
import com.destroystokyo.paper.exception.ServerEventException;
import com.destroystokyo.paper.event.server.ServerExceptionEvent;
import org.bukkit.plugin.AuthorNagException;
import java.util.logging.Level;
import gg.hoplite.silvera.event.EventUtil;
import com.universeprojects.config.UniverseConfig;
import org.jetbrains.annotations.NotNull;
import org.bukkit.event.Event;
import org.bukkit.Server;

class PaperEventManager
{
    private final Server server;
    
    public PaperEventManager(final Server server) {
        this.server = server;
    }
    
    public void callEvent(@NotNull final Event event) {
        if (!UniverseConfig.allowAsynchronousEventCalls) {
            if (event.isAsynchronous() && this.server.isPrimaryThread()) {
                throw new IllegalStateException(event.getEventName() + " may only be triggered asynchronously.");
            }
            if (!event.isAsynchronous() && !this.server.isPrimaryThread() && !this.server.isStopping()) {
                throw new IllegalStateException(event.getEventName() + " may only be triggered synchronously.");
            }
        }
        if (EventUtil.shouldCancelBotEvent(event)) {
            return;
        }
        final HandlerList handlers = event.getHandlers();
        final RegisteredListener[] registeredListeners;
        final RegisteredListener[] listeners = registeredListeners = handlers.getRegisteredListeners();
        for (int length = registeredListeners.length, i = 0; i < length; ++i) {
            final RegisteredListener registration = registeredListeners[i];
            if (registration.getPlugin().isEnabled()) {
                if (event.isExcluded(registration.getPlugin())) {
                    return;
                }
                try {
                    registration.callEvent(event);
                }
                catch (final AuthorNagException ex) {
                    final Plugin plugin = registration.getPlugin();
                    if (plugin.isNaggable()) {
                        plugin.setNaggable(false);
                        this.server.getLogger().log(Level.SEVERE, String.format("Nag author(s): '%s' of '%s' about the following: %s", plugin.getPluginMeta().getAuthors(), plugin.getPluginMeta().getDisplayName(), ex.getMessage()));
                    }
                }
                catch (final Throwable ex2) {
                    final String msg = "Could not pass event " + event.getEventName() + " to " + registration.getPlugin().getPluginMeta().getDisplayName();
                    this.server.getLogger().log(Level.SEVERE, msg, ex2);
                    if (!(event instanceof ServerExceptionEvent)) {
                        this.callEvent(new ServerExceptionEvent(new ServerEventException(msg, ex2, registration.getPlugin(), registration.getListener(), event)));
                    }
                }
            }
        }
    }
    
    public void registerEvents(@NotNull final Listener listener, @NotNull final Plugin plugin) {
        if (!plugin.isEnabled()) {
            throw new IllegalPluginAccessException("Plugin attempted to register " + String.valueOf(listener) + " while not enabled");
        }
        for (final Map.Entry<Class<? extends Event>, Set<RegisteredListener>> entry : this.createRegisteredListeners(listener, plugin).entrySet()) {
            this.getEventListeners(this.getRegistrationClass(entry.getKey())).registerAll(entry.getValue());
        }
    }
    
    public void registerEvent(@NotNull final Class<? extends Event> event, @NotNull final Listener listener, @NotNull final EventPriority priority, @NotNull final EventExecutor executor, @NotNull final Plugin plugin) {
        this.registerEvent(event, listener, priority, executor, plugin, false);
    }
    
    public void registerEvent(@NotNull final Class<? extends Event> event, @NotNull final Listener listener, @NotNull final EventPriority priority, @NotNull EventExecutor executor, @NotNull final Plugin plugin, final boolean ignoreCancelled) {
        if (!plugin.isEnabled()) {
            throw new IllegalPluginAccessException("Plugin attempted to register " + String.valueOf(event) + " while not enabled");
        }
        executor = new TimedEventExecutor(executor, plugin, null, event);
        this.getEventListeners(event).register(new RegisteredListener(listener, executor, priority, plugin, ignoreCancelled));
    }
    
    @NotNull
    private HandlerList getEventListeners(@NotNull final Class<? extends Event> type) {
        try {
            final Method method = this.getRegistrationClass(type).getDeclaredMethod("getHandlerList", (Class<?>[])new Class[0]);
            method.setAccessible(true);
            return (HandlerList)method.invoke(null, new Object[0]);
        }
        catch (final Exception e) {
            throw new IllegalPluginAccessException(e.toString());
        }
    }
    
    @NotNull
    private Class<? extends Event> getRegistrationClass(@NotNull final Class<? extends Event> clazz) {
        try {
            clazz.getDeclaredMethod("getHandlerList", (Class<?>[])new Class[0]);
            return clazz;
        }
        catch (final NoSuchMethodException e) {
            if (clazz.getSuperclass() != null && !clazz.getSuperclass().equals(Event.class) && Event.class.isAssignableFrom(clazz.getSuperclass())) {
                return this.getRegistrationClass(clazz.getSuperclass().asSubclass(Event.class));
            }
            throw new IllegalPluginAccessException("Unable to find handler list for event " + clazz.getName() + ". Static getHandlerList method required!");
        }
    }
    
    @NotNull
    public Map<Class<? extends Event>, Set<RegisteredListener>> createRegisteredListeners(@NotNull final Listener listener, @NotNull final Plugin plugin) {
        final Map<Class<? extends Event>, Set<RegisteredListener>> ret = new HashMap<Class<? extends Event>, Set<RegisteredListener>>();
        Set<Method> methods;
        try {
            final Class<?> listenerClazz = listener.getClass();
            methods = (Set<Method>)Sets.union((Set<?>)Set.of((E[])listenerClazz.getMethods()), (Set<?>)Set.of((E[])listenerClazz.getDeclaredMethods()));
        }
        catch (final NoClassDefFoundError e) {
            plugin.getLogger().severe("Failed to register events for " + String.valueOf(listener.getClass()) + " because " + e.getMessage() + " does not exist.");
            return ret;
        }
        for (Method method : methods) {
            final EventHandler eh = method.getAnnotation(EventHandler.class);
            if (eh == null) {
                continue;
            }
            if (method.isBridge()) {
                continue;
            }
            if (method.isSynthetic()) {
                continue;
            }
            final Class<?> checkClass;
            if (method.getParameterTypes().length != 1 || !Event.class.isAssignableFrom(checkClass = method.getParameterTypes()[0])) {
                plugin.getLogger().severe(plugin.getPluginMeta().getDisplayName() + " attempted to register an invalid EventHandler method signature \"" + method.toGenericString() + "\" in " + String.valueOf(listener.getClass()));
            }
            else {
                final Class<? extends Event> eventClass = checkClass.asSubclass(Event.class);
                method.setAccessible(true);
                final Set<RegisteredListener> eventSet = ret.computeIfAbsent(eventClass, k -> new HashSet());
                Class<?> clazz = eventClass;
                while (Event.class.isAssignableFrom(clazz)) {
                    if (clazz.getAnnotation(Deprecated.class) != null) {
                        final Warning warning = clazz.getAnnotation(Warning.class);
                        final Warning.WarningState warningState = this.server.getWarningState();
                        if (!warningState.printFor(warning)) {
                            break;
                        }
                        plugin.getLogger().log(Level.WARNING, String.format("\"%s\" has registered a listener for %s on method \"%s\", but the event is Deprecated. \"%s\"; please notify the authors %s.", plugin.getPluginMeta().getDisplayName(), clazz.getName(), method.toGenericString(), (warning != null && warning.reason().length() != 0) ? warning.reason() : "Server performance will be affected", Arrays.toString(plugin.getPluginMeta().getAuthors().toArray())), (warningState == Warning.WarningState.ON) ? new AuthorNagException((String)null) : null);
                        break;
                    }
                    else {
                        clazz = clazz.getSuperclass();
                    }
                }
                final EventExecutor executor = new TimedEventExecutor(EventExecutor.create(method, eventClass), plugin, method, eventClass);
                eventSet.add(new RegisteredListener(listener, executor, eh.priority(), plugin, eh.ignoreCancelled()));
            }
        }
        return ret;
    }
    
    public void clearEvents() {
        HandlerList.unregisterAll();
    }
}
