// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.plugin;

import io.papermc.paper.event.executor.EventExecutorFactory;
import java.lang.reflect.Modifier;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import com.google.common.base.Preconditions;
import java.lang.reflect.Method;
import org.bukkit.event.EventException;
import org.bukkit.event.Event;
import org.jetbrains.annotations.NotNull;
import org.bukkit.event.Listener;

public interface EventExecutor
{
    void execute(@NotNull final Listener p0, @NotNull final Event p1) throws EventException;
    
    @NotNull
    default EventExecutor create(@NotNull final Method m, @NotNull final Class<? extends Event> eventClass) {
        Preconditions.checkNotNull(m, (Object)"Null method");
        Preconditions.checkArgument(m.getParameterCount() != 0, "Incorrect number of arguments %s", m.getParameterCount());
        Preconditions.checkArgument(m.getParameterTypes()[0] == eventClass, "First parameter %s doesn't match event class %s", m.getParameterTypes()[0], eventClass);
        if (m.getReturnType() != Void.TYPE) {
            final JavaPlugin plugin = JavaPlugin.getProvidingPlugin(m.getDeclaringClass());
            Bukkit.getLogger().warning("@EventHandler method " + m.getDeclaringClass().getName() + (Modifier.isStatic(m.getModifiers()) ? 46 : 35) + m.getName() + " returns non-void type " + m.getReturnType().getName() + ". This is unsupported behavior and will no longer work in a future version of Paper. This should be reported to the developers of " + plugin.getPluginMeta().getDisplayName() + " (" + String.join(",", plugin.getPluginMeta().getAuthors()));
        }
        if (!m.trySetAccessible()) {
            final JavaPlugin plugin = JavaPlugin.getProvidingPlugin(m.getDeclaringClass());
            throw new AssertionError("@EventHandler method " + m.getDeclaringClass().getName() + (Modifier.isStatic(m.getModifiers()) ? 46 : 35) + m.getName() + " is not accessible. This should be reported to the developers of " + plugin.getDescription().getName() + " (" + String.join(",", plugin.getDescription().getAuthors()));
        }
        return EventExecutorFactory.create(m, eventClass);
    }
}
