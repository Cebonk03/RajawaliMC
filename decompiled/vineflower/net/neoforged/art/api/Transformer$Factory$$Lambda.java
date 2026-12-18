package net.neoforged.art.api;

// $VF: synthetic class
final class Transformer$Factory$$Lambda implements Transformer.Factory {
   private final Transformer arg$1;

   private Transformer$Factory$$Lambda(Transformer var1) {
      this.arg$1 = var1;
   }

   @Override
   public Transformer create(Transformer.Context var1) {
      return Transformer.Factory.lambda$always$0(this.arg$1, var1);
   }
}
