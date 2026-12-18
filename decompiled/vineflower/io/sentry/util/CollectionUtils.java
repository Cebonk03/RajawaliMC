package io.sentry.util;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus.Internal;

@Internal
public final class CollectionUtils {
   private CollectionUtils() {
   }

   public static int size(@NotNull Iterable<?> data) {
      if (data instanceof Collection) {
         return ((Collection)data).size();
      }

      int counter = 0;

      for (Object ignored : data) {
         counter++;
      }

      return counter;
   }

   @Nullable
   public static <K, V> Map<K, @NotNull V> newConcurrentHashMap(@Nullable Map<K, @NotNull V> map) {
      return map != null ? new ConcurrentHashMap<>(map) : null;
   }

   @Nullable
   public static <K, V> Map<K, @NotNull V> newHashMap(@Nullable Map<K, @NotNull V> map) {
      return map != null ? new HashMap<>(map) : null;
   }

   @Nullable
   public static <T> List<T> newArrayList(@Nullable List<T> list) {
      return list != null ? new ArrayList<>(list) : null;
   }

   @NotNull
   public static <K, V> Map<K, V> filterMapEntries(@NotNull Map<K, V> map, @NotNull CollectionUtils.Predicate<Entry<K, V>> predicate) {
      Map<K, V> filteredMap = new HashMap<>();

      for (Entry<K, V> entry : map.entrySet()) {
         if (predicate.test(entry)) {
            filteredMap.put(entry.getKey(), entry.getValue());
         }
      }

      return filteredMap;
   }

   public interface Predicate<T> {
      boolean test(T var1);
   }
}
