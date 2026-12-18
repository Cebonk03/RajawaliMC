package net.minecraft.nbt;

import com.mojang.serialization.DynamicOps;
import net.minecraft.util.parsing.packrat.Atom;
import net.minecraft.util.parsing.packrat.ParseState;
import net.minecraft.util.parsing.packrat.Rule;

// $VF: synthetic class
final class SnbtGrammar$$Lambda implements Rule.RuleAction {
   private final Atom arg$1;
   private final DynamicOps arg$2;
   private final Atom arg$3;
   private final Atom arg$4;

   private SnbtGrammar$$Lambda(Atom var1, DynamicOps var2, Atom var3, Atom var4) {
      this.arg$1 = var1;
      this.arg$2 = var2;
      this.arg$3 = var3;
      this.arg$4 = var4;
   }

   @Override
   public Object run(ParseState var1) {
      return SnbtGrammar.lambda$createParser$26(this.arg$1, this.arg$2, this.arg$3, this.arg$4, var1);
   }
}
