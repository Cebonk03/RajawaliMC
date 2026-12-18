package net.minecraft.server.players;

import java.util.UUID;
import java.util.function.BiFunction;

// $VF: synthetic class
final class NameAndId$$Lambda implements BiFunction {
   private NameAndId$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new NameAndId((UUID)var1, (String)var2);
   }
}
