package net.minecraft.server.dialog.body;

import com.mojang.datafixers.util.Function6;
import java.util.Optional;
import net.minecraft.world.item.ItemStack;

// $VF: synthetic class
final class ItemBody$$Lambda implements Function6 {
   private ItemBody$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4, Object var5, Object var6) {
      return new ItemBody((ItemStack)var1, (Optional<PlainMessage>)var2, (Boolean)var3, (Boolean)var4, (Integer)var5, (Integer)var6);
   }
}
