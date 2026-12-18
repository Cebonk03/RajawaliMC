package net.kyori.adventure.text.minimessage.tag.standard;

import java.util.function.BiConsumer;
import net.kyori.adventure.text.format.ShadowColor;
import net.kyori.adventure.text.minimessage.internal.serializer.TokenEmitter;

// $VF: synthetic class
final class ShadowColorTag$$Lambda implements BiConsumer {
   private ShadowColorTag$$Lambda() {
   }

   @Override
   public void accept(Object var1, Object var2) {
      ShadowColorTag.emit((ShadowColor)var1, (TokenEmitter)var2);
   }
}
