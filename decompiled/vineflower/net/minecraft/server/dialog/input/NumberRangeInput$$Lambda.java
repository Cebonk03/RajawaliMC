package net.minecraft.server.dialog.input;

import com.mojang.datafixers.util.Function4;
import net.minecraft.network.chat.Component;

// $VF: synthetic class
final class NumberRangeInput$$Lambda implements Function4 {
   private NumberRangeInput$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4) {
      return new NumberRangeInput((Integer)var1, (Component)var2, (String)var3, (NumberRangeInput.RangeInfo)var4);
   }
}
