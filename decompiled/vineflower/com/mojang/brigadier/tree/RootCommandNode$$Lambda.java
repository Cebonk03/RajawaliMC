package com.mojang.brigadier.tree;

import com.mojang.brigadier.RedirectModifier;
import com.mojang.brigadier.context.CommandContext;
import java.util.Collection;

// $VF: synthetic class
final class RootCommandNode$$Lambda implements RedirectModifier {
   private RootCommandNode$$Lambda() {
   }

   @Override
   public Collection apply(CommandContext var1) {
      return RootCommandNode.lambda$new$1(var1);
   }
}
