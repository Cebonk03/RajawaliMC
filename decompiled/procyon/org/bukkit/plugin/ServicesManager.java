// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.plugin;

import java.util.Collection;
import java.util.List;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;

public interface ServicesManager
{
     <T> void register(@NotNull final Class<T> p0, @NotNull final T p1, @NotNull final Plugin p2, @NotNull final ServicePriority p3);
    
    void unregisterAll(@NotNull final Plugin p0);
    
    void unregister(@NotNull final Class<?> p0, @NotNull final Object p1);
    
    void unregister(@NotNull final Object p0);
    
    @Nullable
     <T> T load(@NotNull final Class<T> p0);
    
    @Nullable
     <T> RegisteredServiceProvider<T> getRegistration(@NotNull final Class<T> p0);
    
    @NotNull
    List<RegisteredServiceProvider<?>> getRegistrations(@NotNull final Plugin p0);
    
    @NotNull
     <T> Collection<RegisteredServiceProvider<T>> getRegistrations(@NotNull final Class<T> p0);
    
    @NotNull
    Collection<Class<?>> getKnownServices();
    
     <T> boolean isProvidedFor(@NotNull final Class<T> p0);
}
