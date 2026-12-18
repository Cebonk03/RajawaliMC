package io.papermc.paper.command.brigadier;

import com.google.common.base.Function;
import com.mojang.brigadier.tree.CommandNode;

// $VF: synthetic class
final class ApiMirrorRootNode$$Lambda implements Function {
   private final ApiMirrorRootNode arg$1;

   private ApiMirrorRootNode$$Lambda(ApiMirrorRootNode var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return this.arg$1.wrapNode((CommandNode<net.minecraft.commands.CommandSourceStack>)var1);
   }
}
