package net.kyori.adventure.text.minimessage.tag.standard;

import java.util.function.BiConsumer;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.minimessage.internal.serializer.TokenEmitter;

// $VF: synthetic class
final class HoverTag$$Lambda implements BiConsumer {
   private HoverTag$$Lambda() {
   }

   @Override
   public void accept(Object var1, Object var2) {
      HoverTag.emit((HoverEvent<?>)var1, (TokenEmitter)var2);
   }
}
