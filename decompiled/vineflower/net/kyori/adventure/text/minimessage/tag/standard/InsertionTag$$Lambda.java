package net.kyori.adventure.text.minimessage.tag.standard;

import java.util.function.BiConsumer;
import net.kyori.adventure.text.minimessage.internal.serializer.TokenEmitter;

// $VF: synthetic class
final class InsertionTag$$Lambda implements BiConsumer {
   private InsertionTag$$Lambda() {
   }

   @Override
   public void accept(Object var1, Object var2) {
      InsertionTag.emit((String)var1, (TokenEmitter)var2);
   }
}
