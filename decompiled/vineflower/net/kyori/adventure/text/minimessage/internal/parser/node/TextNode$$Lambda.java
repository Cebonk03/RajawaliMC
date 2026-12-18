package net.kyori.adventure.text.minimessage.internal.parser.node;

import java.util.function.IntPredicate;

// $VF: synthetic class
final class TextNode$$Lambda implements IntPredicate {
   private TextNode$$Lambda() {
   }

   @Override
   public boolean test(int var1) {
      return TextNode.isEscape(var1);
   }
}
