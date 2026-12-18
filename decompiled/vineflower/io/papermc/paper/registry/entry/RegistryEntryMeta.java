package io.papermc.paper.registry.entry;

import com.google.common.base.Preconditions;
import io.papermc.paper.registry.PaperRegistryBuilder;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.registry.WritableCraftRegistry;
import io.papermc.paper.registry.data.util.Conversions;
import io.papermc.paper.registry.event.RegistryComposeEventImpl;
import io.papermc.paper.registry.event.RegistryEntryAddEventImpl;
import java.util.function.BiFunction;
import java.util.function.Supplier;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import org.bukkit.Keyed;
import org.bukkit.NamespacedKey;
import org.bukkit.craftbukkit.CraftRegistry;
import org.bukkit.craftbukkit.util.ApiVersion;

public sealed interface RegistryEntryMeta<M, A extends Keyed> permits RegistryEntryMeta.ApiOnly, RegistryEntryMeta.ServerSide {
   ResourceKey<? extends Registry<M>> mcKey();

   RegistryKey<A> apiKey();

   org.bukkit.Registry<A> createApiRegistry(Registry<M> var1);

   default RegistryEntryMeta.RegistryModificationApiSupport modificationApiSupport() {
      return RegistryEntryMeta.RegistryModificationApiSupport.NONE;
   }

   record ApiOnly<M, A extends Keyed>(ResourceKey<? extends Registry<M>> mcKey, RegistryKey<A> apiKey, Supplier<org.bukkit.Registry<A>> registrySupplier)
      implements RegistryEntryMeta<M, A> {
      @Override
      public org.bukkit.Registry<A> createApiRegistry(Registry<M> nmsRegistry) {
         return this.registrySupplier.get();
      }
   }

   record Buildable<M, A extends Keyed, B extends PaperRegistryBuilder<M, A>>(
      ResourceKey<? extends Registry<M>> mcKey,
      RegistryKey<A> apiKey,
      Class<?> classToPreload,
      RegistryTypeMapper<M, A> registryTypeMapper,
      BiFunction<NamespacedKey, ApiVersion, NamespacedKey> serializationUpdater,
      PaperRegistryBuilder.Filler<M, A, B> builderFiller,
      RegistryEntryMeta.RegistryModificationApiSupport modificationApiSupport
   ) implements RegistryEntryMeta.ServerSide<M, A> {
      public RegistryEntryAddEventImpl<A, B> createEntryAddEvent(TypedKey<A> key, B initialBuilder, Conversions conversions) {
         return new RegistryEntryAddEventImpl<>(key, initialBuilder, this.apiKey(), conversions);
      }

      public RegistryComposeEventImpl<A, B> createPostLoadEvent(WritableCraftRegistry<M, A, B> writableRegistry, Conversions conversions) {
         return new RegistryComposeEventImpl<>(this.apiKey(), writableRegistry.createApiWritableRegistry(conversions), conversions);
      }

      @Override
      public org.bukkit.Registry<A> createApiRegistry(Registry<M> nmsRegistry) {
         return this.modificationApiSupport.canAdd()
            ? new WritableCraftRegistry<>((MappedRegistry<M>)nmsRegistry, this)
            : RegistryEntryMeta.ServerSide.super.createApiRegistry(nmsRegistry);
      }
   }

   record Craft<M, A extends Keyed>(
      ResourceKey<? extends Registry<M>> mcKey,
      RegistryKey<A> apiKey,
      Class<?> classToPreload,
      RegistryTypeMapper<M, A> registryTypeMapper,
      BiFunction<NamespacedKey, ApiVersion, NamespacedKey> serializationUpdater
   ) implements RegistryEntryMeta.ServerSide<M, A> {
      public Craft {
         Preconditions.checkArgument(
            !classToPreload.getPackageName().startsWith("net.minecraft"),
            "%s should not be in the net.minecraft package as the class-to-preload",
            classToPreload
         );
      }
   }

   enum RegistryModificationApiSupport {
      NONE,
      ADDABLE,
      MODIFIABLE,
      WRITABLE;

      public boolean canAdd() {
         return this != MODIFIABLE && this != NONE;
      }

      public boolean canModify() {
         return this != ADDABLE && this != NONE;
      }
   }

   sealed interface ServerSide<M, A extends Keyed> extends RegistryEntryMeta<M, A> permits RegistryEntryMeta.Craft, RegistryEntryMeta.Buildable {
      Class<?> classToPreload();

      RegistryTypeMapper<M, A> registryTypeMapper();

      BiFunction<NamespacedKey, ApiVersion, NamespacedKey> serializationUpdater();

      @Override
      default org.bukkit.Registry<A> createApiRegistry(Registry<M> nmsRegistry) {
         return new CraftRegistry<>(this, nmsRegistry);
      }
   }
}
