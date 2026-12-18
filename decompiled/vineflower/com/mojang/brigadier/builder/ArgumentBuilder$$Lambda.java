package com.mojang.brigadier.builder;

import com.mojang.brigadier.RedirectModifier;
import com.mojang.brigadier.SingleRedirectModifier;
import com.mojang.brigadier.context.CommandContext;
import java.util.Collection;

// $VF: synthetic class
final class ArgumentBuilder$$Lambda implements RedirectModifier {
   private final SingleRedirectModifier arg$1;

   private ArgumentBuilder$$Lambda(SingleRedirectModifier var1) {
      this.arg$1 = var1;
   }

   @Override
   public Collection apply(CommandContext var1) {
      return ArgumentBuilder.lambda$redirect$1(this.arg$1, var1);
   }
}
