package io.papermc.paper.util.sanitizer;

import com.google.common.collect.ImmutableMap;
import io.papermc.paper.configuration.GlobalConfiguration;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.UnaryOperator;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.LodestoneTracker;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import org.jspecify.annotations.NullMarked;

@NullMarked
public final class ItemComponentSanitizer {
   static final Map<DataComponentType<?>, UnaryOperator<?>> SANITIZATION_OVERRIDES = Util.make(ImmutableMap.builder(), map -> {
      put(map, DataComponents.LODESTONE_TRACKER, empty(new LodestoneTracker(Optional.empty(), false)));
      put(map, DataComponents.POTION_CONTENTS, ItemComponentSanitizer::sanitizePotionContents);
      if (MinecraftServer.getServer().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).size() > 0) {
         put(map, DataComponents.ENCHANTMENTS, empty(dummyEnchantments()));
         put(map, DataComponents.STORED_ENCHANTMENTS, empty(dummyEnchantments()));
      }
   }).build();

   private static <T> void put(ImmutableMap.Builder map, DataComponentType<T> type, UnaryOperator<T> object) {
      map.put(type, object);
   }

   private static <T> UnaryOperator<T> empty(T object) {
      return unused -> object;
   }

   private static PotionContents sanitizePotionContents(PotionContents potionContents) {
      return potionContents.customColor().isPresent()
         ? new PotionContents(Optional.empty(), potionContents.customColor(), List.of(), Optional.empty())
         : potionContents;
   }

   private static ItemEnchantments dummyEnchantments() {
      ItemEnchantments.Mutable obj = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
      obj.set(MinecraftServer.getServer().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getRandom(RandomSource.create()).orElseThrow(), 1);
      return obj.toImmutable();
   }

   public static int sanitizeCount(ItemObfuscationSession obfuscationSession, ItemStack itemStack, int count) {
      if (obfuscationSession.obfuscationLevel() != ItemObfuscationSession.ObfuscationLevel.ALL) {
         return count;
      } else {
         return GlobalConfiguration.get().anticheat.obfuscation.items.binding.getAssetObfuscation(itemStack).sanitizeCount() ? 1 : count;
      }
   }

   public static boolean shouldDrop(ItemObfuscationSession obfuscationSession, DataComponentType<?> key) {
      if (obfuscationSession.obfuscationLevel() != ItemObfuscationSession.ObfuscationLevel.ALL) {
         return false;
      }

      ItemStack targetItemstack = obfuscationSession.context().itemStack();
      return GlobalConfiguration.get().anticheat.obfuscation.items.binding.getAssetObfuscation(targetItemstack).patchStrategy().get(key)
         == ItemObfuscationBinding.BoundObfuscationConfiguration.MutationType.Drop.INSTANCE;
   }

   public static Optional<?> override(ItemObfuscationSession obfuscationSession, DataComponentType<?> key, Optional<?> value) {
      if (obfuscationSession.obfuscationLevel() != ItemObfuscationSession.ObfuscationLevel.ALL) {
         return value;
      }

      if (value.isEmpty()) {
         return value;
      }

      ItemStack targetItemstack = obfuscationSession.context().itemStack();

      return switch ((ItemObfuscationBinding.BoundObfuscationConfiguration.MutationType)GlobalConfiguration.get()
         .anticheat
         .obfuscation
         .items
         .binding
         .getAssetObfuscation(targetItemstack)
         .patchStrategy()
         .get(key)) {
         case null -> value;
         case ItemObfuscationBinding.BoundObfuscationConfiguration.MutationType.Drop ignored -> Optional.empty();
         case ItemObfuscationBinding.BoundObfuscationConfiguration.MutationType.Sanitize sanitize -> Optional.of(sanitize.sanitizer().apply(value.get()));
         default -> throw new MatchException(null, null);
      };
   }
}
