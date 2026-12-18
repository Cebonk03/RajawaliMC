package org.bukkit.craftbukkit;

import com.google.common.base.Preconditions;
import io.papermc.paper.adventure.PaperAdventure;
import io.papermc.paper.registry.PaperRegistries;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.entry.RegistryEntryMeta;
import io.papermc.paper.registry.entry.RegistryTypeMapper;
import io.papermc.paper.registry.set.NamedRegistryKeySetImpl;
import io.papermc.paper.registry.tag.Tag;
import io.papermc.paper.registry.tag.TagKey;
import io.papermc.paper.util.Holderable;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderOwner;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;
import org.bukkit.Keyed;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.craftbukkit.legacy.FieldRename;
import org.bukkit.craftbukkit.util.ApiVersion;
import org.bukkit.craftbukkit.util.CraftNamespacedKey;
import org.bukkit.craftbukkit.util.Handleable;
import org.bukkit.entity.EntityType;
import org.jetbrains.annotations.NotNull;

public class CraftRegistry<B extends Keyed, M> implements org.bukkit.Registry<B> {
   private static RegistryAccess registry;
   private final Class<?> bukkitClass;
   private final Map<NamespacedKey, B> cache = new HashMap<>();
   private final Registry<M> minecraftRegistry;
   private final RegistryTypeMapper<M, B> minecraftToBukkit;
   private final BiFunction<NamespacedKey, ApiVersion, NamespacedKey> serializationUpdater;
   private final CraftRegistry<B, M>.InvalidHolderOwner invalidHolderOwner = new CraftRegistry.InvalidHolderOwner();
   private boolean lockReferenceHolders;

   public static void setMinecraftRegistry(RegistryAccess registry) {
      Preconditions.checkState(CraftRegistry.registry == null, "Registry already set");
      CraftRegistry.registry = registry;
   }

   public static RegistryAccess getMinecraftRegistry() {
      return registry;
   }

   public static <E> Registry<E> getMinecraftRegistry(ResourceKey<? extends Registry<E>> key) {
      return getMinecraftRegistry().lookupOrThrow(key);
   }

   public static <B extends Keyed, M> B minecraftToBukkit(M minecraft, ResourceKey<? extends Registry<M>> registryKey) {
      Preconditions.checkArgument(minecraft != null);
      Registry<M> registry = getMinecraftRegistry(registryKey);
      org.bukkit.Registry<B> bukkitRegistry = io.papermc.paper.registry.RegistryAccess.registryAccess()
         .getRegistry(PaperRegistries.registryFromNms(registryKey));
      Optional<ResourceKey<M>> resourceKey = registry.getResourceKey(minecraft);
      if (resourceKey.isEmpty() && bukkitRegistry instanceof CraftRegistry<?, ?> craftRegistry && craftRegistry.supportsDirectHolders()) {
         return (B)((CraftRegistry)bukkitRegistry).createBukkit(Holder.direct(minecraft));
      } else {
         if (resourceKey.isEmpty()) {
            throw new IllegalStateException(String.format("Cannot convert '%s' to bukkit representation, since it is not registered.", minecraft));
         }

         B bukkit = bukkitRegistry.get(CraftNamespacedKey.fromMinecraft(resourceKey.get().identifier()));
         Preconditions.checkArgument(bukkit != null);
         return bukkit;
      }
   }

   public static <B extends Keyed, M> B minecraftHolderToBukkit(Holder<M> minecraft, ResourceKey<? extends Registry<M>> registryKey) {
      Preconditions.checkArgument(minecraft != null);
      org.bukkit.Registry<B> bukkitRegistry = io.papermc.paper.registry.RegistryAccess.registryAccess()
         .getRegistry(PaperRegistries.registryFromNms(registryKey));

      B bukkit = (B)(switch (minecraft) {
         case Holder.Direct<M> direct -> {
            if (!(bukkitRegistry instanceof CraftRegistry<?, ?> craftRegistry) || !craftRegistry.supportsDirectHolders()) {
               throw new IllegalArgumentException("Cannot convert direct holder to bukkit representation");
            }

            yield ((CraftRegistry)bukkitRegistry).createBukkit(direct);
         }
         case Holder.Reference<M> reference -> (Keyed)bukkitRegistry.get(CraftNamespacedKey.fromResourceKey(reference.key()));
         default -> throw new IllegalArgumentException("Unknown holder: " + minecraft);
      });
      Preconditions.checkArgument(bukkit != null);
      return bukkit;
   }

   public static <B extends Keyed, M> M bukkitToMinecraft(B bukkit) {
      Preconditions.checkArgument(bukkit != null);
      return (M)((Handleable)bukkit).getHandle();
   }

   public static <B extends Keyed, M> Holder<M> bukkitToMinecraftHolder(B bukkit) {
      Preconditions.checkArgument(bukkit != null);
      return ((Holderable)bukkit).getHolder();
   }

   public static <T extends Keyed, M> Optional<T> unwrapAndConvertHolder(RegistryKey<T> registryKey, Holder<M> value) {
      org.bukkit.Registry<T> registry = io.papermc.paper.registry.RegistryAccess.registryAccess().getRegistry(registryKey);
      return registry instanceof CraftRegistry<?, ?> craftRegistry && craftRegistry.supportsDirectHolders() && value.kind() == Holder.Kind.DIRECT
         ? Optional.of((T)((CraftRegistry)registry).createBukkit(value))
         : value.unwrapKey().map(key -> registry.get(CraftNamespacedKey.fromMinecraft(key.identifier())));
   }

   public static <B extends Keyed> B get(RegistryKey<B> bukkitKey, NamespacedKey namespacedKey, ApiVersion apiVersion) {
      org.bukkit.Registry<B> bukkit = io.papermc.paper.registry.RegistryAccess.registryAccess().getRegistry(bukkitKey);
      if (bukkit instanceof CraftRegistry<B, ?> craft) {
         return craft.get(craft.serializationUpdater.apply(namespacedKey, apiVersion));
      } else {
         if (bukkit instanceof org.bukkit.Registry.SimpleRegistry<?> simple) {
            Class<?> bClass = simple.getType();
            if (bClass == EntityType.class) {
               return bukkit.get(FieldRename.ENTITY_TYPE_RENAME.apply(namespacedKey, apiVersion));
            }

            if (bClass == Particle.class) {
               return bukkit.get(FieldRename.PARTICLE_TYPE_RENAME.apply(namespacedKey, apiVersion));
            }
         }

         return bukkit.get(namespacedKey);
      }
   }

   public CraftRegistry(
      Class<?> bukkitClass,
      Registry<M> minecraftRegistry,
      BiFunction<? super NamespacedKey, M, B> minecraftToBukkit,
      BiFunction<NamespacedKey, ApiVersion, NamespacedKey> serializationUpdater
   ) {
      this(bukkitClass, minecraftRegistry, new RegistryTypeMapper<>(minecraftToBukkit), serializationUpdater);
   }

   public CraftRegistry(RegistryEntryMeta.ServerSide<M, B> meta, Registry<M> minecraftRegistry) {
      this(meta.classToPreload(), minecraftRegistry, meta.registryTypeMapper(), meta.serializationUpdater());
   }

   public CraftRegistry(
      Class<?> bukkitClass,
      Registry<M> minecraftRegistry,
      RegistryTypeMapper<M, B> minecraftToBukkit,
      BiFunction<NamespacedKey, ApiVersion, NamespacedKey> serializationUpdater
   ) {
      this.bukkitClass = bukkitClass;
      this.minecraftRegistry = minecraftRegistry;
      this.minecraftToBukkit = minecraftToBukkit;
      this.serializationUpdater = serializationUpdater;
      this.lockReferenceHolders = !this.minecraftToBukkit.constructorUsesHolder();
   }

   public void lockReferenceHolders() {
      Preconditions.checkState(this.cache.isEmpty(), "Registry %s is already loaded", this.minecraftRegistry.key());

      try {
         Class.forName(this.bukkitClass.getName());
      } catch (ClassNotFoundException e) {
         throw new IllegalStateException("Failed to load class " + this.bukkitClass.getSimpleName(), e);
      }

      if (this.minecraftToBukkit.constructorUsesHolder()) {
         Preconditions.checkState(!this.lockReferenceHolders, "Reference holders are already locked");
         this.lockReferenceHolders = true;
      }
   }

   @Override
   public B get(NamespacedKey namespacedKey) {
      B cached = this.cache.get(namespacedKey);
      if (cached != null) {
         return cached;
      }

      Optional<Holder.Reference<M>> holderOptional = this.minecraftRegistry.get(CraftNamespacedKey.toResourceKey(this.minecraftRegistry.key(), namespacedKey));
      Holder.Reference<M> holder;
      if (holderOptional.isPresent()) {
         holder = holderOptional.get();
      } else {
         if (this.lockReferenceHolders || !this.minecraftToBukkit.constructorUsesHolder()) {
            return null;
         }

         holder = Holder.Reference.createStandAlone(this.invalidHolderOwner, CraftNamespacedKey.toResourceKey(this.minecraftRegistry.key(), namespacedKey));
      }

      B bukkit = this.createBukkit(holder);
      this.cache.put(namespacedKey, bukkit);
      return bukkit;
   }

   @NotNull
   @Override
   public Stream<B> stream() {
      return this.minecraftRegistry.keySet().stream().map(minecraftKey -> this.get(CraftNamespacedKey.fromMinecraft(minecraftKey)));
   }

   @NotNull
   @Override
   public Stream<NamespacedKey> keyStream() {
      return this.minecraftRegistry.keySet().stream().map(CraftNamespacedKey::fromMinecraft);
   }

   @Override
   public int size() {
      return this.minecraftRegistry.size();
   }

   @Override
   public Iterator<B> iterator() {
      return this.stream().iterator();
   }

   public B createBukkit(Holder<M> minecraft) {
      return this.minecraftToBukkit.createBukkit(minecraft);
   }

   public boolean supportsDirectHolders() {
      return this.minecraftToBukkit.supportsDirectHolders();
   }

   @Override
   public NamespacedKey getKey(B value) {
      return value instanceof Holderable<?> holderable ? holderable.getKeyOrNull() : value.getKey();
   }

   @Override
   public boolean hasTag(TagKey<B> key) {
      return this.minecraftRegistry.get(net.minecraft.tags.TagKey.create(this.minecraftRegistry.key(), PaperAdventure.asVanilla(key.key()))).isPresent();
   }

   @Override
   public Tag<B> getTag(TagKey<B> key) {
      HolderSet.Named<M> namedHolderSet = this.minecraftRegistry.get(PaperRegistries.toNms(key)).orElseThrow();
      return new NamedRegistryKeySetImpl<>(key, namedHolderSet);
   }

   @Override
   public Collection<Tag<B>> getTags() {
      return this.minecraftRegistry.getTags().map(NamedRegistryKeySetImpl::new).toList();
   }

   final class InvalidHolderOwner implements HolderOwner<M> {
   }
}
