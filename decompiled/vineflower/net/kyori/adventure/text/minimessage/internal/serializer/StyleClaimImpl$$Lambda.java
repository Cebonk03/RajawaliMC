package net.kyori.adventure.text.minimessage.internal.serializer;

// $VF: synthetic class
final class StyleClaimImpl$$Lambda implements Emitable {
   private final StyleClaimImpl arg$1;
   private final Object arg$2;

   private StyleClaimImpl$$Lambda(StyleClaimImpl var1, Object var2) {
      this.arg$1 = var1;
      this.arg$2 = var2;
   }

   @Override
   public void emit(TokenEmitter var1) {
      this.arg$1.lambda$apply$0(this.arg$2, var1);
   }
}
