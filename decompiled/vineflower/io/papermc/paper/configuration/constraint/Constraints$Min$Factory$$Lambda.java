package io.papermc.paper.configuration.constraint;

// $VF: synthetic class
final class Constraints$Min$Factory$$Lambda implements org.spongepowered.configurate.objectmapping.meta.Constraint {
   private final Constraints.Min arg$1;

   private Constraints$Min$Factory$$Lambda(Constraints.Min var1) {
      this.arg$1 = var1;
   }

   @Override
   public void validate(Object var1) {
      Constraints.Min.Factory.lambda$make$0(this.arg$1, (Number)var1);
   }
}
