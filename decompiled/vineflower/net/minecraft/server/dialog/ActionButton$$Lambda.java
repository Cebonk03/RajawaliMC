package net.minecraft.server.dialog;

import java.util.Optional;
import java.util.function.BiFunction;
import net.minecraft.server.dialog.action.Action;

// $VF: synthetic class
final class ActionButton$$Lambda implements BiFunction {
   private ActionButton$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new ActionButton((CommonButtonData)var1, (Optional<Action>)var2);
   }
}
