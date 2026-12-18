// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event;

import org.jetbrains.annotations.NotNull;
import org.bukkit.Bukkit;
import java.util.HashSet;
import org.jetbrains.annotations.Nullable;
import org.bukkit.plugin.Plugin;
import java.util.Set;

public abstract class Event
{
    private String name;
    private final boolean isAsync;
    @Nullable
    private Set<Class<? extends Plugin>> exclusions;
    
    public boolean isExcluded(final Plugin plugin) {
        return this.exclusions != null && !this.exclusions.isEmpty() && this.exclusions.contains(plugin.getClass());
    }
    
    public void removeExclusion(final Plugin plugin) {
        if (this.exclusions == null) {
            this.exclusions = new HashSet<Class<? extends Plugin>>();
        }
        this.exclusions.remove(plugin.getClass());
    }
    
    public void addExclusions(final String... exclusions) {
        if (this.exclusions == null) {
            this.exclusions = new HashSet<Class<? extends Plugin>>();
        }
        for (final String pluginName : exclusions) {
            final Plugin plugin = Bukkit.getPluginManager().getPlugin(pluginName);
            if (plugin != null) {
                this.exclusions.add(plugin.getClass());
            }
        }
    }
    
    public Event() {
        this(false);
    }
    
    public Event(final boolean isAsync) {
        this.isAsync = isAsync;
    }
    
    public boolean callEvent() {
        Bukkit.getPluginManager().callEvent(this);
        return !(this instanceof Cancellable) || !((Cancellable)this).isCancelled();
    }
    
    @NotNull
    public String getEventName() {
        if (this.name == null) {
            this.name = this.getClass().getSimpleName();
        }
        return this.name;
    }
    
    @NotNull
    public abstract HandlerList getHandlers();
    
    public final boolean isAsynchronous() {
        return this.isAsync;
    }
    
    public enum Result
    {
        DENY, 
        DEFAULT, 
        ALLOW;
    }
}
