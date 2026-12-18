package io.papermc.paper.util.sanitizer;

import io.papermc.paper.configuration.GlobalConfiguration;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.UnaryOperator;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.NullMarked;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;

@NullMarked
public final class ItemObfuscationBinding {
   public final ItemObfuscationSession.ObfuscationLevel level;
   private final ItemObfuscationBinding.BoundObfuscationConfiguration base;
   private final Map<Identifier, ItemObfuscationBinding.BoundObfuscationConfiguration> overrides;
   static final Set<DataComponentType<?>> BASE_OVERRIDERS = Set.of(
      DataComponents.MAX_STACK_SIZE,
      DataComponents.MAX_DAMAGE,
      DataComponents.DAMAGE,
      DataComponents.UNBREAKABLE,
      DataComponents.CUSTOM_NAME,
      DataComponents.ITEM_NAME,
      DataComponents.LORE,
      DataComponents.RARITY,
      DataComponents.ENCHANTMENTS,
      DataComponents.CAN_PLACE_ON,
      DataComponents.CAN_BREAK,
      DataComponents.ATTRIBUTE_MODIFIERS,
      DataComponents.TOOLTIP_DISPLAY,
      DataComponents.REPAIR_COST,
      DataComponents.USE_REMAINDER,
      DataComponents.FOOD,
      DataComponents.DAMAGE_RESISTANT,
      DataComponents.TOOL,
      DataComponents.ENCHANTABLE,
      DataComponents.REPAIRABLE,
      DataComponents.GLIDER,
      DataComponents.TOOLTIP_STYLE,
      DataComponents.DEATH_PROTECTION,
      DataComponents.STORED_ENCHANTMENTS,
      DataComponents.MAP_ID,
      DataComponents.POTION_CONTENTS,
      DataComponents.SUSPICIOUS_STEW_EFFECTS,
      DataComponents.WRITABLE_BOOK_CONTENT,
      DataComponents.WRITTEN_BOOK_CONTENT,
      DataComponents.CUSTOM_DATA,
      DataComponents.ENTITY_DATA,
      DataComponents.BUCKET_ENTITY_DATA,
      DataComponents.BLOCK_ENTITY_DATA,
      DataComponents.INSTRUMENT,
      DataComponents.OMINOUS_BOTTLE_AMPLIFIER,
      DataComponents.JUKEBOX_PLAYABLE,
      DataComponents.LODESTONE_TRACKER,
      DataComponents.FIREWORKS,
      DataComponents.NOTE_BLOCK_SOUND,
      DataComponents.BEES,
      DataComponents.LOCK,
      DataComponents.CONTAINER_LOOT
   );

   public ItemObfuscationBinding(GlobalConfiguration.Anticheat.Obfuscation.Items items) {
      this.level = items.enableItemObfuscation ? ItemObfuscationSession.ObfuscationLevel.ALL : ItemObfuscationSession.ObfuscationLevel.OVERSIZED;
      this.base = bind(items.allModels);
      Map<Identifier, ItemObfuscationBinding.BoundObfuscationConfiguration> overrides = new HashMap<>();

      for (Entry<Identifier, ItemObfuscationBinding.AssetObfuscationConfiguration> entry : items.modelOverrides.entrySet()) {
         overrides.put(entry.getKey(), bind(entry.getValue()));
      }

      this.overrides = Collections.unmodifiableMap(overrides);
   }

   private static ItemObfuscationBinding.BoundObfuscationConfiguration bind(ItemObfuscationBinding.AssetObfuscationConfiguration config) {
      Set<DataComponentType<?>> base = new HashSet<>(BASE_OVERRIDERS);
      base.addAll(config.alsoObfuscate());
      base.removeAll(config.dontObfuscate());
      Map<DataComponentType<?>, ItemObfuscationBinding.BoundObfuscationConfiguration.MutationType> finalStrategy = new HashMap<>();

      for (DataComponentType<?> type : base) {
         UnaryOperator<?> sanitizationOverride = ItemComponentSanitizer.SANITIZATION_OVERRIDES.get(type);
         if (sanitizationOverride != null) {
            finalStrategy.put(type, new ItemObfuscationBinding.BoundObfuscationConfiguration.MutationType.Sanitize(sanitizationOverride));
         } else {
            finalStrategy.put(type, ItemObfuscationBinding.BoundObfuscationConfiguration.MutationType.Drop.INSTANCE);
         }
      }

      return new ItemObfuscationBinding.BoundObfuscationConfiguration(config.sanitizeCount(), finalStrategy);
   }

   public ItemObfuscationBinding.BoundObfuscationConfiguration getAssetObfuscation(ItemStack itemStack) {
      return this.overrides.isEmpty() ? this.base : this.overrides.getOrDefault(itemStack.get(DataComponents.ITEM_MODEL), this.base);
   }

   @ConfigSerializable
   public record AssetObfuscationConfiguration(boolean sanitizeCount, Set<DataComponentType<?>> dontObfuscate, Set<DataComponentType<?>> alsoObfuscate) {
   }

   public record BoundObfuscationConfiguration(
      boolean sanitizeCount, Map<DataComponentType<?>, ItemObfuscationBinding.BoundObfuscationConfiguration.MutationType> patchStrategy
   ) {
      sealed interface MutationType
         permits ItemObfuscationBinding.BoundObfuscationConfiguration.MutationType.Drop,
         ItemObfuscationBinding.BoundObfuscationConfiguration.MutationType.Sanitize {
         enum Drop implements ItemObfuscationBinding.BoundObfuscationConfiguration.MutationType {
            INSTANCE;
         }

         record Sanitize(UnaryOperator sanitizer) implements ItemObfuscationBinding.BoundObfuscationConfiguration.MutationType {
         }
      }
   }
}
