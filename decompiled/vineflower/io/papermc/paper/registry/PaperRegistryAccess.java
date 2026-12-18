package io.papermc.paper.registry;

import io.papermc.paper.registry.entry.RegistryEntry;
import io.papermc.paper.registry.entry.RegistryEntryMeta;
import io.papermc.paper.registry.legacy.DelayedRegistry;
import io.papermc.paper.registry.legacy.DelayedRegistryEntry;
import io.papermc.paper.registry.legacy.LegacyRegistryIdentifiers;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import net.minecraft.resources.ResourceKey;
import org.bukkit.Keyed;
import org.bukkit.Registry;
import org.bukkit.craftbukkit.CraftRegistry;
import org.jetbrains.annotations.VisibleForTesting;
import org.jspecify.annotations.Nullable;

public class PaperRegistryAccess implements RegistryAccess {
   private final Map<RegistryKey<?>, RegistryHolder<?>> registries = new ConcurrentHashMap<>();

   public static PaperRegistryAccess instance() {
      return (PaperRegistryAccess)RegistryAccessHolder.INSTANCE.orElseThrow(() -> new IllegalStateException("No RegistryAccess implementation found"));
   }

   @VisibleForTesting
   public Set<RegistryKey<?>> getLoadedServerBackedRegistries() {
      return this.registries.keySet().stream().filter(registryHolder -> {
         RegistryEntry<?, ?> entry = PaperRegistries.getEntry((RegistryKey<?>)registryHolder);
         return entry != null && !(entry.meta() instanceof RegistryEntryMeta.ApiOnly);
      }).collect(Collectors.toUnmodifiableSet());
   }

   @Deprecated(forRemoval = true)
   @Override
   public <T extends Keyed> @Nullable Registry<T> getRegistry(Class<T> type) {
      RegistryKey<T> registryKey = byType(type);
      if (registryKey == null) {
         return null;
      } else {
         RegistryEntry<?, T> entry = PaperRegistries.getEntry(registryKey);
         RegistryHolder<T> registry = (RegistryHolder<T>)this.registries.get(registryKey);
         if (registry != null) {
            return registry.get();
         } else if (entry instanceof DelayedRegistryEntry) {
            RegistryHolder<T> delayedHolder = new RegistryHolder.Delayed<>();
            this.registries.put(registryKey, delayedHolder);
            return delayedHolder.get();
         } else {
            return null;
         }
      }
   }

   @Override
   public <T extends Keyed> Registry<T> getRegistry(RegistryKey<T> key) {
      if (PaperRegistries.getEntry(key) == null) {
         throw new NoSuchElementException(key + " is not a valid registry key");
      } else {
         RegistryHolder<T> registryHolder = (RegistryHolder<T>)this.registries.get(key);
         if (registryHolder == null) {
            throw new IllegalArgumentException(key + " points to a registry that is not available yet");
         } else {
            return possiblyUnwrap(registryHolder.get());
         }
      }
   }

   public <M, T extends Keyed, B extends PaperRegistryBuilder<M, T>> WritableCraftRegistry<M, T, B> getWritableRegistry(RegistryKey<T> key) {
      Registry<T> registry = this.getRegistry(key);
      if (registry instanceof WritableCraftRegistry) {
         return (WritableCraftRegistry<M, T, B>)registry;
      } else {
         throw new IllegalArgumentException(key + " does not point to a writable registry");
      }
   }

   private static <T extends Keyed> Registry<T> possiblyUnwrap(Registry<T> registry) {
      return registry instanceof DelayedRegistry<T, ?> delayedRegistry ? delayedRegistry.delegate() : registry;
   }

   public <M> void registerReloadableRegistry(net.minecraft.core.Registry<M> registry) {
      this.registerRegistry(registry, true);
   }

   public <M> void registerRegistry(net.minecraft.core.Registry<M> registry) {
      this.registerRegistry(registry, false);
   }

   public <M> void lockReferenceHolders(ResourceKey<? extends net.minecraft.core.Registry<M>> resourceKey) {
      RegistryEntry<M, Keyed> entry = PaperRegistries.getEntry(resourceKey);
      if (entry != null && entry.meta() instanceof RegistryEntryMeta.ServerSide<M, Keyed> serverSide && serverSide.registryTypeMapper().constructorUsesHolder()
         )
       {
         CraftRegistry<?, M> registry = (CraftRegistry<?, M>)this.<Keyed>getRegistry(entry.apiKey());
         registry.lockReferenceHolders();
      }
   }

   private <M, B extends Keyed, R extends Registry<B>> void registerRegistry(net.minecraft.core.Registry<M> registry, boolean replace) {
      RegistryEntry<M, B> entry = PaperRegistries.getEntry(registry.key());
      if (entry != null) {
         RegistryHolder<B> registryHolder = (RegistryHolder<B>)this.registries.get(entry.apiKey());
         if (registryHolder != null && !replace) {
            if (!(registryHolder instanceof RegistryHolder.Delayed) || !(entry instanceof DelayedRegistryEntry<M, B> delayedEntry)) {
               throw new IllegalArgumentException(registry.key() + " has already been created");
            }

            ((RegistryHolder.Delayed)registryHolder).loadFrom(delayedEntry, registry);
         } else {
            this.registries.put(entry.apiKey(), entry.createRegistryHolder(registry));
         }
      }
   }

   @Deprecated
   @VisibleForTesting
   public static <T extends Keyed> @Nullable RegistryKey<T> byType(Class<T> type) {
      return (RegistryKey<T>)LegacyRegistryIdentifiers.CLASS_TO_KEY_MAP.get(type);
   }
}
