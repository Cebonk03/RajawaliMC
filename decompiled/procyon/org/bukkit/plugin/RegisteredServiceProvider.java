// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.plugin;

import org.jetbrains.annotations.NotNull;

public class RegisteredServiceProvider<T> implements Comparable<RegisteredServiceProvider<?>>
{
    private Class<T> service;
    private Plugin plugin;
    private T provider;
    private ServicePriority priority;
    
    public RegisteredServiceProvider(@NotNull final Class<T> service, @NotNull final T provider, @NotNull final ServicePriority priority, @NotNull final Plugin plugin) {
        this.service = service;
        this.plugin = plugin;
        this.provider = provider;
        this.priority = priority;
    }
    
    @NotNull
    public Class<T> getService() {
        return this.service;
    }
    
    @NotNull
    public Plugin getPlugin() {
        return this.plugin;
    }
    
    @NotNull
    public T getProvider() {
        return this.provider;
    }
    
    @NotNull
    public ServicePriority getPriority() {
        return this.priority;
    }
    
    @Override
    public int compareTo(@NotNull final RegisteredServiceProvider<?> other) {
        if (this.priority.ordinal() == other.getPriority().ordinal()) {
            return 0;
        }
        return (this.priority.ordinal() < other.getPriority().ordinal()) ? 1 : -1;
    }
}
