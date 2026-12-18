package net.minecraft.network.chat;

import java.util.function.Function;
import net.minecraft.core.Holder;
import net.minecraft.server.dialog.Dialog;

// $VF: synthetic class
final class ClickEvent$ShowDialog$$Lambda implements Function {
   private ClickEvent$ShowDialog$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return new ClickEvent.ShowDialog((Holder<Dialog>)var1);
   }
}
