package net.neoforged.srgutils;

import java.util.function.Function;

// $VF: synthetic class
final class NamedMappingFile$$Lambda implements Function {
   private final NamedMappingFile arg$1;
   private final String arg$2;
   private final String arg$3;

   private NamedMappingFile$$Lambda(NamedMappingFile var1, String var2, String var3) {
      this.arg$1 = var1;
      this.arg$2 = var2;
      this.arg$3 = var3;
   }

   @Override
   public Object apply(Object var1) {
      return this.arg$1.lambda$getMap$0(this.arg$2, this.arg$3, (String)var1);
   }
}
