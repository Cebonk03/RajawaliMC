package net.kyori.adventure.text.serializer.plain;

import net.kyori.adventure.text.flattener.FlattenerListener;

// $VF: synthetic class
final class PlainTextComponentSerializerImpl$$Lambda implements FlattenerListener {
   private final StringBuilder arg$1;

   private PlainTextComponentSerializerImpl$$Lambda(StringBuilder var1) {
      this.arg$1 = var1;
   }

   @Override
   public void component(String var1) {
      this.arg$1.append(var1);
   }
}
