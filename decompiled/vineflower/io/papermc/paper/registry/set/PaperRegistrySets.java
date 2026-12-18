package io.papermc.paper.registry.set;

import io.papermc.paper.registry.PaperRegistries;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.util.Holderable;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import org.bukkit.Keyed;
import org.bukkit.craftbukkit.CraftRegistry;

public final class PaperRegistrySets {
   public static <A extends Keyed, M> HolderSet<M> convertToNms(
      ResourceKey<? extends Registry<M>> resourceKey, RegistryOps.RegistryInfoLookup lookup, RegistryKeySet<A> registryKeySet
   ) {
      if (registryKeySet instanceof NamedRegistryKeySetImpl) {
         return ((NamedRegistryKeySetImpl)registryKeySet).namedSet();
      }

      RegistryOps.RegistryInfo<M> registryInfo = lookup.lookup(resourceKey).orElseThrow();
      return HolderSet.direct(key -> registryInfo.getter().getOrThrow(PaperRegistries.toNms(key)), registryKeySet.values());
   }

   public static <A extends Keyed, M> HolderSet<M> convertToNmsWithDirects(
      ResourceKey<? extends Registry<M>> resourceKey, RegistryOps.RegistryInfoLookup lookup, RegistrySet<A> registrySet
   ) {
      if (registrySet instanceof NamedRegistryKeySetImpl) {
         return ((NamedRegistryKeySetImpl)registrySet).namedSet();
      }

      if (registrySet.isEmpty()) {
         return HolderSet.empty();
      }

      if (registrySet instanceof RegistryValueSet<A> valueSet) {
         List<Holder<M>> directs = new ArrayList<>(valueSet.values().size());

         for (A value : valueSet) {
            if (!(value instanceof Holderable<?> holderable)) {
               throw new UnsupportedOperationException("Cannot convert a registry set containing non-holderable values");
            }

            directs.add((Holder<M>)holderable.getHolder());
         }

         return HolderSet.direct(directs);
      } else if (registrySet instanceof RegistryKeySet<A> keySet) {
         RegistryOps.RegistryInfo<M> registryInfo = lookup.lookup(resourceKey).orElseThrow();
         return HolderSet.direct(key -> registryInfo.getter().getOrThrow(PaperRegistries.toNms(key)), keySet.values());
      } else {
         throw new UnsupportedOperationException("Cannot convert a registry set of type " + registrySet.getClass().getName());
      }
   }

   public static <A extends Keyed, M> RegistryKeySet<A> convertToApi(RegistryKey<A> registryKey, HolderSet<M> holders) {
      if (holders instanceof HolderSet.Named<M> named) {
         return new NamedRegistryKeySetImpl<>(PaperRegistries.fromNms(named.key()), named);
      } else {
         List<TypedKey<A>> keys = new ArrayList<>();

         for (Holder<M> holder : holders) {
            if (!(holder instanceof Holder.Reference<M> reference)) {
               throw new UnsupportedOperationException("Cannot convert a holder set containing direct holders");
            }

            keys.add(PaperRegistries.fromNms(reference.key()));
         }

         return RegistrySet.keySet(registryKey, keys);
      }
   }

   public static <A extends Keyed, M> RegistrySet<A> convertToApiWithDirects(RegistryKey<A> registryKey, HolderSet<M> holders) {
      if (holders instanceof HolderSet.Named<M> named) {
         return new NamedRegistryKeySetImpl<>(PaperRegistries.fromNms(named.key()), named);
      } else {
         if (holders.size() == 0) {
            return RegistrySet.keySet(registryKey);
         }

         if (holders.get(0) instanceof Holder.Direct) {
            List<A> directs = new ArrayList<>(holders.size());
            ResourceKey<? extends Registry<M>> nmsRegistryKey = PaperRegistries.registryToNms(registryKey);

            for (Holder<M> holder : holders) {
               directs.add(CraftRegistry.minecraftHolderToBukkit(holder, nmsRegistryKey));
            }

            return RegistrySet.valueSet(registryKey, directs);
         } else {
            List<TypedKey<A>> keys = new ArrayList<>(holders.size());

            for (Holder<M> holder : holders) {
               keys.add(PaperRegistries.fromNms(((Holder.Reference)holder).key()));
            }

            return RegistrySet.keySet(registryKey, keys);
         }
      }
   }

   private PaperRegistrySets() {
   }
}
