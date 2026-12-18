package io.papermc.asm.rules;

// $VF: synthetic class
final class NameAndDescPredicate$$Lambda implements NameAndDescPredicate {
   private final NameAndDescPredicate arg$1;
   private final NameAndDescPredicate arg$2;

   private NameAndDescPredicate$$Lambda(NameAndDescPredicate var1, NameAndDescPredicate var2) {
      this.arg$1 = var1;
      this.arg$2 = var2;
   }

   @Override
   public boolean test(String var1, String var2) {
      return this.arg$1.lambda$or$1(this.arg$2, var1, var2);
   }
}
