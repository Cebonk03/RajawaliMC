package io.papermc.paper.datacomponent.item;

import com.google.common.base.Preconditions;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.Holder;
import org.bukkit.craftbukkit.enchantments.CraftEnchantment;
import org.bukkit.craftbukkit.util.Handleable;
import org.bukkit.enchantments.Enchantment;

public record PaperItemEnchantments(net.minecraft.world.item.enchantment.ItemEnchantments impl, Map<Enchantment, Integer> enchantments)
   implements ItemEnchantments,
   Handleable<net.minecraft.world.item.enchantment.ItemEnchantments> {
   public PaperItemEnchantments(net.minecraft.world.item.enchantment.ItemEnchantments itemEnchantments) {
      this(itemEnchantments, convert(itemEnchantments));
   }

   private static Map<Enchantment, Integer> convert(net.minecraft.world.item.enchantment.ItemEnchantments itemEnchantments) {
      if (itemEnchantments.isEmpty()) {
         return Collections.emptyMap();
      }

      Map<Enchantment, Integer> map = new HashMap<>(itemEnchantments.size());

      for (Object2IntMap.Entry<Holder<net.minecraft.world.item.enchantment.Enchantment>> entry : itemEnchantments.entrySet()) {
         map.put(CraftEnchantment.minecraftHolderToBukkit(entry.getKey()), entry.getIntValue());
      }

      return Collections.unmodifiableMap(map);
   }

   public net.minecraft.world.item.enchantment.ItemEnchantments getHandle() {
      return this.impl;
   }

   static final class BuilderImpl implements ItemEnchantments.Builder {
      private final Map<Enchantment, Integer> enchantments = new Object2ObjectOpenHashMap<>();

      @Override
      public ItemEnchantments.Builder add(Enchantment enchantment, int level) {
         Preconditions.checkArgument(level >= 1 && level <= 255, "level must be between %s and %s, was %s", 1, 255, level);
         this.enchantments.put(enchantment, level);
         return this;
      }

      @Override
      public ItemEnchantments.Builder addAll(Map<Enchantment, Integer> enchantments) {
         enchantments.forEach(this::add);
         return this;
      }

      public ItemEnchantments build() {
         net.minecraft.world.item.enchantment.ItemEnchantments initialEnchantments = net.minecraft.world.item.enchantment.ItemEnchantments.EMPTY;
         if (this.enchantments.isEmpty()) {
            return new PaperItemEnchantments(initialEnchantments);
         }

         net.minecraft.world.item.enchantment.ItemEnchantments.Mutable mutable = new net.minecraft.world.item.enchantment.ItemEnchantments.Mutable(
            initialEnchantments
         );
         this.enchantments.forEach((enchantment, level) -> mutable.set(CraftEnchantment.bukkitToMinecraftHolder(enchantment), level));
         return new PaperItemEnchantments(mutable.toImmutable());
      }
   }
}
