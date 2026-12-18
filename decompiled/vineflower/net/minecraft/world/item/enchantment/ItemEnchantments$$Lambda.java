package net.minecraft.world.item.enchantment;

import it.unimi.dsi.fastutil.objects.Object2IntAVLTreeMap;
import java.util.function.Function;
import net.minecraft.core.Holder;

// $VF: synthetic class
final class ItemEnchantments$$Lambda implements Function {
   private ItemEnchantments$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return new ItemEnchantments((Object2IntAVLTreeMap<Holder<Enchantment>>)var1);
   }
}
