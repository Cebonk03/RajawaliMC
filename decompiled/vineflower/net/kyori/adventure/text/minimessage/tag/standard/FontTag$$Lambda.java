package net.kyori.adventure.text.minimessage.tag.standard;

import java.util.function.BiConsumer;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.minimessage.internal.serializer.TokenEmitter;

// $VF: synthetic class
final class FontTag$$Lambda implements BiConsumer {
   private FontTag$$Lambda() {
   }

   @Override
   public void accept(Object var1, Object var2) {
      FontTag.emit((Key)var1, (TokenEmitter)var2);
   }
}
