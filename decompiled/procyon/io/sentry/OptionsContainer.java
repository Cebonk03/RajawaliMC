// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry;

import java.lang.reflect.InvocationTargetException;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public final class OptionsContainer<T>
{
    @NotNull
    private final Class<T> clazz;
    
    @NotNull
    public static <T> OptionsContainer<T> create(@NotNull final Class<T> clazz) {
        return new OptionsContainer<T>(clazz);
    }
    
    private OptionsContainer(@NotNull final Class<T> clazz) {
        this.clazz = clazz;
    }
    
    @NotNull
    public T createInstance() throws InstantiationException, IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        return this.clazz.getDeclaredConstructor((Class<?>[])new Class[0]).newInstance(new Object[0]);
    }
}
