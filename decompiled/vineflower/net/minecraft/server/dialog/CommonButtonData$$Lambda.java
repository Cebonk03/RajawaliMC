package net.minecraft.server.dialog;

import com.mojang.datafixers.util.Function3;
import java.util.Optional;
import net.minecraft.network.chat.Component;

// $VF: synthetic class
final class CommonButtonData$$Lambda implements Function3 {
   private CommonButtonData$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new CommonButtonData((Component)var1, (Optional<Component>)var2, (Integer)var3);
   }
}
