// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.provider.util;

import java.lang.reflect.Constructor;
import com.destroystokyo.paper.util.SneakyThrow;
import java.lang.reflect.InaccessibleObjectException;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Internal
public final class ProviderUtil
{
    public static <T> T loadClass(final String clazz, final Class<T> classType, final ClassLoader loader) {
        return loadClass(clazz, classType, loader, null);
    }
    
    public static <T> T loadClass(final String clazz, final Class<T> classType, final ClassLoader loader, final Runnable onError) {
        try {
            T clazzInstance;
            try {
                final Class<?> jarClass = Class.forName(clazz, true, loader);
                Class<? extends T> pluginClass;
                try {
                    pluginClass = jarClass.asSubclass(classType);
                }
                catch (final ClassCastException ex) {
                    throw new ClassCastException("class '%s' does not extend '%s'".formatted(clazz, classType));
                }
                final Constructor<? extends T> constructor = pluginClass.getDeclaredConstructor((Class<?>[])new Class[0]);
                try {
                    constructor.setAccessible(true);
                }
                catch (final InaccessibleObjectException | SecurityException ex2) {
                    throw new RuntimeException("Inaccessible constructor");
                }
                clazzInstance = (T)constructor.newInstance(new Object[0]);
            }
            catch (final IllegalAccessException exception) {
                throw new RuntimeException("No public constructor");
            }
            catch (final InstantiationException exception2) {
                throw new RuntimeException("Abnormal class instantiation", exception2);
            }
            return clazzInstance;
        }
        catch (final Throwable e) {
            if (onError != null) {
                onError.run();
            }
            SneakyThrow.sneaky(e);
            throw new AssertionError();
        }
    }
}
