package net.neoforged.srgutils;

import java.util.function.Consumer;

// $VF: synthetic class
final class MappingFile$$Lambda implements Consumer {
   private final MappingFile.Cls.Method arg$1;
   private final int arg$2;
   private final int arg$3;

   private MappingFile$$Lambda(MappingFile.Cls.Method var1, int var2, int var3) {
      this.arg$1 = var1;
      this.arg$2 = var2;
      this.arg$3 = var3;
   }

   @Override
   public void accept(Object var1) {
      MappingFile.lambda$null$2(this.arg$1, this.arg$2, this.arg$3, (NamedMappingFile.Cls.Method.Parameter)var1);
   }
}
