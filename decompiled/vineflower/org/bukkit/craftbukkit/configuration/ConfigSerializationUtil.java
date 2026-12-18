package org.bukkit.craftbukkit.configuration;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import org.bukkit.craftbukkit.CraftRegistry;

public final class ConfigSerializationUtil {
   public static String getString(Map<?, ?> map, String key, boolean nullable) {
      return getObject(String.class, map, key, nullable);
   }

   public static UUID getUuid(Map<?, ?> map, String key, boolean nullable) {
      String uuidString = getString(map, key, nullable);
      return uuidString == null ? null : UUID.fromString(uuidString);
   }

   public static <T> T getObject(Class<T> clazz, Map<?, ?> map, String key, boolean nullable) {
      Object object = map.get(key);
      if (clazz.isInstance(object)) {
         return clazz.cast(object);
      }

      if (object == null) {
         if (!nullable) {
            throw new NoSuchElementException(map + " does not contain " + key);
         } else {
            return null;
         }
      } else {
         throw new IllegalArgumentException(key + "(" + object + ") is not a valid " + clazz);
      }
   }

   public static void setHolderSet(Map<String, Object> result, String key, HolderSet<?> holders) {
      holders.unwrap()
         .ifLeft(tag -> result.put(key, "#" + tag.location().toString()))
         .ifRight(list -> result.put(key, list.stream().map(entry -> entry.unwrapKey().orElseThrow().identifier().toString()).toList()));
   }

   public static <T> HolderSet<T> getHolderSet(Object from, ResourceKey<Registry<T>> registryKey) {
      Registry<T> registry = CraftRegistry.getMinecraftRegistry(registryKey);
      if (from instanceof String parseString && parseString.startsWith("#")) {
         String var9 = parseString.substring(1);
         Identifier key = Identifier.tryParse(var9);
         if (key != null) {
            Optional<HolderSet.Named<T>> tag = registry.get(TagKey.create(registryKey, key));
            if (tag.isPresent()) {
               return tag.get();
            }
         }

         return HolderSet.empty();
      } else if (from instanceof List<?> parseList) {
         List<Holder.Reference<T>> holderList = new ArrayList<>(parseList.size());

         for (Object entry : parseList) {
            Identifier key = Identifier.tryParse(entry.toString());
            if (key != null) {
               registry.get(key).ifPresent(holderList::add);
            }
         }

         return HolderSet.direct(holderList);
      } else {
         throw new IllegalArgumentException("(" + from + ") is not a valid String or List");
      }
   }

   private ConfigSerializationUtil() {
   }
}
