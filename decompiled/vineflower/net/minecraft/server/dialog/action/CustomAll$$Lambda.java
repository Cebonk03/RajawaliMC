package net.minecraft.server.dialog.action;

import java.util.Optional;
import java.util.function.BiFunction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;

// $VF: synthetic class
final class CustomAll$$Lambda implements BiFunction {
   private CustomAll$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new CustomAll((Identifier)var1, (Optional<CompoundTag>)var2);
   }
}
