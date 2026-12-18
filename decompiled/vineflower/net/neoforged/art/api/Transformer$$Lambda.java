package net.neoforged.art.api;

// $VF: synthetic class
final class Transformer$$Lambda implements Transformer.Factory {
   private final SignatureStripperConfig arg$1;

   private Transformer$$Lambda(SignatureStripperConfig var1) {
      this.arg$1 = var1;
   }

   @Override
   public Transformer create(Transformer.Context var1) {
      return Transformer.lambda$signatureStripperFactory$7(this.arg$1, var1);
   }
}
