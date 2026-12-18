package io.papermc.paper.util;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import net.kyori.adventure.key.Key;
import net.minecraft.core.Holder;
import net.minecraft.resources.RegistryOps;
import org.bukkit.Keyed;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.craftbukkit.CraftRegistry;
import org.bukkit.craftbukkit.util.CraftNamespacedKey;
import org.bukkit.craftbukkit.util.Handleable;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public interface Holderable<M> extends Handleable<M> {
   Holder<M> getHolder();

   @Override
   default M getHandle() {
      return this.getHolder().value();
   }

   static <T extends Keyed, M> @Nullable T fromBukkitSerializationObject(Object deserialized, Codec<M> directCodec, RegistryKey<T> registryKey) {
      Registry<T> registry = RegistryAccess.registryAccess().getRegistry(registryKey);

      return (T)(switch (deserialized) {
         case String string -> !Key.parseable(string) ? null : (Keyed)registry.get(Key.key(string));
         case JsonObjectWrapper(JsonObject element) -> {
            if (!(registry instanceof CraftRegistry<?, ?> craftRegistry) || !craftRegistry.supportsDirectHolders()) {
               throw new IllegalArgumentException("Cannot deserialize direct holders for " + registry);
            }

            RegistryOps<JsonElement> ops = CraftRegistry.getMinecraftRegistry().createSerializationContext(JsonOps.INSTANCE);
            M holder = directCodec.decode(ops, element).getOrThrow().getFirst();
            yield ((CraftRegistry)registry).createBukkit(Holder.direct(holder));
         }
         default -> throw new IllegalArgumentException("Cannot deserialize " + deserialized);
      });
   }

   default Object toBukkitSerializationObject(Codec<? super M> directCodec) {
      return switch (this.getHolder()) {
         case Holder.Direct<M> direct -> {
            RegistryOps<JsonElement> ops = CraftRegistry.getMinecraftRegistry().createSerializationContext(JsonOps.INSTANCE);
            yield new JsonObjectWrapper(directCodec.encodeStart(ops, direct.value()).getOrThrow().getAsJsonObject());
         }
         case Holder.Reference<M> reference -> reference.key().identifier().toString();
         default -> throw new IllegalArgumentException("Cannot serialize " + this.getHolder());
      };
   }

   default int implHashCode() {
      return this.getHolder().hashCode();
   }

   default boolean implEquals(@Nullable Object o) {
      if (o != null && this.getClass() == o.getClass()) {
         Holderable<?> that = (Holderable<?>)o;
         return this.getHolder().equals(that.getHolder());
      } else {
         return false;
      }
   }

   default String implToString() {
      return "%s{holder=%s}".formatted(this.getClass().getSimpleName(), this.getHolder().toString());
   }

   default @Nullable NamespacedKey getKeyOrNull() {
      return this.getHolder().unwrapKey().map(CraftNamespacedKey::fromResourceKey).orElse(null);
   }

   default NamespacedKey getKey() {
      return CraftNamespacedKey.fromResourceKey(
         this.getHolder().unwrapKey().orElseThrow(() -> new IllegalStateException("Cannot get key for this registry item, because it is not registered."))
      );
   }
}
