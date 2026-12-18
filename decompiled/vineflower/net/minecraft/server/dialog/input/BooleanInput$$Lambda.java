package net.minecraft.server.dialog.input;

import com.mojang.datafixers.util.Function4;
import net.minecraft.network.chat.Component;

// $VF: synthetic class
final class BooleanInput$$Lambda implements Function4 {
   private BooleanInput$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4) {
      return new BooleanInput((Component)var1, (Boolean)var2, (String)var3, (String)var4);
   }
}
