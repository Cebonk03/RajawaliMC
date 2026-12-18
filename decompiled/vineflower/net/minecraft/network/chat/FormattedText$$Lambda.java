package net.minecraft.network.chat;

import java.util.Optional;

// $VF: synthetic class
final class FormattedText$$Lambda implements FormattedText.ContentConsumer {
   private final StringBuilder arg$1;

   private FormattedText$$Lambda(StringBuilder var1) {
      this.arg$1 = var1;
   }

   @Override
   public Optional accept(String var1) {
      return FormattedText.lambda$getString$0(this.arg$1, var1);
   }
}
