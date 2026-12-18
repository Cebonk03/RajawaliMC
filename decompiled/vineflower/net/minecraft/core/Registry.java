package net.minecraft.core;

import com.mojang.datafixers.DataFixUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Keyable;
import com.mojang.serialization.Lifecycle;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.Map.Entry;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.tags.TagLoader;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;
import org.jspecify.annotations.Nullable;

public interface Registry<T> extends Keyable, HolderLookup.RegistryLookup<T>, IdMap<T> {
   @Override
   ResourceKey<? extends Registry<T>> key();

   default Codec<T> byNameCodec() {
      return this.referenceHolderWithLifecycle().flatComapMap(Holder.Reference::value, object -> this.safeCastToReference(this.wrapAsHolder((T)object)));
   }

   default Codec<Holder<T>> holderByNameCodec() {
      return this.referenceHolderWithLifecycle().flatComapMap(reference -> (Holder<T>)reference, this::safeCastToReference);
   }

   private Codec<Holder.Reference<T>> referenceHolderWithLifecycle() {
      Codec<Holder.Reference<T>> codec = Identifier.CODEC
         .comapFlatMap(
            identifier -> this.get(identifier)
               .map(DataResult::success)
               .orElseGet(() -> DataResult.error(() -> "Unknown registry key in " + this.key() + ": " + identifier)),
            reference -> reference.key().identifier()
         );
      return ExtraCodecs.overrideLifecycle(
         codec, reference -> this.registrationInfo(reference.key()).map(RegistrationInfo::lifecycle).orElse(Lifecycle.experimental())
      );
   }

   private DataResult<Holder.Reference<T>> safeCastToReference(Holder<T> value) {
      return value instanceof Holder.Reference<T> reference
         ? DataResult.success(reference)
         : DataResult.error(() -> "Unregistered holder in " + this.key() + ": " + value);
   }

   @Override
   default <U> Stream<U> keys(DynamicOps<U> ops) {
      return this.keySet().stream().map(identifier -> ops.createString(identifier.toString()));
   }

   @Nullable Identifier getKey(T var1);

   Optional<ResourceKey<T>> getResourceKey(T var1);

   @Override
   int getId(@Nullable T var1);

   @Nullable T getValue(@Nullable ResourceKey<T> var1);

   @Nullable T getValue(@Nullable Identifier var1);

   Optional<RegistrationInfo> registrationInfo(ResourceKey<T> var1);

   default Optional<T> getOptional(@Nullable Identifier key) {
      return Optional.ofNullable(this.getValue(key));
   }

   default Optional<T> getOptional(@Nullable ResourceKey<T> registryKey) {
      return Optional.ofNullable(this.getValue(registryKey));
   }

   Optional<Holder.Reference<T>> getAny();

   default T getValueOrThrow(ResourceKey<T> key) {
      T value = this.getValue(key);
      if (value == null) {
         throw new IllegalStateException("Missing key in " + this.key() + ": " + key);
      } else {
         return value;
      }
   }

   Set<Identifier> keySet();

   Set<Entry<ResourceKey<T>, T>> entrySet();

   Set<ResourceKey<T>> registryKeySet();

   Optional<Holder.Reference<T>> getRandom(RandomSource var1);

   default Stream<T> stream() {
      return StreamSupport.stream(this.spliterator(), false);
   }

   boolean containsKey(Identifier var1);

   boolean containsKey(ResourceKey<T> var1);

   static <T> T register(Registry<? super T> registry, String name, T value) {
      return register(registry, Identifier.parse(name), value);
   }

   static <V, T extends V> T register(Registry<V> registry, Identifier key, T value) {
      return register(registry, ResourceKey.create(registry.key(), key), value);
   }

   static <V, T extends V> T register(Registry<V> registry, ResourceKey<V> key, T value) {
      ((WritableRegistry)registry).register(key, (V)value, RegistrationInfo.BUILT_IN);
      return value;
   }

   static <R, T extends R> Holder.Reference<T> registerForHolder(Registry<R> registry, ResourceKey<R> key, T value) {
      return ((WritableRegistry)registry).register(key, (R)value, RegistrationInfo.BUILT_IN);
   }

   static <R, T extends R> Holder.Reference<T> registerForHolder(Registry<R> registry, Identifier key, T value) {
      return registerForHolder(registry, ResourceKey.create(registry.key(), key), value);
   }

   Registry<T> freeze();

   Holder.Reference<T> createIntrusiveHolder(T var1);

   Optional<Holder.Reference<T>> get(int var1);

   Optional<Holder.Reference<T>> get(Identifier var1);

   Holder<T> wrapAsHolder(T var1);

   default Iterable<Holder<T>> getTagOrEmpty(TagKey<T> key) {
      return DataFixUtils.orElse(this.get(key), List.<T>of());
   }

   Stream<HolderSet.Named<T>> getTags();

   default IdMap<Holder<T>> asHolderIdMap() {
      return new IdMap<Holder<T>>() {
         public int getId(Holder<T> value) {
            return Registry.this.getId(value.value());
         }

         public @Nullable Holder<T> byId(int id) {
            return (Holder<T>)Registry.this.get(id).orElse(null);
         }

         @Override
         public int size() {
            return Registry.this.size();
         }

         @Override
         public Iterator<Holder<T>> iterator() {
            return Registry.this.listElements().map(holder -> (Holder<T>)holder).iterator();
         }
      };
   }

   Registry.PendingTags<T> prepareTagReload(TagLoader.LoadResult<T> var1);

   interface PendingTags<T> {
      ResourceKey<? extends Registry<? extends T>> key();

      HolderLookup.RegistryLookup<T> lookup();

      void apply();

      int size();
   }
}
