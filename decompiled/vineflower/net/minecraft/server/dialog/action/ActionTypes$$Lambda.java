package net.minecraft.server.dialog.action;

import com.mojang.serialization.MapCodec;
import java.util.function.BiConsumer;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.ClickEvent;

// $VF: synthetic class
final class ActionTypes$$Lambda implements BiConsumer {
   private final Registry arg$1;

   private ActionTypes$$Lambda(Registry var1) {
      this.arg$1 = var1;
   }

   @Override
   public void accept(Object var1, Object var2) {
      ActionTypes.lambda$bootstrap$0(this.arg$1, (ClickEvent.Action)var1, (MapCodec)var2);
   }
}
