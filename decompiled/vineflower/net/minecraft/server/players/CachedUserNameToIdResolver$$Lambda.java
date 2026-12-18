package net.minecraft.server.players;

// $VF: synthetic class
final class CachedUserNameToIdResolver$$Lambda implements Runnable {
   private final CachedUserNameToIdResolver arg$1;
   private final String arg$2;

   private CachedUserNameToIdResolver$$Lambda(CachedUserNameToIdResolver var1, String var2) {
      this.arg$1 = var1;
      this.arg$2 = var2;
   }

   @Override
   public void run() {
      this.arg$1.lambda$save$2(this.arg$2);
   }
}
