package net.kyori.adventure.text.minimessage.tag.standard;

import net.kyori.adventure.text.TranslatableComponent;
import net.kyori.adventure.text.minimessage.internal.serializer.Emitable;
import net.kyori.adventure.text.minimessage.internal.serializer.TokenEmitter;

// $VF: synthetic class
final class TranslatableTag$$Lambda implements Emitable {
   private final TranslatableComponent arg$1;

   private TranslatableTag$$Lambda(TranslatableComponent var1) {
      this.arg$1 = var1;
   }

   @Override
   public void emit(TokenEmitter var1) {
      TranslatableTag.lambda$claim$0(this.arg$1, var1);
   }
}
