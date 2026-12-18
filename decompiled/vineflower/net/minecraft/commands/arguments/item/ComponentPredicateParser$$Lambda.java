package net.minecraft.commands.arguments.item;

import net.minecraft.util.parsing.packrat.Atom;
import net.minecraft.util.parsing.packrat.ParseState;
import net.minecraft.util.parsing.packrat.Rule;

// $VF: synthetic class
final class ComponentPredicateParser$$Lambda implements Rule.RuleAction {
   private final Atom arg$1;
   private final Atom arg$2;
   private final ComponentPredicateParser.Context arg$3;
   private final Atom arg$4;

   private ComponentPredicateParser$$Lambda(Atom var1, Atom var2, ComponentPredicateParser.Context var3, Atom var4) {
      this.arg$1 = var1;
      this.arg$2 = var2;
      this.arg$3 = var3;
      this.arg$4 = var4;
   }

   @Override
   public Object run(ParseState var1) {
      return ComponentPredicateParser.lambda$createGrammar$9(this.arg$1, this.arg$2, this.arg$3, this.arg$4, var1);
   }
}
