package net.minecraft.network.chat;

import java.util.Optional;
import java.util.function.BiFunction;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.Identifier;

// $VF: synthetic class
final class ClickEvent$Custom$$Lambda implements BiFunction {
   private ClickEvent$Custom$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new ClickEvent.Custom((Identifier)var1, (Optional<Tag>)var2);
   }
}
