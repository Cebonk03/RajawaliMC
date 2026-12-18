package io.papermc.paper.plugin.provider.util;

import com.destroystokyo.paper.util.SneakyThrow;
import java.lang.reflect.Constructor;
import java.lang.reflect.InaccessibleObjectException;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
@Internal
public final class ProviderUtil {
   public static <T> T loadClass(String clazz, Class<T> classType, ClassLoader loader) {
      return loadClass(clazz, classType, loader, null);
   }

   public static <T> T loadClass(String clazz, Class<T> classType, ClassLoader loader, @Nullable Runnable onError) {
      try {
         T clazzInstance;
         try {
            Class<?> jarClass = Class.forName(clazz, true, loader);

            Class<? extends T> pluginClass;
            try {
               pluginClass = jarClass.asSubclass(classType);
            } catch (ClassCastException ex) {
               throw new ClassCastException("class '%s' does not extend '%s'".formatted(clazz, classType));
            }

            Constructor<? extends T> constructor = pluginClass.getDeclaredConstructor();

            try {
               constructor.setAccessible(true);
            } catch (InaccessibleObjectException | SecurityException ex) {
               throw new RuntimeException("Inaccessible constructor");
            }

            clazzInstance = (T)constructor.newInstance();
         } catch (IllegalAccessException exception) {
            throw new RuntimeException("No public constructor");
         } catch (InstantiationException exception) {
            throw new RuntimeException("Abnormal class instantiation", exception);
         }

         return clazzInstance;
      } catch (Throwable e) {
         if (onError != null) {
            onError.run();
         }

         SneakyThrow.sneaky(e);
         throw new AssertionError();
      }
   }
}
