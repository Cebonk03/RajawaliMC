// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.plugin;

import org.bukkit.event.EventException;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.jetbrains.annotations.NotNull;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

public class RegisteredListener
{
    private final Listener listener;
    private final EventPriority priority;
    private final Plugin plugin;
    private final EventExecutor executor;
    private final boolean ignoreCancelled;
    
    public RegisteredListener(@NotNull final Listener listener, @NotNull final EventExecutor executor, @NotNull final EventPriority priority, @NotNull final Plugin plugin, final boolean ignoreCancelled) {
        this.listener = listener;
        this.priority = priority;
        this.plugin = plugin;
        this.executor = executor;
        this.ignoreCancelled = ignoreCancelled;
    }
    
    @NotNull
    public Listener getListener() {
        return this.listener;
    }
    
    @NotNull
    public Plugin getPlugin() {
        return this.plugin;
    }
    
    @NotNull
    public EventPriority getPriority() {
        return this.priority;
    }
    
    public void callEvent(@NotNull final Event event) throws EventException {
        if (event instanceof Cancellable && ((Cancellable)event).isCancelled() && this.isIgnoringCancelled()) {
            return;
        }
        this.executor.execute(this.listener, event);
    }
    
    public boolean isIgnoringCancelled() {
        return this.ignoreCancelled;
    }
    
    @NotNull
    public EventExecutor getExecutor() {
        return this.executor;
    }
    
    @Override
    public String toString() {
        return "RegisteredListener{plugin=\"" + this.plugin.getName() + "\", listener=\"" + String.valueOf(this.listener) + "\", executor=\"" + String.valueOf(this.executor) + "\", priority=\"" + this.priority.name() + " (" + this.priority.getSlot() + ")\", ignoringCancelled=" + this.ignoreCancelled;
    }
}
