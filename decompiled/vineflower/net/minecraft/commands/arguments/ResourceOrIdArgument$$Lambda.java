package net.minecraft.commands.arguments;

import net.minecraft.resources.ResourceKey;
import net.minecraft.util.parsing.packrat.Atom;
import net.minecraft.util.parsing.packrat.Rule;
import net.minecraft.util.parsing.packrat.Scope;

// $VF: synthetic class
final class ResourceOrIdArgument$$Lambda implements Rule.SimpleRuleAction {
   private final Atom arg$1;
   private final ResourceKey arg$2;
   private final Atom arg$3;

   private ResourceOrIdArgument$$Lambda(Atom var1, ResourceKey var2, Atom var3) {
      this.arg$1 = var1;
      this.arg$2 = var2;
      this.arg$3 = var3;
   }

   @Override
   public Object run(Scope var1) {
      return ResourceOrIdArgument.lambda$createGrammar$2(this.arg$1, this.arg$2, this.arg$3, var1);
   }
}
