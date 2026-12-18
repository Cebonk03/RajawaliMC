package net.minecraft.resources;

// $VF: synthetic class
final class DependantName$$Lambda implements DependantName {
   private final Object arg$1;

   private DependantName$$Lambda(Object var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object get(ResourceKey var1) {
      return DependantName.lambda$fixed$0(this.arg$1, var1);
   }
}
