package net.minecraft.server.packs.resources;

// $VF: synthetic class
final class SimpleReloadInstance$$Lambda implements Runnable {
   private final SimpleReloadInstance arg$1;
   private final Runnable arg$2;

   private SimpleReloadInstance$$Lambda(SimpleReloadInstance var1, Runnable var2) {
      this.arg$1 = var1;
      this.arg$2 = var2;
   }

   @Override
   public void run() {
      this.arg$1.lambda$prepareTasks$2(this.arg$2);
   }
}
